package com.arupakaman.rutodesu.ads

import androidx.activity.ComponentActivity
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.lifecycleScope
import com.arupakaman.rutodesu.R
import com.arupakaman.rutodesu.data.SettingsRepository
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdSize
import com.google.android.gms.ads.AdView
import com.google.android.gms.ads.MobileAds
import com.google.android.gms.ads.RequestConfiguration
import com.google.android.gms.ads.interstitial.InterstitialAd
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback
import kotlinx.coroutines.launch

class Ads(private val activity: ComponentActivity) {

    private val settings = SettingsRepository(activity)

    fun initialize() {
        MobileAds.setRequestConfiguration(RequestConfiguration.Builder().setTestDeviceIds(TEST_DEVICES).build())
        MobileAds.initialize(activity.applicationContext)
    }

    /** Shows a full-screen ad on every fourth check. The check itself never waits for it. */
    fun onRootCheck() {
        activity.lifecycleScope.launch {
            if (settings.countCheck() >= CHECKS_PER_AD) loadInterstitial()
        }
    }

    private fun loadInterstitial() {
        InterstitialAd.load(
            activity,
            activity.getString(R.string.key_ad_mob_interstitial_id),
            AdRequest.Builder().build(),
            object : InterstitialAdLoadCallback() {
                override fun onAdLoaded(ad: InterstitialAd) {
                    ad.show(activity)
                    activity.lifecycleScope.launch { settings.resetCheckCount() }
                }
            }
        )
    }

    private companion object {
        const val CHECKS_PER_AD = 4
        val TEST_DEVICES = listOf("C06D731EC14C89AE801A373A065DD79B")
    }
}

@Composable
fun BannerAd() {
    val unitId = stringResource(R.string.key_ad_mob_banner_id)
    AndroidView(
        factory = { context ->
            AdView(context).apply {
                setAdSize(AdSize.BANNER)
                adUnitId = unitId
                loadAd(AdRequest.Builder().build())
            }
        },
        onRelease = AdView::destroy
    )
}
