package cl.royalfishing.feature.home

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.List
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.ShoppingCart
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import cl.royalfishing.core.designsystem.RfBrown
import cl.royalfishing.core.designsystem.RfGreen
import cl.royalfishing.core.designsystem.RfWhite
import cl.royalfishing.core.designsystem.components.RfCategoryItem
import cl.royalfishing.core.designsystem.components.RfOnColorButton
import cl.royalfishing.core.designsystem.components.RfProductCard
import cl.royalfishing.core.designsystem.components.RfSearchBar
import cl.royalfishing.core.designsystem.components.RfSectionHeader


data class Product(
    val id: String,
    val name: String,
    val price: Int,
    val oldPrice: Int? = null,
    val emoji: String,
    val lowStock: Boolean = false,
)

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

// ---------- Pantalla ----------

private enum class Tab(val label: String, val icon: ImageVector) {
    Home("Inicio", Icons.Outlined.Home),
    Categories("Categorías", Icons.Outlined.List),
    Cart("Carrito", Icons.Outlined.ShoppingCart),
    Account("Cuenta", Icons.Outlined.Person),
}

@Composable
fun HomeScreen(
    onSearchClick: () -> Unit = {},
    onCategoryClick: (String) -> Unit = {},
    onProductClick: (String) -> Unit = {},
) {
    var selected by remember { mutableIntStateOf(0) }
    val cartCount = 2

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            NavigationBar(containerColor = RfWhite) {
                Tab.entries.forEachIndexed { index, tab ->
                    NavigationBarItem(
                        selected = selected == index,
                        onClick = { selected = index },
                        icon = {
                            if (tab == Tab.Cart && cartCount > 0) {
                                BadgedBox(badge = { Badge { Text("$cartCount") } }) {
                                    Icon(tab.icon, contentDescription = null)
                                }
                            } else {
                                Icon(tab.icon, contentDescription = null)
                            }
                        },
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
            contentPadding = PaddingValues(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp),
        ) {
            // 1. Buscador: acción más frecuente, arriba de todo (Pareto).
            item {
                Column(Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
                    Text("Royal Fishing", style = MaterialTheme.typography.titleLarge, color = RfBrown)
                    Spacer(Modifier.height(12.dp))
                    RfSearchBar("Buscar cañas, moscas, líneas…", onSearchClick)
                    Spacer(Modifier.height(10.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Outlined.LocationOn, contentDescription = null, tint = RfGreen)
                        Spacer(Modifier.width(6.dp))
                        Text(
                            "Envíos a todo Chile · Retiro en tienda",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }

            // 2. Banner de promoción (primera impresión: pico y final).
            item { PromoBanner(onClick = { onCategoryClick("all") }) }

            // 3. Categorías: 5 accesos grandes.
            item {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    RfSectionHeader("Categorías")
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        items(fakeCategories) { c ->
                            RfCategoryItem(c.emoji, c.label, onClick = { onCategoryClick(c.label) })
                        }
                    }
                }
            }

            // 4. Ofertas y 5. Novedades
            item { ProductRow("Ofertas", "Ver todas", fakeOffers, onProductClick) }
            item { ProductRow("Novedades", "Ver todas", fakeNews, onProductClick) }
        }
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
            // Único botón con acción en el banner (carga cognitiva baja).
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