package com.music.tmusic.ui.theme

import android.app.Activity
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat

/** Tmusic night palette mapped onto Material 3. */
private fun tmusicColorScheme(accent: Color) = darkColorScheme(
    primary = accent,
    onPrimary = TmusicBrand.Background,
    primaryContainer = TmusicBrand.SurfaceSelected,
    onPrimaryContainer = TmusicBrand.TextPrimary,
    secondary = TmusicBrand.Lavender,
    onSecondary = TmusicBrand.Background,
    secondaryContainer = TmusicBrand.SurfaceElevated,
    onSecondaryContainer = TmusicBrand.TextPrimary,
    tertiary = TmusicBrand.PrimaryLight,
    onTertiary = TmusicBrand.Background,
    background = AppBackground,
    onBackground = TmusicBrand.TextPrimary,
    surface = TmusicBrand.Surface,
    onSurface = TmusicBrand.TextPrimary,
    surfaceVariant = TmusicBrand.SurfaceElevated,
    onSurfaceVariant = TmusicBrand.TextSecondary,
    surfaceTint = Color.Transparent,
    surfaceDim = TmusicBrand.Background,
    surfaceBright = TmusicBrand.SurfaceElevated,
    surfaceContainerLowest = TmusicBrand.Background,
    surfaceContainerLow = TmusicBrand.Sidebar,
    surfaceContainer = TmusicBrand.Surface,
    surfaceContainerHigh = TmusicBrand.SurfaceElevated,
    surfaceContainerHighest = TmusicBrand.SurfaceSelected,
    inverseSurface = TmusicBrand.TextPrimary,
    inverseOnSurface = TmusicBrand.Background,
    inversePrimary = accent,
    outline = TmusicBrand.Border,
    outlineVariant = TmusicBrand.Border.copy(alpha = 0.65f),
    error = TmusicBrand.Coral,
    onError = TmusicBrand.Background,
    scrim = TmusicBrand.Background.copy(alpha = 0.72f),
)

@Composable
fun SpotuiTheme(
    content: @Composable () -> Unit
) {
    val energy by app.tmusic.power.EnergySettings.state.collectAsStateWithLifecycle()
    val policy = energy.policy
    androidx.compose.runtime.LaunchedEffect(policy.videoMaxHeight, policy.allowBackgroundLookups) {
        com.music.tmusic.video.MusicVideoController.onEnergyPolicyChanged()
    }
    val visualScheme: ColorScheme = tmusicColorScheme(AppAccent)
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.attributes = window.attributes.apply { preferredRefreshRate = policy.displayRefreshCap }
            window.statusBarColor = Color.Transparent.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = false
            window.navigationBarColor = Color.Transparent.toArgb()
            window.isNavigationBarContrastEnforced = false
            WindowCompat.getInsetsController(window, view).isAppearanceLightNavigationBars = false
            window.setBackgroundDrawable(android.graphics.drawable.ColorDrawable(AppBackground.toArgb()))
        }
    }

    MaterialTheme(
        colorScheme = visualScheme,
        typography = Typography,
    ) {
        androidx.compose.material3.ProvideTextStyle(
            value = androidx.compose.material3.LocalTextStyle.current.copy(
                fontFamily = Montserrat,
                letterSpacing = 0.sp,
            ),
            content = content,
        )
    }
}
