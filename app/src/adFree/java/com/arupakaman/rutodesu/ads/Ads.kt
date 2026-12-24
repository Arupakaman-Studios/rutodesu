package com.arupakaman.rutodesu.ads

import androidx.activity.ComponentActivity
import androidx.compose.runtime.Composable

/** The pro and F-Droid versions have no ads, so this does nothing. */
@Suppress("UNUSED_PARAMETER")
class Ads(activity: ComponentActivity) {
    fun initialize() = Unit
    fun onRootCheck() = Unit
}

@Composable
fun BannerAd() = Unit
