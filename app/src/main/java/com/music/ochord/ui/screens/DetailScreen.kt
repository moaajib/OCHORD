package com.music.ochord.ui.screens

import com.music.ochord.ui.components.trackArtSize
import android.os.Build
import com.music.ochord.R

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
import com.music.ochord.ui.components.continuous
import com.music.ochord.ui.components.FadingText
import com.music.ochord.ui.components.longPressMenuClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import com.music.ochord.data.model.LibraryState
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.AddCircleOutline
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarBorder
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.BlurredEdgeTreatment
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.foundation.focusGroup
import androidx.compose.foundation.layout.imePadding
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.border
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import coil3.compose.LocalPlatformContext
import coil3.compose.AsyncImagePainter
import coil3.request.ImageRequest
import coil3.request.transformations
import androidx.compose.runtime.mutableIntStateOf
import kotlinx.coroutines.delay
import androidx.compose.ui.layout.layout
import androidx.compose.ui.unit.Constraints
import androidx.compose.material.icons.automirrored.rounded.QueueMusic
import androidx.compose.material.icons.rounded.Album
import com.music.ochord.data.LocalGroups
import com.music.ochord.data.matchesSearch
import com.music.ochord.data.sortedForLibrary
import com.music.ochord.data.useTrackTags
import com.music.ochord.ui.components.CoverPlaceholder
import com.music.ochord.data.canvas.AppleArtistArt
import com.music.ochord.data.DebugLog as Log
import com.music.ochord.data.canvas.AppleArtistArtRepository
import com.music.ochord.data.canvas.appleCatalogue
import com.music.ochord.data.canvas.keyColors
import dev.chrisbanes.haze.materials.ExperimentalHazeMaterialsApi
import dev.chrisbanes.haze.materials.HazeMaterials
import com.music.ochord.data.canvas.CanvasArtwork
import com.music.ochord.data.canvas.CanvasSource
import com.music.ochord.data.canvas.CanvasRepository
import com.music.ochord.data.model.BrowseType
import com.music.ochord.data.model.DetailPage
import com.music.ochord.data.model.CARD_ART_PX
import com.music.ochord.data.model.HEADER_ART_PX
import com.music.ochord.data.model.ROW_ART_PX
import com.music.ochord.data.model.HomeShelf
import com.music.ochord.data.model.ShelfItem
import com.music.ochord.data.settings.SongSort
import com.music.ochord.data.model.Song
import com.music.ochord.data.model.SubscriptionState
import com.music.ochord.data.model.UiState
import com.music.ochord.data.model.artworkAt
import com.music.ochord.data.model.durationMillis
import com.music.ochord.data.model.playingRowMatcher
import com.music.ochord.data.settings.AppSettings
import com.music.ochord.download.DownloadState
import com.music.ochord.download.Downloads
import androidx.compose.foundation.layout.heightIn
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.launch
import com.music.ochord.ui.components.SearchField
import com.music.ochord.ui.components.DownloadedBadge
import com.music.ochord.ui.components.ExplicitSongTitle
import com.music.ochord.ui.components.FavouriteSongsTile
import com.music.ochord.ui.components.displayFavouriteSongsTitle
import com.music.ochord.ui.components.isFavouriteSongsId
import com.music.ochord.ui.components.LIBRARY_GRID_SPACING
import com.music.ochord.ui.components.MessageState
import com.music.ochord.ui.components.PAGE_GUTTER
import com.music.ochord.ui.components.NUMBERED_ROW_DIVIDER_INSET
import com.music.ochord.ui.components.RowMoreButton
import com.music.ochord.ui.components.ROW_DIVIDER_INSET
import com.music.ochord.ui.components.SHELF_CARD_WIDTH
import com.music.ochord.ui.components.SongRow
import com.music.ochord.ui.components.SearchPlayingBars
import com.music.ochord.ui.components.libraryGrid
import com.music.ochord.ui.components.lightweightLiquidGlass
import com.music.ochord.ui.components.thumbnailBorder
import com.music.ochord.ui.components.detailSkeleton
import com.music.ochord.ui.components.topBarContentPadding
import com.music.ochord.ui.components.trackColumnWidth
import com.music.ochord.ui.haptics.Haptic
import com.music.ochord.ui.haptics.rememberHaptics
import com.music.ochord.ui.icons.OchordIcons
import com.music.ochord.ui.graphics.FADE_CURVE_STOPS
import com.music.ochord.ui.graphics.smootherStep
import com.music.ochord.ui.player.CanvasArtworkPlayer
import com.music.ochord.ui.theme.ArtworkPalette
import com.music.ochord.ui.theme.rememberArtworkPalette
import kotlin.math.roundToInt
import java.util.Locale

private const val MAX_ARTIST_SONGS = 20
private const val SONGS_PER_COLUMN = 4
private const val ARTIST_ROW_MAX_ITEMS = 5

/** The artist photo, very slightly taller than it is wide. */
private const val ARTIST_PHOTO_RATIO = 0.95f

/** The framed sleeve on a release page, as a fraction of the page width. */
private const val SLEEVE_FRACTION = 0.76f

/** ...and of its height, so a landscape window still shows the title under it. */
private const val SLEEVE_MAX_HEIGHT = 0.5f

private val SLEEVE_SHAPE = RoundedCornerShape(12.dp)
private val SLEEVE_SHADOW = 18.dp

/** Shuffle and Add to Library either side of the release page's Play pill. */
private val RELEASE_SIDE_BUTTON = 50.dp
private val PILL_SHAPE = RoundedCornerShape(12.dp)

/**
 * Where the search field sits once it is open — directly under the header,
 * which is item zero. The one place that has to know, so that opening the
 * search can carry the page up to it.
 */
private const val SEARCH_ITEM_INDEX = 1

/** The inset the header text and the action pills share. */
private val HEADER_GUTTER = PAGE_GUTTER + 8.dp

/** Extra breathing room for the editorial copy on album and artist pages. */
private val ABOUT_GUTTER = PAGE_GUTTER + 6.dp

/** The artist bio and everything below it: the page edge every page shares. */
private val ARTIST_CONTENT_GUTTER = PAGE_GUTTER

/**
 * How far past the foot of the artist photo the name is allowed to hang.
 *
 * Sat flush to the bottom of the picture it lands wherever the picture happens
 * to be busy, and on a photo with anything going on down there the name reads
 * as part of it rather than as a caption to it. Dropped clear, it sits on the
 * blurred colour instead, which has nothing in it to compete.
 */
private val HEADER_DROP = 44.dp

/** How far the artist name/logo and everything under it sit above the usual [HEADER_DROP]. */
private val ARTIST_HEADER_LIFT = 64.dp

/** The artist action row: a large Play flanked by two smaller glass circles. */
private val ARTIST_PLAY_BUTTON = 76.dp

/** A larger share of a smaller circle than the release headers' 0.44. */
private const val ARTIST_PLAY_ICON_SCALE = 0.56f
private val ARTIST_SIDE_BUTTON = 54.dp
private val ARTIST_ACTION_GAP = 24.dp

/** The title logo's widest share of the page, and tallest share of the photo. */
private const val ARTIST_LOGO_WIDTH = 0.82f

/** The signature closing the About section. */
private val ABOUT_LOGO_HEIGHT = 56.dp

/** A signature is drawn at this share of a title logo's size. */
private const val SIGNATURE_SCALE = 0.7f
private const val ARTIST_LOGO_MAX_HEIGHT = 0.30f

private const val LOGO_RETRIES = 2
private const val LOGO_RETRY_DELAY_MS = 800L

/** Vector signatures decode at this width so small files stay crisp laid out large. */
private const val SVG_DECODE_WIDTH = 1600

private val CREDIT_SEPARATOR = Regex(""",\s|\s&\s|\s(?:x|and|feat\.?|ft\.?|with)\s""", RegexOption.IGNORE_CASE)

/** Whether this reads as several artists credited together rather than one name. */
private fun String.looksLikeCredit() = CREDIT_SEPARATOR.containsMatchIn(this)

/**
 * Album / artist / playlist page. Rendered inside the main content area
 * rather than as a sheet, so the tab bar and mini player stay visible.
 *
 * The page paints itself in the artwork's own colours — one solid tint behind
 * everything, secondary text in a lighter shade of the same hue, and an accent
 * taken off the sleeve for whatever is playing. See [rememberArtworkPalette]
 * for how those are derived and kept legible.
 *
 * A release is one layer: the list, sleeve and all, on a flat colour. An
 * artist page adds [PageBackground] under it — the photograph, dissolving into
 * the tint — since that picture runs edge to edge up under the bar. Nothing in
 * either is re-blurred while the page scrolls.
 */
