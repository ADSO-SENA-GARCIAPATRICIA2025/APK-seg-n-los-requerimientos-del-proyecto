package com.adsoPatricia.footsy

import android.os.Bundle
import android.text.InputType
import com.adsoPatricia.footsy.ui.BaseActivity

class ProfileActivity : BaseActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (!requireUser()) return
        val user = auth.currentUser() ?: return
        screen(R.layout.activity_profile, R.string.profile, R.string.profile_subtitle)
        val name = field(R.id.name, R.string.full_name).apply { setText(user.name) }
        label(user.email)
        val phone = field(R.id.phone, R.string.phone, InputType.TYPE_CLASS_PHONE).apply { setText(user.phone) }
        val status = feedback()
        button(R.id.save_profile, R.string.save_profile) {
            val result = auth.updateProfile(name.text.toString(), phone.text.toString())
            showResult(status, result)
        }
        button(R.id.back_catalog, R.string.back_catalog) { finish() }
        button(R.id.logout, R.string.logout) { auth.logout(); go(LoginActivity::class.java, true) }
    }
}
