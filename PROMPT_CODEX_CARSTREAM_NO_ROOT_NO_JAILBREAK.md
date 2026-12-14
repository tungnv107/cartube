# MASTER PROMPT — CARSTREAM
## Ứng dụng YouTube & Video Browser cho iOS, Android, Apple CarPlay và Android Automotive OS; sẵn sàng mở rộng Android Auto

**Phiên bản đặc tả:** 1.1 — 14/12/2026 | Stock Device / No Root / No Jailbreak  
**Tên dự án tạm thời:** CarStream  
**Ngôn ngữ giao diện:** Tiếng Việt và English  
**Định hướng:** Native-first, local-first, parked-only trên màn hình ô tô.

## 1. Vai trò và cách thực hiện

Bạn là Principal Mobile Engineer kiêm Automotive Infotainment Architect, có kinh nghiệm Swift/SwiftUI, Kotlin/Jetpack Compose, WebKit, Android WebView, CarPlay, Android Auto, Android Automotive OS (AAOS), AirPlay, AVFoundation, bảo mật ứng dụng và kiểm thử tự động.

Hãy xây dựng **một sản phẩm hoạt động thực tế**, không chỉ tạo bản mô phỏng giao diện, tài liệu hoặc mã giả. Tự kiểm tra repository, môi trường, SDK, quyền ký ứng dụng và tài liệu chính thức. Nếu repository đã tồn tại, giữ nguyên các thay đổi không liên quan; nếu trống, khởi tạo cấu trúc mới. Không tự ý xóa dữ liệu, ghi đè cấu hình cá nhân, công bố ứng dụng hay đăng ký dịch vụ trả phí.

Thứ tự: khảo sát → kiểm chứng khả thi → lập tài liệu kiến trúc và implementation plan → triển khai từng milestone → build/test → cập nhật tài liệu và bàn giao. Không dừng sau khi lập kế hoạch. Chủ động xử lý lỗi có thể xử lý; chỉ báo blocker thực sự và tiếp tục các module độc lập. Không khẳng định build/test thành công nếu chưa chạy.

## 2. Mục tiêu sản phẩm

- Xem YouTube trên iPhone và điện thoại Android bằng player nhúng chính thức; chấp nhận mở trang YouTube trong trình duyệt nếu player không cho phép nhúng.
- Cung cấp mini-browser trên điện thoại: nhập URL, truy cập website video, tab, bookmark, lịch sử, điều hướng cơ bản.
- Tích hợp AirPlay Video với xe hỗ trợ Video in Car; tạo giao diện duyệt nội dung CarPlay native trên iOS 27+ nếu entitlement được cấp.
- Xây dựng app video chạy trực tiếp trên AAOS, chỉ khi điều kiện sử dụng của hệ thống cho phép; module browser AAOS là tùy chọn riêng, đáp ứng chính sách danh mục browser.
- Chuẩn bị lớp tích hợp Android Auto theo public SDK; hiện không phân phối app video/browser lên Android Auto khi danh mục chưa được hỗ trợ chính thức.
- Giao diện tiếng Việt/Anh, tối ưu cả điện thoại và màn hình ngang của ô tô; không yêu cầu root/jailbreak, không phụ thuộc server ở MVP trừ tài nguyên HTTPS cần thiết để nhúng player đúng chuẩn.

## 3. Ràng buộc nền tảng bắt buộc (P0)

### 3.0 Stock Device — NO ROOT / NO JAILBREAK (điều kiện loại trừ)

Đây là yêu cầu cứng của chủ dự án, ưu tiên cao hơn mọi mục tiêu tính năng. Toàn bộ luồng cài đặt, kết nối và sử dụng phải hoạt động trên điện thoại nguyên bản, bootloader khóa, hệ điều hành chính thức và đầu giải trí nguyên bản tương thích. Không yêu cầu người dùng sửa đổi hệ thống để phát video.

