package com.music.tmusic.ui.components

import com.music.tmusic.ui.theme.tone
import com.music.tmusic.ui.theme.AppText
import com.music.tmusic.ui.theme.AppMuted
import com.music.tmusic.ui.theme.AppAccent

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.height
import androidx.compose.ui.draw.clip
import com.music.tmusic.ui.immersive.Immersive
import com.music.tmusic.ui.immersive.pages.ImmersiveChoiceRow
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.tmusic.engine.R
import com.music.tmusic.data.preferences.DownloadQuality
import com.music.tmusic.data.preferences.StreamingQuality
import com.music.tmusic.data.preferences.getDownloadQuality
import com.music.tmusic.data.preferences.getStreamingQuality
import com.music.tmusic.data.preferences.setDownloadQuality
import com.music.tmusic.data.preferences.setStreamingQuality

/** The streaming levels of the Web Player, one choice; saved and applied at once. */
@Composable
fun StreamingQualityPicker(modifier: Modifier = Modifier, cellular: Boolean = false, title: Int = R.string.quality_streaming_title) {
    val ctx = LocalContext.current
    var current by remember(cellular) { mutableStateOf(getStreamingQuality(ctx, cellular)) }
    QualityGroup(
        title = stringResource(title),
        detail = stringResource(R.string.quality_streaming_detail),
        options = listOf(
            Option(StreamingQuality.AUTO, R.string.quality_streaming_auto, R.string.quality_streaming_auto_detail),
            Option(StreamingQuality.LOW, R.string.quality_streaming_low, R.string.quality_streaming_low_detail),
            Option(StreamingQuality.NORMAL, R.string.quality_streaming_normal, R.string.quality_streaming_normal_detail),
            Option(StreamingQuality.HIGH, R.string.quality_streaming_high, R.string.quality_streaming_high_detail),
        ),
        selected = current,
        onSelect = { current = it; setStreamingQuality(ctx, it, cellular) },
        modifier = modifier,
    )
}

/** Downloads: off, FLAC CD quality or FLAC hi-res; saved at once. */
@Composable
fun DownloadQualityPicker(modifier: Modifier = Modifier) {
    val ctx = LocalContext.current
    var current by remember { mutableStateOf(getDownloadQuality(ctx)) }
    QualityGroup(
        title = stringResource(R.string.quality_download_title),
        detail = stringResource(R.string.quality_download_detail),
        options = listOf(
            Option(DownloadQuality.OFF, R.string.quality_download_off, R.string.quality_download_off_detail),
            Option(DownloadQuality.SMALL, R.string.quality_download_small, R.string.quality_download_small_detail),
            Option(DownloadQuality.CD, R.string.quality_download_cd, R.string.quality_download_cd_detail),
            Option(DownloadQuality.HI_RES, R.string.quality_download_hires, R.string.quality_download_hires_detail),
            Option(DownloadQuality.ASK, R.string.quality_download_ask, R.string.quality_download_ask_detail),
        ),
        selected = current,
        onSelect = { current = it; setDownloadQuality(ctx, it) },
        modifier = modifier,
    )
}

private class Option<T>(val value: T, val label: Int, val detail: Int)

@Composable
private fun <T> QualityGroup(
    title: String, detail: String, options: List<Option<T>>, selected: T,
    onSelect: (T) -> Unit, modifier: Modifier = Modifier,
) {
    // Immersive: the same choices as its Settings pages, a grouped list with a check.
    if (com.music.tmusic.ui.navigation.isImmersive()) {
        Column(modifier.fillMaxWidth().padding(horizontal = 20.dp).selectableGroup()) {
            Text(title, style = Immersive.Headline, modifier = Modifier.padding(top = 4.dp))
            Text(detail, style = Immersive.Caption.copy(color = Color.White.copy(alpha = 0.72f)), modifier = Modifier.padding(top = 2.dp, bottom = 10.dp))
            Column(Modifier.fillMaxWidth().clip(Immersive.Card).background(Immersive.Raised.copy(alpha = 0.92f))) {
                options.forEachIndexed { i, o ->
                    ImmersiveChoiceRow(stringResource(o.label), selected = o.value == selected, detail = stringResource(o.detail), onClick = { onSelect(o.value) })
                    if (i < options.lastIndex) Box(Modifier.padding(start = 16.dp).fillMaxWidth().height(0.5.dp).background(Immersive.Separator))
                }
            }
        }
        return
    }
    Column(modifier.fillMaxWidth().selectableGroup()) {
        Text(title, color = AppText, fontSize = 17.sp, fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 4.dp))
        Text(detail, color = AppMuted, fontSize = 13.sp,
            modifier = Modifier.padding(start = 20.dp, end = 20.dp, bottom = 4.dp))
        for (o in options) {
            val on = o.value == selected
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp)
                    .selectable(selected = on, role = Role.RadioButton, onClick = { onSelect(o.value) })
                    .padding(horizontal = 8.dp, vertical = 4.dp),
            ) {
                RadioButton(selected = on, onClick = null, modifier = Modifier.padding(horizontal = 8.dp),
                    colors = RadioButtonDefaults.colors(selectedColor = AppAccent, unselectedColor = AppMuted))
                Column(Modifier.weight(1f).padding(end = 12.dp)) {
                    Text(stringResource(o.label), color = if (on) AppAccent else AppText, fontSize = 16.sp)
                    Text(stringResource(o.detail), color = AppMuted, fontSize = 12.sp)
                }
            }
        }
    }
}

