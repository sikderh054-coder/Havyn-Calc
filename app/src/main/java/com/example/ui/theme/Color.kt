package com.example.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

// Light Mode — Pure Monochrome Off-White Liquid Glass
val LightBgStart = Color(0xFFF5F5F7)
val LightBgMid = Color(0xFFFFFFFF)
val LightBgEnd = Color(0xFFEBEBEF)
val LightOrbOne = Color(0xFFFFFFFF)
val LightOrbTwo = Color(0xFFD1D1D6)
val LightOrbThree = Color(0xFFE5E5EA)

val LightPrimary = Color(0xFF000000)
val LightOnPrimary = Color(0xFFFFFFFF)
val LightSecondary = Color(0xFF3A3A3C)
val LightOnSecondary = Color(0xFFFFFFFF)
val LightSurface = Color(0xFFFFFFFF)
val LightOnSurface = Color(0xFF000000)
val LightOnSurfaceVariant = Color(0xFF636366)
val LightOutline = Color(0xFFD1D1D6)
val LightError = Color(0xFFD70015)
val LightAccentPill = Color(0xFF1C1C1E)

// Dark Mode — Pure iPhone Pitch-Black Liquid Glass (#000000)
val DarkBgStart = Color(0xFF000000)
val DarkBgMid = Color(0xFF050506)
val DarkBgEnd = Color(0xFF000000)
val DarkOrbOne = Color(0xFFFFFFFF)
val DarkOrbTwo = Color(0xFFA1A1AA)
val DarkOrbThree = Color(0xFF71717A)

val DarkPrimary = Color(0xFFFFFFFF)
val DarkOnPrimary = Color(0xFF000000)
val DarkSecondary = Color(0xFFE5E5EA)
val DarkOnSecondary = Color(0xFF000000)
val DarkSurface = Color(0xFF1C1C1E)
val DarkOnSurface = Color(0xFFFFFFFF)
val DarkOnSurfaceVariant = Color(0xFF8E8E93)
val DarkOutline = Color(0xFF2C2C2E)
val DarkError = Color(0xFFFF453A)
val DarkAccentPill = Color(0xFFE5E5EA)

@Immutable
data class GlassPalette(
    val isDark: Boolean,
    val bgStart: Color,
    val bgMid: Color,
    val bgEnd: Color,
    val orbOne: Color,
    val orbTwo: Color,
    val orbThree: Color,
    val cardFillTop: Color,
    val cardFillBottom: Color,
    val cardBorder: Color,
    val cardSpecular: Color,
    val cardInnerGlow: Color,
    val navBarFill: Color,
    val navBarBorder: Color,
    val navActivePill: Color,
    val keyNumberFillTop: Color,
    val keyNumberFillBottom: Color,
    val keyNumberBorder: Color,
    val keyNumberContent: Color,
    val keyUtilityFillTop: Color,
    val keyUtilityFillBottom: Color,
    val keyUtilityBorder: Color,
    val keyUtilityContent: Color,
    val keyOperatorFillTop: Color,
    val keyOperatorFillBottom: Color,
    val keyOperatorBorder: Color,
    val keyOperatorContent: Color,
    val keyEqualsStart: Color,
    val keyEqualsEnd: Color,
    val keyEqualsContent: Color,
    val keyDangerContent: Color,
    val pillTrack: Color,
    val pillActive: Color,
    val savingsAccent: Color,
    val savingsContainer: Color,
    val subtleDivider: Color,
    val inputFill: Color,
    val pressFlash: Color
)

val LightGlassPalette = GlassPalette(
    isDark = false,
    bgStart = LightBgStart,
    bgMid = LightBgMid,
    bgEnd = LightBgEnd,
    orbOne = LightOrbOne,
    orbTwo = LightOrbTwo,
    orbThree = LightOrbThree,
    cardFillTop = Color(0xD9FFFFFF),
    cardFillBottom = Color(0x99F2F2F7),
    cardBorder = Color(0x22000000),
    cardSpecular = Color(0xFFFFFFFF),
    cardInnerGlow = Color(0x88FFFFFF),
    navBarFill = Color(0xDCFFFFFF),
    navBarBorder = Color(0x1F000000),
    navActivePill = Color(0x14000000),
    keyNumberFillTop = Color(0xEEFFFFFF),
    keyNumberFillBottom = Color(0xCCF2F2F7),
    keyNumberBorder = Color(0x1E000000),
    keyNumberContent = Color(0xFF000000),
    keyUtilityFillTop = Color(0xD9E5E5EA),
    keyUtilityFillBottom = Color(0xB8D1D1D6),
    keyUtilityBorder = Color(0x24000000),
    keyUtilityContent = Color(0xFF000000),
    keyOperatorFillTop = Color(0xFFDCDCE0),
    keyOperatorFillBottom = Color(0xFFC4C4C9),
    keyOperatorBorder = Color(0x2E000000),
    keyOperatorContent = Color(0xFF000000),
    keyEqualsStart = Color(0xFF1C1C1E),
    keyEqualsEnd = Color(0xFF000000),
    keyEqualsContent = Color(0xFFFFFFFF),
    keyDangerContent = Color(0xFF1C1C1E),
    pillTrack = Color(0x12000000),
    pillActive = Color(0xFF000000),
    savingsAccent = LightAccentPill,
    savingsContainer = Color(0x14000000),
    subtleDivider = Color(0x18000000),
    inputFill = Color(0xCCFFFFFF),
    pressFlash = Color(0x22000000)
)

val DarkGlassPalette = GlassPalette(
    isDark = true,
    bgStart = DarkBgStart,
    bgMid = DarkBgMid,
    bgEnd = DarkBgEnd,
    orbOne = DarkOrbOne,
    orbTwo = DarkOrbTwo,
    orbThree = DarkOrbThree,
    cardFillTop = Color(0xD91C1C1E),
    cardFillBottom = Color(0xB8111113),
    cardBorder = Color(0x29FFFFFF),
    cardSpecular = Color(0x52FFFFFF),
    cardInnerGlow = Color(0x1FFFFFFF),
    navBarFill = Color(0xE0161618),
    navBarBorder = Color(0x29FFFFFF),
    navActivePill = Color(0x26FFFFFF),
    keyNumberFillTop = Color(0xE6262629),
    keyNumberFillBottom = Color(0xCC1A1A1C),
    keyNumberBorder = Color(0x24FFFFFF),
    keyNumberContent = Color(0xFFFFFFFF),
    keyUtilityFillTop = Color(0xCC48484C),
    keyUtilityFillBottom = Color(0xB3333336),
    keyUtilityBorder = Color(0x38FFFFFF),
    keyUtilityContent = Color(0xFFFFFFFF),
    keyOperatorFillTop = Color(0x52FFFFFF),
    keyOperatorFillBottom = Color(0x2EFFFFFF),
    keyOperatorBorder = Color(0x5CFFFFFF),
    keyOperatorContent = Color(0xFFFFFFFF),
    keyEqualsStart = Color(0xFFFFFFFF),
    keyEqualsEnd = Color(0xFFE5E5EA),
    keyEqualsContent = Color(0xFF000000),
    keyDangerContent = Color(0xFFFFFFFF),
    pillTrack = Color(0x1AFFFFFF),
    pillActive = Color(0xFFFFFFFF),
    savingsAccent = DarkAccentPill,
    savingsContainer = Color(0x1CFFFFFF),
    subtleDivider = Color(0x1FFFFFFF),
    inputFill = Color(0xBF1C1C1E),
    pressFlash = Color(0x33FFFFFF)
)

val LocalGlassPalette = staticCompositionLocalOf { DarkGlassPalette }
