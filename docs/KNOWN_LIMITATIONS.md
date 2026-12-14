# Known limitations — honest release gate

This repository is an implemented, buildable Android foundation and demonstrated emulator automotive PoC, not a finished
stock-vehicle product. No full milestone is accepted solely because source exists.

- Mazda CX-5 2024 OEM Video in Car support is unverified. A software app cannot promise to add it.
- CarPlay YouTube/AirPlay is disabled; there is no approved entitlement/profile and no proven provider restriction signal.
- CarPlay scheme currently shows capability/unsupported diagnostics, not the requested favorites/recent playable catalog.
- iOS Mobile Simulator compilation and 4 Swift core tests passed on macOS CI. iOS UI/playback runtime, signed iPhone installation and CarPlay compilation remain unverified.
- iOS build reports deprecated UIScreen connection/enumeration APIs; migrate scene detection and verify route/scene transitions before release.
- iOS share extension is not implemented; paste and custom `cartube://open?url=...` deep link are available in source.
- Android Auto video/browser remains Unsupported despite an announced early-access beta.
- One live YouTube sample played through the official iframe on AAOS and phone emulators; phone fullscreen
  enter/exit and background no-resume were observed. The complete provider matrix, other provider/browser fullscreen,
  errors/region/age/login behavior and all physical vehicle flows still require runtime acceptance.
- Android browser tabs are in-memory (up to 8); visited URLs persist but open tabs are not restored after process death.
- Private browser sessions, complete a11y labels/font-scale/rotary UI QA
  and performance of synchronous local storage are not release-complete.
- iOS WebView/AVKit route behavior, scene reconnect and share URL require real-device tests.
- AirPlay authored clip is a diagnostic only; system route changes revoke playback and require a new user action.
- Search/Data API, AAOS browser, sync and metadata backend are deferred P2. No fake results are shown.
- No production signing assets, App Store icons, privacy hosting, Play/App Store listing or review approval supplied.
- Dependency/license/security review here is bounded source/manifest checks, not an independent penetration test.

Exact PASS/FAIL/BLOCKED/NOT RUN results and logs are in TEST_MATRIX.md and evidence/. Resolved failures stay
in evidence as historical logs; final acceptance refers to the latest build/test evidence only.
