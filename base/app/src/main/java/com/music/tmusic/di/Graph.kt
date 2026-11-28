package com.music.tmusic.di

import android.app.Application
import app.tmusic.host.android.TmusicRuntime
import com.music.tmusic.data.api.Api
import com.music.tmusic.ui.repository.AppRepository

/** Manual replacement for Spotui's Hilt graph: app-wide singletons. */
object Graph {
    lateinit var app: Application
        private set

    fun init(application: Application) {
        app = application
        com.music.tmusic.data.preferences.LookPref.applyTmusicDefaults(application)
        com.music.tmusic.data.preferences.TmusicFeatures.applyDefaults(application)
        // The data saver first: on a metered network with it on, nothing may go out, not even the page.
        com.music.tmusic.data.DataSaver.init(application)
        // The Spotify session: hidden Web Player + API (operation hashes refresh themselves).
        TmusicRuntime.start(application, loadPage = !com.music.tmusic.data.DataSaver.active)
        // The streaming quality the user chose, set on the player at every page load.
        com.music.tmusic.data.preferences.applyStreamingQuality(application)
        // The crossfade length (0 = off), in the player from the first song on.
        com.music.tmusic.data.preferences.applyCrossfade(com.music.tmusic.data.preferences.getCrossfadeSeconds(application))
        com.music.tmusic.data.local.ListenHistory.init(application)
        // Downloaded songs (private storage), and the downloads left unfinished last time.
        // Supporter thank-yous (accent colour) before any screen draws.
        com.music.tmusic.data.api.SupportReminder.init(application)
        com.music.tmusic.data.offline.OfflineStore.init(application)
        com.music.tmusic.data.offline.OfflineCollections.init(application)
        SongPlayer.startLibraryOutbox(application)
        com.music.tmusic.data.offline.OfflineCollections.refreshAll(application)
        com.music.tmusic.data.local.LocalPlaylists.init(application)
        com.music.tmusic.data.local.LibraryOrder.init(application)
        runCatching { com.music.tmusic.data.DataSaverGlide.install(application) }
        com.music.tmusic.data.offline.OfflineDownloader.resumePending()
        // Episodes have their own queue and their own file: resumed the same way.
        com.music.tmusic.data.offline.PodcastDownloader.resumePending()
        // Installed extensions: each enabled one loads in its own sandbox, off the main thread.
        com.music.tmusic.extensions.Extensions.init(application)
    }

    val api: Api by lazy { Api(app) }
    val repository: AppRepository by lazy { AppRepository(api) }
    val currentSongState: CurrentSongState by lazy { CurrentSongState() }
}
