package com.music.ochord.desktop.ui

import androidx.compose.runtime.Composable
import com.music.ochord.data.canvas.CanvasArtwork
import com.music.ochord.data.settings.LibrarySort
import com.music.ochord.desktop.canvas.DesktopCanvasService
import com.music.ochord.desktop.settings.DesktopSettingsStore
import com.music.ochord.ui.AppUiHost
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class DesktopAppUiHost(
    settings: DesktopSettingsStore,
    private val canvasService: DesktopCanvasService,
) : AppUiHost {
    override val swipeToPlayNext: StateFlow<Boolean> = MutableStateFlow(false)
    override val pinnedPlaylists: StateFlow<List<String>> = settings.pinnedPlaylists
    override val librarySort: StateFlow<LibrarySort> = settings.librarySort

    @Composable
    override fun downloadedIds(): Set<String> = emptySet()

    override suspend fun releaseMotion(album: String, artist: String): CanvasArtwork? = null
    override suspend fun artistMotion(browseId: String, artistName: String): CanvasArtwork? = null
}