@Composable
fun DetailScreen(
    page: DetailPage,
    sharedPalette: ArtworkPalette? = null,
    currentSong: Song?,
    isPlaying: Boolean,
    onAddRelease: (List<Song>) -> Unit,
    onTogglePlayback: () -> Unit,
    onSongClick: (List<Song>, Int) -> Unit,
    onSongLongPress: (Song) -> Unit,
    onSongSwipe: (Song) -> Unit,
    /** Dual-direction swipe on playlist rows: start→end plays next. */
    onSongSwipeNext: ((Song) -> Unit)? = null,
    /** Dual-direction swipe on playlist rows: end→start adds to queue. */
    onSongSwipeQueue: ((Song) -> Unit)? = null,
    onShuffle: (List<Song>) -> Unit,
    /** The Play button: the songs from the top, in order. */
    onPlay: (List<Song>) -> Unit,
    onSectionItemClick: (ShelfItem) -> Unit,
    onArtistClick: (String, String) -> Unit,
    onAddSuggested: (Song) -> Unit,
    contentPadding: PaddingValues,
    modifier: Modifier = Modifier,
    listState: LazyListState = rememberLazyListState(),
    activeShelf: HomeShelf? = null,
    onActiveShelfChange: (HomeShelf?) -> Unit = {},
    /**
     * Holding one of the album cards on an artist page — the same menu the
     * shelves on every other tab open, so a release can be queued from
     * wherever it is seen rather than only from its own page.
     */
    onSectionItemLongPress: ((ShelfItem) -> Unit)? = null,
    /**
     * Whether the filter box is open under the header. Owned by the caller
     * because the control that opens it sits in the top bar, beside the sort
     * and overflow buttons, not on this page.
     */
    searching: Boolean = false,
    onSearchingChange: (Boolean) -> Unit = {},
    /** Unsaved public releases show Add here. Downloads remain available in the menu. */
    onAddToLibrary: (() -> Unit)? = null,
    /** Batch download for Playlists, Favourite Songs, or Albums already saved in Library. */
    onDownloadAll: (() -> Unit)? = null,
    /** Opens the Remove Downloads / Delete from Library dialog when tapping a completed playlist checkmark. */
    onManageDownloaded: (() -> Unit)? = null,
    /** Fallback creator/admin name shown on playlists (e.g., Favourite Songs). */
    defaultCreatorName: String? = null,
    /** Video IDs currently favourited, for the subtle star indicator on playlist song rows. */
    likedVideoIds: Set<String> = emptySet(),
    /** Called when tapping the bottom "Add Songs" row when no Suggested Songs exist to scroll to. */
    onAddSongs: (() -> Unit)? = null,
    /** Refreshes the Suggested Songs batch on playlist pages. */
    onRefreshSuggested: (() -> Unit)? = null,
    refreshingSuggested: Boolean = false,
    /** Optional sync notice shown only on imported playlists awaiting YouTube Music sync. */
    syncBannerText: String? = null,
    syncActionLabel: String? = null,
    onSyncNow: (() -> Unit)? = null,
    onDismissSync: (() -> Unit)? = null,
    /**
     * Subscribes to this artist's channel, or unsubscribes —
     * [DetailPage.subscription] says which way round. Hidden for guests or when unavailable.
     */
    onToggleSubscription: (() -> Unit)? = null,
    /** Library state of releases shown as cards on this page, by browse id. */
    releaseLibrary: Map<String, LibraryState> = emptyMap(),
    onLoadReleaseLibrary: ((String) -> Unit)? = null,
    /** Null where saving isn't offered — a guest. */
    onToggleReleaseLibrary: ((String) -> Unit)? = null,
    /**
     * How the track list is ordered — the release's own running order by
     * default, or alphabetical. Owned by the caller rather than this page
     * because the control for it lives in the top bar, alongside the account
     * photo, not in this header.
     */
    songSort: SongSort = SongSort.DEFAULT,
    /**
     * Set when this page is a device folder — Downloads, Local Music and the
     * like. The header is the same as any playlist's; under it, instead of one
     * running order, come the folder's Songs / Artists / Albums tabs. See
     * [LocalFolder].
     */
    folder: LocalFolder? = null,
    /** True ONLY when this page was opened from Library → Downloaded; displays per-song quality badges. */
    showDownloadFormat: Boolean = false,
    /**
     * Set while this playlist's songs are being rearranged: drawn in place of
     * the track list, over the same page colour, and handed the page's
     * [ArtworkPalette] so it reads as this page rather than a sheet over it.
     */
    reorder: (@Composable (ArtworkPalette) -> Unit)? = null,
) {
    val rawSongs = (page.songs as? UiState.Success)?.data.orEmpty()
    // A folder keeps its own sort — the one its top bar menu sets — rather
    // than the per-page one a release takes.
    val folderSort = folder?.sort
    val songs = remember(rawSongs, songSort, folderSort) {
        if (folderSort != null) rawSongs.sortedForLibrary(folderSort) else rawSongs.sortedForDetail(songSort)
    }
    // What a numbered row shows regardless of [songSort] — an album's track
    // numbers are the sleeve's own and must not relabel themselves to match
    // wherever a sort put the row. An album grouped off a device's files
    // numbers from its tags where they say, since a release with a track
    // missing must not renumber the rest.
    val originalTrackNumbers = remember(rawSongs) {
        val byTag = rawSongs.useTrackTags()
        rawSongs.withIndex().associate { (i, s) -> s.videoId to ((if (byTag) s.trackNumber else null) ?: (i + 1)) }
    }
    val isArtist = page.type == BrowseType.ARTIST
    val albumPage = page.type == BrowseType.ALBUM
    val isPlaylistPage = page.type == BrowseType.PLAYLIST && folder == null
    val cover = page.thumbnailUrl
    // Whether the top release card's album is already saved isn't on the shelf
    // item; it is read off the album once, as soon as the card is known.
    val topReleaseId = if (isArtist) page.sections.topRelease()?.browseId else null
    LaunchedEffect(topReleaseId) { topReleaseId?.let { onLoadReleaseLibrary?.invoke(it) } }
    // Apple Music's hero photo and title logo for this artist, found by name and
    // confirmed by a shared title in both catalogues — so it waits for the
    // page's songs. Null until (and unless) it arrives; the YouTube header
    // stands in meanwhile.
    var appleArt by remember(page.browseId) {
        mutableStateOf(if (isArtist) AppleArtistArtRepository.cached(page.browseId) else null)
    }
    val songsLoading = page.songs is UiState.Loading
    LaunchedEffect(page.browseId, page.title, songsLoading) {
        if (isArtist && !songsLoading) {
            appleArt = AppleArtistArtRepository.artFor(page.browseId, page.title) { page.appleCatalogue() } ?: appleArt
        }
    }
    val glassMode by AppSettings.adaptiveGlassMode.collectAsStateWithLifecycle()
    val neutral = !glassMode.enabled || (isPlaylistPage && sharedPalette == null)
    val scheme = MaterialTheme.colorScheme
    val isDark = scheme.background.luminance() < 0.5f
    val dynamicPalette = if (neutral) null else if (sharedPalette != null) {
        com.music.ochord.ui.theme.animatedArtworkPalette(sharedPalette)
    } else rememberArtworkPalette(
        imageUrl = appleArt?.heroUrl ?: cover,
        keyColors = if (isPlaylistPage) null else appleArt?.stillKeyColors,
        album = glassMode.artworkBrightness,
    )
    val palette = remember(neutral, dynamicPalette, scheme, isDark) {
        if (dynamicPalette == null) {
            ArtworkPalette(
                background = scheme.background,
                wash = scheme.background,
                elevated = if (isDark) Color(0xFF1C1C1E) else Color(0xFFE7E9EF),
                accent = scheme.onBackground,
                onBackground = scheme.onBackground,
                onBackgroundVariant = scheme.onSurfaceVariant,
                divider = if (isDark) Color.White.copy(alpha = 0.12f) else Color.Black.copy(alpha = 0.10f),
            )
        } else {
            dynamicPalette
        }
    }

    // Narrowing the running order in place — the release equivalent of the
    // filter box on the Local Music tab, and the one thing a long track list
    // needs that scrolling can't give it. [searching] says whether it is open;
    // the text itself is the page's, and goes when the box does: a filter left
    // on an album that was closed and reopened would be a page that appears to
    // have lost most of its tracks.
    var query by rememberSaveable(page.browseId) { mutableStateOf("") }
    // Whether the field still owes the keyboard an appearance. Held here rather
    // than in the field, which is a row in a lazy list: scrolled out of sight it
    // is disposed, and a field that asks for focus every time it is composed
    // would throw the keyboard back up each time it scrolled into view.
    val scope = rememberCoroutineScope()
    var focusSearch by remember(page.browseId) { mutableStateOf(false) }
    val closeSearch = { onSearchingChange(false) }
    // Back closes the search first — this handler is registered after the one
    // that pops the page, so it is the one that answers while it's enabled.
    BackHandler(enabled = searching) { closeSearch() }

    // Each surviving row still knows where it sat in the full running order, so
    // an album's track numbers stay the album's rather than becoming positions
    // in the filtered list.
    val matches = remember(songs, query) { songs.matching(query) }
    // What a tap plays: the filtered set of tracks currently standing in the
    // list. When no filter is active, matches contains the full running order
    // and plays the complete release/playlist from the tapped position.
    val queue = remember(matches, songs, query) { if (query.isBlank()) songs else matches.map { it.value } }
    // Never a track the playlist already holds: one added from elsewhere
    // while the page is open leaves the suggestions it was in.
    val suggested = remember(page.suggestedSongs, songs, query) {
        if (page.suggestedSongs.isEmpty()) return@remember emptyList<Song>()
        val inPlaylist = songs.mapTo(HashSet()) { it.videoId }
        page.suggestedSongs.filterNot { it.videoId in inPlaylist }.matching(query).map { it.value }
    }

    // A device folder's tab and Downloads selection. The selection answers
    // Back before the search does: it is registered after it, so it is asked
    // first while it is on.
    val folderState = folder?.state
    val folderGroups = if (folder != null && folderState != null) {
        rememberLocalFolderGroups(page.browseId, folder, folderState.tab, rawSongs, query)
    } else {
        emptyList()
    }
    BackHandler(enabled = folderState?.selecting == true) { folderState?.clear() }

    // What marks a row as already downloaded, tinted from the sleeve like the
    // rest of the page. Null on any page that is itself a reading of this
    // device — the Downloads folder, one downloaded playlist — where every row
    // qualifies and the badge would be decoration rather than information.
    val downloadedTint = palette.accent.takeUnless { page.browseId.startsWith("local:") }
    val noTracksText = stringResource(R.string.no_tracks_here)

    // Animated cover art on the header, the same feature the player has.
    // Albums only: a playlist's artwork is a collage and an artist page's is a
    // photograph, and neither is something a label publishes a canvas for.
    val canvasEnabled by AppSettings.animatedCanvas.collectAsStateWithLifecycle()
    val prioritizeSpotifyCanvas by AppSettings.effectivePrioritizeSpotifyCanvas.collectAsStateWithLifecycle()
    val disableSpotifyCanvas by AppSettings.disableSpotifyCanvas.collectAsStateWithLifecycle()
    // The credit line the header shows is the artist as far as the catalogue
    // services are concerned. A browse card's subtitle sometimes omits it, in
    // which case the tracks themselves know who it is.
    val credit = page.headerLines(songs.size).first.ifBlank { songs.firstOrNull()?.artist.orEmpty() }
    val edition = if (albumPage) rememberAlbumEdition(page, credit, rawSongs) else null
    var canvas by remember(page.browseId) { mutableStateOf<CanvasArtwork?>(null) }
    LaunchedEffect(page.browseId, page.title, credit, canvasEnabled, prioritizeSpotifyCanvas, disableSpotifyCanvas) {
        // An artist's clip is set below, by the lookup that finds it.
        if (isArtist) return@LaunchedEffect
        if (!canvasEnabled || page.type != BrowseType.ALBUM) {
            canvas = null
            return@LaunchedEffect
        }
        // As on the player: the credit fills in once the tracks load, so this
        // can run twice. Keep a clip that is already playing if the second
        // pass comes back empty.
        if (disableSpotifyCanvas && canvas?.source == CanvasSource.SPOTIFY) canvas = null
        canvas = CanvasRepository.canvasForAlbum(page.title, credit) ?: canvas
    }
    val visibleCanvas = canvas?.takeIf { !disableSpotifyCanvas || it.source != CanvasSource.SPOTIFY }

    // Only album and folder search scroll into position. Playlist search stays above the list.
    val searchInset = topBarContentPadding()
    val searchStop = with(LocalDensity.current) { searchInset.roundToPx() }
    var playlistSearchFocused by remember(page.browseId) { mutableStateOf(false) }
    val inspectingPlaylist = isPlaylistPage && (playlistSearchFocused || query.isNotEmpty())
    val focusManager = androidx.compose.ui.platform.LocalFocusManager.current
    BackHandler(enabled = inspectingPlaylist) {
        query = ""
        focusManager.clearFocus()
    }
    var wasInspecting by remember(page.browseId) { mutableStateOf(false) }
    LaunchedEffect(inspectingPlaylist, query) {
        // Stable item keys would otherwise anchor the first result and crop the restored cover.
        if (inspectingPlaylist || wasInspecting) listState.scrollToItem(0)
        wasInspecting = inspectingPlaylist
    }
    LaunchedEffect(searching) {
        if (searching) {
            focusSearch = true
            listState.animateScrollToItem(SEARCH_ITEM_INDEX, -searchStop)
        } else {
            query = ""
        }
    }

    AnimatedContent(
        targetState = activeShelf,
        transitionSpec = {
            fadeIn(animationSpec = tween(220)) togetherWith fadeOut(animationSpec = tween(180))
        },
        label = "artist_shelf_transition",
        modifier = modifier.fillMaxSize(),
    ) { targetShelf ->
        if (targetShelf == null) {
            // An artist's photograph dissolves into [ArtworkPalette.wash]; a
            // release's sleeve sits framed on one flat colour with nothing to
            // dissolve, so it takes the same [ArtworkPalette.background] the
            // bars at either end of the screen are already fading into.
            val pageColor = if (isArtist) palette.wash else palette.background
            BoxWithConstraints(
                Modifier.fillMaxSize().background(pageColor)
                    .then(if (isPlaylistPage) Modifier.imePadding() else Modifier),
            ) {
                // Measured rather than read off the window. The player runs
                // full-screen at every window size, so this page's own width in
                // landscape is the *whole* window. Straight off that width, the ratio hands back
                // a picture taller than the window itself — the artwork and track list
                // end up scrolled out of sight beneath what reads as a blank page.
                // Capping against the window's own height is what keeps the ratio's
                // math honest once the width it's fed is no longer guaranteed to be
                // the narrow one it was written for.
                val artHeight = (maxWidth / ARTIST_PHOTO_RATIO).coerceAtMost(maxHeight * 0.61f)
                val artistSections = remember(page.sections) { page.sections.filter { it.items.isNotEmpty() } }
                var chosenSection by rememberSaveable(page.browseId) { mutableStateOf<String?>(null) }
                val sections = remember(artistSections, chosenSection, isArtist) {
                    if (isArtist) artistSections.filter { it.title == chosenSection }.ifEmpty { artistSections }
                    else artistSections
                }
                // The keyboard changes the list viewport, not the size of the sleeve.
                val windowHeight = with(LocalDensity.current) {
                    androidx.compose.ui.platform.LocalWindowInfo.current.containerSize.height.toDp()
                }
                val sleeveHeight = if (isPlaylistPage && windowHeight > 0.dp) windowHeight else maxHeight
                val sleeveSize = (maxWidth * SLEEVE_FRACTION).coerceAtMost(sleeveHeight * SLEEVE_MAX_HEIGHT)
                val releaseHeight = (maxWidth * 4f / 3f).coerceAtMost(maxHeight * .69f)
                val currentRelease = currentSong?.playbackSourceId == page.browseId &&
                    currentSong.playbackSourceType == com.music.ochord.data.model.PlaybackSourceType.BROWSE
                // A folder's grid view: the same column count the Library's
                // "Show all" grids reach at this width.
                val gridColumns = libraryGrid(maxWidth - PAGE_GUTTER * 2).columns

                // The artist photo is drawn behind the list rather than in it, so
                // both need to agree on its height without being able to ask each
                // other — see [artHeight]. A release has no such layer: its sleeve
                // is an ordinary item at the top of the list.
                if (isArtist) {
                    PageBackground(
                        page = page,
                        palette = palette,
                        canvas = visibleCanvas,
                        artHeight = artHeight,
                        listState = listState,
                        heroUrl = appleArt?.heroUrl,
                        modifier = Modifier.matchParentSize(),
                    )
                }

                if (reorder != null) {
                    reorder(palette)
                } else Column(Modifier.fillMaxSize()) {
                    // The field belongs to the toolbar, outside the moving list and its IME insets.
                    if (isPlaylistPage) {
                        SearchField(
                            query = query,
                            onQueryChange = { query = it },
                            onSubmit = {},
                            placeholder = "Search in Playlist",
                            modifier = Modifier.fillMaxWidth()
                                .padding(horizontal = PAGE_GUTTER)
                                .padding(top = searchInset, bottom = 14.dp)
                                .onFocusChanged { playlistSearchFocused = it.hasFocus }
                                .focusGroup(),
                        )
                    }
                    LazyColumn(
                        state = listState,
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(bottom = contentPadding.calculateBottomPadding()),
                    ) {
            if (!inspectingPlaylist) item(key = "header", contentType = "header") {
                if (isArtist) {
                    ArtistHeader(page = page, palette = palette, artHeight = artHeight, appleArt = appleArt, scroll = listState)
                } else {
                    ReleaseHeader(
                        edition = edition,
                        page = page,
                        artHeight = releaseHeight,
                        playing = currentRelease && isPlaying,
                        onAddRelease = { onAddRelease(songs) },
                        palette = palette,
                        sleeveSize = sleeveSize,
                        canvas = visibleCanvas,
                        songs = songs,
                        onPlay = { if (currentRelease) onTogglePlayback() else onPlay(songs) },
                        onShuffle = { onShuffle(songs) },
                        // A folder's credit says where its tracks live, not who made them.
                        onArtistClick = onArtistClick.takeIf { folder == null },
                        onAddToLibrary = onAddToLibrary,
                        onDownloadAll = onDownloadAll,
                        onManageDownloaded = onManageDownloaded,
                        isPlaylistPage = isPlaylistPage,
                        defaultCreatorName = defaultCreatorName,
                    )
                }
            }

            if (isPlaylistPage) {
                if (!syncBannerText.isNullOrBlank() && !playlistSearchFocused && query.isEmpty()) {
                    item(key = "sync-banner") {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = PAGE_GUTTER).padding(bottom = 12.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(palette.elevated)
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Text(
                                text = syncBannerText,
                                style = MaterialTheme.typography.bodySmall,
                                color = palette.onBackgroundVariant,
                                modifier = Modifier.weight(1f),
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                            )
                            if (onSyncNow != null) {
                                Text(
                                    text = syncActionLabel ?: "Sync",
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                                    color = palette.onBackground,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .clickable(onClick = onSyncNow)
                                        .padding(horizontal = 8.dp, vertical = 4.dp),
                                )
                            }
                            if (onDismissSync != null) {
                                Text(
                                    text = "Skip",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = palette.onBackgroundVariant,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .clickable(onClick = onDismissSync)
                                        .padding(horizontal = 6.dp, vertical = 4.dp),
                                )
                            }
                        }
                    }
                }
            } else if (searching) {
                item(key = "search", contentType = "search") {
                    DetailSearchField(
                        query = query,
                        onQueryChange = { query = it },
                        onClose = closeSearch,
                        autoFocus = focusSearch,
                        onFocused = { focusSearch = false },
                        palette = palette,
                        type = page.type,
                    )
                }
            }

            val description = page.description

            if (songs.isNotEmpty() && isArtist) {
                item(key = "actions", contentType = "actions") {
                    ActionRow(
                        onPlay = { if (currentRelease) onTogglePlayback() else onPlay(songs) },
                        onShuffle = { onShuffle(songs) },
                        subscription = page.subscription?.takeIf { onToggleSubscription != null },
                        onToggleSubscription = onToggleSubscription,
                        bottomSpace = 22.dp,
                        playing = currentRelease && isPlaying,
                        background = palette.background,
                    )
                }
            }

            // The first release on the shelves below, pulled out as a card of its own.
            val topRelease = if (isArtist) page.sections.topRelease() else null
            if (topRelease != null) {
                item(key = "top-release", contentType = "top-release") {
                    TopReleaseCard(
                        item = topRelease,
                        palette = palette,
                        onClick = { onSectionItemClick(topRelease) },
                        onLongPress = onSectionItemLongPress?.let { { it(topRelease) } },
                        saved = topRelease.browseId?.let { releaseLibrary[it]?.saved },
                        onToggleSaved = onToggleReleaseLibrary?.let { toggle ->
                            topRelease.browseId?.let { id -> { toggle(id) } }
                        },
                    )
                }
            }

            // YouTube's own editorial blurb — an album or an artist only, per
            // [DetailPage.description]. A playlist never carries one, and the
            // section is skipped for it even on the rare response that does.
            //
            // On an artist page it closes the page, after the shelves, rather
            // than sitting between the action row and the songs.
            // The artist's counts close it, under the text, so a page whose blurb is
            // empty still gets the section for them.
            val hasStats = isArtist &&
                (page.subscriberCountText != null || page.monthlyListenerCount != null)
            val showAbout = (!description.isNullOrBlank() &&
                (page.type == BrowseType.ALBUM || isArtist)) || hasStats
            fun LazyListScope.aboutItem() {
                if (!showAbout) return
                item(key = "about", contentType = "about") {
                    // Clear of the last shelf above it.
                    Box(Modifier.padding(top = if (isArtist) 28.dp else 0.dp)) {
                    AboutSection(
                        title = stringResource(
                            if (isArtist) R.string.about_artist else R.string.about_album,
                        ),
                        text = description?.takeIf { it.isNotBlank() },
                        palette = palette,
                        horizontalPadding = if (isArtist) ARTIST_CONTENT_GUTTER else ABOUT_GUTTER,
                        stats = if (hasStats) {
                            {
                                ArtistStatsRow(
                                    subscriberCountText = page.subscriberCountText,
                                    monthlyListenerCount = page.monthlyListenerCount,
                                    palette = palette,
                                )
                            }
                        } else {
                            null
                        },
                    )
                    }
                }
            }
            if (!isArtist && !albumPage) aboutItem()

            when (val state = page.songs) {
                is UiState.Loading -> detailSkeleton(isArtist)
                is UiState.Error -> {
                    item(key = "Detail-single-1", contentType = "Detail-single-1") { MessageState(state.message) }
                    if (isPlaylistPage && !inspectingPlaylist &&
                        state.message == noTracksText
                    ) {
                        item(key = "playlist-add-songs-empty", contentType = "playlist-add-songs-empty") {
                            PlaylistAddSongsRow(
                                palette = palette,
                                onClick = { onAddSongs?.invoke() },
                            )
                        }
                        item(key = "playlist-summary-empty", contentType = "playlist-summary-empty") {
                            Text(
                                text = formatPlaylistSummary(emptyList()),
                                style = MaterialTheme.typography.bodyMedium,
                                color = palette.onBackgroundVariant,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = PAGE_GUTTER)
                                    .padding(top = 12.dp, bottom = 18.dp),
                            )
                        }
                    }
                }
                is UiState.Success -> if (folder != null && folderState != null) {
                    localFolderItems(
                        folder = folder,
                        state = folderState,
                        songs = queue,
                        groups = folderGroups,
                        query = query,
                        columns = gridColumns,
                        palette = palette,
                        currentSong = currentSong,
                        isPlaying = isPlaying,
                        onSongClick = onSongClick,
                        onSongLongPress = onSongLongPress,
                        onSongSwipe = onSongSwipe,
                    )
                } else if (isArtist) {
                    // An artist's full song list would bury the album shelves, so
                    // it pages sideways four at a time and stops at twenty.
                    item(key = "Detail-single-2", contentType = "Detail-single-2") {
                        val top = remember(state.data) { state.data.take(MAX_ARTIST_SONGS) }
                        val columns = remember(top) { top.chunked(SONGS_PER_COLUMN) }
                        val isCurrentRow = playingRowMatcher(top, currentSong)
                        SectionHeading(
                            title = stringResource(R.string.top_songs),
                            palette = palette,
                            horizontalPadding = ARTIST_CONTENT_GUTTER,
                        )
                        BoxWithConstraints {
                            val columnWidth = trackColumnWidth(maxWidth)
                            val topSongsState = rememberLazyListState()
                            LazyRow(
                                state = topSongsState,
                                contentPadding = PaddingValues(horizontal = ARTIST_CONTENT_GUTTER),
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                flingBehavior = rememberSnapFlingBehavior(lazyListState = topSongsState),
                            ) {
                                itemsIndexed(columns, key = { i, col -> "column:" + col.firstOrNull()?.videoId + ":" + i }, contentType = { _, _ -> "artist-column" }) { _, column ->
                                    Column(Modifier.width(columnWidth)) {
                                        column.forEach { song ->
                                            CompactSongRow(
                                                song = song,
                                                palette = palette,
                                                onClick = { onSongClick(top, top.indexOf(song)) },
                                                onLongPress = { onSongLongPress(song) },
                                                downloadedTint = downloadedTint,
                                                isCurrent = isCurrentRow(song),
                                                isPlaying = isCurrentRow(song) && isPlaying,
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                } else {
                    // Every row on an album carries the same sleeve, which is
                    // already the largest thing on the page — Apple Music
                    // numbers those rows instead, and so does this.
                    val numbered = page.type == BrowseType.ALBUM
                    val isCurrentRow = playingRowMatcher(queue, currentSong)
                    if (matches.isEmpty() && state.data.isNotEmpty()) {
                        item(key = "no-matches", contentType = "no-matches") {
                            MessageState(stringResource(R.string.nothing_matches, query))
                        }
                    }
                    if (isPlaylistPage && matches.isNotEmpty()) {
                        item(key = "playlist-top-divider", contentType = "playlist-top-divider") {
                            HorizontalDivider(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = PAGE_GUTTER)
                                    .padding(bottom = 6.dp),
                                thickness = 0.5.dp,
                                color = palette.divider,
                            )
                        }
                    }
                    itemsIndexed(
                        items = matches,
                        contentType = { _, _ -> "release-track" },
                        key = { _, entry -> "${entry.index}_${entry.value.videoId}" },
                    ) { position, entry ->
                        val song = entry.value
                        val isCurrent = isCurrentRow(song)
                        val isStarred = isPlaylistPage && (
                            isFavouriteSongsId(page.browseId) || song.videoId in likedVideoIds
                        )
                        Box(modifier = Modifier.fillMaxWidth()) {
                            val rowSong = if (showDownloadFormat && song.downloadFormat == null) {
                                song.copy(downloadFormat = com.music.ochord.download.Downloads.formatFor(song.videoId))
                            } else {
                                song
                            }
                            MaterialTheme(colorScheme = MaterialTheme.colorScheme.copy(
                                background = palette.background, onBackground = palette.onBackground,
                                onSurface = palette.onBackground, onSurfaceVariant = palette.onBackgroundVariant,
                                primary = palette.accent)) {
                            SongRow(
                                song = if (numbered) {
                                    rowSong
                                } else {
                                    rowSong.copy(thumbnailUrl = rowSong.thumbnailUrl ?: page.thumbnailUrl)
                                },
                                onClick = {
                                    onSongClick(queue, position)
                                },
                                onLongPress = { onSongLongPress(song) },
                                onSwipeToQueue = { onSongSwipe(song) },
                                onSwipeStartToEnd = if (isPlaylistPage) onSongSwipeNext?.let { fn -> { fn(song) } } else null,
                                onSwipeEndToStart = if (isPlaylistPage) onSongSwipeQueue?.let { fn -> { fn(song) } } else null,
                                rowBackground = Color.Transparent,
                                // The track's place on the release, not its place in
                                // what the filter — or a sort — left standing.
                                trackNumber = originalTrackNumbers[song.videoId].takeIf { numbered },
                                subtitleColor = palette.onBackgroundVariant,
                                downloadedTint = downloadedTint,
                                isCurrent = isCurrent,
                                isPlaying = isCurrent && isPlaying,
                                activeTint = palette.accent,
                                searchPlayingStyle = true,
                                showDownloadFormat = showDownloadFormat,
                                startPadding = if (isPlaylistPage) PLAYLIST_STAR_GUTTER else PAGE_GUTTER,
                                forceSquareArt = isPlaylistPage,
                                modifier = Modifier.fillMaxWidth(),
                            )
                            }
                            if (isStarred) {
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.CenterStart)
                                        .width(PLAYLIST_STAR_GUTTER),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Star,
                                        contentDescription = null,
                                        tint = Color(0xFFFFC107),
                                        modifier = Modifier.size(10.dp),
                                    )
                                }
                            }
                        }
                        if (position < matches.lastIndex) {
                            HorizontalDivider(
                                modifier = Modifier.padding(
                                    start = when {
                                        numbered -> NUMBERED_ROW_DIVIDER_INSET
                                        isPlaylistPage -> PLAYLIST_ROW_DIVIDER_INSET
                                        else -> ROW_DIVIDER_INSET
                                    },
                                ),
                                thickness = 0.5.dp,
                                color = palette.divider,
                            )
                        }
                    }
                    // Bottom "Add Songs" banner row + muted summary line on individual Playlists.
                    if (isPlaylistPage && !inspectingPlaylist) {
                        item(key = "playlist-add-songs", contentType = "playlist-add-songs") {
                            PlaylistAddSongsRow(
                                palette = palette,
                                onClick = {
                                    if (onAddSongs != null) {
                                        onAddSongs()
                                    } else if (suggested.isNotEmpty()) {
                                        val idx = listState.layoutInfo.totalItemsCount -
                                            suggested.size - 1
                                        if (idx >= 0) {
                                            scope.launch {
                                                listState.animateScrollToItem(idx)
                                            }
                                        }
                                    }
                                },
                            )
                        }
                        item(key = "playlist-summary", contentType = "playlist-summary") {
                            Text(
                                text = formatPlaylistSummary(songs),
                                style = MaterialTheme.typography.bodyMedium,
                                color = palette.onBackgroundVariant,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = PAGE_GUTTER)
                                    .padding(top = 12.dp, bottom = 18.dp),
                            )
                        }
                    }
                }
            }
            if (edition != null && songs.isNotEmpty() && !searching) {
                item(key = "album-summary", contentType = "album-summary") {
                    AlbumCredits(songs, edition, description, palette, Modifier.padding(horizontal = PAGE_GUTTER))
                }
            }
            // Tracks YouTube offers to round the playlist out, never folded
            // into the list above — see [DetailPage.suggestedSongs].
            if (isPlaylistPage && !inspectingPlaylist && (suggested.isNotEmpty() || refreshingSuggested)) {
                item(key = "suggested-card", contentType = "suggested-card") {
                    val isSuggestedCurrent = playingRowMatcher(suggested, currentSong)
                    SuggestedSongsCard(
                        suggested = suggested,
                        palette = palette,
                        downloadedTint = downloadedTint,
                        isCurrent = isSuggestedCurrent,
                        isPlaying = isPlaying,
                        onSongClick = { index -> onSongClick(suggested, index) },
                        onSongLongPress = onSongLongPress,
                        onAdd = onAddSuggested,
                        onRefresh = onRefreshSuggested,
                        refreshing = refreshingSuggested,
                    )
                }
            } else if (suggested.isNotEmpty()) {
                item(key = "suggested-heading", contentType = "suggested-heading") {
                    SectionHeading(stringResource(R.string.suggested), palette)
                }
                val isSuggestedCurrent = playingRowMatcher(suggested, currentSong)
                itemsIndexed(
                    suggested,
                    contentType = { _, _ -> "suggestion" },
                    key = { _, song -> "suggested-${song.videoId}" },
                ) { index, song ->
                    SuggestedSongRow(
                        song = song,
                        palette = palette,
                        onClick = { onSongClick(suggested, index) },
                        onLongPress = { onSongLongPress(song) },
                        onAdd = { onAddSuggested(song) },
                        downloadedTint = downloadedTint,
                        isCurrent = isSuggestedCurrent(song),
                        isPlaying = isSuggestedCurrent(song) && isPlaying,
                    )
                    if (index < suggested.lastIndex) {
                        HorizontalDivider(
                            modifier = Modifier.padding(start = ROW_DIVIDER_INSET),
                            thickness = 0.5.dp,
                            color = palette.divider,
                        )
                    }
                }
            }

            // Albums / Singles & EPs carousels (artist pages).
            if (isArtist && artistSections.size > 1) {
                item(key = "artist-discography", contentType = "artist-discography") {
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = ARTIST_CONTENT_GUTTER, vertical = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        val titles = listOf<String?>(null) + artistSections.map { it.title }.distinct()
                        items(titles, key = { it?.let { title -> "title:" + title } ?: "all" }, contentType = { "title" }) { title ->
                            val selected = title == chosenSection
                            val ink = palette.onBackground
                            Text(
                                text = title ?: androidx.compose.ui.res.stringResource(R.string.show_all),
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.SemiBold,
                                color = if (selected) palette.background else ink,
                                modifier = Modifier.clip(RoundedCornerShape(22.dp))
                                    .background(if (selected) ink else ink.copy(alpha = 0.11f))
                                    .clickable { chosenSection = title }
                                    .padding(horizontal = 17.dp, vertical = 13.dp),
                            )
                        }
                    }
                }
            }
            itemsIndexed(sections, key = { i, shelf -> "shelf:" + shelf.title + ":" + i }, contentType = { _, _ -> "shelf" }) { _, shelf ->
                val canShowAll = shelf.items.size > ARTIST_ROW_MAX_ITEMS
                val displayItems = remember(shelf.items) {
                    if (canShowAll) shelf.items.take(ARTIST_ROW_MAX_ITEMS) else shelf.items
                }
                Column(Modifier.padding(top = 22.dp)) {
                    SectionHeading(
                        title = shelf.title,
                        palette = palette,
                        onShowAll = if (canShowAll) { { onActiveShelfChange(shelf) } } else null,
                        horizontalPadding = ARTIST_CONTENT_GUTTER,
                    )
                    val carouselState = androidx.compose.runtime.key(shelf.title) { rememberLazyListState() }
                    LazyRow(
                        state = carouselState,
                        contentPadding = PaddingValues(horizontal = ARTIST_CONTENT_GUTTER),
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                        flingBehavior = rememberSnapFlingBehavior(lazyListState = carouselState),
                    ) {
                        itemsIndexed(displayItems, key = { i, card -> "card:" + (card.browseId ?: card.videoId ?: card.title) + ":" + i }, contentType = { _, _ -> "card" }) { _, item ->
                            SectionCard(
                                item = item,
                                palette = palette,
                                onClick = { onSectionItemClick(item) },
                                onLongPress = onSectionItemLongPress?.let { { it(item) } },
                                modifier = Modifier.width(if (item.isVideo) VIDEO_CARD_WIDTH else SHELF_CARD_WIDTH),
                            )
                        }
                    }
                }
            }
            if (isArtist || (albumPage && songs.isEmpty())) aboutItem()
                    }
                }

                if (folder != null && folderState != null && folderState.selecting) {
                    LocalFolderSelectionBar(
                        folder = folder,
                        state = folderState,
                        songs = songs,
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .padding(top = topBarContentPadding(), start = PAGE_GUTTER, end = PAGE_GUTTER),
                    )
                }

    }
} else {
    ArtistShelfGridPage(
        shelf = targetShelf,
        palette = palette,
        onItemClick = onSectionItemClick,
        onItemLongPress = onSectionItemLongPress,
        contentPadding = contentPadding,
    )
}
}
}

