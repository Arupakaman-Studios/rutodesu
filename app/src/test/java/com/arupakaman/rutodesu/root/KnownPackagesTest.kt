package com.arupakaman.rutodesu.root

import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Test

class KnownPackagesTest {

    @Test
    fun `manifest queries match the known packages`() {
        val manifest = File("src/main/AndroidManifest.xml").readText()
        val declared = Regex("""<package android:name="([^"]+)"""").findAll(manifest).map { it.groupValues[1] }.toList()
        assertEquals(KnownPackages.all.sorted(), declared.sorted())
    }
}
