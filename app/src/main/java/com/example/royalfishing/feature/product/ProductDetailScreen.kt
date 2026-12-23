package cl.royalfishing.feature.product

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.KeyboardArrowDown
import androidx.compose.material.icons.outlined.KeyboardArrowUp
import androidx.compose.material.icons.outlined.ShoppingCart
import androidx.compose.material.icons.outlined.Warning
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import cl.royalfishing.core.designsystem.RfBrown
import cl.royalfishing.core.designsystem.RfCream
import cl.royalfishing.core.designsystem.RfGreen
import cl.royalfishing.core.designsystem.RfInk
import cl.royalfishing.core.designsystem.RfSale
import cl.royalfishing.core.designsystem.RfWhite
import cl.royalfishing.core.designsystem.components.RfDiscountBadge
import cl.royalfishing.core.designsystem.components.RfPrimaryButton
import cl.royalfishing.core.designsystem.components.formatClp
import cl.royalfishing.data.FakeCatalog
import cl.royalfishing.data.model.Product
import kotlinx.coroutines.launch
import cl.royalfishing.core.designsystem.components.RfFavoriteButton

@Composable
fun ProductDetailScreen(
    productId: String,
    cartCount: Int,
    onBack: () -> Unit,
    onCartClick: () -> Unit = {},
    onAddToCart: (productId: String, variant: String?) -> Unit = { _, _ -> },
    isFavorite: Boolean = false,
    onToggleFavorite: () -> Unit = {},
) {
    val product = remember(productId) { FakeCatalog.products.firstOrNull { it.id == productId } }
    if (product == null) {
        NotFound(onBack)
    } else {
        ProductDetailContent(
            product = product,
            cartCount = cartCount,
            onBack = onBack,
            onCartClick = onCartClick,
            onAddToCart = onAddToCart,
            isFavorite = isFavorite,
            onToggleFavorite = onToggleFavorite,
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun ProductDetailContent(
    product: Product,
    cartCount: Int,
    onBack: () -> Unit,
    onCartClick: () -> Unit,
    onAddToCart: (String, String?) -> Unit,
    isFavorite: Boolean,
    onToggleFavorite: () -> Unit
) {
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    // Efecto por defecto: la primera variante ya viene elegida.
    var selectedVariant by remember(product.id) { mutableStateOf(product.variants.firstOrNull()) }
    val oldPrice = product.oldPrice

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = { DetailTopBar(cartCount, onBack, onCartClick) },
        snackbarHost = {
            SnackbarHost(snackbarHostState) { data ->
                Snackbar(
                    snackbarData = data,
                    shape = RoundedCornerShape(14.dp),
                    containerColor = RfInk,
                    contentColor = RfWhite,
                    actionColor = RfWhite,
                )
            }
        },
        bottomBar = {
            PurchaseBar(
                inStock = product.inStock,
                onAdd = {
                    onAddToCart(product.id, selectedVariant)
                    scope.launch {
                        snackbarHostState.currentSnackbarData?.dismiss()
                        val result = snackbarHostState.showSnackbar(
                            message = "Agregado al carrito",
                            actionLabel = "Ver carrito",
                            duration = SnackbarDuration.Short,
                        )
                        if (result == SnackbarResult.ActionPerformed) onCartClick()
                    }
                },
            )
        },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            // Foto del producto (emoji temporal hasta tener fotos reales).
            Box(
                modifier = Modifier
                    .padding(horizontal = 16.dp)
                    .fillMaxWidth()
                    .height(280.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(RfCream),
                contentAlignment = Alignment.Center,
            ) {
                // TODO: reemplazar por AsyncImage (Coil) y un carrusel con las fotos reales.
                Text(product.emoji, fontSize = 120.sp)
                if (oldPrice != null && product.inStock) {
                    val percent = ((oldPrice - product.price) * 100) / oldPrice
                    RfDiscountBadge(percent, Modifier.align(Alignment.TopStart).padding(12.dp))
                }
            }

            Column(
                modifier = Modifier.padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                // Marca, nombre y precio juntos (ley de proximidad).
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    if (product.brand.isNotBlank()) {
                        Text(
                            product.brand,
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Text(product.name, style = MaterialTheme.typography.headlineMedium)
                }
                Row(
                    verticalAlignment = Alignment.Bottom,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Text(formatClp(product.price), style = MaterialTheme.typography.headlineMedium)
                    if (oldPrice != null) {
                        Text(
                            formatClp(oldPrice),
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textDecoration = TextDecoration.LineThrough,
                            modifier = Modifier.padding(bottom = 2.dp),
                        )
                    }
                }

                AvailabilityRow(product)

                RfFavoriteButton(
                    isFavorite = isFavorite,
                    onToggle = onToggleFavorite,
                )

                Text(
                    product.description.ifBlank { "${product.name}. Descripción completa próximamente." },
                    style = MaterialTheme.typography.bodyLarge,
                )

                // Variantes como botones grandes (solo si el producto las tiene).
                if (product.variants.isNotEmpty()) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(product.variantLabel, style = MaterialTheme.typography.titleMedium)
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            product.variants.forEach { variant ->
                                val selected = variant == selectedVariant
                                FilterChip(
                                    selected = selected,
                                    onClick = { selectedVariant = variant },
                                    label = { Text(variant, style = MaterialTheme.typography.bodyLarge) },
                                    modifier = Modifier.heightIn(min = 48.dp),
                                    leadingIcon = if (selected) {
                                        { Icon(Icons.Outlined.Check, contentDescription = null) }
                                    } else null,
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = RfBrown,
                                        selectedLabelColor = RfWhite,
                                        selectedLeadingIconColor = RfWhite,
                                    ),
                                )
                            }
                        }
                    }
                }

                // Divulgación progresiva: el detalle extra queda plegado.
                Column {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline)
                    ExpandableSection("Características") {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            if (product.brand.isNotBlank()) Text("Marca: ${product.brand}", style = MaterialTheme.typography.bodyLarge)
                            if (product.category.isNotBlank()) Text("Categoría: ${product.category}", style = MaterialTheme.typography.bodyLarge)
                            Text("Código: ${product.id}", style = MaterialTheme.typography.bodyLarge)
                        }
                    }
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline)
                    ExpandableSection("Envíos y retiro") {
                        Text(
                            "Envíos a todo Chile.\nRetiro en tienda: Av. Capitán Ávalos 6178, Puerto Montt.",
                            style = MaterialTheme.typography.bodyLarge,
                        )
                    }
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline)
                }
                Spacer(Modifier.height(8.dp))
            }
        }
    }
}

