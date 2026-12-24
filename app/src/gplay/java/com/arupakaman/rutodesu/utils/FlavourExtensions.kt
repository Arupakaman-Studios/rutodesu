package com.arupakaman.rutodesu.utils

import com.arupakaman.rutodesu.BuildConfig
import com.google.firebase.crashlytics.FirebaseCrashlytics

/** Sends a handled exception to Crashlytics, where it shows up as a non-fatal issue. */
fun Throwable.reportExceptionToCrashlytics(msg: String) {
    if (BuildConfig.DEBUG) return
    FirebaseCrashlytics.getInstance().apply {
        log(msg)
        recordException(this@reportExceptionToCrashlytics)
    }
}