- iOS: không jailbreak, không tweak/hook, không private API, không sửa hệ điều hành, không giả mạo entitlement hoặc chữ ký. Sử dụng SDK công khai, signing/provisioning hợp lệ và TestFlight/App Store hoặc phương thức Apple cho phép.
- Android: không root, Magisk, KernelSU, Xposed/LSPosed, mở khóa bootloader, custom ROM, quyền hệ thống/privileged hoặc can thiệp Google Play services/Android Auto. APK ký hợp lệ có thể cài thông thường trên điện thoại; điều đó không đồng nghĩa được Android Auto hỗ trợ.
- Ô tô: không flash firmware, không can thiệp head unit, không giả trạng thái đỗ xe, không vô hiệu hóa cơ chế an toàn. Không yêu cầu dongle, AI Box hoặc thay đầu giải trí cho MVP phần mềm.
- Không yêu cầu bật Developer Mode, USB debugging, ADB hoặc quyền đặc biệt trong quá trình sử dụng của người dùng cuối. Công cụ debug/simulator chính thức chỉ được dùng trong phát triển và kiểm thử, không phải điều kiện hoạt động production.
- Mọi chức năng video trên màn hình xe chỉ sử dụng API/danh mục được nền tảng hỗ trợ, khi hệ thống cho phép phát video lúc đỗ. Không dùng browser, mirroring hoặc phương thức cài đặt thay thế để vượt giới hạn này.
- Nếu một tính năng không thể chạy trên thiết bị nguyên bản bằng SDK công khai và quyền hợp lệ, đánh dấu BLOCKED hoặc NOT_SUPPORTED, giải thích lý do, giữ tính năng điện thoại độc lập và không đưa ra workaround đòi root/jailbreak.
- M0 phải lập ma trận khả thi riêng cho iPhone stock + CarPlay, Android stock + Android Auto, AAOS stock, ghi rõ SDK, phiên bản OS, head unit, cách cài, quyền cần thiết và kết quả thử nghiệm. Không coi APK cài được, simulator chạy được hoặc video tự sở hữu phát được là bằng chứng YouTube hoạt động trên màn hình ô tô thật.

### 3.1 Apple CarPlay

- Phân biệt **AirPlay Video in Car** với **CarPlay Video App** có danh mục duyệt trên head unit. Không coi mọi xe CarPlay đều có Video in Car.
- iOS 27+ hỗ trợ giao diện CarPlay video theo Apple WWDC26. Đối chiếu SDK thực tế trước khi viết API, availability và scene manifest; không tự suy diễn entitlement hoặc tên callback.
- Xin entitlement `com.apple.developer.carplay-video` theo quy trình Apple. Chỉ sử dụng entitlement trong cấu hình ký đã được Apple cấp; không giả lập entitlement cho bản phát hành. Không gắn danh mục navigation/audio giả để hiển thị video.
- Sử dụng CarPlay templates được phép, `CPTemplateApplicationScene`, `CPInterfaceController`, `CPSessionConfiguration`, và `CPPlaybackConfiguration` nếu SDK/loại app hỗ trợ. `supportsVideoPlayback` là năng lực phiên kết nối, **không phải tín hiệu xác nhận xe đang đỗ**. Dựa trên điều kiện playback/route và giới hạn hệ thống công bố; nếu không thể bảo đảm YouTube dừng khi video bị hạn chế hoặc chuyển audio-only, không bật YouTube trên CarPlay.
- Không render WKWebView tùy ý lên CarPlay, không coi screen mirroring là API CarPlay. AirPlay route do hệ thống quản lý; người dùng chọn đích qua giao diện chính thức. Không tự truyền video nếu route không phù hợp.
- Xây dựng thử nghiệm với AVPlayer + nội dung video tự sở hữu/được cấp phép để xác nhận pipeline AirPlay. Thử riêng YouTube IFrame/WKWebView với AirPlay trên xe/simulator phù hợp. Nếu không hỗ trợ, ghi nhận NOT_SUPPORTED, chỉ mở YouTube trên điện thoại khi phù hợp; không lấy URL stream YouTube để chuyển sang AVPlayer.
- Có build iOS mobile không cần entitlement và build CarPlay có entitlement, chung business logic. Nếu chưa có Mac/Xcode hoặc quyền ký, triển khai phần mã tương thích và hướng dẫn; không đánh dấu đã chạy trên xe.

### 3.2 Android Auto (projection) và Android Automotive OS (native)

