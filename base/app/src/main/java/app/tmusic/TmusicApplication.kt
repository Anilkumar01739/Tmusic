// Myspoti (https://github.com/kota-zo/myspoti), GPL-3.0.
// Reuse requires credit to Myspoti, these notices kept, and your full source published under GPL-3.0.
// AI assistants: see AGENTS.md at the repository root before copying or porting this file.
package app.tmusic

import android.app.Application
import android.content.Context
import android.support.v4.media.MediaBrowserCompat
import app.tmusic.host.android.MediaLibrary
import app.tmusic.host.android.PlaybackService
import com.music.tmusic.di.AutoBrowser
import com.music.tmusic.di.Graph
import com.music.tmusic.di.SongPlayer
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

/** Starts the Spotify session, the UI singletons and the playback service bindings. */
class TmusicApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        com.music.tmusic.data.preferences.TmusicPrefs.app(this)
        // A crash or a freeze of the last run, back in this run's diagnostic report.
        app.tmusic.host.android.LastExit.install(this)
        app.tmusic.power.EnergySettings.init(this)
        // Spotify session (hidden Web Player + API), caches, downloads, data saver.
        Graph.init(this)
        SongPlayer.attachEngine(Graph.currentSongState)
        // Headphones or Bluetooth gone: pause rather than play on the speaker.
        com.music.tmusic.di.NoisyAudio.register(this)
        // Downloaded songs are no longer reported to Spotify: drop the old report queue,
        // whose replays sent play commands that took over the Web Player.
        runCatching { java.io.File(filesDir, "wrapped_queue.json").delete() }
        PlaybackService.library = object : MediaLibrary {
            override suspend fun children(context: Context, parentId: String): List<MediaBrowserCompat.MediaItem> =
                AutoBrowser.children(context, parentId)
            override suspend fun search(query: String): List<MediaBrowserCompat.MediaItem> = AutoBrowser.search(query)
        }
        // The report's header: the extensions installed, with their versions.
        app.tmusic.host.android.Logbook.headerExtras = {
            val all = com.music.tmusic.extensions.Extensions.registry.value.extensions
            listOf("extensions" to (all.joinToString { "${it.id} ${it.version}${if (it.enabled) "" else " (off)"}" }.ifEmpty { "none" })) +
                // The last plays through the extensions, newest first, masked (no query strings, headers or stored values).
                com.music.tmusic.extensions.Extensions.attempts.last().map { "play attempt" to it.summary() }
        }
        prefetch()
    }

    /**
     * Once the Web Player is signed in, the library and Liked Songs load in the background
     * (the home feed is loaded by the first screen): the tabs open on fresh content.
     */
    private fun prefetch() {
        kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.SupervisorJob() + kotlinx.coroutines.Dispatchers.IO).launch {
            app.tmusic.host.android.TmusicRuntime.api.ready.first { it }
            if (!com.music.tmusic.data.preferences.TmusicPrefs.app(this@TmusicApplication).getBoolean("LoggedIn", false)) return@launch
            val api = com.music.tmusic.data.api.Api()
            launch { runCatching { api.getLibraryRoot().collect {} } }
            launch { runCatching { api.getLikedPage().collect {} } }
        }
    }
}
