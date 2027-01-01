package com.music.ochord.ui.screens

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.QueueMusic
import androidx.compose.material.icons.rounded.Album
import androidx.compose.material.icons.rounded.Cloud
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.Lan
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.music.ochord.R
import com.music.ochord.data.model.ShelfItem
import com.music.ochord.data.settings.AppSettings
import com.music.ochord.download.Downloads
import com.music.ochord.download.SavedCollection
import com.music.ochord.sharedui.resources.Res
import com.music.ochord.sharedui.resources.spotify_logo
import com.music.ochord.ui.components.PAGE_GUTTER
import com.music.ochord.ui.components.ReplayCardRowSkeleton
import com.music.ochord.ui.replay.ReplayCardRow
import com.music.ochord.ui.replay.ReplayHeroCard
import com.music.ochord.ui.replay.ReplayStoryPage

// The phone's halves of the shared Library page: category rows and device releases.

/**
 * The Library category list (Apple Music style):
 * Downloads, Local Music, optional Cache/WebDAV/SMB, Spotify (when connected),
 * Artists (just below Spotify — opens subscribed/library artists), Playlists, and Albums.
 */
@Composable
fun libraryLinks(includeHidden: Boolean = false): List<LibraryLink> {
    val webdavConfigured by AppSettings.webdavUrl.collectAsStateWithLifecycle()
    val smbHost by AppSettings.smbHost.collectAsStateWithLifecycle()
    val smbShare by AppSettings.smbShare.collectAsStateWithLifecycle()
    val showLocalMusic by AppSettings.showLocalMusic.collectAsStateWithLifecycle()
    val spotifyConnected by AppSettings.spotifySpdcToken.collectAsStateWithLifecycle()
    val categoryOrder by AppSettings.libraryCategoryOrder.collectAsStateWithLifecycle()
    val hiddenCategories by AppSettings.hiddenLibraryCategories.collectAsStateWithLifecycle()
    fun link(title: String, subtitle: String, browseId: String, icon: ImageVector = deviceFolderIcon(browseId) ?: Icons.Rounded.Cloud) = LibraryLink(
        item = ShelfItem(
            title = title,
            subtitle = subtitle,
            thumbnailUrl = null,
            videoId = null,
            browseId = browseId,
        ),
        icon = icon,
    )
    val defaults = listOfNotNull(
        link(
            stringResource(R.string.downloads),
            stringResource(R.string.downloaded_songs),
            "local:downloads",
        ),
        link(
            stringResource(R.string.local_music),
            stringResource(R.string.audio_files_on_device),
            "local:all",
        ).takeIf { showLocalMusic },
        link(
            stringResource(R.string.webdav),
            stringResource(R.string.webdav_subtitle),
            com.music.ochord.data.webdav.WebDavConfig.BROWSE_ID,
        ).takeIf { webdavConfigured.isNotBlank() },
        link(
            stringResource(R.string.smb),
            stringResource(R.string.smb_subtitle),
            com.music.ochord.data.smb.SmbConfig.BROWSE_ID,
        ).takeIf { smbHost.isNotBlank() && smbShare.isNotBlank() },
        link(
            stringResource(R.string.spotify),
            stringResource(R.string.spotify_library_subtitle),
            SPOTIFY_BROWSE_ID,
        ).takeIf { spotifyConnected.isNotBlank() }?.copy(logo = Res.drawable.spotify_logo),
        // Subscribed / library artists, placed right below Spotify.
        link(
            stringResource(R.string.artists),
            "",
            ARTISTS_BROWSE_ID,
            icon = Icons.Rounded.Mic,
        ),
        link(
            stringResource(R.string.playlists),
            "",
            PLAYLISTS_BROWSE_ID,
            icon = Icons.AutoMirrored.Rounded.QueueMusic,
        ),
        link(
            stringResource(R.string.albums),
            "",
            ALBUMS_BROWSE_ID,
            icon = Icons.Rounded.Album,
        ),
    )
    val ordered = applyLibraryCategoryOrder(defaults, categoryOrder)
    return if (includeHidden) ordered else ordered.filterNot { it.item.browseId in hiddenCategories }
}

/**
 * Category rows for the offline-only Downloaded mirror of Library:
 * Playlists, Artists, and Albums in the exact same relative order as Library
 * (omitting the Downloaded row itself and respecting Edit Categories visibility).
 */
@Composable
fun downloadedLibraryLinks(): List<LibraryLink> {
    val categoryOrder by AppSettings.libraryCategoryOrder.collectAsStateWithLifecycle()
    val hiddenCategories by AppSettings.hiddenLibraryCategories.collectAsStateWithLifecycle()
    fun link(title: String, browseId: String, icon: ImageVector) = LibraryLink(
        item = ShelfItem(
            title = title,
            subtitle = "",
            thumbnailUrl = null,
            videoId = null,
            browseId = browseId,
        ),
        icon = icon,
    )
    val defaults = listOf(
        link(stringResource(R.string.artists), DOWNLOADED_ARTISTS_BROWSE_ID, Icons.Rounded.Mic),
        link(stringResource(R.string.playlists), DOWNLOADED_PLAYLISTS_BROWSE_ID, Icons.AutoMirrored.Rounded.QueueMusic),
        link(stringResource(R.string.albums), DOWNLOADED_ALBUMS_BROWSE_ID, Icons.Rounded.Album),
    )
    return listOf(link(stringResource(R.string.songs), "downloaded:songs", Icons.Rounded.Download)) +
        applyLibraryCategoryOrder(defaults, categoryOrder)
            .filterNot { canonicalCategoryId(it.item.browseId) in hiddenCategories }
}

