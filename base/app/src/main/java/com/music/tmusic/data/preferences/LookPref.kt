package com.music.tmusic.data.preferences

/*
 * The app's look: Classic (today's) or Immersive, picked during the onboarding.
 */

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

/** The two looks. Tmusic defaults to [IMMERSIVE] (iPhone-style UI). */
enum class Look {
    CLASSIC, IMMERSIVE;

    companion object {
        fun of(name: String?): Look = entries.firstOrNull { it.name == name } ?: IMMERSIVE
    }
}

object LookPref {
    private const val PREF = "settings_prefs"
    private const val KEY = "look"
    private const val KEY_CHOSEN = "look_chosen"
    private const val KEY_OFFERED = "look_offered"
    private const val KEY_TMUSIC_DEFAULTS = "tmusic_immersive_defaults_v1"

    /** Always Immersive. A stored Classic choice is ignored. */
    var look by mutableStateOf(Look.IMMERSIVE)
        private set

    fun set(c: Context, value: Look) {
        val forced = if (value == Look.CLASSIC) Look.IMMERSIVE else value
        look = forced
        prefs(c).edit().putString(KEY, forced.name).apply()
    }

    /** The look step of the onboarding was seen (new installs and updates alike). */
    fun isChosen(c: Context): Boolean = prefs(c).getBoolean(KEY_CHOSEN, false)
    fun setChosen(c: Context) = prefs(c).edit().putBoolean(KEY_CHOSEN, true).putBoolean(KEY_OFFERED, true).apply()

    /** The new-look popup was shown to an existing user (or the onboarding look step covered it). */
    fun isOffered(c: Context): Boolean = prefs(c).getBoolean(KEY_OFFERED, false)
    fun setOffered(c: Context) = prefs(c).edit().putBoolean(KEY_OFFERED, true).apply()
    fun clearOffered(c: Context) = prefs(c).edit().remove(KEY_OFFERED).apply()

    /**
     * Tmusic ships Immersive only: a one-time pass overwrites a Classic choice left from Myspoti
     * and skips the look onboarding popup.
     */
    fun applyTmusicDefaults(c: Context) {
        set(c, Look.IMMERSIVE)
        prefs(c).edit()
            .putBoolean(KEY_CHOSEN, true)
            .putBoolean(KEY_OFFERED, true)
            .putBoolean(KEY_TMUSIC_DEFAULTS, true)
            .apply()
    }

    private fun prefs(c: Context) = c.getSharedPreferences(PREF, Context.MODE_PRIVATE)
}