/** Album artwork dissolves behind the title. Playlist covers keep their text outside the image. */
@Composable
private fun ReleaseHeader(
    edition: com.music.ochord.data.canvas.AlbumEdition?,
    artHeight: Dp,
    playing: Boolean,
    onAddRelease: () -> Unit,
    page: DetailPage,
    palette: ArtworkPalette,
    sleeveSize: Dp,
    canvas: CanvasArtwork?,
    songs: List<Song>,
    onPlay: () -> Unit,
    onShuffle: () -> Unit,
    onArtistClick: ((String, String) -> Unit)?,
    onAddToLibrary: (() -> Unit)?,
    /** The Cached songs folder's: saves every track on it to Downloads. Null hides it. */
    onDownloadAll: (() -> Unit)? = null,
    onManageDownloaded: (() -> Unit)? = null,
    isPlaylistPage: Boolean = false,
    defaultCreatorName: String? = null,
) {
    val (credit, meta) = page.headerLines(songs.size, songs.playtime())
    val adminName = if (isPlaylistPage) {
        playlistCreatorName(credit, defaultCreatorName)
    } else {
        credit.ifBlank { songs.firstOrNull()?.artist.orEmpty() }
    }
    // Every row on a release carries the same credit — see [pageCredit] — so
    // the first one speaks for the whole page, the same source the rows'
    // own long-press "Open artist" already reads from.
    val artist = songs.firstOrNull()
    var artFailed by remember(page.thumbnailUrl) { mutableStateOf(false) }
    // A placeholder is a sleeve or it is nothing, as on the player: blown out
    // to the page's width it would only tint the top of the screen.
    val isFavSongs = isFavouriteSongsId(page.browseId)
    val album = page.type == BrowseType.ALBUM
    val artState: (AsyncImagePainter.State) -> Unit = { state ->
        artFailed = state is AsyncImagePainter.State.Error
    }
    val coverShape = SLEEVE_SHAPE
    val fadeFraction = .46f
    val bleed = album && !isFavSongs && page.thumbnailUrl != null && !artFailed

    Column(
        modifier = Modifier
            .fillMaxWidth()
            // Clear of the floating bar, which only a full-bleed sleeve runs under.
            .padding(top = if (bleed || isPlaylistPage) 0.dp else topBarContentPadding(), bottom = 18.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        if (bleed) {
            Box(
                Modifier
                    .fillMaxWidth()
                    // Laid out shorter than it draws, so the title rides up into
                    // the dissolve rather than starting under a band of page
                    // colour where the sleeve has already gone.
                    .layout { measurable, constraints ->
                        val placeable = measurable.measure(constraints)
                        val height = (placeable.height * .78f).toInt()
                        layout(placeable.width, height) { placeable.place(0, 0) }
                    }
                    .height(artHeight)
                    .clipToBounds(),
            ) {
                var canvasCover by remember(canvas) { mutableStateOf(0f) }
                AsyncImage(
                    model = page.thumbnailUrl.artworkAt(HEADER_ART_PX),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    onState = artState,
                    modifier = Modifier
                        .matchParentSize()
                        // The mask below erases part of what this layer drew,
                        // which it can only do in a buffer of its own.
                        .graphicsLayer {
                            compositingStrategy = CompositingStrategy.Offscreen
                            // Hand off to the clip so its dissolve reveals the
                            // page colour, not the still sleeve underneath.
                            alpha = 1f - canvasCover
                        }
                        .drawWithContent {
                            drawContent()
                            // The player banner's dissolve, along smootherstep so
                            // neither end of it shows as a line.
                            drawRect(
                                brush = Brush.verticalGradient(
                                    colorStops = Array(FADE_CURVE_STOPS + 1) { i ->
                                        val t = i / FADE_CURVE_STOPS.toFloat()
                                        t to Color.Black.copy(alpha = 1f - smootherStep(t))
                                    },
                                    startY = size.height * (1f - fadeFraction),
                                endY = size.height * .88f,
                                ),
                                blendMode = BlendMode.DstIn,
                            )
                        }
                        .background(palette.elevated),
                )
                // Beside the still rather than inside its layer: a clip's
                // TextureView takes no Compose mask, so it dissolves itself.
                canvas?.let { clip ->
                    CanvasArtworkPlayer(
                        canvas = clip,
                        isPlaying = true,
                        bottomFade = fadeFraction,
                        onCoverChanged = { canvasCover = it },
                        modifier = Modifier.matchParentSize(),
                    )
                }
            }
        } else Box(
            Modifier
                .size(sleeveSize)
                .shadow(SLEEVE_SHADOW, coverShape)
                .clip(coverShape)
                .background(palette.elevated)
                .thumbnailBorder(coverShape),
        ) {
            if (isFavSongs) {
                FavouriteSongsTile(
                    shape = SLEEVE_SHAPE,
                    modifier = Modifier.matchParentSize(),
                )
            } else {
                // A cover that isn't there, or wouldn't load — a device folder, a
                // playlist with nothing on it yet, files with no picture — gets a
                // placeholder sleeve rather than an empty square. Not shown while a
                // real one is still on its way, so a loading cover doesn't flash
                // a glyph first.
                if (page.thumbnailUrl == null || artFailed) {
                    CoverPlaceholder(
                        icon = page.placeholderIcon(),
                        base = palette.elevated,
                        tint = palette.onBackgroundVariant,
                        modifier = Modifier.matchParentSize(),
                    )
                }
                AsyncImage(
                    model = page.thumbnailUrl.artworkAt(HEADER_ART_PX),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    onState = artState,
                modifier = Modifier.matchParentSize(),
                )
            }
            // Animated cover art, inside the same frame. Always running:
            // unlike the player's sleeve there is no transport here to follow,
            // and the page is only up while it's being read.
            canvas?.let { clip ->
                CanvasArtworkPlayer(
                    canvas = clip,
                    isPlaying = true,
                    modifier = Modifier.matchParentSize(),
                )
            }
            if (page.type == BrowseType.PLAYLIST || album) {
                com.music.ochord.ui.components.ArtworkTitle(
                    displayFavouriteSongsTitle(page.browseId, page.title), page.thumbnailUrl,
                )
            }
        }

        Spacer(Modifier.height(if (bleed) 8.dp else 20.dp))
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = if (album) Alignment.Start else Alignment.CenterHorizontally,
        ) {
            val studio = com.music.ochord.ui.theme.TitleStudio.state
            val markKey = "album:" + page.browseId
            val mark = studio.images[markKey]?.takeIf { album && studio.marks }
            var badMark by remember(mark) { mutableStateOf(false) }
            val layout = studio.album
            if (mark != null && !badMark) {
                AsyncImage(model = java.io.File(mark),contentDescription = page.title,
                    contentScale = ContentScale.Fit, alignment = layout.position,
                    modifier = Modifier.fillMaxWidth().padding(horizontal = PAGE_GUTTER).height(90.dp * layout.scale),
                    onError = { badMark = true })
            } else Text(
                text = displayFavouriteSongsTitle(page.browseId, page.title),
                style = if (album) MaterialTheme.typography.headlineMedium.copy(
                    fontFamily = studio.family(com.music.ochord.ui.theme.Area.ALBUM) ?: MaterialTheme.typography.headlineMedium.fontFamily,
                    fontSize = 24.sp * layout.scale, lineHeight = 29.sp * layout.scale, fontWeight = FontWeight.Bold,
                ) else MaterialTheme.typography.headlineMedium,
                color = palette.onBackground,
                textAlign = if (album) layout.textAlign else TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.fillMaxWidth().padding(horizontal = if (album) PAGE_GUTTER else HEADER_GUTTER),
            )
            if (adminName.isNotBlank()) {
                Spacer(Modifier.height(if (album) 7.dp else 4.dp))
                Text(
                    text = adminName,
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.Normal,
                        fontSize = if (isPlaylistPage) 18.sp else 19.sp,
                    ),
                    color = if (album) palette.onBackground else palette.onBackgroundVariant,
                    textAlign = if (album) TextAlign.Start else TextAlign.Center,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier
                        .padding(horizontal = if (album) PAGE_GUTTER else HEADER_GUTTER)
                        .let { m ->
                            val id = artist?.artistId
                            if (isPlaylistPage || id == null || onArtistClick == null) {
                                m
                            } else {
                                m.clip(RoundedCornerShape(6.dp))
                                    .clickable { onArtistClick(id, artist.artist) }
                            }
                        },
                )
            }
            if (edition != null) {
                AlbumByline(edition, palette.onBackgroundVariant, Modifier.fillMaxWidth().padding(horizontal = PAGE_GUTTER))
            } else if (!isPlaylistPage && meta.isNotBlank()) {
                Spacer(Modifier.height(7.dp))
                Text(
                    text = meta,
                    style = MaterialTheme.typography.labelMedium,
                    color = palette.onBackgroundVariant,
                    textAlign = if (album) TextAlign.Start else TextAlign.Center,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(horizontal = HEADER_GUTTER),
                )
            }
        }

        if (songs.isNotEmpty()) {
            val actionButtonSize = PLAYLIST_ACTION_HEIGHT
            val actionGap = PLAYLIST_ACTION_GAP
            val actionMaxWidth = PLAYLIST_ACTIONS_MAX_WIDTH
            val isDarkSurface = palette.background.luminance() < .179f
            val playBg = if (isDarkSurface) Color.White else Color.Black
            val playFg = if (isDarkSurface) Color.Black else Color.White
            val sideBg = if (album || com.music.ochord.ui.theme.LocalAdaptiveGlass.current) palette.elevated else if (isDarkSurface) Color(0xFF2C2C2E) else Color(0xFFE5E5EA)
            val sideFg = playBg
            Spacer(Modifier.height(if (isPlaylistPage) 20.dp else 18.dp))
            Row(
                modifier = Modifier
                    .widthIn(max = actionMaxWidth)
                    .fillMaxWidth()
                    .padding(horizontal = HEADER_GUTTER),
                horizontalArrangement = Arrangement.spacedBy(actionGap),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (page.browseId.startsWith("local:") && !isPlaylistPage && !album) {
                    // Already on this device — a folder or download — so there
                    // is no library to add it to.
                    ActionPill(
                        icon = OchordIcons.Play,
                        label = stringResource(R.string.play),
                        onClick = onPlay,
                        filled = true,
                        size = actionButtonSize,
                        modifier = Modifier.weight(1f),
                    )
                    ActionPill(
                        icon = OchordIcons.Shuffle,
                        label = stringResource(R.string.shuffle),
                        onClick = onShuffle,
                        filled = false,
                        size = actionButtonSize,
                        modifier = Modifier.weight(1f),
                    )
                    return@Row
                }
                CircleIconButton(
                    icon = OchordIcons.Shuffle,
                    contentDescription = stringResource(R.string.shuffle),
                    onClick = onShuffle,
                    haptic = Haptic.Resume,
                    size = actionButtonSize,
                    containerOverride = sideBg,
                    contentOverride = sideFg,
                )
                ActionPill(
                    icon = if (playing) Icons.Rounded.Pause else OchordIcons.Play,
                    label = stringResource(if (playing) R.string.pause else R.string.play),
                    onClick = onPlay,
                    filled = true,
                    size = actionButtonSize,
                    containerOverride = playBg,
                    contentOverride = playFg,
                    horizontalPadding = 16.dp,
                    modifier = Modifier.weight(1f),
                )
                if (onAddToLibrary != null) {
                    CircleIconButton(
                        icon = OchordIcons.Plus,
                        contentDescription = stringResource(R.string.add_to_library),
                        onClick = onAddToLibrary,
                        haptic = Haptic.ToggleOn,
                        size = actionButtonSize,
                        containerOverride = sideBg,
                        contentOverride = sideFg,
                    )
                }
                when {
                    onDownloadAll != null -> {
                        ReleaseDownloadButton(
                            browseId = page.browseId,
                            songs = songs,
                            onDownloadAll = onDownloadAll,
                            onManageDownloaded = onManageDownloaded,
                            size = actionButtonSize,
                            containerOverride = sideBg,
                            contentOverride = sideFg,
                        )
                    }
                    album && onAddToLibrary == null -> CircleIconButton(
                        icon = OchordIcons.Plus,
                        contentDescription = stringResource(R.string.add_to_playlist),
                        onClick = onAddRelease,
                        size = actionButtonSize,
                        containerOverride = sideBg,
                        contentOverride = sideFg,
                    )
                    else -> Unit
                }
            }
        }
    }
}

