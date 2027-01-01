package com.music.ochord.ui.screens

import com.music.ochord.sharedui.resources.*
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.background
import androidx.compose.foundation.Image
import org.jetbrains.compose.resources.stringResource
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.ScrollableDefaults
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.calculateZoom
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextAlign
import coil3.compose.AsyncImage
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Star
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.music.ochord.ui.components.SearchField
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import com.music.ochord.ui.components.ShelfRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.music.ochord.data.YtMusicRepository
import com.music.ochord.data.model.CARD_ART_PX
import com.music.ochord.data.model.HomeShelf
import com.music.ochord.data.model.LibraryPage
import com.music.ochord.data.model.ROW_ART_PX
import com.music.ochord.data.model.ShelfItem
import com.music.ochord.data.model.UiState
import com.music.ochord.data.model.artworkAt
import com.music.ochord.data.settings.LibrarySort
import com.music.ochord.data.settings.LibraryViewType
import com.music.ochord.ui.AppUi
import com.music.ochord.ui.icons.OchordIcons
import com.music.ochord.ui.components.FavouriteSongsTile
import com.music.ochord.ui.components.LIBRARY_GRID_SPACING
import com.music.ochord.ui.components.MessageState
import com.music.ochord.ui.components.PAGE_GUTTER
import com.music.ochord.ui.components.PullToRefresh
import com.music.ochord.ui.components.SHELF_CARD_WIDTH
import com.music.ochord.ui.components.adaptiveGridColumns
import com.music.ochord.ui.components.displayFavouriteSongsTitle
import com.music.ochord.ui.components.isFavouriteSongsId
import com.music.ochord.ui.components.libraryGrid
import com.music.ochord.ui.components.librarySkeleton

