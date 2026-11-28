package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.shape.RoundedCornerShape

private val ZakkerhaLightColorScheme = lightColorScheme(
    primary = RoyalBlue,
    onPrimary = Color.White,
    primaryContainer = RoyalBlueContainer,
    onPrimaryContainer = OnRoyalBlueContainer,
    secondary = GoldAccent,
    onSecondary = Color.White,
    secondaryContainer = GoldContainer,
    onSecondaryContainer = OnGoldContainer,
    tertiary = SuccessGreen,
    onTertiary = Color.White,
    tertiaryContainer = SuccessContainer,
    onTertiaryContainer = OnSuccessContainer,
    background = SkyBackground,
    onBackground = TextPrimary,
    surface = CoolSurface,
    onSurface = TextPrimary,
    surfaceVariant = Color(0xFFEFF4FB),
    onSurfaceVariant = TextSecondary,
    outline = SoftBorder,
    error = ErrorRose,
    onError = Color.White,
    errorContainer = ErrorContainer,
    onErrorContainer = OnErrorContainer
)

private val ZakkerhaShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun ZakkerhaSahTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = ZakkerhaLightColorScheme,
        typography = ZakkerhaTypography,
        shapes = ZakkerhaShapes,
        content = content
    )
}
