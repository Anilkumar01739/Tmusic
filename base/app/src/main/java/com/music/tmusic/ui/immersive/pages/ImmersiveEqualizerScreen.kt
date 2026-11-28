package com.music.tmusic.ui.immersive.pages

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import app.tmusic.engine.R
import com.music.tmusic.data.preferences.EqPreset
import com.music.tmusic.data.preferences.EqualizerPref
import com.music.tmusic.di.EqBands
import com.music.tmusic.ui.immersive.Immersive
import com.music.tmusic.ui.immersive.components.immersiveClickable
import com.music.tmusic.ui.look.ThinSlider
import com.music.tmusic.ui.screens.dbText
import com.music.tmusic.ui.screens.eqPresetLabel
import com.music.tmusic.ui.screens.speedText
import com.music.tmusic.ui.theme.TmusicBrand

/**
 * Settings > Playback > Equalizer. Same bands, presets and preamp as before, drawn as a
 * response curve with vertical faders.
 */
@Composable
fun ImmersiveEqualizerScreen(navController: NavController) {
    val ctx = LocalContext.current
    val pref = EqualizerPref
    ImmersivePage(title = stringResource(R.string.equalizer_title), onBack = { navController.popBackStack() }) {
        immersiveBlock("scope") {
            Text(stringResource(R.string.equalizer_scope), style = Immersive.Caption, textAlign = TextAlign.Start)
        }
        immersiveGroup("eq", footerRes = R.string.equalizer_enable_detail) {
            row { ImmersiveSwitchRow(stringResource(R.string.equalizer_enable), checked = pref.enabled, onChecked = { pref.setEnabled(ctx, it) }) }
        }
        item(key = "board") {
            EqBoard(
                enabled = pref.enabled,
                gains = pref.gains,
                preset = pref.preset,
                onPreset = { pref.setPreset(ctx, it) },
                onGain = { band, db, done ->
                    pref.setGain(ctx, band, db, save = false)
                    if (done) pref.save(ctx)
                },
            )
        }
        immersiveGroup("preamp", footerRes = R.string.equalizer_preamp_detail) {
            row {
                DbRow(stringResource(R.string.equalizer_preamp), pref.preamp, EqBands.PREAMP_MIN_DB, EqBands.PREAMP_MAX_DB, pref.enabled,
                    onChange = { pref.setPreamp(ctx, it, save = false) }, onDone = { pref.save(ctx) })
            }
            row {
                ImmersiveGroupRow(stringResource(R.string.equalizer_reset), enabled = pref.enabled,
                    onClick = { pref.setPreset(ctx, EqPreset.FLAT) })
            }
        }
        immersiveGroup("speed", headerRes = R.string.equalizer_speed, footerRes = R.string.equalizer_speed_detail) {
            row {
                ImmersiveSegmentedControl(
                    options = EqualizerPref.SPEEDS.map(::speedText),
                    selectedIndex = EqualizerPref.SPEEDS.indexOf(pref.speed).coerceAtLeast(0),
                    onSelect = { pref.setSpeed(ctx, EqualizerPref.SPEEDS[it]) },
                    modifier = Modifier.padding(12.dp),
                )
            }
        }
        immersiveGroup("silences") {
            row {
                ImmersiveSwitchRow(stringResource(R.string.equalizer_skip_silence), checked = pref.skipSilence,
                    onChecked = { pref.setSkipSilence(ctx, it) }, detail = stringResource(R.string.equalizer_skip_silence_detail))
            }
        }
    }
}

