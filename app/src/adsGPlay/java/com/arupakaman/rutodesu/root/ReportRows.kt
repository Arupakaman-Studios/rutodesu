package com.arupakaman.rutodesu.root

import android.content.Context
import com.arupakaman.rutodesu.R

/** The short list shown in the free app. Pro and F-Droid have their own version with every detail. */
fun reportRows(context: Context, report: RootReport): List<InfoRow> = with(context) {
    listOf(
        deviceRow(this),
        getString(R.string.title_busybox) to installedOrNot(report.busyBoxPath != null),
        getString(R.string.title_xposed) to installedOrNot(report.isXposedInstalled)
    )
}
