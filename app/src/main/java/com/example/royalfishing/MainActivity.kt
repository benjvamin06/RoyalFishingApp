package cl.royalfishing

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import cl.royalfishing.core.designsystem.RoyalFishingTheme
import cl.royalfishing.feature.catalog.ProductListScreen
import cl.royalfishing.feature.home.HomeScreen
import cl.royalfishing.feature.product.ProductDetailScreen

private sealed interface Route {
    data class Products(val category: String) : Route
    data class Detail(val productId: String) : Route
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            RoyalFishingTheme {
                var stack by remember { mutableStateOf(emptyList<Route>()) }
                var cartCount by remember { mutableIntStateOf(0) }
                val route = stack.lastOrNull()

                if (route != null) {
                    BackHandler { stack = stack.dropLast(1) }
                }

                when (route) {
                    null -> HomeScreen(
                        cartCount = cartCount,
                        onCategoryClick = { stack = stack + Route.Products(it) },
                        onProductClick = { stack = stack + Route.Detail(it) },
                    )
                    is Route.Products -> ProductListScreen(
                        categoryName = route.category,
                        onBack = { stack = stack.dropLast(1) },
                        onProductClick = { stack = stack + Route.Detail(it) },
                    )
                    is Route.Detail -> ProductDetailScreen(
                        productId = route.productId,
                        cartCount = cartCount,
                        onBack = { stack = stack.dropLast(1) },
                        onAddToCart = { _, _ -> cartCount++ },
                    )
                }
            }
        }
    }
}