import SwiftUI
import WebKit
import AVKit
import CarTubeCore

@MainActor final class AppStore: ObservableObject {
    @Published var library = LibrarySnapshot()
    @Published var message = ""
    @Published var incoming = ""
    private let file: URL
    init() {
        let directory=FileManager.default.urls(for:.applicationSupportDirectory,in:.userDomainMask)[0].appendingPathComponent("CarTube",isDirectory:true)
        file=directory.appendingPathComponent("library.json")
        do {try FileManager.default.createDirectory(at:directory,withIntermediateDirectories:true)
            if FileManager.default.fileExists(atPath:file.path) {library=try LibrarySnapshot.decode(Data(contentsOf:file))}
        } catch { message="Could not read local library: \(error.localizedDescription)" }
    }
    func save() { do {try JSONEncoder().encode(library).write(to:file,options:[.atomic,.completeFileProtection])} catch {message="Could not save library: \(error.localizedDescription)"} }
    func favorite(_ url: String, title: String) {
        guard URLSafety.parse(url) != nil else {return}
        library.bookmarks.removeAll {$0.url == url}; library.bookmarks.insert(SavedLink(url:url,title:String(title.prefix(256))),at:0);save()
    }
    func visit(_ url: String, title: String) {
        guard URLSafety.parse(url) != nil else {return}
        library.history.removeAll {$0.url == url || $0.date < Date().addingTimeInterval(-30*86400)}
        library.history.insert(SavedLink(url:url,title:String(title.prefix(256))),at:0)
        library.history=Array(library.history.prefix(100));save()
    }
    func delete(_ link: SavedLink) {library.bookmarks.removeAll {$0.url==link.url};save()}
    func clearHistory() {library.history=[];save()}
    func reset() {library=LibrarySnapshot();save()}
}

@MainActor final class MediaSession: ObservableObject {
    @Published var generation = 0
    @Published var foreground = true
    @Published var carConnected = false
    var webView: WKWebView?
    var player: AVPlayer?
    var permitted: Bool { foreground && !carConnected }
    func refreshConnection() {
        let detected=UIScreen.screens.contains {$0.traitCollection.userInterfaceIdiom == .carPlay} ||
            AVAudioSession.sharedInstance().currentRoute.outputs.contains {$0.portType == .carAudio}
        if detected != carConnected {stop();carConnected=detected}
    }
    func stop() {
        generation += 1
        webView?.stopLoading()
        webView?.evaluateJavaScript("window.CarTube && window.CarTube.stop()",completionHandler:nil)
        webView?.loadHTMLString("",baseURL:nil)
        webView?.configuration.userContentController.removeAllScriptMessageHandlers()
        webView=nil
        player?.pause();player?.replaceCurrentItem(with:nil);player=nil
    }
    func clearSiteData() {
        stop()
        WKWebsiteDataStore.default().removeData(ofTypes:WKWebsiteDataStore.allWebsiteDataTypes(),modifiedSince:.distantPast,completionHandler:{})
    }
}