private val PLAYLIST_ACTION_HEIGHT = 50.dp
private val PLAYLIST_ACTION_GAP = 12.dp
private val PLAYLIST_ACTIONS_MAX_WIDTH = 360.dp
private val PLAYLIST_STAR_GUTTER = PAGE_GUTTER + 4.dp
private val PLAYLIST_ROW_DIVIDER_INSET = PLAYLIST_STAR_GUTTER + 52.dp + 14.dp

@Composable
private fun ReleaseDownloadButton(
    browseId: String,
    songs: List<Song>,
    onDownloadAll: () -> Unit,
    onManageDownloaded: (() -> Unit)? = null,
    size: Dp = RELEASE_SIDE_BUTTON,
    containerOverride: Color? = null,
    contentOverride: Color? = null,
) {
    val active by Downloads.active.collectAsStateWithLifecycle()
    val requested by Downloads.requested.collectAsStateWithLifecycle()
    val saved by Downloads.saved.collectAsStateWithLifecycle()
    val ids = remember(songs) { songs.mapTo(HashSet()) { it.videoId } }
    val waiting = requested[browseId].orEmpty().any { id ->
        active[id] is DownloadState.Queued || active[id] is DownloadState.Running
    } || ids.any { id ->
        active[id] is DownloadState.Queued || active[id] is DownloadState.Running
    }
    val allDownloaded = !waiting && ids.isNotEmpty() && ids.all { it in saved }
    val arcRotation = if (waiting) {
        val transition = rememberInfiniteTransition(label = "playlistDownloadSpin")
        transition.animateFloat(
            initialValue = 0f,
            targetValue = 360f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 900, easing = LinearEasing),
                repeatMode = RepeatMode.Restart,
            ),
            label = "playlistDownloadSpinAngle",
        )
    } else {
        null
    }
    CircleIconButton(
        icon = when {
            allDownloaded -> OchordIcons.Check
            else -> Icons.Rounded.Download
        },
        contentDescription = stringResource(
            when {
                waiting -> R.string.downloading
                allDownloaded -> R.string.downloaded
                else -> R.string.download_all
            },
        ),
        onClick = {
            when {
                waiting -> Unit
                allDownloaded && onManageDownloaded != null -> onManageDownloaded()
                else -> onDownloadAll()
            }
        },
        haptic = Haptic.Tap,
        size = size,
        containerOverride = containerOverride,
        contentOverride = contentOverride,
        loadingArcRotation = arcRotation?.let { state -> { state.value } },
    )
}

