package com.music.ochord.desktop.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.isCtrlPressed
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.WindowScope
import com.music.ochord.data.Http
import com.music.ochord.data.YtMusicRepository
import com.music.ochord.data.lyrics.LyricLine
import com.music.ochord.data.lyrics.LyricsSource
import com.music.ochord.data.model.BrowseItem
import com.music.ochord.data.model.BrowseType
import com.music.ochord.data.model.HomeShelf
import com.music.ochord.data.model.KeyedMix
import com.music.ochord.data.model.LibraryPage
import com.music.ochord.data.model.LikeStatus
import com.music.ochord.data.model.MoodGenreSection
import com.music.ochord.data.model.SearchFilter
import com.music.ochord.data.model.SearchResult
import com.music.ochord.data.model.ShelfItem
import com.music.ochord.data.model.Song
import com.music.ochord.data.model.UiState
import com.music.ochord.data.settings.LastPlayerScreen
import com.music.ochord.desktop.audio.MpvAudioEngine
import com.music.ochord.desktop.library.LocalLibraryIndex
import com.music.ochord.desktop.lyrics.DesktopLyricsService
import com.music.ochord.desktop.os.DiscordIpc
import com.music.ochord.desktop.settings.DesktopSettingsStore
import com.music.ochord.desktop.theme.OchordDesktopTheme
import com.music.ochord.playback.PlaybackPosition
import com.music.ochord.ui.LocalPullToRefreshEnabled
import com.music.ochord.ui.LyricsProviderState
import com.music.ochord.ui.player.NowPlayingScreen
import com.music.ochord.ui.player.PlayerBack
import com.music.ochord.ui.player.PlayerDesign
import com.music.ochord.ui.player.RepeatModes
import com.music.ochord.ui.screens.ExploreScreen
import com.music.ochord.ui.screens.HomeScreen
import com.music.ochord.ui.screens.LibraryLink
import com.music.ochord.ui.screens.LibraryScreen
import com.music.ochord.ui.screens.MixesScreen
import com.music.ochord.ui.screens.SearchScreen
import com.music.ochord.ui.theme.rememberArtworkPalette
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import okhttp3.Request

