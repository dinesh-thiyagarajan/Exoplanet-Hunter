package com.app.exoplanethunter

import android.app.Application
import com.app.exoplanethunter.ads.AdManager
import com.app.exoplanethunter.config.RemoteConfigManager
import com.app.exoplanethunter.di.appModules
import com.app.exoplanethunter.discovery.DiscoveryNotifier
import com.app.exoplanethunter.spacefacts.SpaceFactNotifier
import org.koin.android.ext.koin.androidContext
import org.koin.android.ext.koin.androidLogger
import org.koin.core.context.startKoin

class ExoplanetApp : Application() {

    override fun onCreate() {
        super.onCreate()

        // Ads are a build setting (BuildConfig.ADS_ENABLED, off), not a Remote Config value.
        AdManager.initialize(
            unitId = BuildConfig.ADMOB_AD_UNIT_ID,
            interstitialId = BuildConfig.ADMOB_INTERSTITIAL_AD_UNIT_ID
        )
        AdManager.setAdsEnabled(this, BuildConfig.ADS_ENABLED)

        startKoin {
            androidLogger()
            androidContext(this@ExoplanetApp)
            modules(appModules)
        }

        // Periodic space-fact and new-discovery notifications — interval & on/off driven by
        // Remote Config, which also schedules both workers.
        SpaceFactNotifier.ensureChannel(this)
        DiscoveryNotifier.ensureChannel(this)
        RemoteConfigManager.initializeAndApply(this)
    }
}
