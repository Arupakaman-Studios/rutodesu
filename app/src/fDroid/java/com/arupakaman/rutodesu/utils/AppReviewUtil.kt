package com.arupakaman.rutodesu.utils

import android.app.Activity
import com.arupakaman.rutodesu.uiModules.openAppInStore

object AppReviewUtil {

    /** F-Droid has no in-app review, so this opens the app's store page. */
    fun askForReview(activity: Activity) = activity.openAppInStore()
}
