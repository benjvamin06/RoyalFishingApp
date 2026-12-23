package cl.royalfishing.navigation

import android.net.Uri
import android.widget.Toast
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import cl.royalfishing.data.CartViewModel
import cl.royalfishing.data.FakeCatalog
import cl.royalfishing.data.FavoritesViewModel
import cl.royalfishing.data.SearchViewModel
import cl.royalfishing.feature.account.AccountScreen
import cl.royalfishing.feature.cart.CartScreen
import cl.royalfishing.feature.catalog.ProductListScreen
import cl.royalfishing.feature.favorites.FavoritesScreen
import cl.royalfishing.feature.home.HomeScreen
import cl.royalfishing.feature.product.ProductDetailScreen
import cl.royalfishing.feature.search.SearchScreen

object Routes {
    const val HOME = "home"
    const val SEARCH = "search"
    const val CART = "cart"
    const val ACCOUNT = "account"
    const val FAVORITES = "favorites"
    const val PRODUCTS = "products/{category}"
    const val DETAIL = "detail/{productId}"

    fun products(category: String) = "products/${Uri.encode(category)}"
    fun detail(productId: String) = "detail/${Uri.encode(productId)}"
}

/** Si el carrito ya está en la pila vuelve a él; si no, lo abre. Evita carritos duplicados. */
private fun NavController.openCart() {
    if (!popBackStack(Routes.CART, inclusive = false)) navigate(Routes.CART)
}

/** Igual que el carrito, pero para la cuenta. */
private fun NavController.openAccount() {
    if (!popBackStack(Routes.ACCOUNT, inclusive = false)) navigate(Routes.ACCOUNT)
}

@Composable
fun AppNavHost(
    cartVm: CartViewModel,
    searchVm: SearchViewModel,
    favoritesVm: FavoritesViewModel,
) {
    val navController = rememberNavController()
    val context = LocalContext.current
    val cart = cartVm.cart
    val search = searchVm.search
    val favorites = favoritesVm.favorites

    NavHost(navController = navController, startDestination = Routes.HOME) {

        composable(Routes.HOME) {
            HomeScreen(
                cartCount = cart.count,
                onSearchClick = {
                    search.query = ""
                    navController.navigate(Routes.SEARCH)
                },
                onCategoryClick = { navController.navigate(Routes.products(it)) },
                onProductClick = { navController.navigate(Routes.detail(it)) },
                onCartClick = { navController.openCart() },
                onAccountClick = { navController.openAccount() },
            )
        }

        composable(
            route = Routes.PRODUCTS,
            arguments = listOf(navArgument("category") { type = NavType.StringType }),
        ) { entry ->
            val category = entry.arguments?.getString("category").orEmpty()
            ProductListScreen(
                categoryName = category,
                onBack = { navController.navigateUp() },
                onProductClick = { navController.navigate(Routes.detail(it)) },
            )
        }

        composable(
            route = Routes.DETAIL,
            arguments = listOf(navArgument("productId") { type = NavType.StringType }),
        ) { entry ->
            val productId = entry.arguments?.getString("productId").orEmpty()
            ProductDetailScreen(
                productId = productId,
                cartCount = cart.count,
                onBack = { navController.navigateUp() },
                onCartClick = { navController.openCart() },
                onAddToCart = { id, variant ->
                    FakeCatalog.products.firstOrNull { it.id == id }?.let { cart.add(it, variant) }
                },
                isFavorite = favorites.isFavorite(productId),
                onToggleFavorite = { favorites.toggle(productId) },
            )
        }

        composable(Routes.CART) {
            CartScreen(
                cart = cart,
                onBack = { navController.navigateUp() },
                onProductClick = { navController.navigate(Routes.detail(it)) },
                onCheckout = {
                    // TODO: abrir el checkout de Shopify (Checkout Sheet Kit).
                    Toast.makeText(
                        context,
                        "Aquí se abrirá el pago de Shopify (próxima etapa)",
                        Toast.LENGTH_LONG,
                    ).show()
                },
            )
        }

        composable(Routes.SEARCH) {
            SearchScreen(
                search = search,
                onBack = { navController.navigateUp() },
                onProductClick = { navController.navigate(Routes.detail(it)) },
            )
        }

        composable(Routes.ACCOUNT) {
            AccountScreen(
                favoritesCount = favorites.count,
                onBack = { navController.navigateUp() },
                onFavoritesClick = { navController.navigate(Routes.FAVORITES) },
            )
        }

        composable(Routes.FAVORITES) {
            FavoritesScreen(
                favorites = favorites,
                onBack = { navController.navigateUp() },
                onProductClick = { navController.navigate(Routes.detail(it)) },
                onExplore = { navController.popBackStack(Routes.HOME, inclusive = false) },
            )
        }
    }
}