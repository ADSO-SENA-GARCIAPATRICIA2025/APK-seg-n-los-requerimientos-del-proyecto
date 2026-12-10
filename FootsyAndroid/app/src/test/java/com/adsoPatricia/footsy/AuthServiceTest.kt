package com.adsoPatricia.footsy

import com.adsoPatricia.footsy.data.CatalogRepository
import com.adsoPatricia.footsy.domain.*
import org.junit.Assert.*
import org.junit.Test

private class MemoryStore : UserStore {
    val accounts = mutableMapOf<String, Account>()
    override fun find(email: String) = accounts[email]
    override fun save(account: Account) { accounts[account.user.email] = account }
    override var sessionEmail: String? = null
}

/** Module behavior: invalid inputs, authentication, session, profile and catalog. */
class AuthServiceTest {
    private val store = MemoryStore()
    private val auth = AuthService(store)
    private fun register(name: String = "Patricia García", email: String = "patricia@example.com",
                         password: String = "Footsy2026", confirmation: String = password,
                         terms: Boolean = true) = auth.register(name, email, password, confirmation, terms)

    @Test fun registrationCreatesAccountAndSession() {
        assertEquals("Patricia García", register().user?.name)
        assertEquals("patricia@example.com", auth.currentUser()?.email)
    }
    @Test fun emailIsNormalizedAndNameIsTrimmed() {
        assertEquals("Patricia", register(" Patricia ", " PATRICIA@EXAMPLE.COM ").user?.name)
        assertNotNull(store.find("patricia@example.com"))
    }
    @Test fun rejectsEmptyName() { assertEquals(AuthError.NAME, register(name = " ").error) }
    @Test fun rejectsInvalidEmail() { assertEquals(AuthError.EMAIL, register(email = "incorrecto").error) }
    @Test fun rejectsEmailWithSpaces() { assertEquals(AuthError.EMAIL, register(email = "mi correo@example.com").error) }
    @Test fun rejectsShortPassword() { assertEquals(AuthError.PASSWORD, register(password = "123").error) }
    @Test fun rejectsDifferentPasswords() { assertEquals(AuthError.CONFIRMATION, register(confirmation = "otra").error) }
    @Test fun requiresConsent() { assertEquals(AuthError.TERMS, register(terms = false).error) }
    @Test fun rejectsDuplicateWithoutOverwritingAccount() {
        register(); val previous = store.find("patricia@example.com")
        assertEquals(AuthError.DUPLICATE, register(name = "Otra persona").error)
        assertEquals(previous, store.find("patricia@example.com"))
    }
    @Test fun invalidRegistrationDoesNotCreateSession() {
        register(email = "incorrecto")
        assertTrue(store.accounts.isEmpty()); assertNull(auth.currentUser())
    }
    @Test fun loginAcceptsRegisteredPassword() {
        register(); auth.logout()
        assertNotNull(auth.login("PATRICIA@example.com", "Footsy2026").user)
    }
    @Test fun loginRejectsWrongPassword() {
        register(); auth.logout()
        assertEquals(AuthError.CREDENTIALS, auth.login("patricia@example.com", "incorrecta").error)
        assertNull(auth.currentUser())
    }
    @Test fun loginRejectsUnknownAccount() {
        assertEquals(AuthError.CREDENTIALS, auth.login("no@example.com", "Footsy2026").error)
    }
    @Test fun logoutClearsSessionAndPreservesAccount() {
        register(); auth.logout(); assertNull(auth.currentUser()); assertEquals(1, store.accounts.size)
    }
    @Test fun passwordsAreStoredAsSaltedHashes() {
        register(); val account = store.find("patricia@example.com")!!
        assertNotEquals("Footsy2026", account.passwordHash)
        assertEquals(64, account.passwordHash.length); assertEquals(32, account.salt.length)
    }
    @Test fun equalPasswordsHaveDifferentSaltsAndHashes() {
        register(); register(email = "otra@example.com")
        val one = store.find("patricia@example.com")!!; val two = store.find("otra@example.com")!!
        assertNotEquals(one.salt, two.salt); assertNotEquals(one.passwordHash, two.passwordHash)
    }
    @Test fun profileUpdatesNameAndPhoneWithoutChangingCredentials() {
        register(); val hash = store.find("patricia@example.com")!!.passwordHash
        assertEquals("Jeanny", auth.updateProfile("Jeanny", "+39 3331234567").user?.name)
        assertEquals("+39 3331234567", auth.currentUser()?.phone)
        assertEquals(hash, store.find("patricia@example.com")!!.passwordHash)
    }
    @Test fun profileRejectsInvalidPhoneAndPreservesData() {
        register(); assertEquals(AuthError.PHONE, auth.updateProfile("Jeanny", "abc").error)
        assertEquals("Patricia García", auth.currentUser()?.name)
    }
    @Test fun profileRequiresSession() { assertEquals(AuthError.SESSION, auth.updateProfile("Jeanny", "").error) }
    @Test fun profileAllowsEmptyOptionalPhone() { register(); assertNull(auth.updateProfile("Jeanny", "").error) }
    @Test fun sessionCanBeReadByAnotherServiceInstance() { register(); assertNotNull(AuthService(store).currentUser()) }
    @Test fun catalogReturnsAllProductsForEmptySearch() { assertEquals(4, CatalogRepository().search("").size) }
    @Test fun catalogSearchMatchesNameCaseInsensitively() { assertEquals(2, CatalogRepository().search(" RUNNER ").single().id) }
    @Test fun catalogSearchMatchesCategory() { assertEquals(2, CatalogRepository().search("casual").size) }
    @Test fun catalogReturnsEmptyForUnknownProduct() { assertTrue(CatalogRepository().search("inexistente").isEmpty()) }
}