@Composable
private fun DetailTopBar(cartCount: Int, onBack: () -> Unit, onCartClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(RfWhite)
            .statusBarsPadding()
            .padding(horizontal = 8.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconButton(onClick = onBack, modifier = Modifier.size(52.dp)) {
            Icon(
                Icons.AutoMirrored.Outlined.ArrowBack,
                contentDescription = "Volver",
                tint = RfBrown,
                modifier = Modifier.size(28.dp),
            )
        }
        Spacer(Modifier.weight(1f))
        IconButton(
            onClick = onCartClick,
            modifier = Modifier
                .size(52.dp)
                .semantics { contentDescription = "Ver carrito, $cartCount productos" },
        ) {
            BadgedBox(badge = { if (cartCount > 0) Badge { Text("$cartCount") } }) {
                Icon(
                    Icons.Outlined.ShoppingCart,
                    contentDescription = null,
                    tint = RfBrown,
                    modifier = Modifier.size(28.dp),
                )
            }
        }
    }
}

/** Stock siempre con ícono + texto, nunca solo color. */
@Composable
private fun AvailabilityRow(product: Product) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        when {
            !product.inStock -> Text(
                "Agotado por ahora",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            product.lowStock -> {
                Icon(Icons.Outlined.Warning, contentDescription = null, tint = RfSale)
                Text("Últimas unidades", style = MaterialTheme.typography.bodyLarge, color = RfSale)
            }
            else -> {
                Icon(Icons.Outlined.Check, contentDescription = null, tint = RfGreen)
                Text("En stock · Retiro en tienda", style = MaterialTheme.typography.bodyLarge, color = RfGreen)
            }
        }
    }
}

@Composable
private fun ExpandableSection(title: String, content: @Composable () -> Unit) {
    var expanded by rememberSaveable { mutableStateOf(false) }
    Column(Modifier.fillMaxWidth().animateContentSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 56.dp)
                .clickable(role = Role.Button) { expanded = !expanded },
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            Icon(
                if (expanded) Icons.Outlined.KeyboardArrowUp else Icons.Outlined.KeyboardArrowDown,
                contentDescription = if (expanded) "Ocultar" else "Mostrar",
                tint = RfBrown,
            )
        }
        if (expanded) {
            Box(Modifier.padding(bottom = 12.dp)) { content() }
        }
    }
}

/** Barra fija abajo: siempre visible, una sola acción principal. */
@Composable
private fun PurchaseBar(inStock: Boolean, onAdd: () -> Unit) {
    Surface(color = RfWhite, shadowElevation = 8.dp) {
        Box(
            Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(16.dp),
        ) {
            if (inStock) {
                RfPrimaryButton(
                    text = "Agregar al carrito",
                    onClick = onAdd,
                    modifier = Modifier.fillMaxWidth(),
                )
            } else {
                Surface(
                    modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp),
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            "Producto agotado",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun NotFound(onBack: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text(
            "No encontramos este producto",
            style = MaterialTheme.typography.titleMedium,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(16.dp))
        RfPrimaryButton(text = "Volver", onClick = onBack)
    }
}