package com.arupakaman.rutodesu.root

/** Runs every root check and combines them into one [RootReport]. Blocking: call it off the main thread. */
class RootChecker(private val probe: RootProbe) {

    fun check(): RootReport {
        val directories = searchDirectories()
        val suPath = findBinary("su", directories) ?: probe.whichSu()
        val hasSu = suPath != null || probe.nativeFindsAny(directories.map { it + "su" })
        val magiskPath = findBinary("magisk", directories)
        val rootManagers = KnownPackages.rootManagers.filter(probe::isInstalled)
        val kernel = probe.kernelVersion.orEmpty()
        val isKernelSu = KERNEL_SU.containsMatchIn(kernel)
        val isAPatch = kernel.contains("apatch", ignoreCase = true)
        val properties = probe.systemProperties()

        val signals = buildSet {
            if (hasSu) add(RootSignal.SU_BINARY)
            if (magiskPath != null) add(RootSignal.MAGISK_BINARY)
            if (rootManagers.isNotEmpty()) add(RootSignal.ROOT_MANAGER_APP)
            if (isKernelSu || isAPatch) add(RootSignal.ROOT_KERNEL)
            if (probe.buildTags.orEmpty().contains("test-keys")) add(RootSignal.TEST_KEYS)
            if (probe.mounts().any(::isWritableSystemMount)) add(RootSignal.WRITABLE_SYSTEM_PATH)
            if (DANGEROUS_PROPERTIES.any { (name, value) -> properties[name] == value }) {
                add(RootSignal.DANGEROUS_PROPERTY)
            }
            // Only ask for root when something already points to it.
            if (isNotEmpty() && probe.isRootGranted()) add(RootSignal.ROOT_GRANTED)
        }

        return RootReport(
            signals = signals,
            suPath = suPath,
            busyBoxPath = findBinary("busybox", directories),
            magiskPath = magiskPath,
            rootManagerApps = rootManagers,
            rootCloakingApps = KnownPackages.rootCloakers.filter(probe::isInstalled),
            potentiallyUnwantedApps = KnownPackages.potentiallyUnwanted.filter(probe::isInstalled),
            isXposedInstalled = probe.isInstalled(KnownPackages.XPOSED),
            hasKernelSu = isKernelSu || rootManagers.any { it in KnownPackages.kernelSu },
            hasAPatch = isAPatch || KnownPackages.APATCH in rootManagers,
            bootState = probe.bootState()
        )
    }

    private fun searchDirectories(): List<String> {
        val fromPath = probe.searchPath.orEmpty().split(':').filter { it.isNotBlank() }.map { it.trimEnd('/') + "/" }
        return (BINARY_DIRECTORIES + fromPath).distinct()
    }

    private fun findBinary(name: String, directories: List<String>): String? =
        directories.map { it + name }.firstOrNull(probe::fileExists)

    /** Expects the Android 7+ format: `<device> on <mount point> type <filesystem> (<options>)`. */
    private fun isWritableSystemMount(line: String): Boolean {
        val parts = line.split(' ')
        if (parts.size < 6 || parts[2] !in READ_ONLY_PATHS) return false
        return "rw" in parts[5].trim('(', ')').split(',')
    }

    private companion object {
        val BINARY_DIRECTORIES = listOf(
            "/data/local/", "/data/local/bin/", "/data/local/xbin/", "/sbin/", "/su/bin/",
            "/system/bin/", "/system/bin/.ext/", "/system/bin/failsafe/", "/system/sd/xbin/",
            "/system/usr/we-need-root/", "/system/xbin/", "/system_ext/bin/", "/cache/", "/data/", "/dev/"
        )
        val READ_ONLY_PATHS = setOf(
            "/system", "/system/bin", "/system/sbin", "/system/xbin", "/vendor/bin", "/sbin", "/etc"
        )
        val KERNEL_SU = Regex("kernelsu|sukisu|[-_.]ksu", RegexOption.IGNORE_CASE)
        val DANGEROUS_PROPERTIES = mapOf("ro.debuggable" to "1", "ro.secure" to "0")
    }
}
