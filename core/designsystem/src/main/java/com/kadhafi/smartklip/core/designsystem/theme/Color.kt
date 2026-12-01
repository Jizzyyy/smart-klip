package com.kadhafi.smartklip.core.designsystem.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

/**
 * Semantic color tokens for Smart Klip's Warm Minimalism + Soft Glass aesthetic.
 */
@Immutable
data class SmartKlipColors(
    val canvasBackground: Color,
    val cardSurface: Color,
    val cardSurfaceAlt: Color,
    val inkPrimary: Color,
    val inkSecondary: Color,
    val hairlineBorder: Color,
    val glassTint: Color,
    val glassBorder: Color,
    val accentPillBg: Color,
    val accentPillInk: Color,
    val inactivePillBg: Color,
    val inactivePillInk: Color,
    val isDark: Boolean,
)

val LightSmartKlipColors =
    SmartKlipColors(
        canvasBackground = Color(0xFFF4F3F0),
        cardSurface = Color(0xFFFFFFFF),
        cardSurfaceAlt = Color(0xFFEBE9E4),
        inkPrimary = Color(0xFF111111),
        inkSecondary = Color(0xFF76736E),
        hairlineBorder = Color(0x14111111),
        glassTint = Color(0xD1FFFFFF),
        glassBorder = Color(0x80FFFFFF),
        accentPillBg = Color(0xFF111111),
        accentPillInk = Color(0xFFFFFFFF),
        inactivePillBg = Color(0xFFE9E7E2),
        inactivePillInk = Color(0xFF4A4844),
        isDark = false,
    )

val DarkSmartKlipColors =
    SmartKlipColors(
        canvasBackground = Color(0xFF121211),
        cardSurface = Color(0xFF1C1C1A),
        cardSurfaceAlt = Color(0xFF262523),
        inkPrimary = Color(0xFFF5F4F0),
        inkSecondary = Color(0xFF9A968F),
        hairlineBorder = Color(0x26FFFFFF),
        glassTint = Color(0xBF1C1C1A),
        glassBorder = Color(0x2EFFFFFF),
        accentPillBg = Color(0xFFF5F4F0),
        accentPillInk = Color(0xFF111111),
        inactivePillBg = Color(0xFF262523),
        inactivePillInk = Color(0xFFC5C2BC),
        isDark = true,
    )

val LocalSmartKlipColors = staticCompositionLocalOf { LightSmartKlipColors }