/**
 * The signed-in library: the saved collections, as shelves of cards.
 *
 * Deliberately only the collections. This page used to end with two runs of
 * track rows — "Liked Music" and "Songs" — which are two overlapping answers
 * to the same question and read as one list that couldn't make up its mind: a
 * track that stopped being liked didn't leave the page, it moved down it, into
 * a section most people had taken for more of the same. Liked Music is a
 * playlist, and it is reached the way every other playlist here is, by opening
 * its card.
 *
 * The liked list is still fetched — it is what the rest of the app reads a
 * track's rating off (see MainViewModel's `likeStatuses`); it just isn't a
 * second place to browse it.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LibraryScreen(
    signedIn: Boolean,
    state: UiState<LibraryPage>,
    listState: LazyListState,
    onShelfItemClick: (ShelfItem) -> Unit,
    onShelfItemLongPress: (ShelfItem) -> Unit,
    onNewPlaylist: () -> Unit,
    onImportSpotifyPlaylist: (() -> Unit)? = null,
    /**
     * A shelf's "Show all" — every shelf's row here stops at five cards (see
     * [LibraryGridShelf]), so this is the only way to reach whatever didn't
     * fit.
     */
    onShowAll: (HomeShelf) -> Unit,
    /**
     * The way in to Replay at the head of the page — the row of Replay cards,
     * their placeholders while the history is read, or nothing at all.
     */
    replay: @Composable () -> Unit,
    onSignIn: () -> Unit,
    onRetry: () -> Unit,
    refreshing: Boolean,
    onRefresh: () -> Unit,
    pullState: PullToRefreshState,
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues,
    /**
     * The device's folders — downloads, local files, the remote libraries this
     * build supports — drawn as a list under the Replay cards. Built by the
     * app, since which of those exist is the platform's business.
     */
    links: List<LibraryLink>,
    /**
     * Left unused on phones where downloaded playlists remain in their normal
     * playlist cards when offline (Apple Music style) instead of duplicating
     * an "On device" section in Library.
     */
    deviceItems: List<ShelfItem> = emptyList(),
    /** True when the device has no validated internet connection. */
    isOffline: Boolean = false,
    /** Normalized playlist IDs (without "VL" prefix) that have at least one downloaded song. */
    downloadedPlaylistIds: Set<String> = emptySet(),
    /** Saved playlist cards (using their normal browseIds) for offline display when Library can't fetch. */
    offlineFallbackPlaylists: List<ShelfItem> = emptyList(),
    /** Locally imported playlists (URL/file/Spotify without account), shown inside the normal Playlists grid. */
    localPlaylists: List<ShelfItem> = emptyList(),
    /** The big "Library" heading; the desktop's pages carry none. */
    showTitle: Boolean = true,
    /**
     * When true, renders this exact screen as an offline-only mirror of Library
     * for the Downloaded page: keeps only downloaded pinned items in their
     * Library positions, renders [links] (Playlists/Artists/Albums), displays
     * [recentItems] under [recentSectionTitle], and hides non-downloaded items.
     */
    downloadedOnly: Boolean = false,
    recentSectionTitle: String? = null,
    recentItems: List<ShelfItem> = emptyList(),
    pinnedAlbumFallbacks: List<ShelfItem> = emptyList(),
    emptyMessage: String? = null,
    viewType: LibraryViewType = LibraryViewType.GRID,
) {
    val pinnedPlaylists by AppUi.host.pinnedPlaylists.collectAsStateWithLifecycle()
    val playlistsShelf = remember(state) {
        (state as? UiState.Success)?.data?.shelves?.firstOrNull { it.title == PLAYLISTS }
    }
    val downloadedIdSet = remember(downloadedPlaylistIds) {
        downloadedPlaylistIds.map { it.removePrefix("VL") }.toSet()
    }
    val normalizedPinnedIds = remember(pinnedPlaylists) {
        pinnedPlaylists.map { it.removePrefix("local:playlist:").removePrefix("VL") }
    }
    val offlineMode = isOffline || downloadedOnly
    val availablePlaylists = remember(playlistsShelf, offlineFallbackPlaylists, localPlaylists, offlineMode, downloadedOnly, downloadedIdSet) {
        val remoteFiltered = if (offlineMode) {
            val base = (offlineFallbackPlaylists + playlistsShelf?.items.orEmpty())
                .distinctBy { (it.browseId ?: it.title).removePrefix("VL") }
            base.filter { item ->
                val clean = item.browseId?.removePrefix("VL")
                clean != null && clean in downloadedIdSet
            }
        } else {
            playlistsShelf?.items.orEmpty()
        }
        val localFiltered = if (downloadedOnly) {
            localPlaylists.filter { item ->
                val clean = item.browseId?.removePrefix("VL")
                clean != null && clean in downloadedIdSet
            }
        } else {
            localPlaylists
        }
        (localFiltered + remoteFiltered).distinctBy { (it.browseId ?: it.title).removePrefix("VL") }
    }
    val albumCandidates = remember(state, pinnedAlbumFallbacks) {
        pinnedAlbumFallbacks + (state as? UiState.Success)?.data?.shelves?.filter { it.title == "Albums" }
            ?.flatMap { it.items }.orEmpty()
    }
    val pinnedCandidates = remember(availablePlaylists, recentItems, offlineMode, downloadedIdSet, albumCandidates) {
        if (offlineMode) {
            (availablePlaylists + albumCandidates + recentItems)
                .filter { item ->
                    val clean = item.browseId?.removePrefix("local:playlist:")?.removePrefix("VL")
                    clean != null && clean in downloadedIdSet
                }
                .distinctBy { (it.browseId ?: it.title).removePrefix("local:playlist:").removePrefix("VL") }
        } else {
            availablePlaylists + albumCandidates + recentItems
        }
    }
    val pinnedItems = remember(pinnedCandidates, normalizedPinnedIds) {
        if (normalizedPinnedIds.isEmpty() || pinnedCandidates.isEmpty()) emptyList()
        else {
            val byId = pinnedCandidates
                .filter { it.browseId != null }
                .associateBy { it.browseId!!.removePrefix("local:playlist:").removePrefix("VL") }
            normalizedPinnedIds.mapNotNull { byId[it] }
        }
    }
    if (downloadedOnly) {
        BoxWithConstraints(modifier = modifier.fillMaxSize()) {
            val gridCols = adaptiveGridColumns(maxWidth - PAGE_GUTTER * 2)
            LazyColumn(
                state = listState,
                modifier = Modifier.fillMaxSize(),
                contentPadding = contentPadding,
            ) {
                if (links.isEmpty() && pinnedItems.isEmpty() && recentItems.isEmpty()) {
                    item(key = "downloaded_empty", contentType = "downloaded_empty") {
                        MessageState(
                            message = emptyMessage ?: "No downloaded music yet.\nDownload a playlist, Favourite Songs, or a saved album to listen offline.",
                        )
                    }
                    return@LazyColumn
                }
                if (pinnedItems.isNotEmpty()) {
                    item(key = "pinned_grid", contentType = "pinned_grid") {
                        PinnedPlaylistsGrid(
                            items = pinnedItems,
                            columns = gridCols,
                            onItemClick = onShelfItemClick,
                            onItemLongPress = onShelfItemLongPress,
                        )
                    }
                }
                if (links.isNotEmpty()) {
                    item(key = "links", contentType = "links") { LibraryLinkList(links = links, onClick = onShelfItemClick) }
                }
                if (recentItems.isNotEmpty()) {
                    item(key = "recent_downloaded_header", contentType = "recent_downloaded_header") {
                        Column(Modifier.padding(bottom = 8.dp)) {
                            SectionHeader(title = recentSectionTitle ?: "Recently Downloaded")
                        }
                    }
                    libraryCollectionItems(
                        items = recentItems,
                        keyPrefix = "recent_dl",
                        columns = gridCols,
                        viewType = viewType,
                        normalizedPinnedIds = normalizedPinnedIds,
                        onItemClick = onShelfItemClick,
                        onItemLongPress = onShelfItemLongPress,
                    )
                }
            }
        }
        return
    }
    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
    val gridCols = adaptiveGridColumns(maxWidth - PAGE_GUTTER * 2)
    val wide = maxWidth > maxHeight
    var recentColumns by remember(maxWidth, maxHeight) { mutableStateOf(if (wide) 6 else 2) }
    var filterOpen by rememberSaveable { mutableStateOf(false) }
    var filterText by rememberSaveable { mutableStateOf("") }
    val collection = remember(state, signedIn, offlineMode, availablePlaylists, normalizedPinnedIds, localPlaylists) {
        val all = if (!signedIn || offlineMode) availablePlaylists else {
            val albums = (state as? UiState.Success)?.data?.shelves
                ?.firstOrNull { it.title == "Albums" }?.items.orEmpty()
            (localPlaylists + playlistsShelf?.pinnedFirst(pinnedPlaylists)?.items.orEmpty() + albums)
                .distinctBy { (it.browseId ?: it.title).removePrefix("VL") }
        }
        hidePinnedFavouriteSongs(all, normalizedPinnedIds)
    }
    val filtered = remember(collection, filterText) { filterCollection(collection, filterText) }
    PullToRefresh(
        refreshing = refreshing,
        onRefresh = onRefresh,
        state = pullState,
        modifier = Modifier.fillMaxSize().libraryPinch(viewType, { recentColumns }) { recentColumns = it },
    ) {
        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize(),
            contentPadding = if (showTitle) {
                PaddingValues(
                    top = (contentPadding.calculateTopPadding() - 52.dp).coerceAtLeast(0.dp),
                    bottom = contentPadding.calculateBottomPadding(),
                )
            } else {
                contentPadding
            },
        ) {
            if (showTitle) {
                item(key = "title", contentType = "title") {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .padding(start = PAGE_GUTTER, end = 196.dp),
                        contentAlignment = Alignment.CenterStart,
                    ) {
                        Text(
                            text = stringResource(Res.string.library),
                            style = MaterialTheme.typography.displayLarge,
                            color = MaterialTheme.colorScheme.onBackground,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    Spacer(Modifier.height(6.dp))
                }
            }
            // Pinned playlists grid: 3 columns in portrait, 6 columns in landscape/tablet.
            // Offline: only pinned playlists with at least one downloaded song remain.
            if (pinnedItems.isNotEmpty()) {
                item(key = "pinned_grid", contentType = "pinned_grid") {
                    PinnedPlaylistsGrid(
                        items = pinnedItems,
                        columns = gridCols,
                        onItemClick = onShelfItemClick,
                        onItemLongPress = onShelfItemLongPress,
                    )
                }
            }
            if (links.isNotEmpty()) {
                item(key = "links", contentType = "links") { LibraryLinkList(links = links, onClick = onShelfItemClick) }
            }
            if (collection.isNotEmpty() || filterOpen) {
                item(key = "collection-header", contentType = "collection-header") {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth().padding(start = PAGE_GUTTER, end = PAGE_GUTTER - 8.dp),
                    ) {
                        Text(
                            text = stringResource(Res.string.music_recently_added),
                            style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold, letterSpacing = (-0.6).sp),
                            color = MaterialTheme.colorScheme.onBackground,
                            modifier = Modifier.weight(1f),
                        )
                        androidx.compose.material3.IconButton(onClick = {
                            filterOpen = !filterOpen
                            filterText = ""
                        }) {
                            Icon(
                                imageVector = OchordIcons.Search,
                                contentDescription = stringResource(
                                    if (filterOpen) Res.string.clear_search else Res.string.music_find_collection,
                                ),
                                tint = if (filterOpen) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurface,
                            )
                        }
                    }
                    if (filterOpen) {
                        SearchField(
                            query = filterText,
                            onQueryChange = { filterText = it },
                            onSubmit = {},
                            placeholder = stringResource(Res.string.music_find_collection),
                            modifier = Modifier.padding(horizontal = PAGE_GUTTER).padding(bottom = 12.dp),
                        )
                    }
                }
                if (filtered.isEmpty() && filterText.isNotBlank()) {
                    item(key = "Library-single-1", contentType = "Library-single-1") { MessageState(stringResource(Res.string.music_no_matches, filterText.trim())) }
                }
                libraryCollectionItems(
                    items = filtered,
                    keyPrefix = "collection",
                    columns = recentColumns,
                    viewType = viewType,
                    normalizedPinnedIds = normalizedPinnedIds,
                    onItemClick = onShelfItemClick,
                    onItemLongPress = onShelfItemLongPress,
                )
            }
            when {
                !signedIn -> item(key = "Library-single-2", contentType = "Library-single-2") {
                com.music.ochord.ui.components.SignInBanner(home = true, onSignIn = onSignIn,
                    modifier = Modifier.padding(vertical = 16.dp),
                    motion = LocalArtworkMotion.current && !listState.isScrollInProgress)
                }
                offlineMode -> Unit
                state is UiState.Loading && collection.isEmpty() -> librarySkeleton()
                state is UiState.Error -> item(key = "Library-single-3", contentType = "Library-single-3") {
                    MessageState(state.message, actionLabel = stringResource(Res.string.retry), onAction = onRetry)
                }
            }
        }
    }
    }
}

