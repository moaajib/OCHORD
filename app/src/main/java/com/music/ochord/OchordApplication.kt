package com.music.ochord

import android.app.Application
import androidx.annotation.OptIn
import androidx.compose.ui.ComposeUiFlags
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.media3.common.util.UnstableApi
import androidx.compose.ui.platform.createLifecycleAwareWindowRecomposer
import coil3.ImageLoader
import coil3.PlatformContext
import coil3.SingletonImageLoader
import coil3.disk.DiskCache
import coil3.disk.directory
import coil3.memory.MemoryCache
import coil3.request.allowHardware
import coil3.request.crossfade
import coil3.svg.SvgDecoder
import coil3.network.okhttp.OkHttpNetworkFetcherFactory
import okhttp3.OkHttpClient
import com.music.ochord.auth.AuthStore
import com.music.ochord.data.DebugLog
import com.music.ochord.data.Http
import com.music.ochord.data.YouTubeThumbnailFallback
import androidx.appcompat.app.AppCompatDelegate
import com.music.ochord.ui.player.AndroidPlayerHost
import com.music.ochord.ui.player.PlayerPlatform
import com.music.ochord.data.canvas.CanvasCache
import com.music.ochord.data.smb.SmbCoverFetcher
import com.music.ochord.data.webdav.WebDavCoilAuth
import com.music.ochord.data.canvas.SpotifyToken
import com.music.ochord.data.spotify.SpotifyLibrary
import com.music.ochord.playback.AudioCache
import com.music.ochord.playback.LastPlayed
import com.music.ochord.playback.BoundedContextPersistence
import com.music.ochord.playback.OriginalVersion
import com.music.ochord.data.innertube.Innertube
import com.music.ochord.data.innertube.AndroidStreamHooks
import com.music.ochord.data.listentogether.ListenTogether
import com.music.ochord.data.scrobbling.LastFM
import com.music.ochord.data.scrobbling.ScrobbleRetry
import com.music.ochord.data.settings.AppSettings
import com.music.ochord.data.settings.SearchHistory
import com.music.ochord.data.sources.SourceRegistry
import com.music.ochord.data.stats.ArtistFacts
import com.music.ochord.data.stats.ListeningStats
import com.music.ochord.download.Downloads
import com.music.ochord.download.PlaylistSync
import androidx.work.Configuration
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlin.concurrent.thread

class OchordApplication : Application(), SingletonImageLoader.Factory, Configuration.Provider {

    init {
        // SLF4J (through Ktor) has no provider here and says so on System.err, which
        // R8's Log stripping cannot reach. Only errors from its own setup in a release
        // build. In the constructor, ahead of the content providers that can reach it first.
        if (!BuildConfig.DEBUG) System.setProperty("slf4j.internal.verbosity", "ERROR")
    }

    /** Asked for on first use rather than at launch; see [PlaylistSync.init]. */
    override val workManagerConfiguration: Configuration
        get() = Configuration.Builder().build()

    private var artworkCache: MemoryCache? = null
    override fun onTrimMemory(level: Int) {
        super.onTrimMemory(level)
        if (level >= 40 || level in 10..15) artworkCache?.clear()
    }

