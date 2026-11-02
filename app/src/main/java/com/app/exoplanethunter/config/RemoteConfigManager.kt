package com.app.exoplanethunter.config

import android.content.Context
import com.app.exoplanethunter.BuildConfig
import com.app.exoplanethunter.discovery.DiscoveryPreferences
import com.app.exoplanethunter.discovery.DiscoveryScheduler
import com.app.exoplanethunter.spacefacts.SpaceFactPreferences
import com.app.exoplanethunter.spacefacts.SpaceFactScheduler
import com.google.firebase.remoteconfig.FirebaseRemoteConfig
import com.google.firebase.remoteconfig.FirebaseRemoteConfigSettings

/**
 * Firebase Remote Config: a few kill switches and intervals that can change without a release.
 * Every value has a safe in-app default, so nothing needs to be set in the console.
 *
 * Server-controlled values:
 *  - [KEY_INTERVAL_HOURS] — hours between space-fact notifications; 0 turns them off.
 *  - [KEY_DISCOVERY_INTERVAL_HOURS] — hours between new-planet checks against the NASA archive;
 *    0 turns them off.
 *    Both are at least [MIN_INTERVAL_HOURS] when on (see [intervalOrOff]).
 *  - [KEY_UPDATE_MIN_VERSION_CODE] — the oldest version allowed to skip the update prompt
 *    (older ones get Play's full-screen, must-update flow).
 *
 * Fixed in the app instead: ads ([BuildConfig.ADS_ENABLED]), the review request (every 60
 * days, see AppReviewManager) and the update prompt (always on).
 *
 * Fetches are paid beyond Firebase's free daily allowance, so the app fetches at most every
 * [FETCH_INTERVAL_SECONDS]; reads between fetches come from the on-device cache and are free.
 */
object RemoteConfigManager {

    const val KEY_INTERVAL_HOURS = "space_fact_interval_hours"
    const val KEY_DISCOVERY_INTERVAL_HOURS = "new_discovery_interval_hours"
    const val KEY_UPDATE_MIN_VERSION_CODE = "in_app_update_min_version_code"

    // Floor for both notification intervals, so a mistyped value can't notify or hit the
    // NASA archive every hour.
    private const val MIN_INTERVAL_HOURS = 12L

    // Firebase's own default. A console change reaches everyone within this time.
    private const val FETCH_INTERVAL_SECONDS = 12 * 60 * 60L

    fun initializeAndApply(context: Context) {
        val remoteConfig = FirebaseRemoteConfig.getInstance()

        val settings = FirebaseRemoteConfigSettings.Builder()
            .setMinimumFetchIntervalInSeconds(if (BuildConfig.DEBUG) 0 else FETCH_INTERVAL_SECONDS)
            .build()
        remoteConfig.setConfigSettingsAsync(settings)

        remoteConfig.setDefaultsAsync(
            mapOf(
                KEY_INTERVAL_HOURS to SpaceFactPreferences.DEFAULT_INTERVAL_HOURS,
                KEY_DISCOVERY_INTERVAL_HOURS to DiscoveryPreferences.DEFAULT_INTERVAL_HOURS,
                KEY_UPDATE_MIN_VERSION_CODE to 0L
            )
        )

        // Apply immediately from defaults / last activated values so scheduling isn't blocked
        // on the network, then re-apply once fresh server values are fetched.
        applyToPrefs(context, remoteConfig)
        remoteConfig.fetchAndActivate().addOnCompleteListener {
            applyToPrefs(context, remoteConfig)
        }
    }

    private fun applyToPrefs(context: Context, remoteConfig: FirebaseRemoteConfig) {
        // The remote interval is also the kill switch (0 = off). The user's own toggle (Settings
        // screen) is a separate preference, so a config refresh never reverts their choice.
        val prefs = SpaceFactPreferences(context)
        val factHours = intervalOrOff(remoteConfig.getLong(KEY_INTERVAL_HOURS))
        prefs.remoteNotificationsEnabled = factHours != null
        factHours?.let { prefs.intervalHours = it }
        SpaceFactScheduler.schedule(context)

        // Background "new worlds confirmed" check — same pattern as the facts.
        val discoveryPrefs = DiscoveryPreferences(context)
        val discoveryHours = intervalOrOff(remoteConfig.getLong(KEY_DISCOVERY_INTERVAL_HOURS))
        discoveryPrefs.remoteDiscoveryEnabled = discoveryHours != null
        discoveryHours?.let { discoveryPrefs.intervalHours = it }
        DiscoveryScheduler.schedule(context)

        FeatureFlags.updateMinVersionCode = remoteConfig.getLong(KEY_UPDATE_MIN_VERSION_CODE)
    }

    /** A remote interval in hours: null (off) for 0 or less, otherwise at least [MIN_INTERVAL_HOURS]. */
    internal fun intervalOrOff(hours: Long): Long? =
        if (hours <= 0) null else hours.coerceAtLeast(MIN_INTERVAL_HOURS)
}
