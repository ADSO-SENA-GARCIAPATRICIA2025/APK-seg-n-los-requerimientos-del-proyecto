package com.adsoPatricia.footsy.domain

import java.security.MessageDigest
import java.security.SecureRandom
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

/** Local demonstration: per-account salt and a slow password derivation function. */
class PasswordHasher {
    fun newSalt(): String = ByteArray(16).also { SecureRandom().nextBytes(it) }.toHex()

    fun hash(password: String, salt: String): String {
        val bytes = salt.chunked(2).map { it.toInt(16).toByte() }.toByteArray()
        val spec = PBEKeySpec(password.toCharArray(), bytes, 120_000, 256)
        return try {
            SecretKeyFactory.getInstance("PBKDF2WithHmacSHA1").generateSecret(spec).encoded.toHex()
        } finally { spec.clearPassword() }
    }

    fun matches(password: String, account: Account): Boolean = MessageDigest.isEqual(
        hash(password, account.salt).toByteArray(Charsets.UTF_8),
        account.passwordHash.toByteArray(Charsets.UTF_8)
    )

    private fun ByteArray.toHex() = joinToString("") { "%02x".format(it.toInt() and 255) }
}
