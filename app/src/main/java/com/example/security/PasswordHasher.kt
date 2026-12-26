package com.example.security

import android.os.Build
import android.util.Base64
import java.security.MessageDigest
import java.security.SecureRandom
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

/**
 * Cryptographic password hashing helper using per-user salted PBKDF2
 * with constant-time digest verification.
 */
object PasswordHasher {
  private const val SALT_BYTES = 16
  private const val KEY_LENGTH_BITS = 256
  private const val DEFAULT_ITERATIONS = 120_000
  private const val ALG_SHA256 = "PBKDF2WithHmacSHA256"
  private const val ALG_SHA1 = "PBKDF2WithHmacSHA1"

  private val secureRandom = SecureRandom()

  private fun preferredAlgorithm(): String =
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) ALG_SHA256 else ALG_SHA1

  fun hash(password: String): String {
    val chars = password.toCharArray()
    try {
      val algorithm = preferredAlgorithm()
      val salt = ByteArray(SALT_BYTES)
      secureRandom.nextBytes(salt)
      val derived = deriveKey(chars, salt, DEFAULT_ITERATIONS, algorithm)
      val saltEncoded = Base64.encodeToString(salt, Base64.NO_WRAP)
      val hashEncoded = Base64.encodeToString(derived, Base64.NO_WRAP)
      return "$algorithm$$DEFAULT_ITERATIONS$$saltEncoded$$hashEncoded"
    } finally {
      chars.fill('\u0000')
    }
  }

  fun verify(password: String, storedHash: String): Boolean {
    val parts = storedHash.split('$')
    if (parts.size != 4) return false
    val algorithm = parts[0]
    if (algorithm != ALG_SHA256 && algorithm != ALG_SHA1) return false
    val iterations = parts[1].toIntOrNull() ?: return false
    if (iterations !in 10_000..1_000_000) return false
    val salt = runCatching { Base64.decode(parts[2], Base64.NO_WRAP) }.getOrNull() ?: return false
    val expected = runCatching { Base64.decode(parts[3], Base64.NO_WRAP) }.getOrNull() ?: return false
    val chars = password.toCharArray()
    return try {
      val actual = deriveKey(chars, salt, iterations, algorithm)
      MessageDigest.isEqual(actual, expected)
    } catch (_: Exception) {
      false
    } finally {
      chars.fill('\u0000')
    }
  }

  private fun deriveKey(
    passwordChars: CharArray,
    salt: ByteArray,
    iterations: Int,
    algorithm: String,
  ): ByteArray {
    val spec = PBEKeySpec(passwordChars, salt, iterations, KEY_LENGTH_BITS)
    return try {
      SecretKeyFactory.getInstance(algorithm).generateSecret(spec).encoded
    } finally {
      spec.clearPassword()
    }
  }
}
