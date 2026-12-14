# Bàn giao CarTube PoC — 14/12/2026

Đã triển khai source native Android/iOS, player web chung, contracts, tài liệu và pipeline build/test.
Đây là bản phát triển có PoC thực trên emulator, **chưa phải sản phẩm đã hoàn thiện/nghiệm thu trên Mazda hoặc iPhone**.

## Có thể kiểm tra ngay

- APK local: `artifacts/CarTube-mobile-0.1.0-debug.apk` và `artifacts/CarTube-aaos-0.1.0-debug.apk` (không đưa vào Git).
- APK CI: tải `android-debug-and-reports` từ lần chạy Android thành công tại [GitHub Actions](https://github.com/tungnv107/cartube/actions).
- [SHA-256 bản local](evidence/artifact-SHA256SUMS.txt) và [manifest artifact](evidence/artifact-manifest.json); bản CI có chữ ký debug/checksum riêng.
- [Bằng chứng PoC](docs/POC_RESULTS.md) và [ma trận kiểm thử](docs/TEST_MATRIX.md)

Hai APK ký debug đã qua `apksigner verify`. 10 Kotlin unit tests, 9 Node tests và 5 native instrumentation
tests đã đạt. Lint hai app: 0 lỗi, 4 cảnh báo cập nhật dependency kiểm thử mỗi app.
YouTube mẫu phát bằng official IFrame trên phone/AAOS emulator; phone fullscreen vào/thoát được;
AAOS dừng khi bị hạn chế và không tự resume. Các mức xác minh này không phải kiểm thử xe thật.
iOS Mobile đã build thành công cho Simulator trên macOS CI và đạt 4 Swift core tests: [bằng chứng](evidence/ios-ci-summary.log).
Cả ba job web/contracts, Android và iOS đã PASS tại [GitHub Actions](https://github.com/tungnv107/cartube/actions/runs/49227008932), source commit `5627e8c`; [kết quả và artifact](evidence/github-ci.json).

## Phần chưa nghiệm thu

- iOS: chưa kiểm thử UI/playback runtime hoặc cài iPhone thật; chưa có IPA đã ký/TestFlight. CI build Simulator không phải bản cài iPhone.
- Mazda CX-5 2024 màn hình nguyên bản + iOS 27.2.1: Video in Car chưa được xác nhận, chưa thử trên xe.
- CarPlay: diagnostic scene có điều kiện; chưa có entitlement/profile được Apple cấp; YouTube route OFF.
- Android Auto projection: video adapter Unsupported; APK AAOS không thay đổi khả năng của Mazda Connect/CarPlay.
- Còn iOS share extension, private browser sessions, QA đầy đủ cho accessibility/rotary/rotation/provider errors,
  production signing và store review. Xem [Known limitations](docs/KNOWN_LIMITATIONS.md).

End user không cần tài khoản Apple Developer riêng để dùng app App Store. Việc phát hành/TestFlight và xin
quyền CarPlay cần membership, provisioning/phê duyệt phù hợp của nhà phát hành; membership không tự thêm
Video in Car cho xe. Nguồn chính thức nằm trong [Platform feasibility](docs/PLATFORM_FEASIBILITY.md).

Đã push source lên [tungnv107/cartube](https://github.com/tungnv107/cartube) theo yêu cầu; chưa phát hành store/deploy sản phẩm. Không root/jailbreak, sửa firmware hoặc tắt cơ chế an toàn.
Các milestone chưa đạt vẫn để mở trong [Implementation plan](IMPLEMENTATION_PLAN.md).
