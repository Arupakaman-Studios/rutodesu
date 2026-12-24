package com.arupakaman.rutodesu.root

import java.nio.ByteBuffer

/**
 * How the phone started up, as recorded by its secure hardware in a key attestation certificate.
 * Shown for information only: an unlocked bootloader makes rooting possible but is not root, and
 * root tools can fake this record.
 */
data class BootState(
    val securityLevel: SecurityLevel,
    /** Null when the certificate doesn't say. */
    val isBootloaderLocked: Boolean?,
    val verifiedBoot: VerifiedBoot?
) {
    // The order of both enums is the numbering used in the certificate.
    enum class SecurityLevel { SOFTWARE, TRUSTED_ENVIRONMENT, STRONGBOX }
    enum class VerifiedBoot { VERIFIED, SELF_SIGNED, UNVERIFIED, FAILED }

    companion object {
        /** Where a certificate keeps its attestation record. */
        const val EXTENSION_OID = "1.3.6.1.4.1.11129.2.1.17"

        private const val OCTET_STRING = 0x04
        private const val SEQUENCE = 0x30
        private const val ROOT_OF_TRUST = 0xBF8540 // [704] EXPLICIT

        /**
         * Reads the raw value of the [EXTENSION_OID] extension, or returns null if it is malformed.
         * Format: https://source.android.com/docs/security/features/keystore/attestation#schema
         */
        fun parse(extension: ByteArray): BootState? = runCatching {
            val record = Der.read(extension).single { it.tag == OCTET_STRING }.children().single { it.tag == SEQUENCE }
            val fields = record.children()
            val level = SecurityLevel.entries[fields[1].number()]
            // Fields 6 and 7 list what the system and the secure hardware vouch for.
            val rootOfTrust = listOf(fields[7], fields[6])
                .firstNotNullOfOrNull { list -> list.children().firstOrNull { it.tag == ROOT_OF_TRUST } }
                ?.children()?.single()?.children()
            BootState(
                securityLevel = level,
                isBootloaderLocked = rootOfTrust?.let { it[1].number() != 0 },
                verifiedBoot = rootOfTrust?.let { VerifiedBoot.entries[it[2].number()] }
            )
        }.getOrNull()
    }
}

/** The small part of the DER binary format needed to walk through an attestation record. */
private class Der(val tag: Int, private val value: ByteArray) {

    fun children(): List<Der> = read(value)

    fun number(): Int = value.fold(0) { total, byte -> (total shl 8) or (byte.toInt() and 0xFF) }

    companion object {
        fun read(bytes: ByteArray): List<Der> {
            val buffer = ByteBuffer.wrap(bytes)
            return buildList {
                while (buffer.hasRemaining()) {
                    val tag = buffer.readTag()
                    val value = ByteArray(buffer.readLength())
                    buffer.get(value)
                    add(Der(tag, value))
                }
            }
        }

        private fun ByteBuffer.unsigned() = get().toInt() and 0xFF

        /** All bytes of the tag as one number. */
        private fun ByteBuffer.readTag(): Int {
            var byte = unsigned()
            var tag = byte
            if (byte and 0x1F == 0x1F) {
                do {
                    byte = unsigned()
                    tag = (tag shl 8) or byte
                } while (byte and 0x80 != 0)
            }
            return tag
        }

        private fun ByteBuffer.readLength(): Int {
            val first = unsigned()
            if (first < 0x80) return first
            var length = 0
            repeat(first and 0x7F) { length = (length shl 8) or unsigned() }
            require(length in 0..remaining())
            return length
        }
    }
}
