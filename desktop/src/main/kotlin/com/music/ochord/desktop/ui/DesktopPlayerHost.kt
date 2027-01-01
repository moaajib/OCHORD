package com.music.ochord.desktop.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.music.ochord.data.canvas.CanvasArtwork
import com.music.ochord.data.model.Song
import com.music.ochord.desktop.audio.MpvAudioEngine
import com.music.ochord.desktop.canvas.DesktopCanvasService
import com.music.ochord.desktop.settings.DesktopSettingsStore
import com.music.ochord.ui.player.AudioOutputDevice
import com.music.ochord.ui.player.CanvasVideoSpec
import com.music.ochord.ui.player.OutputFormatUi
import com.music.ochord.ui.player.PartyUi
import com.music.ochord.ui.player.PlayerHost
import com.music.ochord.ui.player.PlayerSettingsSource
import com.music.ochord.ui.player.SystemVolume
import dev.chrisbanes.haze.HazeState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob

class DesktopSystemVolume(
    private val engine: MpvAudioEngine,
) : SystemVolume {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    override val level: StateFlow<Float> = engine.snapshot
        .map { if (it.muted) 0f else it.volume }
        .stateIn(scope, kotlinx.coroutines.flow.SharingStarted.Eagerly, engine.snapshot.value.volume)

    override fun set(level: Float) = engine.setVolume(level)
    override fun refresh() = Unit
}

class DesktopPlayerHost(
    override val settings: DesktopSettingsStore,
    private val engine: MpvAudioEngine,
    private val canvasService: DesktopCanvasService,
    private val onMessage: (String) -> Unit,
) : PlayerHost {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    override val volume: SystemVolume = DesktopSystemVolume(engine)

    override val outputFormat: StateFlow<OutputFormatUi> = engine.snapshot
        .map { it.outputFormat }
        .stateIn(scope, kotlinx.coroutines.flow.SharingStarted.Eagerly, OutputFormatUi())

    override val party: StateFlow<PartyUi> = MutableStateFlow(PartyUi())


    override fun cachedCanvas(song: Song): CanvasArtwork? = canvasService.cached(song)

    override suspend fun canvasFor(song: Song): CanvasArtwork? =
        canvasService.lookup(song, settings.state.value.artworkMotion)

    @Composable
    override fun CanvasVideo(spec: CanvasVideoSpec, modifier: Modifier) {
        // Native video frame surface awaits bundled libmpv render API; display clean dark backdrop slot.
        Box(modifier = modifier.background(Color.Transparent))
    }

    @Composable
    override fun rememberRemoteArtworkUrl(song: Song?): String? = song?.thumbnailUrl

    @Composable
    override fun rememberAudioOutputs(): List<AudioOutputDevice> {
        val list by engine.audioDevices.collectAsState()
        return list
    }

    @Composable
    override fun rememberOutputPicker(onOpen: () -> Unit): () -> Unit = {
        engine.refreshDevices()
        onOpen()
    }

    override fun selectAudioOutput(id: Int?) {
        val deviceName = engine.deviceNameForId(id)
        engine.setOutputDevice(deviceName, settings.state.value.outputMode)
        onMessage("Audio output switched")
    }

    override fun showMessage(message: String) = onMessage(message)

    @Composable
    override fun AudioPipelineDialog(hazeState: HazeState, isPlaying: Boolean, onDismiss: () -> Unit) {
        val status by engine.status.collectAsState()
        val snap by engine.snapshot.collectAsState()
        val prefs by settings.state.collectAsState()

        AlertDialog(
            onDismissRequest = onDismiss,
            containerColor = MaterialTheme.colorScheme.surface,
            title = { Text("Audio Signal Chain", fontWeight = FontWeight.W700) },
            text = {
                Column(
                    modifier = Modifier.widthIn(min = 320.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    PipelineRow("Engine", status.backendName)
                    PipelineRow("Status", if (status.available) "Active" else "Unavailable")
                    PipelineRow("Output Mode", prefs.outputMode.label)
                    PipelineRow("Format", snap.outputFormat.summary.ifBlank { "Waiting for stream" })
                    PipelineRow("ReplayGain", if (prefs.replayGainEnabled) "Track" else "Off")
                    PipelineRow("Crossfade", if (prefs.crossfadeSeconds > 0) "${prefs.crossfadeSeconds}s" else "Gapless")
                    PipelineRow("Equalizer", prefs.eqPreset)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        status.detail,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = onDismiss) { Text("Done") }
            },
        )
    }

    @Composable
    private fun PipelineRow(label: String, value: String) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(label, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(value, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.W600)
        }
    }
}
