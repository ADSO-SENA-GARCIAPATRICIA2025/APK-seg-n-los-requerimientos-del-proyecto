package com.adsoPatricia.footsy

import android.os.Bundle
import android.text.InputType
import com.adsoPatricia.footsy.ui.BaseActivity

class LoginActivity : BaseActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        screen(R.layout.activity_login, R.string.welcome, R.string.login_subtitle)
        val email = field(R.id.email, R.string.email, InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS)
        val password = field(R.id.password, R.string.password, InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD)
        val status = feedback()
        button(R.id.login, R.string.login) {
            val emailValue = email.text.toString(); val passwordValue = password.text.toString()
            submit(findViewById(R.id.login), status, { auth.login(emailValue, passwordValue) }) { result ->
                if (result.user != null) go(MainActivity::class.java, true) else showResult(status, result)
            }
        }
        button(R.id.open_register, R.string.open_register) { go(RegisterActivity::class.java) }
    }
}
