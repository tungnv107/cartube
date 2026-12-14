import SwiftUI
import WebKit
import CarTubeCore

struct SecureWebView: UIViewRepresentable {
    let url: URL
    let youtube: YouTubeLink?
    let language: String
    @ObservedObject var store: AppStore
    @ObservedObject var media: MediaSession
    var onPage: (String) -> Void = {_ in}
    func makeCoordinator() -> Coordinator {Coordinator(self)}
    func makeUIView(context: Context) -> WKWebView {
        let config=WKWebViewConfiguration()
        config.allowsInlineMediaPlayback=true
        config.allowsAirPlayForMediaPlayback=false
        config.allowsPictureInPictureMediaPlayback=false
        config.mediaTypesRequiringUserActionForPlayback = .all
        if youtube != nil { config.userContentController.add(context.coordinator,name:"CarTubeBridge") }
        let web=WKWebView(frame:.zero,configuration:config)
        web.navigationDelegate=context.coordinator;web.uiDelegate=context.coordinator
        media.webView=web
        if media.permitted {
            if let youtube {
                guard let template=Bundle.main.url(forResource:"youtube-player",withExtension:"html"),
                    let html=try? String(contentsOf:template,encoding:.utf8) else {
                    store.message="Missing bundled player resource";return web
                }
                let data:[String:Any] = ["session":context.coordinator.session,"origin":context.coordinator.origin,"language":language,
                    "videoId":youtube.videoID as Any? ?? NSNull(),"playlistId":youtube.playlistID as Any? ?? NSNull()]
                if let json=try? JSONSerialization.data(withJSONObject:data), let text=String(data:json,encoding:.utf8) {
                    web.loadHTMLString(html.replacingOccurrences(of:"__CONFIG__",with:text).replacingOccurrences(of:"__NONCE__",with:context.coordinator.session),baseURL:URL(string:context.coordinator.origin+"/"))
                }
            } else {web.load(URLRequest(url:url))}
        }
        return web
    }
    func updateUIView(_ webView: WKWebView, context: Context) {}
    static func dismantleUIView(_ webView: WKWebView, coordinator: Coordinator) {
        webView.stopLoading();webView.loadHTMLString("",baseURL:nil)
        webView.configuration.userContentController.removeAllScriptMessageHandlers()
        webView.navigationDelegate=nil;webView.uiDelegate=nil
    }
    @MainActor final class Coordinator: NSObject, WKNavigationDelegate, WKUIDelegate, WKScriptMessageHandler {
        let parent: SecureWebView
        let session=UUID().uuidString.lowercased()
        let origin="https://" + (Bundle.main.bundleIdentifier ?? "com.cartube.mobile").lowercased()
        init(_ parent: SecureWebView) {self.parent=parent}
        func userContentController(_ userContentController: WKUserContentController,didReceive message: WKScriptMessage) {
            guard message.frameInfo.isMainFrame, message.frameInfo.securityOrigin.protocol == "https",
                "https://"+message.frameInfo.securityOrigin.host == origin,
                let text=message.body as? String,text.count<=2048,let bytes=text.data(using:.utf8),
                let data=(try? JSONSerialization.jsonObject(with:bytes)) as? [String:Any],
                data["version"] as? Int == 1, data["session"] as? String == session,
                let type=data["type"] as? String,["ready","state","error","networkError","autoplayBlocked"].contains(type) else {return}
            guard parent.media.permitted else {parent.media.stop();return}
            if type=="state",data["value"] as? Int == 1,let link=parent.youtube {parent.store.visit(link.canonical,title:link.videoID ?? "YouTube playlist")}
            if type=="error" {let code=data["value"] as? Int ?? -1;parent.store.message="YouTube: \(PlaybackError.name(code)) (\(code))"}
            if ["networkError","autoplayBlocked"].contains(type) {parent.store.message=type}
        }
        func webView(_ webView: WKWebView,decidePolicyFor action: WKNavigationAction,decisionHandler: @escaping (WKNavigationActionPolicy)->Void) {
            guard parent.media.permitted,let target=action.request.url else {decisionHandler(.cancel);return}
            if target.absoluteString=="about:blank" {decisionHandler(.allow);return}
            if parent.youtube != nil {
                if action.targetFrame?.isMainFrame == true {
                    decisionHandler(target.absoluteString.hasPrefix(origin+"/") && action.navigationType == .other ? .allow : .cancel)
                } else {decisionHandler(target.scheme=="https" && ["www.youtube.com","www.youtube-nocookie.com","accounts.google.com"].contains(target.host ?? "") ? .allow : .cancel)}
            } else {decisionHandler(URLSafety.parse(target.absoluteString) != nil && action.targetFrame != nil ? .allow : .cancel)}
        }
        func webView(_ webView: WKWebView,didFinish navigation: WKNavigation!) {
            guard parent.youtube == nil,let url=webView.url?.absoluteString,URLSafety.parse(url) != nil else {return}
            parent.store.visit(url,title:webView.title ?? url);parent.onPage(url)
        }
        func webView(_ webView: WKWebView,didFailProvisionalNavigation navigation: WKNavigation!,withError error: Error) {parent.store.message=error.localizedDescription}
        func webView(_ webView: WKWebView,createWebViewWith configuration: WKWebViewConfiguration,for navigationAction: WKNavigationAction,windowFeatures: WKWindowFeatures)->WKWebView? {nil}
        func webView(_ webView: WKWebView,requestMediaCapturePermissionFor origin: WKSecurityOrigin,initiatedByFrame frame: WKFrameInfo,type: WKMediaCaptureType,decisionHandler: @escaping (WKPermissionDecision)->Void) {decisionHandler(.deny)}
        func webView(_ webView: WKWebView,decidePolicyFor response: WKNavigationResponse,decisionHandler: @escaping (WKNavigationResponsePolicy)->Void) {decisionHandler(response.canShowMIMEType ? .allow : .cancel)}
    }
}
