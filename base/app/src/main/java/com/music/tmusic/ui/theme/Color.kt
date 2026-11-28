package com.music.tmusic.ui.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp

val AppBackground: Color get() =
    if (app.tmusic.power.EnergySettings.oledBlack) Color.Black else TmusicBrand.Background
val GridBackground: Color get() = TmusicBrand.Sidebar

/** The accent (Tmusic lavender, or the colour a supporter chose). */
val AppPalette: Color get() = AppAccent
val AppAccent: Color get() = com.music.tmusic.data.api.SupportReminder.run {
    val chosen = accentOf(com.music.tmusic.data.preferences.LookPref.look).color
    if (com.music.tmusic.data.preferences.LookPref.look == com.music.tmusic.data.preferences.Look.IMMERSIVE &&
        !com.music.tmusic.data.api.SupportReminder.immersiveAccentChosen
    ) TmusicBrand.Primary else chosen
}

/** Primary text and icons. */
val AppText: Color = TmusicBrand.TextPrimary
/** Secondary text and icons. */
val AppMuted: Color = TmusicBrand.TextSecondary
/** Destructive actions (delete, leave, block) and failures shown as text. */
val AppDestructive = TmusicBrand.Coral
/** What a tint is mixed with to make a header. */
val AppShade: Color = TmusicBrand.Background

/** Raised surface tone from the palette. */
fun tone(argb: Long): Color = Color(argb)

/** The cover's colour as a page header: darkened toward the page, so the title stays readable. */
fun headerTint(tint: Color, amount: Float): Color = lerp(tint, TmusicBrand.Background, amount)
