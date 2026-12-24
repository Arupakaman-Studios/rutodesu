package com.arupakaman.rutodesu.root

/** Something that on its own means the device is rooted, or its system has been opened up. */
enum class RootSignal {
    SU_BINARY,
    MAGISK_BINARY,
    ROOT_GRANTED,
    ROOT_MANAGER_APP,
    /** The kernel names itself after a root tool. */
    ROOT_KERNEL,
    TEST_KEYS,
    WRITABLE_SYSTEM_PATH,
    DANGEROUS_PROPERTY
}

/**
 * Everything one check found. [signals] decides the verdict. The other findings (busybox,
 * cloaking or unwanted apps, Xposed) are shown to the user, but also occur without root.
 */
data class RootReport(
    val signals: Set<RootSignal>,
    val suPath: String?,
    val busyBoxPath: String?,
    val magiskPath: String?,
    val rootManagerApps: List<String>,
    val rootCloakingApps: List<String>,
    val potentiallyUnwantedApps: List<String>,
    val isXposedInstalled: Boolean,
    val hasKernelSu: Boolean,
    val hasAPatch: Boolean,
    val bootState: BootState?
) {
    val isRooted: Boolean get() = signals.isNotEmpty()
}
