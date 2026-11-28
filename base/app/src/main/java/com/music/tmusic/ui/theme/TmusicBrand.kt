package com.music.tmusic.ui.theme

import androidx.compose.ui.graphics.Color

/** Tmusic night palette — lavender accents on deep navy surfaces. */
object TmusicBrand {
    val Background = Color(0xFF101629)
    val Sidebar = Color(0xFF11182D)
    val Surface = Color(0xFF1B2440)
    val SurfaceElevated = Color(0xFF252F50)
    val SurfaceSelected = Color(0xFF343C68)
    val Primary = Color(0xFF9B98E8)
    val PrimaryLight = Color(0xFFB9B5F4)
    val Lavender = Color(0xFFA7A4D9)
    val TextPrimary = Color(0xFFF1EFF8)
    val TextSecondary = Color(0xFFA9AED0)
    val Moonlight = Color(0xFFFFD99F)
    val Coral = Color(0xFFF39A91)
    val Success = Color(0xFF8BD6B2)
    val Border = Color(0xFF303A5C)

    /** Restrained lavender wash for chips and highlights. */
    val PrimarySoft = Primary.copy(alpha = 0.22f)
    val Secondary = Lavender

    /** Primary buttons — subtle lavender gradient (use in theme-aware controls). */
    val PrimaryGradientTop = PrimaryLight
    val PrimaryGradientBottom = Primary

    // Legacy names used across Immersive + classic UI.
    val Page = Background
    val PageElevated = Background
    val Glass = SurfaceElevated.copy(alpha = 0.92f)
    val GlassEdge = Primary.copy(alpha = 0.28f)
    val Separator = Border.copy(alpha = 0.55f)
}