    @OptIn(UnstableApi::class)
    @kotlin.OptIn(ExperimentalComposeUiApi::class, androidx.compose.ui.InternalComposeUiApi::class)
    override fun onCreate() {
        super.onCreate()
        com.music.ochord.data.OchordPrefsMigration.run(this)
        val motion = com.music.ochord.ui.components.AppMotion
        motion.windowScaled = true
        val system = android.provider.Settings.Global.ANIMATOR_DURATION_SCALE
        fun readSpeed() = android.provider.Settings.Global.getFloat(contentResolver,system,1f)
        val scale = object : androidx.compose.ui.MotionDurationScale {
            @Volatile var os = readSpeed()
            override val scaleFactor: Float get() = os * motionMultiplier(motion.level.value)
        }
        playerScale = object : androidx.compose.ui.MotionDurationScale {
            override val scaleFactor: Float get() = scale.os * motionMultiplier(AppSettings.playerAnimationSpeed.value)
        }
        contentResolver.registerContentObserver(android.provider.Settings.Global.getUriFor(system),false,
            object : android.database.ContentObserver(android.os.Handler(mainLooper)) {
                override fun onChange(selfChange: Boolean) { scale.os = readSpeed() }
            })
        androidx.compose.ui.platform.WindowRecomposerPolicy.setFactory { root ->
            root.createLifecycleAwareWindowRecomposer(coroutineContext = scale)
        }
        // The player is drawn by the shared UI module; this is what it reads
        // underneath — settings, the Canvas decoder, outputs, the party.
        AndroidStreamHooks.installEarly()
        PlayerPlatform.install(AndroidPlayerHost(this))
        com.music.ochord.ui.AppUi.install(com.music.ochord.ui.AndroidAppUiHost)
        com.music.ochord.data.PlaylistCovers.init(this)
        // Android Phone/Tablet only: default app locale to English only when no per-app locale is set yet.
        if (AppCompatDelegate.getApplicationLocales().isEmpty) {
            AppCompatDelegate.setApplicationLocales(
                androidx.core.os.LocaleListCompat.forLanguageTags("en"),
            )
        }
        // Install DebugLog sink: always routes to logcat on debug builds, and
        // appends timestamped entries to cache/shared/ochord_debug.log when
        // Settings -> Miscellaneous -> Debug Logging is turned on.
        DebugLog.sink = DebugLog.Sink { level, tag, message, error ->
            if (BuildConfig.DEBUG) {
                when (level) {
                    'D' -> android.util.Log.d(tag, message, error)
                    'I' -> android.util.Log.i(tag, message, error)
                    'W' -> android.util.Log.w(tag, message, error)
                    else -> android.util.Log.e(tag, message, error)
                }
            }
            if (AppSettings.debugLoggingEnabled.value) {
                appendDebugLogLine(this, level, tag, message, error)
            }
        }
        if (!BuildConfig.DEBUG) {
            // R8 strips android.util.Log from a release build (proguard-rules.pro);
            // this stops Media3 composing the lines it would have handed it.
            androidx.media3.common.util.Log.setLogLevel(androidx.media3.common.util.Log.LOG_LEVEL_OFF)
            // java.util.logging reaches logcat without android.util.Log, through
            // the handler Android installs on its root logger.
            java.util.logging.LogManager.getLogManager().reset()
            java.util.logging.Logger.getLogger("").level = java.util.logging.Level.OFF
        }
        // Compose re-votes the window's frame rate from dispatchDraw on every
        // frame (API 35+), and Samsung's View logs each vote together with a
        // stack walk of its caller: measured on an S22, 8,000 lines in two
        // minutes, two stack traces built on the main thread per frame. The app
        // asks for its refresh rate itself (MainActivity.applyPerformanceMode),
        // so those votes buy nothing — and they kept resetting that request.
        ComposeUiFlags.isAdaptiveRefreshRateEnabled = false
        // The Spotify library and import live in the shared module; the tokens are the WebView's.
        SpotifyLibrary.auth = SpotifyLibrary.Auth {
            SpotifyToken.accessToken()?.let { SpotifyLibrary.Tokens(it, SpotifyToken.clientToken()) }
        }
        // The per-app language picker and country override, which YouTube Music's `hl` / `gl` follow.
        // Full tag (zh-Hant / zh-Hans preserved); Innertube maps to hl/gl.
        Innertube.appLanguage = { AppCompatDelegate.getApplicationLocales().get(0)?.toLanguageTag() }
        Innertube.countryOverride = { AppSettings.contentCountry.value.ifBlank { null } }
        migrateScriptOnlyAppLocale()
        // PlaybackService shares this process, so seeding the cookie here means
        // stream resolution is authenticated from the first play onwards.
        authStore = AuthStore(this)
        // Opened off the main thread, alongside everything below: none of these
        // reads a setting or the session, and between them they are the slowest
        // opens at startup — SourceRegistry's encrypted store most of all.
        // Started only once [AuthStore] exists, because both encrypted stores
        // share one keystore master key and a first launch must not have two
        // threads racing to create it. Joined before onCreate returns, so
        // nothing that runs after startup can see any of them half open.
        val backgroundInit = thread(name = "startup-init") {
            runCatching { SourceRegistry.init(this) }
                .onFailure { DebugLog.e("Startup", "SourceRegistry.init failed", it) }
            runCatching { AndroidStreamHooks.initInnerTubeX(this) }
                .onFailure { DebugLog.e("Startup", "initInnerTubeX failed", it) }
            runCatching { CanvasCache.init(this) }
                .onFailure { DebugLog.e("Startup", "CanvasCache.init failed", it) }
        }
        // Migration-safe: an old single cookie becomes the first encrypted
        // session, while newer installs restore the profile the listener chose.
        val restoredSession = authStore.activeSession
        if (restoredSession != null && authStore.activeAccountId == null) {
            authStore.select(restoredSession.accountId, restoredSession.activeProfileId)
        }
        authStore.cookie = restoredSession?.cookie
        Innertube.cookie = restoredSession?.cookie
        // Which account that cookie actually acts as. Read here rather than on
        // demand so the answer is usually in hand before the first request needs
        // it: a play registered under the wrong account is indistinguishable, to
        // the listener, from one that was never registered at all. Fire and
        // forget — every caller works without it, just less precisely.
        if (restoredSession != null) {
            // After the cookie, never before: setting the cookie clears any
            // channel the last session was acting as, so restoring the choice
            // first would restore it into the value about to be wiped.
            restoredSession.profiles.firstOrNull { it.profileId == restoredSession.activeProfileId }
                ?.let { Innertube.selectChannel(it.pageId, it.dataSyncId, it.authUser) }
            CoroutineScope(Dispatchers.IO).launch { Innertube.ensureSessionScope() }
        }
        AppSettings.init(this, authStore)
        com.music.ochord.ui.screens.restoreManualEqualizer(this)
        val recordInit = thread(name = "startup-records") {
            runCatching { Downloads.init(this) }
                .onFailure { DebugLog.e("Startup", "Downloads.init failed", it) }
        }
        AppCompatDelegate.setDefaultNightMode(
            when (AppSettings.themeMode.value) {
                com.music.ochord.data.settings.ThemeMode.SYSTEM -> AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM
                com.music.ochord.data.settings.ThemeMode.LIGHT -> AppCompatDelegate.MODE_NIGHT_NO
                com.music.ochord.data.settings.ThemeMode.DARK,
                com.music.ochord.data.settings.ThemeMode.AMOLED,
                -> AppCompatDelegate.MODE_NIGHT_YES
            },
        )
        // The durable scrobble queue: it has to be open before the first listen
        // can be accepted, and delivery starts from the flush below.
        ScrobbleRetry.install(this)
        // Restores the addon token, so the first search after a process restart
        // doesn't have to attest the device again.
        com.music.ochord.data.sources.addon.AddonAuth.init(this)
        // Before anything resolves a track: an addon with `checkValidLossless`
        // is gated on this, and the gate reads "no" until it has looked.
        com.music.ochord.playback.audio.LosslessOutput.init(this)
        // Restores a party this device is still a member of, so a process death
        // mid-session is something the rest of the party never sees. The socket
        // and the clock offset are not restored — both are re-established on
        // the next connect, which is the only way to be sure they are current.
        ListenTogether.init(this)
        SearchHistory.init(this)
        LastPlayed.init(this)
        BoundedContextPersistence.init(this)
        com.music.ochord.playback.PartyPersonalQueueStash.init(this)
        // Which tracks the listener has reverted to YouTube's own upload. Read
        // by [Song.toMediaItem], so it has to be open before the restart
        // snapshot below is turned back into queue items.
        OriginalVersion.init(this)
        // What's already saved to Downloads, and the playlist sync that reads
        // it. Both parsed on their own thread: [Downloads.init] decodes three
        // JSON blobs whose size follows the size of someone's download library,
        // and doing that between process start and the first frame is a cost
        // that only grows with use.
        //
        // Started here rather than in [backgroundInit] because PlaylistSync
        // reads a setting as well as the record, so it has to follow
        // [AppSettings.init] above; joined below, so everything after startup —
        // including the orphan reclamation, which treats the record as its list
        // of live files — still sees a fully loaded one.
        // The device's own listening record. Opened here rather than in
        // PlaybackService because the Replay page reads it from the UI side and
        // both live in this process — one owner, one directory.
        ListeningStats.init(this)
        // After AppSettings, whose switch decides whether half of it runs.
        ArtistFacts.init(this)
        // One cache directory can only be opened once per process, and
        // PlaybackService shares this one — so it's opened here, not there.
        AudioCache.init(this)
        CacheStorage.start(this)
        // The offscreen WebView that mints a Spotify access token from the
        // listener's own session cookie needs a Context, and nothing in the
        // suspend call chain that reaches it (a track's canvas lookup) has
        // one to hand — see SpotifyToken's doc for why.
        SpotifyToken.init(this)
        // Coil's artwork format is unchanged. Preserve offline covers on updates
        // and avoid opening the image loader just to clear its entire disk cache.
        recordInit.join()
        runCatching { PlaylistSync.init(this) }
            .onFailure { DebugLog.e("Startup", "PlaylistSync.init failed", it) }
        runCatching { com.music.ochord.data.backup.DriveBackup.init(this) }
            .onFailure { DebugLog.e("Startup", "DriveBackup.init failed", it) }
        // Initialize LastFM with saved settings if available
        runCatching { initLastfm() }
            .onFailure { DebugLog.e("Startup", "initLastfm failed", it) }
        // The public "apps open right now" count; see Presence.
        android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({
            runCatching { com.music.ochord.data.presence.AndroidPresence.install(this) }
                .onFailure { DebugLog.e("Startup", "AndroidPresence.install failed", it) }
        }, 1800L)
        backgroundInit.join()
        // Offline packages no record points at are reclaimed away from the
        // startup path: a save interrupted by process death, or a re-download
        // whose directory moved, leaves the whole package — segments, lyrics
        // and cover — with nothing that will ever read it. Deliberately after
        // [Downloads.init] (the record is the reference) and off the joined
        // thread, because deleting files is not something the first frame should
        // wait for, and the age guard means nothing in flight can match.
        CoroutineScope(Dispatchers.IO.limitedParallelism(1)).launch {
            kotlinx.coroutines.delay(8000L)
            Downloads.reclaimOrphanedPackages(this@OchordApplication)
            Downloads.reclaimOrphanedArtwork(this@OchordApplication)
        }
        // Listens queued before the app was killed go out now rather than
        // waiting for the next play to trigger a flush. Off the joined thread:
        // a service that is slow to answer must not delay the first frame.
        ScrobbleRetry.flushAsync()
    }