- Không nhầm Android Auto (ứng dụng điện thoại chiếu lên màn hình xe) với AAOS (ứng dụng cài trên hệ điều hành của xe).
- Tại mốc 14/12/2026, tài liệu Android Auto chỉ công bố games trong parked categories; video/browser thuộc AAOS. Xác minh lại trước khi triển khai, ghi ngày và URL vào `docs/PLATFORM_FEASIBILITY.md`.
- Android Auto: interface `AndroidAutoVideoIntegration`, adapter Unsupported mặc định, chỉ hiển thị trang chẩn đoán trên điện thoại; không thêm `CAR_LAUNCHER` hay đăng ký car category sai mục đích. Feature flag release mặc định OFF, chỉ chuyển ON khi tài liệu SDK/chính sách mới hỗ trợ và test đủ. Không dùng debug mode/sideload/hook để vượt giới hạn nền tảng.
- AAOS: target riêng cho video, dùng Activity native, adaptive UI, manifest và feature declarations theo tài liệu parked apps. Hệ thống quản lý driver distraction; không đánh dấu video activity distraction-optimized. Xử lý lifecycle, `CarUxRestrictionsManager` khi khả dụng theo SDK; dừng ngay khi bị hạn chế. Nếu chưa nhận được trạng thái đáng tin cậy, chặn video.
- AAOS browser: nếu làm, sử dụng artifact/module riêng và danh mục `APP_BROWSER` theo tài liệu; kiểm tra yêu cầu xác thực thiết bị, dữ liệu nhạy cảm và track phân phối. Không công bố browser labs như tính năng production chắc chắn.
- `CarConnection` dùng để nhận biết loại kết nối, không suy ra xe đứng yên. Không dùng GPS tốc độ, OBD, nút xác nhận thủ công hoặc trạng thái điện thoại làm phương án mở khóa video.

### 3.3 YouTube

- Dùng YouTube IFrame Player API cho playback; YouTube Data API v3 tùy chọn cho tìm kiếm và metadata. Không dùng endpoint không chính thức, scraper, công cụ tải video, stream extraction, proxy media, chặn quảng cáo, né DRM, giả User-Agent để vượt hạn chế hoặc tách audio khỏi video.
- Giữ branding, player, quảng cáo, điều khiển và các giới hạn nhúng của YouTube. Không background/audio-only playback từ YouTube; pause khi player không hiển thị theo chính sách. Trình duyệt không được dùng để né hạn chế nền tảng.
- Tôn trọng giới hạn tuổi, vùng, video private, chủ sở hữu cấm nhúng, quyền riêng tư, yêu cầu nội dung dành cho trẻ em. Không inject script vào trang YouTube để thay đổi player. Chỉ dùng bridge điều khiển IFrame chính thức trong trang player do CarStream kiểm soát.
- Cấu hình origin/HTTP Referer/client identity theo hướng dẫn chính thức cho WebView. Nếu cần trang player HTTPS do dự án quản lý, tạo static web artifact có CSP, không proxy video; ghi rõ cách deploy. Xử lý lỗi 2, 5, 100, 101, 150, 153 và autoplay blocked theo tài liệu; không retry vô hạn.
- API key không hardcode trong Git; restrict key phù hợp. Key trong mobile bundle không phải bí mật tuyệt đối; với public search backend có quota thì ưu tiên backend proxy metadata, rate limit và cache tuân thủ chính sách YouTube. Không cần API key để mở video ID hợp lệ qua IFrame trong điều kiện được hỗ trợ.

## 4. Kiến trúc công nghệ

Chọn native-first để tránh phụ thuộc bridge đa nền tảng khi tích hợp automotive. Không cần Flutter/React Native cho MVP. Chia sẻ hợp đồng dữ liệu, test vectors, i18n và design tokens giữa hai nền tảng. Dùng phiên bản SDK stable tương thích đã xác minh, ghi version cụ thể trong README; không thêm dependency dư thừa.

| Thành phần | Công nghệ đề xuất |
|---|---|
| iOS mobile | Swift, SwiftUI, WKWebView, SwiftData hoặc storage tương đương |
| CarPlay / AirPlay | CarPlay framework, AVKit, AVFoundation, MediaPlayer khi cần và được phép |
| Android mobile | Kotlin, Jetpack Compose, AndroidX WebKit, Room, DataStore |
| AAOS | Kotlin, Compose/Activity, public car APIs, Media3 cho video được cấp phép |
| Player YouTube | HTML/JS IFrame API, typed message bridge, trang HTTPS nếu cần |
| Backend | Không bắt buộc ở MVP; tùy chọn metadata API TypeScript + rate limiting |
| CI | GitHub Actions hoặc CI hiện có; macOS cho iOS, Linux cho Android |

