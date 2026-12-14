# Official IFrame host

`npm run build:web` bundles HTML into both native apps. Native code replaces the JSON
configuration and nonce, then uses Android `loadDataWithBaseURL` / iOS
`loadHTMLString:baseURL:` with `https://<actual app bundle id>` as required by
[YouTube client identity](https://developers.google.com/youtube/terms/required-minimum-functionality#api-client-identity-and-credentials).
There is no stream proxy or API key. Release bundle IDs must be registered to the distributor.
Error 153 must be diagnosed on a real device; do not change identity to impersonate another app.

Optional HTTPS hosting: materialize a validated per-session config in this template,
serve with HTTPS and the same CSP, `Referrer-Policy: strict-origin-when-cross-origin`,
`X-Content-Type-Options: nosniff`. No automatic deployment is configured.
The bundled artifact is a native template, not a ready-to-deploy public player.
