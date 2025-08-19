package com.example.mywordoftheday.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// Tus colores personalizados
val PrimaryGreen = Color(0xFF2F855A)
val TealAccent = Color(0xFF319795)
val DarkGray = Color(0xFF1F2937)
val LightMint = Color(0xFFD1FAE5)

// Esquema de colores claro
private val LightColorScheme = lightColorScheme(
    primary = PrimaryGreen,
    onPrimary = Color.White,
    primaryContainer = LightMint,
    onPrimaryContainer = DarkGray,

    secondary = TealAccent,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFE0F7FA),
    onSecondaryContainer = DarkGray,

    tertiary = DarkGray,
    onTertiary = Color.White,

    background = LightMint,
    onBackground = DarkGray,

    surface = Color.White,
    onSurface = DarkGray,
    surfaceVariant = Color(0xFFF5F5F5),
    onSurfaceVariant = Color(0xFF6B7280),

    error = Color(0xFFDC2626),
    onError = Color.White,
    errorContainer = Color(0xFFFEE2E2),
    onErrorContainer = Color(0xFF991B1B),

    outline = Color(0xFFD1D5DB),
    outlineVariant = Color(0xFFE5E7EB)
)

// Esquema de colores oscuro
private val DarkColorScheme = darkColorScheme(
    primary = PrimaryGreen,
    onPrimary = Color.White,
    primaryContainer = DarkGray,
    onPrimaryContainer = LightMint,

    secondary = TealAccent,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFF164E63),
    onSecondaryContainer = Color(0xFF7DD3FC),

    tertiary = LightMint,
    onTertiary = DarkGray,

    background = Color(0xFF111827),
    onBackground = Color.White,

    surface = DarkGray,
    onSurface = Color.White,
    surfaceVariant = Color(0xFF374151),
    onSurfaceVariant = Color(0xFF9CA3AF),

    error = Color(0xFFF87171),
    onError = Color.Black,
    errorContainer = Color(0xFF7F1D1D),
    onErrorContainer = Color(0xFFFECACA),

    outline = Color(0xFF6B7280),
    outlineVariant = Color(0xFF4B5563)
)

@Composable
fun MywordofthedayTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) {
        DarkColorScheme
    } else {
        LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography(),
        content = content
    )
}