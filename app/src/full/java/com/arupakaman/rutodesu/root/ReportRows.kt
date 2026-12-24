package com.arupakaman.rutodesu.root

import android.content.Context
import android.os.Build
import android.provider.Settings
import com.arupakaman.rutodesu.R
import com.arupakaman.rutodesu.root.BootState.SecurityLevel
import com.arupakaman.rutodesu.root.BootState.VerifiedBoot

/** The full list shown in the pro and F-Droid apps. */
fun reportRows(context: Context, report: RootReport): List<InfoRow> = with(context) {
    val unknown = getString(R.string.msg_unknown)
    listOf(
        deviceRow(this),
        getString(R.string.title_android_version) to "Android ${Build.VERSION.RELEASE}",
        getString(R.string.title_su_path) to pathOrHyphen(report.suPath),
        getString(R.string.title_busybox) to installedOrNot(report.busyBoxPath != null),
        getString(R.string.title_busybox_path) to pathOrHyphen(report.busyBoxPath),
        getString(R.string.title_magisk) to installedOrNot(report.magiskPath != null),
        getString(R.string.title_magisk_path) to pathOrHyphen(report.magiskPath),
        getString(R.string.title_kernelsu) to installedOrNot(report.hasKernelSu),
        getString(R.string.title_apatch) to installedOrNot(report.hasAPatch),
        getString(R.string.title_xposed) to installedOrNot(report.isXposedInstalled),
        getString(R.string.title_root_given) to
            getString(if (RootSignal.ROOT_GRANTED in report.signals) R.string.action_yes else R.string.action_no),
        getString(R.string.title_test_keys) to foundOrNot(RootSignal.TEST_KEYS in report.signals),
        getString(R.string.title_read_write_path) to foundOrNot(RootSignal.WRITABLE_SYSTEM_PATH in report.signals),
        getString(R.string.title_dangerous_props) to foundOrNot(RootSignal.DANGEROUS_PROPERTY in report.signals),
        getString(R.string.title_root_management_apps) to appsOrNotFound(report.rootManagerApps),
        getString(R.string.title_root_cloaking_apps) to appsOrNotFound(report.rootCloakingApps),
        getString(R.string.title_potentially_unwanted_apps) to appsOrNotFound(report.potentiallyUnwantedApps),
        getString(R.string.title_sdk_version) to Build.VERSION.SDK_INT.toString(),
        getString(R.string.title_kernel) to (System.getProperty("os.name") ?: unknown),
        getString(R.string.title_kernel_version) to (System.getProperty("os.version") ?: unknown),
        getString(R.string.title_bootloader) to Build.BOOTLOADER,
        getString(R.string.title_bootloader_state) to getString(
            when (report.bootState?.isBootloaderLocked) {
                true -> R.string.msg_locked
                false -> R.string.msg_unlocked
                null -> R.string.msg_unknown
            }
        ),
        getString(R.string.title_verified_boot) to getString(
            when (report.bootState?.verifiedBoot) {
                VerifiedBoot.VERIFIED -> R.string.msg_boot_verified
                VerifiedBoot.SELF_SIGNED -> R.string.msg_boot_custom_key
                VerifiedBoot.UNVERIFIED -> R.string.msg_boot_not_verified
                VerifiedBoot.FAILED -> R.string.msg_boot_failed
                null -> R.string.msg_unknown
            }
        ),
        getString(R.string.title_key_attestation) to getString(
            when (report.bootState?.securityLevel) {
                SecurityLevel.SOFTWARE -> R.string.msg_attestation_software
                SecurityLevel.TRUSTED_ENVIRONMENT -> R.string.msg_attestation_tee
                SecurityLevel.STRONGBOX -> R.string.msg_attestation_strongbox
                null -> R.string.msg_attestation_unsupported
            }
        ),
        getString(R.string.title_runtime) to "ART",
        getString(R.string.title_developer_mode) to
            getString(if (isDeveloperModeOn()) R.string.msg_on else R.string.msg_off),
        getString(R.string.title_fingerprint) to Build.FINGERPRINT,
        getString(R.string.title_radio_version) to (Build.getRadioVersion()?.ifBlank { null } ?: unknown)
    )
}

private fun Context.pathOrHyphen(path: String?): String = path ?: getString(R.string.str_hiphen)

private fun Context.foundOrNot(found: Boolean): String =
    getString(if (found) R.string.msg_found else R.string.msg_not_found)

private fun Context.appsOrNotFound(apps: List<String>): String =
    if (apps.isEmpty()) foundOrNot(false) else foundOrNot(true) + ": \n" + apps.joinToString("\n")

private fun Context.isDeveloperModeOn(): Boolean =
    Settings.Global.getInt(contentResolver, Settings.Global.DEVELOPMENT_SETTINGS_ENABLED, 0) != 0
