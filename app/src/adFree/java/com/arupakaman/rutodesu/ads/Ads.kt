package com.arupakaman.rutodesu.ads

import android.app.Activity
import androidx.compose.runtime.Composable

/** The pro and F-Droid versions have no ads, so this does nothing. */
@Suppress("UNUSED_PARAMETER")
class Ads(activity: Activity) {
    fun initialize() = Unit
    fun onRootCheck() = Unit
}

@Composable
fun BannerAd() = Unit