    /**
     * Coil's own transport, separate from [Http][com.music.ochord.data.Http]'s
     * playback-tuned client.
     *
     * Wikimedia (which serves signature art) answers generic clients with
     * HTTP 403 under its User-Agent policy, so every image request carries an
     * identifying agent. Anything else falls through to Coil's own fetchers.
     */
    private val coilHttpClient: OkHttpClient by lazy {
        // Artwork follows the same proxy route as the music it illustrates.
        // The transport client, since WebDAV covers carry their credential
        // per request (WebDavCoilAuth); and a dispatcher of its own, as
        // before, so a screen of artwork never queues audio requests.
        Http.transportClient.newBuilder()
            .dispatcher(okhttp3.Dispatcher())
            .addInterceptor { chain ->
                chain.proceed(
                    chain.request().newBuilder()
                        .header(
                            "User-Agent",
                            "OCHORD/${BuildConfig.VERSION_NAME} (Android)",
                        )
                        .build(),
                )
            }
            .build()
    }

    /**
     * Artwork loading, which was previously left entirely on Coil's defaults.
     *
     * The defaults aren't unreasonable, but the disk cache is sized at 2% of
     * free space — which on a full phone is the 10MB floor, a few screens of
     * covers, and covers are exactly the thing worth still having tomorrow.
     * Naming a directory alongside it keeps that cache somewhere identifiable
     * rather than in the process's temp dir.
     */
    override fun newImageLoader(context: PlatformContext): ImageLoader =
        ImageLoader.Builder(context)
            // Covers on the WebDAV server need the credential or every one
            // of them 401s — which reads as "this track has no artwork".
            // Coil's own transport never sees Http.client's interceptor, so
            // the header is attached per request instead. See WebDavCoilAuth.
            .components {
                add(object : coil3.intercept.Interceptor {
                    override suspend fun intercept(chain: coil3.intercept.Interceptor.Chain): coil3.request.ImageResult {
                        if (AppSettings.audioCacheLimitBytes.value != 0L) return chain.proceed()
                        val request = chain.request.newBuilder()
                            .diskCachePolicy(coil3.request.CachePolicy.DISABLED).build()
                        return chain.withRequest(request).proceed()
                    }
                })
                add(WebDavCoilAuth())
                // A larger YouTube cover than the video has 404s; this
                // falls back to the size every video has. See the class.
                add(YouTubeThumbnailFallback())
                // Covers filed on the SMB share; anything else falls
                // through to Coil's own fetchers. See SmbCoverFetcher.
                add(SmbCoverFetcher.Factory())
                // Artist signatures are usually SVG, which Coil can't
                // decode without this. See ArtistSignatureRepository.
                add(SvgDecoder.Factory())
                // Wikimedia 403s Coil's default client; see [coilHttpClient].
                add(OkHttpNetworkFetcherFactory(callFactory = { coilHttpClient }))
            }
            .memoryCache {
                MemoryCache.Builder()
                    .maxSizePercent(context, when {
                        context.getSystemService(android.app.ActivityManager::class.java)?.isLowRamDevice == true -> 0.10
                        Runtime.getRuntime().maxMemory() >= 512L * 1024 * 1024 -> 0.16
                        else -> 0.20
                    })
                    .build().also { artworkCache = it }
            }
            .diskCache {
                DiskCache.Builder()
                    .directory(cacheDir.resolve("image_cache"))
                    .maxSizeBytes(78L * 1024 * 1024)
                    .build()
            }
            // Covers arriving with a hard cut read as the list flickering as
            // it scrolls; a short fade reads as them developing.
            .crossfade(140)
            .allowHardware(!emulatedGpu)
            .build()

