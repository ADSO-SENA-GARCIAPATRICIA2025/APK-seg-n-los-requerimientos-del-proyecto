package com.adsoPatricia.footsy.domain

import java.util.Locale

/** Business rules are independent of Activities and can be tested on the JVM. */
class AuthService(private val store: UserStore, private val hasher: PasswordHasher = PasswordHasher()) {
    private fun normalize(email: String) = email.trim().lowercase(Locale.ROOT)
    private fun validEmail(email: String) = email.length <= 254 &&
        Regex("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$").matches(email)

    fun register(name: String, email: String, password: String, confirmation: String, terms: Boolean): AuthResult {
        val cleanEmail = normalize(email)
        val error = when {
            name.trim().length !in 2..80 -> AuthError.NAME
            !validEmail(cleanEmail) -> AuthError.EMAIL
            password.length !in 8..128 -> AuthError.PASSWORD
            password != confirmation -> AuthError.CONFIRMATION
            !terms -> AuthError.TERMS
            store.find(cleanEmail) != null -> AuthError.DUPLICATE
            else -> null
        }
        if (error != null) return AuthResult(error = error)
        val user = User(name.trim(), cleanEmail)
        val salt = hasher.newSalt()
        store.save(Account(user, salt, hasher.hash(password, salt)))
        store.sessionEmail = cleanEmail
        return AuthResult(user)
    }

    fun login(email: String, password: String): AuthResult {
        val account = store.find(normalize(email))
        if (account == null || !hasher.matches(password, account)) return AuthResult(error = AuthError.CREDENTIALS)
        store.sessionEmail = account.user.email
        return AuthResult(account.user)
    }

    fun currentUser(): User? = store.sessionEmail?.let { store.find(it)?.user }

    fun updateProfile(name: String, phone: String): AuthResult {
        val user = currentUser() ?: return AuthResult(error = AuthError.SESSION)
        if (name.trim().length !in 2..80) return AuthResult(error = AuthError.NAME)
        if (phone.isNotBlank() && !Regex("^[+0-9 ()-]{7,20}$").matches(phone.trim())) return AuthResult(error = AuthError.PHONE)
        val account = store.find(user.email) ?: return AuthResult(error = AuthError.SESSION)
        val updated = user.copy(name = name.trim(), phone = phone.trim())
        store.save(account.copy(user = updated))
        return AuthResult(updated)
    }

    fun logout() { store.sessionEmail = null }
}
