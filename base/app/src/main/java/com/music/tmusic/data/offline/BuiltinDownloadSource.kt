package com.music.tmusic.data.offline

import app.tmusic.extensions.DownloadFile
import app.tmusic.extensions.TrackInfo
import com.music.tmusic.video.MusicVideoController
import com.music.tmusic.video.YouTubeSource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runInterruptible
import org.schabi.newpipe.extractor.MediaFormat
import org.schabi.newpipe.extractor.stream.StreamInfo

/**
 * Tmusic built-in song downloads: match the track on YouTube Music (same pipeline as music videos),
 * without installing a download-source extension.
 */
object BuiltinDownloadSource {
    const val PROVIDER_ID = "app.tmusic.builtin-download"
    private const val PROVIDER_NAME = "Tmusic"

    /** When true, [com.music.tmusic.extensions.Extensions.hasDownloadSource] and [downloadFiles] use this. */
    const val enabled = true

    suspend fun downloadFiles(track: TrackInfo): Triple<String, String, List<DownloadFile>>? {
        val hit = runInterruptible(Dispatchers.IO) {
            YouTubeSource.findSong(track.title, track.artist, track.durationMs)
                ?: YouTubeSource.findAudio(track.title, track.artist, track.durationMs)
        } ?: return null
        val (streamUrl, format, headers) = runInterruptible(Dispatchers.IO) {
            resolveStream(hit.url)
        } ?: return null
        return Triple(
            PROVIDER_ID,
            PROVIDER_NAME,
            listOf(
                DownloadFile(
                    url = streamUrl,
                    manifest = null,
                    headers = headers,
                    format = format,
                    bitDepth = null,
                    sampleRate = null,
                    sizeHint = null,
                    provider = "YouTube Music",
                    isrcMatched = false,
                ),
            ),
        )
    }

    private fun resolveStream(pageUrl: String): Triple<String, String, Map<String, String>>? {
        val info = loadInfo(pageUrl) ?: return null
        val audio = info.audioStreams
            .filter { it.format == MediaFormat.WEBMA_OPUS || it.format == MediaFormat.M4A }
            .sortedWith(
                compareBy(
                    { if (it.format == MediaFormat.M4A) 0 else 1 },
                    { if (it.averageBitrate > 0) it.averageBitrate else Int.MAX_VALUE },
                ),
            )
            .firstOrNull() ?: return null
        val format = when (audio.format) {
            MediaFormat.M4A -> "m4a"
            MediaFormat.WEBMA_OPUS -> "webm"
            else -> "mp3"
        }
        val headers = MusicVideoController.streamHeaders(audio.content)
        return Triple(audio.content, format, headers)
    }

    private fun loadInfo(pageUrl: String): StreamInfo? = try {
        YouTubeSource.info(pageUrl)
    } catch (_: Throwable) {
        runCatching { YouTubeSource.info(pageUrl, fresh = true) }.getOrNull()
    }
}