    /**
     * Whether graphics here go through an emulator's GL translator rather than
     * a real GPU driver — see [newImageLoader].
     *
     * On BlueStacks (Android 9) uploading a hardware bitmap aborts the whole
     * process: the renderer turns a cover into a texture, the translator
     * answers GL_INVALID_ENUM, and hwui's own error check kills the app —
     * `glGenTextures error! GL_INVALID_ENUM`, from RenderThread, each time the
     * app came back to the foreground with a 640px cover to decode. Covers in
     * ordinary bitmaps never take that path.
     *
     * Asked of the driver on disk rather than of build properties, because
     * emulators spoof those — BlueStacks reports itself as a Qualcomm Galaxy
     * S22. `libEGL_emulation` is the AOSP emulator's translator, which no
     * phone ships.
     */
    private val emulatedGpu: Boolean by lazy {
        listOf("/vendor/lib64", "/vendor/lib", "/system/lib64", "/system/lib")
            .any { java.io.File("$it/egl/libEGL_emulation.so").exists() }
    }

    private fun initLastfm() {
        val sessionKey = AppSettings.lastfmSessionKey.value
        if (sessionKey.isBlank()) return
        val endpoint = AppSettings.lastfmEndpoint.value.ifBlank { LastFM.DEFAULT_API_ENDPOINT }
        val apiKey = AppSettings.lastfmApiKey.value.trim()
        val secret = AppSettings.lastfmSecret.value.trim()
        if (apiKey.isBlank() || secret.isBlank()) return
        LastFM.configure(
            endpoint = endpoint,
            apiKey = apiKey,
            secret = secret,
            sessionKey = sessionKey,
        )
    }

