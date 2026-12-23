package cl.royalfishing.feature.catalog

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material3.Badge
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import cl.royalfishing.core.designsystem.RfBrown
import cl.royalfishing.core.designsystem.RfWhite
import cl.royalfishing.core.designsystem.components.RfPrimaryButton
import cl.royalfishing.core.designsystem.components.RfProductCard
import cl.royalfishing.core.designsystem.components.formatClp
import cl.royalfishing.data.FakeCatalog
import kotlin.math.ceil
import kotlinx.coroutines.launch
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.material3.Slider
import androidx.compose.ui.unit.DpSize
import cl.royalfishing.core.designsystem.RfOutline
import kotlin.math.roundToInt
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable

private const val ALL = "all"
private const val PRICE_STEP = 5000f

private data class ProductFilters(
    val brands: Set<String> = emptySet(),
    val priceRange: ClosedFloatingPointRange<Float>,
    val onlyInStock: Boolean = false,
)

private val ProductFiltersSaver = listSaver<ProductFilters, Any>(
    save = {
        listOf(
            ArrayList(it.brands),
            it.priceRange.start,
            it.priceRange.endInclusive,
            it.onlyInStock,
        )
    },
    restore = {
        @Suppress("UNCHECKED_CAST")
        ProductFilters(
            brands = (it[0] as List<String>).toSet(),
            priceRange = (it[1] as Float)..(it[2] as Float),
            onlyInStock = it[3] as Boolean,
        )
    },
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProductListScreen(
    categoryName: String,
    onBack: () -> Unit,
    onProductClick: (String) -> Unit = {},
) {
    val baseProducts = remember(categoryName) {
        if (categoryName == ALL) FakeCatalog.products
        else FakeCatalog.products.filter { it.category == categoryName }
    }
    val brands = remember(baseProducts) { baseProducts.map { it.brand }.distinct().sorted() }
    val priceBounds = remember(baseProducts) {
        val max = baseProducts.maxOfOrNull { it.price } ?: 0
        0f..maxOf(ceil(max / PRICE_STEP) * PRICE_STEP, PRICE_STEP)
    }

    var filters by rememberSaveable(categoryName, stateSaver = ProductFiltersSaver) {
        mutableStateOf(ProductFilters(priceRange = priceBounds))
    }
    var showSheet by remember { mutableStateOf(false) }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val scope = rememberCoroutineScope()

    val visible = remember(baseProducts, filters) {
        baseProducts.filter { p ->
            (filters.brands.isEmpty() || p.brand in filters.brands) &&
                    p.price.toFloat() in filters.priceRange &&
                    (!filters.onlyInStock || p.inStock)
        }
    }
    val activeCount = (if (filters.brands.isNotEmpty()) 1 else 0) +
            (if (filters.priceRange != priceBounds) 1 else 0) +
            (if (filters.onlyInStock) 1 else 0)

    val clearAll = { filters = ProductFilters(priceRange = priceBounds) }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = { ListTopBar(if (categoryName == ALL) "Todos los productos" else categoryName, onBack) },
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding)) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                FilterButton(activeCount) { showSheet = true }
                Text(
                    if (visible.size == 1) "1 producto" else "${visible.size} productos",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            // Los filtros activos solo aparecen cuando hay alguno (divulgación progresiva).
            if (activeCount > 0) {
                val chips = buildList<Pair<String, () -> Unit>> {
                    filters.brands.sorted().forEach { b ->
                        add(b to { filters = filters.copy(brands = filters.brands - b) })
                    }
                    if (filters.priceRange != priceBounds) {
                        add(
                            "Hasta ${formatClp(filters.priceRange.endInclusive.toInt())}" to
                                    { filters = filters.copy(priceRange = priceBounds) },
                        )
                    }
                    if (filters.onlyInStock) {
                        add("Solo con stock" to { filters = filters.copy(onlyInStock = false) })
                    }
                }
                ActiveFilters(chips)
                Spacer(Modifier.height(4.dp))
            }

            if (visible.isEmpty()) {
                EmptyState(onClear = clearAll)
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 24.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    items(visible, key = { it.id }) { p ->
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

    if (showSheet) {
        ModalBottomSheet(
            onDismissRequest = { showSheet = false },
            sheetState = sheetState,
            containerColor = RfWhite,
        ) {
            FiltersSheetContent(
                brands = brands,
                bounds = priceBounds,
                filters = filters,
                resultCount = visible.size,
                onChange = { filters = it },
                onClear = clearAll,
                // La lista de atrás se actualiza en vivo; este botón solo cierra el panel.
                onDone = { scope.launch { sheetState.hide() }.invokeOnCompletion { showSheet = false } },
            )
        }
    }
}

@Composable
private fun ListTopBar(title: String, onBack: () -> Unit) {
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
        Spacer(Modifier.width(4.dp))
        Text(title, style = MaterialTheme.typography.titleLarge, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
private fun FilterButton(activeCount: Int, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        modifier = Modifier.heightIn(min = 52.dp),
        shape = RoundedCornerShape(26.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
    ) {
        Row(Modifier.padding(horizontal = 22.dp), verticalAlignment = Alignment.CenterVertically) {
            Text("Filtros", style = MaterialTheme.typography.labelLarge, color = RfBrown)
            if (activeCount > 0) {
                Spacer(Modifier.width(8.dp))
                Badge(containerColor = RfBrown, contentColor = RfWhite) { Text("$activeCount") }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ActiveFilters(chips: List<Pair<String, () -> Unit>>) {
    LazyRow(
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        items(chips) { (label, onRemove) ->
            FilterChip(
                selected = true,
                onClick = onRemove,
                label = { Text(label, style = MaterialTheme.typography.bodyMedium) },
                trailingIcon = {
                    Icon(
                        Icons.Outlined.Close,
                        contentDescription = "Quitar filtro $label",
                        modifier = Modifier.size(18.dp),
                    )
                },
                modifier = Modifier.heightIn(min = 48.dp),
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = RfBrown,
                    selectedLabelColor = RfWhite,
                    selectedTrailingIconColor = RfWhite,
                ),
            )
        }
    }
}

@Composable
private fun EmptyState(onClear: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text(
            "No encontramos productos con esos filtros",
            style = MaterialTheme.typography.titleMedium,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(16.dp))
        RfPrimaryButton(text = "Quitar filtros", onClick = onClear)
    }
}

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
private fun FiltersSheetContent(
    brands: List<String>,
    bounds: ClosedFloatingPointRange<Float>,
    filters: ProductFilters,
    resultCount: Int,
    onChange: (ProductFilters) -> Unit,
    onClear: () -> Unit,
    onDone: () -> Unit,
) {
    Column(
        modifier = Modifier
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
            .navigationBarsPadding(),
        verticalArrangement = Arrangement.spacedBy(24.dp),
    ) {
        Text("Filtros", style = MaterialTheme.typography.titleLarge)

        // Marca
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("Marca", style = MaterialTheme.typography.titleMedium)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                brands.forEach { brand ->
                    val selected = brand in filters.brands
                    FilterChip(
                        selected = selected,
                        onClick = {
                            onChange(
                                filters.copy(
                                    brands = if (selected) filters.brands - brand else filters.brands + brand,
                                ),
                            )
                        },
                        label = { Text(brand, style = MaterialTheme.typography.bodyLarge) },
                        modifier = Modifier.heightIn(min = 48.dp),
                        // El check evita depender solo del color para saber qué está elegido.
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


        // Precio: una sola bolita que se desliza para elegir el precio máximo.
        val priceInteraction = remember { MutableInteractionSource() }
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text("Precio máximo", style = MaterialTheme.typography.titleMedium)
            Text(
                if (filters.priceRange == bounds) "Cualquier precio"
                else "Hasta ${formatClp(filters.priceRange.endInclusive.toInt())}",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Slider(
                value = filters.priceRange.endInclusive,
                onValueChange = { v ->
                    val snapped = (v / PRICE_STEP).roundToInt() * PRICE_STEP
                    onChange(
                        filters.copy(
                            priceRange = bounds.start..snapped.coerceIn(PRICE_STEP, bounds.endInclusive),
                        ),
                    )
                },
                valueRange = bounds,
                interactionSource = priceInteraction,
                modifier = Modifier.heightIn(min = 56.dp),
                colors = SliderDefaults.colors(
                    thumbColor = RfBrown,
                    activeTrackColor = RfBrown,
                    inactiveTrackColor = RfOutline,
                ),
                thumb = {
                    SliderDefaults.Thumb(
                        interactionSource = priceInteraction,
                        colors = SliderDefaults.colors(thumbColor = RfBrown),
                        thumbSize = DpSize(32.dp, 32.dp),
                    )
                },
            )
        }

        // Disponibilidad
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 56.dp)
                .toggleable(
                    value = filters.onlyInStock,
                    role = Role.Switch,
                    onValueChange = { onChange(filters.copy(onlyInStock = it)) },
                ),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column {
                Text("Disponibilidad", style = MaterialTheme.typography.titleMedium)
                Text(
                    "Solo productos con stock",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Switch(
                checked = filters.onlyInStock,
                onCheckedChange = null,
                colors = SwitchDefaults.colors(checkedTrackColor = RfBrown, checkedThumbColor = RfWhite),
            )
        }

        // Acciones: un solo botón principal, "Limpiar" como acción secundaria.
        Row(
            modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            TextButton(onClick = onClear, modifier = Modifier.heightIn(min = 56.dp)) {
                Text("Limpiar", style = MaterialTheme.typography.labelLarge, color = RfBrown)
            }
            RfPrimaryButton(
                text = when (resultCount) {
                    0 -> "No hay productos"
                    1 -> "Ver 1 producto"
                    else -> "Ver $resultCount productos"
                },
                onClick = onDone,
                modifier = Modifier.weight(1f),
            )
        }
    }
}