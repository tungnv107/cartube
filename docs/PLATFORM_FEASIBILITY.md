# Platform feasibility — verified 2026-12-14

CarTube uses stock devices and public APIs only. This is a capability audit, not vehicle certification.
Sources were fetched directly over HTTPS (HTTP 200); the search tool returned a service 404,
so no search result was treated as evidence. Downloaded snapshots are local `.research/` files;
`evidence/sources.json` records their hashes and source URLs. No browser was opened for research.

| Surface | Official route | Current implementation / decision | Missing proof |
|---|---|---|---|
| Android phone | Official YouTube IFrame inside WebView; native browser | Native debug APK builds; emulator share/bookmark/browser/lifecycle PASS; Android 9/API 28 minimum | Complete provider matrix and stock-device acceptance |
| iPhone | IFrame/WKWebView; AVKit for authored media | SwiftUI source, Xcode Mobile scheme without CarPlay entitlement; iOS 16 minimum | Mac/Xcode build, signing, device playback |
| CarPlay | AirPlay Video in Car on supporting vehicles; native video catalog iOS 27 | Conditional CarPlay target; diagnostic template only; YouTube external route OFF | Apple-approved video entitlement, Xcode 27 SDK, vehicle capability and restriction proof |
| Android Auto | Public parked-app category rules | Unsupported adapter, no CAR_LAUNCHER, no video category masquerading | Public availability and applicable approval; beta announcement is not general availability |
| AAOS | Native parked video application | Separate APK; CarUxRestrictionsManager + onPause + no distractionOptimized | Emulator runtime evidence and real vehicle acceptance recorded separately |
| AAOS browser | Separate browser category/review | Deferred P2; no browser in AAOS artifact | Browser category privacy/authentication and distribution review |

## Apple findings

[CarPlay overview](https://developer.apple.com/carplay/) and
[WWDC26 session 212](https://developer.apple.com/videos/play/wwdc2026/212/)
describe video catalog apps on iOS 27 in vehicles with Video in Car; ordinary CarPlay alone is insufficient.
AirPlay video output and a CarPlay browsing app are different capabilities.

[Video entitlement](https://developer.apple.com/documentation/bundleresources/entitlements/com.apple.developer.carplay-video)
is `com.apple.developer.carplay-video` with iOS 27 availability in its metadata.
[supportsVideoPlayback](https://developer.apple.com/documentation/carplay/cpsessionconfiguration/supportsvideoplayback)
is documented from iOS 26.4, is stable for the session, and does not tell whether driving restrictions currently allow video.
Rendering can be suppressed while audio continues. That behavior cannot be assumed compliant for YouTube.
[CPPlaybackConfiguration](https://developer.apple.com/documentation/carplay/cpplaybackconfiguration)
is also documented from 26.4; its metadata is for system playback presentation, not an authoritative parking sensor.
The implementation does not invent a driving callback or grant playback based on capability alone.

Conflict retained: WWDC26 describes combining audio/video entitlements; the entitlement reference includes a note
against combining them from iOS 26.3. CarTube requests neither audio entitlement nor a mixed category.
Resolve with the installed SDK and Apple approval before a signed CarPlay release.

The CarPlay scheme is a disabled catalog diagnostic, not completed CarPlay playback.
No entitlements are attached to Mobile. The entitlement example is never used as evidence of approval.
[Apple setup](https://developer.apple.com/documentation/carplay/preparing-your-ios-app-for-carplay-development),
[membership comparison](https://developer.apple.com/support/compare-memberships/).
End users of an App Store app do not need their own Apple Developer membership. Publishing/TestFlight and
CarPlay entitlement requests require the appropriate developer membership and provisioning.
Personal signing is a development workflow, not the requested ordinary production installation path.

## Google findings

[Android Auto parked apps](https://developer.android.com/training/cars/parked/auto)
still identifies games as its only supported parked category. Meanwhile
[AAOS video guide](https://developer.android.com/training/cars/parked/video) (updated 2026-12-09)
announces an upcoming Android Auto video beta and early-access partner nomination.
Conservative resolution: public release remains OFF; do not infer permission from the announcement.

[AAOS parked apps](https://developer.android.com/training/cars/parked/automotive-os)
requires non-distraction-optimized activities and stopping audiovisual playback during onPause.
It explicitly documents `useLibrary("android.car")`, `Car.createCar`,
`CarUxRestrictionsManager.currentCarUxRestrictions` and `registerListener`.
Use `isRequiresDistractionOptimization`; gear, speed, GPS and a manual button are not permission sources.
CarTube also treats missing service, service disconnect, process restart and stale callback as blocked.
No background-audio-while-driving feature is declared.
[Car quality](https://developer.android.com/docs/quality-guidelines/car-app-quality).

Runtime packaging finding: the official AAOS 36.1 image exposes `android.car.jar` on BOOTCLASSPATH,
not as a package-manager shared library. An initial `uses-library android.car required=true` declaration
prevented installation (`INSTALL_FAILED_MISSING_SHARED_LIBRARY`); it was removed. Gradle's documented
`useLibrary("android.car")` remains for compilation. This is a packaging correction, not a car API bypass.

Build toolchain: AGP 8.13.2, Gradle 8.13, Kotlin 2.2.21, JDK 17, compile/target SDK 36,
build-tools 35.0.0. These are pinned compatible stable versions, not a claim to be the latest AGP.
[AGP 8.13 compatibility](https://developer.android.com/build/releases/past-releases/agp-8-13-0-release-notes)
confirms Gradle 8.13/JDK 17 and maximum API 36.1. The current documentation also lists newer AGP releases.

## YouTube findings

[IFrame API](https://developers.google.com/youtube/iframe_api_reference) (updated 2026-12-03)
documents errors 2, 5, 100, 101, 150, 153 and the autoplay-blocked event.
[Required minimum functionality](https://developers.google.com/youtube/terms/required-minimum-functionality)
explicitly supports local HTML through Android loadDataWithBaseURL and iOS loadHTMLString:baseURL:
with HTTPS app identity. No hosting service or API key is required for this implementation's paste-link path.
The release bundle ID must correctly identify the actual distributor. AAOS debug identity `com.cartube.automotive`
played the official sample `M7lc1UVf-VE` in the emulator without error 153. This single success does not establish
all-content/provider acceptance; error 153 must never be fixed by impersonating another application.

Controls, advertising and branding are left to YouTube. No extraction, downloads, custom User-Agent,
ad suppression, OAuth cookie harvesting or background/audio-only playback.
[Developer policies](https://developers.google.com/youtube/terms/developer-policies).

## User's target

User reports **Mazda CX-5 2024, original screen, iOS 27.2.1**, with Apple Developer access.
AirPlay/Video in Car availability is unknown. No official Mazda-specific Video in Car proof or physical
test is available in this workspace. Marked **BLOCKED/UNVERIFIED**, never inferred from iOS version or CarPlay support.
An Android/AAOS APK cannot add AAOS to this Mazda or add video capability to its CarPlay firmware.
