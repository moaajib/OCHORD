package com.music.ochord.ui.components

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.gestures.scrollBy
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.Surface
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DragHandle
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.launch
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import coil3.compose.AsyncImage
import com.music.ochord.data.model.PlaylistPrivacy
import com.music.ochord.data.model.ROW_ART_PX
import com.music.ochord.data.model.Song
import com.music.ochord.data.model.artworkAt

/** Initial state passed into [EditPlaylistSheet]. */
data class EditPlaylistTarget(
    val browseId: String,
    val title: String,
    val description: String = "",
    val privacy: PlaylistPrivacy = PlaylistPrivacy.PRIVATE,
    val thumbnailUrl: String? = null,
    val songs: List<Song> = emptyList(),
    val supportsPrivacyAndDescription: Boolean = true,
    val supportsTrackManagement: Boolean = true,
)

/** Edits confirmed by the user when tapping ✓ Done in [EditPlaylistSheet]. */
data class EditPlaylistChanges(
    val title: String,
    val description: String,
    val privacy: PlaylistPrivacy,
    val pickedCoverUri: Uri?,
    val presetCoverUrl: String?,
    val removedSongs: List<Song>,
    val reorderedSongs: List<Song>,
    val orderChanged: Boolean,
)

/**
 * Apple Music-style Edit Playlist modal sheet:
 * - Top bar: `×` cancel (left), accent `✓` done (right)
 * - Cover art carousel with camera/gallery picker + current & preset tiles + dots
 * - Centered bold title field
 * - Optional description field
 * - "Show on Profile and in Search" privacy toggle (Public / Private)
 * - Add Songs shortcut row
 * - Track list with square remove checkboxes on the left, uniform 1:1 art, and drag handles on the right
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditPlaylistSheet(
    target: EditPlaylistTarget,
    liveSongs: List<Song>,
    saving: Boolean,
    onAddSongs: () -> Unit,
    onSave: (EditPlaylistChanges) -> Unit,
    onDismiss: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var title by remember(target.browseId) { mutableStateOf(target.title) }
    var description by remember(target.browseId) { mutableStateOf(target.description) }
    var isPublic by remember(target.browseId) { mutableStateOf(target.privacy == PlaylistPrivacy.PUBLIC) }
    var pickedCoverUri by remember(target.browseId) { mutableStateOf<Uri?>(null) }
    var selectedPresetUrl by remember(target.browseId) { mutableStateOf<String?>(null) }
    val order = remember(target.browseId) {
        mutableStateListOf<Song>().apply { addAll(liveSongs.ifEmpty { target.songs }) }
    }
    val initialKeys = remember(target.browseId) {
        (liveSongs.ifEmpty { target.songs }).map { it.rowKey() }
    }
    // Keep newly added songs (from Add Songs modal shortcut) synced into the editor.
    LaunchedEffect(liveSongs) {
        val currentKeys = order.mapTo(HashSet()) { it.rowKey() }
        liveSongs.forEach { song ->
            if (song.rowKey() !in currentKeys) {
                order.add(song)
            }
        }
    }
    var markedForRemoval by remember(target.browseId) { mutableStateOf(setOf<String>()) }

    val coverPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri ->
        if (uri != null) {
            pickedCoverUri = uri
            selectedPresetUrl = null
        }
    }

    // Build preset artwork options from the playlist's current cover and unique track covers.
    val trackArt = remember(order.toList(), markedForRemoval) {
        order.asSequence().filterNot { it.rowKey() in markedForRemoval }
            .mapNotNull { it.thumbnailUrl?.takeIf(String::isNotBlank) }.distinct().take(6).toList()
    }
    val presetCovers = (listOfNotNull(target.thumbnailUrl?.takeIf(String::isNotBlank)) + trackArt).distinct()
    val coversState = rememberLazyListState()
    val scope = rememberCoroutineScope()

    val listState = rememberLazyListState()
    var heldKey by remember { mutableStateOf<String?>(null) }
    var dragOffset by remember { mutableFloatStateOf(0f) }
    var autoScroll by remember { mutableFloatStateOf(0f) }
    val density = LocalDensity.current
    val edgeZone = with(density) { 64.dp.toPx() }
    val edgeSpeed = with(density) { 900.dp.toPx() }
    val headerItemCount = 2 // cover+fields+privacy+addSongs + section divider

    fun settle() {
        val key = heldKey ?: return
        val items = listState.layoutInfo.visibleItemsInfo
        val dragged = items.firstOrNull { it.key == key } ?: return
        val top = dragged.offset + dragOffset
        val center = top + dragged.size / 2f
        val hit = items.firstOrNull { info ->
            info.key != key &&
                info.index >= headerItemCount &&
                info.index < headerItemCount + order.size &&
                center >= info.offset && center <= info.offset + info.size
        }
        if (hit != null) {
            val from = dragged.index - headerItemCount
            val to = hit.index - headerItemCount
            if (from in order.indices && to in order.indices) {
                val first = listState.firstVisibleItemIndex
                val firstOffset = listState.firstVisibleItemScrollOffset
                order.add(to, order.removeAt(from))
                if (dragged.index == first || hit.index == first) {
                    listState.requestScrollToItem(first, firstOffset)
                }
                dragOffset -= (hit.offset - dragged.offset).toFloat()
            }
        }
        val viewport = listState.layoutInfo
        autoScroll = when {
            top < viewport.viewportStartOffset + edgeZone && listState.canScrollBackward -> -edgeSpeed
            top + dragged.size > viewport.viewportEndOffset - edgeZone && listState.canScrollForward -> edgeSpeed
            else -> 0f
        }
    }

    fun endDrag() {
        heldKey = null
        dragOffset = 0f
        autoScroll = 0f
    }

    LaunchedEffect(autoScroll != 0f) {
        if (autoScroll == 0f) return@LaunchedEffect
        var prev = withFrameNanos { it }
        while (heldKey != null && autoScroll != 0f) {
            val now = withFrameNanos { it }
            val dt = ((now - prev) / 1_000_000_000f).coerceAtMost(1f / 30f)
            prev = now
            val scrolled = listState.scrollBy(autoScroll * dt)
            if (scrolled == 0f) break
            dragOffset += scrolled
            settle()
        }
    }

    val accent = MaterialTheme.colorScheme.primary
    val canSave = title.trim().isNotBlank() && !saving

    ModalBottomSheet(
        onDismissRequest = { if (!saving) onDismiss() },
        sheetState = sheetState,
        dragHandle = null,
        containerColor = Color.Transparent,
        contentWindowInsets = { WindowInsets(0) },
    ) {
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .padding(top = 24.dp),
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
            color = MaterialTheme.colorScheme.background,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize(),
            ) {
            // Top bar: Cancel × left, Done ✓ right (Apple Music layout)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(onClick = onDismiss, enabled = !saving) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Cancel",
                        tint = MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier.size(38.dp).ochordButtonFace(MaterialTheme.colorScheme.surfaceVariant, accent).padding(7.dp),
                    )
                }
                Text(
                    text = "Edit Playlist",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onBackground,
                )
                IconButton(
                    enabled = canSave,
                    onClick = {
                        val kept = order.filterNot { it.rowKey() in markedForRemoval }
                        val removed = order.filter { it.rowKey() in markedForRemoval }
                        val keptKeys = kept.map { it.rowKey() }
                        val initialKept = initialKeys.filter { k -> keptKeys.contains(k) }
                        onSave(
                            EditPlaylistChanges(
                                title = title.trim(),
                                description = description.trim(),
                                privacy = if (isPublic) PlaylistPrivacy.PUBLIC else PlaylistPrivacy.PRIVATE,
                                pickedCoverUri = pickedCoverUri,
                                presetCoverUrl = selectedPresetUrl,
                                removedSongs = removed,
                                reorderedSongs = kept,
                                orderChanged = keptKeys != initialKept,
                            ),
                        )
                    },
                ) {
                    if (saving) {
                        CircularProgressIndicator(
                            strokeWidth = 2.dp,
                            color = accent,
                            modifier = Modifier.size(20.dp),
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Rounded.Check,
                            contentDescription = "Done",
                            tint = if (canSave) accent else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f),
                            modifier = Modifier.size(38.dp).ochordButtonFace(MaterialTheme.colorScheme.surfaceVariant, accent).padding(7.dp),
                        )
                    }
                }
            }

            LazyColumn(
                state = listState,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentPadding = PaddingValues(bottom = 28.dp),
            ) {
                item(key = "edit-header") {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Spacer(Modifier.height(6.dp))
                        // Cover art picker carousel (camera tile + current/preset covers)
                        LazyRow(
                            state = coversState,
                            modifier = if (presetCovers.isEmpty()) Modifier else Modifier.fillMaxWidth(),
                            contentPadding = PaddingValues(horizontal = if (presetCovers.isEmpty()) 0.dp else 72.dp),
                            horizontalArrangement = Arrangement.spacedBy(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            item(key = "cover-camera") {
                                val previewModel: Any? = pickedCoverUri ?: selectedPresetUrl ?: target.thumbnailUrl
                                Box(
                                    modifier = Modifier
                                        .size(188.dp)
                                        .clip(RoundedCornerShape(16.dp))
                                        .background(MaterialTheme.colorScheme.surfaceVariant)
                                        .clickable(enabled = !saving) {
                                            coverPicker.launch(
                                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly),
                                            )
                                        },
                                    contentAlignment = Alignment.Center,
                                ) {
                                    if (previewModel != null) {
                                        AsyncImage(
                                            model = previewModel,
                                            contentDescription = "Playlist cover",
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier.fillMaxSize(),
                                        )
                                        Box(
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .background(Color.Black.copy(alpha = 0.22f)),
                                        )
                                    }
                                    Box(
                                        modifier = Modifier
                                            .size(58.dp)
                                            .clip(CircleShape)
                                            .background(Color.Black.copy(alpha = 0.85f)),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.CameraAlt,
                                            contentDescription = "Change cover",
                                            tint = Color.White,
                                            modifier = Modifier.size(28.dp),
                                        )
                                    }
                                }
                            }
                            itemsIndexed(presetCovers, key = { idx, url -> "preset-$idx-$url" }) { _, url ->
                                val selected = pickedCoverUri == null && selectedPresetUrl == url
                                Box(
                                    modifier = Modifier
                                        .size(188.dp)
                                        .clip(RoundedCornerShape(16.dp))
                                        .border(
                                            width = if (selected) 3.dp else 0.dp,
                                            color = if (selected) accent else Color.Transparent,
                                            shape = RoundedCornerShape(16.dp),
                                        )
                                        .clickable(enabled = !saving) {
                                            selectedPresetUrl = url
                                            pickedCoverUri = null
                                        },
                                ) {
                                    AsyncImage(
                                        model = url,
                                        contentDescription = "Preset cover",
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize(),
                                    )
                                }
                            }
                        }
                        Spacer(Modifier.height(22.dp))
                        // Centered bold Playlist Title input
                        BasicTextField(
                            value = title,
                            onValueChange = { title = it },
                            enabled = !saving,
                            singleLine = true,
                            textStyle = MaterialTheme.typography.headlineSmall.copy(
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onBackground,
                                textAlign = TextAlign.Center,
                            ),
                            cursorBrush = SolidColor(accent),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 24.dp),
                            decorationBox = { inner ->
                                Box(contentAlignment = Alignment.Center) {
                                    if (title.isEmpty()) {
                                        Text(
                                            text = "Playlist Name",
                                            style = MaterialTheme.typography.headlineSmall.copy(
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                                            ),
                                        )
                                    }
                                    inner()
                                }
                            },
                        )

                        Spacer(Modifier.height(16.dp))
                        HorizontalDivider(
                            modifier = Modifier.padding(horizontal = 20.dp),
                            thickness = 0.5.dp,
                            color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f),
                        )

                        // Optional Description field
                        if (target.supportsPrivacyAndDescription) {
                            BasicTextField(
                                value = description,
                                onValueChange = { description = it },
                                enabled = !saving,
                                maxLines = 3,
                                textStyle = MaterialTheme.typography.bodyLarge.copy(
                                    color = MaterialTheme.colorScheme.onBackground,
                                ),
                                cursorBrush = SolidColor(accent),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 20.dp, vertical = 14.dp),
                                decorationBox = { inner ->
                                    Box {
                                        if (description.isEmpty()) {
                                            Text(
                                                text = "Add description",
                                                style = MaterialTheme.typography.bodyLarge,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                                            )
                                        }
                                        inner()
                                    }
                                },
                            )
                            HorizontalDivider(
                                modifier = Modifier.padding(horizontal = 20.dp),
                                thickness = 0.5.dp,
                                color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f),
                            )

                            // Privacy toggle row ("Show on Profile and in Search")
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable(enabled = !saving) { isPublic = !isPublic }
                                    .padding(horizontal = 20.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Text(
                                    text = "Show on Profile and in Search",
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.weight(1f),
                                )
                                Switch(
                                    checked = isPublic,
                                    onCheckedChange = { isPublic = it },
                                    enabled = !saving,
                                    colors = SwitchDefaults.colors(
                                        checkedThumbColor = Color.White,
                                        checkedTrackColor = accent,
                                    ),
                                )
                            }
                            HorizontalDivider(
                                modifier = Modifier.padding(horizontal = 20.dp),
                                thickness = 0.5.dp,
                                color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f),
                            )
                        }
                    }
                }

                // Add Songs shortcut row + removal hint
                item(key = "edit-add-songs") {
                    Column(Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable(enabled = !saving, onClick = onAddSongs)
                                .padding(horizontal = 20.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(46.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(MaterialTheme.colorScheme.onBackground.copy(alpha = 0.08f)),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Add,
                                    contentDescription = "Add Songs",
                                    tint = MaterialTheme.colorScheme.onBackground,
                                    modifier = Modifier.size(22.dp),
                                )
                            }
                            Spacer(Modifier.width(14.dp))
                            Text(
                                text = "Add Songs",
                                style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
                                color = MaterialTheme.colorScheme.onBackground,
                                modifier = Modifier.weight(1f),
                            )
                            if (markedForRemoval.isNotEmpty()) {
                                Text(
                                    text = "${markedForRemoval.size} to remove",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.error,
                                )
                            }
                        }
                        if (target.supportsTrackManagement && order.isNotEmpty()) {
                            HorizontalDivider(
                                modifier = Modifier.padding(horizontal = 20.dp),
                                thickness = 0.5.dp,
                                color = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f),
                            )
                        }
                    }
                }

                if (target.supportsTrackManagement) {
                    itemsIndexed(order, key = { _, song -> song.rowKey() }) { _, song ->
                        val key = song.rowKey()
                        val dragging = heldKey == key
                        val marked = key in markedForRemoval
                        EditTrackRow(
                            song = song,
                            markedForRemoval = marked,
                            lifted = dragging,
                            enabled = !saving,
                            onToggleRemove = {
                                markedForRemoval = if (marked) markedForRemoval - key else markedForRemoval + key
                            },
                            onDragStart = {
                                heldKey = key
                                dragOffset = 0f
                            },
                            onDrag = { dy ->
                                dragOffset += dy
                                settle()
                            },
                            onDragEnd = ::endDrag,
                            modifier = Modifier
                                .zIndex(if (dragging) 1f else 0f)
                                .graphicsLayer { translationY = if (dragging) dragOffset else 0f }
                                .then(if (dragging) Modifier else Modifier.animateItem(fadeInSpec = null, fadeOutSpec = null)),
                        )
                    }
                }
            }
        }
        }
    }
}

private fun Song.rowKey(): String = setVideoId ?: videoId

@Composable
private fun EditTrackRow(
    song: Song,
    markedForRemoval: Boolean,
    lifted: Boolean,
    enabled: Boolean,
    onToggleRemove: () -> Unit,
    onDragStart: () -> Unit,
    onDrag: (Float) -> Unit,
    onDragEnd: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val bg = if (lifted) MaterialTheme.colorScheme.surfaceVariant else Color.Transparent
    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(bg)
            .alpha(if (markedForRemoval) 0.45f else 1f)
            .pointerInput(enabled) {
                if (!enabled) return@pointerInput
                detectDragGesturesAfterLongPress(
                    onDragStart = { onDragStart() },
                    onDragEnd = onDragEnd,
                    onDragCancel = onDragEnd,
                    onDrag = { change, amount ->
                        change.consume()
                        onDrag(amount.y)
                    },
                )
            }
            .padding(start = 18.dp, end = 8.dp, top = 7.dp, bottom = 7.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        // Rounded-square remove checkbox on far left (matching Apple Music Edit Playlist)
        Box(
            modifier = Modifier
                .size(22.dp)
                .clip(RoundedCornerShape(5.dp))
                .background(if (markedForRemoval) MaterialTheme.colorScheme.error else Color.Transparent)
                .border(
                    width = 1.6.dp,
                    color = if (markedForRemoval) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onBackground.copy(alpha = 0.72f),
                    shape = RoundedCornerShape(5.dp),
                )
                .clickable(enabled = enabled, onClick = onToggleRemove),
            contentAlignment = Alignment.Center,
        ) {
            if (markedForRemoval) {
                Icon(
                    imageVector = Icons.Rounded.Remove,
                    contentDescription = "Keep song",
                    tint = Color.White,
                    modifier = Modifier.size(15.dp),
                )
            }
        }
        Spacer(Modifier.width(14.dp))
        // Strict 1:1 square artwork, center-cropped
        AsyncImage(
            model = song.artworkAt(ROW_ART_PX),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(46.dp)
                .clip(RoundedCornerShape(7.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant),
        )
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(
                text = song.title,
                style = MaterialTheme.typography.bodyLarge.copy(
                    fontWeight = FontWeight.Medium,
                    textDecoration = if (markedForRemoval) TextDecoration.LineThrough else TextDecoration.None,
                ),
                color = MaterialTheme.colorScheme.onBackground,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = song.artist,
                style = MaterialTheme.typography.bodyMedium.copy(fontSize = 13.sp),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Icon(
            imageVector = Icons.Rounded.DragHandle,
            contentDescription = "Drag to reorder",
            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
            modifier = Modifier
                .size(44.dp)
                .padding(10.dp)
                .pointerInput(enabled) {
                    if (!enabled) return@pointerInput
                    detectDragGestures(
                        onDragStart = { onDragStart() },
                        onDragEnd = onDragEnd,
                        onDragCancel = onDragEnd,
                        onDrag = { change, amount ->
                            change.consume()
                            onDrag(amount.y)
                        },
                    )
                },
        )
    }
}
