package com.arupakaman.rutodesu.uiModules

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.util.Log
import com.arupakaman.rutodesu.BuildConfig
import com.arupakaman.rutodesu.R
import com.arupakaman.rutodesu.utils.reportExceptionToCrashlytics
import com.arupakaman.rutodesu.utils.toast


fun Context.openContactMail(msg: String? = null){
    kotlin.runCatching {
        Intent(Intent.ACTION_SENDTO).let { emailIntent ->
            emailIntent.data = Uri.parse("mailto:")
            emailIntent.putExtra(Intent.EXTRA_EMAIL, arrayOf(getString(R.string.email_publisher)))
            emailIntent.putExtra(Intent.EXTRA_SUBJECT, getString(R.string.app_name))
            emailIntent.putExtra(Intent.EXTRA_TEXT, msg ?: getString(R.string.msg_enter_your_message))
            val packageManager = packageManager

            if (emailIntent.resolveActivity(packageManager) != null) {
                startActivity(Intent.createChooser(emailIntent, getString(R.string.title_send_via)))
            }
        }
    }.onFailure {
        it.reportExceptionToCrashlytics("openContactMail")
    }
}

fun Context.openShareAppIntent(){
    kotlin.runCatching {
        Intent(Intent.ACTION_SEND).let { shareIntent ->
            shareIntent.type = "text/plain"
            shareIntent.putExtra(Intent.EXTRA_SUBJECT, getString(R.string.app_name))
            var shareMessage = "\n${getString(R.string.msg_share_rutodesu)}"
            shareMessage = "$shareMessage ${BuildConfig.STORE_URL}${BuildConfig.APPLICATION_ID}"
            shareIntent.putExtra(Intent.EXTRA_TEXT, shareMessage)
            startActivity(Intent.createChooser(shareIntent, getString(R.string.title_share_via)))
        }
    }.onFailure {
        it.reportExceptionToCrashlytics("openShareAppIntent Exc")
        Log.e("openShareAppIntent", "shareApp Exc : $it")
    }
}

/** Opens [id] in the store this build came from: Google Play or F-Droid. */
fun Context.openAppInStore(id: String = BuildConfig.APPLICATION_ID) {
    val webIntent = Intent(Intent.ACTION_VIEW, Uri.parse(BuildConfig.STORE_URL + id))
    runCatching {
        startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("market://details?id=$id")))
    }.recoverCatching {
        startActivity(webIntent)
    }.onFailure {
        it.reportExceptionToCrashlytics("openAppInStore")
    }
}

fun Context.shareReport(text: String) {
    val intent = Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT, text)
    runCatching {
        startActivity(Intent.createChooser(intent, getString(R.string.title_share_via)))
    }.onFailure {
        it.reportExceptionToCrashlytics("shareReport")
    }
}

fun Context.copyReport(text: String) {
    getSystemService(ClipboardManager::class.java).setPrimaryClip(ClipData.newPlainText("rutodesu", text))
    // Android 13+ shows its own message.
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) toast(R.string.msg_report_copied)
}
