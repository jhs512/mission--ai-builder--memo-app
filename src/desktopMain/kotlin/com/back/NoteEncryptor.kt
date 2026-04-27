package com.back

import java.security.SecureRandom
import java.util.Base64
import javax.crypto.Cipher
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.PBEKeySpec
import javax.crypto.spec.SecretKeySpec

internal const val RICH_SEPARATOR = "\n---MEMO_RICH---\n"

object NoteEncryptor {
    private const val ITERATIONS = 120_000
    private const val KEY_BITS = 256
    private const val IV_SIZE = 12
    private const val TAG_BITS = 128

    /** Returns (base64Ciphertext, base64Salt). */
    fun encrypt(plaintext: String, password: String): Pair<String, String> {
        val salt = ByteArray(16).also { SecureRandom().nextBytes(it) }
        val iv   = ByteArray(IV_SIZE).also { SecureRandom().nextBytes(it) }
        val key  = deriveKey(password, salt)
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.ENCRYPT_MODE, key, GCMParameterSpec(TAG_BITS, iv))
        val ct = cipher.doFinal(plaintext.toByteArray(Charsets.UTF_8))
        val enc = Base64.getEncoder()
        return enc.encodeToString(iv + ct) to enc.encodeToString(salt)
    }

    /** Returns decrypted plaintext, or null on wrong password / corruption. */
    fun decrypt(encoded: String, password: String, saltB64: String): String? = runCatching {
        val dec     = Base64.getDecoder()
        val salt    = dec.decode(saltB64)
        val payload = dec.decode(encoded)
        val iv      = payload.copyOfRange(0, IV_SIZE)
        val ct      = payload.copyOfRange(IV_SIZE, payload.size)
        val key     = deriveKey(password, salt)
        val cipher  = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.DECRYPT_MODE, key, GCMParameterSpec(TAG_BITS, iv))
        cipher.doFinal(ct).toString(Charsets.UTF_8)
    }.getOrNull()

    private fun deriveKey(password: String, salt: ByteArray): SecretKeySpec {
        val spec = PBEKeySpec(password.toCharArray(), salt, ITERATIONS, KEY_BITS)
        val raw  = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).encoded
        return SecretKeySpec(raw, "AES")
    }
}
