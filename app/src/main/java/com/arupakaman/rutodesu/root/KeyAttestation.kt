package com.arupakaman.rutodesu.root

import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import java.security.KeyPairGenerator
import java.security.KeyStore
import java.security.SecureRandom
import java.security.cert.X509Certificate

/** Creates a throwaway key to get a certificate describing how the phone started up. */
object KeyAttestation {

    private const val KEYSTORE = "AndroidKeyStore"
    private const val ALIAS = "boot_state"

    /** Null if the phone doesn't support key attestation. May take a second or more. */
    fun readBootState(): BootState? = runCatching {
        val keyStore = KeyStore.getInstance(KEYSTORE).apply { load(null) }
        try {
            val spec = KeyGenParameterSpec.Builder(ALIAS, KeyProperties.PURPOSE_SIGN)
                .setDigests(KeyProperties.DIGEST_SHA256)
                .setAttestationChallenge(ByteArray(16).also(SecureRandom()::nextBytes))
                .build()
            KeyPairGenerator.getInstance(KeyProperties.KEY_ALGORITHM_EC, KEYSTORE).apply { initialize(spec) }.generateKeyPair()
            (keyStore.getCertificate(ALIAS) as X509Certificate)
                .getExtensionValue(BootState.EXTENSION_OID)
                ?.let(BootState::parse)
        } finally {
            keyStore.deleteEntry(ALIAS)
        }
    }.getOrNull()
}
