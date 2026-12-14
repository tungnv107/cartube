package com.cartube.auto

import com.cartube.safety.Capability

interface AndroidAutoVideoIntegration { val capability: Capability; val reason: String }
object UnsupportedAndroidAuto : AndroidAutoVideoIntegration {
    override val capability = Capability.Unsupported
    override val reason = "UnsupportedCategory — public Android Auto video distribution is not enabled."
    const val RELEASE_ENABLED = false
}