@Composable
private fun PlaylistAddSongsRow(
    palette: ArtworkPalette,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 60.dp)
            .clickable(onClick = onClick)
            .padding(start = PLAYLIST_STAR_GUTTER, end = PAGE_GUTTER, top = 4.dp, bottom = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(52.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(palette.onBackground.copy(alpha = 0.08f)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = OchordIcons.Plus,
                contentDescription = "Add Songs",
                tint = palette.onBackground,
                modifier = Modifier.size(24.dp),
            )
        }
        Spacer(Modifier.width(14.dp))
        Text(
            text = "Add Songs",
            style = MaterialTheme.typography.titleMedium,
            color = palette.onBackground,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

/**
 * Extracts only the playlist creator/admin display name from [rawCredit],
 * stripping any "Updated …", song counts, duration, or bullets.
 */
internal fun playlistCreatorName(rawCredit: String, fallback: String?): String {
    val cleaned = rawCredit
        .split("•", "·", ",")
        .map { it.trim() }
        .filter { part ->
            part.isNotEmpty() &&
                !part.startsWith("Updated", ignoreCase = true) &&
                !part.contains("song", ignoreCase = true) &&
                !part.contains("track", ignoreCase = true) &&
                !part.contains("view", ignoreCase = true) &&
                !part.matches(Regex("^\\d+\\s*(h|hr|hrs|hour|hours|m|min|mins|minute|minutes).*$", RegexOption.IGNORE_CASE))
        }
        .joinToString(", ")
        .trim()
    return cleaned.ifBlank { fallback.orEmpty().trim() }
}

/**
 * Strict muted playlist summary line below "Add Songs":
 * e.g. `1 song, 4 minutes`, `8 songs, 25 minutes`, `43 songs, 2 hours 25 minutes`.
 */
internal fun formatPlaylistSummary(songs: List<Song>): String {
    val count = songs.size
    val countPart = if (count == 1) "1 song" else "$count songs"
    val totalMinutes = (songs.sumOf { it.durationMillis() } / 60_000L).toInt()
    if (totalMinutes <= 0) return countPart
    val hours = totalMinutes / 60
    val minutes = totalMinutes % 60
    val durationPart = when {
        hours == 0 -> if (minutes == 1) "1 minute" else "$minutes minutes"
        minutes == 0 -> if (hours == 1) "1 hour" else "$hours hours"
        else -> {
            val hLabel = if (hours == 1) "1 hour" else "$hours hours"
            val mLabel = if (minutes == 1) "1 minute" else "$minutes minutes"
            "$hLabel $mLabel"
        }
    }
    return "$countPart, $durationPart"
}

/**
 * The filter box, shown under the header while the top bar's search button is on.
 *
 * Live rather than submit-on-enter, and for the same reason the Local Music
 * one is (see `LocalSearchField`): the list it narrows is already in memory, so
 * there is nothing for a submit action to wait for.
 *
 * Glass rather than a filled field — it is one of the header's controls that
 * happens to be typed into, and it sits close enough to the circles that a
 * Material text field beside them would read as a different app's furniture.
 */
@Composable
private fun DetailSearchField(
    query: String,
    onQueryChange: (String) -> Unit,
    onClose: () -> Unit,
    autoFocus: Boolean,
    onFocused: () -> Unit,
    palette: ArtworkPalette,
    type: BrowseType,
) {
    // Opened by a tap on a button, which is as clear a statement of intent as
    // the keyboard is going to get — so it comes up with the field rather than
    // making the tap land twice. Once only: see [autoFocus]'s owner.
    val focus = remember { FocusRequester() }
    LaunchedEffect(autoFocus) {
        if (autoFocus) {
            focus.requestFocus()
            onFocused()
        }
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = HEADER_GUTTER)
            .padding(bottom = 10.dp)
            .height(46.dp)
            .clip(PILL_SHAPE)
            .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.6f))
            .border(0.5.dp, Color.White.copy(alpha = 0.10f), PILL_SHAPE)
            .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = OchordIcons.Search,
            contentDescription = null,
            tint = palette.onBackgroundVariant,
            modifier = Modifier.size(18.dp),
        )
        Spacer(Modifier.width(10.dp))
        Box(Modifier.weight(1f)) {
            if (query.isEmpty()) {
                Text(
                    text = stringResource(R.string.search_this_list),
                    style = MaterialTheme.typography.bodyLarge,
                    color = palette.onBackgroundVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            BasicTextField(
                value = query,
                onValueChange = onQueryChange,
                singleLine = true,
                textStyle = MaterialTheme.typography.bodyLarge.copy(color = palette.onBackground),
                cursorBrush = SolidColor(palette.accent),
                modifier = Modifier
                    .fillMaxWidth()
                    .focusRequester(focus),
            )
        }
        Box(
            modifier = Modifier
                .size(30.dp)
                .clip(CircleShape)
                // Clearing and closing are the same gesture: an empty filter
                // showing an unfiltered list is a row of furniture with nothing
                // left to do.
                .clickable { if (query.isEmpty()) onClose() else onQueryChange("") },
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.Rounded.Close,
                contentDescription = stringResource(
                    if (query.isEmpty()) R.string.close_search else R.string.clear_search,
                ),
                tint = palette.onBackgroundVariant,
                modifier = Modifier.size(17.dp),
            )
        }
    }
}

internal fun List<Song>.sortedForDetail(sort: SongSort): List<Song> = when (sort) {
    SongSort.DEFAULT -> this
    // Untagged rows go after the tagged ones, in the order they already had,
    // rather than interleaving at the head; a page with no tags at all is
    // left exactly as it came.
    SongSort.TRACK_NUMBER -> if (none { it.trackNumber != null }) {
        this
    } else {
        withIndex()
            .sortedWith(
                compareBy<IndexedValue<Song>> { (_, song) -> song.trackNumber ?: Int.MAX_VALUE }
                    .thenBy { (position, _) -> position },
            )
            .map { it.value }
    }
    SongSort.TITLE_ASC -> sortedWith(compareBy(String.CASE_INSENSITIVE_ORDER) { it.title })
    SongSort.TITLE_DESC -> sortedWith(compareByDescending(String.CASE_INSENSITIVE_ORDER) { it.title })
    // A catalogue row carries no added date, so its place in the running
    // order stands in for one: a playlist is appended to as songs are added,
    // and reversed that puts the most recent addition on top. Rows that do
    // carry a MediaStore timestamp — device tracks, downloads — are dated
    // properly, with the position order left to break the ties.
    SongSort.DATE_ADDED_ASC -> withIndex()
        .sortedWith(
            compareBy<IndexedValue<Song>> { (_, song) ->
                song.localDateAddedSeconds ?: Long.MAX_VALUE
            }.thenBy { (position, _) -> position },
        )
        .map { it.value }
    SongSort.DATE_ADDED_DESC -> withIndex()
        .sortedWith(
            compareByDescending<IndexedValue<Song>> { (_, song) ->
                song.localDateAddedSeconds ?: Long.MIN_VALUE
            }.thenByDescending { (position, _) -> position },
        )
        .map { it.value }
}

/**
 * The rows a typed query leaves standing, each still carrying its place in the
 * full list — see the track numbers on an album, which are the release's own
 * and not positions in whatever the filter left.
 */
internal fun List<Song>.matching(query: String): List<IndexedValue<Song>> {
    if (query.isBlank()) {
        val source = this
        return object : AbstractList<IndexedValue<Song>>() {
            override val size = source.size
            override fun get(index: Int) = IndexedValue(index, source[index])
        }
    }
    return buildList {
        this@matching.forEachIndexed { index, song ->
            if (song.matchesSearch(query)) add(IndexedValue(index, song))
        }
    }
}

/**
 * An artist: their name across the foot of the photo [PageBackground] is
 * drawing behind this.
 *
 * The photograph itself is not here — it is pinned behind the list while this
 * scrolls over it. What this item holds in its place is a spacer of exactly
 * the picture's height, which is what keeps the two in step: the list
 * reserves the room, the background fills it.
 */
