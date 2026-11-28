package com.example.hallbookingsystem.util

import java.security.MessageDigest
import java.security.SecureRandom
import java.util.Base64
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

object PasswordUtils {
    private const val ALGORITHM = "PBKDF2WithHmacSHA256"
    private const val ITERATIONS = 65_536
    private const val KEY_LENGTH_BITS = 256
    private const val SALT_LENGTH_BYTES = 16
    private val secureRandom = SecureRandom()

    data class PasswordHash(val hash: String, val salt: String)

    fun createHash(password: String): PasswordHash {
        val salt = ByteArray(SALT_LENGTH_BYTES).also(secureRandom::nextBytes)
        val derived = derive(password, salt)
        return PasswordHash(
            hash = Base64.getEncoder().encodeToString(derived),
            salt = Base64.getEncoder().encodeToString(salt),
        )
    }

    fun verify(password: String, expectedHash: String, salt: String): Boolean = try {
        val decodedHash = Base64.getDecoder().decode(expectedHash)
        val decodedSalt = Base64.getDecoder().decode(salt)
        MessageDigest.isEqual(decodedHash, derive(password, decodedSalt))
    } catch (_: IllegalArgumentException) {
        false
    }

    private fun derive(password: String, salt: ByteArray): ByteArray {
        val spec = PBEKeySpec(password.toCharArray(), salt, ITERATIONS, KEY_LENGTH_BITS)
        return try {
            SecretKeyFactory.getInstance(ALGORITHM).generateSecret(spec).encoded
        } finally {
            spec.clearPassword()
        }
    }
}
