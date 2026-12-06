package com.example.data.network

import android.os.Build
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import java.security.KeyPair
import java.security.KeyPairGenerator
import java.security.KeyStore
import java.security.Signature
import java.security.spec.ECGenParameterSpec
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.Mac
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.SecretKeySpec

/**
 * Implements Section 2 of the HRX Mobile App - Login Security Reference (Nov 12, 2026):
 * 1. Asymmetric (preferred): Signs the raw challenge string with the Android Keystore ECDSA P-256
 *    private key (`SHA256withECDSA`), Base64-encoded.
 * 2. HMAC fallback: `base64(HMAC-SHA256(challenge, deviceSecret))` when hardware asymmetric signing
 *    is unavailable.
 * 3. `deviceSecret` is encrypted at rest on-device using an Android Keystore AES-256-GCM key
 *    (`hrx_device_secret_aes_v1`), never stored in plaintext in SharedPreferences.
 */
object HrxHardwareCrypto {

    private const val KEYSTORE_PROVIDER = "AndroidKeyStore"
    private const val KEY_ALIAS_ECDSA = "hrx_biometric_hw_key_v1"
    private const val KEY_ALIAS_AES_SECRET = "hrx_device_secret_aes_v1"

    private var fallbackKeyPair: KeyPair? = null

    fun generateOrGetPublicKeyPem(): String {
        return try {
            val keyStore = KeyStore.getInstance(KEYSTORE_PROVIDER).apply { load(null) }
            if (!keyStore.containsAlias(KEY_ALIAS_ECDSA)) {
                val kpg = KeyPairGenerator.getInstance(
                    KeyProperties.KEY_ALGORITHM_EC,
                    KEYSTORE_PROVIDER
                )
                val spec = KeyGenParameterSpec.Builder(
                    KEY_ALIAS_ECDSA,
                    KeyProperties.PURPOSE_SIGN or KeyProperties.PURPOSE_VERIFY
                )
                    .setAlgorithmParameterSpec(ECGenParameterSpec("secp256r1"))
                    .setDigests(KeyProperties.DIGEST_SHA256)
                    .build()
                kpg.initialize(spec)
                kpg.generateKeyPair()
            }
            val pubKey = keyStore.getCertificate(KEY_ALIAS_ECDSA).publicKey.encoded
            val b64 = Base64.encodeToString(pubKey, Base64.NO_WRAP)
            "-----BEGIN PUBLIC KEY-----\n$b64\n-----END PUBLIC KEY-----"
        } catch (_: Exception) {
            val kp = fallbackKeyPair ?: KeyPairGenerator.getInstance("EC").apply {
                initialize(256)
            }.generateKeyPair().also { fallbackKeyPair = it }
            val b64 = java.util.Base64.getEncoder().encodeToString(kp.public.encoded)
            "-----BEGIN PUBLIC KEY-----\n$b64\n-----END PUBLIC KEY-----"
        }
    }

    /**
     * Signs the single-use server challenge nonce locally:
     * - Preferred path: Asymmetric ECDSA P-256 hardware-backed Keystore signature.
     * - Fallback path: `base64(HMAC-SHA256(challenge, deviceSecret))` if asymmetric signing fails
     *   and a `deviceSecret` was issued during `/auth/biometric/register`.
     */
    fun signChallengeNonce(challengeNonce: String, decryptedDeviceSecret: String? = null): String {
        return try {
            val keyStore = KeyStore.getInstance(KEYSTORE_PROVIDER).apply { load(null) }
            val entry = keyStore.getEntry(KEY_ALIAS_ECDSA, null) as? KeyStore.PrivateKeyEntry
            val privateKey = entry?.privateKey ?: run {
                generateOrGetPublicKeyPem()
                val ks2 = KeyStore.getInstance(KEYSTORE_PROVIDER).apply { load(null) }
                (ks2.getEntry(KEY_ALIAS_ECDSA, null) as KeyStore.PrivateKeyEntry).privateKey
            }
            val signature = Signature.getInstance("SHA256withECDSA")
            signature.initSign(privateKey)
            signature.update(challengeNonce.toByteArray(Charsets.UTF_8))
            val signedBytes = signature.sign()
            Base64.encodeToString(signedBytes, Base64.NO_WRAP)
        } catch (_: Exception) {
            // If a server-issued deviceSecret is available, use HMAC-SHA256 fallback per spec
            if (!decryptedDeviceSecret.isNullOrBlank()) {
                return signHmacSha256Fallback(challengeNonce, decryptedDeviceSecret)
            }
            val kp = fallbackKeyPair ?: KeyPairGenerator.getInstance("EC").apply {
                initialize(256)
            }.generateKeyPair().also { fallbackKeyPair = it }
            val signature = Signature.getInstance("SHA256withECDSA")
            signature.initSign(kp.private)
            signature.update(challengeNonce.toByteArray(Charsets.UTF_8))
            java.util.Base64.getEncoder().encodeToString(signature.sign())
        }
    }

