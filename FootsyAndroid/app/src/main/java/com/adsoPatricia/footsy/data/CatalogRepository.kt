package com.adsoPatricia.footsy.data

import java.util.Locale

data class Product(val id: Int, val name: String, val category: String, val price: Int)

class CatalogRepository {
    private val products = listOf(
        Product(1, "Urban Classic", "Casual", 149900),
        Product(2, "Runner Flex", "Deportivo", 189900),
        Product(3, "Street Canvas", "Casual", 119900),
        Product(4, "Trail Move", "Deportivo", 219900)
    )
    fun search(query: String): List<Product> {
        val term = query.trim().lowercase(Locale.ROOT)
        return products.filter { (it.name + " " + it.category).lowercase(Locale.ROOT).contains(term) }
    }
}
