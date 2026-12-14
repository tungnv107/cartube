# CarTube PoC — 2026-12-14

## Kết luận có bằng chứng

**AAOS emulator: phát được video. Mazda CX-5 2024: chưa chứng minh được.**

1. Cài APK `com.cartube.automotive` vào image Google Android Automotive 36.1 x86_64 revision 2,
   emulator 37.3.10, Android 16, WHPX. Không root, không sửa image, không tắt UX restrictions.
2. Clip 8 giây do dự án tự tạo được giải mã bằng Media3. Instrumentation xác nhận `isPlaying`,
   vị trí vượt 200 ms và track hình có kích thước khác 0. Đây là clip chẩn đoán, không phải YouTube.
3. Mở sample `https://youtu.be/M7lc1UVf-VE` qua official IFrame API. Người kiểm thử nhấn nút Play thật;
   player hiển thị tiến độ 0:03 / 22:23. Không tải xuống hay trích xuất stream.
4. Gửi trạng thái `drive` qua lệnh mô phỏng chính thức của car service trên emulator đã kiểm tra `ro.kernel.qemu=1`.
   Ứng dụng nhận Restricted, giải phóng player. Trở về `park` chỉ trở lại Home, không tự phát lại.
5. Emulator điện thoại Android 36 Google APIs đã chạy kiểm thử share link, favorite, background teardown,
   tải trang YouTube Terms qua HTTPS và đổi/đóng tab. Đây là các ca riêng, không suy diễn phát YouTube từ việc tạo WebView.

## Ảnh và kết quả gốc

- [Clip tự tạo đang chạy](../evidence/aaos-poc-playing.png)
- [YouTube chính thức đang chạy](../evidence/aaos-youtube-playing.png)
- [Bản cuối đang phát trên AAOS 1920×1080](../evidence/aaos-large-playing.png)
- [Màn hình khóa do chính AAOS khi đang lái](../evidence/aaos-large-restricted.png)
- [Phát mẫu trên AAOS 800×480](../evidence/aaos-small-playing.png)
- [YouTube trên điện thoại](../evidence/mobile-youtube-playing.png)
- [Fullscreen native trên điện thoại](../evidence/mobile-fullscreen-active.png)
- [Điện thoại trở lại Home sau khi ra nền](../evidence/mobile-returned.xml)
- [YouTube đã bị đóng khi Restricted](../evidence/aaos-youtube-restricted.png)
- [Home sau khi trở lại park](../evidence/aaos-youtube-returned.xml)
- [AAOS instrumentation](../evidence/android-instrumentation.log)
- [Điện thoại instrumentation](../evidence/mobile-instrumentation.log)
- [JUnit](../evidence/junit)

Không có ca nghe âm thanh qua loa thật: emulator được khởi động `-no-audio`.
Kiểm thử xác nhận trạng thái native player và việc giải phóng WebView; chưa đo audio output trên thiết bị thật.
Ảnh ở đây được chụp từ emulator thực, không phải mockup. Bố cục một số ảnh là trước lần chỉnh UI thích ứng sau đó;
`aaos-large-playing.png` và `mobile-youtube-playing.png` được chụp với bản APK cuối đã xác minh chữ ký.

## Những lỗi đã phát hiện

- Khai báo runtime shared library `android.car` làm APK không cài được vào image có car API trên boot classpath.
  Bỏ khai báo manifest này, giữ compile library chính thức; cài lại thành công.
- Khi dừng clip do mất quyền, UI từng còn trang trống. Sửa teardown để trở lại Home; ca an toàn chạy lại đạt.
- Test HTTPS ban đầu phụ thuộc chữ `Example Domain`, trong khi trang thật đã đổi nội dung.
  WebView vẫn tải được trang; chuyển ca smoke sang YouTube Terms và kiểm tra body thực.
- Iframe chỉ cao 200 px trong WebView 514 px. Sửa native WebView `MATCH_PARENT`, CSS wrapper
  và đồng bộ kích thước qua official IFrame `setSize`. Kiểm thử đọc bounding rect của iframe trong
  HTML do dự án sở hữu đã chạy lại đạt; không inject vào tài liệu bên trong YouTube.

## Blocker của xe mục tiêu

Người dùng cung cấp Mazda CX-5 2024 màn hình nguyên bản, iOS 27.2.1; chưa xác định Video in Car/AirPlay.
Máy local là Windows; iOS Mobile đã build cho Simulator và đạt 4 Swift core tests trên macOS GitHub Actions.
Chưa có provisioning CarPlay, kiểm thử runtime iOS hay kết nối xe thật trong môi trường này.
Apple Developer membership không tự cấp tính năng Video in Car cho head unit.
APK AAOS không cài thành ứng dụng CarPlay và không biến Mazda Connect thành Android Automotive OS.

Các ca bắt buộc còn lại và mức xác minh nằm trong [TEST_MATRIX](TEST_MATRIX.md).
