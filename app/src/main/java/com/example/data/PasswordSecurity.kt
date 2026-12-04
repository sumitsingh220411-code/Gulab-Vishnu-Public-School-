package com.example.data

import java.security.MessageDigest
import java.security.SecureRandom
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

object PasswordSecurity {
    private const val PBKDF2_ALGORITHM = "PBKDF2WithHmacSHA256"
    private const val ITERATIONS = 65_536
    private const val KEY_LENGTH_BITS = 256
    private const val SALT_BYTES = 16
    private const val PASSWORD_CHARS = "ABCDEFGHJKLMNPQRSTUVWXYZabcdefghjkmnpqrstuvwxyz23456789@#$"
    private val secureRandom = SecureRandom()

    fun normalizeUserId(raw: String): String {
        return raw.trim().uppercase().replace(" ", "")
    }

    fun isValidUserId(normalized: String): Boolean {
        return normalized.length in 3..32 && normalized.matches(Regex("^[A-Z0-9_\\-]+$"))
    }

    fun generateSaltHex(): String {
        val bytes = ByteArray(SALT_BYTES)
        secureRandom.nextBytes(bytes)
        return bytes.toHexString()
    }

    fun hashPassword(password: String, saltHex: String): String {
        val saltBytes = saltHex.hexToBytes()
        val spec = PBEKeySpec(password.trim().toCharArray(), saltBytes, ITERATIONS, KEY_LENGTH_BITS)
        return try {
            val factory = SecretKeyFactory.getInstance(PBKDF2_ALGORITHM)
            factory.generateSecret(spec).encoded.toHexString()
        } finally {
            spec.clearPassword()
        }
    }

    fun verifyPassword(password: String, saltHex: String, expectedHashHex: String): Boolean {
        if (saltHex.isBlank() || expectedHashHex.isBlank()) return false
        val actual = hashPassword(password, saltHex).hexToBytes()
        val expected = expectedHashHex.hexToBytes()
        return MessageDigest.isEqual(actual, expected)
    }

    fun generateTemporaryPassword(length: Int = 8): String {
        return buildString(length) {
            repeat(length) {
                append(PASSWORD_CHARS[secureRandom.nextInt(PASSWORD_CHARS.length)])
            }
        }
    }

    fun suggestNextUserId(role: UserRole, existingIds: Collection<String>): String {
        val prefix = when (role) {
            UserRole.STUDENT -> "GVPS"
            UserRole.TEACHER -> "GVPST"
            UserRole.ADMIN -> "GVPSADM"
        }
        val digits = when (role) {
            UserRole.STUDENT -> 4
            UserRole.TEACHER -> 3
            UserRole.ADMIN -> 2
        }
        val existingSet = existingIds.map { normalizeUserId(it) }.toSet()
        var counter = 1
        while (counter < 99999) {
            val candidate = prefix + counter.toString().padStart(digits, '0')
            if (candidate !in existingSet) return candidate
            counter++
        }
        return "${prefix}9999"
    }

    private fun ByteArray.toHexString(): String =
        joinToString(separator = "") { "%02x".format(it) }

    private fun String.hexToBytes(): ByteArray {
        if (length % 2 != 0) return ByteArray(0)
        return ByteArray(length / 2) { i ->
            substring(i * 2, i * 2 + 2).toInt(16).toByte()
        }
    }
}