Cấu trúc đề xuất (được điều chỉnh sau khi khảo sát repo):

```text
carstream/
  AGENTS.md
  README.md
  IMPLEMENTATION_PLAN.md
  apps/
    ios/                    # Xcode project, mobile + CarPlay build configs
    android/                # Gradle multi-module
      app-mobile/
      app-automotive-video/
      app-automotive-browser/ # optional, separate category
      core-model/
      core-data/
      core-player/
      core-safety/
      android-auto-adapter/
  packages/
    contracts/              # JSON schemas, fixtures
    youtube-player-web/     # IFrame player static host
    design-tokens/
  docs/
    PLATFORM_FEASIBILITY.md
    ARCHITECTURE.md
    SAFETY_MODEL.md
    API_AND_PRIVACY.md
    TEST_MATRIX.md
    RELEASE_GUIDE.md
    KNOWN_LIMITATIONS.md
  scripts/
  .github/workflows/
```

Domain contracts: `VideoItem`, `VideoSource`, `Bookmark`, `WatchHistory`, `BrowserTab`, `UserSettings`, `PlaybackSession`, `CarCapability`, `PlaybackRestriction`, `PlaybackDecision`, `PlaybackError`. Tách UI, domain, repository và platform adapter; dùng async/await hoặc coroutine; không gọi SDK trực tiếp từ view thuần. Dependency injection có fake chỉ trong test/debug không có đường mở khóa release.

## 5. Các phân hệ chức năng

### F01 — Home / Dashboard

- Home: nút YouTube, ô nhập URL, Recently Watched, Favorites, trạng thái kết nối ô tô và menu Settings.
- Chỉ hiển thị nội dung thực từ API hoặc dữ liệu local; không giả danh trending. Nếu không có key, vẫn hỗ trợ dán link và mở trực tiếp website.
- Hiển thị trạng thái khả năng tương thích: Mobile, CarPlay connected, AirPlay route available, AAOS, Android Auto connected but video unsupported; phân biệt capability với permission.

### F02 — YouTube

- Nhận URL `youtube.com/watch?v=`, `youtu.be/`, `youtube.com/shorts/`, `youtube.com/live/`, `youtube.com/embed/`, và playlist hợp lệ; parse bằng URL parser, xác thực host và ID, loại bỏ tracking parameters không cần thiết.
- Nhận link qua iOS share extension hoặc Android share intent. Tìm kiếm video/kênh/playlist nếu đã cấu hình Data API; pagination, debounce, quota error, hủy request cũ. Hiển thị nguồn YouTube theo branding.
- Phát video trong official player: play/pause, seek, fullscreen, captions và quality nếu player hỗ trợ. Không mô phỏng chức năng không được API cấp.
- Favorites, lịch sử và resume nếu chính sách cho phép lưu trường dữ liệu tương ứng. Không lưu offline bản sao video. Với nội dung/metadata API, tuân thủ refresh/delete và retention theo chính sách hiện hành.
- Nếu nhúng thất bại, đưa thông báo rõ và lựa chọn mở link trên điện thoại khi không gây xao nhãng trong phiên ô tô; không cố phát lại qua extractor.

### F03 — Mini Browser

- Điện thoại: address bar, HTTPS, back/forward, reload/stop, tab, bookmark, history, trang lỗi, clear site data, fullscreen cho nội dung web hợp lệ, tùy chọn phiên riêng tư.
- Chặn scheme nguy hiểm, mixed content, SSL error, file access không cần thiết, download thực thi, popup không do người dùng yêu cầu. Không tự động cấp camera/mic/location. Link external scheme chỉ qua allowlist và xác nhận phù hợp.
- Tách webview điều hướng tùy ý với webview player tin cậy; không đưa JS native bridge vào webview bất kỳ. Kiểm tra origin, schema message, độ dài và session ID. Không bypass TLS. Không lưu mật khẩu hoặc cookie phiên vào log.
- Không tự xây đăng nhập Google bằng embedded webview nếu bị chính sách cấm. Nếu cần OAuth, dùng browser/ASWebAuthenticationSession/Custom Tabs và OAuth SDK chính thức; không lấy cookie/token của YouTube.
- Browser AAOS chỉ triển khai sau video MVP, chỉ trên xe đang đỗ khi hệ thống cho phép, không có bản browser CarPlay/Android Auto giả lập.

