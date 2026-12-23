package cl.royalfishing.core.designsystem.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import cl.royalfishing.core.designsystem.RfBrown
import cl.royalfishing.core.designsystem.RfCream
import cl.royalfishing.core.designsystem.RfOutline
import cl.royalfishing.core.designsystem.RfWhite

/** Botón con ícono y texto: el estado se entiende sin depender solo del color. */
@Composable
fun RfFavoriteButton(
    isFavorite: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier,
) {
    OutlinedButton(
        onClick = onToggle,
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 52.dp),
        shape = RoundedCornerShape(26.dp),
        border = BorderStroke(
            width = if (isFavorite) 2.dp else 1.dp,
            color = if (isFavorite) RfBrown else RfOutline,
        ),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = if (isFavorite) RfCream else RfWhite,
            contentColor = RfBrown,
        ),
    ) {
        Icon(
            if (isFavorite) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
            contentDescription = null,
            modifier = Modifier.size(24.dp),
        )
        Spacer(Modifier.width(10.dp))
        Text(
            if (isFavorite) "Guardado en favoritos" else "Guardar en favoritos",
            style = MaterialTheme.typography.labelLarge,
        )
    }
}