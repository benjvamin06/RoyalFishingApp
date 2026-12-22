package cl.example.royalfishing.data

import androidx.compose.runtime.mutableStateListOf
import cl.royalfishing.data.model.Product

/** Máximo por producto. Más adelante lo manda el stock real de Bsale. */
const val MAX_QTY = 10

data class CartLine(
    val product: Product,
    val variant: String?,
    val quantity: Int,
) {
    val total: Int get() = product.price * quantity
}

/** Carrito en memoria. Se reemplaza por el carrito de Shopify cuando conectemos la Storefront API. */
class CartState {
    private val _lines = mutableStateListOf<CartLine>()
    val lines: List<CartLine> get() = _lines

    val count: Int get() = _lines.sumOf { it.quantity }
    val subtotal: Int get() = _lines.sumOf { it.total }

    private fun indexOf(line: CartLine) =
        _lines.indexOfFirst { it.product.id == line.product.id && it.variant == line.variant }

    fun add(product: Product, variant: String?) {
        val i = _lines.indexOfFirst { it.product.id == product.id && it.variant == variant }
        if (i >= 0) {
            val current = _lines[i]
            _lines[i] = current.copy(quantity = (current.quantity + 1).coerceAtMost(MAX_QTY))
        } else {
            _lines.add(CartLine(product, variant, 1))
        }
    }

    fun increase(line: CartLine) = change(line, +1)

    fun decrease(line: CartLine) = change(line, -1)

    private fun change(line: CartLine, delta: Int) {
        val i = indexOf(line)
        if (i < 0) return
        val current = _lines[i]
        _lines[i] = current.copy(quantity = (current.quantity + delta).coerceIn(1, MAX_QTY))
    }

    fun remove(line: CartLine) {
        val i = indexOf(line)
        if (i >= 0) _lines.removeAt(i)
    }

    /** Para el botón "Deshacer" después de quitar un producto. */
    fun restore(line: CartLine) {
        if (indexOf(line) < 0) _lines.add(line)
    }
}