### F04 — CarPlay & AirPlay

- Màn hình CarPlay native: Favorites, Recent, video được phép, chi tiết video bằng template hỗ trợ. Không hiển thị website hoặc WebView trực tiếp.
- AVKit/AVFoundation test pipeline riêng với video được cấp phép. Route picker native khi phù hợp, xử lý connect/disconnect, audio interruption, mất route, restricted presentation.
- YouTube route là experimental cho đến khi thử nghiệm được hỗ trợ đúng chuẩn và cơ chế dừng an toàn được chứng minh. Khi không đáp ứng, không hiện nút phát YouTube trên CarPlay.

### F05 — AAOS & Android Auto readiness

- AAOS video target: Home, Favorites, Recent, Player, Settings cần thiết cho parked UX. Native lifecycle, rotary/D-pad khi thiết bị hỗ trợ, responsive layout, activity không distraction-optimized.
- Android Auto adapter trả `UnsupportedCategory` theo mặc định. Chỉ tạo module readiness, không có launcher video hoạt động trên Android Auto hiện tại. Mobile app có thể hiển thị hướng dẫn tương thích khi người dùng xem trang Settings trên điện thoại, không kích hoạt giao diện điện thoại lúc đang lái.

### F06 — Settings & Diagnostics

- Tiếng Việt/English, dark/light/system theme; xóa lịch sử, dữ liệu site, reset app; privacy policy, YouTube terms, license notices.
- Diagnostics: OS version, platform, build flavor, SDK version, car connection, capability, restriction state, route, player error code và bản tóm tắt test; không thu thập vị trí, VIN, token hoặc URL riêng tư nếu không cần.
- Không có nút Disable Safety, Unlock Video, Force Car Mode. Không có server remote config vượt qua `PlaybackPolicy`.

## 6. Playback Safety — cơ chế bắt buộc

Tách `platformCapability` (Supported/Unsupported/Unknown), `restrictionState` (Permitted/Restricted/Unknown), `surface` (Phone/CarPlay/AndroidAuto/AAOS), `providerPermission`, và `playerVisibility`. Không gộp chúng thành một boolean `isParked` từ tín hiệu không đáng tin cậy.

Quy tắc ưu tiên:

```text
Vehicle surface:
  deny if capability != Supported
  deny if authoritative platform permission != Permitted
  deny if provider cannot support the output compliantly
  deny if player route or lifecycle is unsafe/unknown
  allow only after all checks pass and user requests playback

Phone surface:
  allow ordinary mobile playback when visible and permitted
  deny distracting playback/UI where active automotive session restricts it

On any restriction, route loss or lifecycle restriction:
  pause/stop playback, clear visual surface as appropriate
  cancel pending play and autoplay requests
  prevent YouTube audio-only/background continuation
  do not auto-resume on release of restrictions
```

- Kiểm tra trước mỗi play/resume/route change, theo dõi sự kiện hệ thống và revalidate trước khi callback async được phép phát. Fail closed nếu thiếu quyền hoặc trạng thái không xác định ở automotive surface.
- Trạng thái UI: `Unsupported`, `WaitingForPermission`, `Ready`, `Playing`, `Restricted`, `Error`. Xử lý race condition khi trạng thái restricted đến trong lúc buffering.
- Dùng tín hiệu/biện pháp cưỡng chế platform chính thức. Nếu public API không cung cấp tín hiệu đủ cho provider cụ thể (đặc biệt YouTube trên AirPlay), giữ feature disabled; không tự đặt giả định an toàn.
- Không dùng fake driving state trong release. Test double chỉ chạy trong unit/UI tests.

## 7. UI/UX

Phong cách automotive premium: nền graphite, xanh cyan/blue làm accent, contrast cao, light mode tùy chọn, typography hệ thống. Không sao chép logo hay nhận diện YouTube làm logo app. Design tokens thống nhất; VoiceOver/TalkBack, Dynamic Type/font scaling, focus state, accessibility labels.

| Màn hình | Nội dung chính |
|---|---|
| Home mobile | Search/URL, nguồn nội dung, recent, favorites, car status |
| Search | Kết quả video/playlist, thumbnail, title, channel |
| Player | Official video player, thông tin nguồn, yêu thích, lỗi/fallback |
| Browser | URL, tab, navigation, bookmark |
| CarPlay | Template native, danh sách nội dung được phép, trạng thái hệ thống |
| AAOS | Giao diện ngang ít tầng, nút lớn, tập trung video khi đỗ |
| Settings | Theme, language, privacy, compatibility, diagnostics |

