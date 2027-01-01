package com.music.ochord.desktop.settings

import com.music.ochord.data.lyrics.LyricsSource
import com.music.ochord.data.settings.AudioQuality
import com.music.ochord.data.settings.LastPlayerScreen
import com.music.ochord.data.settings.LibrarySort
import com.music.ochord.data.settings.PlayerTheme
import com.music.ochord.ui.player.PlayerSettingsSource
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.File

enum class AppearanceMode(val label: String) {
    SYSTEM("System"),
    DARK("Dark"),
    AMOLED("AMOLED"),
    LIGHT("Light"),
}

enum class GlassStyle(val label: String) {
    LIQUID("Liquid Glass"),
    FROSTED("Frosted Glass"),
}

enum class OutputMode(val label: String) {
    SHARED("WASAPI Shared"),
    EXCLUSIVE("WASAPI Exclusive"),
}

@Serializable
data class DesktopSettingsData(
    // Audio & Output (4 curated controls)
    val audioDeviceId: String = "default",
    val outputMode: OutputMode = OutputMode.SHARED,
    val streamingQuality: AudioQuality = AudioQuality.HI_RES_LOSSLESS,
    val crossfadeSeconds: Int = 0,
    val eqPreset: String = "Off",
    val eqBandsDb: List<Float> = List(10) { 0f },
    val replayGainEnabled: Boolean = true,

    // Appearance & Player (4 curated controls)
    val appearanceMode: AppearanceMode = AppearanceMode.DARK,
    val playerTheme: PlayerTheme = PlayerTheme.APPLE_DYNAMIC,
    val glassStyle: GlassStyle = GlassStyle.LIQUID,
    val adaptiveGlassTint: Boolean = true,
    val artworkMotion: Boolean = true,
    val playerSplitWidth: Float = 0.50f,
    val restorePlayerInfo: Boolean = false,
    val lastPlayerScreen: LastPlayerScreen = LastPlayerScreen.LYRICS,
    val sidebarCollapsed: Boolean = false,
    val volume: Float = 0.85f,
    val qualityBadgeOpacity: Float = 0.85f,

    // Lyrics (3 curated controls)
    val lyricsSourceOrder: List<String> = LyricsSource.offered.map { it.name },
    val syncedLyrics: Boolean = true,
    val liveTranslation: Boolean = false,
    val lyricsOffsetMs: Int = 0,

    // Connectivity & Sync (3 curated controls)
    val deviceName: String = runCatching { java.net.InetAddress.getLocalHost().hostName }.getOrDefault("OCHORD-PC"),

    // Local Library & Add-ons (2 curated controls)
    val watchedFolders: List<String> = emptyList(),
    val addonUrls: List<String> = emptyList(),
    val librarySort: LibrarySort = LibrarySort.TITLE_ASC,
    val pinnedPlaylists: List<String> = emptyList(),
    val pinnedAlbums: List<String> = emptyList(),

    // Desktop Behavior (4 curated controls)
    val closeToTray: Boolean = true,
    val globalMediaKeys: Boolean = true,
    val discordRpcEnabled: Boolean = false,
    val checkUpdatesOnLaunch: Boolean = true,

    // Persisted playback preferences
    val shuffleEnabled: Boolean = false,
    val repeatMode: Int = 0,
    val autoplayEnabled: Boolean = true,
    val likedIds: List<String> = emptyList(),

    // Window state
    val windowWidthDp: Float = 1280f,
    val windowHeightDp: Float = 800f,
    val windowMaximized: Boolean = false,
)