private fun canonicalCategoryId(browseId: String?): String = when (browseId) {
    DOWNLOADED_PLAYLISTS_BROWSE_ID -> PLAYLISTS_BROWSE_ID
    DOWNLOADED_ARTISTS_BROWSE_ID -> ARTISTS_BROWSE_ID
    DOWNLOADED_ALBUMS_BROWSE_ID -> ALBUMS_BROWSE_ID
    else -> browseId.orEmpty()
}

private fun applyLibraryCategoryOrder(links: List<LibraryLink>, savedOrder: List<String>): List<LibraryLink> {
    if (savedOrder.isEmpty()) return links
    val positions = savedOrder.withIndex().associate { it.value to it.index }
    return links.withIndex()
        .sortedWith(compareBy({ positions[canonicalCategoryId(it.value.item.browseId)] ?: Int.MAX_VALUE }, { it.index }))
        .map { it.value }
}

const val DOWNLOADED_PLAYLISTS_BROWSE_ID = "downloaded:playlists"
const val DOWNLOADED_ARTISTS_BROWSE_ID = "downloaded:artists"
const val DOWNLOADED_ALBUMS_BROWSE_ID = "downloaded:albums"

/**
 * The phone's "On device" shelf: the playlists and albums downloaded whole.
 */
@Composable
fun libraryDeviceItems(downloadedReleases: List<SavedCollection>): List<ShelfItem> {
    val downloadedPlaylist = stringResource(R.string.downloaded_playlist)
    return downloadedReleases.map { release ->
        ShelfItem(
            title = com.music.ochord.ui.components.displayFavouriteSongsTitle(release.id, release.title),
            subtitle = release.subtitle.ifBlank { if (release.playlist) downloadedPlaylist else "" },
            thumbnailUrl = release.thumbnailUrl,
            videoId = null,
            browseId = Downloads.pageIdFor(release.id),
        )
    }
}

/** The glyph a device folder is drawn with. */
fun deviceFolderIcon(browseId: String): ImageVector? = when (browseId) {
    "local:downloads" -> Icons.Rounded.Download
    "local:all" -> Icons.Rounded.Folder
    com.music.ochord.data.webdav.WebDavConfig.BROWSE_ID -> Icons.Rounded.Cloud
    com.music.ochord.data.smb.SmbConfig.BROWSE_ID -> Icons.Rounded.Lan
    else -> null
}

/** The Library row that opens the connected Spotify account. */
const val SPOTIFY_BROWSE_ID = "app:spotify"

/** Opens subscribed & library artists in a full grid page. */
const val ARTISTS_BROWSE_ID = "app:artists"

/** Opens all playlists in a full grid page. */
const val PLAYLISTS_BROWSE_ID = "app:playlists"

/** Opens saved albums in a full grid page. */
const val ALBUMS_BROWSE_ID = "app:albums"

/** Reactive internet connectivity check backed by [ConnectivityManager.NetworkCallback]. */
@Composable
fun rememberIsOnline(): Boolean {
    val context = LocalContext.current.applicationContext
    val manager = remember(context) {
        context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
    }
    fun checkNow(): Boolean {
        val mgr = manager ?: return true
        val active = mgr.activeNetwork ?: return false
        val caps = mgr.getNetworkCapabilities(active) ?: return false
        return caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) &&
            caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
    }
    var online by remember(manager) { mutableStateOf(checkNow()) }
    DisposableEffect(manager) {
        if (manager == null) return@DisposableEffect onDispose {}
        val callback = object : ConnectivityManager.NetworkCallback() {
            override fun onAvailable(network: Network) {
                online = checkNow()
            }
            override fun onLost(network: Network) {
                online = checkNow()
            }
            override fun onCapabilitiesChanged(network: Network, caps: NetworkCapabilities) {
                online = caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) &&
                    caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
            }
        }
        val registered = runCatching { manager.registerDefaultNetworkCallback(callback) }.isSuccess
        online = checkNow()
        onDispose {
            if (registered) runCatching { manager.unregisterNetworkCallback(callback) }
        }
    }
    return online
}


/**
 * The phone's "Your Listening Experience" / Replay entry row, shown at the top
 * of History inside Library.
 */
@Composable
fun LibraryReplayEntry(
    cards: List<ReplayHeroCard>,
    loading: Boolean,
    holder: String,
    memberSince: String?,
    onOpenReplay: (ReplayStoryPage) -> Unit,
) {
    if (loading) {
        ReplayCardRowSkeleton()
    } else if (cards.isNotEmpty()) {
        ReplayCardRow(
            cards = cards,
            holder = holder,
            memberSince = memberSince,
            onCardClick = onOpenReplay,
            modifier = Modifier.padding(top = 4.dp, bottom = 10.dp),
            contentPadding = PaddingValues(horizontal = PAGE_GUTTER),
        )
    }
}