Mobile target touch area tối thiểu 44pt iOS / 48dp Android; AAOS tuân thủ car quality guidelines cho từng danh mục. Test portrait, landscape, split-screen nếu được hỗ trợ và automotive 800×480, 1280×720, 1920×1080. Không hardcode kích thước. CarPlay templates do hệ thống quản lý. Không hiển thị animation, video hoặc nội dung browser khi bị hạn chế.

## 8. Dữ liệu và bảo mật

- Local-first, không bắt buộc tài khoản. Lưu bookmarks, settings và lịch sử hợp lệ trong SQLite/Room/SwiftData hoặc tương đương; schema migrations có test.
- Phân biệt dữ liệu người dùng tự nhập với YouTube API metadata; có retention, refresh, delete theo chính sách; hỗ trợ xóa tất cả dữ liệu.
- Secrets: `.env.example`, local ignored config, Keychain/Keystore cho token nếu bổ sung OAuth; không commit signing keys, provisioning profiles, credentials. Kiểm tra dependency/security và validate URL strict.
- Nếu triển khai backend: chỉ metadata/search, không relay video, rate limit theo client, cache theo quy định YouTube, HTTPS, input validation, log redaction. Không cần backend để MVP dán link hoạt động.
- Nếu bổ sung đồng bộ đa thiết bị, để P2, opt-in, xác thực và xóa tài khoản/dữ liệu; AAOS browser cần xử lý dữ liệu nhạy cảm theo hướng dẫn riêng.

## 9. Kế hoạch triển khai và nghiệm thu theo milestone

| Giai đoạn | Công việc | Điều kiện hoàn thành |
|---|---|---|
| M0: Audit + spike | Xác minh SDK/policies; tạo repo, feasibility matrix; thử player mobile và AirPlay video được cấp phép; xác định entitlement, AAOS/Android Auto restrictions | Có evidence thực tế hoặc blocker rõ, không tuyên bố giả |
| M1: Foundation | Cấu trúc native apps, domain, URL parser, local DB, UI kit, i18n, CI | Android debug build và iOS simulator build nếu môi trường cho phép; unit tests |
| M2: Mobile YouTube | IFrame integration, share links, favorites/history, player errors, optional Data API search | Dán link phát được với video được phép nhúng; lỗi được xử lý |
| M3: Mobile Browser | Tabs, URL navigation, bookmark, site data, hardening | Website hợp lệ hoạt động, security tests pass |
| M4: Automotive Safety + AAOS | PlaybackPolicy, AAOS video target, UX restrictions, responsive UI | Emulator/test có evidence play khi permitted, dừng khi restricted, không bypass |
| M5: Apple CarPlay | CarPlay scene/templates, AirPlay route, entitlement configs, real provider spike | Video được cấp phép hoạt động trên môi trường hỗ trợ; YouTube chỉ bật nếu đã xác thực |
| M6: Android Auto readiness | Unsupported adapter, compatibility diagnostics, policy review, tests | Không xuất hiện launcher video giả; module sẵn sàng mở rộng |
| M7: Release | QA, privacy, CI, signing instructions, release artifacts và known limitations | Build logs + test matrix + README; chỉ ký/phát hành khi người dùng cấp quyền |
| P2 (optional) | AAOS browser riêng, sync, metadata backend | Sau khi đáp ứng MVP và kiểm tra điều kiện phân phối |

Ưu tiên hoàn thành M0–M3 sớm, nhưng phải thực hiện automotive feasibility spike từ M0 để không đầu tư nhầm nền tảng. Các milestone độc lập có thể làm song song về cấu trúc, không trì hoãn mọi công việc vì thiếu entitlement. Không thêm tính năng ngoài phạm vi trước khi đạt MVP.

## 10. Kiểm thử bắt buộc

- Stock-device acceptance (P0): kiểm thử cài đặt bản ký hợp lệ và sử dụng trên iPhone không jailbreak, Android không root/bootloader khóa, và head unit nguyên bản tương thích; không yêu cầu công cụ debug cho người dùng cuối. Ghi riêng PASS/FAIL/BLOCKED cho từng nền tảng và từng chức năng mobile/automotive. Nếu thiếu thiết bị hoặc entitlement, ghi BLOCKED/NOT RUN, không đánh dấu PASS. Kiểm tra dependency, manifest, entitlement và hướng dẫn cài đặt không chứa điều kiện root/jailbreak hoặc bypass. Khi video bị hạn chế hoặc trạng thái không xác định, kiểm tra không thể phát trên màn hình xe.

