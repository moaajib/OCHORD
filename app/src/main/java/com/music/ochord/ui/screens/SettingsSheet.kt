@file:androidx.annotation.OptIn(androidx.media3.common.util.UnstableApi::class)

package com.music.ochord.ui.screens

import androidx.compose.ui.graphics.luminance

import com.music.ochord.ui.components.OchordTextButton
import com.music.ochord.ui.components.ochordButtonFace

import com.music.ochord.ui.icons.OchordIcons
import com.music.ochord.ui.icons.SfIcons
import android.content.Context
import androidx.annotation.StringRes
import android.content.Intent
import android.media.AudioFormat
import android.media.audiofx.AudioEffect
import android.net.Uri
import android.os.Build
import android.provider.Settings
import android.widget.Toast
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.border
import com.music.ochord.data.AppUpdateChecker
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.ScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Notes
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.rounded.Album
import androidx.compose.material.icons.rounded.Animation
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BlurOff
import androidx.compose.material.icons.rounded.BlurOn
import androidx.compose.material.icons.rounded.Brightness4
import androidx.compose.material.icons.rounded.BugReport
import androidx.compose.material.icons.rounded.Cloud
import androidx.compose.material.icons.rounded.Cached
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.FileDownload
import androidx.compose.material.icons.rounded.FileUpload
import androidx.compose.material.icons.rounded.FilterAlt
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.Fullscreen
import androidx.compose.material.icons.rounded.Gradient
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.LocalCafe
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material.icons.rounded.Cast
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material.icons.rounded.LibraryMusic
import androidx.compose.material.icons.rounded.LocalOffer
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.MusicOff
import androidx.compose.material.icons.rounded.MotionPhotosOff
import androidx.compose.material.icons.rounded.Extension
import androidx.compose.material.icons.rounded.Draw
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PlaylistPlay
import androidx.compose.material.icons.rounded.SignalCellularAlt
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material.icons.rounded.SurroundSound
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.UnfoldMore
import androidx.compose.material.icons.rounded.Usb
import androidx.compose.material.icons.rounded.VolumeOff
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material.icons.rounded.WebAssetOff
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Waves
import androidx.compose.material.icons.rounded.Wifi
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatDelegate
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import com.music.ochord.ui.components.IosSwitch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.changedToUpIgnoreConsumed
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.ui.input.pointer.positionChanged
import kotlin.math.abs
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import com.music.ochord.OchordApplication
import com.music.ochord.sharedui.resources.Res
import com.music.ochord.sharedui.resources.ochord_silver_logo
import org.jetbrains.compose.resources.painterResource as composePainterResource
import com.music.ochord.ui.components.SUPPORTED_LANGUAGES
import com.music.ochord.ui.haptics.HapticsSettings
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.viewinterop.AndroidView

import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withLink
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.SingletonImageLoader
import coil3.compose.AsyncImage
import com.music.ochord.ui.components.PillSegmentedControl
import com.music.ochord.ui.components.isGlassSupported
import com.music.ochord.ui.components.languageDisplayNameRes
import com.music.ochord.ui.components.MessageState
import com.music.ochord.ui.components.SearchField
import com.music.ochord.ui.components.thumbnailBorder
import com.music.ochord.ui.performance.resolvePerformanceRefreshRate
import com.music.ochord.ui.performance.supportedPerformanceRefreshRates
import com.music.ochord.data.model.Account
import com.music.ochord.data.LocalMediaRepository
import com.music.ochord.data.NerdStats
import com.music.ochord.data.listentogether.ListenTogether
import com.music.ochord.data.settings.AppSettings
import com.music.ochord.data.settings.OutputPcmMode
import com.music.ochord.data.settings.BitPerfectMode
import com.music.ochord.playback.AudioOutputStatus
import com.music.ochord.playback.audio.bitperfect.BitPerfectOutput
import com.music.ochord.R
import com.music.ochord.data.sources.DeviceCodecs
import com.music.ochord.data.settings.AudioQuality
import com.music.ochord.data.settings.DownloadQuality
import com.music.ochord.data.settings.ThemeMode
import com.music.ochord.data.settings.AppFont
import com.music.ochord.ui.theme.typography
import com.music.ochord.data.settings.MiniPlayerArtStyle
import com.music.ochord.data.settings.PlayerTheme
import com.music.ochord.data.stats.Backup
import com.music.ochord.CacheStorage
import com.music.ochord.AppIcon
import androidx.compose.foundation.selection.selectable
import com.music.ochord.ui.player.fullBleedArtworkAvailable
import kotlinx.coroutines.launch
import kotlin.math.roundToInt
import java.util.Locale

