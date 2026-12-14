# CarTube

Ứng dụng native xem YouTube và duyệt video, với PoC AAOS parked video. **Chưa phải sản phẩm đã nghiệm thu trên xe thật.**

NO ROOT · NO JAILBREAK · NO BOOTLOADER UNLOCK · NO CUSTOM ROM · NO FIRMWARE MODIFICATION · NO ADDITIONAL HARDWARE REQUIRED.

Android mobile/AAOS đã build APK debug trên Windows, Kotlin unit tests và lint đã chạy.
Hai APK đã xác minh chữ ký debug được lưu cục bộ trong `artifacts/` (không đưa vào Git), kèm [SHA-256 đã kiểm chứng](evidence/artifact-SHA256SUMS.txt).
Trên GitHub, mở [Actions](https://github.com/tungnv107/cartube/actions), chọn lần chạy thành công và tải artifact `android-debug-and-reports` để lấy APK do CI build.
APK từ CI dùng chữ ký debug của runner và có checksum riêng; không dùng checksum bản build cục bộ để đối chiếu APK từ CI.
PoC AAOS đã phát clip tự tạo và video mẫu YouTube bằng IFrame chính thức trên emulator.
Kiểm thử dừng khi bị hạn chế/chuyển nền, không tự phát lại và SQLite migration/lưu/xóa đã PASS.
Emulator điện thoại đã PASS nhận share link, yêu thích, tải HTTPS YouTube, chuyển/đóng tab, kích thước iframe và hủy WebView khi ra nền.
Video mẫu YouTube đã phát thực, vào/thoát fullscreen và không tự resume sau khi ra nền.
Đây không phải chứng nhận xe thật. [Báo cáo PoC và ảnh thực tế](docs/POC_RESULTS.md).
iOS Mobile đã build thành công cho Simulator và đạt 4 Swift core tests trên macOS CI; chưa kiểm thử runtime iPhone hoặc ký IPA/TestFlight. CarPlay YouTube OFF;
Android Auto video Unsupported. Mazda CX-5 2024 màn hình nguyên bản + iOS 27.2.1 chưa được xác minh Video in Car.
Xem [test matrix](docs/TEST_MATRIX.md), [compatibility](docs/STOCK_DEVICE_COMPATIBILITY.md) và [limitations](docs/KNOWN_LIMITATIONS.md).

## Chạy kiểm thử/build

```powershell
npm run build:web
npm test
npm run verify
pwsh -File scripts/build-android.ps1
# Khi các emulator chính thức đã khởi động (5554 AAOS, 5556 phone):
pwsh -File scripts/run-android-instrumentation.ps1 -Target Automotive
pwsh -File scripts/run-android-instrumentation.ps1 -Target Phone
```

Yêu cầu: Node 22+ (đã dùng 24.18.0), Temurin JDK 17.0.21.1, Gradle wrapper 8.13,
AGP 8.13.2, Kotlin 2.2.21, compile/target SDK36, build-tools35.0.0. Máy này dùng toolchain cục bộ `.tools/`.
Compose BOM2025.10.01, AndroidX WebKit1.14.0, Media3 1.8.0; phiên bản được pin và build thực tế,
không tuyên bố là phiên bản thư viện mới nhất.

APK debug:

- `apps/android/app-mobile/build/outputs/apk/debug/app-mobile-debug.apk`
- `apps/android/app-automotive-video/build/outputs/apk/debug/app-automotive-video-debug.apk`

Đây là artifact phát triển, chưa ký phát hành. APK AAOS không biến điện thoại hoặc Mazda Connect thành AAOS.
End user dùng App Store/TestFlight, Google Play hoặc APK production ký hợp lệ qua luồng cài thông thường;
không yêu cầu ADB/Developer Mode/root/jailbreak trong sản phẩm phát hành.

## iOS

Trên Mac: mở `apps/ios/CarTube.xcodeproj`, chọn scheme `Mobile` và simulator.
`swift test` trong `apps/ios` kiểm thử core. Scheme `CarPlay` cần SDK27 và entitlement/profile Apple cấp.
Không giả quyền ký. Người dùng cuối không cần tài khoản Apple Developer để dùng app đã phát hành;
nhà phát hành cần membership/phê duyệt phù hợp. [Release guide](docs/RELEASE_GUIDE.md).

## Hiện có trong source

- Official YouTube IFrame, parse video/shorts/live/embed/playlist, origin/app identity, lỗi nhúng, không autoplay/background.
- Native mobile home, favorites, recent, settings Việt/Anh, theme, local deletion; Android nhận share intent.
- Phone-only HTTPS browser với navigation, tabs, bookmarks/history và WebView tách khỏi bridge player.
- AAOS riêng, restriction manager chính thức, lifecycle shutdown, clip PoC tự tạo có hình/âm thanh.
- iOS AVKit PoC và CarPlay diagnostic scene có điều kiện; không tuyên bố CarPlay playback hoạt động.

Không có key bắt buộc cho dán link, không fake trending, không extractor/download/proxy video.
Browser private mode, API search/backend, iOS share extension và AAOS browser chưa được triển khai.

Tài liệu chính: [Implementation plan](IMPLEMENTATION_PLAN.md), [architecture](docs/ARCHITECTURE.md),
[platform feasibility](docs/PLATFORM_FEASIBILITY.md), [safety](docs/SAFETY_MODEL.md), [privacy](docs/API_AND_PRIVACY.md).
CI chạy kiểm thử web/contracts, build/lint Android và build iOS Simulator khi push hoặc tạo pull request.
Xem kết quả thực tế tại [GitHub Actions](https://github.com/tungnv107/cartube/actions); workflow không ký/phát hành iOS và không tự deploy sản phẩm.
[Lần chạy đã xác minh](https://github.com/tungnv107/cartube/actions/runs/49227008932): cả ba job PASS, source commit `5627e8c`; [bằng chứng CI](evidence/github-ci.json).