private val wordBoundary = Regex("\\s+")

/** All words must match, in any order, across the title and credits. */
internal fun filterCollection(items: List<ShelfItem>, query: String): List<ShelfItem> {
    if (query.isBlank()) return items
    val words = query.trim().split(wordBoundary)
    return items.filter { item ->
        words.all { item.title.contains(it, ignoreCase = true) || item.subtitle.contains(it, ignoreCase = true) }
    }
}

/** One of the Library's folder rows: the page [item] opens, behind [icon]. */
/** [logo], when set, is drawn in place of [icon] — a service's own mark. */
data class LibraryLink(val item: ShelfItem, val icon: ImageVector, val logo: DrawableResource? = null)

/**
 * Hides "Favourite Songs" from the lower Playlists grid when it is already
 * shown in the top Pinned row. All other pinned playlists stay visible below.
 */
private fun hidePinnedFavouriteSongs(
    items: List<ShelfItem>,
    normalizedPinnedIds: List<String>,
): List<ShelfItem> = items.filterNot { item ->
    val norm = item.browseId?.removePrefix("local:playlist:")?.removePrefix("VL")
    isFavouriteSongsId(item.browseId) && norm != null && norm in normalizedPinnedIds
}

/**
 * The folders as a plain list — icon, name, chevron, hairlines between — the
 * way a music app's library has always opened, rather than as cards that all
 * look alike because none of them has artwork.
 */