/**
 * Grouped settings, in the shape phones have taught people to expect: inset
 * cards of rows, a leading glyph per row, the current value on the right, and a
 * plain-language footer under any group whose effect isn't obvious from its
 * title. Anything with more than two choices opens a sheet rather than pushing
 * a row of chips into the layout.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    /** The window's width, for the gates that depend on it. */
    windowWidth: Dp,
    signedIn: Boolean,
    account: Account?,
    onSignIn: () -> Unit,
    onSignOut: () -> Unit,
    onAccountScrobbling: () -> Unit,
    onEqualizer: () -> Unit,
    /** Opens [DriveBackupScreen], under Backup and Restore. */
    onDriveBackup: () -> Unit,
    /** Opens the universal Import Playlist dialog (URL or file). */
    onImportPlaylist: () -> Unit = {},
    onLyricsSources: () -> Unit,
    /** Opens the Home order and visibility editor. */
    onCustomizeHome: () -> Unit,
    onSources: () -> Unit,
    onListenTogether: () -> Unit,
    onSpotifyCanvasAuth: () -> Unit,
    /**
     * Asks before [mode] is turned on: it hands volume to the DAC at full
     * scale. Shown in the app's frosted alert, which needs the app's blur.
     */
    onConfirmBitPerfect: (BitPerfectMode) -> Unit,
    /** Asks before a DAC with no settable volume may play at full scale. */
    onConfirmFixedVolume: () -> Unit,
    contentPadding: PaddingValues,
    modifier: Modifier = Modifier,
    /**
     * The category this page is, or null for the main page — which lists the
     * categories rather than their rows, until something is typed into its
     * search field.
     */
    section: SettingsCategory? = null,
    /** Opens one category as a page of its own. */
    onOpenSection: (SettingsCategory) -> Unit = {},
    /** Opens a choice with more options than its row can show, as a page. */
    onOpenChoice: (SettingsChoiceKind) -> Unit = {},
    /** Opens the frosted per-app language dialog. */
    onAppLanguage: () -> Unit = {},
    /** Non-null when a newer GitHub release is available. */
    updateNoticeVersion: String? = null,
    onUpdateClick: (() -> Unit)? = null,
) {
    val context = LocalContext.current
    val uiResources = androidx.compose.ui.platform.LocalResources.current
    val uriHandler = LocalUriHandler.current

    val wifiQuality by AppSettings.audioQualityWifi.collectAsStateWithLifecycle()
    val cellularQuality by AppSettings.audioQualityCellular.collectAsStateWithLifecycle()
    val metered by AppSettings.meteredConnection.collectAsStateWithLifecycle()
    val hideVolumeBar by AppSettings.hideVolumeBar.collectAsStateWithLifecycle()
    val sleeveMotion by AppSettings.sleeveMotion.collectAsStateWithLifecycle()
    val readingMode by AppSettings.readingMode.collectAsStateWithLifecycle()
    val wordGuide by AppSettings.wordGuide.collectAsStateWithLifecycle()
    val smartQueue by AppSettings.smartQueue.collectAsStateWithLifecycle()
    val smartDownloads by AppSettings.smartDownloads.collectAsStateWithLifecycle()
    val forYou by AppSettings.forYou.collectAsStateWithLifecycle()
    val smartFade by AppSettings.smartFade.collectAsStateWithLifecycle()
    val artworkGestures by AppSettings.artworkGestures.collectAsStateWithLifecycle()
    val crossfade by AppSettings.crossfadeSeconds.collectAsStateWithLifecycle()
    val hapticFeedback by AppSettings.hapticFeedbackEnabled.collectAsStateWithLifecycle()
    val dolbyAtmos by AppSettings.dolbyAtmos.collectAsStateWithLifecycle()
    // A property of the hardware, so it is read once rather than remembered
    // against a key that can never change — see [DeviceCodecs.playsDolbyAtmos],
    // which caches the codec-list walk for the life of the process.
    val dolbyAtmosSupported = DeviceCodecs.playsDolbyAtmos
    var showOrbit by rememberSaveable { mutableStateOf(false) }
    var showIntelligence by rememberSaveable { mutableStateOf(false) }
    if (showOrbit) OrbitPanel { showOrbit = false }
    if (showIntelligence) IntelligencePanel { showIntelligence = false }
    val spatialAudio by AppSettings.spatialAudio.collectAsStateWithLifecycle()
    val reduceDynamicBlur by AppSettings.reduceDynamicBlur.collectAsStateWithLifecycle()
    val disableBlendEffects by AppSettings.disableBlendEffects.collectAsStateWithLifecycle()
    val liquidGlass by AppSettings.liquidGlass.collectAsStateWithLifecycle()
    val glassPerformance by AppSettings.glassPerformance.collectAsStateWithLifecycle()
    val liquidGlassAnimation by AppSettings.liquidGlassAnimation.collectAsStateWithLifecycle()
    val animatedNavBar by AppSettings.animatedNavBar.collectAsStateWithLifecycle()
    val progressiveBlur by AppSettings.progressiveBlur.collectAsStateWithLifecycle()
    val contentCountry by AppSettings.contentCountry.collectAsStateWithLifecycle()
    val debugLoggingEnabled by AppSettings.debugLoggingEnabled.collectAsStateWithLifecycle()
    val lyricsTranslationLanguage by AppSettings.lyricsTranslationLanguage.collectAsStateWithLifecycle()
    val autoTranslateLyrics by AppSettings.autoTranslateLyrics.collectAsStateWithLifecycle()
    val autoRomanizeLyrics by AppSettings.autoRomanizeLyrics.collectAsStateWithLifecycle()
    val swapTranslatedLyrics by AppSettings.swapTranslatedLyrics.collectAsStateWithLifecycle()
    val liquidGlassSupported = isGlassSupported()
    val lyricsBlur by AppSettings.lyricsBlur.collectAsStateWithLifecycle()
    val animatedCanvas by AppSettings.animatedCanvas.collectAsStateWithLifecycle()
    val canvasOverCellular by AppSettings.canvasOverCellular.collectAsStateWithLifecycle()
    val fullBleedArtwork by AppSettings.fullBleedArtwork.collectAsStateWithLifecycle()
    val portraitCoverArt by AppSettings.portraitCoverArt.collectAsStateWithLifecycle()
    val playerTheme by AppSettings.playerTheme.collectAsStateWithLifecycle()
    val syncedLyrics by AppSettings.syncedLyrics.collectAsStateWithLifecycle()
    val lyricsSources by AppSettings.lyricsSources.collectAsStateWithLifecycle()
    val theme by AppSettings.themeMode.collectAsStateWithLifecycle()
    val dynamicColorAccent by AppSettings.dynamicColorAccent.collectAsStateWithLifecycle()
    val appFont by AppSettings.appFont.collectAsStateWithLifecycle()
    val sessionId by AppSettings.audioSessionId.collectAsStateWithLifecycle()
    val outputPcmMode by AppSettings.outputPcmMode.collectAsStateWithLifecycle()
    val preferUsbDac by AppSettings.preferUsbDac.collectAsStateWithLifecycle()
    val bitPerfectMode by AppSettings.bitPerfectMode.collectAsStateWithLifecycle()
    val bitPerfectStatus by BitPerfectOutput.status.collectAsStateWithLifecycle()
    val bitPerfectReady by BitPerfectOutput.ready.collectAsStateWithLifecycle()
    val dacVolume by BitPerfectOutput.hardwareVolume.collectAsStateWithLifecycle()
    val usbAllowFixedVolume by AppSettings.usbAllowFixedVolume.collectAsStateWithLifecycle()
    val convertForLimitedDac by AppSettings.convertForLimitedDac.collectAsStateWithLifecycle()
    val bitPerfectWaitForNextTrack by AppSettings.bitPerfectWaitForNextTrack.collectAsStateWithLifecycle()
    val loudnessNormalization by AppSettings.loudnessNormalization.collectAsStateWithLifecycle()
    val loudnessOffOnSpeaker by AppSettings.loudnessOffOnSpeaker.collectAsStateWithLifecycle()
    val outputStatus by AudioOutputStatus.current.collectAsStateWithLifecycle()
    val playingFormat by NerdStats.current.collectAsStateWithLifecycle()
    val playingDolbyAtmos = playingFormat?.isDolbyAtmos == true
    val cacheLimitBytes by AppSettings.audioCacheLimitBytes.collectAsStateWithLifecycle()
    val downloadQuality by AppSettings.downloadQuality.collectAsStateWithLifecycle()
    val wifiOnlyDownloads by AppSettings.wifiOnlyDownloads.collectAsStateWithLifecycle()
    val exportDownloads by AppSettings.exportDownloads.collectAsStateWithLifecycle()
    val syncDownloadedPlaylists by AppSettings.syncDownloadedPlaylists.collectAsStateWithLifecycle()
    val autoDownloadPinnedPlaylists by AppSettings.autoDownloadPinnedPlaylists.collectAsStateWithLifecycle()
    val downloadLikedSongs by AppSettings.downloadLikedSongs.collectAsStateWithLifecycle()
    val preferMusicOnly by AppSettings.preferMusicOnly.collectAsStateWithLifecycle()
    val squareVideoThumbnails by AppSettings.squareVideoThumbnails.collectAsStateWithLifecycle()
    val hideRecents by AppSettings.hideRecents.collectAsStateWithLifecycle()
    val hideHomeVideos by AppSettings.hideHomeVideos.collectAsStateWithLifecycle()
    val hideTopPicks by AppSettings.hideTopPicks.collectAsStateWithLifecycle()
    val hideHomeChips by AppSettings.hideHomeChips.collectAsStateWithLifecycle()
    val hideHomeMoods by AppSettings.hideHomeMoods.collectAsStateWithLifecycle()
    val showNavHome by AppSettings.showNavHome.collectAsStateWithLifecycle()
    val showNavExplore by AppSettings.showNavExplore.collectAsStateWithLifecycle()
    val showNavRadio by AppSettings.showNavRadio.collectAsStateWithLifecycle()
    val showNavSearch by AppSettings.showNavSearch.collectAsStateWithLifecycle()
    val showLocalMusic by AppSettings.showLocalMusic.collectAsStateWithLifecycle()
    val tabletMode by AppSettings.tabletMode.collectAsStateWithLifecycle()
    val tabletNavBarAtTop by AppSettings.tabletNavBarAtTop.collectAsStateWithLifecycle()
    val tabletMiniShowShuffleRepeat by AppSettings.tabletMiniShowShuffleRepeat.collectAsStateWithLifecycle()
    val tabletMiniShowMenu by AppSettings.tabletMiniShowMenu.collectAsStateWithLifecycle()
    val tabletMiniShowLyrics by AppSettings.tabletMiniShowLyrics.collectAsStateWithLifecycle()
    val tabletMiniShowAutoplay by AppSettings.tabletMiniShowAutoplay.collectAsStateWithLifecycle()
    val barOpacity by AppSettings.barOpacity.collectAsStateWithLifecycle()
    val menuOpacity by AppSettings.menuOpacity.collectAsStateWithLifecycle()
    val miniProgress by AppSettings.miniProgress.collectAsStateWithLifecycle()
    val albumAware by AppSettings.albumAwareFade.collectAsStateWithLifecycle()
    val miniPlayerArtStyle by AppSettings.miniPlayerArtStyle.collectAsStateWithLifecycle()
    val miniPlayerSpinningArt by AppSettings.miniPlayerSpinningArt.collectAsStateWithLifecycle()
    val playerSlideSpeed by AppSettings.playerSlideSpeed.collectAsStateWithLifecycle()
    val playerAnimationSpeed by AppSettings.playerAnimationSpeed.collectAsStateWithLifecycle()
    val hideStatusBarInPlayer by AppSettings.hideStatusBarInPlayer.collectAsStateWithLifecycle()

    val swipeToChangeTrack by AppSettings.swipeToChangeTrack.collectAsStateWithLifecycle()
    val showQueueHistory by AppSettings.showQueueHistory.collectAsStateWithLifecycle()
    val filterNonMusicAudio by AppSettings.filterNonMusicAudio.collectAsStateWithLifecycle()
    val localMusicFolderUri by AppSettings.localMusicFolderUri.collectAsStateWithLifecycle()
    val highPerformanceMode by AppSettings.highPerformanceMode.collectAsStateWithLifecycle()
    val performanceRefreshRate by AppSettings.performanceRefreshRate.collectAsStateWithLifecycle()
    val currentDisplay = LocalView.current.display
    val supportedRefreshRates = remember(currentDisplay) {
        currentDisplay.supportedPerformanceRefreshRates()
    }
    val selectedPerformanceRefreshRate = remember(currentDisplay, performanceRefreshRate) {
        currentDisplay.resolvePerformanceRefreshRate(performanceRefreshRate)
    }

    LaunchedEffect(selectedPerformanceRefreshRate, performanceRefreshRate) {
        if (selectedPerformanceRefreshRate != performanceRefreshRate) {
            AppSettings.setPerformanceRefreshRate(selectedPerformanceRefreshRate)
        }
    }

    // Scrobbling states
    val lastfmEnabled by AppSettings.lastfmEnabled.collectAsStateWithLifecycle()
    val lastfmUsername by AppSettings.lastfmUsername.collectAsStateWithLifecycle()
    val lastfmSessionKey by AppSettings.lastfmSessionKey.collectAsStateWithLifecycle()
    val lastfmScrobbleEnabled by AppSettings.lastfmScrobbleEnabled.collectAsStateWithLifecycle()
    val lastfmNowPlayingEnabled by AppSettings.lastfmNowPlaying.collectAsStateWithLifecycle()
    val scrobbleMinDuration by AppSettings.scrobbleMinDuration.collectAsStateWithLifecycle()
    val scrobbleDelayPercent by AppSettings.scrobbleDelayPercent.collectAsStateWithLifecycle()
    val scrobbleDelaySeconds by AppSettings.scrobbleDelaySeconds.collectAsStateWithLifecycle()
    val listenBrainzEnabled by AppSettings.listenBrainzEnabled.collectAsStateWithLifecycle()
    val listenBrainzToken by AppSettings.listenBrainzToken.collectAsStateWithLifecycle()

    // Read here so the row can say "In a party · ABC123" rather than making
    // somebody open the screen to find out whether they are still in one.
    val party by ListenTogether.state.collectAsStateWithLifecycle()

    // Filters the rows below — see [SettingsSearch]. Blank shows everything,
    // exactly as if the field weren't there.
    // Saveable so a search survives a trip into one of the pages it found.
    var searchQuery by rememberSaveable { mutableStateOf("") }
    // What the last export or import did, shown on the row that did it rather
    // than as a toast: a backup is the one action here whose outcome nobody can
    // check by looking at the app afterwards. Held per direction, or an import's
    // result reports itself under the word "Export".
    var exportStatus by remember { mutableStateOf<String?>(null) }
    var importStatus by remember { mutableStateOf<String?>(null) }
    var confirmImport by remember { mutableStateOf(false) }
    var clearCategory by remember { mutableStateOf<Int?>(null) }
    var storageUsage by remember { mutableStateOf<CacheStorage.Usage?>(null) }
    var cacheSizes by remember { mutableStateOf<List<Long>?>(null) }
    var measuring by remember { mutableStateOf(false) }
    var showPerformanceWarning by remember { mutableStateOf(false) }
    var showPerformanceConfirmation by remember { mutableStateOf(false) }
    val backupScope = rememberCoroutineScope()

    val batterySettingsLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult(),
    ) {
        showPerformanceConfirmation = true
    }
    val localMusicFolderPicker = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocumentTree(),
    ) { folder ->
        if (folder == null) return@rememberLauncherForActivityResult
        runCatching {
            context.contentResolver.takePersistableUriPermission(
                folder,
                Intent.FLAG_GRANT_READ_URI_PERMISSION,
            )
        }
        AppSettings.setLocalMusicFolderUri(folder.toString())
    }

    /**
     * Both halves go through the system document picker rather than a path of
     * this app's own choosing. That is what puts the file somewhere the user can
     * actually find it — Drive, Files, a folder they already back up — and it
     * means neither direction needs a storage permission, since the grant
     * arrives with the document they picked.
     */
    val exportPicker = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/json"),
    ) { target ->
        if (target == null) return@rememberLauncherForActivityResult
        backupScope.launch {
            exportStatus = Backup.exportTo(context, target).fold(
                onSuccess = { months ->
                    uiResources.getString(R.string.export_succeeded, context.countOfMonths(months))
                },
                onFailure = {
                    uiResources.getString(R.string.export_failed, it.message ?: uiResources.getString(R.string.unknown_error))
                },
            )
        }
    }
    val importPicker = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument(),
    ) { source ->
        if (source == null) return@rememberLauncherForActivityResult
        backupScope.launch {
            importStatus = Backup.importFrom(context, source).fold(
                onSuccess = {
                    uiResources.getString(R.string.import_succeeded, context.countOfMonths(it.months), it.from)
                },
                onFailure = {
                    uiResources.getString(R.string.import_failed, it.message ?: uiResources.getString(R.string.unknown_error))
                },
            )
        }
    }
    var showListenBrainzTokenDialog by remember { mutableStateOf(false) }
    var showCountryDialog by remember { mutableStateOf(false) }
    var showTranslationLangDialog by remember { mutableStateOf(false) }
    var showLicenseDialog by remember { mutableStateOf(false) }
    var showCreditsDialog by remember { mutableStateOf(false) }

    val version = remember(context) {
        runCatching {
            context.packageManager.getPackageInfo(context.packageName, 0).versionName
        }.getOrNull() ?: "2.0"
    }

    // Made fresh on every pass rather than remembered: it tallies the rows
    // that answered to the query, and that tally has to start from zero each
    // time the query changes.
    //
    // A category page shows all of its rows, so it searches for nothing. The
    // main page searches every category at once: typed into, it lays out the
    // rows that answer from all of them, as the single page Settings once was.
    val search = SettingsSearch(if (section == null) searchQuery else "", inPage = section != null)
    val searching = section == null && searchQuery.isNotBlank()
    LaunchedEffect(section, searching, cacheLimitBytes, measuring) {
        if (section == SettingsCategory.STORAGE_AND_LOCAL_MUSIC || searching) {
            while (!measuring) {
                cacheSizes = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) { CacheStorage.measure(context) }
                storageUsage = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) { CacheStorage.usage(context) }
                kotlinx.coroutines.delay(5000)
            }
        }
    }
    fun shows(category: SettingsCategory) = section == category || searching

    // What is left after a keystroke is a different list, and the offset the
    // last one was scrolled to means nothing in it.
    val scrollState = rememberSaveable(saver = ScrollState.Saver) { ScrollState(0) }
    var isFirstSearchComposition by remember { mutableStateOf(true) }
    LaunchedEffect(searchQuery) {
        if (isFirstSearchComposition) {
            // Skip the initial composition — on Activity recreation, and on
            // coming back from a page opened here: rememberSaveable already
            // restored the scroll position and the query it belongs to.
            isFirstSearchComposition = false
        } else {
            isFirstSearchComposition = false
            scrollState.scrollTo(0)
        }
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .verticalScroll(scrollState)
            .padding(contentPadding),
    ) {
        SettingsPageTitle(stringResource(section?.title ?: R.string.settings))
        if (section == null) {
            SearchField(
                query = searchQuery,
                onQueryChange = { searchQuery = it },
                onSubmit = {},
                placeholder = stringResource(R.string.settings_search_hint),
                modifier = Modifier.padding(start = 20.dp, end = 20.dp, bottom = 4.dp),
            )

            SearchableSettingsGroup(search, header = stringResource(R.string.accounts)) {
                val accountTitle = stringResource(R.string.account_integrations)
                // What the row opens is the scrobbling screen, so the services it
                // signs into are worth typing at this field even though none of
                // them is named on the row itself.
                row(accountTitle, "scrobbling", "last.fm", "listenbrainz") {
                    val avatarUrl = account?.thumbnailUrl?.takeIf { signedIn }
                    SettingsRow(
                        icon = SfIcons.Person,
                        iconContent = avatarUrl?.let { url ->
                            {
                                AsyncImage(
                                    model = url,
                                    contentDescription = null,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.size(ICON_SIZE).clip(CircleShape),
                                )
                            }
                        },
                        title = accountTitle,
                        subtitle = account?.email?.takeIf { it.isNotBlank() }
                            ?: stringResource(if (signedIn) R.string.signed_in else R.string.not_signed_in),
                        onClick = onAccountScrobbling,
                    )
                }
                // Sits with the account rather than with Playback: a party is up to
                // five signed-in people, and being signed in is the whole of what
                // the row needs before it will do anything.
                val listenTogetherTitle = stringResource(R.string.listen_together)
                row(listenTogetherTitle, "jam", "party", "sync", "friends") {
                    SettingsRow(
                        icon = SfIcons.Groups,
                        title = listenTogetherTitle,
                        subtitle = party.code?.let {
                            stringResource(R.string.listen_together_in_party, it)
                        } ?: stringResource(R.string.listen_together_subtitle),
                        badge = party.members.size.takeIf { party.inParty && it > 1 }?.toString(),
                        onClick = onListenTogether,
                    )
                }
            }

            // The row that used to sit at the top of this group was called
            // "Lossless / HQ Audio" and toggled `SourceRegistry.setModuleEnabled` —
            // it switched the *module source* on and off, not lossless. Sources
            // above lists that as the module's own row now. Lossless itself is no
            // longer a setting at all — see
            // [SourceResolver.requestForNow][com.music.ochord.data.sources.SourceResolver.requestForNow].
            SearchableSettingsGroup(search, header = stringResource(R.string.audio_quality)) {
                val sourceTitle = stringResource(R.string.source)
                val sourceSubtitle = stringResource(R.string.sources_subtitle)
                row(sourceTitle, sourceSubtitle, "addon", "lossless", "direct source stream", "seamless quality upgrade", "direct source download") {
                    SettingsRow(
                        icon = SfIcons.Extension,
                        title = sourceTitle,
                        subtitle = sourceSubtitle,
                        onClick = onSources,
                    )
                }
                val onWifiTitle = stringResource(R.string.on_wifi)
                row(onWifiTitle, "wi-fi", "streaming quality") {
                    SettingsRow(
                        icon = SfIcons.Wifi,
                        title = onWifiTitle,
                        badge = stringResource(R.string.in_use).takeIf { metered == false },
                        value = wifiQuality.localizedLabel(),
                        onClick = { onOpenChoice(SettingsChoiceKind.AUDIO_QUALITY_WIFI) },
                    )
                }
                val onMobileDataTitle = stringResource(R.string.on_mobile_data)
                row(onMobileDataTitle, "cellular", "streaming quality") {
                    SettingsRow(
                        icon = SfIcons.SignalCellularAlt,
                        title = onMobileDataTitle,
                        badge = stringResource(R.string.in_use).takeIf { metered == true },
                        value = cellularQuality.localizedLabel(),
                        onClick = { onOpenChoice(SettingsChoiceKind.AUDIO_QUALITY_CELLULAR) },
                    )
                }
                // Sits with the quality ceilings rather than with Playback: it
                // decides which version of a track gets fetched, the same question
                // the two rows above answer, and not how one is played back.
                //
                // Greyed rather than hidden where the device can't decode E-AC-3.
                // A missing row reads as a feature the app doesn't have; a disabled
                // one with a reason under it is the difference between "BitChord
                // has no Atmos" and "this phone has no Dolby decoder", and only the
                // second is true. The stored preference is left untouched either
                // way — see [AppSettings.dolbyAtmos].
                val dolbyAtmosTitle = stringResource(R.string.dolby_atmos)
                row(dolbyAtmosTitle, "surround", "e-ac-3") {
                    BypassedByBitPerfect(bitPerfectReady) {
                        SettingsRow(
                            iconPainter = painterResource(R.drawable.ic_dolby_atmos),
                            title = dolbyAtmosTitle,
                            subtitle = stringResource(
                                if (dolbyAtmosSupported) {
                                    R.string.dolby_atmos_subtitle
                                } else {
                                    R.string.dolby_atmos_unavailable
                                },
                            ),
                            enabled = dolbyAtmosSupported,
                            trailing = {
                                IosSwitch(
                                    checked = dolbyAtmos && dolbyAtmosSupported,
                                    onCheckedChange = AppSettings::setDolbyAtmos,
                                    enabled = dolbyAtmosSupported,
                                )
                            },
                            onClick = { AppSettings.setDolbyAtmos(!dolbyAtmos) },
                        )
                    }
                }
            }

            // The categories, each a page of its own — until there is a query,
            // when their rows answer here instead (below).
            if (!searching) {
                SettingsCategoryList(onOpen = onOpenSection)
            }
        }

        // Its own group rather than rows bolted onto the two above, because a
        // download is not a third kind of connection. The ceilings answer "what
        // does this minute cost"; these answer "what am I keeping, and when may
        // it be fetched" — and those two questions only make sense read
        // together, which is what puts them side by side here.
        if (shows(SettingsCategory.DOWNLOADS)) SearchableSettingsGroup(search, header = stringResource(R.string.downloads)) {
            row("Download animated artwork", "offline", "canvas") {
                val motion by AppSettings.offlineMotion.collectAsStateWithLifecycle()
                SettingsSubRow("Download animated artwork", motion,
                    { AppSettings.setOption("offlineMotion", AppSettings.offlineMotion, it) },
                    icon = SfIcons.Animation, subtitle = "Save video covers for offline playback.")
            }
            row("Smart Downloads", "offline", "automatic", "cache") {
                SettingsSubRow("Smart Downloads", smartDownloads, AppSettings::setSmartDownloads,
                    subtitle = stringResource(R.string.ochord_pref_2), icon = SfIcons.Download)
            }
            val downloadQualityTitle = stringResource(R.string.download_quality)
            row(downloadQualityTitle, "offline", "lossless") {
                SettingsRow(
                    icon = SfIcons.Download,
                    title = downloadQualityTitle,
                    subtitle = stringResource(R.string.download_quality_subtitle, downloadQuality.perTrack),
                    value = downloadQuality.localizedLabel(),
                    onClick = { onOpenChoice(SettingsChoiceKind.DOWNLOAD_QUALITY) },
                )
            }
            // Reads as part of Download quality above it, not as a setting
            // of its own — same treatment as Play animated cover over
            // cellular gets under Animated cover art.
            val downloadWifiOnlyTitle = stringResource(R.string.download_wifi_only)
            row(downloadWifiOnlyTitle, "wi-fi", "cellular", divided = false) {
                SettingsSubRow(
                    title = downloadWifiOnlyTitle,
                    checked = wifiOnlyDownloads,
                    onCheckedChange = AppSettings::setWifiOnlyDownloads,
                    badge = stringResource(R.string.blocking).takeIf { wifiOnlyDownloads && metered == true }, icon = SfIcons.Wifi)
            }
            val exportDownloadsTitle = stringResource(R.string.export_compatible_downloads)
            row(exportDownloadsTitle, "music folder") {
                SettingsSubRow(
                    title = exportDownloadsTitle,
                    checked = exportDownloads,
                    onCheckedChange = AppSettings::setExportDownloads,
                    subtitle = stringResource(R.string.ochord_pref_3).takeIf { exportDownloads }, icon = SfIcons.FileUpload)
            }
            val syncPlaylistsTitle = stringResource(R.string.sync_downloaded_playlists)
            row(syncPlaylistsTitle, "playlist", "new songs", "background", "automatic") {
                SettingsSubRow(
                    title = syncPlaylistsTitle,
                    checked = syncDownloadedPlaylists,
                    onCheckedChange = AppSettings::setSyncDownloadedPlaylists,
                    subtitle = stringResource(R.string.sync_downloaded_playlists_subtitle), icon = SfIcons.Cached)
            }
            val autoDownloadPinnedTitle = "Auto-download pinned playlists"
            row(autoDownloadPinnedTitle, "pinned", "playlist", "automatic", "offline", "download") {
                SettingsSubRow(
                    title = autoDownloadPinnedTitle,
                    checked = autoDownloadPinnedPlaylists,
                    onCheckedChange = AppSettings::setAutoDownloadPinnedPlaylists,
                    subtitle = stringResource(R.string.ochord_pref_4), icon = SfIcons.Pin)
            }
            val downloadLikedTitle = stringResource(R.string.download_liked_songs)
            row(downloadLikedTitle, "liked", "favorites", "offline", "automatic") {
                SettingsSubRow(
                    title = downloadLikedTitle,
                    checked = downloadLikedSongs,
                    onCheckedChange = AppSettings::setDownloadLikedSongs,
                    subtitle = stringResource(R.string.download_liked_songs_subtitle), icon = SfIcons.Heart)
            }
        }

        if (shows(SettingsCategory.PLAYBACK)) SearchableSettingsGroup(
            search,
            header = stringResource(R.string.playback),
            footer = stringResource(R.string.bit_perfect_bypassed_footer).takeIf { bitPerfectReady },
        ) {
            val outputPrecisionTitle = stringResource(R.string.output_precision)
            row(outputPrecisionTitle, "pcm", "bit depth", "sample rate", "dac") {
                SettingsRow(
                    icon = SfIcons.GraphicEq,
                    title = outputPrecisionTitle,
                    subtitle = buildString {
                        append(outputStatus.sink)
                        append(" · ")
                        append(outputStatus.deviceName)
                        (outputStatus.actualSampleRateHz ?: outputStatus.sampleRatesHz.firstOrNull())
                            ?.let { append(" · ${it / 1000.0} kHz") }
                        append(" · ")
                        append(AudioOutputStatus.encodingLabel(outputStatus))
                    },
                )
                SegmentedControl(
                    options = OutputPcmMode.entries.map(OutputPcmMode::label),
                    selectedIndex = OutputPcmMode.entries.indexOf(outputPcmMode),
                    onSelect = { AppSettings.setOutputPcmMode(OutputPcmMode.entries[it]) },
                    modifier = Modifier.padding(start = TEXT_INSET, end = ROW_INSET, bottom = 14.dp),
                )
            }
            val preferUsbDacTitle = stringResource(R.string.prefer_usb_dac)
            row(preferUsbDacTitle, "headphone", "output") {
                SettingsSubRow(
                    title = preferUsbDacTitle,
                    checked = preferUsbDac,
                    onCheckedChange = AppSettings::setPreferUsbDac,
                    badge = stringResource(R.string.connected).takeIf { outputStatus.isUsb }, icon = SfIcons.Usb)
            }
            val bitPerfectTitle = stringResource(R.string.bit_perfect_output)
            row(bitPerfectTitle, "usb", "dac", "exclusive", "hi-res", "bitperfect") {
                // The mode and the device it names can both be long, so they
                // go under the title rather than beside it, where they left
                // the title and status no room.
                SettingsRow(
                    icon = SfIcons.Usb,
                    title = bitPerfectTitle,
                    subtitleContent = {
                        Column {
                            Text(
                                text = bitPerfectSubtitle(bitPerfectMode, bitPerfectStatus),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Text(
                                text = bitPerfectMode.localizedLabel(),
                                modifier = Modifier.padding(top = 2.dp),
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.primary,
                            )
                        }
                    },
                    onClick = { onOpenChoice(SettingsChoiceKind.BIT_PERFECT) },
                )
            }
            // The DAC's own attenuator: the only volume direct USB has, since
            // nothing upstream may scale a sample. It and the row after it
            // belong to Bit-perfect output, so neither is divided from it.
            dacVolume?.let { volume ->
                val dacVolumeTitle = stringResource(R.string.dac_volume)
                row(dacVolumeTitle, "volume", "usb", "dac", divided = false) {
                    SliderRow(
                        icon = SfIcons.VolumeUp,
                        title = dacVolumeTitle,
                        subtitle = stringResource(R.string.dac_volume_subtitle),
                        value = "%.1f dB".format(volume.currentDb),
                        sliderValue = volume.currentDb.toFloat(),
                        onSliderValue = { BitPerfectOutput.setHardwareVolume(it.toDouble()) },
                        valueRange = volume.minDb.toFloat()..volume.maxDb.toFloat(),
                        steps = 0,
                    )
                }
            }
            if (bitPerfectMode == BitPerfectMode.USB_DIRECT) {
                val fixedVolumeTitle = stringResource(R.string.usb_allow_fixed_volume)
                row(fixedVolumeTitle, "volume", "usb", "dac", divided = false) {
                    SettingsSubRow(
                        title = fixedVolumeTitle,
                        subtitle = stringResource(R.string.usb_allow_fixed_volume_subtitle),
                        checked = usbAllowFixedVolume,
                        onCheckedChange = { on ->
                            if (on) onConfirmFixedVolume() else AppSettings.setUsbAllowFixedVolume(false)
                        }, icon = SfIcons.VolumeUp)
                }
            }
            if (bitPerfectMode != BitPerfectMode.OFF && bitPerfectMode.isSupported) {
                val waitNextTitle = stringResource(R.string.bit_perfect_wait_next_track)
                row(waitNextTitle, "dac", "usb", "exclusive", "upgrade", "bitperfect", divided = false) {
                    SettingsSubRow(
                        title = waitNextTitle,
                        subtitle = stringResource(R.string.bit_perfect_wait_next_track_subtitle),
                        checked = bitPerfectWaitForNextTrack,
                        onCheckedChange = AppSettings::setBitPerfectWaitForNextTrack,
                        indent = TEXT_INSET - ROW_INSET,
                        subtitleEndPadding = 4.dp, icon = SfIcons.Clock)
                }
                val convertTitle = stringResource(R.string.convert_for_limited_dac)
                row(convertTitle, "convert", "resample", "usb", "dac", "bitperfect", divided = false) {
                    SettingsSubRow(
                        title = convertTitle,
                        subtitle = stringResource(R.string.convert_for_limited_dac_subtitle),
                        checked = convertForLimitedDac,
                        onCheckedChange = AppSettings::setConvertForLimitedDac,
                        indent = TEXT_INSET - ROW_INSET,
                        subtitleEndPadding = 4.dp, icon = SfIcons.SurroundSound)
                }
            }
            val loudnessTitle = stringResource(R.string.loudness_normalization)
            row(loudnessTitle, "loudness", "volume", "normalize", "replaygain", "lufs") {
                BypassedByBitPerfect(bitPerfectReady) {
                    SettingsRow(
                        icon = SfIcons.VolumeUp,
                        title = loudnessTitle,
                        subtitle = stringResource(R.string.loudness_normalization_subtitle),
                        trailing = {
                            IosSwitch(
                                checked = loudnessNormalization,
                                onCheckedChange = AppSettings::setLoudnessNormalization,
                            )
                        },
                        onClick = { AppSettings.setLoudnessNormalization(!loudnessNormalization) },
                    )
                }
            }
            val loudnessSpeakerTitle = stringResource(R.string.loudness_off_on_speaker)
            row(loudnessSpeakerTitle, "loudness", "speaker", "normalize") {
                BypassedByBitPerfect(bitPerfectReady) {
                    SettingsSubRow(
                        title = loudnessSpeakerTitle,
                        checked = loudnessOffOnSpeaker,
                        onCheckedChange = AppSettings::setLoudnessOffOnSpeaker, icon = SfIcons.Waves)
                }
            }
        }
        if (shows(SettingsCategory.PLAYBACK)) SearchableSettingsGroup(
            search, header = "Queue", suppressHeaderWhenInPage = false,
        ) {
            row("Smart Queue", "autoplay", "artists") {
                SettingsSubRow("Smart Queue", smartQueue, AppSettings::setSmartQueue,
                    subtitle = stringResource(R.string.ochord_pref_5), icon = SfIcons.PlaylistPlay)
            }
            val showQueueHistoryTitle = stringResource(R.string.show_queue_history)
            row(showQueueHistoryTitle, "queue", "history", "previously", "played", "25") {
                SettingsRow(
                    icon = SfIcons.History,
                    title = showQueueHistoryTitle,
                    subtitle = stringResource(R.string.show_queue_history_subtitle),
                    trailing = {
                        IosSwitch(
                            checked = showQueueHistory,
                            onCheckedChange = AppSettings::setShowQueueHistory,
                        )
                    },
                    onClick = { AppSettings.setShowQueueHistory(!showQueueHistory) },
                )
            }
        }
        if (shows(SettingsCategory.PLAYBACK)) SearchableSettingsGroup(
            search, header = "Transitions", suppressHeaderWhenInPage = false,
        ) {
            row("Album-aware crossfade", "gapless", "albums") {
                SettingsSubRow("Album-aware crossfade", albumAware, AppSettings::setAlbumAwareFade,
                    subtitle = stringResource(R.string.ochord_pref_6), icon = SfIcons.Album)
            }
            row("Smart Crossfade", "tempo", "fade", "mix") {
                BypassedByBitPerfect(bitPerfectReady) {
                    SettingsSubRow("Smart Crossfade", smartFade, AppSettings::setSmartFade,
                        subtitle = stringResource(R.string.ochord_pref_7), icon = SfIcons.Waves)
                }
            }
            val crossfadeTitle = stringResource(R.string.crossfade)
            row(crossfadeTitle, "fade", "gapless") {
                BypassedByBitPerfect(bitPerfectReady) {
                    SliderRow(
                        icon = SfIcons.Waves,
                        title = crossfadeTitle,
                        subtitle = stringResource(R.string.crossfade_subtitle),
                        value = if (crossfade == 0) stringResource(R.string.off) else "${crossfade}s",
                        sliderValue = crossfade.toFloat(),
                        onSliderValue = { AppSettings.setCrossfadeSeconds(it.roundToInt()) },
                        valueRange = 0f..12f,
                        steps = 11,
                    )
                }
            }
        }
        if (shows(SettingsCategory.PLAYBACK)) SearchableSettingsGroup(
            search, header = "Sound and feedback", suppressHeaderWhenInPage = false,
        ) {
            val hapticFeedbackTitle = stringResource(R.string.haptic_feedback)
            row(hapticFeedbackTitle, "haptic", "vibration", "feedback", "touch", "watch") {
                SettingsRow(
                    icon = SfIcons.SmartButton,
                    title = hapticFeedbackTitle,
                    subtitle = stringResource(R.string.haptic_feedback_subtitle),
                    trailing = {
                        IosSwitch(
                            checked = hapticFeedback,
                            onCheckedChange = AppSettings::setHapticFeedbackEnabled,
                        )
                    },
                    onClick = { AppSettings.setHapticFeedbackEnabled(!hapticFeedback) },
                )
            }
            row("8D Audio", "orbit", "headphones", "reverb") {
                val config by com.music.ochord.playback.audio.OrbitAudio.settings.collectAsStateWithLifecycle()
                SettingsRow(icon = SfIcons.SurroundSound, title = "8D Audio",
                    subtitle = if (bitPerfectReady) "Bypassed during bit-perfect playback" else config.preset.label,
                    value = if (config.enabled) "On" else "Off", onClick = { showOrbit = true })
            }
            val spatialAudioTitle = stringResource(R.string.spatial_audio)
            row(spatialAudioTitle, "surround", "3d") {
                BypassedByBitPerfect(bitPerfectReady) {
                    SettingsRow(
                        icon = SfIcons.SurroundSound,
                        title = spatialAudioTitle,
                        // Widening a JOC stream would fight the object-based mix
                        // Dolby has already spatialized, so the service holds this
                        // off for the duration of an Atmos track — see
                        // `PlaybackService.applySpatialAudioEnabled`. Said on the
                        // row because the switch stays where the listener left it,
                        // and a switch reading "on" over an effect that is not
                        // running is the same silent lie the equaliser screen used
                        // to tell.
                        subtitle = if (playingDolbyAtmos) {
                            stringResource(R.string.spatial_audio_atmos_subtitle)
                        } else {
                            stringResource(R.string.spatial_audio_subtitle)
                        },
                        trailing = {
                            IosSwitch(
                                checked = spatialAudio,
                                onCheckedChange = AppSettings::setSpatialAudio,
                            )
                        },
                        onClick = { AppSettings.setSpatialAudio(!spatialAudio) },
                    )
                }
            }
            // The system panel is not listed here as well. A device with a
            // Dolby or Dirac panel has something BitChord cannot reproduce and
            // keeps its row — but one level in, at the foot of the equaliser
            // screen, rather than as a second equaliser entry alongside ours.
            val equalizerTitle = stringResource(R.string.equalizer)
            row(equalizerTitle, "eq", "bass", "treble") {
                BypassedByBitPerfect(bitPerfectReady) {
                    SettingsRow(
                        icon = SfIcons.Tune,
                        title = equalizerTitle,
                        subtitle = stringResource(R.string.equalizer_subtitle),
                        onClick = onEqualizer,
                    )
                }
            }
        }

        if (shows(SettingsCategory.CONTENT_PREFERENCES)) SearchableSettingsGroup(search, header = stringResource(R.string.content_preferences)) {
            row("Made for you", "insights", "home") {
                SettingsSubRow("Made for you", forYou, AppSettings::setForYou,
                    subtitle = stringResource(R.string.ochord_pref_18), icon = SfIcons.AutoAwesome)
            }
            val customizeHomeTitle = stringResource(R.string.customize_home)
            row(customizeHomeTitle, "home", "feed", "sections", "reorder", "layout") {
                SettingsRow(
                    icon = SfIcons.Apps,
                    title = customizeHomeTitle,
                    subtitle = stringResource(R.string.customize_home_subtitle),
                    onClick = onCustomizeHome,
                )
            }
            val replaceVideosTitle = stringResource(R.string.prefer_music_only)
            row(replaceVideosTitle, "video", "audio", "music video", "convert", "song", "replace", "track") {
                SettingsRow(
                    icon = SfIcons.Video,
                    title = replaceVideosTitle,
                    subtitle = stringResource(R.string.prefer_music_only_subtitle),
                    trailing = {
                        IosSwitch(
                            checked = preferMusicOnly,
                            onCheckedChange = AppSettings::setPreferMusicOnly,
                        )
                    },
                    onClick = { AppSettings.setPreferMusicOnly(!preferMusicOnly) },
                )
            }
            val showDailyMixEnabled by AppSettings.showDailyMix.collectAsStateWithLifecycle()
            row("Time of day mixes", "player", "home", "lossless", "morning") {
                SettingsRow(icon = SfIcons.VisibilityOff, title = stringResource(R.string.ochord_pref_8), subtitle = stringResource(R.string.ochord_pref_9),
                    trailing = { IosSwitch(checked = showDailyMixEnabled, onCheckedChange = { AppSettings.setOption("showDailyMix",AppSettings.showDailyMix,it) }) },
                    onClick = { AppSettings.setOption("showDailyMix",AppSettings.showDailyMix,!showDailyMixEnabled) })
            }
            val hideHomeVideosTitle = stringResource(R.string.hide_home_videos)
            row(hideHomeVideosTitle, "video", "music video", "feed", "home") {
                SettingsRow(
                    icon = SfIcons.VisibilityOff,
                    title = hideHomeVideosTitle,
                    subtitle = stringResource(R.string.hide_home_videos_subtitle),
                    trailing = {
                        IosSwitch(
                            checked = hideHomeVideos,
                            onCheckedChange = AppSettings::setHideHomeVideos,
                        )
                    },
                    onClick = { AppSettings.setHideHomeVideos(!hideHomeVideos) },
                )
            }
            val hideHomeChipsTitle = stringResource(R.string.hide_home_chips)
            row(hideHomeChipsTitle, "chips", "categories", "tabs", "podcasts", "relax", "feed", "home") {
                SettingsRow(
                    icon = SfIcons.VisibilityOff,
                    title = hideHomeChipsTitle,
                    trailing = {
                        IosSwitch(
                            checked = hideHomeChips,
                            onCheckedChange = AppSettings::setHideHomeChips,
                        )
                    },
                    onClick = { AppSettings.setHideHomeChips(!hideHomeChips) },
                )
            }
            val squareVideoThumbnailsTitle = stringResource(R.string.square_video_thumbnails)
            row(squareVideoThumbnailsTitle, "video", "thumbnail", "cover", "artwork", "player") {
                SettingsRow(
                    icon = SfIcons.Apps,
                    title = squareVideoThumbnailsTitle,
                    subtitle = stringResource(R.string.square_video_thumbnails_subtitle),
                    trailing = {
                        IosSwitch(
                            checked = squareVideoThumbnails,
                            onCheckedChange = AppSettings::setSquareVideoThumbnails,
                        )
                    },
                    onClick = { AppSettings.setSquareVideoThumbnails(!squareVideoThumbnails) },
                )
            }
        }
        if (shows(SettingsCategory.CONTENT_PREFERENCES)) SearchableSettingsGroup(
            search, header = "Navigation", suppressHeaderWhenInPage = false,
        ) {
            row("Navigation tabs", "order", "settings", "reorder") { TabOrder() }
            val showNavHomeTitle = stringResource(R.string.nav_show_home)
            row(showNavHomeTitle, "navigation", "bar", "tab", "home") {
                SettingsRow(
                    icon = SfIcons.Apps,
                    title = showNavHomeTitle,
                    subtitle = stringResource(R.string.nav_show_tab_subtitle),
                    trailing = {
                        IosSwitch(
                            checked = showNavHome,
                            onCheckedChange = AppSettings::setShowNavHome,
                        )
                    },
                    onClick = { AppSettings.setShowNavHome(!showNavHome) },
                )
            }
            val showNavExploreTitle = stringResource(R.string.nav_show_explore)
            row(showNavExploreTitle, "navigation", "bar", "tab", "explore") {
                SettingsRow(
                    icon = SfIcons.Apps,
                    title = showNavExploreTitle,
                    subtitle = stringResource(R.string.nav_show_tab_subtitle),
                    trailing = {
                        IosSwitch(
                            checked = showNavExplore,
                            onCheckedChange = AppSettings::setShowNavExplore,
                        )
                    },
                    onClick = { AppSettings.setShowNavExplore(!showNavExplore) },
                )
            }
            val showNavRadioTitle = stringResource(R.string.nav_show_radio)
            row(showNavRadioTitle, "navigation", "bar", "tab", "radio") {
                SettingsRow(
                    icon = SfIcons.Apps,
                    title = showNavRadioTitle,
                    subtitle = stringResource(R.string.nav_show_tab_subtitle),
                    trailing = {
                        IosSwitch(
                            checked = showNavRadio,
                            onCheckedChange = AppSettings::setShowNavRadio,
                        )
                    },
                    onClick = { AppSettings.setShowNavRadio(!showNavRadio) },
                )
            }
            val showNavSearchTitle = stringResource(R.string.nav_show_search)
            row(showNavSearchTitle, "navigation", "bar", "tab", "search") {
                SettingsRow(
                    icon = SfIcons.Apps,
                    title = showNavSearchTitle,
                    subtitle = stringResource(R.string.nav_show_tab_subtitle),
                    trailing = {
                        IosSwitch(
                            checked = showNavSearch,
                            onCheckedChange = AppSettings::setShowNavSearch,
                        )
                    },
                    onClick = { AppSettings.setShowNavSearch(!showNavSearch) },
                )
            }
        }

        if (shows(SettingsCategory.PLAYER)) SearchableSettingsGroup(search, header = stringResource(R.string.player_settings)) {
            val slideSpeedTitle = "Player Animation"
            val slideSpeedLabels = listOf("Slow", "Classic", "Smooth", "Snappy", "Fast")
            row(slideSpeedTitle, "animation", "speed", "player", "mini", "slide") {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = ROW_INSET, vertical = 14.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(SfIcons.Animation, null, Modifier.size(ICON_SIZE), tint = MaterialTheme.colorScheme.onBackground)
                        Spacer(Modifier.width(ICON_GAP))
                        Text(
                            text = slideSpeedTitle,
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onBackground,
                            modifier = Modifier.weight(1f),
                        )
                        Text(
                            text = slideSpeedLabels.getOrElse(playerAnimationSpeed) { "Smooth" },
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "Controls expanding and collapsing the mini-player",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(Modifier.height(12.dp))
                    SegmentedControl(
                        options = slideSpeedLabels,
                        selectedIndex = playerAnimationSpeed.coerceIn(0, 4),
                        onSelect = { AppSettings.setPlayerAnimationSpeed(it) },
                    )
                }
            }

        }
        if (shows(SettingsCategory.PLAYER)) SearchableSettingsGroup(
            search, header = "Artwork and background", suppressHeaderWhenInPage = false,
        ) {
            if (fullBleedArtworkAvailable(windowWidth)) {
                val fullScreenCoverArtTitle = stringResource(R.string.full_screen_cover_art)
                row(fullScreenCoverArtTitle, "artwork", "player") {
                    SettingsRow(
                        icon = SfIcons.Fullscreen,
                        title = fullScreenCoverArtTitle,
                        subtitle = stringResource(R.string.full_screen_cover_art_subtitle),
                        trailing = {
                            IosSwitch(
                                checked = fullBleedArtwork,
                                onCheckedChange = AppSettings::setFullBleedArtwork,
                            )
                        },
                        onClick = { AppSettings.setFullBleedArtwork(!fullBleedArtwork) },
                    )
                }
                if (fullBleedArtwork) {
                    val portraitCoverArtTitle = stringResource(R.string.portrait_cover_art)
                    row(portraitCoverArtTitle, "4:3", "3:4", "portrait", "artwork", "cover", divided = false) {
                        SettingsSubRow(
                            title = portraitCoverArtTitle,
                            checked = portraitCoverArt,
                            onCheckedChange = AppSettings::setPortraitCoverArt, icon = SfIcons.FrameRate)
                    }
                }
            }
            val playerThemeTitle = stringResource(R.string.player_theme)
            row(playerThemeTitle, "background", "player", "mesh", "gradient", "apple", "dynamic", "dominant", "dark", "light", "dual", "legacy", "simple", "blur") {
                SettingsRow(
                    icon = SfIcons.Gradient,
                    title = playerThemeTitle,
                    subtitle = playerTheme.description(),
                    value = playerTheme.localizedLabel(),
                    onClick = { onOpenChoice(SettingsChoiceKind.PLAYER_THEME) },
                )
            }
            val hideStatusBarTitle = stringResource(R.string.hide_status_bar_in_player)
            row(hideStatusBarTitle, "status", "bar", "clock", "battery", "player", "fullscreen", "notch") {
                SettingsRow(
                    icon = SfIcons.Appearance,
                    title = hideStatusBarTitle,
                    subtitle = stringResource(R.string.hide_status_bar_in_player_subtitle),
                    trailing = {
                        IosSwitch(
                            checked = hideStatusBarInPlayer,
                            onCheckedChange = AppSettings::setHideStatusBarInPlayer,
                        )
                    },
                    onClick = { AppSettings.setHideStatusBarInPlayer(!hideStatusBarInPlayer) },
                )
            }
            val animatedCoverArtTitle = stringResource(R.string.animated_cover_art)
            row(animatedCoverArtTitle, "canvas", "video", "spotify") {
                SettingsRow(
                    icon = SfIcons.Animation,
                    title = animatedCoverArtTitle,
                    subtitle = stringResource(R.string.animated_cover_art_subtitle),
                    trailing = {
                        IosSwitch(
                            checked = animatedCanvas,
                            onCheckedChange = AppSettings::setAnimatedCanvas,
                        )
                    },
                    onClick = { AppSettings.setAnimatedCanvas(!animatedCanvas) },
                )
            }
            if (animatedCanvas) {
                val coverCellularTitle = stringResource(R.string.animated_cover_cellular)
                row(coverCellularTitle, "canvas", "cellular", divided = false) {
                    SettingsSubRow(
                        title = coverCellularTitle,
                        checked = canvasOverCellular,
                        onCheckedChange = AppSettings::setCanvasOverCellular, icon = SfIcons.SignalCellularAlt)
                }
                val spotifyCanvasTitle = stringResource(R.string.integrate_spotify_canvas)
                row(spotifyCanvasTitle, "spotify", "canvas", divided = false) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(onClick = onSpotifyCanvasAuth)
                            .padding(start = ROW_INSET, end = ROW_INSET, top = 4.dp, bottom = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = spotifyCanvasTitle,
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onBackground,
                            modifier = Modifier.weight(1f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Chevron()
                    }
                }
            }
            row("Living artwork", "motion", "album", "cover") {
                SettingsSubRow("Living artwork", sleeveMotion, AppSettings::setSleeveMotion,
                    subtitle = stringResource(R.string.ochord_pref_12), icon = SfIcons.Animation)
            }
        }
        if (shows(SettingsCategory.PLAYER)) SearchableSettingsGroup(
            search, header = "Bottom controls", suppressHeaderWhenInPage = false,
        ) {
            val actions by AppSettings.bottomActions.collectAsStateWithLifecycle()
            row("Bottom controls", "order", "cast", "audio pipeline", "shuffle", "loop") {
                Column(Modifier.fillMaxWidth()) {
                    Text("Choose up to two extras. Turn one off to swap it.",
                        modifier = Modifier.padding(16.dp), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    AppSettings.optionalActions.forEach { name ->
                        val selected = name in actions
                        SettingsSubRow(name, selected, { checked ->
                            val next = actions.toMutableList()
                            if (checked) next.add(if (next.last() == "Queue") next.lastIndex else next.size, name)
                            else next.remove(name)
                            AppSettings.setBottomActions(next)
                        }, enabled = selected || actions.size < 4, icon = when (name) {
                            "Shuffle" -> OchordIcons.Shuffle
                            "Loop" -> OchordIcons.Repeat
                            "Audio pipeline" -> OchordIcons.AirPlay
                            else -> Icons.Rounded.Cast
                        })
                    }
                    actions.forEachIndexed { index, name ->
                        Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp), verticalAlignment = Alignment.CenterVertically) {
                            Text(name, Modifier.weight(1f), color = MaterialTheme.colorScheme.onSurface)
                            fun move(to: Int) {
                                AppSettings.setBottomActions(actions.toMutableList().apply { add(to, removeAt(index)) })
                            }
                            TabMoveButton(name, true, index > 0) { move(index - 1) }
                            TabMoveButton(name, false, index < actions.lastIndex) { move(index + 1) }
                        }
                    }
                }
            }
        }
        if (shows(SettingsCategory.PLAYER)) SearchableSettingsGroup(
            search, header = "Controls and gestures", suppressHeaderWhenInPage = false,
        ) {

            row("Show volume bar", "sound", "slider") {
                SettingsSubRow("Show volume bar", !hideVolumeBar, AppSettings::setVolumeBarVisible,
                    subtitle = stringResource(R.string.ochord_pref_15), icon = SfIcons.VolumeUp)
            }
            row("Artwork gestures", "double tap", "favourite", "hold", "volume") {
                SettingsSubRow("Artwork gestures", artworkGestures, AppSettings::setArtworkGestures,
                    subtitle = stringResource(R.string.ochord_pref_16), icon = SfIcons.Draw)
            }
            val swipeTrackTitle = "Swipe to change track"
            row(swipeTrackTitle, "swipe", "gesture", "skip", "next", "previous", "track", "song", "artwork", "mini") {
                SettingsRow(
                    icon = SfIcons.Shuffle,
                    title = swipeTrackTitle,
                    subtitle = stringResource(R.string.ochord_pref_17),
                    trailing = {
                        IosSwitch(
                            checked = swipeToChangeTrack,
                            onCheckedChange = AppSettings::setSwipeToChangeTrack,
                        )
                    },
                    onClick = { AppSettings.setSwipeToChangeTrack(!swipeToChangeTrack) },
                )
            }
        }
        if (shows(SettingsCategory.LYRICS)) SearchableSettingsGroup(
            search, header = stringResource(R.string.lyrics_settings),
        ) {
            if (syncedLyrics) {
                val lyricsBlurTitle = stringResource(R.string.blur_unfocused_lyrics)
                row(lyricsBlurTitle, "lyrics", "blur") {
                    SettingsRow(
                        icon = SfIcons.BlurOn,
                        title = lyricsBlurTitle,
                        subtitle = stringResource(R.string.blur_unfocused_lyrics_subtitle),
                        trailing = {
                            IosSwitch(
                                checked = lyricsBlur,
                                onCheckedChange = AppSettings::setLyricsBlur,
                            )
                        },
                        onClick = { AppSettings.setLyricsBlur(!lyricsBlur) },
                    )
                }
                val lyricsSourcesTitle = stringResource(R.string.lyrics_sources)
                row(lyricsSourcesTitle, "lyrics", "lrclib") {
                    SettingsRow(
                        icon = SfIcons.Language,
                        title = lyricsSourcesTitle,
                        subtitle = lyricsSources
                            .sortedBy { it.ordinal }
                            .joinToString(", ") { it.label }
                            .ifEmpty { stringResource(R.string.no_lyrics_sources_enabled) },
                        trailing = { Chevron() },
                        onClick = onLyricsSources,
                    )
                }
            }
            row("Lyric reading mode", "words", "contrast", "large") {
                SettingsSubRow("Lyric reading mode", readingMode, AppSettings::setReadingMode,
                    subtitle = stringResource(R.string.ochord_pref_13), icon = SfIcons.Font)
            }
            row("Word guide", "karaoke", "lyrics", "sync") {
                SettingsSubRow("Word guide", wordGuide, AppSettings::setWordGuide,
                    subtitle = stringResource(R.string.ochord_pref_14), icon = SfIcons.MusicMicrophone)
            }
            row("OCHORD Intelligence", "lyrics", "AI translation", "provider") {
                val ai by Intelligence.settings.collectAsStateWithLifecycle()
                SettingsRow(icon = SfIcons.Language, title = "OCHORD Intelligence",
                    subtitle = if (ai.enabled) "AI Enhanced · " + ai.provider.label else "Standard",
                    trailing = { Chevron() }, onClick = { showIntelligence = true })
            }
            val autoTranslateTitle = "Auto-translate lyrics"
            row(autoTranslateTitle, "lyrics", "translate", "auto", "language") {
                SettingsRow(
                    icon = SfIcons.Language,
                    title = autoTranslateTitle,
                    subtitle = stringResource(R.string.ochord_pref_23),
                    trailing = {
                        IosSwitch(
                            checked = autoTranslateLyrics,
                            onCheckedChange = AppSettings::setAutoTranslateLyrics,
                        )
                    },
                    onClick = { AppSettings.setAutoTranslateLyrics(!autoTranslateLyrics) },
                )
            }
            val translationLangTitle = "Translation language"
            val translationLangSubtitle = if (lyricsTranslationLanguage.isBlank()) {
                "Follows the app language"
            } else {
                stringResource(languageDisplayNameRes(lyricsTranslationLanguage))
            }
            row(translationLangTitle, "lyrics", "translation", "language") {
                SettingsRow(
                    icon = SfIcons.Translate,
                    title = translationLangTitle,
                    subtitle = translationLangSubtitle,
                    trailing = { Chevron() },
                    onClick = { showTranslationLangDialog = true },
                )
            }
            val autoRomanizeTitle = "Pronounce lyrics"
            row(autoRomanizeTitle, "lyrics", "romanize", "pronunciation", "latin", "auto") {
                SettingsRow(
                    icon = SfIcons.Language,
                    title = autoRomanizeTitle,
                    subtitle = "Show pronunciation in Latin letters on Android 10+.",
                    trailing = {
                        IosSwitch(
                            checked = autoRomanizeLyrics,
                            onCheckedChange = AppSettings::setAutoRomanizeLyrics,
                        )
                    },
                    onClick = { AppSettings.setAutoRomanizeLyrics(!autoRomanizeLyrics) },
                )
            }
            val swapTranslatedTitle = "Swap translated lyrics"
            row(swapTranslatedTitle, "lyrics", "translate", "romanize", "swap", "main") {
                SettingsRow(
                    icon = SfIcons.Language,
                    title = swapTranslatedTitle,
                    subtitle = stringResource(R.string.ochord_pref_25),
                    trailing = {
                        IosSwitch(
                            checked = swapTranslatedLyrics,
                            onCheckedChange = AppSettings::setSwapTranslatedLyrics,
                        )
                    },
                    onClick = { AppSettings.setSwapTranslatedLyrics(!swapTranslatedLyrics) },
                )
            }
                    val miniLyricsTitle = "Tablet mini player lyrics button"
                    row(miniLyricsTitle, "tablet", "mini", "player", "lyrics") {
                        SettingsRow(
                            icon = OchordIcons.Lyrics,
                            title = miniLyricsTitle,
                            subtitle = stringResource(R.string.ochord_pref_34),
                            trailing = {
                                IosSwitch(
                                    checked = tabletMiniShowLyrics,
                                    onCheckedChange = AppSettings::setTabletMiniShowLyrics,
                                )
                            },
                            onClick = { AppSettings.setTabletMiniShowLyrics(!tabletMiniShowLyrics) },
                        )
                    }
        }

        if (shows(SettingsCategory.APPEARANCE)) SearchableSettingsGroup(search, header = stringResource(R.string.appearance)) {
            val themeTitle = stringResource(R.string.theme)
            row(themeTitle, "dark mode", "light mode", "amoled", "black", "system") {
                Column(modifier = Modifier.fillMaxWidth()) {
                    SettingsRow(icon = Icons.Rounded.Brightness4, title = themeTitle)
                    SegmentedControl(
                        options = ThemeMode.entries.map { it.localizedLabel() },
                        selectedIndex = ThemeMode.entries.indexOf(theme),
                        onSelect = { AppSettings.setThemeMode(ThemeMode.entries[it]) },
                        modifier = Modifier.padding(start = ROW_INSET, end = ROW_INSET, bottom = 14.dp),
                    )
                }
            }
            row("Adaptive Glass", "theme aware", "dynamic", "album", "artwork") {
                val mode by AppSettings.adaptiveGlassMode.collectAsStateWithLifecycle()
                val modes = com.music.ochord.data.settings.AdaptiveGlassMode.entries
                Column(Modifier.fillMaxWidth()) {
                    SettingsRow(icon = SfIcons.Appearance, title = "Adaptive Glass",
                        subtitle = when (mode) {
                            com.music.ochord.data.settings.AdaptiveGlassMode.THEME_AWARE -> "Tint glass with artwork while keeping your light or dark theme."
                            com.music.ochord.data.settings.AdaptiveGlassMode.DYNAMIC -> "Let artwork choose the glass color and brightness."
                            com.music.ochord.data.settings.AdaptiveGlassMode.OFF -> "Use the default theme for glass everywhere, including albums."
                        })
                    SegmentedControl(
                        options = modes.map { it.label },
                        selectedIndex = modes.indexOf(mode),
                        onSelect = { AppSettings.setAdaptiveGlassMode(modes[it]) },
                        modifier = Modifier.padding(start = ROW_INSET, end = ROW_INSET, bottom = 14.dp),
                    )
                }
            }
            val slideSpeedTitle = "Animation speed"
            val slideSpeedLabels = listOf("Slow", "Classic", "Smooth", "Snappy", "Fast")
            row(slideSpeedTitle, "animation", "speed", "app", "popup", "menu", "dialog", "sheet", "slide") {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = ROW_INSET, vertical = 14.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(SfIcons.Animation, null, Modifier.size(ICON_SIZE), tint = MaterialTheme.colorScheme.onBackground)
                        Spacer(Modifier.width(ICON_GAP))
                        Text(
                            text = slideSpeedTitle,
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onBackground,
                            modifier = Modifier.weight(1f),
                        )
                        Text(
                            text = slideSpeedLabels.getOrElse(playerSlideSpeed) { "Smooth" },
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "Menu and dialog transitions",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(Modifier.height(12.dp))
                    SegmentedControl(
                        options = slideSpeedLabels,
                        selectedIndex = playerSlideSpeed.coerceIn(0, 4),
                        onSelect = { AppSettings.setPlayerSlideSpeed(it) },
                    )
                }
            }
        }
        if (shows(SettingsCategory.APPEARANCE)) SearchableSettingsGroup(
            search, header = "Style and effects", suppressHeaderWhenInPage = false,
        ) {
            val studio = com.music.ochord.ui.theme.TitleStudio.state
            val custom = studio.faces.find { it.id == studio.picks[com.music.ochord.ui.theme.Area.UI] }
            val fontTitle = stringResource(R.string.font)
            row(fontTitle, "custom font", "import font", "typeface", "sf pro", "legacy") {
                SettingsRow(
                    icon = SfIcons.Font,
                    title = fontTitle,
                    subtitle = custom?.label ?: appFont.description().takeUnless { it == appFont.localizedLabel() },
                    value = if (custom != null) "Custom" else appFont.localizedLabel(),
                    onClick = { onOpenChoice(SettingsChoiceKind.FONT) },
                )
            }
            row("Typography", "font", "wordmark", "lyrics", "artist", "album") {
                SettingsRow(icon = SfIcons.Font, title = "Typography",
                    subtitle = "Prototype · Titles, lyrics and custom wordmarks",
                    onClick = { onOpenChoice(SettingsChoiceKind.TYPOGRAPHY) })
            }
            val reduceDynamicBlurTitle = stringResource(R.string.reduce_dynamic_blur)
            row(reduceDynamicBlurTitle, "blur", "performance") {
                SettingsRow(
                    icon = SfIcons.BlurOff,
                    title = reduceDynamicBlurTitle,
                    subtitle = stringResource(R.string.reduce_dynamic_blur_subtitle),
                    trailing = {
                        IosSwitch(
                            checked = reduceDynamicBlur,
                            onCheckedChange = AppSettings::setReduceDynamicBlur,
                        )
                    },
                    onClick = { AppSettings.setReduceDynamicBlur(!reduceDynamicBlur) },
                )
            }
            val disableBlendEffectsTitle = stringResource(R.string.disable_blend_effects)
            row(disableBlendEffectsTitle, "blend", "blending", "colour", "color", "tint", "player", "menu") {
                SettingsRow(
                    icon = SfIcons.Gradient,
                    title = disableBlendEffectsTitle,
                    subtitle = stringResource(R.string.disable_blend_effects_subtitle),
                    trailing = {
                        IosSwitch(
                            checked = disableBlendEffects,
                            onCheckedChange = AppSettings::setDisableBlendEffects,
                        )
                    },
                    onClick = { AppSettings.setDisableBlendEffects(!disableBlendEffects) },
                )
            }
            val liquidGlassTitle = stringResource(R.string.liquid_glass)
            row(liquidGlassTitle, "glass", "blur") {
                SettingsRow(
                    icon = SfIcons.AutoAwesome,
                    title = liquidGlassTitle,
                    subtitle = stringResource(
                        if (liquidGlassSupported) {
                            R.string.liquid_glass_subtitle
                        } else {
                            R.string.liquid_glass_unavailable
                        },
                    ),
                    enabled = liquidGlassSupported,
                    trailing = {
                        IosSwitch(
                            checked = liquidGlass,
                            onCheckedChange = AppSettings::setLiquidGlass,
                            enabled = liquidGlassSupported,
                        )
                    },
                    onClick = { AppSettings.setLiquidGlass(!liquidGlass) },
                )
            }
            if (liquidGlass && liquidGlassSupported) {
                val animatedNavBarTitle = "Animated Navigation Bar"
                row(animatedNavBarTitle, "animated", "navigation", "bar", "scroll", "collapse", "fold", "mini") {
                    SettingsRow(
                        icon = Icons.Rounded.UnfoldMore,
                        title = animatedNavBarTitle,
                        subtitle = stringResource(R.string.ochord_pref_20),
                        trailing = {
                            IosSwitch(
                                checked = animatedNavBar,
                                onCheckedChange = AppSettings::setAnimatedNavBar,
                            )
                        },
                        onClick = { AppSettings.setAnimatedNavBar(!animatedNavBar) },
                    )
                }
                val glassPerformanceTitle = stringResource(R.string.glass_performance)
                row(glassPerformanceTitle, "glass", "performance", "refraction", "frosted", "lag", divided = false) {
                    SettingsSubRow(
                        title = glassPerformanceTitle,
                        checked = glassPerformance,
                        onCheckedChange = AppSettings::setGlassPerformance, icon = SfIcons.Performance)
                }
                val glassAnimationTitle = "Liquid Glass bar animation"
                row(glassAnimationTitle, "glass", "animation", "bounce", "pill", "navigation", "mini", divided = false) {
                    SettingsSubRow(
                        title = glassAnimationTitle,
                        checked = liquidGlassAnimation,
                        onCheckedChange = AppSettings::setLiquidGlassAnimation,
                        subtitle = stringResource(R.string.ochord_pref_21), icon = SfIcons.Animation)
                }
            }
            val dynamicAccentTitle = "Dynamic color accent"
            row(dynamicAccentTitle, "dynamic", "color", "accent", "song", "artwork", "theme") {
                SettingsRow(
                    icon = Icons.Rounded.Palette,
                    title = dynamicAccentTitle,
                    subtitle = "Use cover colors for buttons and selected controls.",
                    trailing = {
                        IosSwitch(
                            checked = dynamicColorAccent,
                            onCheckedChange = AppSettings::setDynamicColorAccent,
                        )
                    },
                    onClick = { AppSettings.setDynamicColorAccent(!dynamicColorAccent) },
                )
            }
            val progressiveBlurTitle = stringResource(R.string.progressive_blur)
            row(progressiveBlurTitle, "blur", "status bar", "top", "progressive") {
                SettingsRow(
                    icon = SfIcons.AutoAwesome,
                    title = progressiveBlurTitle,
                    subtitle = stringResource(R.string.progressive_blur_subtitle),
                    enabled = !reduceDynamicBlur,
                    trailing = {
                        IosSwitch(
                            checked = progressiveBlur && !reduceDynamicBlur,
                            onCheckedChange = AppSettings::setProgressiveBlur,
                            enabled = !reduceDynamicBlur,
                        )
                    },
                    onClick = { AppSettings.setProgressiveBlur(!progressiveBlur) },
                )
            }
        }

        if (shows(SettingsCategory.STORAGE_AND_LOCAL_MUSIC)) {
            SearchableSettingsGroup(
                search,
                header = "Storage & Cache",
                suppressHeaderWhenInPage = false,
            ) {
                row("Cache limit", "automatic cleanup") {
                    val limits = listOf(0L, 128L shl 20, 512L shl 20, 1L shl 30, 5L shl 30, Long.MAX_VALUE)
                    val labels = listOf("0 MB", "128 MB", "512 MB", "1 GB", "5 GB", "Unlimited")
                    val selected = limits.indexOf(cacheLimitBytes).coerceAtLeast(0)
                    SliderRow(icon = SfIcons.Storage, title = "Cache limit",
                        subtitle = "Artwork, animated covers and translations. Downloads are separate.",
                        value = labels[selected], sliderValue = selected.toFloat(),
                        onSliderValue = { AppSettings.setAudioCacheLimitBytes(limits[it.roundToInt()]) },
                        valueRange = 0f..5f, steps = 4)
                }
                row("Clear all cache") {
                    SettingsRow(icon = SfIcons.DeleteSweep, title = if (measuring) "Clearing…" else "Clear All Cache",
                        subtitle = "Includes cached translations. Downloads, embedded lyrics and accounts stay on this device.",
                        enabled = !measuring, onClick = { clearCategory = -1 })
                }
                row("Offline downloads", "storage") {
                    SettingsRow(icon = SfIcons.Storage, title = "Private downloads",
                        value = storageUsage?.downloads?.let(CacheStorage::format) ?: "…",
                        subtitle = "Stored separately from the cache limit. Excludes exported music.")
                }
                row("Data usage", "Wi-Fi", "mobile") {
                    val usage = storageUsage
                    SettingsRow(icon = SfIcons.Storage, title = "Data usage",
                        value = usage?.sinceBoot?.let(CacheStorage::format) ?: "…",
                        subtitle = if (usage == null) "Checking network usage…" else
                            "Sent and received since restart. This month: Wi-Fi " + CacheStorage.format(usage.wifi) +
                            ", mobile " + CacheStorage.format(usage.mobile) + ". Android totals may be delayed.")
                }
                row("Android cache", "processing") {
                    SettingsRow(icon = SfIcons.Storage, title = "Android cache folders",
                        value = cacheSizes?.get(6)?.let(CacheStorage::format) ?: "…",
                        subtitle = "Android reports " + (cacheSizes?.get(7)?.let(CacheStorage::format) ?: "…") +
                            ". Measured folders shown separately. Android may still count older downloads as cache.")
                }
            }
            SearchableSettingsGroup(
                search,
                header = stringResource(R.string.local_music),
                suppressHeaderWhenInPage = false,
            ) {
                val showLocalMusicTitle = "Show Local Music"
                row(showLocalMusicTitle, "local", "music", "files", "device", "library", "show", "hide") {
                    SettingsRow(
                        icon = SfIcons.Folder,
                        title = showLocalMusicTitle,
                        subtitle = stringResource(R.string.ochord_pref_26),
                        trailing = {
                            IosSwitch(
                                checked = showLocalMusic,
                                onCheckedChange = AppSettings::setShowLocalMusic,
                            )
                        },
                        onClick = { AppSettings.setShowLocalMusic(!showLocalMusic) },
                    )
                }
                val localMusicFolderTitle = stringResource(R.string.local_music_folder)
                row(localMusicFolderTitle, "folder", "offline", "files") {
                    SettingsRow(
                        icon = SfIcons.Folder,
                        title = localMusicFolderTitle,
                        subtitle = LocalMediaRepository.selectedFolderLabel(localMusicFolderUri)
                            ?: stringResource(R.string.all_audio_folders),
                        onClick = { localMusicFolderPicker.launch(null) },
                    )
                }
                if (localMusicFolderUri.isNotBlank()) {
                    val useAllAudioFoldersTitle = stringResource(R.string.use_all_audio_folders)
                    row(useAllAudioFoldersTitle, "folder") {
                        SettingsRow(
                            icon = SfIcons.LibraryMusic,
                            title = useAllAudioFoldersTitle,
                            subtitle = stringResource(R.string.use_all_audio_folders_subtitle),
                            onClick = { AppSettings.setLocalMusicFolderUri("") },
                        )
                    }
                }
                val filterNonMusicAudioTitle = stringResource(R.string.filter_non_music_audio)
                row(filterNonMusicAudioTitle, "podcast", "recording") {
                    SettingsRow(
                        icon = SfIcons.FilterAlt,
                        title = filterNonMusicAudioTitle,
                        subtitle = stringResource(R.string.filter_non_music_audio_subtitle),
                        trailing = {
                            IosSwitch(
                                checked = filterNonMusicAudio,
                                onCheckedChange = AppSettings::setFilterNonMusicAudio,
                            )
                        },
                        onClick = { AppSettings.setFilterNonMusicAudio(!filterNonMusicAudio) },
                    )
                }
            }
        }

        if (shows(SettingsCategory.YOUR_DATA)) SearchableSettingsGroup(search, header = stringResource(R.string.your_data)) {
            val exportDataTitle = stringResource(R.string.export_data)
            row(exportDataTitle, "backup") {
                SettingsRow(
                    icon = SfIcons.FileUpload,
                    title = exportDataTitle,
                    subtitle = exportStatus ?: stringResource(R.string.export_data_subtitle),
                    onClick = { exportPicker.launch(Backup.suggestedName()) },
                )
            }
            val importDataTitle = stringResource(R.string.import_data)
            row(importDataTitle, "backup", "restore") {
                SettingsRow(
                    icon = SfIcons.FileDownload,
                    title = importDataTitle,
                    subtitle = importStatus ?: stringResource(R.string.import_data_subtitle),
                    onClick = { confirmImport = true },
                )
            }
            val driveBackupTitle = stringResource(R.string.drive_backup_title)
            row(driveBackupTitle, "backup", "restore", "google", "drive", "cloud") {
                DriveBackupSettingsRow(title = driveBackupTitle, onClick = onDriveBackup)
            }
            val importPlaylistTitle = "Import Playlist"
            row(importPlaylistTitle, "import", "playlist", "apple", "spotify", "youtube", "csv", "txt", "m3u") {
                SettingsRow(
                    icon = SfIcons.FileDownload,
                    title = importPlaylistTitle,
                    subtitle = stringResource(R.string.ochord_pref_27),
                    onClick = onImportPlaylist,
                )
            }
        }

        if (shows(SettingsCategory.CUSTOMISATIONS)) {
            SearchableSettingsGroup(
                search,
                header = "Tablet Mode",
                suppressHeaderWhenInPage = false,
            ) {
                val tabletModeTitle = "Tablet Mode"
                row(tabletModeTitle, "tablet", "mode", "ipad", "pad", "landscape", "3-zone", "three zone", "sidebar") {
                    SettingsRow(
                        icon = OchordIcons.GridView,
                        title = tabletModeTitle,
                        subtitle = stringResource(R.string.ochord_pref_30),
                        trailing = {
                            IosSwitch(
                                checked = tabletMode,
                                onCheckedChange = AppSettings::setTabletMode,
                            )
                        },
                        onClick = { AppSettings.setTabletMode(!tabletMode) },
                    )
                }
            for (option in listOf(ArtOption.Tablet)) {
                row(option.title, option.hint, "layout", "player") { ArtOptionRow(option) }
            }
                if (tabletMode) {
                    val topNavTitle = "Navigation Bar at Top"
                    row(topNavTitle, "navigation", "bar", "top", "tablet", "pill", "sidebar") {
                        SettingsRow(
                            icon = Icons.Rounded.ArrowUpward,
                            title = topNavTitle,
                            subtitle = stringResource(R.string.ochord_pref_31),
                            trailing = {
                                IosSwitch(
                                    checked = tabletNavBarAtTop,
                                    onCheckedChange = AppSettings::setTabletNavBarAtTop,
                                )
                            },
                            onClick = { AppSettings.setTabletNavBarAtTop(!tabletNavBarAtTop) },
                        )
                    }
                    val shuffleRepeatTitle = "Show Shuffle & Repeat"
                    row(shuffleRepeatTitle, "tablet", "mini", "player", "shuffle", "repeat") {
                        SettingsRow(
                            icon = SfIcons.Shuffle,
                            title = shuffleRepeatTitle,
                            subtitle = stringResource(R.string.ochord_pref_32),
                            trailing = {
                                IosSwitch(
                                    checked = tabletMiniShowShuffleRepeat,
                                    onCheckedChange = AppSettings::setTabletMiniShowShuffleRepeat,
                                )
                            },
                            onClick = { AppSettings.setTabletMiniShowShuffleRepeat(!tabletMiniShowShuffleRepeat) },
                        )
                    }
                    val miniMenuTitle = "Show 3-dot Menu"
                    row(miniMenuTitle, "tablet", "mini", "player", "menu", "more", "options") {
                        SettingsRow(
                            icon = Icons.Rounded.MoreVert,
                            title = miniMenuTitle,
                            subtitle = stringResource(R.string.ochord_pref_33),
                            trailing = {
                                IosSwitch(
                                    checked = tabletMiniShowMenu,
                                    onCheckedChange = AppSettings::setTabletMiniShowMenu,
                                )
                            },
                            onClick = { AppSettings.setTabletMiniShowMenu(!tabletMiniShowMenu) },
                        )
                    }

                    val miniAutoplayTitle = "Show Autoplay Button"
                    row(miniAutoplayTitle, "tablet", "mini", "player", "autoplay", "infinite", "infinity") {
                        SettingsRow(
                            icon = OchordIcons.Infinity,
                            title = miniAutoplayTitle,
                            subtitle = stringResource(R.string.ochord_pref_35),
                            trailing = {
                                IosSwitch(
                                    checked = tabletMiniShowAutoplay,
                                    onCheckedChange = AppSettings::setTabletMiniShowAutoplay,
                                )
                            },
                            onClick = { AppSettings.setTabletMiniShowAutoplay(!tabletMiniShowAutoplay) },
                        )
                    }
                }
            }
            SearchableSettingsGroup(
                search,
                header = "Mini Player",
                suppressHeaderWhenInPage = false,
            ) {
                val miniArtStyleTitle = stringResource(R.string.mini_player_art_style)
                row(miniArtStyleTitle, "mini", "player", "artwork", "cover", "round", "circle", "square", "shape") {
                    SettingsRow(
                        icon = SfIcons.Gradient,
                        title = miniArtStyleTitle,
                        subtitle = stringResource(R.string.ochord_pref_28),
                        value = miniPlayerArtStyle.label,
                        onClick = { onOpenChoice(SettingsChoiceKind.MINI_PLAYER_ART_STYLE) },
                    )
                }
                row("Mini player progress bar", "mini", "line", "progress") {
                    SettingsSubRow("Mini player progress bar", miniProgress, AppSettings::setMiniProgress, icon = SfIcons.PlayCircle)
                }
                val spinningArtTitle = "Spinning Artwork"
                row(spinningArtTitle, "mini", "player", "spin", "rotate", "vinyl", "artwork", "cover") {
                    SettingsRow(
                        icon = SfIcons.Animation,
                        title = spinningArtTitle,
                        subtitle = stringResource(R.string.ochord_pref_29),
                        trailing = {
                            IosSwitch(
                                checked = miniPlayerSpinningArt,
                                onCheckedChange = AppSettings::setMiniPlayerSpinningArt,
                            )
                        },
                        onClick = { AppSettings.setMiniPlayerSpinningArt(!miniPlayerSpinningArt) },
                    )
                }
            }
            SearchableSettingsGroup(
                search,
                header = "Glass opacity",
                suppressHeaderWhenInPage = false,
            ) {
                val brightness by AppSettings.rimBrightness.collectAsStateWithLifecycle()
                val rim by AppSettings.rimColor.collectAsStateWithLifecycle()
                row("Rim brightness", "glass", "edge") {
                    ThinSettingsSliderRow("Rim brightness", "${(brightness * 100).roundToInt()}%", brightness, AppSettings::setRimBrightness, 0f..1f)
                }
                row("Rim color", "glass", "edge") {
                    val options = com.music.ochord.data.settings.RimColor.entries
                    Column(Modifier.fillMaxWidth().padding(16.dp)) {
                        Text("Rim color", style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurface)
                        Spacer(Modifier.height(10.dp))
                        SegmentedControl(options = options.map { it.label }, selectedIndex = options.indexOf(rim),
                            onSelect = { AppSettings.setRimColor(options[it]) })
                    }
                }
                val barOpacityTitle = "Bar opacity"
                row(barOpacityTitle, "bar", "opacity", "transparency", "glass", "frost", "navigation", "mini") {
                    ThinSettingsSliderRow(
                        title = barOpacityTitle,
                        valueText = "${(barOpacity * 100f).roundToInt()}%",
                        value = barOpacity,
                        onValueChange = AppSettings::setBarOpacity,
                        valueRange = 0f..1f,
                    )
                }
                val menuOpacityTitle = "Menus & popups opacity"
                row(menuOpacityTitle, "menu", "popup", "dialog", "opacity", "transparency", "glass", "frost") {
                    ThinSettingsSliderRow(
                        title = menuOpacityTitle,
                        valueText = "${(menuOpacity * 100f).roundToInt()}%",
                        value = menuOpacity,
                        onValueChange = AppSettings::setMenuOpacity,
                        valueRange = 0f..1f,
                    )
                }
            }
            SearchableSettingsGroup(search, header = "Launcher", suppressHeaderWhenInPage = false) {
                val iconTitle = stringResource(R.string.app_icon)
                row(iconTitle, "launcher", "crimson", "app icon") {
                    var selected by remember { mutableStateOf(AppIcon.current(context)) }
                    Column(Modifier.fillMaxWidth()) {
                        SettingsRow(icon = SfIcons.Apps, title = iconTitle, value = stringResource(selected.labelRes))
                        Row(
                            Modifier.horizontalScroll(rememberScrollState()).padding(start = ROW_INSET, end = ROW_INSET, bottom = 14.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            for (choice in AppIcon.entries) {
                                val active = selected == choice
                                Image(
                                    painter = painterResource(choice.previewRes),
                                    contentDescription = stringResource(choice.labelRes),
                                    modifier = Modifier.size(58.dp)
                                        .border(2.dp, if (active) MaterialTheme.colorScheme.primary else Color.Transparent, RoundedCornerShape(15.dp))
                                        .selectable(selected = active, role = androidx.compose.ui.semantics.Role.RadioButton) {
                                            if (!active) {
                                                runCatching { AppIcon.apply(context, choice) }
                                                    .onFailure { Toast.makeText(context, "Could not switch app icon", Toast.LENGTH_SHORT).show() }
                                                selected = AppIcon.current(context)
                                            }
                                        }.padding(5.dp),
                                )
                            }
                        }
                    }
                }
            }
        }

        if (shows(SettingsCategory.MISCELLANEOUS)) {
            SearchableSettingsGroup(
                search,
                header = stringResource(R.string.miscellaneous),
            ) {
                val highPerformanceModeTitle = stringResource(R.string.high_performance_mode)
                row(highPerformanceModeTitle, "performance", "frame rate", "refresh rate", "hz", "battery", "smooth") {
                    SettingsRow(
                        icon = SfIcons.Performance,
                        title = highPerformanceModeTitle,
                        subtitle = if (highPerformanceMode) {
                            stringResource(R.string.high_performance_active, selectedPerformanceRefreshRate)
                        } else {
                            stringResource(R.string.high_performance_subtitle)
                        },
                        trailing = {
                            IosSwitch(
                                checked = highPerformanceMode,
                                onCheckedChange = { enabled ->
                                    if (enabled) {
                                        showPerformanceWarning = true
                                    } else {
                                        AppSettings.setHighPerformanceMode(false)
                                    }
                                },
                            )
                        },
                        onClick = {
                            if (highPerformanceMode) {
                                AppSettings.setHighPerformanceMode(false)
                            } else {
                                showPerformanceWarning = true
                            }
                        },
                    )
                }
                if (highPerformanceMode) {
                    val refreshRateTitle = stringResource(R.string.refresh_rate)
                    row(refreshRateTitle, "performance", "hz", "frame rate") {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = ROW_INSET, vertical = 14.dp),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Icon(SfIcons.Performance, contentDescription = null, tint = MaterialTheme.colorScheme.onBackground, modifier = Modifier.size(ICON_SIZE))
                                Spacer(Modifier.width(ICON_GAP))
                                Text(
                                    text = refreshRateTitle,
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = MaterialTheme.colorScheme.onBackground,
                                    modifier = Modifier.weight(1f),
                                )
                                Text(
                                    text = "$selectedPerformanceRefreshRate Hz",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            Spacer(Modifier.height(12.dp))
                            SegmentedControl(
                                options = supportedRefreshRates.map { "$it Hz" },
                                selectedIndex = supportedRefreshRates.indexOf(selectedPerformanceRefreshRate),
                                onSelect = { index ->
                                    AppSettings.setPerformanceRefreshRate(supportedRefreshRates[index])
                                },
                            )
                        }
                    }
                }
                val debugLoggingTitle = "Debug Logging"
                val toggleDebugLogging: (Boolean) -> Unit = { enabled ->
                    if (enabled) {
                        OchordApplication.resetDebugLog(context)
                        AppSettings.setDebugLoggingEnabled(true)
                    } else {
                        AppSettings.setDebugLoggingEnabled(false)
                        OchordApplication.shareDebugLogFile(context)
                    }
                }
                row(debugLoggingTitle, "debug", "log", "logging", "report", "file", "share", "diagnostic") {
                    SettingsRow(
                        icon = SfIcons.Bug,
                        title = debugLoggingTitle,
                        subtitle = stringResource(R.string.ochord_pref_36),
                        trailing = {
                            IosSwitch(
                                checked = debugLoggingEnabled,
                                onCheckedChange = toggleDebugLogging,
                            )
                        },
                        onClick = { toggleDebugLogging(!debugLoggingEnabled) },
                    )
                }
            }
        }

        if (shows(SettingsCategory.LANGUAGE_AND_LOCATION)) SearchableSettingsGroup(
            search,
            header = "Language & Location",
        ) {
            val currentLangTag = AppCompatDelegate.getApplicationLocales().get(0)?.toLanguageTag() ?: "en"
            val currentLangName = stringResource(languageDisplayNameRes(currentLangTag))
            val appLangTitle = "App Language"
            row(appLangTitle, "language", "locale", "english", "translation") {
                SettingsRow(
                    icon = SfIcons.Language,
                    title = appLangTitle,
                    subtitle = currentLangName,
                    onClick = onAppLanguage,
                )
            }
            val countryTitle = "Country"
            val countryLabel = if (contentCountry.isBlank()) {
                "Automatic"
            } else {
                COUNTRY_OPTIONS.firstOrNull { it.first == contentCountry }?.second ?: contentCountry
            }
            row(countryTitle, "country", "region", "location", "charts", "recommendations") {
                SettingsRow(
                    icon = Icons.Rounded.Language,
                    title = countryTitle,
                    subtitle = stringResource(R.string.ochord_pref_37),
                    value = countryLabel,
                    onClick = { showCountryDialog = true },
                )
            }
        }

        // Read after every group above has had its turn at the query, which is
        // what makes this an accurate "nothing here" rather than a guess.
        if (searching && !search.anyMatch) {
            MessageState(stringResource(R.string.settings_search_empty, searchQuery))
        }

        // Dial-style Ochord colophon at the bottom of the main Settings page.
        if (section == null && searchQuery.isBlank()) {
            OchordSettingsFooter(
                version = version,
                updateVersion = updateNoticeVersion,
                onUpdateClick = onUpdateClick,
                onOpenGitHub = { uriHandler.openUri("https://github.com/moaajib/OCHORD") },
                onViewLicense = { showLicenseDialog = true },
                onViewCredits = { showCreditsDialog = true },
                onJoinDiscord = { uriHandler.openUri("https://discord.gg/gCgmFUJWJ5") },
                onBuyCoffee = { uriHandler.openUri("https://buymeacoffee.com/aajib") },
                onDonate = { uriHandler.openUri("https://pages.razorpay.com/fundforacamerabyaajib") },
            )
        }
    }

    if (showCountryDialog) {
        AlertDialog(modifier = com.music.ochord.ui.components.modalGlass(), containerColor = androidx.compose.ui.graphics.Color.Transparent,
            onDismissRequest = { showCountryDialog = false },
            title = { Text("Country") },
            text = {
                Column(
                    modifier = Modifier
                        .heightIn(max = 360.dp)
                        .verticalScroll(rememberScrollState()),
                ) {
                    COUNTRY_OPTIONS.forEach { (code, name) ->
                        val selected = contentCountry == code
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    AppSettings.setContentCountry(code)
                                    showCountryDialog = false
                                }
                                .padding(vertical = 12.dp, horizontal = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = name,
                                style = MaterialTheme.typography.bodyLarge,
                                modifier = Modifier.weight(1f),
                            )
                            if (selected) {
                                Icon(
                                    imageVector = SfIcons.Check,
                                    contentDescription = null,
                                    tint = com.music.ochord.ui.theme.LocalAccentColor.current,
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                OchordTextButton(onClick = { showCountryDialog = false }) {
                    Text(stringResource(R.string.cancel))
                }
            },
        )
    }

    if (showTranslationLangDialog) {
        AlertDialog(modifier = com.music.ochord.ui.components.modalGlass(), containerColor = androidx.compose.ui.graphics.Color.Transparent,
            onDismissRequest = { showTranslationLangDialog = false },
            title = { Text("Translation language") },
            text = {
                Column(
                    modifier = Modifier
                        .heightIn(max = 360.dp)
                        .verticalScroll(rememberScrollState()),
                ) {
                    val options = listOf("" to "Follows the app language") +
                        SUPPORTED_LANGUAGES.map { it.tag to stringResource(it.nameRes) }
                    options.forEach { (tag, label) ->
                        val selected = lyricsTranslationLanguage == tag
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    AppSettings.setLyricsTranslationLanguage(tag)
                                    showTranslationLangDialog = false
                                }
                                .padding(vertical = 12.dp, horizontal = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.bodyLarge,
                                modifier = Modifier.weight(1f),
                            )
                            if (selected) {
                                Icon(
                                    imageVector = SfIcons.Check,
                                    contentDescription = null,
                                    tint = com.music.ochord.ui.theme.LocalAccentColor.current,
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                OchordTextButton(onClick = { showTranslationLangDialog = false }) {
                    Text(stringResource(R.string.cancel))
                }
            },
        )
    }

    if (showLicenseDialog) {
        AlertDialog(modifier = com.music.ochord.ui.components.modalGlass(), containerColor = androidx.compose.ui.graphics.Color.Transparent,
            onDismissRequest = { showLicenseDialog = false },
            title = { Text("GNU GPL v3.0 License") },
            text = {
                Text(
                    text = "OCHORD is free software distributed under the GNU General Public License v3.0.\n\n" +
                        "You may copy, modify, and redistribute it under the terms of the GPL v3.0, with no warranty. " +
                        "Source code and full license text are available at https://github.com/moaajib/OCHORD.",
                    style = MaterialTheme.typography.bodyMedium,
                )
            },
            confirmButton = {
                OchordTextButton(onClick = {
                    showLicenseDialog = false
                    uriHandler.openUri("https://www.gnu.org/licenses/gpl-3.0.en.html")
                }) {
                    Text("Open GPL v3.0")
                }
            },
            dismissButton = {
                OchordTextButton(onClick = { showLicenseDialog = false }) {
                    Text(stringResource(R.string.close))
                }
            },
        )
    }

    if (showCreditsDialog) {
        AlertDialog(modifier = com.music.ochord.ui.components.modalGlass(), containerColor = androidx.compose.ui.graphics.Color.Transparent,
            onDismissRequest = { showCreditsDialog = false },
            title = { Text("Credits & Notices") },
            text = {
                Text(
                    text = "OCHORD — Maintained by Mohammad Aajib (moaajib).\n\n" +
                        "Forked from BitChord (GNU GPL v3.0) with custom performance, library, navigation, and audio-only Android enhancements.\n\n" +
                        "Built with Jetpack Compose, Media3 / ExoPlayer, OkHttp, Ktor, Coil, Haze, and Material Symbols.",
                    style = MaterialTheme.typography.bodyMedium,
                )
            },
            confirmButton = {
                OchordTextButton(onClick = { showCreditsDialog = false }) {
                    Text(stringResource(R.string.close))
                }
            },
        )
    }

    clearCategory?.let { index ->
        AlertDialog(onDismissRequest = { clearCategory = null },
            title = { Text(if (index == -1) "Clear all cache?" else "Clear " + CacheStorage.names[index].lowercase() + "?") },
            text = { Text("Offline music is kept. Cached translations are removed when you clear all cache. Active playback may recreate files.") },
            confirmButton = {
                OchordTextButton(onClick = {
                    clearCategory = null
                    measuring = true
                    backupScope.launch {
                        try {
                            val message = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                                CacheStorage.clear(context, index)
                            }
                            Toast.makeText(context, message, Toast.LENGTH_LONG).show()
                        } finally { measuring = false }
                    }
                }) { Text(stringResource(R.string.clear)) }
            },
            dismissButton = {
                OchordTextButton(onClick = { clearCategory = null }) { Text(stringResource(R.string.cancel)) }
            })
    }

    // Asked before the picker opens rather than after a file is chosen: the
    // thing being confirmed is that this device's own history is about to be
    // thrown away, and that is true whichever file gets picked.
    if (confirmImport) {
        AlertDialog(modifier = com.music.ochord.ui.components.modalGlass(), containerColor = androidx.compose.ui.graphics.Color.Transparent,
            onDismissRequest = { confirmImport = false },
            title = { Text(stringResource(R.string.import_backup_title)) },
            text = {
                Text(stringResource(R.string.import_backup_warning))
            },
            confirmButton = {
                OchordTextButton(onClick = {
                    confirmImport = false
                    importPicker.launch(arrayOf("application/json", "text/plain", "*/*"))
                }) {
                    Text(stringResource(R.string.choose_file))
                }
            },
            dismissButton = {
                OchordTextButton(onClick = { confirmImport = false }) {
                    Text(stringResource(R.string.cancel))
                }
            },
        )
    }

    if (showPerformanceWarning) {
        AlertDialog(modifier = com.music.ochord.ui.components.modalGlass(), containerColor = androidx.compose.ui.graphics.Color.Transparent,
            onDismissRequest = { showPerformanceWarning = false },
            title = { Text(stringResource(R.string.high_performance_before_enabling)) },
            text = { Text(stringResource(R.string.high_performance_battery_warning)) },
            confirmButton = {
                OchordTextButton(
                    onClick = {
                        showPerformanceWarning = false
                        val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                            data = Uri.fromParts("package", context.packageName, null)
                        }
                        val settingsIntent = intent.takeIf {
                            it.resolveActivity(context.packageManager) != null
                        } ?: Intent(Settings.ACTION_SETTINGS)
                        batterySettingsLauncher.launch(settingsIntent)
                    },
                ) {
                    Text(stringResource(R.string.open_battery_settings))
                }
            },
            dismissButton = {
                OchordTextButton(onClick = { showPerformanceWarning = false }) {
                    Text(stringResource(R.string.cancel))
                }
            },
        )
    }

    if (showPerformanceConfirmation) {
        AlertDialog(modifier = com.music.ochord.ui.components.modalGlass(), containerColor = androidx.compose.ui.graphics.Color.Transparent,
            onDismissRequest = { showPerformanceConfirmation = false },
            title = { Text(stringResource(R.string.enable_high_performance_title)) },
            text = { Text(stringResource(R.string.enable_high_performance_confirmation)) },
            confirmButton = {
                OchordTextButton(
                    onClick = {
                        showPerformanceConfirmation = false
                        AppSettings.setHighPerformanceMode(true)
                    },
                ) {
                    Text(stringResource(R.string.enable))
                }
            },
            dismissButton = {
                OchordTextButton(onClick = { showPerformanceConfirmation = false }) {
                    Text(stringResource(R.string.not_yet))
                }
            },
        )
    }

    if (showListenBrainzTokenDialog) {
        var tokenInput by remember { mutableStateOf(listenBrainzToken) }
        AlertDialog(modifier = com.music.ochord.ui.components.modalGlass(), containerColor = androidx.compose.ui.graphics.Color.Transparent,
            onDismissRequest = { showListenBrainzTokenDialog = false },
            title = { Text(stringResource(R.string.listenbrainz_token)) },
            text = {
                OutlinedTextField(
                    value = tokenInput,
                    onValueChange = { tokenInput = it },
                    label = { Text(stringResource(R.string.api_token)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
            },
            confirmButton = {
                OchordTextButton(onClick = {
                    AppSettings.setListenBrainzToken(tokenInput.trim())
                    showListenBrainzTokenDialog = false
                }) {
                    Text(stringResource(R.string.save))
                }
            },
            dismissButton = {
                OchordTextButton(onClick = { showListenBrainzTokenDialog = false }) {
                    Text(stringResource(R.string.cancel))
                }
            },
        )
    }
}

/** "3 months of listening" — the unit a backup is actually measured in. */
internal fun Context.countOfMonths(months: Int): String = if (months == 0) {
    getString(R.string.no_listening_history)
} else {
    resources.getQuantityString(R.plurals.listening_month_count, months, months)
}

@Composable
private fun AudioQuality.localizedLabel(): String = when (this) {
    AudioQuality.LOW -> stringResource(R.string.low)
    AudioQuality.MEDIUM -> stringResource(R.string.medium)
    AudioQuality.HIGH -> stringResource(R.string.high)
    AudioQuality.LOSSLESS -> stringResource(R.string.lossless)
    AudioQuality.HI_RES_LOSSLESS -> "Hi-Res Lossless"
}

@Composable
private fun DownloadQuality.localizedLabel(): String = when (this) {
    DownloadQuality.STANDARD -> stringResource(R.string.standard)
    DownloadQuality.HIGH -> stringResource(R.string.high)
    DownloadQuality.LOSSLESS -> stringResource(R.string.lossless)
    DownloadQuality.HI_RES_LOSSLESS -> "Hi-Res Lossless"
}

@Composable
@OptIn(ExperimentalMaterial3Api::class)
private fun ThinSettingsSliderRow(
    title: String,
    valueText: String,
    value: Float,
    onValueChange: (Float) -> Unit,
    valueRange: ClosedFloatingPointRange<Float>,
    onReset: (() -> Unit)? = null,
) {
    val activeColor = com.music.ochord.ui.theme.LocalAccentColor.current
    val inactiveColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.16f)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = ROW_INSET, end = ROW_INSET, top = 12.dp, bottom = 10.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Icon(SfIcons.Sliders, null, Modifier.size(ICON_SIZE), tint = MaterialTheme.colorScheme.onSurface)
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.weight(1f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (onReset != null) {
                Text(
                    text = "Reset",
                    style = MaterialTheme.typography.labelMedium,
                    color = activeColor,
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .clickable(onClick = onReset)
                        .padding(horizontal = 6.dp, vertical = 2.dp),
                )
            }
            Text(
                text = valueText,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
            )
        }
        Spacer(Modifier.height(4.dp))
        androidx.compose.material3.Slider(
            value = value,
            onValueChange = onValueChange,
            valueRange = valueRange,
            thumb = {
                Box(
                    Modifier
                        .size(20.dp)
                        .clip(CircleShape)
                        .background(Color.White),
                )
            },
            track = { state ->
                val frac = ((state.value - valueRange.start) / (valueRange.endInclusive - valueRange.start))
                    .coerceIn(0f, 1f)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(3.dp)
                        .clip(CircleShape)
                        .background(inactiveColor),
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(frac)
                            .height(3.dp)
                            .clip(CircleShape)
                            .background(activeColor),
                    )
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(32.dp),
        )
    }
}

@Composable
private fun ThemeMode.localizedLabel(): String = stringResource(
    when (this) {
        ThemeMode.SYSTEM -> R.string.system
        ThemeMode.LIGHT -> R.string.light
        ThemeMode.DARK -> R.string.dark
        ThemeMode.AMOLED -> R.string.amoled
    },
)

@Composable
private fun PlayerTheme.localizedLabel(): String = when (this) {
    PlayerTheme.DEFAULT -> "Artwork Mesh"
    PlayerTheme.LEGACY -> "Ambient Blobs"
    PlayerTheme.SIMPLE -> "Blurred Cover"
    PlayerTheme.APPLE_DYNAMIC -> "Apple Dynamic"
    PlayerTheme.DOMINANT_WASH -> "Dominant Wash"
    PlayerTheme.LIGHT_ADAPTIVE -> "Light Adaptive"
    PlayerTheme.VIBRANT_VIVID -> "Vibrant Vivid"
    PlayerTheme.CINEMA_VIGNETTE -> stringResource(R.string.cover_title_cinema_vignette)
    PlayerTheme.RADIAL_SPOTLIGHT -> stringResource(R.string.cover_title_radial_spotlight)
    PlayerTheme.SPECTRUM -> stringResource(R.string.cover_title_spectrum)
}

@Composable
private fun PlayerTheme.description(): String = when (this) {
    PlayerTheme.DEFAULT -> "Classic smooth seam-anchored mesh from the cover art"
    PlayerTheme.LEGACY -> "Classic four soft drifting colour blobs behind the player"
    PlayerTheme.SIMPLE -> "Classic blurred cover art with a clean dark scrim"
    PlayerTheme.APPLE_DYNAMIC -> "Clean multi-angle dynamic colour gradient matching the cover"
    PlayerTheme.DOMINANT_WASH -> "Smooth plain-colour gradient from the cover's dominant colour"
    PlayerTheme.LIGHT_ADAPTIVE -> "Soft luminous gradient adapted from the cover's lighter tones"
    PlayerTheme.VIBRANT_VIVID -> "Richer, brighter smooth gradient keeping natural colour balance"
    PlayerTheme.CINEMA_VIGNETTE -> stringResource(R.string.cover_detail_cinema_vignette)
    PlayerTheme.RADIAL_SPOTLIGHT -> stringResource(R.string.cover_detail_radial_spotlight)
    PlayerTheme.SPECTRUM -> stringResource(R.string.cover_detail_spectrum)
}

@Composable
private fun AppFont.localizedLabel(): String = when (this) {
    AppFont.DEFAULT -> stringResource(R.string.font_default)
    AppFont.LEGACY -> stringResource(R.string.font_legacy)
    AppFont.SYSTEM -> stringResource(R.string.system)
    AppFont.SERIF -> "Serif"
    AppFont.MONOSPACE -> "Monospace"
    AppFont.VAZIRMATN -> "Vazirmatn"
}

@Composable
private fun AppFont.description(): String = when (this) {
    AppFont.DEFAULT -> stringResource(R.string.font_default_subtitle)
    AppFont.LEGACY -> stringResource(R.string.font_legacy_subtitle)
    AppFont.SYSTEM -> "Android"
    else -> localizedLabel()
}

/**
 * Hands the device's own effect panel this app's audio session.
 *
 * Shared with [EqualizerScreen], which offers the same escape hatch a second
 * time next to the equaliser it might be an alternative to.
 */
internal fun openEqualizer(context: Context, sessionId: Int) {
    val intent = Intent(AudioEffect.ACTION_DISPLAY_AUDIO_EFFECT_CONTROL_PANEL).apply {
        putExtra(AudioEffect.EXTRA_AUDIO_SESSION, sessionId)
        putExtra(AudioEffect.EXTRA_PACKAGE_NAME, context.packageName)
        putExtra(AudioEffect.EXTRA_CONTENT_TYPE, AudioEffect.CONTENT_TYPE_MUSIC)
    }
    runCatching { context.startActivity(intent) }.onFailure {
        Toast.makeText(context, context.getString(R.string.no_equalizer), Toast.LENGTH_SHORT).show()
    }
}



/** Who you're signed in as, straight from YouTube Music's account menu. */
@Composable
internal fun AccountCard(
    signedIn: Boolean,
    account: Account?,
    onSignIn: () -> Unit,
    onClick: (() -> Unit)? = null,
    /** Sits inside a [SettingsGroup] that already supplies the card, so draws none of its own. */
    grouped: Boolean = false,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .then(
                if (grouped) {
                    Modifier
                } else {
                    Modifier
                        .padding(horizontal = GROUP_INSET)
                        .then(com.music.ochord.ui.components.settingsGlass(GroupShape))
                },
            )
            .then(
                when {
                    signedIn && onClick != null -> Modifier.clickable(onClick = onClick)
                    !signedIn -> Modifier.clickable(onClick = onSignIn)
                    else -> Modifier
                },
            )
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (account?.thumbnailUrl != null) {
            AsyncImage(
                model = account.thumbnailUrl,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.size(52.dp).clip(CircleShape).thumbnailBorder(CircleShape),
            )
        } else {
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.outline),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    SfIcons.Person,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Text(
                text = account?.name
                    ?: stringResource(if (signedIn) R.string.signed_in else R.string.not_signed_in),
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = account?.email?.takeIf { it.isNotBlank() }
                    ?: stringResource(
                        if (signedIn) R.string.youtube_music_account else R.string.tap_to_sign_in_google,
                    ),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        if (!signedIn) {
            Spacer(Modifier.width(8.dp))
            Chevron()
        }
    }
}

/**
 * A setting the bit-perfect output bypasses, faded and closed to touch while
 * that output is ready. With the mode on but its DAC unplugged the setting
 * works, and looks it.
 *
 * Only the touches that would change something are taken, so the page still
 * scrolls when a swipe starts on one of these rows: the press and the
 * release (no ripple, no click, no switch flip) and a sideways drag (no
 * slider). A vertical drag is left alone, and the list's scrolling still
 * starts from a press that was taken, so it scrolls as from any other row.
 */
@Composable
private fun BypassedByBitPerfect(bypassed: Boolean, content: @Composable () -> Unit) {
    val alpha by animateFloatAsState(if (bypassed) 0.38f else 1f, label = "bypassed")
    // A Column, not a Box: a row can be several stacked pieces (a title row
    // and its control), and a Box would draw them over one another.
    Column(
        Modifier
            .alpha(alpha)
            .then(
                if (bypassed) {
                    Modifier.pointerInput(Unit) {
                        awaitEachGesture {
                            awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial).consume()
                            var sideways: Boolean? = null
                            var travel = Offset.Zero
                            do {
                                val event = awaitPointerEvent(PointerEventPass.Initial)
                                event.changes.forEach { change ->
                                    when {
                                        change.changedToUpIgnoreConsumed() -> change.consume()
                                        change.positionChanged() -> {
                                            travel += change.positionChange()
                                            if (sideways == null && travel.getDistance() > viewConfiguration.touchSlop / 2) {
                                                sideways = abs(travel.x) > abs(travel.y)
                                            }
                                            if (sideways == true) change.consume()
                                        }
                                    }
                                }
                            } while (event.changes.any { it.pressed })
                        }
                    }
                } else {
                    Modifier
                },
            ),
    ) {
        content()
    }
}

@Composable
private fun BitPerfectMode.localizedLabel(): String = stringResource(
    when (this) {
        BitPerfectMode.OFF -> R.string.off
        BitPerfectMode.USB_ANDROID -> R.string.bit_perfect_mode_usb_android
        BitPerfectMode.DAP_EXCLUSIVE -> R.string.bit_perfect_mode_dap_exclusive
        BitPerfectMode.USB_DIRECT -> R.string.bit_perfect_mode_usb_direct
    },
)

/** Whether this phone can use [this] at all, independent of what is plugged in. */
private val BitPerfectMode.isSupported: Boolean
    get() = when (this) {
        BitPerfectMode.OFF -> true
        BitPerfectMode.USB_ANDROID -> Build.VERSION.SDK_INT >= 34
        BitPerfectMode.DAP_EXCLUSIVE -> Build.VERSION.SDK_INT >= 27
        BitPerfectMode.USB_DIRECT -> true
    }

@Composable
private fun BitPerfectMode.description(): String = stringResource(
    when {
        this == BitPerfectMode.USB_ANDROID && !isSupported -> R.string.bit_perfect_requires_android_14
        this == BitPerfectMode.DAP_EXCLUSIVE && !isSupported -> R.string.bit_perfect_requires_android_8_1
        this == BitPerfectMode.OFF -> R.string.bit_perfect_mode_off_subtitle
        this == BitPerfectMode.USB_ANDROID -> R.string.bit_perfect_mode_usb_android_subtitle
        this == BitPerfectMode.USB_DIRECT -> R.string.bit_perfect_mode_usb_direct_subtitle
        else -> R.string.bit_perfect_mode_dap_exclusive_subtitle
    },
)

/**
 * What the exclusive output is doing now, rather than what was asked of it:
 * a mode can be on while the playing track still goes through the mixer.
 */
@Composable
private fun bitPerfectSubtitle(mode: BitPerfectMode, status: BitPerfectOutput.Status): String = when {
    mode == BitPerfectMode.OFF || !mode.isSupported -> mode.description()
    status.active && status.dacLimited -> stringResource(
        R.string.bit_perfect_status_dac_limited,
        status.deviceName.orEmpty(),
        "%.1f".format(status.sampleRateHz / 1000.0),
        status.outputBits,
    )
    status.active && !status.exact -> stringResource(
        R.string.bit_perfect_status_inexact,
        status.deviceName.orEmpty(),
    )
    status.active -> stringResource(
        R.string.bit_perfect_status_active,
        status.deviceName.orEmpty(),
        "%.1f".format(status.sampleRateHz / 1000.0),
        status.outputBits,
    )
    status.fallbackReason != null -> stringResource(R.string.bit_perfect_status_unavailable, status.fallbackReason)
    else -> stringResource(R.string.bit_perfect_status_waiting)
}

// ---- Building blocks --------------------------------------------------------

internal val GroupShape = RoundedCornerShape(14.dp)
internal val GROUP_INSET = 16.dp
internal val ROW_INSET = 16.dp
internal val ICON_SIZE = 22.dp
internal val ICON_GAP = 14.dp

/** Where a row's text starts — dividers are inset to match, as on iOS. */
internal val TEXT_INSET = ROW_INSET + ICON_SIZE + ICON_GAP

/**
 * What is typed into the field under the Settings title, and whether anything
 * on the screen has answered to it.
 *
 * A blank query matches everything, so the screen with the field untouched is
 * the screen as it was before there was a field. Rows ask [matches] as they
 * are composed; the empty state at the foot of the list reads [anyMatch] after
 * every group has had its turn, which is why this is made fresh on each pass
 * rather than remembered.
 */
private class SettingsSearch(
    query: String,
    /** Drawing one category's page rather than the main one: its top bar names it. */
    val inPage: Boolean = false,
) {
    // Trimmed, because a trailing space is a typo rather than a search for
    // something ending in one — and on a phone keyboard it is one keystroke
    // away from every word typed.
    private val needle = query.trim()

    var anyMatch = false
        private set

    fun matches(vararg keywords: String?): Boolean {
        val hit = needle.isEmpty() ||
            keywords.any { it?.contains(needle, ignoreCase = true) == true }
        if (hit) anyMatch = true
        return hit
    }
}

/** Collects the rows of one group that survived the search. */
private class SettingsGroupScope(
    private val search: SettingsSearch,
    private val header: String?,
) {
    class Entry(val divided: Boolean, val content: @Composable () -> Unit)

    val entries = mutableListOf<Entry>()

    /**
     * One searchable setting. [keywords] is everything somebody might type
     * looking for it: its title at least, plus whatever its subtitle or the
     * controls under it say that the title doesn't — "Spotify", say, for the
     * canvas link that lives under Animated cover art.
     *
     * [divided] is false for the rows drawn as part of the row above them
     * rather than as settings in their own right, so they keep hugging their
     * parent when both survive the filter.
     */
    fun row(
        vararg keywords: String?,
        divided: Boolean = true,
        content: @Composable () -> Unit,
    ) {
        // The header counts for every row beneath it: searching "playback"
        // should turn up the playback group entire, not nothing at all.
        if (search.matches(header, *keywords)) entries += Entry(divided, content)
    }
}

/**
 * A [SettingsGroup] whose rows are filtered by the search field, and which
 * takes itself off the screen when none of them are left. Dividers fall
 * between the rows that survived rather than around the gaps left by the ones
 * that didn't, so a filtered card is indistinguishable from a hand-written one.
 *
 * Inline so [content] is not a restartable lambda of its own. It only collects
 * rows into [SettingsGroupScope.entries], and drawing them happens here: as its
 * own recompose scope, a setting it reads — Automix hiding the crossfade
 * slider, say — re-ran it alone, filling a list nothing redrew, and the row
 * only came or went whenever something else recomposed the screen.
 */
@Composable
private inline fun SearchableSettingsGroup(
    search: SettingsSearch,
    header: String? = null,
    footer: String? = null,
    topSpacing: Dp = 26.dp,
    suppressHeaderWhenInPage: Boolean = true,
    content: @Composable SettingsGroupScope.() -> Unit,
) {
    val scope = SettingsGroupScope(search, header)
    scope.content()
    if (scope.entries.isEmpty()) return
    // A category's page is titled by its large heading; the header over its
    // first card would only say the same word again. Secondary cards inside
    // the same page opt out so they keep their section header and spacing.
    val inPageHeader = suppressHeaderWhenInPage && header != null && search.inPage
    SettingsGroup(
        header = header.takeUnless { inPageHeader },
        footer = footer,
        topSpacing = if (inPageHeader) 0.dp else topSpacing,
    ) {
        scope.entries.forEachIndexed { index, entry ->
            when {
                index > 0 && entry.divided -> RowDivider()
                // An undivided row is drawn tight to the top because something
                // it belongs to is usually above it. Filtered down to itself it
                // has nothing to sit under, so it is given that room back.
                index == 0 && !entry.divided -> Spacer(Modifier.height(10.dp))
            }
            CompositionLocalProvider(LocalSubRowStandalone provides entry.divided) {
                entry.content()
            }
        }
    }
}

/**
 * The large heading a Settings page leads with, under the bar's own small one —
 * the main page's "Settings", and every page opened from it.
 */
@Composable
internal fun SettingsPageTitle(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.displayLarge,
        color = MaterialTheme.colorScheme.onBackground,
        modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 14.dp),
    )
}

/**
 * One inset card of rows, with an uppercase header above and an optional
 * plain-language [footer] below. Rows are separated by [RowDivider].
 */
@Composable
internal fun SettingsGroup(
    header: String? = null,
    footer: String? = null,
    /** Room above the card, where there is no [header] to provide it. */
    topSpacing: Dp = 26.dp,
    content: @Composable () -> Unit,
) {
    if (header != null) {
        Text(
            text = header.uppercase(Locale.ROOT),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(
                start = GROUP_INSET + 16.dp,
                end = GROUP_INSET,
                top = 30.dp,
                bottom = 8.dp,
            ),
        )
    } else {
        Spacer(Modifier.height(topSpacing))
    }
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = GROUP_INSET)
            .then(com.music.ochord.ui.components.settingsGlass(GroupShape)),
    ) {
        content()
    }
    if (footer != null) {
        Text(
            text = footer,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(
                start = GROUP_INSET + 16.dp,
                end = GROUP_INSET + 4.dp,
                top = 8.dp,
            ),
        )
    }
}