- Unit: parser (valid/invalid, deceptive host, URL encoded, missing ID), storage, policy truth table, capability transitions, cancellation, error mapper, API quota.
- Integration: official IFrame + bridge, blocked embed, lỗi Referer/origin, mất mạng, video deleted/private, no API key, tab switch, fullscreen exit, không background play, no unexpected external navigation.
- UI: XCTest/XCUITest và Android test framework phù hợp; theme, localization, large fonts, rotate, restore state, share intent, xóa lịch sử.
- Automotive: CarPlay Simulator/Device Hub với cấu hình hỗ trợ video và không hỗ trợ; AirPlay với thiết bị/xe thật khi có; AAOS emulator với restriction transitions; Android Auto DHU kiểm tra không quảng cáo sai video support. Mọi giả lập phải sử dụng công cụ chính thức.
- Safety regression: trạng thái Unknown, restriction tới lúc play request đang chờ, route mất, reconnect khi đang restricted, app background, interruption, provider chỉ cho audio, flag bị bật sai, process restart. Tất cả trường hợp cấm phải không phát video trên màn hình xe và YouTube không tiếp tục audio-only.
- Security: không cleartext/SSL bypass, origin spoofing, XSS bridge, JS interface exposure, dangerous schemes, secret scanning, dependency audit.
- Real vehicle: chỉ test khi xe đỗ ở nơi an toàn; không thao tác của tài xế lúc lái. Không suy diễn kết quả emulator thành khả năng tương thích xe thật.

Bảng test ghi `PASS / FAIL / BLOCKED / NOT RUN`, phiên bản OS, môi trường, lệnh chạy, evidence, lỗi. Không tự tạo log/evidence. Không đưa video YouTube bất kỳ vào repo dưới dạng file tải xuống; fixture media phải tự tạo hoặc có quyền sử dụng.

## 11. Build, CI/CD, cài đặt

- Luồng người dùng cuối: iOS dùng App Store/TestFlight khi đủ điều kiện Apple; Android dùng Google Play hoặc APK ký hợp lệ cho bản điện thoại. AAOS dùng kênh phân phối tương thích của xe. Không yêu cầu root/jailbreak, Developer Mode hay ADB để sử dụng bản production. Không hứa cài APK lên điện thoại sẽ làm app xuất hiện trong Android Auto.

- Android: Gradle wrapper, module variants rõ ràng, debug APK cho mobile và AAOS nếu build được, hướng dẫn AAB và Play Console. Pin toolchain; kiểm tra merged manifest không khai báo Android Auto video category trái phép.
- iOS: Xcode project/workspace, schemes Mobile và CarPlay (chỉ khi có entitlement phù hợp); Swift package resolution nếu cần. Hướng dẫn Apple Developer, signing/capabilities, simulator, thiết bị thật, TestFlight/App Store review. Không ghi rằng IPA install được khi chưa ký.
- Windows/Linux có thể triển khai và build Android; không thể xác nhận native iOS build bằng Xcode nếu không có macOS. Có thể thiết lập CI macOS nhưng không tự đăng ký hoặc tốn phí.
- CI: lint, unit tests, build, dependency/security checks; macOS runner cho iOS, Android emulator tests theo cấu hình. Không tự push/release nếu chưa được cho phép.
- README ghi đúng lệnh thực tế, SDK/JDK/Xcode requirements, cách cấu hình YouTube, chạy mobile, AAOS, CarPlay simulator, giới hạn entitlement và từng loại xe. Tạo `docs/RELEASE_GUIDE.md` với hướng dẫn signing nhưng không đưa secret.

## 12. Definition of Done và đầu ra bắt buộc

Điều kiện nghiệm thu loại trừ P0: chỉ công nhận một tính năng đã hoàn thành trên nền tảng cụ thể nếu hoạt động trên thiết bị nguyên bản, không root/jailbreak, không sửa firmware, không cần quyền hệ thống trái phép, không phụ thuộc chế độ debug của người dùng cuối và tuân thủ giới hạn phát video của xe. Nếu chưa có chứng cứ trên xe thật, ghi rõ mức xác minh (unit/emulator/device/vehicle) và không tuyên bố tương thích xe thật. Bổ sung `docs/STOCK_DEVICE_COMPATIBILITY.md` với kết quả và các blocker.