@Composable
private fun ArtistHeader(
    page: DetailPage,
    palette: ArtworkPalette,
    artHeight: Dp,
    appleArt: AppleArtistArt?,
    scroll: LazyListState,
) {
    Box(Modifier.fillMaxWidth().graphicsLayer {
        val progress = (-scroll.headerTop(artHeight.toPx()) / artHeight.toPx().coerceAtLeast(1f)).coerceIn(0f, 1f)
        scaleX = 1f - progress * 0.13f
        scaleY = scaleX
        alpha = (1f - (progress - 0.52f) * 2.6f).coerceIn(0f, 1f)
    }) {
        Spacer(Modifier.fillMaxWidth().height(artHeight + HEADER_DROP - ARTIST_HEADER_LIFT))
        val studio = com.music.ochord.ui.theme.TitleStudio.state
        val titleLayout = studio.artist
        // Let oversized names and wordmarks grow below the portrait, starting in its fade.
        val titleInset = if (titleLayout.percent > 150) artHeight * 0.75f else 0.dp
        val artistFont = studio.family(com.music.ochord.ui.theme.Area.ARTIST)
        val markKey = "artist:" + page.browseId
        val mark = studio.images[markKey]?.takeIf { studio.marks }
        var badMark by remember(mark) { mutableStateOf(false) }
        val imageUrl = appleArt?.logoUrl?.takeIf { artistFont == null && mark == null && titleLayout == com.music.ochord.ui.theme.TitleLayout(alignment = 1) }
        var logoShown by remember(imageUrl) { mutableStateOf(false) }
        if (imageUrl != null) {
            val context = LocalPlatformContext.current
            var attempt by remember(imageUrl) { mutableIntStateOf(0) }
            var failed by remember(imageUrl) { mutableStateOf(false) }
            val aspect = appleArt?.logoAspect?.coerceIn(0.4f, 6f) ?: 1f
            val request = remember(imageUrl, attempt) {
                ImageRequest.Builder(context).data(imageUrl).size(1024, 512).build()
            }
            LaunchedEffect(failed) {
                if (failed && attempt < LOGO_RETRIES) {
                    delay(LOGO_RETRY_DELAY_MS)
                    failed = false
                    attempt++
                }
            }
            val maxLogoHeight = artHeight * ARTIST_LOGO_MAX_HEIGHT
            Column(
                modifier = Modifier.align(Alignment.BottomCenter),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
            AsyncImage(
                model = request,
                contentDescription = page.title,
                contentScale = ContentScale.Fit,
                onState = { state ->
                    when (state) {
                        is AsyncImagePainter.State.Success -> logoShown = true
                        is AsyncImagePainter.State.Error -> {
                            val cause = (state as? AsyncImagePainter.State.Error)
                                ?.result?.throwable?.let { "${it.javaClass.simpleName}: ${it.message}" }
                            Log.d("ArtistHeader", "image load failed: $imageUrl attempt $attempt cause=$cause")
                            failed = true
                        }
                        else -> Unit
                    }
                },
                modifier = Modifier
                    .padding(top = 14.dp, bottom = 20.dp)
                    .layout { measurable, constraints ->
                        val widest = constraints.maxWidth * ARTIST_LOGO_WIDTH
                        val height = minOf(widest / aspect, maxLogoHeight.toPx()).roundToInt()
                        val width = (height * aspect).roundToInt()
                        val placeable = measurable.measure(Constraints.fixed(width, height))
                        layout(width, height) { placeable.place(0, 0) }
                    },
            )
            }
        }
        if (mark != null && !badMark) {
            AsyncImage(model = java.io.File(mark),contentDescription = page.title,contentScale = ContentScale.Fit,
                alignment = titleLayout.position,
                modifier = Modifier.align(Alignment.BottomCenter).fillMaxWidth().padding(horizontal = HEADER_GUTTER).padding(top = titleInset).height(96.dp * titleLayout.scale),
                onError = { badMark = true })
        } else if (!logoShown) Text(
            text = page.title,
            style = MaterialTheme.typography.displayLarge.copy(
                fontFamily = artistFont ?: MaterialTheme.typography.displayLarge.fontFamily,
                fontSize = MaterialTheme.typography.displayLarge.fontSize * titleLayout.scale),
            color = palette.onBackground,
            textAlign = titleLayout.textAlign,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.fillMaxWidth()
                .align(Alignment.BottomCenter)
                .padding(top = titleInset)
                // Bottom is half the top inset — the stats pills (or, absent
                // those, the action row) sit closer under the name than the
                // name sits under the artwork.
                .padding(start = HEADER_GUTTER, end = HEADER_GUTTER, top = 14.dp, bottom = 7.dp),
        )
    }
}

/**
 * Everything on an artist page that is colour rather than words: the photo,
 * with its foot dissolved into the solid [ArtworkPalette.wash] the page is
 * painted in. A release page has no such layer — its sleeve is framed.
 *
 * A layer of its own so the list can be scrolled over it rather than carry it.
 * It follows the scroll instead of being scrolled: the list owns the gesture
 * and reserves the room, and the picture is offset to follow whatever the list
 * did with item zero. Read in a placement block, so a scroll moves it without
 * recomposing anything.
 *
 * The join used to be hidden by a live blur laid across it, re-run on every
 * frame of every scroll. A blurred copy of the sleeve does the same job here
 * drawn once: nothing about it changes as the page moves, so it is rasterised
 * on the first frame and only composited after that.
 */
@Composable
private fun PageBackground(
    page: DetailPage,
    palette: ArtworkPalette,
    canvas: CanvasArtwork?,
    artHeight: Dp,
    listState: LazyListState,
    heroUrl: String? = null,
    modifier: Modifier = Modifier,
) {
    val reduceDynamicBlur by AppSettings.reduceDynamicBlur.collectAsStateWithLifecycle()
    // Not under a canvas: a still blurred over the foot of a moving clip would
    // freeze the bottom of the video into the wrong picture.
    val softenFoot = canvas == null && !reduceDynamicBlur &&
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
    val art = heroUrl ?: page.thumbnailUrl.artworkAt(HEADER_ART_PX)

    Box(modifier.clipToBounds()) {
        Box(
            Modifier
                .fillMaxWidth()
                .height(artHeight)
                .offset { IntOffset(0, listState.headerTop(artHeight.toPx()).roundToInt()) }
                .clipToBounds(),
        ) {
            AsyncImage(
                model = art,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .matchParentSize()
                    .background(palette.elevated)
                    .graphicsLayer {
                        if (canvas == null && !reduceDynamicBlur) {
                            val h = size.height.coerceAtLeast(1f)
                            val progress = (-listState.headerTop(h) / h).coerceIn(0f, 1f)
                            scaleX = 1f + 0.12f * progress
                            scaleY = scaleX
                            translationY = h * 0.055f * progress
                        }
                    },
            )

            // Above the still art but below the scrim, so the scrim that
            // settles the header into the page still sits over it. Always
            // running: unlike the player's sleeve there is no transport here
            // to follow, and the page is only up while it's being read.
            canvas?.let { clip ->
                CanvasArtworkPlayer(
                    canvas = clip,
                    isPlaying = true,
                    modifier = Modifier.matchParentSize(),
                )
            }

            // The same sleeve, blurred and faded in over the lower half, so the
            // picture loses its detail before it loses its colour — a merge
            // rather than a fade to a flat tint. The same request as the sharp
            // copy, so it is a memory-cache hit and lands on the same frame.
            if (softenFoot) {
                AsyncImage(
                    model = art,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .matchParentSize()
                        // Offscreen so the mask cuts the blurred result rather
                        // than each draw beneath it.
                        .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
                        .drawWithContent {
                            drawContent()
                            drawRect(SOFT_FOOT_MASK, blendMode = BlendMode.DstIn)
                        }
                        // Rectangle keeps the edges clamped to the picture's own
                        // colour rather than fading to transparent at the foot.
                        .blur(SOFT_FOOT_BLUR, BlurredEdgeTreatment.Rectangle),
                )
            }

            // Ends on the page colour at full strength, so there is no edge
            // left where the artwork stops. Eased rather than run straight: a
            // gradient that changes slope at a stop shows a line at that stop,
            // however close the colours either side of it are.
            Box(
                Modifier
                    .matchParentSize()
                    .background(
                        Brush.verticalGradient(
                            0.45f to Color.Transparent,
                            0.65f to palette.wash.copy(alpha = 0.30f),
                            0.82f to palette.wash.copy(alpha = 0.72f),
                            0.94f to palette.wash.copy(alpha = 0.95f),
                            1.00f to palette.wash,
                        ),
                    ),
            )
        }
    }
}

/**
 * Where the top of the artwork currently is.
 *
 * The list is the one being scrolled; the background only has to agree with it.
 * While the header is item zero and on screen, how far it has been scrolled off
 * the top is exactly the offset the picture behind it needs. Once it isn't,
 * there is nothing to agree with, and the picture parks two artwork-heights up
 * — far enough that no part of it comes back down.
 */
private fun LazyListState.headerTop(artHeightPx: Float): Float =
    if (firstVisibleItemIndex == 0) -firstVisibleItemScrollOffset.toFloat() else -artHeightPx * 2f

/** Where the blurred copy starts to show and where it has fully taken over. */
private val SOFT_FOOT_MASK = Brush.verticalGradient(
    0.55f to Color.Transparent,
    0.85f to Color.Black,
)

/**
 * Wide enough that no shapes survive where the blurred copy is at full
 * strength — a blur that leaves them reads as a blurred photograph, and a
 * blurred photograph next to a flat colour is still two surfaces.
 */
private val SOFT_FOOT_BLUR = 48.dp

/**
 * Shuffle • Play • Star — the artist page's action row, as Apple Music lays
 * it out: a large Play circle with a small glass circle either side.
 *
 * The star is the page's existing subscribe toggle. Where the page offers none
 * (a guest) it stays, greyed out and untappable, so Play keeps the middle.
 */
@Composable
private fun ActionRow(
    onPlay: () -> Unit,
    onShuffle: () -> Unit,
    bottomSpace: Dp = 22.dp,
    /** The artist header's subscribe state, or null where it isn't offered. */
    subscription: SubscriptionState? = null,
    onToggleSubscription: (() -> Unit)? = null,
    playing: Boolean,
    background: Color,
) {
    val ink = if (background.luminance() > .179f) Color.Black else Color.White
    val contrast = if (ink == Color.Black) Color.White else Color.Black
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = HEADER_GUTTER),
        horizontalArrangement = Arrangement.spacedBy(ARTIST_ACTION_GAP, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        CircleIconButton(
            icon = OchordIcons.Shuffle,
            contentDescription = stringResource(R.string.shuffle),
            onClick = onShuffle,
            haptic = Haptic.Resume,
            size = ARTIST_SIDE_BUTTON,
            containerOverride = ink.copy(alpha = .09f),
            contentOverride = ink,
        )

        PlayCircle(
            onClick = onPlay,
            size = ARTIST_PLAY_BUTTON,
            iconScale = ARTIST_PLAY_ICON_SCALE,
            containerColor = ink,
            iconColor = contrast,
            playing = playing,
        )

        if (subscription != null) {
            CircleIconButton(
                icon = if (subscription.subscribed) Icons.Rounded.Star else Icons.Rounded.StarBorder,
                contentDescription = stringResource(
                    if (subscription.subscribed) R.string.unsubscribe else R.string.subscribe,
                ),
                onClick = { onToggleSubscription?.invoke() },
                haptic = if (subscription.subscribed) Haptic.ToggleOff else Haptic.ToggleOn,
                size = ARTIST_SIDE_BUTTON,
                containerOverride = ink.copy(alpha = .09f),
                contentOverride = ink,
            )
        } else {
            CircleIconButton(
                icon = Icons.Rounded.StarBorder,
                contentDescription = stringResource(R.string.subscribe),
                onClick = {},
                size = ARTIST_SIDE_BUTTON,
                containerOverride = ink.copy(alpha = .09f),
                contentOverride = ink,
                enabled = false,
            )
        }
    }
    Spacer(Modifier.height(bottomSpace))
}

/**
 * A labelled pill in the release page's action row. [filled] is Play: white
 * with black content, so the primary action survives every palette, filling
 * whatever width the row leaves it. Otherwise it wears the light veil and glass
 * rim of the circles beside it — Shuffle, on a page with no Add to sit opposite.
 */