@Composable
internal fun RowDivider() {
    HorizontalDivider(
        modifier = Modifier.padding(start = TEXT_INSET),
        thickness = 0.5.dp,
        color = MaterialTheme.colorScheme.outline,
    )
}

/**
 * A row's description with what tapping the row does set under it in
 * [actionColor] — for rows whose action is too long to sit on the right.
 */
@Composable
private fun SubtitleWithAction(
    subtitle: String,
    action: String,
    actionColor: Color = MaterialTheme.colorScheme.primary,
) {
    Text(
        text = subtitle,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        maxLines = 5,
    )
    Text(
        text = action,
        style = MaterialTheme.typography.bodyMedium,
        fontWeight = FontWeight.Medium,
        color = actionColor,
        modifier = Modifier.padding(top = 6.dp),
    )
}

/**
 * The standard row: glyph, title, optional subtitle, and on the right either
 * [trailing] (a switch, say) or the current [value] followed by a chevron.
 *
 * [iconPainter] is for the handful of rows whose glyph is a drawable rather
 * than a Material icon — the Dolby double-D, which is a mark and not something
 * to approximate with the nearest speaker outline. Exactly one of it and [icon]
 * is expected; the painter wins where both are given.
 *
 * [iconContent] takes the glyph's place outright — the account row's avatar —
 * and wins over both.
 */
