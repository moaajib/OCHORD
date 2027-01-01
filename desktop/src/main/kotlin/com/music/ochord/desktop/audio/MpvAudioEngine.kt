package com.music.ochord.desktop.audio

import com.music.ochord.data.innertube.InnerTubeXResolver
import com.music.ochord.data.innertube.StreamResolver
import com.music.ochord.data.model.Song
import com.music.ochord.desktop.library.LocalLibraryIndex
import com.music.ochord.desktop.library.parseDurationTextMs
import com.music.ochord.desktop.settings.DesktopSettingsStore
import com.music.ochord.desktop.settings.OutputMode
import com.music.ochord.ui.player.AudioOutputDevice
import com.music.ochord.ui.player.AudioOutputKind
import com.music.ochord.ui.player.OutputFormatUi
import com.sun.jna.Library
import com.sun.jna.Native
import com.sun.jna.Pointer
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import java.io.File
import java.util.Properties
import kotlin.math.max
import kotlin.random.Random

/** Minimal C ABI binding for libmpv-2 (https://mpv.io/manual/master/#embedding-into-other-programs-libmpv). */
private interface LibMpv : Library {
    fun mpv_create(): Pointer?
    fun mpv_initialize(handle: Pointer): Int
    fun mpv_terminate_destroy(handle: Pointer)
    fun mpv_set_option_string(handle: Pointer, name: String, data: String): Int
    fun mpv_set_property_string(handle: Pointer, name: String, data: String): Int
    fun mpv_get_property_string(handle: Pointer, name: String): Pointer?
    fun mpv_command(handle: Pointer, args: Array<String?>): Int
    fun mpv_free(data: Pointer)
}

/**
 * Pure-Kotlin 10-band ISO graphic EQ filter builder for mpv's ffmpeg `lavfi` chain.
 * Adds automatic negative headroom equal to the highest boost so positive gains
 * never clip the output stage.
 */
object MpvEqFilter {
    val BAND_FREQUENCIES_HZ = intArrayOf(31, 62, 125, 250, 500, 1000, 2000, 4000, 8000, 16000)

    fun build(bandsDb: List<Float>, enabled: Boolean): String {
        if (!enabled || bandsDb.all { kotlin.math.abs(it) < 0.05f }) return ""
        val clamped = BAND_FREQUENCIES_HZ.indices.map { i -> bandsDb.getOrElse(i) { 0f }.coerceIn(-12f, 12f) }
        val maxBoost = clamped.maxOfOrNull { max(0f, it) } ?: 0f
        val parts = ArrayList<String>(clamped.size + 1)
        if (maxBoost > 0.05f) {
            parts += "volume=${"%.2f".format(java.util.Locale.US, -maxBoost)}dB"
        }
        BAND_FREQUENCIES_HZ.forEachIndexed { i, hz ->
            val gain = clamped[i]
            if (kotlin.math.abs(gain) >= 0.05f) {
                parts += "equalizer=f=$hz:t=q:w=1.41:g=${"%.2f".format(java.util.Locale.US, gain)}"
            }
        }
        return if (parts.isEmpty()) "" else "lavfi=[${parts.joinToString(",")}]"
    }
}

/**
 * Native Windows audio engine backed by `libmpv-2.dll` (WASAPI Shared/Exclusive,
 * gapless playback, ReplayGain, 10-band EQ, soft crossfade). If `libmpv-2.dll` is
 * not installed alongside the app or on PATH, [status] truthfully reports it
 * unavailable instead of faking playback.
 */
