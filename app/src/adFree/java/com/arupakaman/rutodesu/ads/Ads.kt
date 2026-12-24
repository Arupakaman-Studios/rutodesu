package com.arupakaman.rutodesu.ads

import androidx.activity.ComponentActivity
import androidx.compose.runtime.Composable

/** The pro and F-Droid versions have no ads, so this does nothing. */
@Suppress("UNUSED_PARAMETER")
class Ads(activity: ComponentActivity) {
    val isPrivacyChoiceRequired = false
    fun initialize() = Unit
    fun showPrivacyChoices() = Unit
    fun onRootCheck() = Unit
}

@Suppress("UNUSED_PARAMETER")
@Composable
fun BannerAd(ads: Ads) = Unit
