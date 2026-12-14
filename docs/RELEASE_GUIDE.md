# Build and release guide

Source has been pushed to https://github.com/tungnv107/cartube at the owner's request. No deploy, store upload or production signing has been performed.

## Android

Install JDK 17, SDK 36, build-tools 35.0.0. Wrapper pins Gradle 8.13; AGP 8.13.2 / Kotlin 2.2.21.
From repository root, `npm run build:web`, then `pwsh -File scripts/build-android.ps1` on Windows.
Portable toolchain is under ignored `.tools/`; standard CI uses JAVA_HOME and ANDROID_HOME.
From apps/android on Linux/macOS:
```
./gradlew :core-model:test :core-safety:test :android-auto-adapter:test :app-mobile:assembleDebug :app-automotive-video:assembleDebug :app-mobile:lintDebug :app-automotive-video:lintDebug
```
Developer-only emulator install: `adb install -r <debug-apk>`. This is not a customer-install instruction.
Production: create a private signing key outside Git, configure a local signing config, build signed release APK/AAB,
review merged manifests/permissions/SDK requirements, complete Play/OEM review. Do not enable Android Auto video.
Unsigned release build: `./gradlew :app-mobile:bundleRelease :app-automotive-video:bundleRelease`.
No unverified release artifact is advertised as installable.

`node scripts/package-artifacts.mjs` copies the built debug APKs into `artifacts/`, writes a SHA-256 manifest
and explicitly marks `releaseReady: false`. The current two debug APKs passed `apksigner verify --verbose`.
Signature verification proves package integrity, not production approval or stock-vehicle compatibility.

## Apple

Use a Mac with Xcode and an installed iOS SDK. Mobile deployment minimum iOS 16; CarPlay target requires SDK 27.
`node scripts/generate-xcode.mjs` deterministically recreates the checked-in project.
```
cd apps/ios
swift test
xcodebuild -project CarTube.xcodeproj -scheme Mobile -sdk iphonesimulator -destination 'generic/platform=iOS Simulator' CODE_SIGNING_ALLOWED=NO build
```
Open CarTube.xcodeproj on Mac, set the real registered bundle ID/team, verify the app identity supplied to YouTube.
The Mobile Simulator command and 4 Swift core tests passed on macOS GitHub Actions. A Simulator build cannot be installed on an iPhone.
Mobile does not need CarPlay entitlement. For CarPlay, request Apple approval, supply a legitimate entitlement file
and matching provisioning profile via `CARTUBE_CARPLAY_ENTITLEMENTS` build setting, then compile the CarPlay scheme.
Never use `CarPlay.entitlements.example` to pretend approval was granted. Both native build and vehicle testing remain required.
Publish through TestFlight/App Store only after owner approval and privacy/signing/review completion.

## PoC gate

Record device/OS/head-unit/firmware, installation path and actual route. Test authored clip first, then
YouTube separately only if permitted. Capture platform restriction state, callback/lifecycle response and proof
that both video and audio stop. Confirm no automatic restart, stale callback, unsafe reconnect or unknown-state playback.
Do not infer real-car success from an emulator or from a successful APK install.