class MpvAudioEngine(
    private val localLibrary: LocalLibraryIndex,
    private val settings: DesktopSettingsStore,
) : DesktopAudioEngine {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val json = Json { ignoreUnknownKeys = true }

    private var mpv: LibMpv? = null
    private var handle: Pointer? = null
    private var loadedDllPath: String? = null
    private var pollJob: Job? = null
    private var loadJob: Job? = null

    private var crossfadeSeconds: Int = settings.state.value.crossfadeSeconds
    private var outputMode: OutputMode = settings.state.value.outputMode
    private var outputDeviceId: String = settings.state.value.audioDeviceId
    private var eqBandsDb: List<Float> = settings.state.value.eqBandsDb
    private var eqEnabled: Boolean = settings.state.value.eqPreset != "Off"
    private var replayGainEnabled: Boolean = settings.state.value.replayGainEnabled
    private var lastLoadedIndex: Int = -1
    private var lastEofTriggered: Boolean = false
    private var pendingSeekMs: Long = 0L

    private val _status = MutableStateFlow(
        AudioEngineStatus(
            available = false,
            backendName = "libmpv + WASAPI",
            detail = "Initializing audio engine…",
        ),
    )
    override val status: StateFlow<AudioEngineStatus> = _status.asStateFlow()

    private val _snapshot = MutableStateFlow(
        PlaybackSnapshot(
            volume = settings.state.value.volume,
            shuffle = settings.state.value.shuffleEnabled,
            repeatMode = settings.state.value.repeatMode,
        ),
    )
    override val snapshot: StateFlow<PlaybackSnapshot> = _snapshot.asStateFlow()

    private val _audioDevices = MutableStateFlow(
        listOf(AudioOutputDevice(id = 0, name = "Windows Default Output", kind = AudioOutputKind.OTHER, isActive = true)),
    )
    override val audioDevices: StateFlow<List<AudioOutputDevice>> = _audioDevices.asStateFlow()
    private val deviceIdMap = mutableMapOf(0 to "auto")

    init {
        initInnerTubeX()
        initMpv()
    }

    private fun initInnerTubeX() {
        runCatching {
            val dataDir = DesktopSettingsStore.localAppDataDir()
            val propsFile = File(dataDir, "innertubex.properties")
            val props = Properties().apply {
                if (propsFile.isFile) propsFile.inputStream().use(::load)
            }
            val store = object : InnerTubeXResolver.ConfigStore {
                override fun getString(key: String): String? = props.getProperty(key)
                override fun getLong(key: String): Long? = props.getProperty(key)?.toLongOrNull()
                override fun putString(key: String, value: String) {
                    props.setProperty(key, value)
                    propsFile.outputStream().use { props.store(it, "OCHORD Desktop") }
                }

                override fun putLong(key: String, value: Long) = putString(key, value.toString())
            }
            InnerTubeXResolver.init(dataDir, store, poTokenProvider = null)
        }
    }

    private fun candidateDlls(): List<File> {
        val list = ArrayList<File>()
        System.getProperty("ochord.libmpv.path")?.takeIf { it.isNotBlank() }?.let { list += File(it) }
        val appDir = File(System.getProperty("compose.application.resources.dir", ".")).parentFile ?: File(".")
        list += File(appDir, "native/win-x64/libmpv-2.dll")
        list += File(appDir, "libmpv-2.dll")
        list += File("desktop/native/win-x64/libmpv-2.dll")
        list += File("native/win-x64/libmpv-2.dll")
        return list.distinct()
    }

    private fun initMpv() {
        val explicit = candidateDlls().firstOrNull { it.isFile }
        val loaded = runCatching {
            if (explicit != null) {
                loadedDllPath = explicit.absolutePath
                Native.load(explicit.absolutePath, LibMpv::class.java)
            } else {
                listOf("libmpv-2", "mpv-2", "libmpv").firstNotNullOf { name ->
                    runCatching {
                        Native.load(name, LibMpv::class.java).also { loadedDllPath = "$name (PATH)" }
                    }.getOrNull()
                }
            }
        }.getOrNull()

        if (loaded == null) {
            _status.value = AudioEngineStatus(
                available = false,
                backendName = "libmpv + WASAPI",
                detail = "libmpv-2.dll not found. Place it in desktop/native/win-x64/ or run desktop/tools/fetch-libmpv.ps1.",
            )
            return
        }

        val ctx = loaded.mpv_create()
        if (ctx == null) {
            _status.value = AudioEngineStatus(
                available = false,
                backendName = "libmpv + WASAPI",
                detail = "mpv_create() returned null.",
                dllPath = loadedDllPath,
            )
            return
        }

        loaded.mpv_set_option_string(ctx, "vo", "null")
        loaded.mpv_set_option_string(ctx, "vid", "no")
        loaded.mpv_set_option_string(ctx, "audio-display", "no")
        loaded.mpv_set_option_string(ctx, "gapless-audio", "yes")
        loaded.mpv_set_option_string(ctx, "keep-open", "no")
        loaded.mpv_set_option_string(ctx, "ao", "wasapi")
        loaded.mpv_set_option_string(ctx, "audio-exclusive", if (outputMode == OutputMode.EXCLUSIVE) "yes" else "no")
        loaded.mpv_set_option_string(ctx, "replaygain", if (replayGainEnabled) "track" else "no")
        loaded.mpv_set_option_string(ctx, "volume", ((_snapshot.value.volume * 100f).coerceIn(0f, 100f)).toInt().toString())
        val rc = loaded.mpv_initialize(ctx)
        if (rc < 0) {
            loaded.mpv_terminate_destroy(ctx)
            _status.value = AudioEngineStatus(
                available = false,
                backendName = "libmpv + WASAPI",
                detail = "mpv_initialize() failed with code $rc.",
                dllPath = loadedDllPath,
            )
            return
        }

        mpv = loaded
        handle = ctx
        _status.value = AudioEngineStatus(
            available = true,
            backendName = "libmpv + WASAPI",
            detail = "Ready (${loadedDllPath ?: "libmpv"})",
            dllPath = loadedDllPath,
        )
        applyEq()
        applyDevice()
        refreshDevices()
        startPolling()
    }

    private fun startPolling() {
        pollJob?.cancel()
        pollJob = scope.launch {
            while (isActive) {
                delay(250)
                val lib = mpv ?: break
                val ctx = handle ?: break
                val posSec = getProp(lib, ctx, "time-pos")?.toDoubleOrNull()
                val durSec = getProp(lib, ctx, "duration")?.toDoubleOrNull()
                val paused = getProp(lib, ctx, "pause") == "yes"
                val eof = getProp(lib, ctx, "eof-reached") == "yes"
                val fmt = getProp(lib, ctx, "audio-params/format").orEmpty()
                val sr = getProp(lib, ctx, "audio-params/samplerate")?.toIntOrNull()
                val summary = buildFormatSummary(fmt, sr)
                val current = _snapshot.value
                val newPos = posSec?.let { (it * 1000.0).toLong().coerceAtLeast(0L) } ?: current.positionMs
                val newDur = durSec?.let { (it * 1000.0).toLong().coerceAtLeast(0L) } ?: current.durationMs
                _snapshot.value = current.copy(
                    positionMs = newPos,
                    durationMs = if (newDur > 0L) newDur else current.durationMs,
                    isPlaying = current.currentSong != null && !paused && !eof,
                    outputFormat = OutputFormatUi(
                        summary = summary,
                        bitPerfect = outputMode == OutputMode.EXCLUSIVE && summary.isNotBlank(),
                    ),
                )
                // Soft crossfade volume dip near EOF when enabled
                if (crossfadeSeconds > 0 && newDur > 4_000L && !paused && !current.muted) {
                    val remainingMs = newDur - newPos
                    val fadeMs = crossfadeSeconds * 1000L
                    if (remainingMs in 1L..fadeMs) {
                        val factor = (remainingMs.toFloat() / fadeMs.toFloat()).coerceIn(0.08f, 1f)
                        setMpvVolume(current.volume * factor)
                    }
                }
                if (eof && !lastEofTriggered && current.currentSong != null && !current.isLoading) {
                    lastEofTriggered = true
                    handleTrackEnded()
                } else if (!eof) {
                    lastEofTriggered = false
                }
            }
        }
    }

    private fun handleTrackEnded() {
        val snap = _snapshot.value
        when {
            snap.repeatMode == 1 -> jumpTo(snap.queueIndex, 0L)
            snap.shuffle && snap.queue.size > 1 -> {
                val choices = snap.queue.indices.filter { it != snap.queueIndex }
                jumpTo(choices[Random.nextInt(choices.size)], 0L)
            }
            snap.queueIndex in 0 until snap.queue.lastIndex -> jumpTo(snap.queueIndex + 1, 0L)
            snap.repeatMode == 2 && snap.queue.isNotEmpty() -> jumpTo(0, 0L)
            else -> _snapshot.value = snap.copy(isPlaying = false, ended = true)
        }
    }

    override fun playQueue(songs: List<Song>, startIndex: Int, startPositionMs: Long, autoPlay: Boolean) {
        if (songs.isEmpty()) {
            clearQueue()
            return
        }
        val idx = startIndex.coerceIn(0, songs.lastIndex)
        _snapshot.value = _snapshot.value.copy(
            queue = songs,
            queueIndex = idx,
            positionMs = startPositionMs.coerceAtLeast(0L),
            durationMs = parseDurationTextMs(songs[idx].durationText),
            isLoading = true,
            isPlaying = false,
            ended = false,
            error = null,
        )
        loadCurrent(startPositionMs, autoPlay)
    }

    override fun appendToQueue(song: Song, playNext: Boolean) {
        val snap = _snapshot.value
        if (snap.queue.isEmpty()) {
            playQueue(listOf(song), 0)
            return
        }
        val mutable = snap.queue.toMutableList()
        if (playNext && snap.queueIndex >= 0) {
            mutable.add((snap.queueIndex + 1).coerceAtMost(mutable.size), song)
        } else {
            mutable.add(song)
        }
        _snapshot.value = snap.copy(queue = mutable)
    }

    override fun removeFromQueue(index: Int) {
        val snap = _snapshot.value
        if (index !in snap.queue.indices) return
        val mutable = snap.queue.toMutableList().apply { removeAt(index) }
        val newIdx = when {
            mutable.isEmpty() -> -1
            index < snap.queueIndex -> snap.queueIndex - 1
            index == snap.queueIndex -> snap.queueIndex.coerceAtMost(mutable.lastIndex)
            else -> snap.queueIndex
        }
        _snapshot.value = snap.copy(queue = mutable, queueIndex = newIdx)
        if (mutable.isEmpty()) {
            stop()
        } else if (index == snap.queueIndex) {
            loadCurrent(0L, snap.isPlaying)
        }
    }

    override fun moveInQueue(from: Int, to: Int) {
        val snap = _snapshot.value
        if (from !in snap.queue.indices || to !in snap.queue.indices || from == to) return
        val mutable = snap.queue.toMutableList()
        val item = mutable.removeAt(from)
        mutable.add(to, item)
        val newIdx = when (snap.queueIndex) {
            from -> to
            in (to until from) -> snap.queueIndex + 1
            in (from + 1..to) -> snap.queueIndex - 1
            else -> snap.queueIndex
        }
        _snapshot.value = snap.copy(queue = mutable, queueIndex = newIdx)
    }

    override fun clearQueue() {
        loadJob?.cancel()
        command("stop")
        _snapshot.value = _snapshot.value.copy(
            queue = emptyList(),
            queueIndex = -1,
            isPlaying = false,
            isLoading = false,
            ended = false,
            positionMs = 0L,
            durationMs = 0L,
            error = null,
        )
    }

    override fun jumpTo(index: Int, startPositionMs: Long) {
        val snap = _snapshot.value
        if (index !in snap.queue.indices) return
        _snapshot.value = snap.copy(
            queueIndex = index,
            positionMs = startPositionMs.coerceAtLeast(0L),
            durationMs = parseDurationTextMs(snap.queue[index].durationText),
            isLoading = true,
            ended = false,
            error = null,
        )
        loadCurrent(startPositionMs, true)
    }

    private fun loadCurrent(startPositionMs: Long, autoPlay: Boolean) {
        loadJob?.cancel()
        val snap = _snapshot.value
        val song = snap.currentSong ?: return
        lastLoadedIndex = snap.queueIndex
        lastEofTriggered = false
        pendingSeekMs = startPositionMs

        if (mpv == null || handle == null) {
            _snapshot.value = snap.copy(
                isLoading = false,
                isPlaying = false,
                error = _status.value.detail,
            )
            return
        }

        loadJob = scope.launch {
            val localEntry = if (song.videoId.startsWith("local:")) localLibrary.findByVideoId(song.videoId) else null
            val targetUrl = when {
                localEntry != null -> localEntry.file.absolutePath
                else -> runCatching { StreamResolver.resolve(song.videoId) }
                    .onFailure { err ->
                        _snapshot.value = _snapshot.value.copy(
                            isLoading = false,
                            isPlaying = false,
                            error = "Stream unavailable: ${err.message ?: "check network"}",
                        )
                    }
                    .getOrNull() ?: return@launch
            }

            val lib = mpv ?: return@launch
            val ctx = handle ?: return@launch
            lib.mpv_command(ctx, arrayOf("loadfile", targetUrl, "replace", null))
            lib.mpv_set_property_string(ctx, "pause", if (autoPlay) "no" else "yes")
            if (startPositionMs > 0L) {
                delay(180)
                lib.mpv_command(ctx, arrayOf("seek", "%.3f".format(java.util.Locale.US, startPositionMs / 1000.0), "absolute", null))
            }
            setMpvVolume(if (_snapshot.value.muted) 0f else _snapshot.value.volume)
            _snapshot.value = _snapshot.value.copy(
                isLoading = false,
                isPlaying = autoPlay,
                error = null,
            )
        }
    }

    override fun playPause() {
        val snap = _snapshot.value
        if (snap.currentSong == null) return
        if (snap.isPlaying) pause() else play()
    }

    override fun play() {
        val snap = _snapshot.value
        if (snap.currentSong == null) return
        if (snap.ended) {
            jumpTo(snap.queueIndex, 0L)
            return
        }
        val lib = mpv
        val ctx = handle
        if (lib == null || ctx == null) {
            _snapshot.value = snap.copy(isPlaying = false, error = _status.value.detail)
            return
        }
        lib.mpv_set_property_string(ctx, "pause", "no")
        _snapshot.value = snap.copy(isPlaying = true, ended = false)
    }

    override fun pause() {
        val lib = mpv
        val ctx = handle
        if (lib != null && ctx != null) lib.mpv_set_property_string(ctx, "pause", "yes")
        _snapshot.value = _snapshot.value.copy(isPlaying = false)
    }

    override fun stop() {
        loadJob?.cancel()
        command("stop")
        _snapshot.value = _snapshot.value.copy(isPlaying = false, positionMs = 0L)
    }

    override fun next() {
        val snap = _snapshot.value
        if (snap.queue.isEmpty()) return
        val nextIdx = when {
            snap.shuffle && snap.queue.size > 1 -> snap.queue.indices.filter { it != snap.queueIndex }.random()
            snap.queueIndex < snap.queue.lastIndex -> snap.queueIndex + 1
            snap.repeatMode == 2 -> 0
            else -> return
        }
        jumpTo(nextIdx, 0L)
    }

    override fun previous() {
        val snap = _snapshot.value
        if (snap.queue.isEmpty()) return
        if (snap.positionMs > 3_000L) {
            seekTo(0L)
            return
        }
        val prevIdx = when {
            snap.queueIndex > 0 -> snap.queueIndex - 1
            snap.repeatMode == 2 -> snap.queue.lastIndex
            else -> 0
        }
        jumpTo(prevIdx, 0L)
    }

    override fun seekTo(positionMs: Long) {
        val clamped = positionMs.coerceIn(0L, _snapshot.value.durationMs.coerceAtLeast(positionMs))
        val lib = mpv
        val ctx = handle
        if (lib != null && ctx != null) {
            lib.mpv_command(ctx, arrayOf("seek", "%.3f".format(java.util.Locale.US, clamped / 1000.0), "absolute", null))
        }
        _snapshot.value = _snapshot.value.copy(positionMs = clamped)
    }

    override fun seekFraction(fraction: Float) {
        val dur = _snapshot.value.durationMs
        if (dur > 0L) seekTo((fraction.coerceIn(0f, 1f) * dur).toLong())
    }

    override fun setVolume(volume: Float) {
        val clamped = volume.coerceIn(0f, 1f)
        setMpvVolume(clamped)
        _snapshot.value = _snapshot.value.copy(volume = clamped, muted = clamped == 0f)
        settings.update { it.copy(volume = clamped) }
    }

    override fun toggleMute() {
        val nowMuted = !_snapshot.value.muted
        setMpvVolume(if (nowMuted) 0f else _snapshot.value.volume)
        _snapshot.value = _snapshot.value.copy(muted = nowMuted)
    }

    override fun setShuffle(enabled: Boolean) {
        _snapshot.value = _snapshot.value.copy(shuffle = enabled)
        settings.update { it.copy(shuffleEnabled = enabled) }
    }

    override fun setRepeatMode(mode: Int) {
        val m = mode.coerceIn(0, 2)
        _snapshot.value = _snapshot.value.copy(repeatMode = m)
        settings.update { it.copy(repeatMode = m) }
    }

    override fun setOutputDevice(deviceId: String, mode: OutputMode) {
        outputDeviceId = deviceId
        outputMode = mode
        settings.update { it.copy(audioDeviceId = deviceId, outputMode = mode) }
        applyDevice()
        refreshDevices()
    }

    override fun setCrossfadeSeconds(seconds: Int) {
        crossfadeSeconds = seconds.coerceIn(0, 12)
        settings.update { it.copy(crossfadeSeconds = crossfadeSeconds) }
    }

    override fun setEqualizer(bandsDb: List<Float>, enabled: Boolean) {
        eqBandsDb = bandsDb
        eqEnabled = enabled
        applyEq()
    }

    override fun setReplayGain(enabled: Boolean) {
        replayGainEnabled = enabled
        settings.update { it.copy(replayGainEnabled = enabled) }
        val lib = mpv ?: return
        val ctx = handle ?: return
        lib.mpv_set_property_string(ctx, "replaygain", if (enabled) "track" else "no")
    }

    override fun refreshDevices() {
        val lib = mpv ?: return
        val ctx = handle ?: return
        val raw = getProp(lib, ctx, "audio-device-list") ?: return
        runCatching {
            val arr = json.parseToJsonElement(raw).jsonArray
            val list = ArrayList<AudioOutputDevice>()
            deviceIdMap.clear()
            arr.forEachIndexed { idx, el ->
                val obj = el.jsonObject
                val name = obj["name"]?.jsonPrimitive?.content ?: return@forEachIndexed
                val desc = obj["description"]?.jsonPrimitive?.content ?: name
                deviceIdMap[idx] = name
                val kind = when {
                    desc.contains("USB", ignoreCase = true) || desc.contains("DAC", ignoreCase = true) -> AudioOutputKind.USB
                    desc.contains("HDMI", ignoreCase = true) -> AudioOutputKind.HDMI
                    desc.contains("Bluetooth", ignoreCase = true) || desc.contains("Headphone", ignoreCase = true) -> AudioOutputKind.BLUETOOTH
                    else -> AudioOutputKind.OTHER
                }
                list += AudioOutputDevice(
                    id = idx,
                    name = desc,
                    kind = kind,
                    isActive = name == outputDeviceId || (outputDeviceId == "default" && name == "auto"),
                )
            }
            if (list.isNotEmpty()) _audioDevices.value = list
        }
    }

    fun deviceNameForId(id: Int?): String = deviceIdMap[id ?: 0] ?: "auto"

    override fun shutdown() {
        pollJob?.cancel()
        loadJob?.cancel()
        scope.cancel()
        val lib = mpv
        val ctx = handle
        if (lib != null && ctx != null) lib.mpv_terminate_destroy(ctx)
        mpv = null
        handle = null
    }

    private fun applyEq() {
        val lib = mpv ?: return
        val ctx = handle ?: return
        lib.mpv_set_property_string(ctx, "af", MpvEqFilter.build(eqBandsDb, eqEnabled))
    }

    private fun applyDevice() {
        val lib = mpv ?: return
        val ctx = handle ?: return
        lib.mpv_set_property_string(ctx, "audio-exclusive", if (outputMode == OutputMode.EXCLUSIVE) "yes" else "no")
        lib.mpv_set_property_string(ctx, "audio-device", if (outputDeviceId == "default") "auto" else outputDeviceId)
    }

    private fun setMpvVolume(v: Float) {
        val lib = mpv ?: return
        val ctx = handle ?: return
        lib.mpv_set_property_string(ctx, "volume", (v.coerceIn(0f, 1f) * 100f).toInt().toString())
    }

    private fun command(vararg args: String) {
        val lib = mpv ?: return
        val ctx = handle ?: return
        val argv = arrayOfNulls<String>(args.size + 1)
        args.copyInto(argv)
        lib.mpv_command(ctx, argv)
    }

    private fun getProp(lib: LibMpv, ctx: Pointer, name: String): String? {
        val ptr = lib.mpv_get_property_string(ctx, name) ?: return null
        return try {
            ptr.getString(0, "UTF-8")
        } finally {
            lib.mpv_free(ptr)
        }
    }

    private fun buildFormatSummary(fmt: String, sampleRate: Int?): String {
        val parts = ArrayList<String>(2)
        when (fmt.lowercase()) {
            "s16", "s16p" -> parts += "16-bit PCM"
            "s24", "s24p" -> parts += "24-bit PCM"
            "s32", "s32p" -> parts += "32-bit PCM"
            "float", "floatp" -> parts += "32-bit Float"
            "double", "doublep" -> parts += "64-bit Float"
        }
        if (sampleRate != null && sampleRate > 0) {
            val khz = sampleRate / 1000.0
            parts += if (sampleRate % 1000 == 0) "${sampleRate / 1000} kHz" else "${"%.1f".format(java.util.Locale.US, khz)} kHz"
        }
        return parts.joinToString(" · ")
    }
}
