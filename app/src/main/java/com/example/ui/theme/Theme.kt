package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val SakuraLightColorScheme = lightColorScheme(
    primary = ToriiRed,
    onPrimary = Color.White,
    primaryContainer = SakuraBlossom,
    onPrimaryContainer = ToriiRedDark,
    secondary = MidnightBlue,
    onSecondary = Color.White,
    secondaryContainer = SkyIndigoLight,
    onSecondaryContainer = MidnightBlue,
    tertiary = CoinGold,
    onTertiary = Color.White,
    tertiaryContainer = CoinGoldLight,
    onTertiaryContainer = Color(0xFF4F3200),
    background = WashiCream,
    onBackground = InkText,
    surface = WashiCream,
    onSurface = InkText,
    surfaceVariant = WashiSurface,
    onSurfaceVariant = InkMuted,
    surfaceContainerLow = WashiSurface,
    surfaceContainer = WashiContainer,
    outline = WashiOutline,
    outlineVariant = Color(0xFFEFDFD3)
)

private val MidnightDarkColorScheme = darkColorScheme(
    primary = SakuraBlossom,
    onPrimary = ToriiRedDark,
    primaryContainer = Color(0xFF7B192B),
    onPrimaryContainer = SakuraSoft,
    secondary = Color(0xFFA7B5FF),
    onSecondary = MidnightBlue,
    secondaryContainer = MidnightElevated,
    onSecondaryContainer = Color(0xFFE0E6FF),
    tertiary = Color(0xFFFFD56A),
    onTertiary = Color(0xFF3E2700),
    tertiaryContainer = Color(0xFF5A3B00),
    onTertiaryContainer = CoinGoldLight,
    background = MidnightBlue,
    onBackground = Color(0xFFF6F2F8),
    surface = MidnightBlue,
    onSurface = Color(0xFFF6F2F8),
    surfaceVariant = MidnightSurface,
    onSurfaceVariant = Color(0xFFC5C2D6),
    surfaceContainerLow = MidnightSurface,
    surfaceContainer = MidnightElevated,
    outline = Color(0xFF3C4775),
    outlineVariant = Color(0xFF2C365C)
)

val JapaneseMasterShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun JapaneseMasterTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) MidnightDarkColorScheme else SakuraLightColorScheme
    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        shapes = JapaneseMasterShapes,
        content = content
    )
}
