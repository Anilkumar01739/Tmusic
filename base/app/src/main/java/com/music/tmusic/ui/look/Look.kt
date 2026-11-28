package com.music.tmusic.ui.look

import android.provider.Settings
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import com.music.tmusic.data.preferences.Look
import com.music.tmusic.data.preferences.LookPref
import com.music.tmusic.ui.theme.AppDisplay
import com.music.tmusic.ui.theme.AppSans

/** The look the screens below are drawn in; see [Look]. */
val LocalLook = compositionLocalOf { Look.IMMERSIVE }

/** Hands the chosen look ([LookPref.look]) to everything inside. */
@Composable
fun ProvideLook(content: @Composable () -> Unit) {
    CompositionLocalProvider(LocalLook provides LookPref.look, content = content)
}

/** Immersive body UI: Nunito. */
val ImmersiveSans = AppSans

/** Immersive hero headings: Caveat. */
val ImmersiveDisplay = AppDisplay

/**
 * The phone's "Remove animations" setting, read once at the root (see App) for both looks.
 * Null where nothing provides it: [rememberReduceMotion] then reads the setting itself.
 */
val LocalReduceMotion = compositionLocalOf<Boolean?> { null }

/**
 * True when the phone asks for no animation ("Remove animations": the animator duration
 * scale is 0). Read once per composition; the setting rarely changes while a screen is up.
 */
@Composable
fun rememberReduceMotion(): Boolean = LocalReduceMotion.current ?: rememberReduceMotionSetting()

@Composable
private fun rememberReduceMotionSetting(): Boolean {
    val context = LocalContext.current
    return remember(context) {
        Settings.Global.getFloat(context.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f) == 0f
    }
}