@Composable
internal fun SettingsRow(
    icon: ImageVector? = null,
    title: String,
    subtitle: String? = null,
    subtitleContent: (@Composable () -> Unit)? = null,
    value: String? = null,
    badge: String? = null,
    enabled: Boolean = true,
    iconPainter: Painter? = null,
    iconContent: (@Composable () -> Unit)? = null,
    onClick: (() -> Unit)? = null,
    trailing: (@Composable () -> Unit)? = null,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .then(if (onClick != null && enabled) Modifier.clickable(onClick = onClick) else Modifier)
            .alpha(if (enabled) 1f else 0.45f)
            .heightIn(min = 58.dp)
            .padding(horizontal = ROW_INSET, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (iconContent != null) {
            iconContent()
        } else if (iconPainter != null) {
            Icon(
                painter = iconPainter,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.size(ICON_SIZE),
            )
        } else {
            Icon(
                imageVector = icon ?: SfIcons.Sliders,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.size(ICON_SIZE),
            )
        }
        Spacer(Modifier.width(ICON_GAP))
        Column(Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onBackground,
                    maxLines = Int.MAX_VALUE,
                    overflow = TextOverflow.Ellipsis,
                )
                if (badge != null) {
                    Spacer(Modifier.width(8.dp))
                    Badge(badge)
                }
            }
            if (subtitleContent != null) {
                subtitleContent()
            } else if (subtitle != null) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 5,
                )
            }
        }
        Spacer(Modifier.width(12.dp))
        if (trailing != null) {
            trailing()
        } else if (value != null || onClick != null) {
            if (value != null) {
                Text(
                    text = value,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                )
                Spacer(Modifier.width(4.dp))
            }
            Chevron()
        }
    }
}

