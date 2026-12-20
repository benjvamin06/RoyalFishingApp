package cl.royalfishing.core.designsystem

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val RfColorScheme = lightColorScheme(
    primary = RfBrown,
    onPrimary = RfWhite,
    primaryContainer = RfCream,
    onPrimaryContainer = RfBrownDark,
    secondary = RfGreen,
    onSecondary = RfWhite,
    background = RfWhite,
    onBackground = RfInk,
    surface = RfWhite,
    onSurface = RfInk,
    surfaceVariant = RfCream,
    onSurfaceVariant = RfMuted,
    outline = RfOutline,
    error = RfSale,
)

@Composable
fun RoyalFishingTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = RfColorScheme,
        typography = RfTypography,
        content = content,
    )
}