# Cài CarTube lên iPhone từ Windows

Đã nhận thiết bị USB `iPhone15,3`, iOS `27.2.1`. Chưa có IPA đã ký hoặc kiểm chứng cài đặt.
Ứng dụng iPhone dùng target `Mobile`, App ID dự kiến `com.tungnv107.cartube`, không xin entitlement CarPlay.

## Chứng chỉ và thiết bị

Với Apple Developer Program trả phí, tạo Apple Distribution certificate từ CSR local,
đăng ký App ID và UDID iPhone, rồi tạo profile **Ad Hoc** chứa đúng thiết bị này.
CSR/private key và thông tin thiết bị nằm trong `artifacts/ios-signing/`, được loại khỏi Git.
Không đưa private key, password, profile hoặc UDID vào commit/issue/chat.

Nguồn Apple: [CSR](https://developer.apple.com/help/account/certificates/create-a-certificate-signing-request/),
[đăng ký thiết bị](https://developer.apple.com/help/account/devices/register-a-single-device/),
[Ad Hoc provisioning](https://developer.apple.com/help/account/provisioning-profiles/create-an-ad-hoc-provisioning-profile/).

## Build trên macOS CI

Workflow thủ công `.github/workflows/ios-iphone.yml` có hai chế độ:

- `unsigned-device`: archive Release cho `iphoneos` để kiểm tra build; **không xuất IPA cài được**.
- `ad-hoc`: kiểm tra profile, ký bằng chứng chỉ thật, xuất IPA và SHA-256; cần bốn repository secrets:
  `IOS_DISTRIBUTION_P12_BASE64`, `IOS_DISTRIBUTION_P12_PASSWORD`,
  `IOS_ADHOC_PROFILE_BASE64`, `IOS_TARGET_UDID`.

Profile phải còn hạn, khớp chính xác App ID/team và chứa UDID đích; development/wildcard/enterprise/CarPlay profile bị từ chối.
Signing material được xóa khỏi runner khi job kết thúc. IPA Ad Hoc chứa provisioning của thiết bị đã đăng ký;
không đưa IPA này lên GitHub Release công khai. Artifact CI chỉ giữ 7 ngày; việc truy cập tuân theo quyền repository.

## Cài và kiểm chứng

Công cụ USB local: `.tools/ios-usb/venv/Scripts/python.exe -m pymobiledevice3` (phiên bản 11.76.0).
Công cụ này là bên thứ ba, dùng driver Apple/iTunes hiện có; không thay đổi firmware hay bỏ qua kiểm tra chữ ký.
Sau khi có IPA đã ký, kiểm tra checksum và profile, chọn đúng UDID rồi dùng `apps install`.
Người dùng tự mở khóa/Trust máy tính và bật Developer Mode nếu iOS yêu cầu theo luồng chuẩn.
Sau cài cần xác minh app xuất hiện, bundle/version đúng và thử UI/player trên iPhone.

Build thành công hoặc USB nhìn thấy thiết bị không phải bằng chứng ứng dụng đã cài/chạy.
Không đăng App Store/TestFlight trong workflow này; các luồng đó cần App Store Connect và kiểm tra phát hành riêng.
