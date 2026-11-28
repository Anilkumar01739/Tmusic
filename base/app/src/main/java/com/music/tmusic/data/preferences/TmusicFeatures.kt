package com.music.tmusic.data.preferences

import android.content.Context

/** Tmusic product toggles (Myspoti fork). */
object TmusicFeatures {
    /** Extension store, setup step, and settings links; built-in downloads stay on. */
    const val extensionsUiEnabled = false
    /** Spotify Jam (QR join, invite link) in the Listen on sheet. */
    const val jamEnabled = false

    fun applyDefaults(context: Context) {
        if (!extensionsUiEnabled) {
            com.music.tmusic.ui.screens.Setup.setExtensionsSeen(context)
        }
        val brand = context.getSharedPreferences("tmusic_brand", Context.MODE_PRIVATE)
        if (!brand.getBoolean("accent_palette_v2", false)) {
            // colors_v1 forced pink before the night palette. Lavender is the default until a choice is saved.
            if (brand.getBoolean("colors_v1", false)) {
                val support = context.getSharedPreferences("support_reminder", Context.MODE_PRIVATE)
                if (support.getString("accent_immersive", null) == "pink") {
                    support.edit().remove("accent_immersive").remove("accent_classic").apply()
                }
            }
            brand.edit().putBoolean("accent_palette_v2", true).apply()
        }
        // Liquid glass stays on, and the AMOLED black page is no longer a setting.
        LiquidGlassPref.forceOn(context)
        app.tmusic.power.EnergySettings.setBlackBackground(false)
    }
}
