import SwiftUI
import AVFoundation

@main struct CarTubeApp: App {
    @UIApplicationDelegateAdaptor(AppDelegate.self) var delegate
    @StateObject private var store=AppStore()
    @StateObject private var media=MediaSession()
    @Environment(\.scenePhase) private var phase
    @AppStorage("language") private var language="vi"
    @AppStorage("theme") private var theme="system"
    var body: some Scene {
        WindowGroup {
            ContentView(store:store,media:media)
                .environment(\.locale,Locale(identifier:language))
                .preferredColorScheme(theme=="dark" ? .dark : theme=="light" ? .light : nil)
                .onOpenURL {url in
                    media.stop()
                    if url.scheme=="cartube",let c=URLComponents(url:url,resolvingAgainstBaseURL:false) {store.incoming=c.queryItems?.first(where:{$0.name=="url"})?.value ?? ""}
                    else {store.incoming=url.absoluteString}
                }
                .onChange(of:phase) {next in
                    media.foreground=next == .active
                    if next != .active {media.stop()} else {media.refreshConnection()}
                }
                .onReceive(NotificationCenter.default.publisher(for:AVAudioSession.routeChangeNotification)) {_ in media.stop();media.refreshConnection()}
                .onReceive(NotificationCenter.default.publisher(for:AVAudioSession.interruptionNotification)) {_ in media.stop()}
                .onReceive(NotificationCenter.default.publisher(for:UIScreen.didConnectNotification)) {_ in media.stop();media.refreshConnection()}
                .onReceive(NotificationCenter.default.publisher(for:UIScreen.didDisconnectNotification)) {_ in media.stop();media.refreshConnection()}
        }
    }
}

final class AppDelegate: NSObject, UIApplicationDelegate {
    func application(_ application: UIApplication,configurationForConnecting session: UISceneSession,options: UIScene.ConnectionOptions)->UISceneConfiguration {
        #if CARTUBE_CARPLAY
        if session.role.rawValue == "CPTemplateApplicationSceneSessionRoleApplication" {
            let config=UISceneConfiguration(name:"CarPlay",sessionRole:session.role)
            if #available(iOS 27.0, *) {config.delegateClass=CarPlaySceneDelegate.self}
            return config
        }
        #endif
        return UISceneConfiguration(name:nil,sessionRole:session.role)
    }
}