@Composable
private fun EqBoard(
    enabled: Boolean,
    gains: FloatArray,
    preset: EqPreset,
    onPreset: (EqPreset) -> Unit,
    onGain: (band: Int, db: Float, done: Boolean) -> Unit,
) {
    var active by remember { mutableIntStateOf(-1) }
    Column(
        Modifier
            .padding(horizontal = Immersive.Gutter, vertical = 8.dp)
            .fillMaxWidth()
            .clip(Immersive.Card)
            .background(Immersive.Raised)
            .padding(vertical = 14.dp),
    ) {
        Row(
            Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(horizontal = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            for (p in EqPreset.entries) {
                if (p == EqPreset.CUSTOM && preset != EqPreset.CUSTOM) continue
                val on = preset == p
                Text(
                    stringResource(eqPresetLabel(p)),
                    style = Immersive.Caption.copy(color = if (on) TmusicBrand.Background else if (enabled) Immersive.Text else Immersive.TextTertiary),
                    maxLines = 1,
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(if (on && enabled) Immersive.Accent else Immersive.Page)
                        .immersiveClickable(enabled = enabled, onClick = { onPreset(p) })
                        .padding(horizontal = 12.dp, vertical = 7.dp),
                )
            }
        }
        ResponseCurve(gains, Modifier.padding(horizontal = 16.dp, vertical = 14.dp).fillMaxWidth().height(112.dp))
        Row(
            Modifier.fillMaxWidth().height(196.dp).padding(horizontal = 6.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
        ) {
            for (band in 0 until EqBands.COUNT) {
                BandFader(
                    label = shortBand(band),
                    value = gains[band],
                    enabled = enabled,
                    active = active == band,
                    modifier = Modifier.weight(1f),
                    onChange = { db, done ->
                        active = band
                        onGain(band, db, done)
                        if (done) active = -1
                    },
                )
            }
        }
        Text(
            if (active in gains.indices) stringResource(R.string.equalizer_db, dbText(gains[active])) else stringResource(eqPresetLabel(preset)),
            style = Immersive.Caption.copy(color = Immersive.Accent),
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth().padding(top = 6.dp),
        )
    }
}

@Composable
private fun ResponseCurve(gains: FloatArray, modifier: Modifier) {
    val line = Immersive.Accent
    val glow = TmusicBrand.PrimaryLight
    val grid = Immersive.Separator
    Canvas(modifier) {
        val w = size.width
        val h = size.height
        val n = gains.size.coerceAtLeast(2)
        fun x(i: Int) = w * i / (n - 1).toFloat()
        fun y(db: Float) = h * (1f - (db - EqBands.MIN_DB) / (EqBands.MAX_DB - EqBands.MIN_DB))
        val zero = y(0f)
        drawLine(grid, Offset(0f, zero), Offset(w, zero), strokeWidth = 1.dp.toPx())
        val path = Path()
        path.moveTo(x(0), y(gains[0]))
        for (i in 1 until n) {
            val x0 = x(i - 1)
            val x1 = x(i)
            val mid = (x0 + x1) / 2f
            path.cubicTo(mid, y(gains[i - 1]), mid, y(gains[i]), x1, y(gains[i]))
        }
        val fill = Path().apply {
            addPath(path)
            lineTo(w, zero)
            lineTo(0f, zero)
            close()
        }
        drawPath(fill, Brush.verticalGradient(listOf(line.copy(alpha = 0.28f), Color.Transparent), startY = 0f, endY = h))
        drawPath(path, glow.copy(alpha = 0.45f), style = Stroke(width = 7.dp.toPx(), cap = StrokeCap.Round))
        drawPath(path, line, style = Stroke(width = 2.5.dp.toPx(), cap = StrokeCap.Round))
    }
}

@Composable
private fun BandFader(
    label: String,
    value: Float,
    enabled: Boolean,
    active: Boolean,
    modifier: Modifier,
    onChange: (db: Float, done: Boolean) -> Unit,
) {
    val fraction = ((value - EqBands.MIN_DB) / (EqBands.MAX_DB - EqBands.MIN_DB)).coerceIn(0f, 1f)
    val ink = if (!enabled) Immersive.TextTertiary else if (active) Immersive.Accent else Immersive.Text
    Column(modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            Modifier
                .weight(1f)
                .fillMaxWidth()
                .pointerInput(enabled) {
                    if (!enabled) return@pointerInput
                    detectTapGestures { pos ->
                        val f = 1f - (pos.y / size.height).coerceIn(0f, 1f)
                        onChange(quantize(EqBands.MIN_DB + f * (EqBands.MAX_DB - EqBands.MIN_DB)), true)
                    }
                }
                .pointerInput(enabled) {
                    if (!enabled) return@pointerInput
                    var last = value
                    detectDragGestures(
                        onDragEnd = { onChange(last, true) },
                        onDragCancel = { onChange(last, true) },
                    ) { change, _ ->
                        val f = 1f - (change.position.y / size.height).coerceIn(0f, 1f)
                        last = quantize(EqBands.MIN_DB + f * (EqBands.MAX_DB - EqBands.MIN_DB))
                        onChange(last, false)
                    }
                },
            contentAlignment = Alignment.Center,
        ) {
            Canvas(Modifier.fillMaxSize().padding(vertical = 4.dp)) {
                val trackTop = 6.dp.toPx()
                val trackBottom = size.height - 6.dp.toPx()
                val span = trackBottom - trackTop
                val y = trackBottom - fraction * span
                val zero = trackBottom - 0.5f * span
                val x = size.width / 2f
                drawLine(Immersive.Separator, Offset(x, trackTop), Offset(x, trackBottom), strokeWidth = 3.dp.toPx(), cap = StrokeCap.Round)
                drawLine(ink, Offset(x, minOf(y, zero)), Offset(x, maxOf(y, zero)), strokeWidth = 3.dp.toPx(), cap = StrokeCap.Round)
                drawCircle(if (enabled) TmusicBrand.PrimaryLight else Immersive.TextTertiary, radius = 7.dp.toPx(), center = Offset(x, y))
            }
        }
        Text(label, style = Immersive.Caption.copy(fontSize = 10.sp, color = ink), maxLines = 1, overflow = TextOverflow.Clip)
    }
}

private fun quantize(db: Float) = (Math.round(db * 2) / 2f).coerceIn(EqBands.MIN_DB, EqBands.MAX_DB)

private fun shortBand(band: Int): String {
    val hz = EqBands.FREQUENCIES[band]
    return if (hz >= 1000f) "${(hz / 1000f).toInt()}k" else hz.toInt().toString()
}

/** One band (or the preamp): its name, the look's thin slider in 0.5 dB steps, its gain. */
@Composable
private fun DbRow(label: String, value: Float, min: Float, max: Float, enabled: Boolean, onChange: (Float) -> Unit, onDone: () -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).padding(horizontal = 16.dp)) {
        Text(label, style = Immersive.Body.copy(color = if (enabled) Immersive.Text else Immersive.TextTertiary), modifier = Modifier.width(72.dp))
        ThinSlider(
            value = (value - min) / (max - min),
            onValueChange = { if (enabled) onChange(Math.round((min + it * (max - min)) * 2) / 2f) },
            onValueChangeFinished = onDone,
            modifier = Modifier.weight(1f),
            activeColor = if (enabled) Immersive.Accent else Immersive.TextTertiary,
        )
        Spacer(Modifier.width(10.dp))
        Text(stringResource(R.string.equalizer_db, dbText(value)), style = Immersive.Caption, modifier = Modifier.width(56.dp), textAlign = TextAlign.End)
    }
}
