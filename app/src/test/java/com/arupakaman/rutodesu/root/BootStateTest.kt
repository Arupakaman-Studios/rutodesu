package com.arupakaman.rutodesu.root

import com.arupakaman.rutodesu.root.BootState.SecurityLevel
import com.arupakaman.rutodesu.root.BootState.VerifiedBoot
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class BootStateTest {

    private fun der(tag: Int, vararg content: ByteArray): ByteArray {
        val value = content.fold(byteArrayOf(), ByteArray::plus)
        val tagBytes = listOf(tag shr 16, tag shr 8, tag).map { it and 0xFF }.dropWhile { it == 0 }
        val length = if (value.size < 128) listOf(value.size) else listOf(0x82, value.size shr 8, value.size and 0xFF)
        return (tagBytes + length).map(Int::toByte).toByteArray() + value
    }

    private fun number(tag: Int, value: Int) = der(tag, byteArrayOf(value.toByte()))

    private fun rootOfTrust(locked: Boolean, state: Int) = der(
        0xBF8540,
        der(0x30, der(0x04, ByteArray(32)), number(0x01, if (locked) 0xFF else 0), number(0x0A, state), der(0x04, ByteArray(32)))
    )

    private fun extension(level: Int, software: ByteArray = byteArrayOf(), hardware: ByteArray = byteArrayOf()) = der(
        0x04,
        der(
            0x30,
            number(0x02, 100), number(0x0A, level), number(0x02, 100), number(0x0A, level),
            der(0x04, ByteArray(16)), der(0x04),
            der(0x30, software), der(0x30, hardware)
        )
    )

    // Another entry before the one we want, as in real certificates.
    private val origin = der(0xBF853E, number(0x02, 0))

    @Test
    fun `reads a locked phone`() {
        assertEquals(
            BootState(SecurityLevel.TRUSTED_ENVIRONMENT, isBootloaderLocked = true, VerifiedBoot.VERIFIED),
            BootState.parse(extension(level = 1, hardware = origin + rootOfTrust(locked = true, state = 0)))
        )
    }

    @Test
    fun `reads an unlocked phone`() {
        assertEquals(
            BootState(SecurityLevel.STRONGBOX, isBootloaderLocked = false, VerifiedBoot.UNVERIFIED),
            BootState.parse(extension(level = 2, hardware = origin + rootOfTrust(locked = false, state = 2)))
        )
    }

    @Test
    fun `missing boot details are unknown`() {
        assertEquals(BootState(SecurityLevel.SOFTWARE, null, null), BootState.parse(extension(level = 0)))
    }

    @Test
    fun `malformed data gives null`() {
        assertNull(BootState.parse(byteArrayOf()))
        assertNull(BootState.parse(byteArrayOf(0x04, 0x7F, 0x30)))
        assertNull(BootState.parse(extension(level = 9)))
        assertNull(BootState.parse(extension(level = 1).copyOf(20)))
    }
}
