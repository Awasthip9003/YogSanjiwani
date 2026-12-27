package com.example.ui.theme

import androidx.compose.ui.graphics.Color

// Luminous Authentic Yoga Studio Palette:
// Warm Alabaster Ivory, Pure Sunlit Cards, Botanical Teal-Emerald, Terracotta Clay & Temple Brass Gold

// Dark Mode ("शांत संध्या / Warm Evening Calm" — clean warm obsidian charcoal, crisp contrast, zero muddiness)
val ObsidianBg = Color(0xFF121615)        // Clean warm obsidian charcoal
val ObsidianDeep = Color(0xFF0C0F0E)      // Deep ink base & high-contrast pill text
val ObsidianSurface = Color(0xFF1B2220)   // Calm elevated charcoal surface
val ObsidianCard = Color(0xFF232C29)      // Crisp dark slate card
val ObsidianElevated = Color(0xFF2D3834)  // Interactive control chip surface

// Refined Soft Top Wash for Dark Mode
val SunriseCoralTop = Color(0xFF1F3831)   // Subtle emerald dusk wash
val SunriseRoseMid = Color(0xFF172823)    // Smooth blend into obsidian
val SunrisePlumFade = Color(0xFF121A18)   // Seamless transition

// Harmonized sage top / glow / highlight text tokens
val SageMistTop = SunriseCoralTop
val SageGlow = Color(0xFF2C6E5B)          // Rich botanical teal-emerald accent surface
val SageDeep = Color(0xFF1D3E35)          // Deep emerald container
val SageSoft = Color(0xFFE6F0EC)          // Crisp soft ivory-mint highlight text
val SageMutedText = Color(0xFFC8D1CD)     // Clean readable neutral-silver secondary text

// Balanced Signature Accents (Terracotta Mat Clay, Fresh Sage, Brass Gold, Calm Sky Slate)
val PeachGlow = Color(0xFFE59570)         // Warm sunset terracotta clay
val PeachSoft = Color(0xFFF6E7DE)         // Soft clay-cream highlight
val PeachDeep = Color(0xFF6B3E2B)         // Grounded clay tint for routine cards

val RoseAccent = Color(0xFF7EC1A8)        // Fresh mint-sage accent (exhale, calm badges)
val RoseDeep = Color(0xFF214A3E)          // Deep teal-sage container
val LavenderAccent = Color(0xFF8FB0C9)    // Serene calm sky-slate accent
val LavenderDeep = Color(0xFF243A4A)      // Muted slate-blue container

val GlassFill = Color(0x28F2F6F4)         // Crisp translucent frosted glass pill
val GlassFillStrong = Color(0x3DF2F6F4)
val GlassFillDark = Color(0xE0101514)     // Frosted dark glass bar
val GlassStroke = Color(0x38E2ECE7)       // Subtle hairline border
val GlassStrokeSoft = Color(0x22E2ECE7)

val PureWhite = Color(0xFFFFFFFF)
val SoftWhite = Color(0xFFFAF6F0)

// Core semantic brand accents
val SaffronPrimary = Color(0xFF5DC4A1)    // Vibrant yet soothing Mint-Jade (dark mode primary)
val SaffronDeep = Color(0xFF2C7A63)
val SaffronSoft = Color(0xFF1B352D)
val SaffronContainerDark = Color(0xFF1B352D)
val SaffronOnDark = Color(0xFFD5F0E6)

val TurmericAccent = Color(0xFFE8C56B)    // Radiant temple brass gold (streaks, hold, Om glow)
val TurmericWarm = Color(0xFFB8882C)
val TurmericSoft = Color(0xFF332A17)
val TurmericDeepText = Color(0xFFF7EBC6)
val TurmericContainerDark = Color(0xFF332A17)

// Primary interactive token aligned to calming botanical emerald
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

// Light Mode (DEFAULT — "सूर्योदय सत्व / Sunlit Sanctuary")
// Airy warm alabaster ivory + pure white floating cards + botanical teal-emerald + warm terracotta
val LightBg = Color(0xFFFAF6F0)           // Sunlit warm alabaster ivory
val LightDeep = Color(0xFFF2EAE0)         // Soft sandstone base
val LightSurface = Color(0xFFFFFFFF)      // Pure crisp white cards
val LightCard = Color(0xFFFFFFFF)
val LightElevated = Color(0xFFF3ECE2)     // Warm linen secondary controls
val LightSunriseTop = Color(0xFFE5EFE9)   // Fresh whisper-soft morning sage mist
val LightSunriseMid = Color(0xFFF5EEE5)   // Soft sunlit cream
val LightSunriseFade = Color(0xFFFAF6F0)
val LightInkPrimary = Color(0xFF1A2421)   // Crisp deep charcoal ink (>12:1 contrast)
val LightInkSecondary = Color(0xFF5A6863) // Clear comfortable slate secondary text
val LightAccentSoft = Color(0xFF1F6B5C)   // Crisp botanical teal label text
val LightGlassFill = Color(0xEBFFFFFF)
val LightGlassFillStrong = Color(0xFAFFFFFF)
val LightGlassBar = Color(0xF5FFFFFF)
val LightGlassStroke = Color(0x1E263D36)
val LightOutline = Color(0xFFCFD6D2)
val LightOutlineVariant = Color(0xFFE8E0D4)
val LightSaffron = Color(0xFF1F6B5C)      // Rich calming Botanical Teal-Emerald primary
val LightPeach = Color(0xFFC86D4B)        // Authentic warm Terracotta Clay secondary
val LightRose = Color(0xFF3E826E)         // Fresh Botanical Sage
val LightGold = Color(0xFFB58428)         // Warm Temple Brass Gold
val LightLavender = Color(0xFF52728F)     // Serene Morning Sky Slate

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
    cardShadowAlpha = 0.05f
)