@Composable
private fun LibraryLinkList(links: List<LibraryLink>, onClick: (ShelfItem) -> Unit) {
    BoxWithConstraints(Modifier.fillMaxWidth().padding(horizontal = PAGE_GUTTER).padding(top = 6.dp, bottom = 14.dp)) {
        val columns = if (maxWidth >= 620.dp && links.size > 1) 2 else 1
        Column(
            Modifier.fillMaxWidth(),
        ) {
            for (first in links.indices step columns) {
                Row(Modifier.fillMaxWidth()) {
                    repeat(columns) { offset ->
                        val index = first + offset
                        val link = links.getOrNull(index)
                        if (link == null) {
                            Spacer(Modifier.weight(1f))
                        } else {
                            Column(Modifier.weight(1f)) {
                                Row(
                                    Modifier.fillMaxWidth().heightIn(min = 52.dp)
                                        .clickable { onClick(link.item) }.padding(horizontal = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    if (link.logo != null) {
                                        Icon(painterResource(link.logo), null, Modifier.size(LINK_ICON_SIZE),
                                            tint = MaterialTheme.colorScheme.onBackground)
                                    } else {
                                        Icon(link.icon, null, Modifier.size(LINK_ICON_SIZE),
                                            tint = MaterialTheme.colorScheme.onBackground)
                                    }
                                    Spacer(Modifier.width(LINK_ICON_GAP))
                                    Text(
                                        link.item.title,
                                        style = MaterialTheme.typography.bodyLarge.copy(fontSize = 18.sp),
                                        color = MaterialTheme.colorScheme.onBackground,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f),
                                    )
                                }
                                if (index + columns < links.size) {
                                    HorizontalDivider(
                                        Modifier.padding(start = 8.dp + LINK_ICON_SIZE + LINK_ICON_GAP),
                                        thickness = 0.5.dp, color = MaterialTheme.colorScheme.outline,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

private val LINK_ICON_SIZE = 26.dp
private val LINK_ICON_GAP = 16.dp

/** Up to 6 pinned playlists: 3 columns in portrait, 6 columns in landscape/tablet. */
@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun PinnedPlaylistsGrid(
    items: List<ShelfItem>,
    columns: Int,
    onItemClick: (ShelfItem) -> Unit,
    onItemLongPress: (ShelfItem) -> Unit,
) {
    val cols = columns.coerceAtLeast(1)
    val rows = items.chunked(cols)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = PAGE_GUTTER)
            .padding(top = 6.dp, bottom = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        rows.forEach { row ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                row.forEach { item ->
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .combinedClickable(
                                onClick = { onItemClick(item) },
                                onLongClick = { onItemLongPress(item) },
                            ),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(1f)
                                .clip(RoundedCornerShape(10.dp))
                                .background(MaterialTheme.colorScheme.surfaceVariant),
                            contentAlignment = Alignment.Center,
                        ) {
                            if (isFavouriteSongsId(item.browseId)) {
                                FavouriteSongsTile(
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.fillMaxSize(),
                                )
                            } else {
                                AsyncImage(
                                    model = item.thumbnailUrl.artworkAt(CARD_ART_PX),
                                    contentDescription = item.title,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize(),
                                )
                            }
                            com.music.ochord.ui.components.LibraryArtworkTitle(item)
                        }
                        Text(
                            text = displayFavouriteSongsTitle(item.browseId, item.title),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onBackground,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            textAlign = TextAlign.Center,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 5.dp),
                        )
                    }
                }
                repeat(cols - row.size) {
                    Spacer(Modifier.weight(1f))
                }
            }
        }
    }
}

// Offline and older cached releases can have only the flattened provider subtitle.
private val creditSeparator = Regex("""\s*,\s+|\s+(&|x|feat\.?|ft\.?|featuring)\s+""", RegexOption.IGNORE_CASE)
private val releaseMetadata = Regex(
    """(?:album|single|ep|playlist|compilation|mix|on this device|downloaded playlist|public|private|unlisted|(?:19|20)\d{2}|[\d,.]+[KM]?\s+(?:songs?|tracks?|videos?|views?|likes?|subscribers?|plays?))""",
    RegexOption.IGNORE_CASE,
)

internal fun ShelfItem.libraryCredit(): String {
    if (isFavouriteSongsId(browseId)) return ""
    libraryArtist?.trim()?.takeIf { it.isNotEmpty() }?.let { return it }
    val credit = subtitle.split(" • ", " · ").map { it.trim() }
        .firstOrNull { it.isNotEmpty() && !releaseMetadata.matches(it) } ?: return ""
    return credit.removePrefix("By ").split(creditSeparator, limit = 2).first().trim()
}

/** Shared grid (3× portrait / 6× landscape) or list rows for Library & Downloaded collections. */
private fun androidx.compose.foundation.lazy.LazyListScope.libraryCollectionItems(
    items: List<ShelfItem>,
    keyPrefix: String,
    columns: Int,
    viewType: LibraryViewType,
    normalizedPinnedIds: Collection<String>,
    onItemClick: (ShelfItem) -> Unit,
    onItemLongPress: (ShelfItem) -> Unit,
    compactCredit: Boolean = true,
) {
    if (viewType == LibraryViewType.LIST) {
        items(
            count = items.size,
            contentType = { "collection-list" },
            key = { idx -> "${keyPrefix}_list:${items[idx].browseId ?: items[idx].title}:$idx" },
        ) { idx ->
            val item = items[idx]
            val cleanId = item.browseId?.removePrefix("local:playlist:")?.removePrefix("VL")
            LibraryCollectionListRow(
                compactCredit = compactCredit,
                item = item,
                showStar = isFavouriteSongsId(item.browseId) || (cleanId != null && cleanId in normalizedPinnedIds),
                showDivider = idx < items.lastIndex,
                onClick = { onItemClick(item) },
                onLongPress = { onItemLongPress(item) },
            )
        }
    } else {
        val cols = columns.coerceAtLeast(1)
        items(
            count = (items.size + cols - 1) / cols,
            key = { idx ->
                val first = items[idx * cols]
                "$keyPrefix:row:$idx:" + (first.browseId ?: first.title)
            },
            contentType = { "collection-row" },
        ) { idx ->
            val row = items.subList(idx * cols, minOf((idx + 1) * cols, items.size))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = PAGE_GUTTER)
                    .padding(bottom = 18.dp),
                horizontalArrangement = Arrangement.spacedBy(LIBRARY_GRID_SPACING),
            ) {
                row.forEach { item ->
                    ShelfCard(
                        item = item,
                        libraryArtwork = true,
                        onClick = { onItemClick(item) },
                        onLongPress = { onItemLongPress(item) },
                        modifier = Modifier.weight(1f),
                        isPinned = item.browseId?.removePrefix("local:playlist:")?.removePrefix("VL") in normalizedPinnedIds,
                        showPinIcon = false,
                        libraryCaption = true,
                    )
                }
                repeat(cols - row.size) {
                    Spacer(Modifier.weight(1f))
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun LibraryCollectionListRow(
    item: ShelfItem,
    showStar: Boolean,
    showDivider: Boolean,
    onClick: () -> Unit,
    onLongPress: () -> Unit,
    compactCredit: Boolean,
) {
    val isFav = isFavouriteSongsId(item.browseId)
    val starGold = Color(0xFFFFC107)
    Column {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .combinedClickable(
                    onClick = onClick,
                    onLongClick = onLongPress,
                )
                .padding(start = 6.dp, end = PAGE_GUTTER, top = 8.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier.width(14.dp),
                contentAlignment = Alignment.Center,
            ) {
                if (showStar) {
                    Icon(
                        imageVector = Icons.Rounded.Star,
                        contentDescription = null,
                        tint = if (isFav) com.music.ochord.ui.components.FavouriteStarRed else starGold,
                        modifier = Modifier.size(10.dp),
                    )
                }
            }
            Box(
                Modifier.size(52.dp).clip(RoundedCornerShape(8.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant),
            ) {
                if (isFav) {
                    FavouriteSongsTile(shape = RoundedCornerShape(8.dp), modifier = Modifier.fillMaxSize())
                } else if (!item.thumbnailUrl.isNullOrBlank()) {
                    AsyncImage(
                        model = item.thumbnailUrl.artworkAt(ROW_ART_PX),
                        contentDescription = item.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                    )
                }
                com.music.ochord.ui.components.LibraryArtworkTitle(item)
            }
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    text = displayFavouriteSongsTitle(item.browseId, item.title),
                style = if (compactCredit) MaterialTheme.typography.titleMedium.copy(
                    fontSize = 14.sp, lineHeight = 18.sp, fontWeight = FontWeight.Medium,
                ) else MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Normal),
                    color = MaterialTheme.colorScheme.onBackground,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            val subtitle = if (compactCredit) remember(item) { item.libraryCredit() } else item.subtitle
            if (compactCredit || (subtitle.isNotBlank() && !isFav)) {
                    Spacer(Modifier.height(2.dp))
                    Text(
                    text = subtitle,
                    style = if (compactCredit) MaterialTheme.typography.bodySmall.copy(
                        fontSize = 12.sp, lineHeight = 16.sp,
                    ) else MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
        if (showDivider) {
            HorizontalDivider(
                modifier = Modifier.padding(start = 6.dp + 14.dp + 52.dp + 14.dp),
                thickness = 0.5.dp,
                color = MaterialTheme.colorScheme.outline.copy(alpha = 0.55f),
            )
        }
    }
}

/**
 * The one shelf on this page that can be written to: it leads with the tile
 * that creates a playlist, and holding a card gets rename and delete on top of
 * the queue actions every other shelf's menu offers.
 */
@Composable
private fun PlaylistShelf(
    shelf: HomeShelf,
    onItemClick: (ShelfItem) -> Unit,
    onItemLongPress: (ShelfItem) -> Unit,
    onNewPlaylist: () -> Unit,
    onImportSpotifyPlaylist: (() -> Unit)? = null,
    onShowAll: () -> Unit,
    pinnedPlaylists: List<String> = emptyList(),
) {
    val creationCards: @Composable () -> Unit = {
        Row(horizontalArrangement = Arrangement.spacedBy(LIBRARY_GRID_SPACING)) {
            NewShelfCard(
                icon = OchordIcons.Plus,
                label = stringResource(Res.string.new_playlist),
                subtitle = stringResource(Res.string.saved_to_youtube_music),
                onClick = onNewPlaylist,
            )
            if (onImportSpotifyPlaylist != null) {
                NewShelfCard(
                    icon = OchordIcons.Download,
                    label = stringResource(Res.string.import_spotify),
                    subtitle = stringResource(Res.string.import_spotify_subtitle),
                    onClick = onImportSpotifyPlaylist,
                    logo = Res.drawable.spotify_logo,
                )
            }
        }
    }

    val hasPlaylists = shelf.items.isNotEmpty()

    LibraryGridShelf(
        shelf = shelf,
        onItemClick = onItemClick,
        onItemLongPress = onItemLongPress,
        onShowAll = onShowAll,
        pinnedPlaylists = pinnedPlaylists,
        leadingCard = if (!hasPlaylists) creationCards else null,
        trailingCard = if (hasPlaylists) creationCards else null,
    )
}

/** A Library shelf's preview row never swipes past this many cards. */
private const val LIBRARY_ROW_MAX_ITEMS = 5

/**
 * A Library shelf: a sideways-scrolling row of [SHELF_CARD_WIDTH] cards, the
 * same as every other shelf, but stopped at [LIBRARY_ROW_MAX_ITEMS] rather
 * than left to run the shelf's whole length — with a "Show all" beside the
 * title whenever there's more than that, opening the rest as a
 * vertically-scrolling grid instead. See [LibraryGridPage].
 *
 * [leadingCard], if given, occupies the first slot and counts against that
 * cap — see [PlaylistShelf].
 */
@Composable
internal fun LibraryGridShelf(
    shelf: HomeShelf,
    onItemClick: (ShelfItem) -> Unit,
    onItemLongPress: (ShelfItem) -> Unit,
    onShowAll: () -> Unit,
    leadingCard: (@Composable () -> Unit)? = null,
    trailingCard: (@Composable () -> Unit)? = null,
    pinnedPlaylists: List<String> = emptyList(),
) {
    val extraCount = (if (leadingCard != null) 1 else 0) + (if (trailingCard != null) 1 else 0)
    val visibleItems = shelf.items.take((LIBRARY_ROW_MAX_ITEMS - extraCount).coerceAtLeast(0))
    val normalizedPinnedIds = remember(pinnedPlaylists) {
        pinnedPlaylists.map { it.removePrefix("local:playlist:").removePrefix("VL") }.toSet()
    }
    val cardKeys = remember(visibleItems) { shelfCardKeys(visibleItems) }
    Column(Modifier.padding(bottom = 26.dp)) {
        SectionHeader(
            title = shelf.title,
            subtitle = shelf.subtitle,
            onShowAll = onShowAll.takeIf { shelf.items.size + extraCount > LIBRARY_ROW_MAX_ITEMS },
        )
        ShelfRow(
            contentPadding = PaddingValues(horizontal = PAGE_GUTTER),
            horizontalArrangement = Arrangement.spacedBy(LIBRARY_GRID_SPACING),
            flingBehavior = ScrollableDefaults.flingBehavior(),
        ) {
            leadingCard?.let { card -> item(key = "leading", contentType = "leading") { card() } }
            items(visibleItems.size, contentType = { "Library-4" }, key = { cardKeys[it] }) { index ->
                val item = visibleItems[index]
                ShelfCard(
                    item = item,
                    libraryArtwork = true,
                    onClick = { onItemClick(item) },
                    onLongPress = { onItemLongPress(item) },
                    libraryCaption = shelf.title == "Albums",
                    isPinned = item.browseId?.removePrefix("local:playlist:")?.removePrefix("VL") in normalizedPinnedIds,
                )
            }
            trailingCard?.let { card -> item(key = "trailing", contentType = "trailing") { card() } }
        }
    }
}

/**
 * One key per card in a shelf row, unique however the cards repeat. A lazy row
 * throws on a key it has seen twice, and two cards can share a browse id (a
 * shelf that lists one twice) or, with none, a title. Prefixed so no card's
 * key can be the row's "leading" or "trailing" card's.
 */
internal fun shelfCardKeys(items: List<ShelfItem>): List<String> {
    val seen = HashMap<String, Int>()
    return items.map { item ->
        val base = "card:" + (item.browseId ?: item.videoId ?: item.title)
        val count = (seen[base] ?: 0) + 1
        seen[base] = count
        if (count == 1) base else "$base#$count"
    }
}

/**
 * Apple Music-style vertical Playlists page with large bold title, rounded
 * "Search in Playlists" bar (reusing the exact Settings [SearchField]),
 *Favourite Songs red-star tile, star indicators on pinned/favourite rows, and
 * existing [LibrarySort] ordering. No standalone "New playlist" tile.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun PlaylistsListPage(
    shelf: HomeShelf,
    listState: LazyListState,
    onItemClick: (ShelfItem) -> Unit,
    onItemLongPress: (ShelfItem) -> Unit,
    contentPadding: PaddingValues,
    downloadedOnly: Boolean = false,
    viewType: LibraryViewType = LibraryViewType.LIST,
    modifier: Modifier = Modifier,
) {
    val pinnedPlaylists by AppUi.host.pinnedPlaylists.collectAsStateWithLifecycle()
    val librarySort by AppUi.host.librarySort.collectAsStateWithLifecycle()
    val normalizedPinnedIds = remember(pinnedPlaylists) {
        pinnedPlaylists.map { it.removePrefix("local:playlist:").removePrefix("VL") }.toSet()
    }
    var query by rememberSaveable { mutableStateOf("") }
    val sorted = remember(shelf, pinnedPlaylists, librarySort) {
        val normalizedShelf = shelf.copy(
            items = shelf.items.map { item ->
                item.copy(title = displayFavouriteSongsTitle(item.browseId, item.title))
            },
        )
        normalizedShelf.pinnedFirst(pinnedPlaylists).sortedForLibrary(librarySort).items
    }
    val visible = remember(sorted, query) { filterCollection(sorted, query) }

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        var gridCols by remember(maxWidth) { mutableStateOf(adaptiveGridColumns(maxWidth - PAGE_GUTTER * 2)) }
        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize().libraryPinch(viewType, { gridCols }) { gridCols = it },
            contentPadding = contentPadding,
        ) {
            item(key = "playlists_title", contentType = "playlists_title") {
                Text(
                    text = if (downloadedOnly) "Downloaded Playlists" else shelf.title,
                    style = MaterialTheme.typography.displayLarge,
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.padding(horizontal = PAGE_GUTTER, vertical = 8.dp),
                )
            }
            item(key = "playlists_search", contentType = "playlists_search") {
                SearchField(
                    query = query,
                    onQueryChange = { query = it },
                    onSubmit = {},
                    placeholder = stringResource(Res.string.music_find_playlist),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = PAGE_GUTTER)
                        .padding(top = 4.dp, bottom = 12.dp),
                )
            }
            if (visible.isEmpty()) {
                item(key = "playlists_empty", contentType = "playlists_empty") {
                    MessageState(
                        message = when {
                            query.isNotBlank() -> "No playlists match \"${query.trim()}\""
                            downloadedOnly -> "No downloaded playlists yet."
                            else -> "No playlists yet."
                        },
                    )
                }
            } else {
                libraryCollectionItems(
                    items = visible,
                    keyPrefix = "pl",
                    columns = gridCols,
                    viewType = viewType,
                    normalizedPinnedIds = normalizedPinnedIds,
                    onItemClick = onItemClick,
                    onItemLongPress = onItemLongPress,
                )
            }
        }
    }
}

/**
 * Everything a Library shelf's "Show all" opens onto — renders either a
 * universal 3× portrait / 6× landscape grid or a clean list view.
 */
@Composable
fun LibraryGridPage(
    shelf: HomeShelf,
    gridState: LazyGridState,
    onItemClick: (ShelfItem) -> Unit,
    onItemLongPress: (ShelfItem) -> Unit,
    contentPadding: PaddingValues,
    modifier: Modifier = Modifier,
    onNewPlaylist: (() -> Unit)? = null,
    viewType: LibraryViewType = LibraryViewType.GRID,
    albumPage: Boolean = shelf.title == "Albums",
) {
    // Re-read live rather than trusting [shelf] to already be sorted: this page
    // is opened from a snapshot (see `AppRoute.LibraryShowAll`), and a
    // pin toggled from this page's own long-press menu must move the card
    // immediately rather than waiting for the row underneath to be revisited.
    val pinnedPlaylists by AppUi.host.pinnedPlaylists.collectAsStateWithLifecycle()
    val librarySort by AppUi.host.librarySort.collectAsStateWithLifecycle()
    val normalizedPinnedIds = remember(pinnedPlaylists) {
        pinnedPlaylists.map { it.removePrefix("local:playlist:").removePrefix("VL") }.toSet()
    }
    // Pinning wins over the default order, but an explicit sort is a stronger,
    // more deliberate signal than a pin and is left to reorder the whole grid,
    // pinned cards included.
    val sortedShelf = remember(shelf, pinnedPlaylists, librarySort) {
        shelf.pinnedFirst(pinnedPlaylists).sortedForLibrary(librarySort)
    }
    val keys = remember(sortedShelf.items) { shelfCardKeys(sortedShelf.items) }
    if (viewType == LibraryViewType.LIST) {
        LazyColumn(
            modifier = modifier.fillMaxSize(),
            contentPadding = contentPadding,
        ) {
            libraryCollectionItems(
                compactCredit = albumPage,
                items = sortedShelf.items,
                keyPrefix = "grid_page",
                columns = 1,
                viewType = LibraryViewType.LIST,
                normalizedPinnedIds = normalizedPinnedIds,
                onItemClick = onItemClick,
                onItemLongPress = onItemLongPress,
            )
        }
        return
    }
    BoxWithConstraints(modifier.fillMaxSize()) {
        val grid = libraryGrid(maxWidth - PAGE_GUTTER * 2)
        var count by remember(maxWidth) { mutableStateOf(grid.columns) }
        LazyVerticalGrid(
            columns = GridCells.Fixed(count),
            state = gridState,
            contentPadding = contentPadding,
            horizontalArrangement = Arrangement.spacedBy(LIBRARY_GRID_SPACING),
            verticalArrangement = Arrangement.spacedBy(20.dp),
            modifier = Modifier.padding(horizontal = PAGE_GUTTER).libraryPinch(viewType, { count }) { count = it },
        ) {
            if (onNewPlaylist != null) {
                item(key = "leading", contentType = "leading") {
                    NewShelfCard(
                        icon = OchordIcons.Plus,
                        label = stringResource(Res.string.new_playlist),
                        subtitle = stringResource(Res.string.saved_to_youtube_music),
                        onClick = onNewPlaylist,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
            items(count = sortedShelf.items.size, contentType = { "Library-5" }, key = { keys[it] }) { index ->
                val item = sortedShelf.items[index]
                ShelfCard(
                    item = item,
                    libraryArtwork = true,
                    onClick = { onItemClick(item) },
                    onLongPress = { onItemLongPress(item) },
                    modifier = Modifier.fillMaxWidth(),
                libraryCaption = albumPage,
                    isPinned = item.browseId?.removePrefix("local:playlist:")?.removePrefix("VL") in normalizedPinnedIds,
                )
            }
        }
    }
}

/**
 * Moves whichever of this shelf's cards are in [pinned] to the front, in the
 * order they were pinned, leaving everything else in its existing order behind
 * them.
 *
 * A no-op on any shelf that isn't Playlists: [pinned] only ever holds playlist
 * browse ids, so an album or artist shelf never has a card that matches.
 */
private fun HomeShelf.pinnedFirst(pinned: List<String>): HomeShelf {
    if (pinned.isEmpty()) return this
    fun norm(id: String) = id.removePrefix("local:playlist:").removePrefix("VL")
    val byId = items.filter { it.browseId != null }.associateBy { norm(it.browseId!!) }
    val pinnedItems = pinned.mapNotNull { byId[norm(it)] }.distinctBy { norm(it.browseId!!) }
    if (pinnedItems.isEmpty()) return this
    val pinnedSet = pinnedItems.mapTo(HashSet()) { norm(it.browseId!!) }
    return copy(items = pinnedItems + items.filter { it.browseId == null || norm(it.browseId!!) !in pinnedSet })
}

/**
 * A card's title is all a Library shelf carries, so [LibrarySort.DEFAULT] is
 * the only option that isn't alphabetical — everything else sorts on it.
 */
private fun HomeShelf.sortedForLibrary(sort: LibrarySort): HomeShelf = when (sort) {
    LibrarySort.DEFAULT -> this
    LibrarySort.TITLE_ASC -> copy(items = items.sortedWith(compareBy(String.CASE_INSENSITIVE_ORDER) { it.title }))
    LibrarySort.TITLE_DESC -> copy(
        items = items.sortedWith(compareByDescending(String.CASE_INSENSITIVE_ORDER) { it.title }),
    )
}

/** The library feed whose cards are the account's own — see [PlaylistShelf]. */
private const val PLAYLISTS = YtMusicRepository.PLAYLISTS_SHELF

internal fun zoomColumns(current: Int, expand: Boolean): Int =
    if (expand) when { current > 4 -> 4; current > 3 -> 3; else -> 2 }
    else when { current < 3 -> 3; current < 4 -> 4; else -> 6 }

private fun Modifier.libraryPinch(type: LibraryViewType, columns: () -> Int, set: (Int) -> Unit): Modifier =
    if (type == LibraryViewType.LIST) this else pointerInput(Unit) {
        awaitEachGesture {
            awaitFirstDown(requireUnconsumed = false)
            var zoom = 1f
            do {
                val event = awaitPointerEvent(PointerEventPass.Initial)
                if (event.changes.count { it.pressed } >= 2) {
                    zoom *= event.calculateZoom()
                    event.changes.forEach { it.consume() }
                    if (zoom > 1.22f || zoom < 0.82f) {
                        set(zoomColumns(columns(), zoom > 1f))
                        zoom = 1f
                    }
                }
            } while (event.changes.any { it.pressed })
        }
    }
