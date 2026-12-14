# CarTube implementation — 2026-12-14

Trạng thái ghi theo evidence, không đồng nhất source/build với nghiệm thu stock device.

- [x] Đọc toàn bộ master prompt, audit repo/môi trường.
- [x] M0: tải tài liệu chính thức Apple/Google, xác định public API và mâu thuẫn tài liệu.
- [x] M0: PoC AAOS clip tự tạo + restriction transitions trên emulator chính thức (3 instrumentation tests including storage).
- [ ] M0: stock-vehicle acceptance (Mazda/AAOS hardware chưa xác minh).
- [ ] M0: AirPlay Video in Car trên xe hỗ trợ, Apple entitlement/signing.
- [x] M1 Android build/unit: domain, parser, persistence source, native projects, i18n, CI definition; 2 APK debug build.
- [x] M1 iOS build/unit: Mobile Simulator build và 4 Swift core tests PASS trên macOS GitHub Actions; iPhone runtime/signing chưa nghiệm thu.
- [x] M2 Android emulator spike: actual YouTube IFrame playback on AAOS; phone share/favorite/lifecycle tests.
- [ ] M2 complete: live negative-provider matrix, iPhone acceptance and iOS share extension.
- [x] M3 Android emulator smoke: real HTTPS YouTube Terms page, tabs, navigation implementation, bridge separation.
- [ ] M3 complete: private sessions, fullscreen/a11y/rotation/clear-data acceptance and iPhone runtime.
- [x] M4 AAOS core: separate APK, authoritative restrictions, fail-closed policy; native decode and restriction/lifecycle instrumentation PASS.
- [ ] M4 complete: remaining display/font/rotary QA and stock vehicle acceptance.
- [ ] M5: AirPlay licensed-media spike và entitlement-gated CarPlay catalog; YouTube route OFF.
- [x] M6 source/unit: Android Auto unsupported adapter, no CAR_LAUNCHER, diagnostics và adapter test.
- [ ] M6 DHU runtime acceptance.
- [ ] M7: native build logs, tests, privacy/release docs; stock-device acceptance/signing.
- [x] Chuẩn bị ký iPhone: phát hiện USB, CSR local, workflow archive/Ad Hoc và 4 test kiểm tra profile (fixtures tổng hợp).
- [ ] iPhone IPA: Apple Distribution certificate + Ad Hoc profile, CI ký thật, cài USB và runtime acceptance.

Ưu tiên: automotive spike trước phần UI mobile. Tiếp tục phần độc lập khi thiếu Mac/xe.
Source đã push lên GitHub theo yêu cầu người dùng; chưa phát hành lên store/deploy hay đăng ký dịch vụ. Browser AAOS, metadata search và sync là P2.
