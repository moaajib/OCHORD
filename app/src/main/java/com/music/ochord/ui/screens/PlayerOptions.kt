package com.music.ochord.ui.screens

import android.content.Context
import android.view.WindowManager
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.window.DialogWindowProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import com.music.ochord.data.model.Song
import com.music.ochord.data.settings.AppSettings
import com.music.ochord.playback.EqLayout
import com.music.ochord.ui.player.PlayerDesign
import kotlinx.coroutines.*

@Composable
internal fun localMotion(song: Song): com.music.ochord.data.canvas.CanvasArtwork? {
    val enabled by AppSettings.animatedCanvas.collectAsStateWithLifecycle()
    if (!enabled) return null
    val motion = com.music.ochord.data.canvas.OfflineMotion
    val revision by motion.revision.collectAsStateWithLifecycle()
    val spotifyDisabled by AppSettings.disableSpotifyCanvas.collectAsStateWithLifecycle()
    return remember(song.videoId, revision, spotifyDisabled) { motion.lookup(song.videoId) }
}

@Composable internal fun playerDesign(): PlayerDesign {
    val enabled = ArtPreferences.enabled(ArtOption.Tablet)
    val activity = generateSequence(LocalContext.current) { (it as? android.content.ContextWrapper)?.baseContext }.filterIsInstance<android.app.Activity>().firstOrNull()
    val prefs = LocalContext.current.getSharedPreferences("tablet_player", Context.MODE_PRIVATE)
    val hinge by produceState<Pair<Int,Int>?>(null, activity, enabled) {
        value = null
        if (activity != null && enabled) {
            androidx.window.layout.WindowInfoTracker.getOrCreate(activity).windowLayoutInfo(activity).collect { info ->
                value = info.displayFeatures.filterIsInstance<androidx.window.layout.FoldingFeature>()
                    .firstOrNull { it.isSeparating && it.orientation == androidx.window.layout.FoldingFeature.Orientation.VERTICAL }
                    ?.bounds?.let { it.centerX() to it.width() }
            }
        }
    }
    val translate by AppSettings.autoTranslateLyrics.collectAsStateWithLifecycle()
    val pronounce by AppSettings.autoRomanizeLyrics.collectAsStateWithLifecycle()
    val orbit by com.music.ochord.playback.audio.OrbitAudio.settings.collectAsStateWithLifecycle()
    val headset by com.music.ochord.playback.audio.OrbitAudio.headphones.collectAsStateWithLifecycle()
    val stereo by com.music.ochord.playback.audio.OrbitAudio.stereo.collectAsStateWithLifecycle()
    val exclusive by com.music.ochord.playback.audio.bitperfect.BitPerfectOutput.ready.collectAsStateWithLifecycle()
    val options = androidx.compose.runtime.remember { mutableStateOf(false) }
    if (options.value) IntelligencePanel { options.value = false }
    return PlayerDesign(
        orbitActive = stereo && orbit.allowed(headset,exclusive),
        adjustableSplit = enabled,
        captions = { lyricCaptions(it) },
        translation = com.music.ochord.ui.player.LyricTranslation(
            onOptions = { options.value = true },
            enabled = translate, setEnabled = AppSettings::setAutoTranslateLyrics,
            pronounce = pronounce, setPronounce = AppSettings::setAutoRomanizeLyrics,
        ),
        hinge = hinge,
    )
}


// A removed per-device profile may still have left its temporary bands active.
internal fun restoreManualEqualizer(context: Context) {
    val legacy = context.getSharedPreferences("ochord_art_styles", Context.MODE_PRIVATE)
    val base = legacy.getString("eqBase", null) ?: return
    manualBands(base)?.let(AppSettings::setEqualizerBands)
    legacy.edit().remove("eqBase").apply()
}

internal fun manualBands(raw: String): List<Float>? {
    val fields = raw.split(',')
    if (fields.size != EqLayout.MANUAL_COUNT) return null
    return fields.map { it.toFloatOrNull()?.takeIf(Float::isFinite) ?: return null }
}