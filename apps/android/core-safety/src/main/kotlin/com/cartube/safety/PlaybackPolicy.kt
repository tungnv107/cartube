package com.cartube.safety

enum class Surface { Phone, CarPlay, AndroidAuto, AAOS }
enum class Capability { Supported, Unsupported, Unknown }
enum class Restriction { Permitted, Restricted, Unknown }
data class PlaybackContext(
    val surface: Surface,
    val capability: Capability = Capability.Unknown,
    val restriction: Restriction = Restriction.Unknown,
    val providerPermitted: Boolean = false,
    val visible: Boolean = false,
    val safeRoute: Boolean = false,
    val automotiveSessionRestrictsPhone: Boolean = false
)
data class PlaybackDecision(val allowed: Boolean, val reason: String)
object PlaybackPolicy {
    fun evaluate(c: PlaybackContext): PlaybackDecision {
        val reason = when {
            c.surface == Surface.AndroidAuto -> "UnsupportedCategory"
            c.capability != Capability.Supported -> "UnsupportedOrUnknownCapability"
            c.restriction != Restriction.Permitted -> "RestrictedOrUnknownPermission"
            !c.providerPermitted -> "ProviderNotPermitted"
            !c.visible -> "NotVisible"
            !c.safeRoute -> "UnsafeOrUnknownRoute"
            c.surface == Surface.Phone && c.automotiveSessionRestrictsPhone -> "AutomotiveSession"
            else -> "Ready"
        }
        return PlaybackDecision(reason == "Ready", reason)
    }
}

/** UI-thread confined. A token can only survive until the next platform/lifecycle transition. */
class PlaybackSession(initial: PlaybackContext) {
    var context: PlaybackContext = initial; private set
    var generation: Long = 0; private set
    fun update(next: PlaybackContext) { context = next; generation++ }
    fun request(): Long? = generation.takeIf { PlaybackPolicy.evaluate(context).allowed }
    fun isCurrent(token: Long): Boolean = token == generation && PlaybackPolicy.evaluate(context).allowed
    fun revoke() { generation++; context = context.copy(visible = false) }
}
