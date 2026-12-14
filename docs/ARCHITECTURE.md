# CarTube architecture

Native-first monorepo with no required backend. Kotlin and Swift implement the same domain contracts;
the shared IFrame wrapper is generated into both bundles. IDs, URLs and user-entered titles stay local.

```mermaid
flowchart TD
 UI[Compose / SwiftUI] --> Policy[PlaybackPolicy + session generation]
 UI --> Data[SQLite / atomic Codable library]
 Policy --> YT[Trusted IFrame WebView]
 Policy --> Media[Media3 / AVPlayer authored PoC]
 UI --> Browser[Phone-only untrusted WebView]
 UX[AAOS UX restrictions + lifecycle] --> Policy
 Route[Apple route / scene lifecycle] --> Policy
 Auto[Android Auto Unsupported adapter] --> UI
```

`apps/android`: core-model (URL/parser/error/domain), core-safety (pure policy/token), core-data
(SQLite schema 2, v1 migration), core-player (separate trusted and untrusted WebViews), ui (Compose),
app-mobile and app-automotive-video. Android Auto is a standalone JVM adapter and a diagnostic only.

`apps/ios`: local Swift package CarTubeCore, SwiftUI app, hardened WKWebView, AVKit authored-media PoC,
Mobile and conditional CarPlay Xcode targets. Core package tests run on macOS without signing.
Mobile uses an atomic protected Codable library file with explicit schema migration; UserDefaults holds preferences.
CarPlay is currently a diagnostic template, not a functional browsing/playback catalog.

`packages/contracts`: JSON schema for domain and bridge messages. `packages/design-tokens`: visual defaults.
`packages/youtube-player-web`: official IFrame API only. `scripts/build-web.mjs` creates deterministic bundles.
There is no production fake car state or server override.

Playback ownership is per visible surface. Leaving a tab/page, backgrounding, losing route or permission
destroys the old player; next playback requires user action. Video and browser are never mounted simultaneously.
Native trusted bridge accepts only main-frame, exact-origin, bounded, per-session messages.
Untrusted browser gets no native bridge. TLS failure always cancels; HTTPS-only navigation; no media download handler.

User data is not YouTube Data API metadata: no search API or credentials exist at MVP. History records only
visited pages or actual IFrame playing events. History expires after 30 days; deletion/reset is local.
Production-scale database IO dispatch, private browser profiles, full accessibility/layout coverage and iOS
share extension remain acceptance work; see KNOWN_LIMITATIONS rather than treating those as done.
