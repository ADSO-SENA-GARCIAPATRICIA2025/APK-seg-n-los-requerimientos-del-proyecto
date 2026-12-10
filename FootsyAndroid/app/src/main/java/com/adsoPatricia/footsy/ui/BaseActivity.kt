package com.adsoPatricia.footsy.ui

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.text.InputType
import android.view.View
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.adsoPatricia.footsy.LoginActivity
import com.adsoPatricia.footsy.R
import com.adsoPatricia.footsy.data.LocalUserStore
import com.adsoPatricia.footsy.domain.AuthError
import com.adsoPatricia.footsy.domain.AuthResult
import com.adsoPatricia.footsy.domain.AuthService
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout
import java.util.concurrent.Executors

/** Shared presentation components: screen shell, fields, buttons and async work. */
abstract class BaseActivity : AppCompatActivity() {
    protected lateinit var content: LinearLayout
    protected val auth by lazy { AuthService(LocalUserStore(this)) }
    private val worker = Executors.newSingleThreadExecutor()

    protected fun screen(layout: Int, title: Int, description: Int) {
        setContentView(layout)
        content = findViewById(R.id.content)
        val root = findViewById<View>(R.id.main)
        ViewCompat.setOnApplyWindowInsetsListener(root) { view, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            view.setPadding(bars.left, bars.top, bars.right, bars.bottom); insets
        }
        content.addView(ImageView(this).apply {
            setImageResource(R.drawable.footsy); contentDescription = getString(R.string.app_name)
            adjustViewBounds = true
        }, LinearLayout.LayoutParams(dp(150), dp(44)).apply { bottomMargin = dp(28) })
        label(getString(title), 30f)
        label(getString(description), 15f)
    }

    protected fun label(value: String, size: Float = 16f): TextView = TextView(this).apply {
        text = value; textSize = size; setTextColor(Color.rgb(26, 26, 26))
        content.addView(this, LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = dp(16) })
    }

    protected fun field(id: Int, hint: Int, type: Int = InputType.TYPE_CLASS_TEXT): TextInputEditText {
        val wrapper = TextInputLayout(this).apply {
            this.hint = getString(hint); boxBackgroundMode = TextInputLayout.BOX_BACKGROUND_OUTLINE
            setBoxCornerRadii(dp(12).toFloat(), dp(12).toFloat(), dp(12).toFloat(), dp(12).toFloat())
            if (type and InputType.TYPE_TEXT_VARIATION_PASSWORD != 0 && type and InputType.TYPE_MASK_CLASS == InputType.TYPE_CLASS_TEXT) {
                endIconMode = TextInputLayout.END_ICON_PASSWORD_TOGGLE
            }
        }
        val input = TextInputEditText(this).apply { this.id = id; inputType = type; isSingleLine = true }
        wrapper.addView(input, LinearLayout.LayoutParams(-1, -2))
        content.addView(wrapper, LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = dp(14) })
        return input
    }

    protected fun button(id: Int, text: Int, action: () -> Unit): MaterialButton = MaterialButton(this).apply {
        this.id = id; setText(text); isAllCaps = false; cornerRadius = dp(14)
        content.addView(this, LinearLayout.LayoutParams(-1, dp(56)).apply { topMargin = dp(8) })
        setOnClickListener { action() }
    }

    protected fun feedback() = label("").apply { id = R.id.feedback; accessibilityLiveRegion = View.ACCESSIBILITY_LIVE_REGION_POLITE }

    protected fun showResult(view: TextView, result: AuthResult) {
        val message = when (result.error) {
            AuthError.NAME -> R.string.error_name
            AuthError.EMAIL -> R.string.error_email
            AuthError.PASSWORD -> R.string.error_password
            AuthError.CONFIRMATION -> R.string.error_confirmation
            AuthError.TERMS -> R.string.error_terms
            AuthError.DUPLICATE -> R.string.error_duplicate
            AuthError.CREDENTIALS -> R.string.error_credentials
            AuthError.PHONE -> R.string.error_phone
            AuthError.SESSION -> R.string.error_session
            null -> R.string.saved
        }
        view.setText(message)
        view.setTextColor(if (result.error == null) Color.rgb(20, 100, 50) else Color.rgb(170, 35, 35))
    }

    protected fun submit(button: View, status: TextView, operation: () -> AuthResult, done: (AuthResult) -> Unit) {
        button.isEnabled = false; status.setText(R.string.processing)
        worker.execute {
            val result = runCatching { operation() }
            runOnUiThread {
                if (!isFinishing && !isDestroyed) {
                    button.isEnabled = true
                    result.fold(done) { status.setText(R.string.error_storage) }
                }
            }
        }
    }

    protected fun go(target: Class<*>, clear: Boolean = false) {
        startActivity(Intent(this, target).apply {
            if (clear) flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        })
    }
    protected fun requireUser(): Boolean {
        if (auth.currentUser() != null) return true
        go(LoginActivity::class.java, true); return false
    }
    protected fun dp(value: Int) = (value * resources.displayMetrics.density).toInt()
    override fun onDestroy() { worker.shutdown(); super.onDestroy() }
}
