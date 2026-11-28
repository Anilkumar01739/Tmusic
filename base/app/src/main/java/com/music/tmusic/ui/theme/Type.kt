package com.music.tmusic.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import app.tmusic.engine.R

/** Nunito (UI/body) and Caveat (display headings) — SIL Open Font License 1.1. */
@OptIn(androidx.compose.ui.text.ExperimentalTextApi::class)
private fun nunito(weight: Int) = Font(
    R.font.nunito,
    weight = FontWeight(weight),
    variationSettings = androidx.compose.ui.text.font.FontVariation.Settings(
        androidx.compose.ui.text.font.FontVariation.weight(weight),
    ),
)

@OptIn(androidx.compose.ui.text.ExperimentalTextApi::class)
private fun caveat(weight: Int) = Font(
    R.font.caveat,
    weight = FontWeight(weight),
    variationSettings = androidx.compose.ui.text.font.FontVariation.Settings(
        androidx.compose.ui.text.font.FontVariation.weight(weight),
    ),
)

private val nunitoWeights = listOf(400, 500, 600, 700)
private val caveatWeights = listOf(400, 500, 600, 700)

/** Controls, body, section titles, navigation. */
val AppSans = FontFamily(nunitoWeights.map { nunito(it) })

/** Emotional / hero headings (handwritten). */
val AppDisplay = FontFamily(caveatWeights.map { caveat(it) })

val AppSansTitle = AppSans
val Montserrat = AppSans

private val ui = TextStyle(fontFamily = AppSans, color = TmusicBrand.TextPrimary)
private val display = TextStyle(fontFamily = AppDisplay, color = TmusicBrand.TextPrimary)

val Typography = Typography(
    displayLarge = display.copy(fontSize = 56.sp, lineHeight = 62.sp, fontWeight = FontWeight.SemiBold),
    displayMedium = display.copy(fontSize = 48.sp, lineHeight = 54.sp, fontWeight = FontWeight.SemiBold),
    displaySmall = display.copy(fontSize = 40.sp, lineHeight = 46.sp, fontWeight = FontWeight.SemiBold),
    headlineLarge = ui.copy(fontSize = 27.sp, lineHeight = 32.sp, fontWeight = FontWeight.SemiBold),
    headlineMedium = ui.copy(fontSize = 25.sp, lineHeight = 30.sp, fontWeight = FontWeight.SemiBold),
    headlineSmall = ui.copy(fontSize = 23.sp, lineHeight = 28.sp, fontWeight = FontWeight.SemiBold),
    titleLarge = ui.copy(fontSize = 20.sp, lineHeight = 26.sp, fontWeight = FontWeight.SemiBold),
    titleMedium = ui.copy(fontSize = 18.sp, lineHeight = 24.sp, fontWeight = FontWeight.SemiBold),
    titleSmall = ui.copy(fontSize = 17.sp, lineHeight = 22.sp, fontWeight = FontWeight.SemiBold),
    bodyLarge = ui.copy(fontSize = 17.sp, lineHeight = 24.sp, fontWeight = FontWeight.Normal),
    bodyMedium = ui.copy(fontSize = 16.sp, lineHeight = 22.sp, fontWeight = FontWeight.Normal),
    bodySmall = ui.copy(fontSize = 15.sp, lineHeight = 21.sp, fontWeight = FontWeight.Normal),
    labelLarge = ui.copy(fontSize = 16.sp, lineHeight = 20.sp, fontWeight = FontWeight.Medium),
    labelMedium = ui.copy(fontSize = 15.sp, lineHeight = 19.sp, fontWeight = FontWeight.Medium),
    labelSmall = ui.copy(fontSize = 13.sp, lineHeight = 17.sp, fontWeight = FontWeight.Normal, color = TmusicBrand.TextSecondary),
)
