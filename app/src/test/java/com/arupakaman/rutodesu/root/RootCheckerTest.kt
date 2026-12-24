package com.arupakaman.rutodesu.root

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class RootCheckerTest {

    private class FakeProbe(
        override val buildTags: String? = "release-keys",
        override val searchPath: String? = "/product/bin:/system/bin/",
        override val kernelVersion: String? = "6.1.75-android14-11-g123-ab456",
        val files: Set<String> = emptySet(),
        val which: String? = null,
        val nativeSu: Boolean = false,
        val packages: Set<String> = emptySet(),
        val properties: Map<String, String> = mapOf("ro.debuggable" to "0", "ro.secure" to "1"),
        val mountLines: List<String> = listOf("/dev/block/dm-0 on /system type ext4 (ro,seclabel,relatime)"),
        val rootGranted: Boolean = false
    ) : RootProbe {
        var askedForRoot = false
        override fun fileExists(path: String) = path in files
        override fun whichSu() = which
        override fun nativeFindsAny(paths: List<String>) = nativeSu
        override fun isInstalled(packageName: String) = packageName in packages
        override fun systemProperties() = properties
        override fun mounts() = mountLines
        override fun bootState(): BootState? = null
        override fun isRootGranted(): Boolean {
            askedForRoot = true
            return rootGranted
        }
    }

    private fun signals(probe: RootProbe) = RootChecker(probe).check().signals

    @Test
    fun `clean device is not rooted and is never asked for root`() {
        val probe = FakeProbe(rootGranted = true)
        val report = RootChecker(probe).check()
        assertFalse(report.isRooted)
        assertNull(report.suPath)
        assertFalse(probe.askedForRoot)
    }

    @Test
    fun `su file that only shows up as a path counts as rooted`() {
        val report = RootChecker(FakeProbe(files = setOf("/system/xbin/su"))).check()
        assertEquals("/system/xbin/su", report.suPath)
        assertEquals(setOf(RootSignal.SU_BINARY), report.signals)
    }

    @Test
    fun `su is also found through which, the native check and PATH`() {
        assertEquals(setOf(RootSignal.SU_BINARY), signals(FakeProbe(which = "/debug_ramdisk/su")))
        assertEquals(setOf(RootSignal.SU_BINARY), signals(FakeProbe(nativeSu = true)))
        assertEquals("/product/bin/su", RootChecker(FakeProbe(files = setOf("/product/bin/su"))).check().suPath)
    }

    @Test
    fun `magisk, root manager and test keys each count`() {
        assertEquals(setOf(RootSignal.MAGISK_BINARY), signals(FakeProbe(files = setOf("/sbin/magisk"))))
        assertEquals(setOf(RootSignal.ROOT_MANAGER_APP), signals(FakeProbe(packages = setOf("com.topjohnwu.magisk"))))
        assertEquals(setOf(RootSignal.TEST_KEYS), signals(FakeProbe(buildTags = "test-keys")))
    }

    @Test
    fun `kernel root tools are found by app or by kernel name`() {
        fun check(probe: RootProbe) = RootChecker(probe).check()
        val bySuApp = check(FakeProbe(packages = setOf("me.weishu.kernelsu")))
        assertEquals(setOf(RootSignal.ROOT_MANAGER_APP), bySuApp.signals)
        assertTrue(bySuApp.hasKernelSu)
        assertFalse(bySuApp.hasAPatch)
        assertTrue(check(FakeProbe(packages = setOf("me.bmax.apatch"))).hasAPatch)

        val byKernel = check(FakeProbe(kernelVersion = "5.10.198-KernelSU-Next"))
        assertEquals(setOf(RootSignal.ROOT_KERNEL), byKernel.signals)
        assertTrue(byKernel.hasKernelSu)
        assertFalse(check(FakeProbe(kernelVersion = "4.14.190-perf-g12ksu34")).isRooted)
    }

    @Test
    fun `dangerous properties need an exact match`() {
        assertEquals(setOf(RootSignal.DANGEROUS_PROPERTY), signals(FakeProbe(properties = mapOf("ro.debuggable" to "1"))))
        assertEquals(setOf(RootSignal.DANGEROUS_PROPERTY), signals(FakeProbe(properties = mapOf("ro.secure" to "0"))))
        assertTrue(signals(FakeProbe(properties = mapOf("persist.ro.debuggable.x" to "1"))).isEmpty())
    }

    @Test
    fun `only writable system mounts count`() {
        fun mount(line: String) = signals(FakeProbe(mountLines = listOf(line)))
        assertEquals(setOf(RootSignal.WRITABLE_SYSTEM_PATH), mount("/dev/block/dm-0 on /system type ext4 (rw,seclabel)"))
        assertTrue(mount("/dev/block/dm-9 on /data type f2fs (rw,nosuid)").isEmpty())
        assertTrue(mount("/dev/block/dm-0 on /system type ext4 (ro,errors=rwx)").isEmpty())
        assertTrue(mount("garbage").isEmpty())
    }

    @Test
    fun `busybox and cloaking apps are reported but do not mean root`() {
        val report = RootChecker(
            FakeProbe(
                files = setOf("/system/bin/busybox"),
                packages = setOf(KnownPackages.XPOSED, "com.chelpus.luckypatcher")
            )
        ).check()
        assertFalse(report.isRooted)
        assertEquals("/system/bin/busybox", report.busyBoxPath)
        assertTrue(report.isXposedInstalled)
        assertEquals(listOf(KnownPackages.XPOSED), report.rootCloakingApps)
        assertEquals(listOf("com.chelpus.luckypatcher"), report.potentiallyUnwantedApps)
    }

    @Test
    fun `granted root is recorded`() {
        val probe = FakeProbe(files = setOf("/system/bin/su"), rootGranted = true)
        assertEquals(setOf(RootSignal.SU_BINARY, RootSignal.ROOT_GRANTED), signals(probe))
    }
}