/**
 * Whether the [SettingsSubRow] being drawn is a row of its own, under a
 * divider or at the top of its card, rather than hanging off the row above.
 * Set per row by [SearchableSettingsGroup], which knows which rows are divided.
 */
private val LocalSubRowStandalone = staticCompositionLocalOf { false }

/**
 * A toggle that reads as part of the option above it rather than a setting
 * of its own: no icon, no divider, and pulled up close against its parent
 * instead of getting the same breathing room a full [SettingsRow] gets.
 *
 * Also drawn as a plain toggle row of its own, under a divider. There it gets
 * the same gap above its title as below it, or the title sits on the line.
 */
@Composable
internal fun SettingsSubRow(
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    badge: String? = null,
    subtitle: String? = null,
    enabled: Boolean = true,
    indent: Dp = 0.dp,
    titleMaxLines: Int = Int.MAX_VALUE,
    subtitleEndPadding: Dp = 0.dp,
    icon: ImageVector = SfIcons.Tune,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(enabled = enabled) { onCheckedChange(!checked) }
            .alpha(if (enabled) 1f else 0.45f)
            .padding(
                start = ROW_INSET + indent,
                end = ROW_INSET,
                top = if (LocalSubRowStandalone.current) 10.dp else 0.dp,
                bottom = 10.dp,
            ),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(icon, null, Modifier.size(ICON_SIZE), tint = MaterialTheme.colorScheme.onBackground)
        Spacer(Modifier.width(ICON_GAP))
        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onBackground,
                    maxLines = titleMaxLines,
                    overflow = TextOverflow.Ellipsis,
                )
                if (badge != null) {
                    Spacer(Modifier.width(8.dp))
                    Badge(badge)
                }
            }
            if (subtitle != null) {
                Text(
                    text = subtitle,
                    modifier = Modifier.padding(end = subtitleEndPadding),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 5,
                )
            }
        }
        Spacer(Modifier.width(12.dp))
        IosSwitch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            enabled = enabled,
        )
    }
}