/**
 * "Ask each time": a download asks its quality first, once for a whole list. The
 * question is drawn by [DownloadAskHost], at the root, so it outlives the menu that
 * started the download.
 */
object DownloadAsk {
    internal var pending by mutableStateOf<((DownloadQuality) -> Unit)?>(null)
    /** No download extension is installed: the pointer to the Extensions store is shown instead of a download that cannot run. */
    internal var needSource by mutableStateOf(false)
    /** Route the pointer's button asks the app to open (taken by [com.music.tmusic.App]). */
    val openRoute = kotlinx.coroutines.flow.MutableSharedFlow<String>(extraBufferCapacity = 1)

    /** Runs [start] now with the Settings quality (null), or after the user picked one. */
    fun start(context: android.content.Context, start: (DownloadQuality?) -> Unit) {
        if (com.music.tmusic.data.preferences.isDownloadsEnabled(context) && !com.music.tmusic.extensions.Extensions.hasDownloadSource()) {
            needSource = true
            return
        }
        if (getDownloadQuality(context) == DownloadQuality.ASK) pending = { start(it) } else start(null)
    }
}

@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
fun DownloadAskHost() {
    // A download extension was installed meanwhile: the pointer to the store has done its job.
    val hasSource = com.music.tmusic.extensions.Extensions.hasDownloadSource()
    LaunchedEffect(hasSource) { if (hasSource) DownloadAsk.needSource = false }
    if (DownloadAsk.needSource) NeedSourceDialog()
    val action = DownloadAsk.pending ?: return
    val choices = listOf(
        Option(DownloadQuality.SMALL, R.string.quality_download_small, R.string.quality_download_small_detail),
        Option(DownloadQuality.CD, R.string.quality_download_cd, R.string.quality_download_cd_detail),
        Option(DownloadQuality.HI_RES, R.string.quality_download_hires, R.string.quality_download_hires_detail),
    )
    CoverTintSheet(onDismiss = { DownloadAsk.pending = null }) {
        com.music.tmusic.ui.immersive.sheets.ImmersiveSheetTitle(stringResource(R.string.quality_download_title))
        for (o in choices) {
            com.music.tmusic.ui.immersive.sheets.ImmersiveSheetOption(
                label = stringResource(o.label),
                detail = stringResource(o.detail),
                selected = false,
                onClick = {
                    DownloadAsk.pending = null
                    action(o.value)
                },
            )
        }
        androidx.compose.foundation.layout.Spacer(
            Modifier.padding(bottom = 8.dp).navigationBarsPadding(),
        )
    }
}

/**
 * The download sheets: the playing cover's wash, the same tint [ImmersiveSheet] gives a song
 * sheet and the player takes from [CurrentSongState.coverUri]. No song: the plain glass sheet.
 */
@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class, com.bumptech.glide.integration.compose.ExperimentalGlideComposeApi::class)
@Composable
private fun CoverTintSheet(onDismiss: () -> Unit, content: @Composable androidx.compose.foundation.layout.ColumnScope.() -> Unit) {
    val raw = com.music.tmusic.di.Graph.currentSongState.coverUri.value
    val cover = raw.takeIf { it.isNotBlank() }?.let { app.tmusic.host.android.Covers.large(it) }
    if (cover == null) {
        com.music.tmusic.ui.immersive.sheets.ImmersiveGlassSheet(
            onDismiss = onDismiss,
            sheetState = androidx.compose.material3.rememberModalBottomSheetState(skipPartiallyExpanded = true),
            content = content,
        )
    } else {
        com.music.tmusic.ui.immersive.sheets.ImmersiveSheet(onDismiss = onDismiss, imageUrl = cover, content = content)
    }
}

/** Downloads come from extensions: say so where the tap happened, and lead to the store. */
@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
private fun NeedSourceDialog() {
    val close = { DownloadAsk.needSource = false }
    CoverTintSheet(onDismiss = close) {
        com.music.tmusic.ui.immersive.sheets.ImmersiveSheetTitle(stringResource(R.string.downloads_need_source_title))
        com.music.tmusic.ui.immersive.sheets.ImmersiveSheetNote(stringResource(R.string.downloads_need_source_detail))
        com.music.tmusic.ui.immersive.sheets.ImmersiveSheetButton(
            text = stringResource(R.string.setup_ext_browse),
            modifier = Modifier.padding(bottom = 8.dp),
            onClick = {
                close()
                DownloadAsk.openRoute.tryEmit(com.music.tmusic.ui.navigation.Routes.Extensions.route)
            },
        )
        com.music.tmusic.ui.immersive.sheets.ImmersiveSheetOption(
            label = stringResource(R.string.add_to_playlist_button_cancel),
            selected = false,
            onClick = close,
        )
        androidx.compose.foundation.layout.Spacer(Modifier.navigationBarsPadding())
    }
}