@Composable
private fun ActionPill(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
    filled: Boolean,
    modifier: Modifier = Modifier,
    size: Dp = 50.dp,
    containerOverride: Color? = null,
    contentOverride: Color? = null,
    horizontalPadding: Dp = 24.dp,
) {
    // Resume rather than a flat tap: both start a queue, and the rising pair
    // says so.
    val haptics = rememberHaptics()
    val content = contentOverride ?: if (filled) Color.Black else MaterialTheme.colorScheme.onSurface
    Row(
        modifier = modifier
            .height(size)
            .clip(CircleShape)
            .then(
                when {
                    containerOverride != null -> Modifier.background(containerOverride, CircleShape)
                    filled -> Modifier.background(Color.White)
                    else -> Modifier
                        .background(Color.White.copy(alpha = LIGHT_FILL_ALPHA), CircleShape)
                        .border(1.dp, Color.White.copy(alpha = TOP_RELEASE_EDGE_ALPHA), CircleShape)
                },
            )
            .clickable {
                haptics.play(Haptic.Resume)
                onClick()
            }
            .padding(horizontal = horizontalPadding),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = content,
            modifier = Modifier.size(19.dp),
        )
        Spacer(Modifier.width(8.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
            color = content,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun PlayCircle(
    onClick: () -> Unit,
    size: Dp,
    iconScale: Float,
    containerColor: Color,
    iconColor: Color,
    playing: Boolean,
) {
    val haptics = rememberHaptics()
    Box(
        modifier = Modifier.size(size).clip(CircleShape).background(containerColor)
            .clickable {
                haptics.play(if (playing) Haptic.Pause else Haptic.Resume)
                onClick()
            },
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = if (playing) Icons.Rounded.Pause else OchordIcons.Play,
            contentDescription = stringResource(if (playing) R.string.pause else R.string.play),
            tint = iconColor,
            modifier = Modifier.size(size * iconScale),
        )
    }
}

/**
 * Small circular icon-only button — Shuffle and its partner either side of
 * Play, on both the release and the artist page. A light veil with a hairline
 * edge, Apple's look for these, rather than the dark glass.
 */
@Composable
private fun CircleIconButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    haptic: Haptic = Haptic.Tap,
    size: Dp = 50.dp,
    /**
     * False greys the button out and stops it taking taps, for an action the
     * page offers but this user can't take — a guest's Add or Subscribe.
     * Dimmed rather than dropped, so the row keeps its shape.
     */
    enabled: Boolean = true,
    containerOverride: Color? = null,
    contentOverride: Color? = null,
    loadingArcRotation: (() -> Float)? = null,
) {
    val haptics = rememberHaptics()
    val tint = contentOverride ?: MaterialTheme.colorScheme.onSurface
    val surfaceMod = if (containerOverride != null) {
        Modifier.background(containerOverride, CircleShape)
    } else {
        Modifier
            .background(Color.White.copy(alpha = LIGHT_FILL_ALPHA), CircleShape)
            // The glass rim the floating bars wear, with Liquid Glass on. Rim
            // only: over the page's flat tint a blurred fill would look the same.
            .border(1.dp, Color.White.copy(alpha = TOP_RELEASE_EDGE_ALPHA), CircleShape)
    }
    Box(
        modifier = Modifier
            .size(size)
            .alpha(if (enabled) 1f else DISABLED_ACTION_ALPHA)
            .clip(CircleShape)
            .then(surfaceMod)
            .clickable(enabled = enabled) {
                haptics.play(haptic)
                onClick()
            },
        contentAlignment = Alignment.Center,
    ) {
        if (loadingArcRotation != null) {
            Canvas(
                modifier = Modifier
                    .size(size * 0.44f)
                    .graphicsLayer { rotationZ = loadingArcRotation() },
            ) {
                val strokePx = 2.5.dp.toPx()
                drawArc(
                    color = tint,
                    startAngle = -90f,
                    sweepAngle = 95f,
                    useCenter = false,
                    topLeft = Offset(strokePx / 2f, strokePx / 2f),
                    size = Size(this.size.width - strokePx, this.size.height - strokePx),
                    style = Stroke(width = strokePx, cap = StrokeCap.Round),
                )
            }
        } else {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = tint,
                modifier = Modifier.size(size * 0.44f),
            )
        }
    }
}

/** "1.2M subscribers" and "3.4M monthly listeners", off the artist header. */
@Composable
private fun ArtistStatsRow(
    subscriberCountText: String?,
    monthlyListenerCount: String?,
    palette: ArtworkPalette,
) {
    // Stacked and left-aligned with the text under it, since this now sits in
    // the About section rather than across the header.
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = ARTIST_CONTENT_GUTTER, end = ARTIST_CONTENT_GUTTER, bottom = 12.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
        horizontalAlignment = Alignment.Start,
    ) {
        // YouTube's own count text already reads "1.2M subscribers" in full,
        // so only the number is kept and the label re-said in the app's own
        // words — the one way to fit both stats on one line on a narrow
        // screen without either wrapping into two.
        subscriberCountText?.let {
            StatChip(
                icon = Icons.Rounded.Person,
                text = stringResource(R.string.subscribers, it.substringBefore(' ')),
                palette = palette,
            )
        }
        monthlyListenerCount?.let {
            StatChip(
                icon = Icons.Rounded.GraphicEq,
                text = stringResource(R.string.monthly_listeners, it.substringBefore(' ')),
                palette = palette,
            )
        }
    }
}

@Composable
private fun StatChip(icon: ImageVector, text: String, palette: ArtworkPalette) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .lightweightLiquidGlass(
                shape = CircleShape,
                fallbackColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.6f),
            )
            .padding(horizontal = 12.dp, vertical = 6.dp),
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = palette.onBackgroundVariant,
            modifier = Modifier.size(15.dp),
        )
        Spacer(Modifier.width(6.dp))
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium,
            color = palette.onBackgroundVariant,
        )
    }
}

/**
 * YouTube's own editorial note for a release or an artist, collapsed to a
 * few lines with a tap to read the rest — the same "About" block Apple
 * Music and YouTube Music itself show under the header.
 *
 * Whether there's anything to expand is only knowable once the text has
 * been laid out at the collapsed line count, so the "More" toggle is held
 * back until that measurement says the clipped text actually lost
 * something — otherwise a two-line bio would show a toggle with nothing
 * behind it to reveal.
 */
/** "Signed by **Name**" — the artist's name in bold, whatever order the language puts it in. */
@Composable
private fun SignedByCaption(
    name: String,
    palette: ArtworkPalette,
    modifier: Modifier = Modifier,
    textAlign: TextAlign = TextAlign.Center,
) {
    val signed = stringResource(R.string.signed_by, name)
    val nameAt = signed.indexOf(name)
    Text(
        text = buildAnnotatedString {
            append(signed)
            if (nameAt >= 0) {
                addStyle(SpanStyle(fontWeight = FontWeight.Bold), nameAt, nameAt + name.length)
            }
        },
        style = MaterialTheme.typography.bodyMedium,
        color = palette.onBackground.copy(alpha = 0.8f),
        textAlign = textAlign,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        modifier = modifier,
    )
}

@Composable
private fun AboutSection(
    title: String,
    text: String?,
    palette: ArtworkPalette,
    horizontalPadding: Dp = ABOUT_GUTTER,
    /** Drawn under the text. */
    stats: (@Composable () -> Unit)? = null,
    /** Drawn last, under the stats. */
    footer: (@Composable () -> Unit)? = null,
) {
    var expanded by remember(text) { mutableStateOf(false) }
    var clipped by remember(text) { mutableStateOf(false) }
    Column {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = palette.onBackground,
            modifier = Modifier.padding(
                start = horizontalPadding,
                end = horizontalPadding,
                top = 2.dp,
                bottom = 6.dp,
            ),
        )
        if (text != null) Text(
            text = text,
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.Medium,
            color = palette.onBackgroundVariant,
            maxLines = if (expanded) Int.MAX_VALUE else 2,
            overflow = TextOverflow.Ellipsis,
            onTextLayout = { result -> if (!expanded) clipped = result.hasVisualOverflow },
            modifier = Modifier
                .fillMaxWidth()
                .animateContentSize()
                .padding(horizontal = horizontalPadding)
                .let { m -> if (clipped || expanded) m.clickable { expanded = !expanded } else m },
        )
        if (clipped || expanded) {
            Text(
                text = stringResource(if (expanded) R.string.less else R.string.more),
                style = MaterialTheme.typography.labelLarge,
                color = palette.accent,
                modifier = Modifier
                    .padding(horizontal = horizontalPadding, vertical = 4.dp)
                    .clickable { expanded = !expanded },
            )
        }
        if (stats != null) {
            Spacer(Modifier.height(if (text != null) 12.dp else 4.dp))
            stats()
        }
        footer?.invoke()
    }
}

@Composable
private fun SectionHeading(
    title: String,
    palette: ArtworkPalette,
    onShowAll: (() -> Unit)? = null,
    horizontalPadding: Dp = PAGE_GUTTER,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(
                start = horizontalPadding,
                end = horizontalPadding,
                top = 10.dp,
                bottom = 8.dp,
            ),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.headlineMedium,
            color = palette.onBackground,
            modifier = Modifier.weight(1f, fill = false),
        )
        if (onShowAll != null) {
            Text(
                text = stringResource(R.string.show_all),
                style = MaterialTheme.typography.titleSmall,
                color = palette.accent,
                modifier = Modifier
                    .clickable(onClick = onShowAll)
                    .padding(start = 12.dp, top = 4.dp, bottom = 4.dp),
            )
        }
    }
}

/** Compact row used inside the artist song grid; no swipe, to keep the
 *  horizontal pager's gestures unambiguous. */
@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun CompactSongRow(
    song: Song,
    palette: ArtworkPalette,
    onClick: () -> Unit,
    onLongPress: () -> Unit,
    downloadedTint: Color? = null,
    isCurrent: Boolean = false,
    isPlaying: Boolean = false,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .longPressMenuClickable(onClick = onClick, onLongClick = onLongPress)
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.trackArtSize(48.dp, song.isVideo)) {
            AsyncImage(
                model = song.artworkAt(ROW_ART_PX),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .matchParentSize()
                    .clip(RoundedCornerShape(7.dp))
                    .thumbnailBorder(RoundedCornerShape(7.dp))
                    .background(palette.elevated),
            )
            if (isCurrent && isPlaying) SearchPlayingBars(Modifier.align(Alignment.Center))
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            ExplicitSongTitle(
                song = song,
                style = MaterialTheme.typography.titleMedium,
                color = if (isCurrent) palette.accent else palette.onBackground,
            )
            Text(
                text = song.artist,
                style = MaterialTheme.typography.bodyMedium,
                color = palette.onBackgroundVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        if (downloadedTint != null) {
            DownloadedBadge(song.videoId, downloadedTint)
        }
        RowMoreButton(onClick = onLongPress, tint = palette.onBackgroundVariant)
    }
}

/**
 * A row under "Suggested" — a track YouTube offers to round the playlist
 * out but that was never added. [onAdd] is the point of the row, so it gets
 * the trailing spot a track already on the playlist spends on "more"; the
 * long-press sheet is still one gesture away for anything else.
 */
