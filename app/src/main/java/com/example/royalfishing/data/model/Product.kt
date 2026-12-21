package cl.royalfishing.data.model

data class Product(
    val id: String,
    val name: String,
    val price: Int,
    val oldPrice: Int? = null,
    val emoji: String,
    val lowStock: Boolean = false,
    val brand: String = "",
    val inStock: Boolean = true,
    val category: String = "",
    val description: String = "",
    val variantLabel: String = "",
    val variants: List<String> = emptyList(),
)