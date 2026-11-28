package com.music.tmusic.ui.immersive

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.music.tmusic.ui.look.ImmersiveDisplay
import com.music.tmusic.ui.look.ImmersiveSans

import com.music.tmusic.ui.theme.TmusicBrand

/*
 * Immersive look tokens: navy surfaces, Nunito UI type, Caveat for hero/emotional headings,
 * rounded covers, translucent glass chrome, and cover tint as accent when available.
 */
object Immersive {
    // Colours — Tmusic night palette.
    val Page = TmusicBrand.Page
    val Raised = TmusicBrand.Surface
    val Separator = TmusicBrand.Separator
    val Text = TmusicBrand.TextPrimary
    val TextSecondary = TmusicBrand.TextSecondary
    val TextTertiary = TextSecondary.copy(alpha = 0.65f)
    /** Default lavender until a supporter picks another Immersive accent in Settings. */
    val Accent: Color get() = com.music.tmusic.data.api.SupportReminder.run {
        if (immersiveAccentChosen) immersiveAccent.color else TmusicBrand.Primary
    }
    val GlassFill = TmusicBrand.Glass
    val GlassEdge = TmusicBrand.GlassEdge
    val Destructive = TmusicBrand.Coral
    val CardEdge = TmusicBrand.Border.copy(alpha = 0.45f)

    // Shapes.
    val CoverSmall: Shape = RoundedCornerShape(8.dp)
    val CoverMedium: Shape = RoundedCornerShape(12.dp)
    val CoverLarge: Shape = RoundedCornerShape(16.dp)
    val Card: Shape = RoundedCornerShape(16.dp)
    val Button: Shape = RoundedCornerShape(14.dp)

    // Type — Caveat for hero/emotional lines; Nunito for sections, cards, and controls.
    private val base = TextStyle(fontFamily = ImmersiveSans, color = Text)
    private val display = TextStyle(fontFamily = ImmersiveDisplay, color = Text)
    val LargeTitle = display.copy(fontSize = 56.sp, lineHeight = 62.sp, fontWeight = FontWeight.SemiBold)
    val Title = base.copy(fontSize = 25.sp, lineHeight = 30.sp, fontWeight = FontWeight.SemiBold)
    val Headline = base.copy(fontSize = 18.sp, lineHeight = 24.sp, fontWeight = FontWeight.SemiBold)
    val Body = base.copy(fontSize = 16.sp, lineHeight = 22.sp, fontWeight = FontWeight.Normal)
    val BodyStrong = Body.copy(fontWeight = FontWeight.SemiBold)
    val Subhead = base.copy(fontSize = 14.sp, lineHeight = 19.sp, color = TextSecondary, fontWeight = FontWeight.Normal)
    val Caption = base.copy(fontSize = 13.sp, lineHeight = 17.sp, color = TextSecondary, fontWeight = FontWeight.Normal)
    val Lyric = display.copy(fontSize = 48.sp, lineHeight = 54.sp, fontWeight = FontWeight.SemiBold)

    // Spacing.
    val Gutter = 20.dp
    val RowHeight = 60.dp
    /** Room the floating tab bar and mini player take at the bottom of every page. */
    val BottomChrome = 170.dp
}

/** A translucent bar or capsule (tab bar, mini player, menus). */
fun Modifier.glass(shape: Shape = CircleShape): Modifier =
    this.background(Immersive.GlassFill, shape).border(1.dp, Immersive.GlassEdge, shape)
