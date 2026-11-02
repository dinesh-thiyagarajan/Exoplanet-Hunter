package com.app.exoplanethunter.config

/**
 * In-memory flags driven by Remote Config (see [RemoteConfigManager]). Defaults are the
 * intended behaviour, used until (or unless) a server value arrives.
 */
object FeatureFlags {

    /** Installed versions below this get the full-screen, must-update flow (0 = never). */
    @Volatile
    var updateMinVersionCode: Long = 0L
}
