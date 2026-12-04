package com.suresh.rsr.ui.theme

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

// ── Deep dark palette ─────────────────────────────────────────────
val DeepSpace     = Color(0xFF050A18)
val DeepNavy      = Color(0xFF0C1A3A)
val RichNavy      = Color(0xFF0F2156)
val BrightBlue    = Color(0xFF1A73E8)
val ElectricBlue  = Color(0xFF42A5F5)
val CardDark1     = Color(0xFF0F1E3D)
val CardDark2     = Color(0xFF172649)
val CardDark3     = Color(0xFF1E3060)

// ── Accent ───────────────────────────────────────────────────────
val AccentOrange  = Color(0xFFFF6D00)
val AccentAmber   = Color(0xFFFF9800)
val AccentRed     = Color(0xFFE53935)
val AccentRedDark = Color(0xFFB71C1C)

// ── Light surface palette ─────────────────────────────────────────
val LightBg1      = Color(0xFFF0F4FF)
val LightBg2      = Color(0xFFE3ECFF)
val LightCard1    = Color(0xFFFFFFFF)
val LightCard2    = Color(0xFFF5F8FF)
val LightCard3    = Color(0xFFEAF0FF)

// ── Text ─────────────────────────────────────────────────────────
val TextOnDark    = Color(0xFFE8EDF5)
val TextSub       = Color(0xFF8B9BB4)
val White         = Color(0xFFFFFFFF)
val TextOnLight   = Color(0xFF0C1A3A)
val DividerDark   = Color(0xFF1A2A4A)
val DividerLight  = Color(0xFFDDE5F5)

// ── Legacy aliases kept for other screens ────────────────────────
val Navy900    = RichNavy
val Blue500    = ElectricBlue
val Slate900   = DeepSpace
val Slate800   = DeepNavy
val Slate700   = CardDark1
val Orange500  = AccentOrange
val Amber400   = AccentAmber
val OrangeDark = Color(0xFFE65100)
val AmberDark  = Color(0xFFE65100)
val Red500     = AccentRed
val Red700     = AccentRedDark
val RedDark    = AccentRed
val RedDeep    = AccentRedDark
val BlueLight  = LightBg1
val BlueLighter= LightBg2
val SlateText  = TextSub
val SlateHint  = TextSub
val DarkText   = TextOnDark
val DarkHint   = TextSub

// ── Gradient brushes ──────────────────────────────────────────────
object AppGradients {

    fun splashBrush(isDark: Boolean): Brush = Brush.verticalGradient(
        if (isDark) listOf(DeepSpace, DeepNavy, RichNavy)
        else        listOf(RichNavy, BrightBlue, ElectricBlue)
    )

    fun appBarBrush(isDark: Boolean): Brush = Brush.horizontalGradient(
        if (isDark) listOf(DeepNavy, RichNavy)
        else        listOf(RichNavy, BrightBlue)
    )

    fun backgroundBrush(isDark: Boolean): Brush = Brush.verticalGradient(
        if (isDark) listOf(DeepSpace, DeepNavy)
        else        listOf(LightBg1, LightBg2)
    )

    fun cardBrush(isDark: Boolean): Brush = Brush.verticalGradient(
        if (isDark) listOf(CardDark1, CardDark2)
        else        listOf(LightCard1, LightCard2)
    )

    fun cardAccentBrush(isDark: Boolean): Brush = Brush.verticalGradient(
        if (isDark) listOf(BrightBlue, ElectricBlue)
        else        listOf(RichNavy, BrightBlue)
    )

    fun ctaButtonBrush(isDark: Boolean): Brush = Brush.horizontalGradient(
        if (isDark) listOf(BrightBlue, ElectricBlue)
        else        listOf(RichNavy, BrightBlue)
    )

    fun badgeBrush(isDark: Boolean): Brush = Brush.horizontalGradient(
        listOf(AccentOrange, AccentAmber)
    )

    fun fabBrush(isDark: Boolean): Brush = Brush.linearGradient(
        if (isDark) listOf(BrightBlue, ElectricBlue)
        else        listOf(RichNavy, BrightBlue)
    )

    fun dangerBrush(isDark: Boolean): Brush = Brush.horizontalGradient(
        listOf(AccentRed, AccentRedDark)
    )

    fun sheetBrush(isDark: Boolean): Brush = Brush.verticalGradient(
        if (isDark) listOf(CardDark1, CardDark2, CardDark3)
        else        listOf(LightCard1, LightCard2, LightCard3)
    )
}