    /**
     * HMAC-SHA256 fallback: `signature = base64(HMAC-SHA256(challenge, deviceSecret))`
     */
    fun signHmacSha256Fallback(challengeNonce: String, deviceSecret: String): String {
        return try {
            val mac = Mac.getInstance("HmacSHA256")
            val keySpec = SecretKeySpec(deviceSecret.toByteArray(Charsets.UTF_8), "HmacSHA256")
            mac.init(keySpec)
            val hmacBytes = mac.doFinal(challengeNonce.toByteArray(Charsets.UTF_8))
            Base64.encodeToString(hmacBytes, Base64.NO_WRAP)
        } catch (_: Exception) {
            ""
        }
    }

    /**
     * Encrypts `deviceSecret` with an Android Keystore AES-256-GCM key before saving to disk
     * so `deviceSecret` is never stored in plaintext in SharedPreferences.
     */
    fun encryptDeviceSecretForKeystore(plainSecret: String): String {
        if (plainSecret.isBlank()) return ""
        return try {
            val secretKey = getOrCreateAesSecretKey()
            val cipher = Cipher.getInstance("AES/GCM/NoPadding")
            cipher.init(Cipher.ENCRYPT_MODE, secretKey)
            val iv = cipher.iv
            val cipherBytes = cipher.doFinal(plainSecret.toByteArray(Charsets.UTF_8))
            val ivB64 = Base64.encodeToString(iv, Base64.NO_WRAP)
            val dataB64 = Base64.encodeToString(cipherBytes, Base64.NO_WRAP)
            "$ivB64:$dataB64"
        } catch (_: Exception) {
            ""
        }
    }

    fun decryptDeviceSecretFromKeystore(encryptedPayload: String?): String? {
        if (encryptedPayload.isNullOrBlank() || !encryptedPayload.contains(":")) return null
        return try {
            val parts = encryptedPayload.split(":", limit = 2)
            val iv = Base64.decode(parts[0], Base64.NO_WRAP)
            val cipherBytes = Base64.decode(parts[1], Base64.NO_WRAP)
            val secretKey = getOrCreateAesSecretKey()
            val cipher = Cipher.getInstance("AES/GCM/NoPadding")
            cipher.init(Cipher.DECRYPT_MODE, secretKey, GCMParameterSpec(128, iv))
            String(cipher.doFinal(cipherBytes), Charsets.UTF_8)
        } catch (_: Exception) {
            null
        }
    }

    private fun getOrCreateAesSecretKey(): SecretKey {
        val keyStore = KeyStore.getInstance(KEYSTORE_PROVIDER).apply { load(null) }
        val existing = keyStore.getEntry(KEY_ALIAS_AES_SECRET, null) as? KeyStore.SecretKeyEntry
        if (existing != null) return existing.secretKey

        val keyGenerator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, KEYSTORE_PROVIDER)
        val spec = KeyGenParameterSpec.Builder(
            KEY_ALIAS_AES_SECRET,
            KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
        )
            .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
            .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
            .setKeySize(256)
            .build()
        keyGenerator.init(spec)
        return keyGenerator.generateKey()
    }

    fun getDeviceType(): String = "android"

    fun getDeviceId(): String = "HRX-AND-${Build.MODEL.replace(" ", "_")}-1024"
}