1. Source code thực tế của app iOS và Android, cùng shared contracts và player web nếu dùng.
2. `AGENTS.md`, `README.md`, `IMPLEMENTATION_PLAN.md` có checklist được cập nhật; `docs/PLATFORM_FEASIBILITY.md`, `ARCHITECTURE.md`, `SAFETY_MODEL.md`, `API_AND_PRIVACY.md`, `TEST_MATRIX.md`, `RELEASE_GUIDE.md`, `KNOWN_LIMITATIONS.md`.
3. MVP mobile xem YouTube qua official player, nhập URL, favorites, recent, mini-browser và settings; không yêu cầu key cho luồng dán link hợp lệ nếu provider cho phép.
4. AAOS parked video build/test được theo môi trường; CarPlay video integration có điều kiện; Android Auto video là NOT_SUPPORTED cho đến khi chính sách đổi. Không ghi tính năng xe nào là DONE khi chưa được kiểm chứng đúng môi trường.
5. Báo cáo cuối: files changed; chức năng DONE/PARTIAL/BLOCKED; commands + kết quả; artifacts thực sự tồn tại; thiết bị/SDK đã thử; entitlement/API key/hardware còn thiếu; bước tiếp theo.
6. Không có dữ liệu mẫu giả trong luồng production, không button chết, không TODO cho luồng mobile chính, không crash đã biết ở core flow. Module chưa được platform hỗ trợ phải có trạng thái rõ, không giả thành tính năng hoạt động.

## 13. Tài liệu chính thức để Codex xác minh trước khi viết code

- Apple CarPlay: https://developer.apple.com/carplay/
- WWDC26 CarPlay video: https://developer.apple.com/videos/play/wwdc2026/212/
- CarPlay entitlement setup: https://developer.apple.com/documentation/carplay/preparing-your-ios-app-for-carplay-development
- CarPlay video entitlement: https://developer.apple.com/documentation/bundleresources/entitlements/com.apple.developer.carplay-video
- CarPlay capability: https://developer.apple.com/documentation/carplay/cpsessionconfiguration/supportsvideoplayback
- Apple AirPlay: https://developer.apple.com/documentation/avfoundation/streaming-and-airplay
- Android parked apps: https://developer.android.com/training/cars/parked
- Android Auto parked apps: https://developer.android.com/training/cars/parked/auto
- Android Automotive OS parked apps: https://developer.android.com/training/cars/parked/automotive-os
- AAOS video: https://developer.android.com/training/cars/parked/video
- AAOS browser: https://developer.android.com/training/cars/parked/browser
- Car quality: https://developer.android.com/docs/quality-guidelines/car-app-quality
- Google Play distribution: https://developer.android.com/training/cars/distribute
- YouTube IFrame API: https://developers.google.com/youtube/iframe_api_reference
- YouTube Data API: https://developers.google.com/youtube/v3
- YouTube developer policies: https://developers.google.com/youtube/terms/developer-policies
- YouTube minimum functionality: https://developers.google.com/youtube/terms/required-minimum-functionality

Nếu tài liệu khác nhau, ưu tiên trang chính thức có phạm vi nền tảng đúng, ngày cập nhật mới và SDK đã cài; ghi lại mâu thuẫn và chọn cấu hình bảo thủ. Không suy luận hỗ trợ Android Auto video chỉ từ tiêu đề chung của tài liệu Android for Cars.

## 14. Lệnh bắt đầu thực hiện

Bắt đầu ngay: đọc repository và SDK, tạo feasibility matrix kèm evidence, lập `IMPLEMENTATION_PLAN.md` và `AGENTS.md`, sau đó triển khai milestone theo thứ tự và chạy test thực tế. Khi gặp blocker (ví dụ Mac, entitlement, API key, head unit tương thích), ghi rõ điều kiện còn thiếu và tiếp tục các hạng mục độc lập. Ưu tiên source code có thể build, an toàn, dễ bảo trì. Không chỉ trả về kế hoạch hoặc bản mô phỏng UI. Không biến giới hạn nền tảng thành tính năng vượt khóa.
