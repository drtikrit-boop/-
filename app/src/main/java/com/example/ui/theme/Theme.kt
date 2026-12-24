package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp

private val NotqniLightColorScheme = lightColorScheme(
    primary = SkyBluePrimary,
    onPrimary = Color.White,
    primaryContainer = SkyBlueContainer,
    onPrimaryContainer = OnSkyBlueContainer,
    secondary = TurquoiseSecondary,
    onSecondary = Color.White,
    secondaryContainer = TurquoiseContainer,
    onSecondaryContainer = OnTurquoiseContainer,
    tertiary = LavenderTertiary,
    onTertiary = Color.White,
    tertiaryContainer = LavenderContainer,
    onTertiaryContainer = OnLavenderContainer,
    background = AppBackground,
    onBackground = TextPrimary,
    surface = SurfaceWhite,
    onSurface = TextPrimary,
    surfaceVariant = SurfaceVariantSoft,
    onSurfaceVariant = TextSecondary,
    surfaceContainerLowest = SurfaceLowest,
    surfaceContainerLow = Color(0xFFF9FCFE),
    surfaceContainer = Color(0xFFF0F6FB),
    surfaceContainerHigh = Color(0xFFE7F0F7),
    surfaceContainerHighest = Color(0xFFDDE9F3),
    outline = OutlineSoft,
    outlineVariant = OutlineVariantSoft,
    error = Color(0xFFC94444),
    onError = Color.White,
    errorContainer = Color(0xFFFFE5E5),
    onErrorContainer = Color(0xFF691212),
)

private val NotqniDarkColorScheme = darkColorScheme(
    primary = DarkPrimary,
    onPrimary = Color(0xFF062C49),
    primaryContainer = Color(0xFF144266),
    onPrimaryContainer = SkyBlueContainer,
    secondary = DarkSecondary,
    onSecondary = Color(0xFF033534),
    secondaryContainer = Color(0xFF0B4E4D),
    onSecondaryContainer = TurquoiseContainer,
    tertiary = DarkTertiary,
    onTertiary = Color(0xFF2B1B57),
    tertiaryContainer = Color(0xFF423075),
    onTertiaryContainer = LavenderContainer,
    background = DarkBackground,
    onBackground = Color(0xFFE9F2F9),
    surface = DarkSurface,
    onSurface = Color(0xFFE9F2F9),
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = Color(0xFFB3C7D8),
    outline = Color(0xFF395267),
    outlineVariant = Color(0xFF273D50),
)

val NotqniShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(30.dp),
)

@Composable
fun NotqniTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) NotqniDarkColorScheme else NotqniLightColorScheme
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = AppTypography,
            shapes = NotqniShapes,
            content = content,
        )
    }
}
