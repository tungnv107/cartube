# Stock-device compatibility

Updated 2026-12-14. PASS at build/unit level does not imply PASS on stock hardware.

| Configuration | Installation path | Requirements | Result / evidence level |
|---|---|---|---|
| Android stock phone API 28+ | Signed APK through normal package installer or Google Play | Ordinary INTERNET permission, current WebView | Debug build PASS; real phone NOT RUN |
| iPhone stock iOS 16+ | App Store/TestFlight once signed and approved | Developer distribution signing; no CarPlay entitlement for Mobile | Source only; native build BLOCKED by Windows/no Xcode |
| Mazda CX-5 2024 original display + iPhone iOS 27.2.1 | Normal supported CarPlay/AirPlay connection | OEM Video in Car capability, approved app entitlement if using native catalog | BLOCKED: OEM capability unknown, no physical test, entitlement not supplied |
| General CarPlay video | App Store/TestFlight + approved CarPlay video target | iOS 27, compatible vehicle, actual Apple entitlement/profile | BLOCKED; diagnostic source only |
| Android stock + Android Auto | Ordinary phone install does not expose video launcher | Public category approval not established | Video NOT_SUPPORTED in this release |
| AAOS stock with compatible app store | OEM/Google Play automotive track | Native Android Automotive OS, parked-video policy | Debug APK build PASS; stock vehicle NOT RUN |
| AAOS development emulator | Official SDK emulator 37.3.10 / Android 36.1 x86_64, developer tooling only | Windows WHPX, 1280×720 | PASS: installation, authored video decoding, one actual YouTube sample, lifecycle/restriction stop and no auto-resume; not stock certification |
| Android phone development emulator | Official Google APIs Android 36 x86_64 revision 7, Pixel 6 profile | Emulator 37.3.10 / Windows WHPX | PASS: actual YouTube sample, fullscreen enter/exit, share, favorite, lifecycle WebView destruction, real YouTube Terms HTTPS page, tab replacement/close; not physical phone acceptance |

End users must not need root, jailbreak, bootloader unlock, custom ROM, modified firmware, ADB,
Developer Mode or extra dongles/AI boxes. Debug emulator installation is solely a developer workflow.
No promise is made that this Mazda runs AAOS or supports Apple's Video in Car.

Apple Developer membership is needed by the distributor for TestFlight/App Store and the relevant entitlement
request, not by every customer. A paid account alone does not grant CarPlay video. Personal-team development
signing is not offered as a production-install workaround.
