package com.example.ui.theme

import androidx.compose.ui.graphics.Color

// Natural & Soothing Yoga palette (Marathi wellness dashboard)
// Light: Warm Sand / Soft Cream + Pure Off-White cards + Deep Sage Green + Warm Terracotta
// Dark: Warm obsidian with same brand accents for consistency.

val ObsidianBg = Color(0xFF121615)
val ObsidianDeep = Color(0xFF0C0F0E)
val ObsidianSurface = Color(0xFF1B2220)
val ObsidianCard = Color(0xFF232C29)
val ObsidianElevated = Color(0xFF2D3834)

val SunriseCoralTop = Color(0xFF1F3831)
val SunriseRoseMid = Color(0xFF172823)
val SunrisePlumFade = Color(0xFF121A18)

val SageMistTop = SunriseCoralTop
val SageGlow = Color(0xFF2C6E5B)
val SageDeep = Color(0xFF1D3E35)
val SageSoft = Color(0xFFE6F0EC)
val SageMutedText = Color(0xFFC8D1CD)

val PeachGlow = Color(0xFFE59570)
val PeachSoft = Color(0xFFF6E7DE)
val PeachDeep = Color(0xFF6B3E2B)

val RoseAccent = Color(0xFF7EC1A8)
val RoseDeep = Color(0xFF214A3E)
val LavenderAccent = Color(0xFF8FB0C9)
val LavenderDeep = Color(0xFF243A4A)

val GlassFill = Color(0x28F2F6F4)
val GlassFillStrong = Color(0x3DF2F6F4)
val GlassFillDark = Color(0xE0101514)
val GlassStroke = Color(0x38E2ECE7)
val GlassStrokeSoft = Color(0x22E2ECE7)

val PureWhite = Color(0xFFFFFFFF)
val SoftWhite = Color(0xFFFAF6F0)

val SaffronPrimary = Color(0xFF5DC4A1)
val SaffronDeep = Color(0xFF2C7A63)
val SaffronSoft = Color(0xFF1B352D)
val SaffronContainerDark = Color(0xFF1B352D)
val SaffronOnDark = Color(0xFFD5F0E6)

val TurmericAccent = Color(0xFFE8C56B)
val TurmericWarm = Color(0xFFB8882C)
val TurmericSoft = Color(0xFF332A17)
val TurmericDeepText = Color(0xFFF7EBC6)
val TurmericContainerDark = Color(0xFF332A17)

val TulsiGreen = SaffronPrimary
val TulsiDeep = Color(0xFF19382F)
val TulsiSoft = Color(0xFF1F3B33)
val TulsiLight = LavenderAccent
val TulsiContainerDark = LavenderDeep

val OffWhiteBackground = ObsidianBg
val WarmSurface = ObsidianSurface
val WarmSurfaceVariant = ObsidianCard
val WarmSurfaceContainer = ObsidianElevated
val WarmOutline = Color(0xFF4B5954)
val WarmOutlineVariant = Color(0xFF2B3532)

val InkPrimary = Color(0xFFF4F1EC)
val InkSecondary = SageMutedText

val DarkBackground = ObsidianBg
val DarkSurface = ObsidianSurface
val DarkSurfaceVariant = ObsidianCard
val DarkSurfaceContainer = ObsidianElevated
val DarkOutline = Color(0xFF4B5954)
val DarkInkPrimary = Color(0xFFF4F1EC)
val DarkInkSecondary = SageMutedText

// Light Mode (DEFAULT) — requested natural soothing palette
val LightBg = Color(0xFFF8F6F0)           // Warm Sand / Soft Cream (background)
val LightDeep = Color(0xFFF1EDE4)
val LightSurface = Color(0xFFFFFFFF)      // Pure Off-White cards
val LightCard = Color(0xFFFFFFFF)
val LightElevated = Color(0xFFF3EFE8)
val LightSunriseTop = Color(0xFFEDF4EE)   // soft sage mist
val LightSunriseMid = Color(0xFFF6F2E9)
val LightSunriseFade = Color(0xFFF8F6F0)
val LightInkPrimary = Color(0xFF1F2937)   // Deep Charcoal
val LightInkSecondary = Color(0xFF6B7280) // Muted Olive-Grey
val LightAccentSoft = Color(0xFF2E5A44)
val LightGlassFill = Color(0xF2FFFFFF)
val LightGlassFillStrong = Color(0xFAFFFFFF)
val LightGlassBar = Color(0xF7FFFFFF)
val LightGlassStroke = Color(0x1A2E5A44)
val LightOutline = Color(0xFFD7DDD6)
val LightOutlineVariant = Color(0xFFE7E3D9)
val LightSaffron = Color(0xFF2E5A44)      // Deep Sage Green (primary)
val LightPeach = Color(0xFFD97736)        // Warm Terracotta / Soft Saffron (accent)
val LightRose = Color(0xFF4A7C59)         // Earthy Moss
val LightGold = Color(0xFFD97736)
val LightLavender = Color(0xFF7A8F86)

data class YogPalette(
    val isDark: Boolean,
    val bg: Color,
    val deep: Color,
    val surface: Color,
    val card: Color,
    val cardElevated: Color,
    val sunriseTop: Color,
    val sunriseMid: Color,
    val sunriseFade: Color,
    val inkPrimary: Color,
    val inkSecondary: Color,
    val inkAccentSoft: Color,
    val glassFill: Color,
    val glassFillStrong: Color,
    val glassFillBar: Color,
    val glassStroke: Color,
    val outline: Color,
    val outlineVariant: Color,
    val primary: Color,
    val onPrimary: Color,
    val peach: Color,
    val rose: Color,
    val gold: Color,
    val lavender: Color,
    val cardShadowAlpha: Float
)

val DarkYogPalette = YogPalette(
    isDark = true,
    bg = ObsidianBg,
    deep = ObsidianDeep,
    surface = ObsidianSurface,
    card = ObsidianCard,
    cardElevated = ObsidianElevated,
    sunriseTop = SunriseCoralTop,
    sunriseMid = SunriseRoseMid,
    sunriseFade = SunrisePlumFade,
    inkPrimary = DarkInkPrimary,
    inkSecondary = SageMutedText,
    inkAccentSoft = SageSoft,
    glassFill = GlassFill,
    glassFillStrong = GlassFillStrong,
    glassFillBar = GlassFillDark,
    glassStroke = GlassStroke,
    outline = DarkOutline,
    outlineVariant = WarmOutlineVariant,
    primary = SaffronPrimary,
    onPrimary = ObsidianDeep,
    peach = PeachGlow,
    rose = RoseAccent,
    gold = TurmericAccent,
    lavender = LavenderAccent,
    cardShadowAlpha = 0f
)

val LightYogPalette = YogPalette(
    isDark = false,
    bg = LightBg,
    deep = LightDeep,
    surface = LightSurface,
    card = LightCard,
    cardElevated = LightElevated,
    sunriseTop = LightSunriseTop,
    sunriseMid = LightSunriseMid,
    sunriseFade = LightSunriseFade,
    inkPrimary = LightInkPrimary,
    inkSecondary = LightInkSecondary,
    inkAccentSoft = LightAccentSoft,
    glassFill = LightGlassFill,
    glassFillStrong = LightGlassFillStrong,
    glassFillBar = LightGlassBar,
    glassStroke = LightGlassStroke,
    outline = LightOutline,
    outlineVariant = LightOutlineVariant,
    primary = LightSaffron,
    onPrimary = PureWhite,
    peach = LightPeach,
    rose = LightRose,
    gold = LightGold,
    lavender = LightLavender,
    cardShadowAlpha = 0.06f
)
