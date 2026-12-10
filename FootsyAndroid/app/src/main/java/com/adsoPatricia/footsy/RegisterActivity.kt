package com.adsoPatricia.footsy

import android.os.Bundle
import android.text.InputType
import com.adsoPatricia.footsy.ui.BaseActivity
import com.google.android.material.checkbox.MaterialCheckBox

class RegisterActivity : BaseActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        screen(R.layout.activity_register, R.string.register_title, R.string.register_subtitle)
        val name = field(R.id.name, R.string.full_name)
        val email = field(R.id.email, R.string.email, InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS)
        val password = field(R.id.password, R.string.password, InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD)
        val confirmation = field(R.id.confirmation, R.string.confirmation, InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD)
        val terms = MaterialCheckBox(this).apply { id = R.id.terms; setText(R.string.terms) }
        content.addView(terms)
        val status = feedback()
        button(R.id.register, R.string.register) {
            val n = name.text.toString(); val e = email.text.toString()
            val pass = password.text.toString(); val confirm = confirmation.text.toString(); val accepted = terms.isChecked
            submit(findViewById(R.id.register), status, { auth.register(n, e, pass, confirm, accepted) }) { result ->
                if (result.user != null) go(MainActivity::class.java, true) else showResult(status, result)
            }
        }
        button(R.id.back_login, R.string.back_login) { finish() }
    }
}
