package com.arupakaman.rutodesu.root

import android.content.Context
import android.os.Build
import com.arupakaman.rutodesu.R

/** One "label : value" line in the information list. */
typealias InfoRow = Pair<String, String>

fun deviceRow(context: Context): InfoRow =
    context.getString(R.string.title_device) to "${Build.MANUFACTURER} ${Build.MODEL}"

fun Context.installedOrNot(installed: Boolean): String =
    getString(if (installed) R.string.msg_installed else R.string.msg_not_installed)
