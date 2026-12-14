import SwiftUI
import AVKit
import CarTubeCore

private struct BrowserTab: Identifiable {var id=UUID();var url:String}
struct ContentView: View {
    @ObservedObject var store:AppStore
    @ObservedObject var media:MediaSession
    @AppStorage("language") private var language="vi"
    @AppStorage("theme") private var theme="system"
    @State private var page="home"
    @State private var address=""
    @State private var youtube:YouTubeLink?
    @State private var tabs=[BrowserTab(url:"https://www.youtube.com")]
    @State private var tab=0
    @State private var webRevision=UUID()
    @State private var resetConfirm=false
    @State private var selectedGeneration=0
    private func t(_ vi:String,_ en:String)->String {language=="vi" ? vi:en}
    private func navigate(_ value:String) {
        guard media.permitted else {store.message=t("Phiên ô tô đang hạn chế phát trên điện thoại.","Automotive session restricts phone playback.");return}
        media.stop();selectedGeneration=media.generation
        if let link=YouTubeURLs.parse(value) {youtube=link;page="player"}
        else if let url=URLSafety.parse(value) {youtube=nil;tabs[tab].url=url.absoluteString;address=url.absoluteString;webRevision=UUID();page="browser"}
        else {store.message=t("Cần URL HTTPS hợp lệ.","Enter a valid HTTPS URL.")}
    }
    private func select(_ name:String) {media.stop();page=name;youtube=nil}
    var body: some View {
        NavigationStack {
            VStack(spacing:12) {
                HStack {Label("CarTube",systemImage:"play.rectangle.fill").font(.title2.bold());Spacer();Button {select("settings")} label:{Image(systemName:"gearshape").frame(minWidth:44,minHeight:44)}.accessibilityLabel(t("Cài đặt","Settings"))}
                Text(media.carConnected ? t("Phiên ô tô · YouTube bị khóa","Automotive session · YouTube blocked") : t("Điện thoại · thiết bị nguyên bản","Phone · stock device")).font(.caption).foregroundStyle(.secondary)
                if !media.permitted && page != "settings" {Text(t("Video và trình duyệt tạm dừng. Không tự phát lại.","Video and browsing are paused. No automatic resume."));Spacer()}
                else {content}
                if !store.message.isEmpty {HStack {Text(store.message).font(.caption);Button(t("Đóng","Dismiss")){store.message=""}}}
                HStack {
                    Button {select("home")} label:{Label(t("Trang chủ","Home"),systemImage:"house")}
                    Spacer();Button {select("favorites")} label:{Label(t("Yêu thích","Favorites"),systemImage:"star")}
                    Spacer();Button {select("recent")} label:{Label(t("Gần đây","Recent"),systemImage:"clock")}
                }.font(.caption).frame(minHeight:44)
            }.padding().tint(Color(red:0.1,green:0.68,blue:0.85))
            .onChange(of:store.incoming) {value in if !value.isEmpty {select("home");address=value;store.incoming=""}}
            .onChange(of:media.generation) {_ in if ["player","browser","licensed"].contains(page) && selectedGeneration != media.generation {page="home";youtube=nil}}
            .confirmationDialog(t("Xóa mọi dữ liệu local?","Delete all local data?"),isPresented:$resetConfirm,titleVisibility:.visible) {
                Button(t("Xóa","Delete"),role:.destructive){media.clearSiteData();store.reset();language="vi";theme="system";tabs=[BrowserTab(url:"https://www.youtube.com")];tab=0;select("home")}
            }
        }
    }
    @ViewBuilder private var content:some View {
        switch page {
        case "home":
            ScrollView {VStack(alignment:.leading,spacing:20) {
                Text(t("Nội dung của bạn.\nTrên thiết bị nguyên bản.","Your content.\nOn stock devices.")).font(.largeTitle.bold())
                Text(t("Dán link YouTube hoặc URL HTTPS.","Paste a YouTube link or HTTPS URL."))
                TextField("YouTube / HTTPS URL",text:$address).textInputAutocapitalization(.never).autocorrectionDisabled().keyboardType(.URL).textFieldStyle(.roundedBorder).onSubmit{navigate(address)}
                Button(t("Mở","Open")){navigate(address)}.buttonStyle(.borderedProminent).frame(minHeight:44)
                Button(t("Duyệt YouTube","Browse YouTube")){navigate("https://www.youtube.com")}.buttonStyle(.bordered)
                Button(t("PoC video tự tạo · AirPlay","Authored video PoC · AirPlay")){media.stop();selectedGeneration=media.generation;page="licensed"}.buttonStyle(.bordered)
                Text(t("Nội dung bạn lưu và xem gần đây sẽ xuất hiện trong thư viện.","Favorites and history contain your own activity.")) .foregroundStyle(.secondary)
            }.frame(maxWidth:.infinity,alignment:.leading)}
        case "player":
            if let youtube,let url=URL(string:youtube.canonical) {
                Text("YouTube").font(.headline)
                SecureWebView(url:url,youtube:youtube,language:language,store:store,media:media).frame(minWidth:200,minHeight:200).id(webRevision)
                Button(t("Lưu yêu thích","Add favorite")){store.favorite(youtube.canonical,title:youtube.videoID ?? "YouTube playlist")}
                Button(t("Mở trang YouTube","Open YouTube page")){let link=youtube.canonical;media.stop();selectedGeneration=media.generation;self.youtube=nil;tabs[tab].url=link;address=link;webRevision=UUID();page="browser"}
            }
        case "browser":
            TextField("HTTPS URL",text:$address).keyboardType(.URL).textInputAutocapitalization(.never).autocorrectionDisabled().textFieldStyle(.roundedBorder).onSubmit{navigate(address)}
            HStack {
                Button(t("Đi","Go")){navigate(address)}
                Button {media.webView?.goBack()} label:{Image(systemName:"chevron.left")}.accessibilityLabel(t("Quay lại","Back"))
                Button {media.webView?.goForward()} label:{Image(systemName:"chevron.right")}.accessibilityLabel(t("Tiến tới","Forward"))
                Button {media.webView?.reload()} label:{Image(systemName:"arrow.clockwise")}.accessibilityLabel(t("Tải lại","Reload"))
                Button {media.webView?.stopLoading()} label:{Image(systemName:"xmark")}.accessibilityLabel(t("Dừng tải","Stop loading"))
                Button {store.favorite(tabs[tab].url,title:media.webView?.title ?? tabs[tab].url)} label:{Image(systemName:"star")}.accessibilityLabel(t("Lưu yêu thích","Add favorite"))
            }.buttonStyle(.bordered).frame(minHeight:44)
            HStack {
                Menu("Tab \(tab+1)/\(tabs.count)") {ForEach(Array(tabs.enumerated()),id:\.element.id) {index,item in Button(item.url){media.stop();selectedGeneration=media.generation;tab=index;address=item.url;webRevision=UUID();page="browser"}}}
                Button("+ Tab"){guard tabs.count<8 else{return};media.stop();selectedGeneration=media.generation;tabs.append(BrowserTab(url:"https://www.youtube.com"));tab=tabs.count-1;address=tabs[tab].url;webRevision=UUID();page="browser"}.disabled(tabs.count>=8)
                Button(t("Đóng tab","Close tab")){media.stop();selectedGeneration=media.generation;if tabs.count>1 {tabs.remove(at:tab);tab=0;address=tabs[0].url;webRevision=UUID();page="browser"}else{page="home"}}
            }
            if let url=URLSafety.parse(tabs[tab].url) {SecureWebView(url:url,youtube:nil,language:language,store:store,media:media,onPage:{value in tabs[tab].url=value;address=value}).id(webRevision)}
        case "licensed":
            Text(t("PoC — clip tự tạo, không phải YouTube","PoC — authored clip, not YouTube")).font(.headline)
            LicensedPlayer(media:media)
            Text(t("AirPlay dùng bộ chọn của hệ thống. Chỉ thử trên xe đỗ có Video in Car. Chưa xác minh trên Mazda CX-5.","Use the system AirPlay picker. Test only in a parked vehicle supporting Video in Car. Mazda CX-5 compatibility is unverified.")).font(.caption)
        case "favorites", "recent":
            let items=page=="favorites" ? store.library.bookmarks:store.library.history
            if items.isEmpty {Text(t("Chưa có nội dung.","No items yet."));Spacer()}
            else {
                List(items) { item in
                    VStack(alignment: .leading) {
                        Button(item.title) { navigate(item.url) }
                        Text(item.url).font(.caption).lineLimit(1)
                    }
                    .swipeActions {
                        if page == "favorites" {
                            Button(t("Xóa", "Delete"), role: .destructive) {
                                store.delete(item)
                            }
                        }
                    }
                }
                .listStyle(.plain)
            }
        case "settings":
            Form {
                Picker(t("Ngôn ngữ","Language"),selection:$language){Text("Tiếng Việt").tag("vi");Text("English").tag("en")}
                Picker(t("Giao diện","Appearance"),selection:$theme){Text(t("Hệ thống","System")).tag("system");Text(t("Tối","Dark")).tag("dark");Text(t("Sáng","Light")).tag("light")}
                Section(t("Chẩn đoán","Diagnostics")) {
                    Text("iOS \(UIDevice.current.systemVersion)\nCarPlay video entitlement: conditional target\nYouTube external route: OFF\nVehicle acceptance: NOT RUN")
                    Text(t("Không jailbreak, không firmware tùy chỉnh, không phần cứng bổ sung.","No jailbreak, firmware modification or additional hardware."))
                }
                Section(t("Quyền riêng tư","Privacy")) {
                    Text(t("Lưu local: yêu thích, lịch sử tối đa 30 ngày, cài đặt. Website/YouTube có thể nhận IP và lưu cookie. Không lưu video, vị trí, VIN hay thông tin đăng nhập.","Local favorites, settings and 30-day history. Websites/YouTube may receive IP addresses and store cookies. No saved video, location, VIN or credentials."))
                    Button(t("Xóa lịch sử","Clear history")){store.clearHistory()}
                    Button(t("Xóa dữ liệu website","Clear site data")){media.clearSiteData();store.message=t("Đã yêu cầu xóa.","Deletion requested.")}
                    Button(t("Đặt lại ứng dụng","Reset app"),role:.destructive){resetConfirm=true}
                }
                Button("YouTube Terms"){navigate("https://www.youtube.com/t/terms")}
                Button("Google Privacy"){navigate("https://policies.google.com/privacy")}
                Text("CarTube is independent. Apple, CarPlay, YouTube and Android belong to their respective owners.")
            }
        default: EmptyView()
        }
    }
}

struct LicensedPlayer: UIViewControllerRepresentable {
    @ObservedObject var media:MediaSession
    func makeUIViewController(context:Context)->AVPlayerViewController {
        let controller=AVPlayerViewController()
        if let url=Bundle.main.url(forResource:"cartube-poc",withExtension:"mp4"),media.permitted {
            let player=AVPlayer(url:url);player.allowsExternalPlayback=true
            media.player=player;controller.player=player
            controller.allowsPictureInPicturePlayback=false
        }
        return controller
    }
    func updateUIViewController(_ controller:AVPlayerViewController,context:Context) {}
    static func dismantleUIViewController(_ controller:AVPlayerViewController,coordinator:()) {controller.player?.pause();controller.player?.replaceCurrentItem(with:nil);controller.player=nil}
}
