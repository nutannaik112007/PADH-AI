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

private val PadhAIDarkColorScheme = darkColorScheme(
    primary = DarkPurplePrimary,
    onPrimary = Color(0xFF1E0B4B),
    primaryContainer = DarkPurpleContainer,
    onPrimaryContainer = DarkOnPurpleContainer,
    secondary = DarkOrangeAccent,
    onSecondary = Color(0xFF431407),
    secondaryContainer = DarkOrangeContainer,
    onSecondaryContainer = Color(0xFFFFEDD5),
    tertiary = PadhEmeraldSuccess,
    onTertiary = Color.White,
    background = DarkBackground,
    onBackground = DarkOnSurface,
    surface = DarkSurface,
    onSurface = DarkOnSurface,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkOnSurfaceVariant,
    outline = DarkOutline
)

private val PadhAILightColorScheme = lightColorScheme(
    primary = PadhPurplePrimary,
    onPrimary = Color.White,
    primaryContainer = PadhPurpleContainer,
    onPrimaryContainer = PadhOnPurpleContainer,
    secondary = PadhOrangeAccent,
    onSecondary = Color.White,
    secondaryContainer = PadhOrangeContainer,
    onSecondaryContainer = PadhOnOrangeContainer,
    tertiary = PadhEmeraldSuccess,
    onTertiary = Color.White,
    background = LightBackground,
    onBackground = LightOnSurface,
    surface = LightSurface,
    onSurface = LightOnSurface,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = LightOnSurfaceVariant,
    outline = LightOutline
)

val PadhAIShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun PadhAITheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) PadhAIDarkColorScheme else PadhAILightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = PadhAITypography,
        shapes = PadhAIShapes,
        content = content
    )
}
