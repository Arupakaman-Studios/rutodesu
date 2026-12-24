package com.arupakaman.rutodesu.utils

import android.util.Log

/** The F-Droid build has no crash reporting; errors only go to the device log. */
fun Throwable.reportExceptionToCrashlytics(msg: String) {
    Log.e("Rutodesu", msg, this)
}