    companion object {
        internal var playerScale: kotlin.coroutines.CoroutineContext = kotlin.coroutines.EmptyCoroutineContext
            private set

        private fun motionMultiplier(level: Int) = when(level) {
                0 -> 1.65f
                1 -> 1.3f
                3 -> .72f
                4 -> .50f
                else -> 1f
            }

        lateinit var authStore: AuthStore
            private set

        private val debugLogLock = Any()
        private const val DEBUG_LOG_MAX_BYTES = 4L * 1024L * 1024L

        fun debugLogFile(context: android.content.Context): java.io.File =
            java.io.File(java.io.File(context.cacheDir, "shared").apply { mkdirs() }, "ochord_debug.log")

        fun resetDebugLog(context: android.content.Context) {
            synchronized(debugLogLock) {
                runCatching {
                    val file = debugLogFile(context)
                    file.writeText(
                        "=== OCHORD Debug Log started ${java.time.Instant.now()} ===\n" +
                            "App: ${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE})\n" +
                            "Device: ${android.os.Build.MANUFACTURER} ${android.os.Build.MODEL} (SDK ${android.os.Build.VERSION.SDK_INT})\n\n",
                    )
                }
            }
        }

        private fun appendDebugLogLine(
            context: android.content.Context,
            level: Char,
            tag: String,
            message: String,
            error: Throwable?,
        ) {
            synchronized(debugLogLock) {
                runCatching {
                    val file = debugLogFile(context)
                    if (file.exists() && file.length() > DEBUG_LOG_MAX_BYTES) {
                        val tail = file.readText().takeLast((DEBUG_LOG_MAX_BYTES / 2).toInt())
                        file.writeText("... (log truncated) ...\n$tail")
                    }
                    val ts = java.time.Instant.now().toString()
                    val stack = error?.let { "\n${android.util.Log.getStackTraceString(it)}" }.orEmpty()
                    file.appendText("$ts [$level/$tag] $message$stack\n")
                }
            }
        }

        fun shareDebugLogFile(context: android.content.Context) {
            val file = synchronized(debugLogLock) {
                debugLogFile(context).takeIf { it.exists() && it.length() > 0L }
            } ?: run {
                android.widget.Toast.makeText(
                    context,
                    "Debug logging stopped (no entries recorded).",
                    android.widget.Toast.LENGTH_SHORT,
                ).show()
                return
            }
            runCatching {
                val uri = androidx.core.content.FileProvider.getUriForFile(
                    context,
                    "${context.packageName}.fileprovider",
                    file,
                )
                val intent = android.content.Intent(android.content.Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(android.content.Intent.EXTRA_STREAM, uri)
                    putExtra(android.content.Intent.EXTRA_SUBJECT, "OCHORD Debug Log")
                    addFlags(android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION)
                }
                val chooser = android.content.Intent.createChooser(intent, "Save or share debug log").apply {
                    if (context !is android.app.Activity) addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                context.startActivity(chooser)
            }.onFailure {
                android.widget.Toast.makeText(
                    context,
                    "Could not share debug log: ${it.message ?: "unknown error"}",
                    android.widget.Toast.LENGTH_SHORT,
                ).show()
            }
        }

        /**
         * One-time move from region-less script tags to regional ones.
         *
         * Early builds of the Simplified/Traditional picker stored `zh-Hant` /
         * `zh-Hans`. Android Views resolve those (script qualifiers), but the
         * shared Compose resources only match language + region — so Settings
         * read Traditional while the player read Simplified. Regional tags
         * match on both systems. Bare `zh` is left alone: it historically
         * meant Simplified.
         */
        private fun migrateScriptOnlyAppLocale() {
            val current = AppCompatDelegate.getApplicationLocales().get(0)?.toLanguageTag()
            val replacement = when (current) {
                "zh-Hant" -> "zh-TW"
                "zh-Hans" -> "zh-CN"
                else -> return
            }
            AppCompatDelegate.setApplicationLocales(
                androidx.core.os.LocaleListCompat.forLanguageTags(replacement),
            )
        }
    }
}