/** Marks the connection whose ceiling is actually in force right now. */
@Composable
internal fun Badge(text: String) {
    Text(
        text = text.uppercase(Locale.ROOT),
        style = MaterialTheme.typography.labelSmall,
        color = com.music.ochord.ui.theme.LocalAccentColor.current,
        modifier = Modifier
            .clip(RoundedCornerShape(5.dp))
            .background(com.music.ochord.ui.theme.LocalAccentColor.current.copy(alpha = 0.16f))
            .padding(horizontal = 6.dp, vertical = 2.dp),
    )
}

@Composable
internal fun Chevron() {
    Icon(
        SfIcons.ChevronRight,
        contentDescription = null,
        tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
        modifier = Modifier.size(20.dp),
    )
}

/** A continuous setting: label and current value on one line, track beneath. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun SliderRow(
    icon: ImageVector,
    title: String,
    value: String,
    sliderValue: Float,
    onSliderValue: (Float) -> Unit,
    valueRange: ClosedFloatingPointRange<Float>,
    steps: Int,
    subtitle: String? = null,
) {
    val colors = SliderDefaults.colors(
        thumbColor = com.music.ochord.ui.theme.LocalAccentColor.current,
        activeTrackColor = com.music.ochord.ui.theme.LocalAccentColor.current,
        inactiveTrackColor = MaterialTheme.colorScheme.outline,
    )
    Column(Modifier.padding(start = ROW_INSET, end = ROW_INSET, top = 12.dp, bottom = 4.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.size(ICON_SIZE),
            )
            Spacer(Modifier.width(ICON_GAP))
            Column(Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onBackground,
                )
                if (subtitle != null) {
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            Spacer(Modifier.width(12.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Slider(
            value = sliderValue,
            onValueChange = onSliderValue,
            valueRange = valueRange,
            steps = steps,
            colors = colors,
            // Bare track: the step ticks and the end-stop dot are noise when the
            // value is already spelled out on the line above.
            track = { state ->
                SliderDefaults.Track(
                    sliderState = state,
                    colors = colors,
                    drawStopIndicator = null,
                    drawTick = { _, _ -> },
                )
            },
            modifier = Modifier.padding(start = ICON_SIZE + ICON_GAP),
        )
    }
}

/** Sign out: centered, accent-coloured, no glyph — the shape of a real one. */
@Composable
internal fun DestructiveRow(
    label: String,
    enabled: Boolean = true,
    onClick: () -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(enabled = enabled, onClick = onClick)
            .padding(vertical = 15.dp),
        contentAlignment = Alignment.Center,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(SfIcons.Trash, null, Modifier.size(ICON_SIZE), tint = MaterialTheme.colorScheme.primary)
            Spacer(Modifier.width(ICON_GAP))
            Text(label, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.primary)
        }
    }
}

