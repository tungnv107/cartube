import XCTest
@testable import CarTubeCore

final class CoreTests: XCTestCase {
    func testURLs() {
        for form in ["https://youtu.be/dQw4w9WgXcQ", "https://youtube.com/watch?v=%64Qw4w9WgXcQ&si=tracking", "https://youtube.com/shorts/dQw4w9WgXcQ", "https://youtube.com/live/dQw4w9WgXcQ", "https://youtube.com/embed/dQw4w9WgXcQ"] {
            XCTAssertEqual(YouTubeURLs.parse(form)?.videoID,"dQw4w9WgXcQ")
        }
        for bad in ["https://youtube.com.evil.test/watch?v=dQw4w9WgXcQ", "https://youtube.com@evil.test/watch?v=dQw4w9WgXcQ", "https://youtube.com/watch?v=bad", "https://youtube.com/watch?v=dQw4w9WgXcQ&v=aaaaaaaaaaa", "javascript:alert(1)"] { XCTAssertNil(YouTubeURLs.parse(bad)) }
        XCTAssertEqual(YouTubeURLs.parse("https://youtube.com/playlist?list=PL1234567890")?.playlistID,"PL1234567890")
    }
    func testExhaustivePolicy() {
        for surface in Surface.allCases { for cap in Capability.allCases { for restriction in Restriction.allCases {
            for provider in [false,true] { for visible in [false,true] { for route in [false,true] { for car in [false,true] {
                var c=PlaybackContext(surface:surface);c.capability=cap;c.restriction=restriction;c.providerPermitted=provider;c.visible=visible;c.safeRoute=route;c.automotiveSessionRestrictsPhone=car
                let expected = surface != .androidAuto && cap == .supported && restriction == .permitted && provider && visible && route && !(surface == .phone && car)
                XCTAssertEqual(PlaybackPolicy.allows(c),expected)
            }}}}
        }}}
    }
    func testRaceAndRestart() {
        var c=PlaybackContext(surface:.aaos);c.capability = .supported;c.restriction = .permitted;c.providerPermitted=true;c.visible=true;c.safeRoute=true
        var s=PlaybackSession(c);let token=s.request()!
        s.revoke();XCTAssertFalse(s.isCurrent(token));s.update(c);XCTAssertFalse(s.isCurrent(token));XCTAssertNotNil(s.request())
        XCTAssertNil(PlaybackSession(PlaybackContext(surface:.aaos)).request())
    }
    func testStorageRoundTripAndMigration() throws {
        var old=LibrarySnapshot();old.version=1;old.bookmarks=[SavedLink(url:"https://example.com",title:"Mine")]
        old.history=[SavedLink(url:"https://example.com",title:"Old",date:Date(timeIntervalSince1970:0))]
        let result=try LibrarySnapshot.decode(JSONEncoder().encode(old))
        XCTAssertEqual(result.version,2);XCTAssertEqual(result.bookmarks.count,1);XCTAssertTrue(result.history.isEmpty)
    }
}
