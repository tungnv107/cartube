# CarTube — quy tắc dự án

## Quy tắc người dùng (giữ nguyên hiệu lực)

- Làm đúng và đủ yêu cầu; kiểm chứng thực tế trước khi bàn giao.
- Không tự publish/deploy/push nếu chưa được yêu cầu rõ.
- Không dùng skill `visualize` hoặc `sites` trừ khi được yêu cầu đích danh.
- Không mở/điều khiển trình duyệt nếu chưa được đồng ý; đưa URL trước khi xin phép.
- Lập ca kiểm thử trước UI; gom thao tác đã đủ thông tin, chỉ đọc DOM liên quan, không xuất base64 lớn; không báo tiết kiệm quota khi chưa đo.

## Invariants P0

Stock device only: NO ROOT, NO JAILBREAK, NO BOOTLOADER UNLOCK, NO CUSTOM ROM,
NO FIRMWARE MODIFICATION, NO ADDITIONAL HARDWARE REQUIRED.
Không thêm private API, privileged permission, giả entitlement, giả category, GPS/gear/manual unlock,
stream extraction, ad blocking, background YouTube hay phương án vượt safety.

Automotive capability khác permission. Unknown => deny. Restriction/lifecycle/route loss
phải hủy pending playback và giải phóng player, không tự resume. Fake chỉ ở test.
Android Auto video adapter luôn Unsupported cho tới khi public SDK/policy và thực nghiệm đủ.
Không đánh dấu PASS cho emulator/device/vehicle nếu chưa chạy đúng môi trường.

## Thực hiện

- Native Kotlin/Compose và SwiftUI; domain tách platform. Chạy test sau thay đổi core.
- `npm test`: contracts/web/security. `scripts/build-android.ps1`: native test/lint/APK.
- Không đưa keys, provisioning hoặc dữ liệu riêng tư vào log/repo.
- Cập nhật IMPLEMENTATION_PLAN.md, docs/TEST_MATRIX.md và evidence sau kiểm thử thực tế.
- iOS cần macOS/Xcode; Windows không phải evidence iOS build.
