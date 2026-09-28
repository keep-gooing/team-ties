package com.oleshchuk.teamties.core.theme.material

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp

private val DarkColorScheme = darkColorScheme(
    primary = Color(0xFFA5A3FF),
    onPrimary = Color(0xFF1E1B6B),
    primaryContainer = Color(0xFF3B35B8),
    onPrimaryContainer = Color(0xFFE5E4FF),
    secondary = Color(0xFF5FD9CB),
    onSecondary = Color(0xFF04403A),
    secondaryContainer = Color(0xFF0B5A52),
    onSecondaryContainer = Color(0xFFCCF3EE),
    tertiary = Color(0xFFFFA796),
    onTertiary = Color(0xFF4A1409),
    tertiaryContainer = Color(0xFF8A3320),
    onTertiaryContainer = Color(0xFFFFE1DA),
    background = Color(0xFF0E0F16),
    onBackground = Color(0xFFE5E6F0),
    surface = Color(0xFF0E0F16),
    onSurface = Color(0xFFE5E6F0),
    surfaceVariant = Color(0xFF2A2C3A),
    onSurfaceVariant = Color(0xFFA8AABD),
    surfaceContainerLowest = Color(0xFF0A0B10),
    surfaceContainerLow = Color(0xFF14151E),
    surfaceContainer = Color(0xFF181925),
    surfaceContainerHigh = Color(0xFF212230),
    surfaceContainerHighest = Color(0xFF2B2D3D),
    outline = Color(0xFF777A90),
    outlineVariant = Color(0xFF2E3042),
)

private val LightColorScheme = lightColorScheme(
    primary = BrandIndigo,
    onPrimary = OnBrand,
    primaryContainer = Color(0xFFE5E4FF),
    onPrimaryContainer = Color(0xFF1E1B6B),
    secondary = Color(0xFF0D9488),
    onSecondary = OnBrand,
    secondaryContainer = Color(0xFFCCF3EE),
    onSecondaryContainer = Color(0xFF04403A),
    tertiary = Color(0xFFC4513A),
    onTertiary = OnBrand,
    tertiaryContainer = Color(0xFFFFE1DA),
    onTertiaryContainer = Color(0xFF4A1409),
    background = Color(0xFFFAFAFD),
    onBackground = Color(0xFF14151F),
    surface = Color(0xFFFAFAFD),
    onSurface = Color(0xFF14151F),
    surfaceVariant = Color(0xFFE8E9F3),
    onSurfaceVariant = Color(0xFF5B5E73),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFF5F6FB),
    surfaceContainer = Color(0xFFF0F1F8),
    surfaceContainerHigh = Color(0xFFE9EBF4),
    surfaceContainerHighest = Color(0xFFE2E4EF),
    outline = Color(0xFF8C8FA5),
    outlineVariant = Color(0xFFE3E5EF),
)

private val AppShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(30.dp),
)

@Composable
fun MessengerTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }

        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        shapes = AppShapes,
        content = content
    )
}