class DesktopSettingsStore(
    private val file: File = defaultSettingsFile(),
) : PlayerSettingsSource {

    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
        prettyPrint = true
    }

    private var data: DesktopSettingsData = load()

    private val _state = MutableStateFlow(data)
    val state: StateFlow<DesktopSettingsData> = _state.asStateFlow()

    private val _animatedCanvas = MutableStateFlow(data.artworkMotion)
    override val animatedCanvas: StateFlow<Boolean> = _animatedCanvas.asStateFlow()

    private val _audioQuality = MutableStateFlow(data.streamingQuality)
    override val audioQualityCellular: StateFlow<AudioQuality> = _audioQuality.asStateFlow()
    override val audioQualityWifi: StateFlow<AudioQuality> = _audioQuality.asStateFlow()

    private val _canvasOverCellular = MutableStateFlow(true)
    override val canvasOverCellular: StateFlow<Boolean> = _canvasOverCellular.asStateFlow()

    private val _fullBleedArtwork = MutableStateFlow(false)
    override val fullBleedArtwork: StateFlow<Boolean> = _fullBleedArtwork.asStateFlow()

    private val _portraitCoverArt = MutableStateFlow(false)
    override val portraitCoverArt: StateFlow<Boolean> = _portraitCoverArt.asStateFlow()

    private val _showTotalDuration = MutableStateFlow(true)
    override val showTotalDuration: StateFlow<Boolean> = _showTotalDuration.asStateFlow()

    private val _hideSongStatus = MutableStateFlow(false)
    override val hideSongStatus: StateFlow<Boolean> = _hideSongStatus.asStateFlow()

    private val _showQueueHistory = MutableStateFlow(true)
    override val showQueueHistory: StateFlow<Boolean> = _showQueueHistory.asStateFlow()

    private val _sleeveMotion = MutableStateFlow(data.artworkMotion)
    override val sleeveMotion: StateFlow<Boolean> = _sleeveMotion.asStateFlow()

    private val _readingMode = MutableStateFlow(false)
    override val readingMode: StateFlow<Boolean> = _readingMode.asStateFlow()

    private val _wordGuide = MutableStateFlow(false)
    override val wordGuide: StateFlow<Boolean> = _wordGuide.asStateFlow()

    private val _artworkGestures = MutableStateFlow(false)
    override val artworkGestures: StateFlow<Boolean> = _artworkGestures.asStateFlow()

    private val _hideVolumeBar = MutableStateFlow(false)
    override val hideVolumeBar: StateFlow<Boolean> = _hideVolumeBar.asStateFlow()
    override fun toggleVolumeBar() {
        _hideVolumeBar.value = !_hideVolumeBar.value
    }

    private val _hidePlayerHandle = MutableStateFlow(true)
    override val hidePlayerHandle: StateFlow<Boolean> = _hidePlayerHandle.asStateFlow()

    private val _hideStatusBar = MutableStateFlow(false)
    override val hideStatusBar: StateFlow<Boolean> = _hideStatusBar.asStateFlow()

    private val _lastPlayerScreen = MutableStateFlow(data.lastPlayerScreen)
    override val lastPlayerScreen: StateFlow<LastPlayerScreen> = _lastPlayerScreen.asStateFlow()

    private val _playerTheme = MutableStateFlow(data.playerTheme)
    override val playerTheme: StateFlow<PlayerTheme> = _playerTheme.asStateFlow()

    private val _lyricsBlur = MutableStateFlow(true)
    override val lyricsBlur: StateFlow<Boolean> = _lyricsBlur.asStateFlow()

    private val _lyricsOffsetMs = MutableStateFlow(data.lyricsOffsetMs)
    override val lyricsOffsetMs: StateFlow<Int> = _lyricsOffsetMs.asStateFlow()

    private val _lyricsSourceOrder = MutableStateFlow(parseSources(data.lyricsSourceOrder))
    override val lyricsSourceOrder: StateFlow<List<LyricsSource>> = _lyricsSourceOrder.asStateFlow()

    private val _meteredConnection = MutableStateFlow<Boolean?>(false)
    override val meteredConnection: StateFlow<Boolean?> = _meteredConnection.asStateFlow()


    private val _preferUsbDac = MutableStateFlow(data.outputMode == OutputMode.EXCLUSIVE)
    override val preferUsbDac: StateFlow<Boolean> = _preferUsbDac.asStateFlow()

    private val _disableSpotifyCanvas = MutableStateFlow(false)
    override val disableSpotifyCanvas: StateFlow<Boolean> = _disableSpotifyCanvas.asStateFlow()

    private val _prioritizeSpotifyCanvas = MutableStateFlow(true)
    override val prioritizeSpotifyCanvas: StateFlow<Boolean> = _prioritizeSpotifyCanvas.asStateFlow()

    private val _reduceDynamicBlur = MutableStateFlow(data.glassStyle == GlassStyle.FROSTED)
    override val reduceDynamicBlur: StateFlow<Boolean> = _reduceDynamicBlur.asStateFlow()

    private val _disableBlendEffects = MutableStateFlow(false)
    override val disableBlendEffects: StateFlow<Boolean> = _disableBlendEffects.asStateFlow()

    private val _showNerdStats = MutableStateFlow(false)
    override val showNerdStats: StateFlow<Boolean> = _showNerdStats.asStateFlow()

    private val _showBestPart = MutableStateFlow(true)
    override val showBestPart: StateFlow<Boolean> = _showBestPart.asStateFlow()

    private val _showListenTogetherButton = MutableStateFlow(true)
    override val showListenTogetherButton: StateFlow<Boolean> = _showListenTogetherButton.asStateFlow()

    private val _showAudioOutputButton = MutableStateFlow(true)
    override val showAudioOutputButton: StateFlow<Boolean> = _showAudioOutputButton.asStateFlow()


    private val _spotifyCanvasAutoHide = MutableStateFlow(false)
    override val spotifyCanvasAutoHide: StateFlow<Boolean> = _spotifyCanvasAutoHide.asStateFlow()

    private val _syncedLyrics = MutableStateFlow(data.syncedLyrics)
    override val syncedLyrics: StateFlow<Boolean> = _syncedLyrics.asStateFlow()

    private val _versionAlignmentInProgress = MutableStateFlow(false)
    override val versionAlignmentInProgress: StateFlow<Boolean> = _versionAlignmentInProgress.asStateFlow()

    private val _swipeToChangeTrack = MutableStateFlow(false)
    override val swipeToChangeTrack: StateFlow<Boolean> = _swipeToChangeTrack.asStateFlow()

    private val _qualityBadgeOpacity = MutableStateFlow(data.qualityBadgeOpacity)
    override val qualityBadgeOpacity: StateFlow<Float> = _qualityBadgeOpacity.asStateFlow()

    val pinnedPlaylists = MutableStateFlow(data.pinnedPlaylists)
    val pinnedAlbums = MutableStateFlow(data.pinnedAlbums)
    val librarySort = MutableStateFlow(data.librarySort)
    val likedIds = MutableStateFlow(data.likedIds.toSet())
    val liveTranslation = MutableStateFlow(data.liveTranslation)

    @Synchronized
    fun update(transform: (DesktopSettingsData) -> DesktopSettingsData) {
        data = transform(data)
        _state.value = data
        _animatedCanvas.value = data.artworkMotion
        _sleeveMotion.value = data.artworkMotion
        _audioQuality.value = data.streamingQuality
        _lastPlayerScreen.value = data.lastPlayerScreen
        _playerTheme.value = data.playerTheme
        _lyricsOffsetMs.value = data.lyricsOffsetMs
        _lyricsSourceOrder.value = parseSources(data.lyricsSourceOrder)
        _preferUsbDac.value = data.outputMode == OutputMode.EXCLUSIVE
        _reduceDynamicBlur.value = data.glassStyle == GlassStyle.FROSTED
        _syncedLyrics.value = data.syncedLyrics
        _qualityBadgeOpacity.value = data.qualityBadgeOpacity
        pinnedPlaylists.value = data.pinnedPlaylists
        pinnedAlbums.value = data.pinnedAlbums
        librarySort.value = data.librarySort
        likedIds.value = data.likedIds.toSet()
        liveTranslation.value = data.liveTranslation
        save(data)
    }

    override fun setLastPlayerScreen(value: LastPlayerScreen) = update { it.copy(lastPlayerScreen = value) }

    override fun setLyricsOffsetMs(value: Int) = update {
        it.copy(lyricsOffsetMs = value.coerceIn(-5_000, 5_000))
    }

    fun toggleLike(id: String): Boolean {
        var nowLiked = false
        update { s ->
            val set = s.likedIds.toMutableSet()
            nowLiked = if (!set.add(id)) {
                set.remove(id)
                false
            } else {
                true
            }
            s.copy(likedIds = set.toList())
        }
        return nowLiked
    }

    fun setLiked(id: String, liked: Boolean) = update { s ->
        val set = s.likedIds.toMutableSet()
        if (liked) set.add(id) else set.remove(id)
        s.copy(likedIds = set.toList())
    }

    fun togglePinPlaylist(id: String) = update { s ->
        val clean = id.removePrefix("VL")
        val list = s.pinnedPlaylists.toMutableList()
        if (!list.removeIf { it.removePrefix("VL") == clean }) list.add(id)
        s.copy(pinnedPlaylists = list)
    }

    fun togglePinAlbum(id: String) = update { s ->
        val list = s.pinnedAlbums.toMutableList()
        if (!list.remove(id)) list.add(id)
        s.copy(pinnedAlbums = list)
    }

    private fun parseSources(names: List<String>): List<LyricsSource> {
        val known = names.mapNotNull { n -> LyricsSource.offered.firstOrNull { it.name == n } }
        return (known + LyricsSource.offered).distinct()
    }

    private fun load(): DesktopSettingsData = runCatching {
        if (!file.isFile) return@runCatching DesktopSettingsData()
        json.decodeFromString<DesktopSettingsData>(file.readText(Charsets.UTF_8))
    }.getOrElse { DesktopSettingsData() }

    private fun save(value: DesktopSettingsData) {
        runCatching {
            file.parentFile?.mkdirs()
            val tmp = File(file.parentFile, "${file.name}.tmp")
            tmp.writeText(json.encodeToString(value), Charsets.UTF_8)
            if (!tmp.renameTo(file)) {
                file.writeText(json.encodeToString(value), Charsets.UTF_8)
                tmp.delete()
            }
        }
    }

    companion object {
        fun appDataDir(): File {
            val appData = System.getenv("APPDATA")?.takeIf { it.isNotBlank() }
                ?: File(System.getProperty("user.home"), ".config").absolutePath
            return File(appData, "OCHORD").apply { mkdirs() }
        }

        fun localAppDataDir(): File {
            val local = System.getenv("LOCALAPPDATA")?.takeIf { it.isNotBlank() }
                ?: File(System.getProperty("user.home"), ".cache").absolutePath
            return File(local, "OCHORD").apply { mkdirs() }
        }

        fun defaultSettingsFile(): File = File(appDataDir(), "settings.json")
    }
}
