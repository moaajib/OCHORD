package com.music.ochord.ui

import com.music.ochord.data.model.BrowseType
import com.music.ochord.data.spotify.SPOTIFY_PAGE_PREFIX

internal enum class ReleaseAction { ADD, DOWNLOAD, NONE }

internal data class ReleaseActions(
    val primary: ReleaseAction = ReleaseAction.NONE,
    val removeFromLibrary: Boolean = false,
    val download: Boolean = false,
)

/** Download availability is independent of library membership. */
internal fun releaseActions(
    type: BrowseType,
    id: String?,
    owned: Boolean = false,
    onShelf: Boolean = false,
    pageSaved: Boolean = false,
    latestSaved: Boolean? = null,
): ReleaseActions {
    if (id.isNullOrBlank() || type != BrowseType.ALBUM && type != BrowseType.PLAYLIST) {
        return ReleaseActions()
    }
    // The linked Spotify library uses its own IDs, never the YouTube library endpoint.
    if (id.startsWith(SPOTIFY_PAGE_PREFIX) && latestSaved == null) return ReleaseActions(ReleaseAction.DOWNLOAD, download = true)
    if (id.startsWith("local:")) {
        // Imported playlists contain online tracks. Other device collections are already local.
        return if (id.startsWith("local:playlist:sp_local_")) {
            ReleaseActions(ReleaseAction.DOWNLOAD, download = true)
        } else {
            ReleaseActions()
        }
    }
    // A confirmed removal overrides a stale shelf or a cached detail page.
    val saved = latestSaved ?: (onShelf || pageSaved)
    return ReleaseActions(
        primary = if (owned || saved) ReleaseAction.DOWNLOAD else ReleaseAction.ADD,
        removeFromLibrary = !owned && saved,
        download = true,
    )
}
