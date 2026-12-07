package com.suresh.rsr.ui.components

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.TextFieldColors
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.suresh.rsr.ui.theme.CardDark1
import com.suresh.rsr.ui.theme.ElectricBlue
import com.suresh.rsr.ui.theme.RichNavy
import com.suresh.rsr.ui.theme.TextOnDark
import com.suresh.rsr.ui.theme.TextOnLight
import com.suresh.rsr.ui.theme.TextSub
import com.suresh.rsr.ui.theme.White

/**
 * Single source of truth for OutlinedTextField colors across the entire app.
 * Accent: ElectricBlue (dark) / RichNavy (light) — matches the app bar gradient.
 */
@Composable
fun appFieldColors(isDark: Boolean = isSystemInDarkTheme()): TextFieldColors {
    val accent = if (isDark) ElectricBlue else RichNavy
    val container = if (isDark) CardDark1 else White
    val textColor = if (isDark) TextOnDark else TextOnLight
    return OutlinedTextFieldDefaults.colors(
        focusedContainerColor   = container,
        unfocusedContainerColor = container,
        focusedBorderColor      = accent,
        unfocusedBorderColor    = accent.copy(alpha = 0.35f),
        focusedLabelColor       = accent,
        unfocusedLabelColor     = accent.copy(alpha = 0.55f),
        focusedTextColor        = textColor,
        unfocusedTextColor      = textColor,
        cursorColor             = accent,
        disabledContainerColor  = if (isDark) CardDark1.copy(alpha = 0.6f) else Color(0xFFF5F5F5),
        disabledBorderColor     = accent.copy(alpha = 0.2f),
        disabledLabelColor      = TextSub,
        disabledTextColor       = textColor.copy(alpha = 0.6f)
    )
}

/**
 * Variant for screens with a full-bleed gradient background (e.g. LoginScreen).
 * Uses a semi-transparent container so the background shows through.
 */
@Composable
fun appGradientFieldColors(): TextFieldColors {
    val accent = ElectricBlue
    return OutlinedTextFieldDefaults.colors(
        focusedContainerColor   = White.copy(alpha = 0.08f),
        unfocusedContainerColor = White.copy(alpha = 0.05f),
        focusedBorderColor      = accent,
        unfocusedBorderColor    = White.copy(alpha = 0.30f),
        focusedLabelColor       = accent,
        unfocusedLabelColor     = White.copy(alpha = 0.55f),
        focusedTextColor        = White,
        unfocusedTextColor      = White,
        cursorColor             = accent
    )
}
