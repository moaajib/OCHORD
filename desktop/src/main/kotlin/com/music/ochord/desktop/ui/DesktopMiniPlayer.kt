package com.music.ochord.desktop.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Devices
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.OpenInFull
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.RepeatOne
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarBorder
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import com.music.ochord.desktop.audio.PlaybackSnapshot
import com.music.ochord.desktop.library.formatDurationMs
import com.music.ochord.desktop.theme.LocalDesktopAccent
import com.music.ochord.desktop.theme.adaptiveGlassFill
import com.music.ochord.ui.icons.OchordIcons
import com.music.ochord.ui.player.RepeatModes
import com.music.ochord.ui.player.ThinSlider

@Composable
fun DesktopMiniPlayer(
    snapshot: PlaybackSnapshot,
    liked: Boolean,
    artworkAccent: Color?,
    adaptiveGlassTint: Boolean,
    onToggleLike: () -> Unit,
    onPlayPause: () -> Unit,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    onToggleShuffle: () -> Unit,
    onCycleRepeat: () -> Unit,
    onSeekFraction: (Float) -> Unit,
    onVolumeChange: (Float) -> Unit,
    onToggleMute: () -> Unit,
    onOpenLyrics: () -> Unit,
    onOpenQueue: () -> Unit,
    onExpand: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val song = snapshot.currentSong
    val surface = adaptiveGlassFill(
        base = MaterialTheme.colorScheme.surface,
        artworkAccent = artworkAccent,
        enabled = adaptiveGlassTint,
        alpha = 0.84f,
    )
    val accent = LocalDesktopAccent.current
    val onSurface = MaterialTheme.colorScheme.onSurface
    val progress = if (snapshot.durationMs > 0L) {
        (snapshot.positionMs.toFloat() / snapshot.durationMs.toFloat()).coerceIn(0f, 1f)
    } else 0f

    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(74.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(surface)
            .border(0.75.dp, onSurface.copy(alpha = 0.11f), RoundedCornerShape(18.dp))
            .padding(horizontal = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        // Left: Cover + Title/Artist + white adaptive star (OCHORD v2.0 rule)
        Row(
            modifier = Modifier
                .weight(0.30f)
                .clip(RoundedCornerShape(10.dp))
                .clickable(enabled = song != null, onClick = onExpand)
                .padding(end = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(onSurface.copy(alpha = 0.08f)),
                contentAlignment = Alignment.Center,
            ) {
                if (song?.thumbnailUrl != null) {
                    AsyncImage(
                        model = song.thumbnailUrl,
                        contentDescription = song.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.size(48.dp),
                    )
                } else {
                    Icon(Icons.Rounded.MusicNote, contentDescription = null, tint = onSurface.copy(alpha = 0.55f))
                }
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    song?.title ?: "Not Playing",
                    style = MaterialTheme.typography.titleMedium,
                    fontSize = 14.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    snapshot.error ?: song?.artist ?: "Select a track to listen",
                    style = MaterialTheme.typography.bodySmall,
                    color = if (snapshot.error != null) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            if (song != null) {
                IconButton(onClick = onToggleLike, modifier = Modifier.size(34.dp)) {
                    Icon(
                        if (liked) Icons.Rounded.Star else Icons.Rounded.StarBorder,
                        contentDescription = if (liked) "Remove from Favourites" else "Add to Favourites",
                        tint = onSurface.copy(alpha = if (liked) 1f else 0.72f),
                        modifier = Modifier.size(19.dp),
                    )
                }
            }
        }

        // Center: Transport + fixed-height scrubber / quality badge slot (never shifts!)
        Column(
            modifier = Modifier.weight(0.42f).padding(horizontal = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                IconButton(onClick = onToggleShuffle, modifier = Modifier.size(30.dp)) {
                    Icon(
                        Icons.Rounded.Shuffle,
                        contentDescription = "Shuffle",
                        modifier = Modifier.size(16.dp),
                        tint = if (snapshot.shuffle) accent else onSurface.copy(alpha = 0.65f),
                    )
                }
                IconButton(onClick = onPrevious, modifier = Modifier.size(32.dp)) {
                    Icon(Icons.Rounded.SkipPrevious, contentDescription = "Previous", modifier = Modifier.size(21.dp))
                }
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(onSurface)
                        .clickable(onClick = onPlayPause),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        if (snapshot.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                        contentDescription = if (snapshot.isPlaying) "Pause" else "Play",
                        tint = MaterialTheme.colorScheme.background,
                        modifier = Modifier.size(22.dp),
                    )
                }
                IconButton(onClick = onNext, modifier = Modifier.size(32.dp)) {
                    Icon(Icons.Rounded.SkipNext, contentDescription = "Next", modifier = Modifier.size(21.dp))
                }
                IconButton(onClick = onCycleRepeat, modifier = Modifier.size(30.dp)) {
                    Icon(
                        if (snapshot.repeatMode == RepeatModes.ONE) Icons.Rounded.RepeatOne else Icons.Rounded.Repeat,
                        contentDescription = "Repeat",
                        modifier = Modifier.size(16.dp),
                        tint = if (snapshot.repeatMode != RepeatModes.OFF) accent else onSurface.copy(alpha = 0.65f),
                    )
                }
            }

            // Fixed 20dp row so quality badge presence never moves the scrubber
            Row(
                modifier = Modifier.fillMaxWidth().height(20.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    formatDurationMs(snapshot.positionMs),
                    style = MaterialTheme.typography.labelSmall,
                    fontSize = 10.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.width(34.dp),
                )
                ThinSlider(
                    value = progress,
                    onValueChange = onSeekFraction,
                    modifier = Modifier.weight(1f),
                )
                Text(
                    formatDurationMs(snapshot.durationMs),
                    style = MaterialTheme.typography.labelSmall,
                    fontSize = 10.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.width(34.dp),
                )
            }
        }

        // Right: Lyrics, Queue, Volume, Expand
        Row(
            modifier = Modifier.weight(0.28f),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.End,
        ) {
            IconButton(onClick = onOpenLyrics, modifier = Modifier.size(32.dp)) {
                Icon(OchordIcons.LyricsQuote, contentDescription = "Lyrics", modifier = Modifier.size(17.dp), tint = onSurface.copy(alpha = 0.80f))
            }
            IconButton(onClick = onOpenQueue, modifier = Modifier.size(32.dp)) {
                Icon(OchordIcons.Queue, contentDescription = "Queue", modifier = Modifier.size(17.dp), tint = onSurface.copy(alpha = 0.80f))
            }
            IconButton(onClick = onToggleMute, modifier = Modifier.size(30.dp)) {
                Icon(
                    if (snapshot.muted || snapshot.volume == 0f) Icons.AutoMirrored.Rounded.VolumeOff else Icons.AutoMirrored.Rounded.VolumeUp,
                    contentDescription = "Mute",
                    modifier = Modifier.size(17.dp),
                    tint = onSurface.copy(alpha = 0.80f),
                )
            }
            ThinSlider(
                value = if (snapshot.muted) 0f else snapshot.volume,
                onValueChange = onVolumeChange,
                modifier = Modifier.width(76.dp),
            )
            Spacer(Modifier.width(4.dp))
            IconButton(onClick = onExpand, modifier = Modifier.size(32.dp)) {
                Icon(Icons.Rounded.OpenInFull, contentDescription = "Expand Player", modifier = Modifier.size(16.dp), tint = onSurface.copy(alpha = 0.88f))
            }
        }
    }
}
