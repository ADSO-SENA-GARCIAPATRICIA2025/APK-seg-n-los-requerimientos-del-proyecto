package com.adsoPatricia.footsy.domain

data class User(val name: String, val email: String, val phone: String = "")
data class Account(val user: User, val salt: String, val passwordHash: String)
enum class AuthError { NAME, EMAIL, PASSWORD, CONFIRMATION, TERMS, DUPLICATE, CREDENTIALS, PHONE, SESSION }
data class AuthResult(val user: User? = null, val error: AuthError? = null)

interface UserStore {
    fun find(email: String): Account?
    fun save(account: Account)
    var sessionEmail: String?
}
