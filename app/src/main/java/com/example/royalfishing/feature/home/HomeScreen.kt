package cl.royalfishing.feature.home

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Menu
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.ShoppingCart
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import cl.royalfishing.core.designsystem.RfBrown
import cl.royalfishing.core.designsystem.RfGreen
import cl.royalfishing.core.designsystem.RfWhite
import cl.royalfishing.core.designsystem.components.RfOnColorButton
import cl.royalfishing.core.designsystem.components.RfProductCard
import cl.royalfishing.core.designsystem.components.RfSearchBar
import cl.royalfishing.core.designsystem.components.RfSectionHeader
import kotlinx.coroutines.launch
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import cl.royalfishing.data.model.Product
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.material3.DrawerState
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.graphics.graphicsLayer
import kotlinx.coroutines.delay
import androidx.compose.runtime.saveable.rememberSaveable

// ---------- Datos falsos (se reemplazan por Shopify más adelante) ----------

data class Category(val emoji: String, val label: String)

private val fakeCategories = listOf(
    Category("🎣", "Pesca con mosca"),
    Category("🐟", "Pesca tradicional"),
    Category("🪶", "Materiales de atado"),
    Category("🏕️", "Caza y outdoor"),
    Category("🎒", "Equipamiento"),
)

private val fakeOffers = listOf(
    Product("1", "Caña Mosca #5 9 pies", 89990, 119990, "🎣", lowStock = true),
    Product("2", "Reel Mosca Large Arbor", 64990, 79990, "⚙️"),
    Product("3", "Waders Respirables", 149990, 189990, "🥾"),
)

private val fakeNews = listOf(
    Product("4", "Caja de Moscas Secas x24", 18990, null, "🪰"),
    Product("5", "Línea Flotante WF5", 42990, null, "🧵"),
    Product("6", "Chaqueta Impermeable", 99990, null, "🧥", lowStock = true),
)

private val fakeRecommended = listOf(
    Product("7", "Mosca Seca Parachute Adams", 2490, null, "🪰"),
    Product("8", "Tippet Fluorocarbono 5X", 7990, null, "🧵"),
    Product("9", "Alicate Cortahilos", 9990, null, "✂️"),
    Product("10", "Mochila Impermeable 20L", 54990, 69990, "🎒"),
)

// ---------- Pantalla ----------

// Categorías ya NO es una pestaña: vive en el botón de arriba a la izquierda.
private enum class Tab(val label: String, val icon: ImageVector) {
    Home("Inicio", Icons.Outlined.Home),
    Cart("Carrito", Icons.Outlined.ShoppingCart),
    Account("Cuenta", Icons.Outlined.Person),
}

@Composable
fun HomeScreen(
    cartCount: Int = 0,
    onSearchClick: () -> Unit = {},
    onCategoryClick: (String) -> Unit = {},
    onProductClick: (String) -> Unit = {},
    onCartClick: () -> Unit = {},
    onAccountClick: () -> Unit = {},
) {
    var selected by rememberSaveable { mutableIntStateOf(0) }
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            CategoriesDrawer(
                drawerState = drawerState,
                onCategoryClick = { label ->
                    scope.launch { drawerState.close() }
                    onCategoryClick(label)
                },
            )
        },
    ) {
        Scaffold(
            containerColor = MaterialTheme.colorScheme.background,
            // Barra superior fija: botón de categorías (izquierda) + buscador siempre a mano.
            topBar = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(RfWhite)
                        .statusBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        CategoriesButton(onClick = { scope.launch { drawerState.open() } })
                        Text("Royal Fishing", style = MaterialTheme.typography.titleLarge, color = RfBrown)
                    }
                    Spacer(Modifier.height(10.dp))
                    RfSearchBar("Buscar cañas, moscas, líneas…", onSearchClick)
                }
            },
            bottomBar = {
                NavigationBar(containerColor = RfWhite) {
                    Tab.entries.forEachIndexed { index, tab ->
                        NavigationBarItem(
                            selected = selected == index,
                            onClick = {
                                when (tab) {
                                    Tab.Cart -> onCartClick()
                                    Tab.Account -> onAccountClick()
                                    else -> selected = index
                                }
                            },
                            icon = {
                                if (tab == Tab.Cart && cartCount > 0) {
                                    BadgedBox(badge = { Badge { Text("$cartCount") } }) {
                                        Icon(tab.icon, contentDescription = null)
                                    }
                                } else {
                                    Icon(tab.icon, contentDescription = null)
                                }
                            },
                            // Íconos SIEMPRE con texto (reconocer en vez de recordar).
                            label = { Text(tab.label, style = MaterialTheme.typography.labelMedium) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = RfBrown,
                                selectedTextColor = RfBrown,
                                indicatorColor = MaterialTheme.colorScheme.surfaceVariant,
                            ),
                        )
                    }
                }
            },
        ) { padding ->
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentPadding = PaddingValues(top = 4.dp, bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(24.dp),
            ) {
                // Envíos
                item {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(Icons.Outlined.LocationOn, contentDescription = null, tint = RfGreen)
                        Spacer(Modifier.width(6.dp))
                        Text(
                            "Envíos a todo Chile · Retiro en tienda",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }

                // Banner de promoción (primera impresión: pico y final).
                item { PromoBanner(onClick = { onCategoryClick("all") }) }

                // Accesos rápidos a categorías (el menú lateral tiene la lista completa).
                item { ProductRow("Recomendados para ti", "Ver todos", fakeRecommended, onProductClick) }

                item { ProductRow("Ofertas", "Ver todas", fakeOffers, onProductClick) }
                item { ProductRow("Novedades", "Ver todas", fakeNews, onProductClick) }
            }
        }
    }
}


