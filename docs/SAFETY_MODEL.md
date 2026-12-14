# Playback safety

| Input | Allow condition |
|---|---|
| Surface | Phone or officially permitted AAOS; Android Auto always denies |
| Capability | Supported |
| Authoritative restriction | Permitted; unknown/restricted deny |
| Provider | Permits this output |
| Visibility/lifecycle | Foreground visible player |
| Route | Known safe output |
| User action | New request after every revocation |

Car connection and supportsVideoPlayback never establish parking permission.
AAOS uses the platform UX restriction manager and normal Activity lifecycle. Apps do not declare
distractionOptimized, background playback or car privileged permissions. OnPause synchronously tears down
the native player/WebView before delegating to the base Activity. Missing or disconnected car service closes playback.
No auto-resume is implemented. Core session generation rejects late asynchronous work; the IFrame wrapper has
its own terminal stopped state. JS tests use doubles only inside tests and make no live-playback claim.

Android phone treats active Android Auto projection conservatively as restricted; CarConnection reports connection,
not motion. iOS blocks phone browsing/YouTube upon visible CarPlay screen or car-audio route detection, disables
YouTube AirPlay and PiP, and tears down on scene inactivity/interruption/route change. Those signals cannot certify
all OEM connection cases, so real-device connection tests remain mandatory. CarPlay YouTube is always disabled.

The self-authored AVPlayer PoC exposes only the system AirPlay controls; route changes stop its current session.
It does not certify Video in Car support, infer a parked state, or continue playing YouTube as audio.
Without vehicle permission proof, CarPlay has no enabled playback actions.

Emulator vehicle-state changes may be used only through official development controls on a verified emulator.
They are never included in APKs and must never be sent to a production vehicle. Real acceptance is performed
with the car safely parked; the driver does not operate test tools while driving.