@Composable
private fun SuggestedSongsCard(
    suggested: List<Song>,
    palette: ArtworkPalette,
    downloadedTint: Color?,
    isCurrent: (Song) -> Boolean,
    isPlaying: Boolean,
    onSongClick: (Int) -> Unit,
    onSongLongPress: (Song) -> Unit,
    onAdd: (Song) -> Unit,
    onRefresh: (() -> Unit)?,
    refreshing: Boolean,
) {
    val rotation = if (refreshing) {
        val transition = rememberInfiniteTransition(label = "refreshSuggested")
        transition.animateFloat(
            initialValue = 0f,
            targetValue = 360f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 850, easing = LinearEasing),
                repeatMode = RepeatMode.Restart,
            ),
            label = "refreshSuggestedAngle",
        ).value
    } else {
        0f
    }
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = PAGE_GUTTER)
            .padding(top = 6.dp, bottom = 20.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(palette.elevated)
            .padding(top = 16.dp, bottom = 10.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .padding(bottom = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f)) {
                Text(
                    text = "Suggested Songs",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    color = palette.onBackground,
                )
                Text(
                    text = "Preview and add to playlist",
                    style = MaterialTheme.typography.bodyMedium,
                    color = palette.onBackgroundVariant,
                )
            }
            if (onRefresh != null) {
                IconButton(
                    onClick = onRefresh,
                    enabled = !refreshing,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Refresh,
                        contentDescription = "Refresh suggested songs",
                        tint = palette.onBackground,
                        modifier = Modifier
                            .size(22.dp)
                            .graphicsLayer { rotationZ = rotation },
                    )
                }
            }
        }
        suggested.forEachIndexed { index, song ->
            SuggestedSongRow(
                song = song,
                palette = palette,
                onClick = { onSongClick(index) },
                onLongPress = { onSongLongPress(song) },
                onAdd = { onAdd(song) },
                downloadedTint = downloadedTint,
                isCurrent = isCurrent(song),
                isPlaying = isCurrent(song) && isPlaying,
                inCard = true,
            )
            if (index < suggested.lastIndex) {
                HorizontalDivider(
                    modifier = Modifier.padding(start = 16.dp + 52.dp + 14.dp, end = 16.dp),
                    thickness = 0.5.dp,
                    color = palette.divider,
                )
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun SuggestedSongRow(
    song: Song,
    palette: ArtworkPalette,
    onClick: () -> Unit,
    onLongPress: () -> Unit,
    onAdd: () -> Unit,
    downloadedTint: Color? = null,
    isCurrent: Boolean = false,
    isPlaying: Boolean = false,
    inCard: Boolean = false,
) {
    val hPad = if (inCard) 16.dp else PAGE_GUTTER
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .longPressMenuClickable(
                onClick = onClick,
                onLongClick = onLongPress,
                liftPadding = PaddingValues(horizontal = hPad),
            )
            .padding(horizontal = hPad, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(if (inCard) Modifier.size(52.dp) else Modifier.trackArtSize(52.dp, song.isVideo)) {
            AsyncImage(
                model = song.artworkAt(ROW_ART_PX),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .matchParentSize()
                    .clip(RoundedCornerShape(8.dp))
                    .thumbnailBorder(RoundedCornerShape(8.dp))
                    .background(palette.elevated),
            )
            if (isCurrent && isPlaying) SearchPlayingBars(Modifier.align(Alignment.Center))
        }
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            ExplicitSongTitle(
                song = song,
                style = MaterialTheme.typography.titleMedium,
                color = if (isCurrent) palette.accent else palette.onBackground,
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = song.artist,
                style = MaterialTheme.typography.bodyMedium,
                color = palette.onBackgroundVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        if (downloadedTint != null) {
            DownloadedBadge(song.videoId, downloadedTint)
        }
        Spacer(Modifier.width(8.dp))
        if (inCard) {
            IconButton(onClick = onAdd, modifier = Modifier.size(36.dp)) {
                Icon(
                    imageVector = Icons.Rounded.AddCircleOutline,
                    contentDescription = stringResource(R.string.add_to_playlist),
                    tint = palette.onBackground,
                    modifier = Modifier.size(24.dp),
                )
            }
        } else {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(palette.accent.copy(alpha = 0.16f))
                    .clickable(onClick = onAdd),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    Icons.Rounded.Add,
                    contentDescription = stringResource(R.string.add_to_playlist),
                    tint = palette.accent,
                    modifier = Modifier.size(20.dp),
                )
            }
        }
    }
}

/**
 * The newest release on an artist's shelves — an album, or a single or EP that
 * came out after it. Playlists, videos and related artists share these shelves
 * and are skipped: only an `MPRE…` browse id is a release.
 *
 * Newest by the year in the card's subtitle, which is all a shelf item says
 * about when. Ties and releases with no year keep YouTube's own order, which
 * lists albums first.
 */
private fun List<HomeShelf>.topRelease(): ShelfItem? =
    asSequence()
        .flatMap { it.items.asSequence() }
        .filter { it.browseId?.startsWith("MPRE") == true }
        .withIndex()
        .maxWithOrNull(
            compareBy<IndexedValue<ShelfItem>> { it.value.releaseYear() ?: 0 }
                .thenByDescending { it.index },
        )?.value

private val RELEASE_YEAR = Regex("""\b(19|20)\d{2}\b""")

private fun ShelfItem.releaseYear(): Int? =
    RELEASE_YEAR.find(subtitle)?.value?.toIntOrNull()

/** "Recent Single" and "Recent EP" where the card says so, otherwise "Recent Album". */
@androidx.annotation.StringRes
private fun ShelfItem.recentLabel(): Int {
    val kind = subtitle.lowercase()
    return when {
        kind.contains("single") -> R.string.recent_single
        Regex("""\bep\b""").containsMatchIn(kind) -> R.string.recent_ep
        else -> R.string.recent_album
    }
}

/**
 * The artist page's top-release card: sleeve, what it is and when, and its
 * title, in a squircle panel the width of the page.
 *
 * Proportioned off Apple Music's: a 24pt continuous corner, a 96pt sleeve 12pt
 * in from the edge, the text 12pt after it, and a 32pt add button 19pt in
 * from the end. The panel and its button are a light veil with a light
 * hairline, as Apple's containers read slightly white against the page.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun TopReleaseCard(
    item: ShelfItem,
    palette: ArtworkPalette,
    onClick: () -> Unit,
    onLongPress: (() -> Unit)?,
    /** Whether the album is in the library; null while that is still being read. */
    saved: Boolean?,
    /** Null hides the button. */
    onToggleSaved: (() -> Unit)?,
) {
    val shape = remember { RoundedCornerShape(TOP_RELEASE_CORNER).continuous() }
    // Concentric with the panel: its corner less the inset the sleeve sits at.
    val coverShape = remember { RoundedCornerShape(TOP_RELEASE_CORNER - TOP_RELEASE_INSET).continuous() }
    val haptics = rememberHaptics()
    val hasButton = onToggleSaved != null && saved != null
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = ARTIST_CONTENT_GUTTER)
            .padding(bottom = 22.dp)
            // A light veil rather than the dark glass: Apple's containers read
            // slightly white against the page, and a dark panel reads as a hole.
            .clip(shape)
            .background(Color.White.copy(alpha = LIGHT_FILL_ALPHA), shape)
            .border(1.dp, Color.White.copy(alpha = TOP_RELEASE_EDGE_ALPHA), shape)
            .clip(shape)
            .longPressMenuClickable(onClick = onClick, onLongClick = onLongPress)
            .padding(
                start = TOP_RELEASE_INSET,
                top = TOP_RELEASE_INSET,
                bottom = TOP_RELEASE_INSET,
                end = if (hasButton) 19.dp else TOP_RELEASE_INSET,
            ),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        AsyncImage(
            model = item.thumbnailUrl.artworkAt(CARD_ART_PX),
            contentDescription = null,
            modifier = Modifier
                .size(96.dp)
                .clip(coverShape)
                .border(1.dp, Color.White.copy(alpha = TOP_RELEASE_COVER_EDGE_ALPHA), coverShape)
                .background(palette.elevated),
        )
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            // The lines either side of the title in the player's secondary
            // treatment, the artist line's: the page's own colour, partly
            // transparent.
            val secondary = palette.onBackground.copy(alpha = TOP_RELEASE_SECONDARY_ALPHA)
            Text(
                text = item.subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = secondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            // Faded out at the end of its last line, as the player's title is,
            // and set a little tighter than the scale for when it takes two.
            FadingText(
                text = item.title,
                style = MaterialTheme.typography.titleLarge.copy(
                    lineHeight = TOP_RELEASE_TITLE_LINE_HEIGHT,
                    lineHeightStyle = LineHeightStyle(LineHeightStyle.Alignment.Center, LineHeightStyle.Trim.None),
                ),
                color = palette.onBackground,
                maxLines = 2,
            )
            Text(
                text = stringResource(item.recentLabel()),
                style = MaterialTheme.typography.bodyMedium,
                color = secondary,
                maxLines = 1,
            )
        }
        if (onToggleSaved != null && saved != null) {
            Spacer(Modifier.width(10.dp))
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = LIGHT_FILL_ALPHA), CircleShape)
                    .border(1.dp, Color.White.copy(alpha = TOP_RELEASE_EDGE_ALPHA), CircleShape)
                    .clickable {
                        haptics.play(if (saved) Haptic.ToggleOff else Haptic.ToggleOn)
                        onToggleSaved()
                    },
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = if (saved) Icons.Rounded.Check else Icons.Rounded.Add,
                    contentDescription = stringResource(
                        if (saved) R.string.remove_from_library else R.string.add_to_library,
                    ),
                    tint = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.size(17.dp),
                )
            }
        }
    }
}

/** The top-release panel's continuous corner, and the inset its sleeve sits at. */
private val TOP_RELEASE_CORNER = 24.dp
private val TOP_RELEASE_INSET = 12.dp

/** The panel's secondary lines, at the player's artist line's strength. */
private const val TOP_RELEASE_SECONDARY_ALPHA = 0.55f

/** The panel's title on two lines: a little under titleLarge's natural 24sp. */
private val TOP_RELEASE_TITLE_LINE_HEIGHT = 22.sp

/** The white veil under Apple-style containers and their buttons. */
private const val LIGHT_FILL_ALPHA = 0.07f
/** A side button this user can't use — a guest's Add or Subscribe. */
private const val DISABLED_ACTION_ALPHA = 0.38f

/** Brighter than the default 0.15 hairlines, as on Apple Music's own card. */
private const val TOP_RELEASE_EDGE_ALPHA = 0.10f
private const val TOP_RELEASE_COVER_EDGE_ALPHA = 0.215f

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun SectionCard(
    item: ShelfItem,
    palette: ArtworkPalette,
    onClick: () -> Unit,
    modifier: Modifier = Modifier.width(SHELF_CARD_WIDTH),
    onLongPress: (() -> Unit)? = null,
) {
    // An artist's Videos shelf: widescreen, as on the web player.
    if (item.isVideo) {
        VideoShelfCard(
            item = item,
            onClick = onClick,
            onLongPress = onLongPress,
            modifier = modifier,
            titleColor = palette.onBackground,
            subtitleColor = palette.onBackgroundVariant,
            placeholderColor = palette.elevated,
        )
        return
    }
    Column(
        modifier = modifier
            .longPressMenuClickable(onClick = onClick, onLongClick = onLongPress),
    ) {
        AsyncImage(
            model = item.thumbnailUrl.artworkAt(CARD_ART_PX),
            contentDescription = null,
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f)
                .clip(RoundedCornerShape(10.dp))
                .thumbnailBorder(RoundedCornerShape(10.dp))
                .background(palette.elevated),
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = item.title,
            style = MaterialTheme.typography.titleMedium,
            color = palette.onBackground,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Text(
            text = item.subtitle,
            style = MaterialTheme.typography.bodyMedium,
            color = palette.onBackgroundVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun ArtistShelfGridPage(
    shelf: HomeShelf,
    palette: ArtworkPalette,
    onItemClick: (ShelfItem) -> Unit,
    onItemLongPress: ((ShelfItem) -> Unit)?,
    contentPadding: PaddingValues,
    modifier: Modifier = Modifier,
) {
    val gridState = rememberLazyGridState()
    BoxWithConstraints(modifier.fillMaxSize().background(palette.background)) {
        val grid = libraryGrid(maxWidth - PAGE_GUTTER * 2)
        LazyVerticalGrid(
            columns = GridCells.Fixed(grid.columns),
            state = gridState,
            contentPadding = PaddingValues(
                top = topBarContentPadding(),
                bottom = contentPadding.calculateBottomPadding() + 16.dp,
            ),
            horizontalArrangement = Arrangement.spacedBy(LIBRARY_GRID_SPACING),
            verticalArrangement = Arrangement.spacedBy(20.dp),
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = PAGE_GUTTER),
        ) {
            items(shelf.items, contentType = { "Detail-3" }, key = { it.browseId ?: it.videoId ?: it.title }) { item ->
                SectionCard(
                    item = item,
                    palette = palette,
                    onClick = { onItemClick(item) },
                    onLongPress = onItemLongPress?.let { { it(item) } },
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}

/**
 * Splits the one subtitle a browse row hands over — "Album • Travis Scott •
 * 2023", or sometimes just "Travis Scott" — into the credit line and the
 * metadata line the header shows separately.
 *
 * Everything is optional, because every caller supplies a different amount of
 * it: the player knows an album's artist but not its year, search knows both,
 * and a home card frequently knows neither.
 */
@Composable
private fun DetailPage.headerLines(trackCount: Int, playtime: String? = null): Pair<String, String> {
    val parts = subtitle.split("•", "·").map { it.trim() }.filter { it.isNotEmpty() }
    val year = parts.lastOrNull { it.length == 4 && it.all(Char::isDigit) }
    val kind = parts.firstOrNull { it.lowercase(Locale.ROOT) in KIND_WORDS }
    val credit = parts.filter { it != year && it != kind }.joinToString(", ")
    // Title case, "Playlist · 2022 · 10 Tracks · 38 min" — except the
    // playtime, whose "min" and "1h 25m" are units, not words.
    // An artist grouped out of a device folder is a plain track list, not an
    // artist page, but it is still billed as the artist it is.
    // A device directory plays like a playlist, but it is billed as a folder.
    val localKind = when {
        LocalGroups.isArtist(browseId) -> stringResource(R.string.artist)
        LocalGroups.isDirectory(browseId) -> stringResource(R.string.folder)
        else -> null
    }
    val meta = listOfNotNull(
        (kind ?: localKind ?: type.localizedLabel())?.capitalizeWords(),
        year,
        trackCount.takeIf { it > 0 }?.let {
            pluralStringResource(R.plurals.track_count_plural, it, it).capitalizeWords()
        },
        playtime,
    ).joinToString(" · ")
    return credit to meta
}

/** The glyph on a release page's placeholder sleeve: what kind of thing has no cover. */
private fun DetailPage.placeholderIcon(): ImageVector = deviceFolderIcon(browseId) ?: when {
    LocalGroups.isArtist(browseId) -> Icons.Rounded.Person
    LocalGroups.isDirectory(browseId) -> Icons.Rounded.Folder
    type == BrowseType.ALBUM -> Icons.Rounded.Album
    type == BrowseType.PLAYLIST -> Icons.AutoMirrored.Rounded.QueueMusic
    else -> OchordIcons.MusicNote
}

/** "10 tracks" → "10 Tracks", "playlist" → "Playlist". */
private fun String.capitalizeWords(): String =
    split(' ').joinToString(" ") { word ->
        word.replaceFirstChar { it.titlecase(Locale.getDefault()) }
    }

/** Subtitle words that name what a page *is* rather than who made it. */
private val KIND_WORDS = setOf(
    "album", "single", "ep", "playlist", "artist", "podcast", "episode", "song", "video",
)

@Composable
private fun BrowseType.localizedLabel(): String? = when (this) {
        BrowseType.ALBUM -> stringResource(R.string.album)
        BrowseType.PLAYLIST -> stringResource(R.string.playlist)
        BrowseType.ARTIST -> stringResource(R.string.artist)
        BrowseType.OTHER -> null
    }

/**
 * How long the page plays for — "41 min", "1h 25m" — summed over the rows
 * on it, or null when none of them carry a duration. A playlist still filling
 * in counts up with it, so the figure is never ahead of the list it sits over.
 */
@Composable
private fun List<Song>.playtime(): String? {
    val minutes = sumOf { it.durationMillis() } / 60_000
    return when {
        minutes <= 0 -> null
        minutes < 60 -> stringResource(R.string.minutes_short, minutes.toInt())
        else -> stringResource(R.string.hours_minutes_short, (minutes / 60).toInt(), (minutes % 60).toInt())
    }
}
