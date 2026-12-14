# Test matrix — 2026-12-14

Only observed results are PASS. AAOS runtime evidence below is from the official emulator, never Mazda certification.

| ID | Test / environment | Result | Evidence / command |
|---|---|---|---|
| BUILD-A | Android mobile + AAOS debug, Windows/JDK17/API36 | PASS | `scripts/build-android.ps1`, evidence/android-build.log |
| CI | GitHub Actions contracts + Android tests/build/lint + iOS core/Simulator build | PASS | [Run 49227008932](https://github.com/tungnv107/cartube/actions/runs/49227008932), source commit `5627e8c`; evidence/github-ci.json; Android APK/report artifact uploaded |
| UNIT-A | Kotlin parser/security/error mapper (5 tests) | PASS | core-model/build/test-results/test |
| UNIT-S | Kotlin safety (4 tests; 576-row policy truth table, cancellation, unknown/restart) | PASS | core-safety/build/test-results/test |
| UNIT-AA | Android Auto Unsupported (1 test) | PASS | android-auto-adapter/build/test-results/test |
| UNIT-W | IFrame wrapper + bundle/schema consistency (9 tests) | PASS | evidence/web-tests.log; not a live provider test |
| LINT-A | Both Android app lintDebug | PASS, 0 errors; 4 pinned test-dependency update warnings per app | evidence/android-build.log; backup configuration warning fixed |
| DB-A | SQLite v1→v2 migration, persistence, deletion | PASS | 1 instrumentation test; evidence/android-instrumentation.log |
| POC-A | Actual AAOS authored video playback | PASS — emulator | Media3 position >200 ms, isPlaying=true, videoSize.width>0; instrumentation |
| SAFE-A | Actual AAOS permitted→restricted, lifecycle stop, no auto-resume | PASS — emulator | 2 instrumentation tests; official `emulate-driving-state drive/park`; restriction never disabled |
| YT-A | Actual IFrame/network playback on AAOS | PASS for one sample on emulator | evidence/aaos-youtube-playing.png; sample M7lc1UVf-VE; Restricted destroys view; not a full provider matrix |
| YT-M | Actual IFrame playback, fullscreen enter/exit and background no-resume on phone | PASS for one sample on emulator | evidence/mobile-youtube-playing.png, mobile-fullscreen-active.png, mobile-returned.xml; official controls, no script injected into provider document |
| WEB-M | Phone share link, favorite, background teardown, HTTPS page, tab replacement/close, iframe geometry | PASS — emulator | 2 tests, evidence/mobile-instrumentation.log; actual iframe fills viewport and is at least 200×200 CSS pixels |
| YT-ERR | Deleted/private/region/age/embedding denied, missing identity, network loss | PARTIAL | error mapping/wrapper unit tests PASS; live negative-provider cases NOT RUN |
| UI-A | Settings, localization, large fonts, rotation, rotary/D-pad | NOT RUN | source present; full UI acceptance pending |
| UI-SIZE | 800×480 / 1280×720 / 1920×1080 AAOS | PASS basic Home/player inspection; full accessibility QA pending | actual AVD display configurations; evidence/aaos-small-playing.png, aaos-youtube-playing.png, aaos-large-playing.png |
| SIGN-A | Delivered debug APK signature/integrity | PASS | evidence/mobile-apk-signature.txt, aaos-apk-signature.txt, artifact-manifest.json; development signing only |
| IOS | Swift core tests + Mobile Xcode Simulator build, macOS CI | PASS | 4 tests, zero failures; arm64/x86_64 Simulator build; [CI run](https://github.com/tungnv107/cartube/actions/runs/49227008932), evidence/ios-ci-summary.log; no runtime/signing claim |
| IOS-R | iOS Simulator UI/playback and physical iPhone installation | NOT RUN | CI compiled the app only; no signed IPA/TestFlight or iPhone runtime evidence |
| IOS-SIGN-UNIT | Profile validation: expiry, app/team/device match, Ad Hoc-only, no CarPlay entitlement | PASS | 4 Python test methods with negative subcases; synthetic fixtures, not a real Apple signature verification |
| IOS-USB | Connected physical iPhone metadata via existing Apple USB driver | PASS | iPhone15,3 / iOS 27.2.1 / build 24B156; UDID kept outside Git; does not prove app installation |
| CP | CarPlay simulator + approved entitlement | BLOCKED | No Mac/Xcode27/entitlement/profile |
| AIR | Authored AirPlay and separately YouTube Video in Car | BLOCKED | No compatible vehicle route proven; YouTube OFF |
| VEH | Mazda CX-5 2024 stock + iOS 27.2.1 | BLOCKED | User reports hardware; not remotely accessible; Video in Car unknown |
| PHONE | Signed production stock iPhone/Android installation | NOT RUN | No release signing/distribution |
| DHU | Android Auto no false video launcher in DHU | NOT RUN | Source/manifest static check only |

Additional required release cases: deleted/private/region/age/embedding-denied media; network loss/TLS rejection;
spoofed bridge origin/session/oversized messages; background/tab/fullscreen exit; route disconnect/reconnect;
restriction during buffering; process restart; accessibility/font scaling; 800×480, 1280×720, 1920×1080;
AAOS rotary/D-pad and large-screen usability. No unattended drive testing on a real vehicle.

Runtime environment: official Google Android Automotive 36.1 x86_64 revision 2, Android 16,
emulator 37.3.10, WHPX on Windows, 1280×720/160dpi, driver user 10, display 0.
Additional manual runs used real AVD hardware sizes 800×480 and 1920×1080 at 160dpi.
The first attempt using `wm size` cropped the car launcher without resizing its task; it was restored and
replaced with actual AVD display configuration changes. Large-screen final artifact playback was followed
by the OS driving lock screen and a non-playing Home on return to park (aaos-large-restricted.png / aaos-large-returned.xml).
Phone: Google APIs Android 36 x86_64 revision 7, Pixel 6 profile, Android 16. One live YouTube sample,
fullscreen and native exit were observed; emulator host audio was disabled, so speaker output was not tested.
Initial instrumentation found a blank PoC page after revocation; fixed by returning licensed-media pages to Home.
Initial failure log is retained separately; the subsequent run has 1 database + 2 automotive tests, zero failures.
