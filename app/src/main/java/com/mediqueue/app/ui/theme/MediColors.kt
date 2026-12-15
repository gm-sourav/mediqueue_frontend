package com.mediqueue.app.ui.theme

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color

/**
 * App palette. Every colour is a getter that picks the Light or Dark value,
 * so existing `MediColors.X` call sites keep working and recompose on theme change.
 * `isDark` is set once in MainActivity from the phone's system theme.
 */
object MediColors {
    var isDark by mutableStateOf(false)

    private fun c(light: Long, dark: Long) = Color(if (isDark) dark else light)

    val Bg: Color get() = c(0xFFF3F8FA, 0xFF0D1719)        // app background
    val Card: Color get() = c(0xFFFFFFFF, 0xFF15242A)      // cards / surfaces
    val Border: Color get() = c(0xFFDDE8EC, 0xFF2A3B42)
    val CardBorder: Color get() = c(0xFFE9F0F2, 0xFF22343A)
    val Field: Color get() = c(0xFFEEF3F5, 0xFF1C2D33)     // filled text-field background
    val Pill: Color get() = c(0xFFE2F4F3, 0xFF12373A)      // soft teal tint
    val TealTint: Color get() = c(0xFFE6F3F2, 0xFF12302F)
    val Teal: Color get() = c(0xFF0A8A83, 0xFF14A39B)      // primary
    val TealDark: Color get() = c(0xFF066B6B, 0xFF6FDAD3)  // teal TEXT on tinted surfaces
    val TealLight: Color get() = c(0xFF12B5AC, 0xFF12B5AC)
    val TealDeep: Color = Color(0xFF066B6B)                // fixed dark teal (gradients / on white)
    val OnTeal: Color = Color(0xFFFFFFFF)                  // text/icons on Teal
    val Text: Color get() = c(0xFF0F2A33, 0xFFE8F3F5)
    val Muted: Color get() = c(0xFF5E7681, 0xFF9BB3BB)
    val Danger: Color get() = c(0xFFD64545, 0xFFF06B6B)
    val Accent: Color get() = c(0xFF2F7DE1, 0xFF5B9BF0)
    val Disabled: Color get() = c(0xFFE4EBEC, 0xFF1F2F35)
    val Track: Color get() = c(0xFFD3E6E4, 0xFF2A4745)
    val ShimmerBase: Color get() = c(0xFFE4ECEF, 0xFF1F3036)
    val ShimmerLight: Color get() = c(0xFFF3F8F9, 0xFF2A3F46)

    // status tints (background + text)
    val GreenBg: Color get() = c(0xFFDDF3E7, 0xFF143A2A)
    val GreenText: Color get() = c(0xFF1B8A57, 0xFF5BD39A)
    val AmberBg: Color get() = c(0xFFFFF1D2, 0xFF3F3012)
    val AmberText: Color get() = c(0xFFA86A00, 0xFFF0B84A)
    val BlueBg: Color get() = c(0xFFE1EDFB, 0xFF15304F)
    val BlueText: Color get() = c(0xFF2468B5, 0xFF7DB4F2)
    val RedBg: Color get() = c(0xFFFDE5E2, 0xFF4A1F1D)
    val RedText: Color get() = c(0xFFC73B2E, 0xFFF28A80)
    val PurpleTint: Color get() = c(0xFFEFE8FB, 0xFF2A2147)
    val PurpleIcon: Color get() = c(0xFF7A4FC9, 0xFFB49BF0)
}
