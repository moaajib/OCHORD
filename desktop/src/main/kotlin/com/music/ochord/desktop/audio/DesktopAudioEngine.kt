package com.music.ochord.desktop.audio

import com.music.ochord.data.model.Song
import com.music.ochord.desktop.settings.OutputMode
import com.music.ochord.ui.player.AudioOutputDevice
import com.music.ochord.ui.player.OutputFormatUi
import kotlinx.coroutines.flow.StateFlow

data class AudioEngineStatus(
    val available: Boolean,
    val backendName: String,
    val detail: String,
    val dllPath: String? = null,
)

data class PlaybackSnapshot(
    val queue: List<Song> = emptyList(),
    val queueIndex: Int = -1,
    val isPlaying: Boolean = false,
    val isLoading: Boolean = false,
    val ended: Boolean = false,
    val positionMs: Long = 0L,
    val durationMs: Long = 0L,
    val volume: Float = 0.85f,
    val muted: Boolean = false,
    val shuffle: Boolean = false,
    val repeatMode: Int = 0, // 0=OFF, 1=ONE, 2=ALL
    val error: String? = null,
    val outputFormat: OutputFormatUi = OutputFormatUi(),
) {
    val currentSong: Song? get() = queue.getOrNull(queueIndex)
    val hasPrevious: Boolean get() = queueIndex > 0 || repeatMode == 2 && queue.isNotEmpty()
    val hasNext: Boolean get() = queueIndex in 0 until queue.lastIndex || repeatMode == 2 && queue.isNotEmpty()
}

interface DesktopAudioEngine {
    val status: StateFlow<AudioEngineStatus>
    val snapshot: StateFlow<PlaybackSnapshot>
    val audioDevices: StateFlow<List<AudioOutputDevice>>

    fun playQueue(songs: List<Song>, startIndex: Int, startPositionMs: Long = 0L, autoPlay: Boolean = true)
    fun appendToQueue(song: Song, playNext: Boolean = false)
    fun removeFromQueue(index: Int)
    fun moveInQueue(from: Int, to: Int)
    fun clearQueue()
    fun jumpTo(index: Int, startPositionMs: Long = 0L)

    fun playPause()
    fun play()
    fun pause()
    fun stop()
    fun next()
    fun previous()
    fun seekTo(positionMs: Long)
    fun seekFraction(fraction: Float)
    fun setVolume(volume: Float)
    fun toggleMute()
    fun setShuffle(enabled: Boolean)
    fun setRepeatMode(mode: Int)

    fun setOutputDevice(deviceId: String, mode: OutputMode)
    fun setCrossfadeSeconds(seconds: Int)
    fun setEqualizer(bandsDb: List<Float>, enabled: Boolean)
    fun setReplayGain(enabled: Boolean)
    fun refreshDevices()
    fun shutdown()
}
