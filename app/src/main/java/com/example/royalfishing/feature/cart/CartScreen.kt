package cl.example.royalfishing.feature.cart

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.ShoppingCart
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import cl.royalfishing.core.designsystem.RfBrown
import cl.royalfishing.core.designsystem.RfCream
import cl.royalfishing.core.designsystem.RfInk
import cl.royalfishing.core.designsystem.RfWhite
import cl.royalfishing.core.designsystem.components.RfPrimaryButton
import cl.royalfishing.core.designsystem.components.formatClp
import cl.example.royalfishing.data.CartLine
import cl.example.royalfishing.data.CartState
import cl.example.royalfishing.data.MAX_QTY
import kotlinx.coroutines.launch

@Composable
fun CartScreen(
    cart: CartState,
    onBack: () -> Unit,
    onProductClick: (String) -> Unit = {},
    onCheckout: () -> Unit = {},
) {
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val lines = cart.lines

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = { CartTopBar(count = cart.count, onBack = onBack) },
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
            if (lines.isNotEmpty()) CheckoutBar(subtotal = cart.subtotal, onCheckout = onCheckout)
        },
    ) { padding ->
        if (lines.isEmpty()) {
            EmptyCart(onContinue = onBack, modifier = Modifier.padding(padding))
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                items(lines, key = { "${it.product.id}|${it.variant}" }) { line ->
                    CartLineCard(
                        line = line,
                        onOpen = { onProductClick(line.product.id) },
                        onDecrease = { cart.decrease(line) },
                        onIncrease = { cart.increase(line) },
                        onRemove = {
                            cart.remove(line)
                            scope.launch {
                                snackbarHostState.currentSnackbarData?.dismiss()
                                val result = snackbarHostState.showSnackbar(
                                    message = "Producto quitado",
                                    actionLabel = "Deshacer",
                                    duration = SnackbarDuration.Long,
                                )
                                if (result == SnackbarResult.ActionPerformed) cart.restore(line)
                            }
                        },
                    )
                }
            }
        }
    }
}

@Composable
private fun CartTopBar(count: Int, onBack: () -> Unit) {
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
        Text("Mi carrito", style = MaterialTheme.typography.titleLarge)
        Spacer(Modifier.weight(1f))
        if (count > 0) {
            Text(
                if (count == 1) "1 producto" else "$count productos",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(end = 12.dp),
            )
        }
    }
}

/** Cada producto es una sola tarjeta: foto, datos, cantidad, total y "Quitar" quedan agrupados. */
@Composable
private fun CartLineCard(
    line: CartLine,
    onOpen: () -> Unit,
    onDecrease: () -> Unit,
    onIncrease: () -> Unit,
    onRemove: () -> Unit,
) {
    val product = line.product
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = RfWhite),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .clickable(onClickLabel = "Ver producto", onClick = onOpen),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(84.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(RfCream),
                    contentAlignment = Alignment.Center,
                ) {
                    // TODO: reemplazar por AsyncImage (Coil) cuando lleguen las fotos reales.
                    Text(product.emoji, style = MaterialTheme.typography.headlineMedium)
                }
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    Text(
                        product.name,
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                    if (line.variant != null) {
                        Text(
                            "${product.variantLabel}: ${line.variant}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Text(
                        formatClp(product.price),
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                QuantityStepper(line.quantity, onDecrease, onIncrease)
                Text(formatClp(line.total), style = MaterialTheme.typography.titleMedium)
            }

            TextButton(onClick = onRemove, modifier = Modifier.heightIn(min = 48.dp)) {
                Text("Quitar", style = MaterialTheme.typography.labelLarge, color = RfBrown)
            }
        }
    }
}

/** Botones − y + de 52dp. El − se apaga en 1: quitar el producto es una acción aparte y explícita. */
@Composable
private fun QuantityStepper(quantity: Int, onDecrease: () -> Unit, onIncrease: () -> Unit) {
    val shape = RoundedCornerShape(14.dp)
    Row(
        modifier = Modifier
            .border(1.dp, MaterialTheme.colorScheme.outline, shape)
            .clip(shape),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        StepButton("−", "Quitar una unidad", enabled = quantity > 1, onClick = onDecrease)
        Text(
            "$quantity",
            style = MaterialTheme.typography.titleMedium,
            textAlign = TextAlign.Center,
            modifier = Modifier.widthIn(min = 40.dp),
        )
        StepButton("+", "Agregar una unidad", enabled = quantity < MAX_QTY, onClick = onIncrease)
    }
}

@Composable
private fun StepButton(symbol: String, description: String, enabled: Boolean, onClick: () -> Unit) {
    IconButton(
        onClick = onClick,
        enabled = enabled,
        modifier = Modifier
            .size(52.dp)
            .semantics { contentDescription = description },
        colors = IconButtonDefaults.iconButtonColors(contentColor = RfBrown),
    ) {
        Text(symbol, fontSize = 28.sp)
    }
}

/** Barra fija abajo: total a la vista y una sola acción principal. */
@Composable
private fun CheckoutBar(subtotal: Int, onCheckout: () -> Unit) {
    Surface(color = RfWhite, shadowElevation = 8.dp) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column {
                    Text("Subtotal", style = MaterialTheme.typography.titleMedium)
                    Text(
                        "El envío se calcula al pagar",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Text(formatClp(subtotal), style = MaterialTheme.typography.headlineMedium)
            }
            RfPrimaryButton(
                text = "Pagar",
                onClick = onCheckout,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

@Composable
private fun EmptyCart(onContinue: () -> Unit, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Icon(
            Icons.Outlined.ShoppingCart,
            contentDescription = null,
            tint = RfBrown,
            modifier = Modifier.size(64.dp),
        )
        Spacer(Modifier.height(16.dp))
        Text(
            "Tu carrito está vacío",
            style = MaterialTheme.typography.titleLarge,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(8.dp))
        Text(
            "Agrega productos para verlos aquí.",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(24.dp))
        RfPrimaryButton(text = "Ver productos", onClick = onContinue)
    }
}