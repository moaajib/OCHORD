package com.music.ochord.ui.components

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.music.ochord.data.importplaylist.PlaylistImportManager
import com.music.ochord.data.importplaylist.PlaylistImportState
import com.music.ochord.data.spotify.PlaylistSyncStatus
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.materials.ExperimentalHazeMaterialsApi

/**
 * Universal "Import Playlist" dialog supporting:
 * - **From Link**: Apple Music (`music.apple.com`), Spotify (`open.spotify.com/playlist`),
 *   and YouTube / YouTube Music (`playlist?list=...`).
 * - **From File**: `.csv`, `.txt`, and `.m3u` / `.m3u8` via SAF OpenDocument.
 *
 * Progress survives dialog dismissal via [PlaylistImportManager].
 */
@OptIn(ExperimentalHazeMaterialsApi::class)
@Composable
fun ImportPlaylistAlert(
    hazeState: HazeState,
    signedIn: Boolean = false,
    onRemoteSynced: ((remoteId: String, title: String, count: Int, thumb: String?) -> Unit)? = null,
    onOpenPlaylist: (browseId: String, title: String, count: Int) -> Unit,
    onOpenSpotifyLoginImport: () -> Unit,
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    val importState by PlaylistImportManager.state.collectAsStateWithLifecycle()

    var activeTab by remember { mutableIntStateOf(0) } // 0 = From Link, 1 = From File
    var link by remember { mutableStateOf("") }
    var customName by remember { mutableStateOf("") }

    val filePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
    ) { uri ->
        if (uri != null) {
            PlaylistImportManager.importFromFile(
                context = context,
                uri = uri,
                customName = customName.takeIf { it.isNotBlank() },
                signedIn = signedIn,
                onRemoteSynced = onRemoteSynced,
            )
        }
    }

    AlertScaffold(playlist = true, hazeState = hazeState, onDismiss = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 560.dp)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 18.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = "Import Playlist",
                style = MaterialTheme.typography.bodyLarge.copy(fontSize = 18.sp, fontWeight = FontWeight.W600),
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(10.dp))

            when (val s = importState) {
                is PlaylistImportState.Fetching -> {
                    Text(
                        text = s.message,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                    )
                    Spacer(Modifier.height(14.dp))
                    LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                    Spacer(Modifier.height(14.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OchordTextButton(onClick = { PlaylistImportManager.cancel() }) { Text("Cancel") }
                        OchordButton(onClick = onDismiss) { Text("Run in Background") }
                    }
                }

                is PlaylistImportState.Matching -> {
                    Text(
                        text = s.playlistTitle,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "Matching track ${s.completed} of ${s.total}… (${s.matchedCount} matched)",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.primary,
                        textAlign = TextAlign.Center,
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = s.currentTrack,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Spacer(Modifier.height(12.dp))
                    LinearProgressIndicator(
                        progress = { if (s.total > 0) s.completed.toFloat() / s.total else 0f },
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Spacer(Modifier.height(14.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OchordTextButton(onClick = { PlaylistImportManager.cancel() }) { Text("Cancel") }
                        OchordButton(onClick = onDismiss) { Text("Run in Background") }
                    }
                }

                is PlaylistImportState.Syncing -> {
                    Text(
                        text = s.playlistTitle,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = s.message,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.primary,
                        textAlign = TextAlign.Center,
                    )
                    Spacer(Modifier.height(12.dp))
                    LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                    Spacer(Modifier.height(14.dp))
                    OchordButton(onClick = onDismiss) { Text("Run in Background") }
                }

                is PlaylistImportState.Done -> {
                    Text(
                        text = "Imported ${s.matchedCount} of ${s.totalCount} tracks into \"${s.playlistTitle}\".",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        textAlign = TextAlign.Center,
                    )
                    Spacer(Modifier.height(6.dp))
                    val syncMessage = when (s.syncStatus) {
                        PlaylistSyncStatus.SYNCED -> "Synced to your YouTube Music account."
                        PlaylistSyncStatus.PARTIAL -> buildString {
                            append("Partially synced (${s.syncedCount} on YouTube Music")
                            if (s.localOnlyCount > 0) append(", ${s.localOnlyCount} not found on YT Music")
                            if (s.failedSyncCount > 0) append(", ${s.failedSyncCount} failed")
                            append(").")
                            if (!s.syncError.isNullOrBlank()) {
                                append(" ${s.syncError}.")
                            } else {
                                append(" Retry anytime from the playlist menu.")
                            }
                        }
                        PlaylistSyncStatus.FAILED -> "Couldn't sync to YouTube Music" +
                            (s.syncError?.let { ": $it" } ?: ".") +
                            " Saved safely on this device."
                        PlaylistSyncStatus.LOCAL_ONLY -> if (!s.signedIn) {
                            "Saved on this device. Sign in to YouTube Music to sync across devices."
                        } else {
                            "Saved on this device."
                        }
                    }
                    Text(
                        text = syncMessage,
                        style = MaterialTheme.typography.bodySmall,
                        color = when (s.syncStatus) {
                            PlaylistSyncStatus.SYNCED -> MaterialTheme.colorScheme.primary
                            PlaylistSyncStatus.FAILED -> MaterialTheme.colorScheme.error
                            else -> MaterialTheme.colorScheme.onSurfaceVariant
                        },
                        textAlign = TextAlign.Center,
                    )
                    if (s.failedTracks.isNotEmpty()) {
                        Spacer(Modifier.height(10.dp))
                        Text(
                            text = "${s.failedTracks.size} tracks couldn't be matched:",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.error,
                            modifier = Modifier.fillMaxWidth(),
                        )
                        Spacer(Modifier.height(6.dp))
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(max = 180.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(MaterialTheme.colorScheme.surfaceVariant)
                                .verticalScroll(rememberScrollState())
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            s.failedTracks.forEach { track ->
                                Text(
                                    text = if (track.artist.isBlank()) track.title else "${track.title} · ${track.artist}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                    }
                    Spacer(Modifier.height(14.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        if (signedIn && (s.syncStatus == PlaylistSyncStatus.FAILED || s.syncStatus == PlaylistSyncStatus.PARTIAL)) {
                            OchordTextButton(onClick = {
                                PlaylistImportManager.retrySyncCurrent(s.browseId, onRemoteSynced)
                            }) {
                                Text("Retry Sync")
                            }
                        } else {
                            OchordTextButton(onClick = {
                                PlaylistImportManager.resetIfFinished()
                                onDismiss()
                            }) {
                                Text("Close")
                            }
                        }
                        OchordButton(onClick = {
                            val id = if (s.syncStatus == PlaylistSyncStatus.SYNCED && !s.remotePlaylistId.isNullOrBlank()) {
                                "VL${s.remotePlaylistId.removePrefix("VL")}"
                            } else {
                                s.browseId
                            }
                            val t = s.playlistTitle
                            val c = s.matchedCount
                            PlaylistImportManager.resetIfFinished()
                            onDismiss()
                            onOpenPlaylist(id, t, c)
                        }) {
                            Text("Open Playlist")
                        }
                    }
                }

                is PlaylistImportState.Error -> {
                    Text(
                        text = s.message,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.error,
                        textAlign = TextAlign.Center,
                    )
                    Spacer(Modifier.height(14.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OchordTextButton(onClick = onDismiss) { Text("Close") }
                        OchordButton(onClick = { PlaylistImportManager.resetIfFinished() }) { Text("Try Again") }
                    }
                }

                PlaylistImportState.Idle -> {
                    // Clean two-tab selector: From Link / From File
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f))
                            .padding(3.dp),
                    ) {
                        listOf("From Link" to Icons.Rounded.Link, "From File" to Icons.Rounded.FolderOpen)
                            .forEachIndexed { index, (label, icon) ->
                                val selected = activeTab == index
                                Row(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(9.dp))
                                        .background(
                                            if (selected) MaterialTheme.colorScheme.surface
                                            else androidx.compose.ui.graphics.Color.Transparent,
                                        )
                                        .clickable { activeTab = index }
                                        .padding(vertical = 8.dp),
                                    horizontalArrangement = Arrangement.Center,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Icon(
                                        imageVector = icon,
                                        contentDescription = null,
                                        tint = if (selected) MaterialTheme.colorScheme.primary
                                        else MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(16.dp),
                                    )
                                    Spacer(Modifier.width(6.dp))
                                    Text(
                                        text = label,
                                        style = MaterialTheme.typography.labelLarge.copy(fontSize = 13.sp),
                                        color = if (selected) MaterialTheme.colorScheme.onSurface
                                        else MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                    }
                    Spacer(Modifier.height(12.dp))

                    PillTextField(
                        value = customName,
                        onValueChange = { customName = it },
                        placeholder = "Playlist name (optional)",
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                    )
                    Spacer(Modifier.height(10.dp))

                    if (activeTab == 0) {
                        Text(
                            text = "Paste a public Apple Music, Spotify, or YouTube Music playlist URL.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth(),
                        )
                        Spacer(Modifier.height(8.dp))
                        PillTextField(
                            value = link,
                            onValueChange = { link = it },
                            placeholder = "https://music.apple.com/… or spotify / youtube",
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri, imeAction = ImeAction.Done),
                            keyboardActions = KeyboardActions(
                                onDone = {
                                    if (link.isNotBlank()) {
                                        PlaylistImportManager.importFromUrl(
                                            context = context,
                                            url = link,
                                            customName = customName.takeIf { it.isNotBlank() },
                                            signedIn = signedIn,
                                            onRemoteSynced = onRemoteSynced,
                                        )
                                    }
                                },
                            ),
                        )
                        Spacer(Modifier.height(14.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.End),
                        ) {
                            OchordTextButton(onClick = onDismiss) { Text("Cancel") }
                            OchordButton(
                                enabled = link.isNotBlank(),
                                onClick = {
                                    PlaylistImportManager.importFromUrl(
                                        context = context,
                                        url = link,
                                        customName = customName.takeIf { it.isNotBlank() },
                                        signedIn = signedIn,
                                        onRemoteSynced = onRemoteSynced,
                                    )
                                },
                            ) {
                                Text("Import")
                            }
                        }
                    } else {
                        Text(
                            text = "Supports .csv (Exportify, TuneMyMusic, Soundiiz, Apple Music), .txt (Artist - Title), and .m3u / .m3u8 files.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth(),
                        )
                        Spacer(Modifier.height(12.dp))
                        OchordButton(
                            onClick = {
                                filePicker.launch(
                                    arrayOf(
                                        "text/csv",
                                        "text/comma-separated-values",
                                        "text/plain",
                                        "audio/x-mpegurl",
                                        "application/vnd.apple.mpegurl",
                                        "application/x-mpegurl",
                                        "*/*",
                                    ),
                                )
                            },
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Icon(Icons.Rounded.FolderOpen, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Choose Playlist File")
                        }
                        Spacer(Modifier.height(8.dp))
                        OchordTextButton(onClick = onDismiss) { Text("Cancel") }
                    }

                    Spacer(Modifier.height(4.dp))
                    OchordTextButton(
                        onClick = {
                            onDismiss()
                            onOpenSpotifyLoginImport()
                        },
                    ) {
                        Text("Use classic Spotify link importer", style = MaterialTheme.typography.labelMedium)
                    }
                }
            }
        }
    }
}