private val updateJson = Json { ignoreUnknownKeys = true }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WindowScope.DesktopApp(
    silverLogo: Painter?,
    settings: DesktopSettingsStore,
    engine: MpvAudioEngine,
    localLibrary: LocalLibraryIndex,
    lyricsService: DesktopLyricsService,
    discordIpc: DiscordIpc,
    maximized: Boolean,
    isFullscreen: Boolean,
    onToggleFullscreen: () -> Unit,
    onMinimize: () -> Unit,
    onToggleMaximize: () -> Unit,
    onCloseRequested: () -> Unit,
    snackbarHostState: SnackbarHostState,
) {
    val scope = rememberCoroutineScope()
    val prefs by settings.state.collectAsState()
    val snap by engine.snapshot.collectAsState()
    val engineStatus by engine.status.collectAsState()
    val localTracks by localLibrary.tracks.collectAsState()
    val likedIds by settings.likedIds.collectAsState()

    var activeRoute by remember { mutableStateOf(DesktopRoute.HOME) }
    var detailPage by remember { mutableStateOf<DetailPageData?>(null) }
    var playerExpanded by remember { mutableStateOf(false) }
    var lyricsOffsetOpen by remember { mutableStateOf(false) }


    // Feed states
    var homeState by remember { mutableStateOf<UiState<List<HomeShelf>>>(UiState.Loading) }
    var exploreState by remember { mutableStateOf<UiState<List<MoodGenreSection>>>(UiState.Loading) }
    var mixesState by remember { mutableStateOf<UiState<List<KeyedMix>>>(UiState.Loading) }
    var libraryState by remember { mutableStateOf<UiState<LibraryPage>>(UiState.Success(LibraryPage(emptyList(), emptyList(), emptyList()))) }

    // Search state
    var searchQuery by remember { mutableStateOf("") }
    var searchFilter by remember { mutableStateOf(SearchFilter.ALL) }
    var searchResults by remember { mutableStateOf<UiState<List<SearchResult>>?>(null) }
    var searchSuggestions by remember { mutableStateOf<List<String>>(emptyList()) }
    var searchReset by remember { mutableIntStateOf(0) }
    val searchFocusRequester = remember { FocusRequester() }
    val rootFocusRequester = remember { FocusRequester() }

    // Lyrics state for current track
    var currentLyrics by remember { mutableStateOf<List<LyricLine>?>(null) }
    var currentLyricsSource by remember { mutableStateOf<LyricsSource?>(null) }
    var currentLyricsStates by remember { mutableStateOf<Map<LyricsSource, LyricsProviderState>>(emptyMap()) }
    var lyricsUnavailable by remember { mutableStateOf(false) }

    val playbackPosition = remember { PlaybackPosition() }
    LaunchedEffect(snap.positionMs, snap.isPlaying) {
        playbackPosition.report(snap.positionMs, isPlaying = snap.isPlaying)
    }

    // Discord IPC updates
    LaunchedEffect(snap.currentSong?.videoId, snap.isPlaying, prefs.discordRpcEnabled) {
        if (prefs.discordRpcEnabled) {
            val s = snap.currentSong
            discordIpc.updatePresence(s?.title, s?.artist, s?.albumName, snap.isPlaying, snap.durationMs, snap.positionMs)
        } else {
            discordIpc.clear()
        }
    }

    // Fetch lyrics when track changes
    val currentSong = snap.currentSong
    LaunchedEffect(currentSong?.videoId, prefs.syncedLyrics, prefs.lyricsSourceOrder) {
        if (currentSong == null || !prefs.syncedLyrics) {
            currentLyrics = null
            currentLyricsSource = null
            lyricsUnavailable = false
            return@LaunchedEffect
        }
        lyricsUnavailable = false
        val order = settings.lyricsSourceOrder.value
        val result = lyricsService.fetch(currentSong, order)
        currentLyrics = result.lines
        currentLyricsSource = result.source
        currentLyricsStates = result.providerStates
        lyricsUnavailable = result.lines.isNullOrEmpty()
    }

    fun showToast(message: String) {
        scope.launch { snackbarHostState.showSnackbar(message) }
    }

    fun loadHome() {
        homeState = UiState.Loading
        scope.launch {
            YtMusicRepository.home()
                .onSuccess { homeState = UiState.Success(it.shelves) }
                .onFailure { homeState = UiState.Error(it.message ?: "Failed to load Home") }
        }
    }

    fun loadExplore() {
        exploreState = UiState.Loading
        scope.launch {
            YtMusicRepository.moodAndGenres()
                .onSuccess { exploreState = UiState.Success(it) }
                .onFailure { exploreState = UiState.Error(it.message ?: "Failed to load Explore") }
        }
    }

    fun loadMixes() {
        mixesState = UiState.Loading
        scope.launch {
            YtMusicRepository.mixedForYouKeyed()
                .onSuccess { mixesState = UiState.Success(it) }
                .onFailure { mixesState = UiState.Error(it.message ?: "Failed to load Radio") }
        }
    }

    fun runSearch(query: String, filter: SearchFilter = searchFilter) {
        val trimmed = query.trim()
        if (trimmed.isEmpty()) {
            searchResults = null
            return
        }
        searchResults = UiState.Loading
        scope.launch {
            YtMusicRepository.searchPage(trimmed, filter)
                .onSuccess { searchResults = UiState.Success(it.rows) }
                .onFailure { searchResults = UiState.Error(it.message ?: "Search failed") }
        }
    }

    fun openBrowse(browseId: String, title: String, subtitle: String = "", thumb: String? = null, isAlbum: Boolean = false) {
        scope.launch {
            YtMusicRepository.browseSongs(browseId)
                .onSuccess { page ->
                    detailPage = DetailPageData(
                        id = browseId,
                        title = title,
                        subtitle = subtitle,
                        artworkUrl = thumb,
                        editionBadge = if (isAlbum) "ALBUM" else null,
                        isAlbum = isAlbum,
                        songs = page.songs,
                    )
                }
                .onFailure { showToast(it.message ?: "Could not open $title") }
        }
    }

    fun playItem(item: ShelfItem) {
        val vid = item.videoId
        val bid = item.browseId
        when {
            !vid.isNullOrBlank() -> {
                val song = Song(
                    videoId = vid,
                    title = item.title,
                    artist = item.subtitle,
                    thumbnailUrl = item.thumbnailUrl,
                )
                engine.playQueue(listOf(song), 0)
            }
            !bid.isNullOrBlank() -> {
                val isAlbum = bid.startsWith("MPRE")
                openBrowse(bid, item.title, item.subtitle, item.thumbnailUrl, isAlbum)
            }
        }
    }

    fun checkUpdates() {
        scope.launch {
            val message = withContext(Dispatchers.IO) {
                runCatching {
                    val req = Request.Builder()
                        .url("https://api.github.com/repos/moaajib/OCHORD/releases/latest")
                        .header("User-Agent", "OCHORD-Desktop/2.0.0")
                        .build()
                    Http.client.newCall(req).execute().use { resp ->
                        if (!resp.isSuccessful) return@use "Update check returned HTTP ${resp.code}"
                        val obj = updateJson.parseToJsonElement(resp.body.string()).jsonObject
                        val tag = obj["tag_name"]?.jsonPrimitive?.content ?: "unknown"
                        val assets = obj["assets"]?.jsonArray.orEmpty()
                        val hasWin = assets.any { it.jsonObject["name"]?.jsonPrimitive?.content?.contains("Windows", ignoreCase = true) == true }
                        if (hasWin) "Latest release: $tag (Windows installer available on GitHub)"
                        else "Latest release: $tag (no Windows asset published yet)"
                    }
                }.getOrElse { "Update check failed: ${it.message}" }
            }
            showToast(message)
        }
    }

    LaunchedEffect(Unit) {
        loadHome()
        loadExplore()
        loadMixes()
        if (prefs.watchedFolders.isNotEmpty()) localLibrary.scan(prefs.watchedFolders)
        if (prefs.checkUpdatesOnLaunch) {
            delay(2_500)
            // Silent check only populates when user requests, keeping launch clean
        }
        rootFocusRequester.requestFocus()
    }

    // Dynamic palette derived from currently playing track cover (4% glass tint + themes)
    val palette = rememberArtworkPalette(currentSong?.thumbnailUrl)
    val artworkAccent = palette.accent.takeIf { currentSong?.thumbnailUrl != null }

    val homeListState = rememberLazyListState()
    val exploreListState = rememberLazyListState()
    val libraryListState = rememberLazyListState()
    val searchListState = rememberLazyListState()
    val mixesListState = rememberLazyListState()
    val pullState = rememberPullToRefreshState()

    val sidebarPins = remember(prefs.pinnedPlaylists, prefs.pinnedAlbums) {
        prefs.pinnedPlaylists.map { SidebarPinItem(it, it.removePrefix("VL").take(20), false) } +
            prefs.pinnedAlbums.map { SidebarPinItem(it, it.take(20), true) }
    }

    OchordDesktopTheme(
        appearance = prefs.appearanceMode,
        artworkAccent = artworkAccent,
        adaptiveGlassTint = prefs.adaptiveGlassTint,
        liquidGlass = prefs.glassStyle == com.music.ochord.desktop.settings.GlassStyle.LIQUID,
    ) {
        CompositionLocalProvider(LocalPullToRefreshEnabled provides false) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.background)
                    .focusRequester(rootFocusRequester)
                    .focusable()
                    .onPreviewKeyEvent { ev ->
                        if (ev.type != KeyEventType.KeyDown) return@onPreviewKeyEvent false
                        when {
                            ev.key == Key.Escape -> {
                                if (PlayerBack.dispatch()) {
                                    true
                                } else if (playerExpanded) {
                                    playerExpanded = false
                                    true
                                } else if (detailPage != null) {
                                    detailPage = null
                                    true
                                } else false
                            }
                            ev.key == Key.F11 -> {
                                onToggleFullscreen()
                                true
                            }
                            ev.isCtrlPressed && ev.key == Key.K -> {
                                activeRoute = DesktopRoute.SEARCH
                                detailPage = null
                                playerExpanded = false
                                scope.launch {
                                    delay(50)
                                    searchFocusRequester.requestFocus()
                                }
                                true
                            }
                            ev.isCtrlPressed && ev.key == Key.DirectionRight -> {
                                engine.next(); true
                            }
                            ev.isCtrlPressed && ev.key == Key.DirectionLeft -> {
                                engine.previous(); true
                            }
                            ev.isCtrlPressed && ev.key == Key.DirectionUp -> {
                                engine.setVolume(snap.volume + 0.05f); true
                            }
                            ev.isCtrlPressed && ev.key == Key.DirectionDown -> {
                                engine.setVolume(snap.volume - 0.05f); true
                            }
                            !ev.isCtrlPressed && ev.key == Key.Spacebar && activeRoute != DesktopRoute.SEARCH -> {
                                engine.playPause(); true
                            }
                            !ev.isCtrlPressed && ev.key == Key.M && activeRoute != DesktopRoute.SEARCH -> {
                                engine.toggleMute(); true
                            }
                            !ev.isCtrlPressed && ev.key == Key.F && activeRoute != DesktopRoute.SEARCH -> {
                                if (currentSong != null) playerExpanded = !playerExpanded
                                true
                            }
                            !ev.isCtrlPressed && ev.key == Key.L && activeRoute != DesktopRoute.SEARCH -> {
                                if (currentSong != null) {
                                    settings.setLastPlayerScreen(LastPlayerScreen.LYRICS)
                                    playerExpanded = true
                                }
                                true
                            }
                            else -> false
                        }
                    },
            ) {
                Column(modifier = Modifier.fillMaxSize()) {
                    if (!isFullscreen) {
                        DesktopTitleBar(
                            silverLogo = silverLogo,
                            maximized = maximized,
                            onMinimize = onMinimize,
                            onToggleMaximize = onToggleMaximize,
                            onClose = onCloseRequested,
                            transparentOverPlayer = playerExpanded && currentSong != null,
                        )
                    }

                    Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                        // Main Workspace (Sidebar + Active Route + Floating Mini-Player)
                        Column(modifier = Modifier.fillMaxSize().padding(12.dp)) {
                            Row(
                                modifier = Modifier.weight(1f).fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                DesktopSidebar(
                                    activeRoute = activeRoute,
                                    collapsed = prefs.sidebarCollapsed,
                                    pins = sidebarPins,
                                    artworkAccent = artworkAccent,
                                    adaptiveGlassTint = prefs.adaptiveGlassTint,
                                    onToggleCollapse = { settings.update { it.copy(sidebarCollapsed = !it.sidebarCollapsed) } },
                                    onSelectRoute = { route ->
                                        activeRoute = route
                                        detailPage = null
                                        playerExpanded = false
                                    },
                                    onSelectPin = { pin ->
                                        openBrowse(pin.id, pin.title, isAlbum = pin.isAlbum)
                                    },
                                )

                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxSize()
                                        .clip(RoundedCornerShape(18.dp))
                                        .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.42f)),
                                ) {
                                    val detail = detailPage
                                    val innerPad = PaddingValues(top = 8.dp, bottom = 16.dp)
                                    if (detail != null) {
                                        DesktopDetailPage(
                                            data = detail,
                                            currentVideoId = currentSong?.videoId,
                                            likedIds = likedIds,
                                            pinned = if (detail.isAlbum) detail.id in prefs.pinnedAlbums else detail.id in prefs.pinnedPlaylists,
                                            onBack = { detailPage = null },
                                            onTogglePin = {
                                                if (detail.isAlbum) settings.togglePinAlbum(detail.id)
                                                else settings.togglePinPlaylist(detail.id)
                                            },
                                            onPlaySongs = { list, idx, shuffle ->
                                                engine.setShuffle(shuffle)
                                                engine.playQueue(list, idx)
                                            },
                                            onToggleLike = { song ->
                                                settings.toggleLike(song.videoId)
                                            },
                                            contentPadding = innerPad,
                                        )
                                    } else {
                                        when (activeRoute) {
                                            DesktopRoute.HOME -> HomeScreen(
                                                state = homeState,
                                                listState = homeListState,
                                                onItemClick = { item, _ -> playItem(item) },
                                                onRetry = ::loadHome,
                                                refreshing = false,
                                                onRefresh = ::loadHome,
                                                pullState = pullState,
                                                contentPadding = innerPad,
                                                title = null,
                                                signedIn = true,
                                                currentSong = currentSong,
                                                isPlaying = snap.isPlaying,
                                                forYou = true,
                                            )
                                            DesktopRoute.EXPLORE -> ExploreScreen(
                                                state = exploreState,
                                                listState = exploreListState,
                                                onCategoryClick = { cat -> openBrowse(cat.browseId, cat.title) },
                                                onRetry = ::loadExplore,
                                                refreshing = false,
                                                onRefresh = ::loadExplore,
                                                pullState = pullState,
                                                contentPadding = innerPad,
                                                showTitle = false,
                                            )
                                            DesktopRoute.RADIO -> MixesScreen(
                                                title = null,
                                                state = mixesState,
                                                signedIn = true,
                                                listState = mixesListState,
                                                onItemClick = ::playItem,
                                                onRetry = ::loadMixes,
                                                onSignIn = {},
                                                refreshing = false,
                                                onRefresh = ::loadMixes,
                                                pullState = pullState,
                                                contentPadding = innerPad,
                                            )
                                            DesktopRoute.SEARCH -> Column(modifier = Modifier.fillMaxSize()) {
                                                OutlinedTextField(
                                                    value = searchQuery,
                                                    onValueChange = { q ->
                                                        searchQuery = q
                                                        scope.launch {
                                                            if (q.isNotBlank()) {
                                                                YtMusicRepository.searchSuggestions(q)
                                                                    .onSuccess { searchSuggestions = it }
                                                            } else {
                                                                searchSuggestions = emptyList()
                                                                searchResults = null
                                                            }
                                                        }
                                                    },
                                                    placeholder = { Text("Search songs, albums, artists… (Ctrl+K)") },
                                                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                                                    singleLine = true,
                                                    shape = RoundedCornerShape(14.dp),
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .padding(horizontal = 20.dp, vertical = 14.dp)
                                                        .focusRequester(searchFocusRequester)
                                                        .onPreviewKeyEvent {
                                                            if (it.type == KeyEventType.KeyDown && it.key == Key.Enter) {
                                                                runSearch(searchQuery)
                                                                true
                                                            } else false
                                                        },
                                                )
                                                SearchScreen(
                                                    query = searchQuery,
                                                    onQueryChange = { searchQuery = it },
                                                    filter = searchFilter,
                                                    currentSong = currentSong,
                                                    isPlaying = snap.isPlaying,
                                                    onFilterChange = { f ->
                                                        searchFilter = f
                                                        if (searchQuery.isNotBlank()) runSearch(searchQuery, f)
                                                    },
                                                    results = searchResults,
                                                    loadingMore = false,
                                                    onLoadMore = {},
                                                    listState = searchListState,
                                                    scrollResetTrigger = searchReset,
                                                    focusRequested = false,
                                                    onFocusHandled = {},
                                                    onSongClick = { songs, idx -> engine.playQueue(songs, idx) },
                                                    onSongLongPress = {},
                                                    onSongSwipe = { engine.appendToQueue(it, playNext = true) },
                                                    onTopResultPlay = { engine.playQueue(listOf(it), 0) },
                                                    onTopResultPlaylist = {},
                                                    onBrowseClick = { b: BrowseItem ->
                                                        openBrowse(b.browseId, b.title, b.subtitle, b.thumbnailUrl, b.type == BrowseType.ALBUM)
                                                    },
                                                    history = emptyList(),
                                                    suggestions = searchSuggestions,
                                                    typeaheadResults = emptyList(),
                                                    onSubmit = { runSearch(searchQuery) },
                                                    onSuggestionClick = { s ->
                                                        searchQuery = s
                                                        runSearch(s)
                                                    },
                                                    onHistoryClick = {},
                                                    onHistoryRemove = {},
                                                    onHistoryClear = {},
                                                    contentPadding = PaddingValues(bottom = 24.dp),
                                                    topPadding = 0.dp,
                                                    showField = false,
                                                )
                                            }
                                            DesktopRoute.LIBRARY -> LibraryScreen(
                                                signedIn = true,
                                                state = libraryState,
                                                listState = libraryListState,
                                                onShelfItemClick = ::playItem,
                                                onShelfItemLongPress = {},
                                                onNewPlaylist = { showToast("Create playlists on Android or save pins here.") },
                                                onShowAll = {},
                                                replay = {},
                                                onSignIn = {},
                                                onRetry = {},
                                                refreshing = false,
                                                onRefresh = {},
                                                pullState = pullState,
                                                contentPadding = innerPad,
                                                showTitle = false,
                                                links = listOf(
                                                    LibraryLink(
                                                        ShelfItem("Favourite Songs", "${likedIds.size} tracks", null, null, "local:fav"),
                                                        Icons.Rounded.Star,
                                                    ),
                                                    LibraryLink(
                                                        ShelfItem("Local Music", "${localTracks.size} files", null, null, "local:files"),
                                                        Icons.Rounded.Folder,
                                                    ),
                                                ),
                                            )
                                            DesktopRoute.FAVOURITES -> DesktopDetailPage(
                                                data = DetailPageData(
                                                    id = "favourites",
                                                    title = "Favourite Songs",
                                                    subtitle = "Liked across OCHORD",
                                                    artworkUrl = null,
                                                    editionBadge = "SYNCED",
                                                    isAlbum = false,
                                                    songs = localTracks.filter { "local:${it.id}" in likedIds }.map { it.toSong() },
                                                ),
                                                currentVideoId = currentSong?.videoId,
                                                likedIds = likedIds,
                                                pinned = false,
                                                onBack = null,
                                                onTogglePin = null,
                                                onPlaySongs = { list, idx, shuffle ->
                                                    engine.setShuffle(shuffle)
                                                    engine.playQueue(list, idx)
                                                },
                                                onToggleLike = { song ->
                                                    settings.toggleLike(song.videoId)
                                                },
                                                contentPadding = innerPad,
                                            )
                                            DesktopRoute.LOCAL -> DesktopDetailPage(
                                                data = DetailPageData(
                                                    id = "local",
                                                    title = "Local Music",
                                                    subtitle = if (prefs.watchedFolders.isEmpty()) "Add a folder in Settings" else prefs.watchedFolders.joinToString(", "),
                                                    artworkUrl = null,
                                                    editionBadge = "IN-PLACE",
                                                    isAlbum = false,
                                                    songs = localTracks.map { it.toSong() },
                                                ),
                                                currentVideoId = currentSong?.videoId,
                                                likedIds = likedIds,
                                                pinned = false,
                                                onBack = null,
                                                onTogglePin = null,
                                                onPlaySongs = { list, idx, shuffle ->
                                                    engine.setShuffle(shuffle)
                                                    engine.playQueue(list, idx)
                                                },
                                                onToggleLike = { song ->
                                                    settings.toggleLike(song.videoId)
                                                },
                                                contentPadding = innerPad,
                                            )
                                            DesktopRoute.SETTINGS -> DesktopSettingsPage(
                                                settings = settings,
                                                engineStatus = engineStatus,
                                                onOutputModeChanged = { mode -> engine.setOutputDevice(prefs.audioDeviceId, mode) },
                                                onCrossfadeChanged = { sec -> engine.setCrossfadeSeconds(sec) },
                                                onEqChanged = { preset, bands ->
                                                    settings.update { it.copy(eqPreset = preset, eqBandsDb = bands) }
                                                    engine.setEqualizer(bands, preset != "Off")
                                                },
                                                onReplayGainChanged = { engine.setReplayGain(it) },
                                                onRescanFolders = {
                                                    scope.launch {
                                                        localLibrary.scan(settings.state.value.watchedFolders)
                                                        showToast("Scanned ${localLibrary.tracks.value.size} local tracks")
                                                    }
                                                },
                                                onCheckUpdates = ::checkUpdates,
                                                contentPadding = innerPad,
                                            )
                                        }
                                    }
                                }
                            }

                            Spacer(Modifier.height(10.dp))

                            DesktopMiniPlayer(
                                snapshot = snap,
                                liked = currentSong?.videoId in likedIds,
                                artworkAccent = artworkAccent,
                                adaptiveGlassTint = prefs.adaptiveGlassTint,
                                onToggleLike = {
                                    currentSong?.let { song ->
                                        settings.toggleLike(song.videoId)
                                    }
                                },
                                onPlayPause = { engine.playPause() },
                                onPrevious = { engine.previous() },
                                onNext = { engine.next() },
                                onToggleShuffle = { engine.setShuffle(!snap.shuffle) },
                                onCycleRepeat = {
                                    engine.setRepeatMode((snap.repeatMode + 1) % 3)
                                },
                                onSeekFraction = { engine.seekFraction(it) },
                                onVolumeChange = { engine.setVolume(it) },
                                onToggleMute = { engine.toggleMute() },
                                onOpenLyrics = {
                                    if (currentSong != null) {
                                        settings.setLastPlayerScreen(LastPlayerScreen.LYRICS)
                                        playerExpanded = true
                                    }
                                },
                                onOpenQueue = {
                                    if (currentSong != null) {
                                        settings.setLastPlayerScreen(LastPlayerScreen.QUEUE)
                                        playerExpanded = true
                                    }
                                },
                                onExpand = {
                                    if (currentSong != null) playerExpanded = true
                                },
                            )
                        }

                        // Expanded Tablet-Mode Split Player (LandscapePlayer via NowPlayingScreen)
                        androidx.compose.animation.AnimatedVisibility(
                            visible = playerExpanded && currentSong != null,
                            enter = fadeIn() + slideInVertically { it / 6 },
                            exit = fadeOut() + slideOutVertically { it / 6 },
                            modifier = Modifier.fillMaxSize(),
                        ) {
                            val song = currentSong ?: return@AnimatedVisibility
                            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                                NowPlayingScreen(
                                    song = song,
                                    playedBy = null,
                                    isPlaying = snap.isPlaying,
                                    isLoading = snap.isLoading,
                                    position = playbackPosition,
                                    durationMs = snap.durationMs,
                                    audioVersionSwitching = false,
                                    qualityUpgraded = false,
                                    queue = snap.queue,
                                    queueIndex = snap.queueIndex,
                                    hasPrevious = snap.hasPrevious,
                                    hasNext = snap.hasNext,
                                    repeatMode = snap.repeatMode,
                                    shuffleEnabled = snap.shuffle,
                                    autoplayEnabled = prefs.autoplayEnabled,
                                    signedIn = true,
                                    accountName = prefs.deviceName,
                                    likeStatus = if (song.videoId in likedIds) LikeStatus.LIKE else LikeStatus.INDIFFERENT,
                                    onToggleLike = {
                                        settings.toggleLike(song.videoId)
                                    },
                                    onPlayPause = { engine.playPause() },
                                    onNext = { engine.next() },
                                    onPrevious = { engine.previous() },
                                    previousRestarts = { snap.positionMs > 3_000L },
                                    currentPlaybackSong = { engine.snapshot.value.currentSong },
                                    onBlockedControl = {},
                                    onSeek = { engine.seekTo(it) },
                                    onSeekFraction = { engine.seekFraction(it) },
                                    onToggleShuffle = { engine.setShuffle(!snap.shuffle) },
                                    onCycleRepeat = { engine.setRepeatMode((snap.repeatMode + 1) % 3) },
                                    onToggleAutoplay = { settings.update { it.copy(autoplayEnabled = !it.autoplayEnabled) } },
                                    onJumpTo = { engine.jumpTo(it) },
                                    onRemoveFromQueue = { engine.removeFromQueue(it) },
                                    onMoveInQueue = { from, to -> engine.moveInQueue(from, to) },
                                    onClearQueue = { engine.clearQueue() },
                                    onOpenMenu = { playerExpanded = false },
                                    onOpenAlbum = { albumId ->
                                        playerExpanded = false
                                        openBrowse(albumId, song.albumName ?: "Album", song.artist, song.thumbnailUrl, true)
                                    },
                                    onOpenArtist = { _, name ->
                                        playerExpanded = false
                                        activeRoute = DesktopRoute.SEARCH
                                        searchQuery = name
                                        runSearch(name, SearchFilter.ARTISTS)
                                    },
                                    onOpenPlaybackSource = { playerExpanded = false },
                                    onListenTogether = {},
                                    lyrics = currentLyrics,
                                    lyricsSource = currentLyricsSource,
                                    lyricsProviderStates = currentLyricsStates,
                                    onSelectLyricsProvider = { src ->
                                        scope.launch {
                                            val result = lyricsService.fetch(song, settings.lyricsSourceOrder.value, preferredSource = src)
                                            currentLyrics = result.lines
                                            currentLyricsSource = result.source
                                            currentLyricsStates = result.providerStates
                                        }
                                    },
                                    lyricsUnavailable = lyricsUnavailable,
                                    lyricsOffsetOpen = lyricsOffsetOpen,
                                    onDismissLyricsOffset = { lyricsOffsetOpen = false },
                                    windowWidth = maxWidth,
                                    windowHeight = maxHeight,
                                    design = PlayerDesign(
                                        adjustableSplit = true,
                                        splitWidth = prefs.playerSplitWidth,
                                        saveSplit = { w -> settings.update { it.copy(playerSplitWidth = w.coerceIn(0.42f, 0.58f)) } },
                                        restoreInfo = prefs.restorePlayerInfo,
                                        saveInfo = { r -> settings.update { it.copy(restorePlayerInfo = r) } },
                                    ),
                                )
                            }
                        }

                        SnackbarHost(
                            hostState = snackbarHostState,
                            modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 94.dp),
                        )
                    }
                }

            }
        }
    }
}
