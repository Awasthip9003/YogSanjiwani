package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.data.AppThemeMode

private val YogSunriseDarkColorScheme = darkColorScheme(
    primary = SaffronPrimary,
    onPrimary = ObsidianDeep,
    primaryContainer = SageDeep,
    onPrimaryContainer = DarkInkPrimary,
    secondary = RoseAccent,
    onSecondary = ObsidianDeep,
    secondaryContainer = RoseDeep,
    onSecondaryContainer = SageSoft,
    tertiary = LavenderAccent,
    onTertiary = ObsidianDeep,
    tertiaryContainer = LavenderDeep,
    onTertiaryContainer = DarkInkPrimary,
    background = ObsidianBg,
    onBackground = DarkInkPrimary,
    surface = ObsidianSurface,
    onSurface = DarkInkPrimary,
    surfaceVariant = ObsidianCard,
    onSurfaceVariant = SageMutedText,
    surfaceContainerLowest = ObsidianDeep,
    surfaceContainerLow = ObsidianSurface,
    surfaceContainer = ObsidianCard,
    surfaceContainerHigh = ObsidianElevated,
    outline = DarkOutline,
    outlineVariant = WarmOutlineVariant
)

private val YogSunriseLightColorScheme = lightColorScheme(
    primary = LightSaffron,
    onPrimary = PureWhite,
    primaryContainer = Color(0xFFDCEAE2),
    onPrimaryContainer = Color(0xFF15372A),
    secondary = LightRose,
    onSecondary = PureWhite,
    secondaryContainer = Color(0xFFE3EEE8),
    onSecondaryContainer = Color(0xFF1A3D31),
    tertiary = LightLavender,
    onTertiary = PureWhite,
    tertiaryContainer = Color(0xFFE3EDF5),
    onTertiaryContainer = Color(0xFF1F384D),
    background = LightBg,
    onBackground = LightInkPrimary,
    surface = LightSurface,
    onSurface = LightInkPrimary,
    surfaceVariant = LightElevated,
    onSurfaceVariant = LightInkSecondary,
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFFCF9F4),
    surfaceContainer = LightElevated,
    surfaceContainerHigh = Color(0xFFEDE5D8),
    outline = LightOutline,
    outlineVariant = LightOutlineVariant
)

val LocalYogPalette = staticCompositionLocalOf { LightYogPalette }

val yogColors: YogPalette
    @Composable
    @ReadOnlyComposable
    get() = LocalYogPalette.current

val YogShapes = Shapes(
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(26.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun resolveIsDarkTheme(themeMode: AppThemeMode): Boolean = when (themeMode) {
    AppThemeMode.DARK -> true
    AppThemeMode.LIGHT -> false
    AppThemeMode.SYSTEM -> isSystemInDarkTheme()
}

@Composable
fun YogSanjeevaniTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit
) {
    val palette = if (darkTheme) DarkYogPalette else LightYogPalette
    val colorScheme = if (darkTheme) YogSunriseDarkColorScheme else YogSunriseLightColorScheme

    CompositionLocalProvider(LocalYogPalette provides palette) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = YogTypography,
            shapes = YogShapes,
            content = content
        )
    }
}