@Composable
private fun CategoriesButton(onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        modifier = Modifier
            .size(52.dp)
            .semantics { contentDescription = "Abrir menú de categorías" },
        shape = CircleShape,
        color = MaterialTheme.colorScheme.surfaceVariant,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                Icons.Outlined.Menu,
                contentDescription = null,
                tint = RfBrown,
                modifier = Modifier.size(28.dp),
            )
        }
    }
}

/** Menú lateral con la lista completa de categorías. */
/** Menú lateral: cada categoría se desliza de izquierda a derecha, una tras otra. */
@Composable
private fun CategoriesDrawer(drawerState: DrawerState, onCategoryClick: (String) -> Unit) {
    val entries = listOf(Category("🛍️", "Todos los productos")) + fakeCategories

    ModalDrawerSheet(drawerContainerColor = RfWhite) {
        Text(
            "Categorías",
            style = MaterialTheme.typography.titleLarge,
            color = RfBrown,
            modifier = Modifier.padding(horizontal = 24.dp, vertical = 24.dp),
        )
        entries.forEachIndexed { index, c ->
            SlideInItem(index = index, drawerState = drawerState) {
                NavigationDrawerItem(
                    label = { Text(c.label, style = MaterialTheme.typography.bodyLarge) },
                    icon = { Text(c.emoji, style = MaterialTheme.typography.titleMedium) },
                    selected = false,
                    onClick = { onCategoryClick(if (index == 0) "all" else c.label) },
                    modifier = Modifier
                        .padding(horizontal = 12.dp)
                        .heightIn(min = 56.dp),
                )
            }
        }
    }
}

/**
 * Hace que su contenido entre deslizándose desde la izquierda al abrirse el menú.
 * Cada ítem espera un poco más que el anterior (50 ms por posición).
 */
@Composable
private fun SlideInItem(
    index: Int,
    drawerState: DrawerState,
    content: @Composable () -> Unit,
) {
    val progress = remember { Animatable(0f) }
    val target = drawerState.targetValue
    val current = drawerState.currentValue

    // Al empezar a abrirse: espera su turno y entra.
    LaunchedEffect(target) {
        if (target == DrawerValue.Open) {
            delay(80L + index * 50L)
            progress.animateTo(1f, tween(durationMillis = 250, easing = FastOutSlowInEasing))
        }
    }
    // Al terminar de cerrarse: vuelve a su posición inicial, lista para la próxima vez.
    LaunchedEffect(current) {
        if (current == DrawerValue.Closed) progress.snapTo(0f)
    }

    Box(
        modifier = Modifier.graphicsLayer {
            alpha = progress.value
            translationX = -90.dp.toPx() * (1f - progress.value)
        },
    ) {
        content()
    }
}

@Composable
private fun PromoBanner(onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .padding(horizontal = 16.dp)
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(RfBrown)
            .padding(20.dp),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                "Todo para tu próxima pesca",
                style = MaterialTheme.typography.headlineMedium,
                color = RfWhite,
            )
            Text(
                "Descuentos de temporada en cañas, reels y waders.",
                style = MaterialTheme.typography.bodyLarge,
                color = RfWhite,
            )
            Spacer(Modifier.height(6.dp))
            RfOnColorButton(text = "Ver ofertas", onClick = onClick)
        }
    }
}

@Composable
private fun ProductRow(
    title: String,
    action: String,
    products: List<Product>,
    onProductClick: (String) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        RfSectionHeader(title, action)
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            items(products, key = { it.id }) { p ->
                RfProductCard(
                    modifier = Modifier.width(176.dp),
                    name = p.name,
                    price = p.price,
                    oldPrice = p.oldPrice,
                    emoji = p.emoji,
                    lowStock = p.lowStock,
                    onClick = { onProductClick(p.id) },
                )
            }
        }
    }
}