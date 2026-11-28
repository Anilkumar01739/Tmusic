package com.music.tmusic.data.preferences

import android.content.Context
import android.content.SharedPreferences

/** App-wide SharedPreferences (`tmusic_prefs`), migrated once from legacy `myspoti_prefs`. */
object TmusicPrefs {
    const val APP_FILE = "tmusic_prefs"
    private const val LEGACY_APP_FILE = "myspoti_prefs"
    private const val MIGRATED = "_migrated_from_myspoti_prefs"

    fun app(context: Context): SharedPreferences {
        val ctx = context.applicationContext
        val prefs = ctx.getSharedPreferences(APP_FILE, Context.MODE_PRIVATE)
        if (!prefs.getBoolean(MIGRATED, false)) {
            copyAll(ctx.getSharedPreferences(LEGACY_APP_FILE, Context.MODE_PRIVATE), prefs)
            prefs.edit().putBoolean(MIGRATED, true).apply()
        }
        return prefs
    }

    private fun copyAll(from: SharedPreferences, to: SharedPreferences) {
        if (from.all.isEmpty()) return
        to.edit().apply {
            from.all.forEach { (key, value) ->
                when (value) {
                    is Boolean -> putBoolean(key, value)
                    is Int -> putInt(key, value)
                    is Long -> putLong(key, value)
                    is Float -> putFloat(key, value)
                    is String -> putString(key, value)
                    is Set<*> -> @Suppress("UNCHECKED_CAST") putStringSet(key, value as Set<String>)
                }
            }
        }.apply()
    }
}
