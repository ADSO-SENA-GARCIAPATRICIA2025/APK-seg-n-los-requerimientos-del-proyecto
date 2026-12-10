package com.adsoPatricia.footsy.data

import android.content.Context
import com.adsoPatricia.footsy.domain.Account
import com.adsoPatricia.footsy.domain.User
import com.adsoPatricia.footsy.domain.UserStore
import org.json.JSONObject

/** App-private local persistence. No credentials or requests are sent to Railway. */
class LocalUserStore(context: Context) : UserStore {
    private val preferences = context.applicationContext.getSharedPreferences("footsy_accounts", Context.MODE_PRIVATE)

    override fun find(email: String): Account? {
        val saved = preferences.getString("account:$email", null) ?: return null
        val data = JSONObject(saved)
        return Account(User(data.getString("name"), email, data.optString("phone")), data.getString("salt"), data.getString("hash"))
    }

    override fun save(account: Account) {
        val data = JSONObject().put("name", account.user.name).put("phone", account.user.phone)
            .put("salt", account.salt).put("hash", account.passwordHash)
        preferences.edit().putString("account:${account.user.email}", data.toString()).apply()
    }

    override var sessionEmail: String?
        get() = preferences.getString("session", null)
        set(value) { preferences.edit().putString("session", value).apply() }
}
