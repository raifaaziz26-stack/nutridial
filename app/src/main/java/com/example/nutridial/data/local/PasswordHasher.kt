package com.example.nutridial.data.local

import java.security.MessageDigest
import java.security.SecureRandom
import java.util.Base64
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

data class PasswordHash(val hash: String, val salt: String, val iterations: Int)

/**
 * Salted PBKDF2, so the password itself is never stored. Slow on purpose: call off the main thread.
 *
 * 600,000 iterations took over 5 seconds on an emulator. Fewer are acceptable here because the hash
 * never leaves the phone. The count is stored with each hash, so it can be raised later.
 */
class PasswordHasher(private val iterations: Int = 120_000) {
    fun hash(password: String): PasswordHash {
        val salt = ByteArray(16).also(SecureRandom()::nextBytes)
        return PasswordHash(
            encode(derive(password, salt, iterations)), encode(salt), iterations
        )
    }

    fun matches(password: String, stored: PasswordHash): Boolean = MessageDigest.isEqual(
        derive(password, decode(stored.salt), stored.iterations),
        decode(stored.hash)
    )

    private fun derive(password: String, salt: ByteArray, iterations: Int): ByteArray {
        val spec = PBEKeySpec(password.toCharArray(), salt, iterations, 256)
        try {
            return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).encoded
        } finally {
            spec.clearPassword()
        }
    }

    private fun encode(bytes: ByteArray) = Base64.getEncoder().encodeToString(bytes)
    private fun decode(text: String) = Base64.getDecoder().decode(text)
}
