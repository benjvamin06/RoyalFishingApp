package cl.royalfishing.feature.favorites

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import cl.royalfishing.core.designsystem.RfBrown
import cl.royalfishing.core.designsystem.components.RfPrimaryButton
import cl.royalfishing.core.designsystem.components.RfProductCard
import cl.royalfishing.core.designsystem.components.RfTopBar
import cl.royalfishing.data.FakeCatalog
import cl.royalfishing.data.FavoritesState

@Composable
fun FavoritesScreen(
    favorites: FavoritesState,
    onBack: () -> Unit,
    onProductClick: (String) -> Unit,
    onExplore: () -> Unit,
) {
    val products = favorites.ids.mapNotNull { id -> FakeCatalog.products.firstOrNull { it.id == id } }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = { RfTopBar(title = "Mis favoritos", onBack = onBack) },
    ) { padding ->
        if (products.isEmpty()) {
            EmptyFavorites(
                onExplore = onExplore,
                modifier = Modifier.fillMaxSize().padding(padding),
            )
        } else {
            Column(Modifier.fillMaxSize().padding(padding)) {
                Text(
                    if (products.size == 1) "1 producto" else "${products.size} productos",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                )
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 24.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    items(products, key = { it.id }) { p ->
                        RfProductCard(
                            modifier = Modifier.fillMaxWidth(),
                            name = p.name,
                            price = p.price,
                            oldPrice = p.oldPrice,
                            emoji = p.emoji,
                            lowStock = p.lowStock && p.inStock,
                            soldOut = !p.inStock,
                            onClick = { onProductClick(p.id) },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun EmptyFavorites(onExplore: () -> Unit, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Icon(
            Icons.Outlined.FavoriteBorder,
            contentDescription = null,
            tint = RfBrown,
            modifier = Modifier.size(56.dp),
        )
        Spacer(Modifier.height(16.dp))
        Text(
            "Aún no tienes favoritos",
            style = MaterialTheme.typography.titleLarge,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(8.dp))
        Text(
            "Abre un producto y toca \"Guardar en favoritos\" para verlo aquí.",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(24.dp))
        RfPrimaryButton(text = "Ver productos", onClick = onExplore)
    }
}