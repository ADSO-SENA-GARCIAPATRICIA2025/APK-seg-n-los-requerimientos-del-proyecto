package com.adsoPatricia.footsy

import android.os.Bundle
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView
import androidx.core.widget.doAfterTextChanged
import com.adsoPatricia.footsy.data.CatalogRepository
import com.adsoPatricia.footsy.ui.BaseActivity
import com.google.android.material.card.MaterialCardView
import java.text.NumberFormat
import java.util.Locale

class MainActivity : BaseActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (!requireUser()) return
        screen(R.layout.activity_main, R.string.catalog, R.string.catalog_subtitle)
        val search = field(R.id.search, R.string.search)
        val results = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; id = R.id.products }
        content.addView(results)
        val repository = CatalogRepository()
        fun render(query: String) {
            results.removeAllViews()
            val products = repository.search(query)
            if (products.isEmpty()) results.addView(TextView(this).apply { setText(R.string.no_products) })
            val currency = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("es-CO")).apply { maximumFractionDigits = 0 }
            products.forEach { product ->
                val card = MaterialCardView(this).apply { radius = dp(16).toFloat(); strokeWidth = dp(1) }
                card.addView(TextView(this).apply {
                    text = getString(R.string.product_summary, product.name, product.category, currency.format(product.price))
                    textSize = 19f; setPadding(dp(20), dp(20), dp(20), dp(20))
                })
                results.addView(card, LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = dp(12) })
            }
        }
        render(""); search.doAfterTextChanged { render(it.toString()) }
        button(R.id.open_profile, R.string.profile) { go(ProfileActivity::class.java) }
    }
}
