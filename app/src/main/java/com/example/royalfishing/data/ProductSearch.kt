package cl.royalfishing.data

import cl.royalfishing.data.model.Product
import java.text.Normalizer
import java.util.Locale

object ProductSearch {
    /** Sugerencias fijas por ahora. Más adelante pueden venir de Shopify. */
    val popular = listOf("Caña mosca", "Waders", "Tippet", "Moscas secas", "Reel")

    fun search(query: String, products: List<Product> = FakeCatalog.products): List<Product> {
        val words = normalize(query)
            .split(Regex("\\s+"))
            .filter { it.isNotBlank() }
            .map { stem(it) }
        if (words.isEmpty()) return emptyList()

        return products.filter { product ->
            val text = normalize("${product.name} ${product.brand} ${product.category}")
            words.all { it in text }
        }
    }

    private fun normalize(text: String): String =
        Normalizer.normalize(text.lowercase(Locale.ROOT), Normalizer.Form.NFD)
            .replace(Regex("\\p{Mn}+"), "")

    private fun stem(word: String): String =
        if (word.length > 3 && word.endsWith("s")) word.dropLast(1) else word
}