/**
 * Sliding pill selector, for the handful of settings with two or three states —
 * and the Search tab's source switcher. See [PillSegmentedControl].
 */
@Composable
internal fun SegmentedControl(
    options: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    disabled: Set<Int> = emptySet(),
) {
    PillSegmentedControl(options, selectedIndex, onSelect, modifier, enabled, disabled)
}

// ---- Pages ------------------------------------------------------------------

/**
 * The groups of Settings that are pages of their own, in the order the main
 * page lists them. Account, Listen Together and Audio quality aren't here:
 * they stay on the main page, where they always were.
 */
enum class SettingsCategory(@param:StringRes val title: Int) {
    DOWNLOADS(R.string.downloads),
    PLAYBACK(R.string.playback),
    CONTENT_PREFERENCES(R.string.content_preferences),
    PLAYER(R.string.player_settings),
    LYRICS(R.string.lyrics_settings),
    APPEARANCE(R.string.appearance),
    STORAGE_AND_LOCAL_MUSIC(R.string.storage_and_local_music),
    YOUR_DATA(R.string.your_data),
    CUSTOMISATIONS(R.string.customisations),
    MISCELLANEOUS(R.string.miscellaneous),
    LANGUAGE_AND_LOCATION(R.string.language_and_location),
    ;

    val icon: ImageVector
        get() = when (this) {
            DOWNLOADS -> SfIcons.Download
            PLAYBACK -> SfIcons.PlayCircle
            CONTENT_PREFERENCES -> SfIcons.Video
            PLAYER -> Icons.Rounded.Album
            LYRICS -> OchordIcons.Lyrics
            APPEARANCE -> SfIcons.Appearance
            STORAGE_AND_LOCAL_MUSIC -> SfIcons.Storage
            YOUR_DATA -> SfIcons.YourData
            CUSTOMISATIONS -> Icons.Rounded.Tune
            MISCELLANEOUS -> SfIcons.Miscellaneous
            LANGUAGE_AND_LOCATION -> SfIcons.Language
        }
}

