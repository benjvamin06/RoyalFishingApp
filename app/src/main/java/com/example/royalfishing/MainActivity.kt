package cl.example.royalfishing

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import cl.royalfishing.core.designsystem.RoyalFishingTheme
import cl.example.royalfishing.data.CartState
import cl.royalfishing.data.FakeCatalog
import cl.example.royalfishing.feature.cart.CartScreen
import cl.royalfishing.feature.catalog.ProductListScreen
import cl.royalfishing.feature.home.HomeScreen
import cl.royalfishing.feature.product.ProductDetailScreen

private sealed interface Route {
    data class Products(val category: String) : Route
    data class Detail(val productId: String) : Route
    object Cart : Route
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            RoyalFishingTheme {
                var stack by remember { mutableStateOf(emptyList<Route>()) }
                val cart = remember { CartState() }
                val route = stack.lastOrNull()

                if (route != null) {
                    BackHandler { stack = stack.dropLast(1) }
                }

                when (route) {
                    null -> HomeScreen(
                        cartCount = cart.count,
                        onCategoryClick = { stack = stack + Route.Products(it) },
                        onProductClick = { stack = stack + Route.Detail(it) },
                        onCartClick = { stack = stack + Route.Cart },
                    )
                    is Route.Products -> ProductListScreen(
                        categoryName = route.category,
                        onBack = { stack = stack.dropLast(1) },
                        onProductClick = { stack = stack + Route.Detail(it) },
                    )
                    is Route.Detail -> ProductDetailScreen(
                        productId = route.productId,
                        cartCount = cart.count,
                        onBack = { stack = stack.dropLast(1) },
                        onCartClick = { stack = stack + Route.Cart },
                        onAddToCart = { id, variant ->
                            FakeCatalog.products.firstOrNull { it.id == id }?.let { cart.add(it, variant) }
                        },
                    )
                    Route.Cart -> CartScreen(
                        cart = cart,
                        onBack = { stack = stack.dropLast(1) },
                        onProductClick = { stack = stack + Route.Detail(it) },
                        onCheckout = {
                            // TODO: abrir el checkout de Shopify (Checkout Sheet Kit).
                            Toast.makeText(
                                this@MainActivity,
                                "Aquí se abrirá el pago de Shopify (próxima etapa)",
                                Toast.LENGTH_LONG,
                            ).show()
                        },
                    )
                }
            }
        }
    }
}