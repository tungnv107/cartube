import Foundation

public enum Surface: String, Codable, CaseIterable { case phone, carPlay, androidAuto, aaos }
public enum Capability: String, Codable, CaseIterable { case supported, unsupported, unknown }
public enum Restriction: String, Codable, CaseIterable { case permitted, restricted, unknown }
public struct PlaybackContext {
    public var surface: Surface
    public var capability: Capability = .unknown
    public var restriction: Restriction = .unknown
    public var providerPermitted = false
    public var visible = false
    public var safeRoute = false
    public var automotiveSessionRestrictsPhone = false
    public init(surface: Surface) { self.surface = surface }
}
public enum PlaybackPolicy {
    public static func allows(_ c: PlaybackContext) -> Bool {
        c.surface != .androidAuto && c.capability == .supported && c.restriction == .permitted &&
        c.providerPermitted && c.visible && c.safeRoute && !(c.surface == .phone && c.automotiveSessionRestrictsPhone)
    }
}
public struct PlaybackSession {
    public private(set) var generation = 0
    public private(set) var context: PlaybackContext
    public init(_ context: PlaybackContext) { self.context = context }
    public mutating func update(_ next: PlaybackContext) { generation += 1; context = next }
    public mutating func revoke() { generation += 1; context.visible = false }
    public func request() -> Int? { PlaybackPolicy.allows(context) ? generation : nil }
    public func isCurrent(_ token: Int) -> Bool { token == generation && PlaybackPolicy.allows(context) }
}
public struct YouTubeLink: Equatable {
    public let videoID: String?
    public let playlistID: String?
    public var canonical: String {
        if let videoID { return "https://www.youtube.com/watch?v=\(videoID)" + (playlistID.map { "&list=\($0)" } ?? "") }
        return "https://www.youtube.com/playlist?list=\(playlistID ?? "")"
    }
}
public enum URLSafety {
    public static func parse(_ input: String) -> URL? {
        let text = input.trimmingCharacters(in: .whitespacesAndNewlines)
        guard (1...4096).contains(text.count), !text.contains("\\"), text.unicodeScalars.allSatisfy({ !CharacterSet.controlCharacters.contains($0) }),
              let parts = URLComponents(string: text.contains("://") ? text : "https://" + text),
              parts.scheme?.lowercased() == "https", parts.user == nil, parts.password == nil,
              parts.port == nil || parts.port == 443, let host = parts.host, host.contains("."), !host.hasSuffix(".") else { return nil }
        return parts.url
    }
}
public enum YouTubeURLs {
    public static func parse(_ input: String) -> YouTubeLink? {
        guard let url = URLSafety.parse(input), let host = url.host?.lowercased(),
              let parts = URLComponents(url: url, resolvingAgainstBaseURL: false) else { return nil }
        let hosts = ["youtube.com", "www.youtube.com", "m.youtube.com", "music.youtube.com"]
        guard hosts.contains(host) || host == "youtu.be" else { return nil }
        let query = parts.queryItems ?? []
        guard query.filter({$0.name == "v"}).count <= 1, query.filter({$0.name == "list"}).count <= 1 else { return nil }
        let path = parts.path.split(separator: "/").map(String.init)
        let video: String?
        if host == "youtu.be" && path.count == 1 { video = path[0] }
        else if hosts.contains(host) && path == ["watch"] { video = query.first(where: {$0.name == "v"})?.value }
        else if hosts.contains(host) && path.count == 2 && ["shorts","live","embed"].contains(path[0]) { video = path[1] }
        else if hosts.contains(host) && path == ["playlist"] { video = nil }
        else { return nil }
        let playlist = query.first(where: {$0.name == "list"})?.value
        if let video, video.range(of: "^[A-Za-z0-9_-]{11}$", options: .regularExpression) == nil { return nil }
        if let playlist, playlist.range(of: "^[A-Za-z0-9_-]{10,128}$", options: .regularExpression) == nil { return nil }
        guard video != nil || (path == ["playlist"] && playlist != nil) else { return nil }
        return YouTubeLink(videoID: video, playlistID: playlist)
    }
}
public enum PlaybackError {
    public static func name(_ code: Int) -> String {
        switch code { case 2: return "InvalidParameter"; case 5: return "Html5Playback"; case 100: return "UnavailableOrPrivate"
        case 101,150: return "EmbeddingNotAllowed"; case 153: return "MissingClientIdentity"; default: return "ProviderError" }
    }
}
public struct SavedLink: Codable, Identifiable, Equatable {
    public var id: String { url }
    public var url: String
    public var title: String
    public var date: Date
    public init(url: String, title: String, date: Date = Date()) { self.url=url; self.title=title; self.date=date }
}
public struct LibrarySnapshot: Codable {
    public var version = 2
    public var bookmarks: [SavedLink] = []
    public var history: [SavedLink] = []
    public init() {}
    public static func decode(_ data: Data) throws -> LibrarySnapshot {
        var snapshot = try JSONDecoder().decode(LibrarySnapshot.self, from: data)
        guard (1...2).contains(snapshot.version) else { throw CocoaError(.coderReadCorrupt) }
        snapshot.version=2
        snapshot.bookmarks = snapshot.bookmarks.filter { URLSafety.parse($0.url) != nil }
        snapshot.history = snapshot.history.filter { URLSafety.parse($0.url) != nil && $0.date > Date().addingTimeInterval(-30*86400) }
        return snapshot
    }
}