private val COUNTRY_OPTIONS = listOf(
    "" to "Automatic",
    "IN" to "India",
    "US" to "United States",
    "GB" to "United Kingdom",
    "CA" to "Canada",
    "AU" to "Australia",
    "DE" to "Germany",
    "FR" to "France",
    "ES" to "Spain",
    "IT" to "Italy",
    "JP" to "Japan",
    "KR" to "South Korea",
    "BR" to "Brazil",
    "MX" to "Mexico",
    "ID" to "Indonesia",
    "PH" to "Philippines",
    "SG" to "Singapore",
    "AE" to "United Arab Emirates",
    "PK" to "Pakistan",
    "BD" to "Bangladesh",
    "NL" to "Netherlands",
    "SE" to "Sweden",
    "PL" to "Poland",
    "TR" to "Turkey",
)

@Composable
private fun OchordSettingsFooter(
    version: String,
    updateVersion: String?,
    onUpdateClick: (() -> Unit)?,
    onOpenGitHub: () -> Unit,
    onViewLicense: () -> Unit,
    onViewCredits: () -> Unit,
    onJoinDiscord: () -> Unit = {},
    onBuyCoffee: () -> Unit = {},
    onDonate: () -> Unit = {},
) {
    val muted = MaterialTheme.colorScheme.onSurfaceVariant
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Image(
                painter = composePainterResource(Res.drawable.ochord_silver_logo),
                contentDescription = null,
                contentScale = ContentScale.Fit,
                modifier = Modifier.size(30.dp),
            )
            Text(
                text = "OCHORD",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.W800,
                color = MaterialTheme.colorScheme.onBackground,
            )
        }
        Spacer(Modifier.height(10.dp))
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Text(
                text = "v$version",
                style = MaterialTheme.typography.bodySmall,
                color = muted,
            )
            Text("·", style = MaterialTheme.typography.bodySmall, color = muted)
            Text(
                text = "GitHub",
                style = MaterialTheme.typography.bodySmall.copy(textDecoration = TextDecoration.Underline),
                fontWeight = FontWeight.W600,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.clickable(onClick = onOpenGitHub),
            )
        }
        InlineUpdate(updateVersion, onUpdateClick)
        Spacer(Modifier.height(6.dp))
        Text(
            text = "OCHORD · Copyright © 2026 Mohammad Aajib",
            style = MaterialTheme.typography.labelSmall,
            color = muted,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(3.dp))
        Text(
            text = "Based on BitChord. Free software under the GNU GPL v3.0: you may copy, modify, and redistribute it under its terms, with no warranty.\nForks must preserve this attribution.",
            style = MaterialTheme.typography.labelSmall,
            color = muted,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(10.dp))
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text = "View License",
                style = MaterialTheme.typography.labelSmall.copy(textDecoration = TextDecoration.Underline),
                fontWeight = FontWeight.W600,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.clickable(onClick = onViewLicense),
            )
            Text("·", style = MaterialTheme.typography.labelSmall, color = muted)
            Text(
                text = "Credits & Notices",
                style = MaterialTheme.typography.labelSmall.copy(textDecoration = TextDecoration.Underline),
                fontWeight = FontWeight.W600,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.clickable(onClick = onViewCredits),
            )
        }
        Spacer(Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            FooterActionPill(Icons.Rounded.Groups, "Discord", muted, Modifier.weight(1f), onJoinDiscord)
            FooterActionPill(Icons.Rounded.LocalCafe, "Coffee", muted, Modifier.weight(1f), onBuyCoffee)
            FooterActionPill(Icons.Rounded.Favorite, "Donate", muted, Modifier.weight(1f), onDonate)
        }
    }
}

@Composable
private fun InlineUpdate(version: String?, onCheck: (() -> Unit)?) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val progress by AppUpdateChecker.download.collectAsStateWithLifecycle()
    var checking by remember { mutableStateOf(false) }
    var result by remember { mutableStateOf<String?>(null) }
    val state = progress
    val label = when {
        checking -> "Checking…"
        state is AppUpdateChecker.DownloadState.Downloading -> "Downloading · ${(state.fraction.coerceIn(0f, 1f) * 100).toInt()}%"
        state is AppUpdateChecker.DownloadState.Ready -> "Install update"
        result != null -> result!!
        state is AppUpdateChecker.DownloadState.Failed -> "Retry download"
        version != null -> "Get $version"
        else -> "Check updates"
    }
    val busy = checking || state is AppUpdateChecker.DownloadState.Downloading
    val accent = com.music.ochord.ui.theme.LocalAccentColor.current
    Spacer(Modifier.height(12.dp))
    androidx.compose.material3.Button(
        modifier = Modifier.height(46.dp).border(1.dp, accent.copy(alpha = .34f), CircleShape),
        shape = CircleShape,
        colors = androidx.compose.material3.ButtonDefaults.buttonColors(
            containerColor = androidx.compose.ui.graphics.lerp(MaterialTheme.colorScheme.surface, accent, .16f),
            contentColor = MaterialTheme.colorScheme.onSurface,
        ),
        elevation = androidx.compose.material3.ButtonDefaults.buttonElevation(defaultElevation = 3.dp, pressedElevation = 0.dp),
        enabled = !busy,
        onClick = {
            if (state is AppUpdateChecker.DownloadState.Ready) {
                AppUpdateChecker.installApk(context, state.file)
            } else {
                onCheck?.invoke()
                checking = true
                result = null
                scope.launch {
                    try {
                        AppUpdateChecker.check().fold(
                            onSuccess = { newer ->
                                when {
                                    !newer -> result = "Up to date"
                                    AppUpdateChecker.available.value?.apkUrl == null -> result = "No matching APK"
                                    else -> AppUpdateChecker.startDownload(context)
                                }
                            },
                            onFailure = { result = "Retry check" })
                    } finally { checking = false }
                }
            }
        }) {
        if (busy) {
            androidx.compose.material3.CircularProgressIndicator(Modifier.size(17.dp), color = accent, strokeWidth = 2.dp)
        } else {
            Icon(if (version != null || state is AppUpdateChecker.DownloadState.Ready) SfIcons.Download else SfIcons.Cached,
                null, Modifier.size(18.dp), tint = accent)
        }
        Spacer(Modifier.width(9.dp))
        Text(label, fontWeight = FontWeight.SemiBold, textAlign = TextAlign.Center)
    }
}

@Composable
private fun FooterActionPill(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    tint: Color,
    modifier: Modifier,
    onClick: () -> Unit,
) {
    Row(
        modifier = modifier
            .height(42.dp)
            .background(MaterialTheme.colorScheme.onSurface.copy(alpha = .06f), androidx.compose.foundation.shape.CircleShape)
            .clickable(onClick = onClick)
            .padding(horizontal = 4.dp, vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterHorizontally),
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(15.dp),
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.W600,
            color = tint,
            maxLines = 1,
        )
    }
}

/** The settings whose options are a page of their own — see [SettingsChoicePage]. */
enum class SettingsChoiceKind(@param:StringRes val title: Int) {
    AUDIO_QUALITY_WIFI(R.string.on_wifi),
    AUDIO_QUALITY_CELLULAR(R.string.on_mobile_data),
    DOWNLOAD_QUALITY(R.string.download_quality),
    BIT_PERFECT(R.string.bit_perfect_output),
    FONT(R.string.font),
    TYPOGRAPHY(R.string.title_studio_typography),
    PLAYER_THEME(R.string.player_theme),
    MINI_PLAYER_ART_STYLE(R.string.mini_player_art_style),
}

/** The main page's list of categories: a glyph and a name each, and a chevron into it. */
@Composable
private fun SettingsCategoryList(onOpen: (SettingsCategory) -> Unit) {
    val groups = listOf(
        R.string.activity_listening to listOf(SettingsCategory.PLAYBACK, SettingsCategory.PLAYER, SettingsCategory.LYRICS, SettingsCategory.CONTENT_PREFERENCES),
        R.string.personal to listOf(SettingsCategory.APPEARANCE, SettingsCategory.CUSTOMISATIONS),
        R.string.library to listOf(SettingsCategory.DOWNLOADS, SettingsCategory.STORAGE_AND_LOCAL_MUSIC, SettingsCategory.YOUR_DATA),
        R.string.system to listOf(SettingsCategory.LANGUAGE_AND_LOCATION, SettingsCategory.MISCELLANEOUS),
    )
    groups.forEach { (label, categories) ->
        SettingsGroup(header = stringResource(label)) {
            categories.forEachIndexed { index, category ->
                if (index > 0) RowDivider()
                SettingsRow(
                    icon = category.icon,
                    title = stringResource(category.title),
                    onClick = { onOpen(category) },
                )
            }
        }
    }
}

/**
 * One of [SettingsChoiceKind]'s settings as a page: its options in a card,
 * the one in force ticked, and what the choice is about in the footer. A pick
 * is saved at once and [onChosen] then leaves the page, as the drawer this
 * replaces closed on one.
 */
@Composable
fun SettingsChoicePage(
    choice: SettingsChoiceKind,
    onChosen: () -> Unit,
    /** Asks before a bit-perfect mode is turned on — see [SettingsScreen]. */
    onConfirmBitPerfect: (BitPerfectMode) -> Unit,
    contentPadding: PaddingValues,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(contentPadding),
    ) {
        SettingsPageTitle(stringResource(choice.title))
        when (choice) {
            SettingsChoiceKind.AUDIO_QUALITY_WIFI, SettingsChoiceKind.AUDIO_QUALITY_CELLULAR -> {
                val wifi = choice == SettingsChoiceKind.AUDIO_QUALITY_WIFI
                val wifiQuality by AppSettings.audioQualityWifi.collectAsStateWithLifecycle()
                val cellularQuality by AppSettings.audioQualityCellular.collectAsStateWithLifecycle()
                ChoiceGroup(
                    // Best first — the option most people want shouldn't be last.
                    options = AudioQuality.entries.reversed(),
                    selected = if (wifi) wifiQuality else cellularQuality,
                    label = { it.localizedLabel() },
                    detail = { stringResource(R.string.quality_hourly, it.detail, it.hourly) },
                    footer = stringResource(
                        R.string.audio_quality_connection,
                        stringResource(if (wifi) R.string.wifi else R.string.mobile_data).lowercase(Locale.getDefault()),
                    ),
                ) { quality ->
                    // Writes the one ceiling being edited and nothing else —
                    // which sources a rung consults is read per stream off the
                    // connection in force; see [AudioQuality.permits].
                    if (wifi) AppSettings.setAudioQualityWifi(quality) else AppSettings.setAudioQualityCellular(quality)
                    onChosen()
                }
            }

            // Priced per track rather than per hour, unlike the streaming
            // ceilings: a stream is paid for again on every replay, a download
            // once. Same list, different question.
            SettingsChoiceKind.DOWNLOAD_QUALITY -> {
                val selected by AppSettings.downloadQuality.collectAsStateWithLifecycle()
                ChoiceGroup(
                    options = DownloadQuality.entries.reversed(),
                    selected = selected,
                    label = { it.localizedLabel() },
                    detail = { stringResource(R.string.quality_per_track, it.detail, it.perTrack) },
                    footer = stringResource(R.string.download_quality_dialog_subtitle),
                ) { quality ->
                    AppSettings.setDownloadQuality(quality)
                    onChosen()
                }
            }

            SettingsChoiceKind.BIT_PERFECT -> {
                val selected by AppSettings.bitPerfectMode.collectAsStateWithLifecycle()
                ChoiceGroup(
                    options = BitPerfectMode.entries,
                    selected = selected,
                    label = { it.localizedLabel() },
                    detail = { it.description() },
                    footer = stringResource(R.string.bit_perfect_sheet_warning),
                    enabled = { it.isSupported },
                ) { mode ->
                    onChosen()
                    // Leaving the mode needs no warning; entering it hands
                    // volume to the DAC, at full scale.
                    if (mode == BitPerfectMode.OFF) AppSettings.setBitPerfectMode(mode) else onConfirmBitPerfect(mode)
                }
            }

            SettingsChoiceKind.TYPOGRAPHY -> FontTools()
            SettingsChoiceKind.FONT -> {
                val fontContext = LocalContext.current
                val customSelected = com.music.ochord.ui.theme.TitleStudio.state.picks[com.music.ochord.ui.theme.Area.UI] != null
                val selected by AppSettings.appFont.collectAsStateWithLifecycle()
                ChoiceGroup(
                    options = AppFont.entries,
                    selected = selected.takeUnless { customSelected },
                    label = { it.localizedLabel() },
                    detail = { "OCHORD  ·  Aa  0123" },
                    footer = stringResource(R.string.font_footer),
                ) { font ->
                    com.music.ochord.ui.theme.TitleStudio.choose(fontContext,com.music.ochord.ui.theme.Area.UI,null)
                    AppSettings.setAppFont(font)
                    onChosen()
                }
                FontTools(onlyApp = true)
            }

            SettingsChoiceKind.PLAYER_THEME -> {
                val selected by AppSettings.playerTheme.collectAsStateWithLifecycle()
                ChoiceGroup(
                    options = PlayerTheme.entries,
                    selected = selected,
                    label = { it.localizedLabel() },
                    detail = { it.description() },
                    footer = stringResource(R.string.ochord_pref_38),
                ) { theme ->
                    AppSettings.setPlayerTheme(theme)
                    onChosen()
                }
            }

            SettingsChoiceKind.MINI_PLAYER_ART_STYLE -> {
                val selected by AppSettings.miniPlayerArtStyle.collectAsStateWithLifecycle()
                ChoiceGroup(
                    options = MiniPlayerArtStyle.entries,
                    selected = selected,
                    label = { it.label },
                    detail = { style ->
                        when (style) {
                            MiniPlayerArtStyle.ROUNDED -> "Standard rounded corners matching list artwork"
                            MiniPlayerArtStyle.CIRCLE -> "Full circle — pairs great with Spinning Artwork"
                            MiniPlayerArtStyle.SQUIRCLE -> "Extra-soft Apple-style squircle corners"
                            MiniPlayerArtStyle.SHARP -> "Clean crisp square edges"
                            MiniPlayerArtStyle.SOFT_PILL -> "Soft rounded capsule corners"
                        }
                    },
                    footer = stringResource(R.string.ochord_pref_39),
                ) { style ->
                    AppSettings.setMiniPlayerArtStyle(style)
                    onChosen()
                }
            }
        }
        Spacer(Modifier.height(32.dp))
    }
}

/**
 * A card of options, one of them ticked: the body of every choice page. A
 * label and a dimmer line under it per option; [enabled] greys out the ones
 * this device can't take.
 */
@Composable
internal fun <T> ChoiceGroup(
    options: List<T>,
    selected: T?,
    label: @Composable (T) -> String,
    footer: String?,
    detail: (@Composable (T) -> String)? = null,
    enabled: (T) -> Boolean = { true },
    /** Set where the card is one of several on its page rather than the whole of it. */
    header: String? = null,
    onSelect: (T) -> Unit,
) {
    val haptics = LocalHapticFeedback.current
    // Every page it is the body of leads with its large heading — see
    // [SettingsPageTitle], whose own bottom padding is all the room it needs.
    SettingsGroup(header = header, footer = footer, topSpacing = 0.dp) {
        options.forEachIndexed { index, option ->
            if (index > 0) {
                HorizontalDivider(
                    modifier = Modifier.padding(start = ROW_INSET),
                    thickness = 0.5.dp,
                    color = MaterialTheme.colorScheme.outline,
                )
            }
            val available = enabled(option)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(enabled = available) {
                        if (HapticsSettings.enabled) {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        }
                        onSelect(option)
                    }
                    .alpha(if (available) 1f else 0.45f)
                    .heightIn(min = 58.dp)
                    .padding(horizontal = ROW_INSET, vertical = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(Modifier.weight(1f)) {
                    Text(
                        text = label(option),
                        style = if (option is AppFont) option.typography().bodyLarge else MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                    detail?.let {
                        Text(
                            text = it(option),
                            style = if (option is AppFont) option.typography().bodyMedium else MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                if (option == selected) {
                    Spacer(Modifier.width(12.dp))
                    Icon(
                        SfIcons.Check,
                        contentDescription = stringResource(R.string.selected),
                        tint = com.music.ochord.ui.theme.LocalAccentColor.current,
                        modifier = Modifier.size(20.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun TabMoveButton(title: String, up: Boolean, enabled: Boolean, move: () -> Unit) {
    androidx.compose.material3.IconButton(enabled = enabled, onClick = move) {
        val tint = MaterialTheme.colorScheme.onSurface
        Icon(
            if (up) Icons.Rounded.KeyboardArrowUp else Icons.Rounded.KeyboardArrowDown,
            contentDescription = "Move " + title + if (up) " up" else " down",
            tint = tint.copy(alpha = if (enabled) .9f else .25f),
            modifier = Modifier.size(34.dp).ochordButtonFace(tint.copy(alpha = .07f), tint).padding(5.dp),
        )
    }
}

@Composable private fun TabOrder() {
    val order by AppSettings.navOrder.collectAsStateWithLifecycle()
    val settings by AppSettings.navSettings.collectAsStateWithLifecycle()
    val home by AppSettings.showNavHome.collectAsStateWithLifecycle()
    val explore by AppSettings.showNavExplore.collectAsStateWithLifecycle()
    val radio by AppSettings.showNavRadio.collectAsStateWithLifecycle()
    val search by AppSettings.showNavSearch.collectAsStateWithLifecycle()
    val full = home && explore && radio && search
    val titles = listOf("Home","Explore","Radio","Library","Search","Settings")
    val icons = listOf(OchordIcons.Home, OchordIcons.TabExplore, OchordIcons.TabRadio, OchordIcons.TabLibrary, OchordIcons.TabSearch, SfIcons.Settings)
    var open by remember { mutableStateOf(false) }
    Column {
        SettingsRow(icon = SfIcons.Reorder, title = "Navigation order", value = if (open) "Done" else "Edit", onClick = { open = !open })
        if (open) order.forEachIndexed { i,id ->
            SettingsRow(icon = icons[id], title = titles[id], trailing = {
                Row {
                    TabMoveButton(titles[id], up = true, enabled = i > 0) { AppSettings.moveTab(i, -1) }
                    TabMoveButton(titles[id], up = false, enabled = i < order.lastIndex) { AppSettings.moveTab(i, 1) }
                }
            })
        }
        SettingsSubRow("Settings tab", settings && !full, { AppSettings.setOption("tabSettings",AppSettings.navSettings,it) },
            enabled = !full, icon = SfIcons.Settings, subtitle = if (full) "Hide a tab below to make room. Five tabs maximum." else "Open Settings from navigation.")
    }
}
