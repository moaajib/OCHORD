package com.music.ochord.ui.components

import com.music.ochord.R

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.drag
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.RepeatOne
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.ui.semantics.Role
import com.music.ochord.ui.icons.OchordIcons
import com.music.ochord.ui.player.RepeatModes
import com.music.ochord.ui.theme.LocalAccentColor
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.input.pointer.PointerInputChange
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.ui.input.pointer.util.VelocityTracker
import androidx.compose.ui.input.pointer.util.addPointerInputChange
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.draw.drawWithContent
import com.music.ochord.ui.player.miniControlsAlpha
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import com.music.ochord.data.model.ROW_ART_PX
import com.music.ochord.data.model.Song
import com.music.ochord.data.model.artworkAt
import com.music.ochord.data.settings.AppSettings
import com.music.ochord.data.settings.MiniPlayerArtStyle
import com.music.ochord.ui.components.thumbnailBorder
import com.music.ochord.ui.haptics.Haptic
import com.music.ochord.ui.haptics.rememberHaptics
import com.music.ochord.playback.MusicOnlyPlayback
import com.music.ochord.ui.player.PlayerDock
import com.music.ochord.ui.player.PlayerSkipGlyph
import com.music.ochord.ui.player.PlayerSkipMotion
import com.music.ochord.ui.player.rememberPlayerSkipMotion
import com.music.ochord.ui.player.PlayerPlayPauseGlyph
import com.music.ochord.ui.player.rememberPlayerPlayPauseMotion
import androidx.compose.ui.layout.ContentScale
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.graphics.drawscope.translate
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.materials.ExperimentalHazeMaterialsApi
import dev.chrisbanes.haze.materials.HazeMaterials
import kotlin.math.abs

/**
 * The transport buttons' touch target. Material's default 48dp is what a bar
 * this slim is really made of, so it sets the height on its own.
 */
private val GLYPH_SLOT = 42.dp

/** Larger, bolder play/pause glyph inside [GLYPH_SLOT] matching Apple Music's mini-player. */
private val GLYPH_SIZE = 35.dp

/** The spinner that stands in for the play glyph, kept in proportion to it. */
private val SPINNER_SIZE = 22.dp

/**
 * The gap between the two transport controls.
 *
 * Material asks for at least 8dp between adjacent touch targets, and these had
 * none: two [GLYPH_SLOT] boxes sharing an edge, so the boundary between "pause"
 * and "skip" was a line with nothing either side of it. What space there looked
 * to be was only the margin each glyph keeps inside its own slot, and a thumb
 * lands on a target's edge far more often than it lands on a glyph's.
 *
 * Taken from the title's width rather than the bar's height, so nothing above
 * or below it moves.
 */
private val TRANSPORT_GAP = 8.dp

/**
 * Vertical padding, which with the 40dp artwork sets the bar's height at 56dp
 * and so its pill radius at 28.
 */
private val ROW_PADDING_VERTICAL = 8.dp

/**
 * Horizontal padding, deliberately larger than the vertical.
 *
 * A pill's ends are semicircles, so the edge nearest the artwork is not the
 * one beside it but the one curving away above and below it. At the artwork's
 * top corner that edge has already come 8.4dp in from the left — level with
 * where square corners would have put the whole side. Padding the ends by the
 * vertical figure would leave the artwork touching the curve; 12 clears it
 * with room, and reads as centred rather than jammed into the round.
 */
private val ROW_PADDING_HORIZONTAL = 12.dp

/**
 * The artwork's corner, on the 8dp every other thumbnail in the app carries.
 *
 * It used to be 7, picked so the bar's corner could sit concentric with it.
 * A pill has no corner to be concentric with — its radius is whatever half the
 * height happens to be — so that constraint is gone and the artwork can go
 * back to matching [SongRow].
 */
private val ART_CORNER = 8.dp

/** Distance that makes a horizontal drag an intentional track change. */
private val TRACK_SWIPE_THRESHOLD = 72.dp

/**
 * How much further a drag may go sideways than up and still be a pull. A
 * thumb swiping up from the bottom of the screen travels on an arc, and judged
 * level, 1:1, a good share of real pulls came out sideways — too short to skip
 * a track, so they did nothing at all. Steeper than about 34 degrees above
 * level is a pull.
 */
private const val PULL_BIAS = 1.5f

/**
 * Pulling the mini player up into the full player, the way the full player is
 * pulled back down into it: the player follows the finger the whole way, and
 * on release carries on to whichever end the gesture meant — open for a flick
 * upwards or for most of the way up, closed for anything less.
 *
 * Implemented by the host, which owns the player's sheet.
 */
interface MiniPlayerPull {
    /** The finger moved this far, in pixels — negative is upwards. */
    fun drag(delta: Float)

    /** The finger lifted, moving this fast in pixels a second. */
    fun release(velocity: Float)
}

/**
 * Both of the bar's drags, for both mini-player materials: sideways through
 * the queue — a left swipe advances, a right one goes back, matching the full
 * player's artwork — and up into the player through [pull].
 *
 * One detector rather than one per axis, so a gesture is decided once, by the
 * way it is heading as it passes the touch slop. Two detectors raced each
 * other to their own axis's slop, and the sideways one was asked first — see
 * [PULL_BIAS] for what that did to pulls. The tap to expand is left to the
 * clickable, and is cancelled by this consuming the drag, as it was before.
 *
 * Track swipes wait until the finger lifts, so one long gesture never skips
 * more than one item.
 */
@Composable
internal fun Modifier.miniPlayerGestures(
    pull: MiniPlayerPull?,
    onNext: () -> Unit,
    onPrevious: () -> Unit,
    /** Listening in a party whose host holds the controls. Swipes say so instead of skipping. */
    locked: Boolean = false,
    onBlocked: () -> Unit = {},
): Modifier {
    // Playback state updates can recompose the bar while a finger is down.
    // Keep the gesture coroutine alive through those updates while still
    // dispatching to the latest controller callbacks when the drag finishes.
    val currentPull by rememberUpdatedState(pull)
    val currentOnNext by rememberUpdatedState(onNext)
    val currentOnPrevious by rememberUpdatedState(onPrevious)
    val currentLocked by rememberUpdatedState(locked)
    val currentOnBlocked by rememberUpdatedState(onBlocked)
    val swipeToChangeTrack by AppSettings.swipeToChangeTrack.collectAsStateWithLifecycle()
    val currentSwipeEnabled by rememberUpdatedState(swipeToChangeTrack)
    return pointerInput(Unit) {
        val trackThreshold = TRACK_SWIPE_THRESHOLD.toPx()
        val maxVelocity = viewConfiguration.maximumFlingVelocity
        awaitEachGesture {
            val down = awaitFirstDown(requireUnconsumed = false)
            val pointer = down.id
            // Up to the slop: which way this is heading, or nothing at all.
            var start: PointerInputChange? = null
            var vertical = false
            var horizontal = false
            while (start == null) {
                val change = awaitPointerEvent().changes.firstOrNull { it.id == pointer }
                    ?: return@awaitEachGesture
                // Lifted inside the slop is a tap, and the tap is the clickable's.
                if (!change.pressed || change.isConsumed) return@awaitEachGesture
                val moved = change.position - down.position
                if (moved.getDistance() < viewConfiguration.touchSlop) continue
                vertical = moved.y < 0f && abs(moved.x) < -moved.y * PULL_BIAS
                horizontal = currentSwipeEnabled && abs(moved.x) > abs(moved.y) * 1.15f
                if (!vertical && !horizontal) return@awaitEachGesture
                if (vertical && currentPull == null) return@awaitEachGesture
                change.consume()
                start = change
            }
            val slopped = start ?: return@awaitEachGesture

            if (horizontal) {
                var totalX = slopped.position.x - down.position.x
                val finished = drag(pointer) { change ->
                    totalX += change.positionChange().x
                    change.consume()
                }
                if (finished && abs(totalX) >= trackThreshold) {
                    if (currentLocked) {
                        currentOnBlocked()
                    } else if (totalX < 0f) {
                        currentOnNext()
                    } else {
                        currentOnPrevious()
                    }
                }
                return@awaitEachGesture
            }

            val target = currentPull ?: return@awaitEachGesture
            val tracker = VelocityTracker()
            tracker.addPointerInputChange(down)
            tracker.addPointerInputChange(slopped)
            target.drag(slopped.position.y - down.position.y)
            var velocity = 0f
            try {
                val finished = drag(pointer) { change ->
                    val delta = change.positionChange().y
                    change.consume()
                    tracker.addPointerInputChange(change)
                    target.drag(delta)
                }
                if (finished) velocity = tracker.calculateVelocity().y.coerceIn(-maxVelocity, maxVelocity)
            } finally {
                // An inline bar can leave composition during a pull.
                target.release(velocity)
            }
        }
    }
}

// A draw translation keeps the two bars moving in opposite directions without
// changing localToRoot() for the thumbnail or feeding motion into the next frame.
internal fun Modifier.revealMiniBar(reveal: () -> Float): Modifier =
    drawWithContent {
        val fraction = reveal()
        if (fraction > 0f) {
            translate(top = com.music.ochord.ui.player.miniBarOffset(fraction, size.height)) {
                this@drawWithContent.drawContent()
            }
        }
    }.graphicsLayer { alpha = reveal() }

@Composable
internal fun Modifier.playerDockPill(dock: PlayerDock?): Modifier {
    if (dock == null) return this
    val placed = remember { arrayOfNulls<LayoutCoordinates>(1) }
    DisposableEffect(dock) { onDispose { placed[0]?.let(dock::releasePill) } }
    return onGloballyPositioned {
        placed[0] = it
        dock.reportPill(it)
    }
}

// Keep the last miniature available as a texture until the full resolution image is ready.
// Only one layer paints the artwork in any frame, including the two endpoint frames.
@Composable
internal fun Modifier.playerDockArt(dock: PlayerDock?, corner: Dp, mask: Modifier): Modifier {
    if (dock == null) return then(mask)
    val placed = remember { arrayOfNulls<LayoutCoordinates>(1) }
    val preview = rememberGraphicsLayer()
    val radiusPx = with(androidx.compose.ui.platform.LocalDensity.current) { corner.toPx() }
    DisposableEffect(dock) { onDispose { placed[0]?.let(dock::releaseMiniArt) } }
    return onGloballyPositioned {
        placed[0] = it
        dock.reportMiniArt(it, radiusPx, preview)
    }.drawWithContent {
        if (!dock.coversMiniArt) {
            val shift = dock.thumbnailShift
            translate(shift.x, shift.y) { this@drawWithContent.drawContent() }
        }
    }.then(mask).drawWithContent {
        // Capture the original square, without a circular mask or rim baked
        // into it. The player applies the interpolated corner exactly once.
        preview.record { this@drawWithContent.drawContent() }
        drawLayer(preview)
    }
}

/** The mini player's cover for a music video: 16:9 at the cover's 40dp height. */
private val VIDEO_ART_WIDTH = 71.dp

/**
 * Extra callbacks and states used by the Apple Music–style 3-zone Tablet Mode
 * Mini-Player in both [MiniPlayer] (Liquid Glass OFF) and [GlassNavBar] (ON).
 */
data class TabletMiniPlayerState(
    val shuffleEnabled: Boolean = false,
    val repeatMode: Int = RepeatModes.OFF,
    val autoplayEnabled: Boolean = false,
    val onToggleShuffle: () -> Unit = {},
    val onCycleRepeat: () -> Unit = {},
    val onToggleAutoplay: () -> Unit = {},
    val onOpenLyrics: () -> Unit = {},
    val onOpenMenu: () -> Unit = {},
)

/** Frosted mini player that rides just above the floating tab bar (or alone at bottom in Top Nav Tablet Mode). */
@OptIn(ExperimentalHazeMaterialsApi::class)
@Composable
fun MiniPlayer(
    position: com.music.ochord.playback.PlaybackPosition? = null,
    durationMs: Long = 0L,
    song: Song,
    isPlaying: Boolean,
    isLoading: Boolean,
    hazeState: HazeState,
    onPlayPause: () -> Unit,
    onNext: () -> Unit,
    onPrevious: () -> Unit,
    onExpand: () -> Unit,
    /** @see com.music.ochord.data.listentogether.ListenTogether.State.controlsLocked */
    controlsLocked: Boolean = false,
    onBlockedControl: () -> Unit = {},
    /** Where the player's artwork lands when it closes into this bar. */
    dock: PlayerDock? = null,
    /** Dragging the bar up into the player. */
    pull: MiniPlayerPull? = null,
    /** False while the expanded player covers this bar. */
    animationsActive: Boolean = true,
    /** Tablet Mode extra controls (Shuffle/Repeat/Menu/Lyrics/Autoplay). */
    tabletState: TabletMiniPlayerState? = null,
    modifier: Modifier = Modifier,
    autoMixArtwork: (@Composable (String?, Modifier) -> Unit)? = null,
) {
    val reduceDynamicBlur = AppSettings.reduceDynamicBlur.collectAsStateWithLifecycle().value || AppSettings.disableBlendEffects.collectAsStateWithLifecycle().value
    val barOpacity by AppSettings.barOpacity.collectAsStateWithLifecycle()
    val isLight = MaterialTheme.colorScheme.background.luminance() >= 0.5f
    val widthDp by AppSettings.miniPlayerWidthDp.collectAsStateWithLifecycle()
    val miniHeightDp by AppSettings.miniPlayerHeightDp.collectAsStateWithLifecycle()
    val miniIconSizeDp by AppSettings.miniPlayerIconSizeDp.collectAsStateWithLifecycle()
    val contentOffsetDp by AppSettings.miniPlayerContentOffsetDp.collectAsStateWithLifecycle()
    val artSizeDp by AppSettings.miniPlayerArtSizeDp.collectAsStateWithLifecycle()
    val tabletMode by AppSettings.tabletMode.collectAsStateWithLifecycle()
    val showShuffleRepeat by AppSettings.tabletMiniShowShuffleRepeat.collectAsStateWithLifecycle()
    val showMenu by AppSettings.tabletMiniShowMenu.collectAsStateWithLifecycle()
    val showLyrics by AppSettings.tabletMiniShowLyrics.collectAsStateWithLifecycle()
    val showAutoplay by AppSettings.tabletMiniShowAutoplay.collectAsStateWithLifecycle()
    val barHeightDp = miniHeightDp.coerceIn(AppSettings.MIN_MINI_PLAYER_HEIGHT_DP, AppSettings.MAX_MINI_PLAYER_HEIGHT_DP)
    val heightT = ((barHeightDp - 20f) / 40f).coerceIn(0f, 1f)
    val effectiveArtDp = minOf(artSizeDp, (barHeightDp - 4).coerceAtLeast(14))
    val artSize = effectiveArtDp.dp
    val hideArtistLine = barHeightDp < 28
    val maxFitIcon = (barHeightDp - 6).coerceAtLeast(12).toFloat()
    val baseIcon = minOf(miniIconSizeDp.toFloat(), maxFitIcon)
    val slotW = (baseIcon + 4f + 6f * heightT).dp
    val slotH = (barHeightDp - 2).coerceAtLeast(18).dp
    val playGlyphSize = minOf(baseIcon * 1.18f, (barHeightDp - 4).coerceAtLeast(12).toFloat()).dp
    val spinnerSize = (baseIcon * 0.82f).coerceAtLeast(11f).dp
    val nextGlyphSize = baseIcon.dp
    val artStyle by AppSettings.miniPlayerArtStyle.collectAsStateWithLifecycle()
    val spinningArt by AppSettings.miniPlayerSpinningArt.collectAsStateWithLifecycle()
    val artShape = miniPlayerArtShape(artStyle, artSize)
    val haptics = rememberHaptics()
    val nextMotion = rememberPlayerSkipMotion(active = animationsActive, reduceMotion = false)
    val prevMotion = rememberPlayerSkipMotion(active = animationsActive, reduceMotion = false)
    val playPauseMotion = rememberPlayerPlayPauseMotion(
        isPlaying = isPlaying,
        active = animationsActive && !isLoading,
        reduceMotion = false,
    )
    val accent = LocalAccentColor.current
    val shape = RoundedCornerShape(percent = 50)
    val contentOffsetPx = with(androidx.compose.ui.platform.LocalDensity.current) { contentOffsetDp.dp.toPx() }
    BoxWithConstraints(
        contentAlignment = Alignment.BottomCenter,
        modifier = modifier.fillMaxWidth(),
    ) {
    val maxBarWidth = (maxWidth - BAR_GUTTER * 2).coerceAtLeast(0.dp)
    val targetWidth = widthDp.dp.coerceAtMost(maxBarWidth)
    val useTabletLayout = tabletMode && tabletState != null && targetWidth >= 520.dp
    Box(
        modifier = Modifier
            .width(targetWidth)
            .playerDockPill(dock)
            .revealMiniBar { miniControlsAlpha(dock?.openFraction() ?: 0f) }
            .miniPlayerGestures(
                pull = pull,
                onNext = {
                    haptics.play(Haptic.SkipNext)
                    onNext()
                },
                onPrevious = {
                    haptics.play(Haptic.SkipPrevious)
                    onPrevious()
                },
                locked = controlsLocked,
                onBlocked = onBlockedControl,
            )
            .barFeedback(shape)
            .clip(shape)
            .then(
                if (reduceDynamicBlur) {
                    Modifier.background(if (isLight && !com.music.ochord.ui.theme.LocalAdaptiveGlass.current) Color.White else MaterialTheme.colorScheme.surface)
                } else {
                    Modifier.deepFrostedGlass(
                        shape = shape,
                        isLight = isLight,
                        opacity = barOpacity,
                        hazeState = hazeState,
                    )
                },
            )

            .clickable(onClick = onExpand),
    ) {
        PlaybackProgress(position, durationMs, animationsActive)
        if (useTabletLayout && tabletState != null) {
            TabletMiniPlayerContent(
                song = song,
                isPlaying = isPlaying,
                isLoading = isLoading,
                controlsLocked = controlsLocked,
                contentColor = MaterialTheme.colorScheme.onBackground,
                secondaryColor = MaterialTheme.colorScheme.onSurfaceVariant,
                accentColor = accent,
                barHeightDp = barHeightDp,
                artSize = artSize,
                artStyle = artStyle,
                artShape = artShape,
                spinning = spinningArt && isPlaying && animationsActive,
                contentOffsetPx = contentOffsetPx,
                showShuffleRepeat = showShuffleRepeat,
                showMenu = showMenu,
                showLyrics = showLyrics,
                showAutoplay = showAutoplay,
                tabletState = tabletState,
                playPauseMotion = playPauseMotion,
                nextMotion = nextMotion,
                prevMotion = prevMotion,
                dock = dock,
                onPlayPause = onPlayPause,
                onNext = onNext,
                onPrevious = onPrevious,
                autoMixArtwork = autoMixArtwork,
            )
        } else {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(barHeightDp.dp)
                .padding(horizontal = (8f + 6f * heightT).dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .weight(1f)
                    .graphicsLayer { translationX = contentOffsetPx },
            ) {
                Box(
                    modifier = Modifier
                        .size(artSize)
                        .playerDockArt(dock, miniPlayerArtCorner(artStyle, artSize), Modifier.clip(artShape).thumbnailBorder(artShape))
                        .background(MaterialTheme.colorScheme.surfaceVariant),
                ) {
                    MiniPlayerArtwork(
                        song = song,
                        autoMixArtwork = autoMixArtwork,
                        spinning = spinningArt && isPlaying && animationsActive,
                    )
                }
                Spacer(Modifier.width((6f + 4f * heightT).dp))
                Column(Modifier.weight(1f)) {
                    val titleSp = 10.5f + 3.5f * heightT
                    val titleLh = titleSp + 2.5f
                    ExplicitSongTitle(
                        song = song,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontSize = androidx.compose.ui.unit.TextUnit(titleSp, androidx.compose.ui.unit.TextUnitType.Sp),
                            lineHeight = androidx.compose.ui.unit.TextUnit(titleLh, androidx.compose.ui.unit.TextUnitType.Sp),
                        ),
                        color = MaterialTheme.colorScheme.onBackground,
                        badgeColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        fadeOverflow = true,
                    )
                    if (!hideArtistLine) {
                        val artistSp = 9f + 3f * heightT
                        val artistLh = artistSp + 2.5f
                        FadingLine(
                            text = song.artist,
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontSize = androidx.compose.ui.unit.TextUnit(artistSp, androidx.compose.ui.unit.TextUnitType.Sp),
                                lineHeight = androidx.compose.ui.unit.TextUnit(artistLh, androidx.compose.ui.unit.TextUnitType.Sp),
                            ),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
            if (isLoading) {
                Box(Modifier.size(width = slotW, height = slotH), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(
                        color = MaterialTheme.colorScheme.onBackground,
                        strokeWidth = 2.dp,
                        modifier = Modifier.size(spinnerSize),
                    )
                }
            } else {
                MiniPlayerIconTap(
                    onClick = {
                        haptics.play(if (isPlaying) Haptic.Pause else Haptic.Resume)
                        playPauseMotion.onTap()
                        onPlayPause()
                    },
                    modifier = Modifier.size(width = slotW, height = slotH),
                ) {
                    PlayerPlayPauseGlyph(
                        motion = playPauseMotion,
                        play = Icons.Rounded.PlayArrow,
                        pause = Icons.Rounded.Pause,
                        playPainter = rememberVectorPainter(Icons.Rounded.PlayArrow),
                        pausePainter = rememberVectorPainter(Icons.Rounded.Pause),
                        contentDescription = stringResource(if (isPlaying) R.string.pause else R.string.play),
                        tint = MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier.size(playGlyphSize),
                    )
                }
            }
            Spacer(Modifier.width((2f + 6f * heightT).dp))
            MiniPlayerIconTap(
                onClick = {
                    haptics.play(Haptic.SkipNext)
                    nextMotion.onTap()
                    onNext()
                },
                enabled = !controlsLocked,
                modifier = Modifier.size(width = slotW, height = slotH),
            ) {
                MiniPlayerNextGlyph(
                    motion = nextMotion,
                    tint = MaterialTheme.colorScheme.onBackground
                        .copy(alpha = if (controlsLocked) 0.3f else 1f),
                    glyphSize = nextGlyphSize,
                )
            }
        }
        }
    }
    }
}

/** Plain ripple-free, pill-free clickable slot for all Mini-Player action icons. */
@Composable
internal fun MiniPlayerIconTap(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    content: @Composable () -> Unit,
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier.clickable(
            interactionSource = remember { MutableInteractionSource() },
            indication = null,
            enabled = enabled,
            role = Role.Button,
            onClick = onClick,
        ),
    ) {
        content()
    }
}

/**
 * Apple Music–style 3-zone Tablet Mode Mini-Player content shared verbatim
 * between [MiniPlayer] (Liquid Glass OFF) and [GlassNavBar] (Liquid Glass ON).
 */
@Composable
internal fun TabletMiniPlayerContent(
    song: Song,
    isPlaying: Boolean,
    isLoading: Boolean,
    controlsLocked: Boolean,
    contentColor: Color,
    secondaryColor: Color,
    accentColor: Color,
    barHeightDp: Int,
    artSize: Dp,
    artStyle: MiniPlayerArtStyle,
    artShape: RoundedCornerShape,
    spinning: Boolean,
    contentOffsetPx: Float,
    showShuffleRepeat: Boolean,
    showMenu: Boolean,
    showLyrics: Boolean,
    showAutoplay: Boolean,
    tabletState: TabletMiniPlayerState,
    playPauseMotion: com.music.ochord.ui.player.PlayerPlayPauseMotion,
    nextMotion: PlayerSkipMotion,
    prevMotion: PlayerSkipMotion,
    dock: PlayerDock?,
    onPlayPause: () -> Unit,
    onNext: () -> Unit,
    onPrevious: () -> Unit,
    autoMixArtwork: (@Composable (String?, Modifier) -> Unit)?,
) {
    val haptics = rememberHaptics()
    val miniIconSizeDp by AppSettings.miniPlayerIconSizeDp.collectAsStateWithLifecycle()
    val heightT = ((barHeightDp - 20f) / 40f).coerceIn(0f, 1f)
    val hideArtistLine = barHeightDp < 28
    val maxFitIcon = (barHeightDp - 6).coerceAtLeast(12).toFloat()
    val baseIcon = minOf(miniIconSizeDp.toFloat(), maxFitIcon)
    val slotW = (maxOf(baseIcon, 18f) + 8f * heightT).dp
    val slotH = (barHeightDp - 2).coerceAtLeast(18).dp
    val iconSize = baseIcon.dp
    val skipSize = (baseIcon * 1.06f).coerceAtMost((barHeightDp - 4).coerceAtLeast(12).toFloat()).dp
    val playSize = (baseIcon * 1.24f).coerceAtMost((barHeightDp - 4).coerceAtLeast(12).toFloat()).dp
    val spinnerSize = (baseIcon * 0.85f).coerceAtLeast(10f).dp
    val enabledAlpha = if (controlsLocked) 0.3f else 1f

    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .height(barHeightDp.dp)
            .padding(horizontal = (8f + 6f * heightT).dp),
    ) {
        // Left zone: Shuffle · Previous · Play/Pause · Next · Repeat
        val iconGap = (4f + 6f * heightT).dp
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(iconGap),
        ) {
            if (showShuffleRepeat) {
                MiniPlayerIconTap(
                    onClick = {
                        haptics.play(Haptic.Select)
                        tabletState.onToggleShuffle()
                    },
                    enabled = !controlsLocked,
                    modifier = Modifier.size(width = slotW, height = slotH),
                ) {
                    Icon(
                        imageVector = OchordIcons.Shuffle,
                        contentDescription = stringResource(R.string.shuffle),
                        tint = (if (tabletState.shuffleEnabled) accentColor else secondaryColor)
                            .copy(alpha = if (controlsLocked) 0.3f else if (tabletState.shuffleEnabled) 1f else 0.72f),
                        modifier = Modifier.size(iconSize),
                    )
                }
            }
            MiniPlayerIconTap(
                onClick = {
                    haptics.play(Haptic.SkipPrevious)
                    prevMotion.onTap()
                    onPrevious()
                },
                enabled = !controlsLocked,
                modifier = Modifier.size(width = slotW, height = slotH),
            ) {
                PlayerSkipGlyph(
                    motion = prevMotion,
                    contentDescription = stringResource(R.string.widget_previous),
                    tint = contentColor.copy(alpha = enabledAlpha),
                    modifier = Modifier
                        .size(skipSize)
                        .graphicsLayer {
                            scaleX = -1f
                            scaleY = 0.85f
                        },
                )
            }
            if (isLoading) {
                Box(Modifier.size(width = slotW, height = slotH), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(
                        color = contentColor,
                        strokeWidth = 2.dp,
                        modifier = Modifier.size(spinnerSize),
                    )
                }
            } else {
                MiniPlayerIconTap(
                    onClick = {
                        haptics.play(if (isPlaying) Haptic.Pause else Haptic.Resume)
                        playPauseMotion.onTap()
                        onPlayPause()
                    },
                    modifier = Modifier.size(width = slotW, height = slotH),
                ) {
                    PlayerPlayPauseGlyph(
                        motion = playPauseMotion,
                        play = Icons.Rounded.PlayArrow,
                        pause = Icons.Rounded.Pause,
                        playPainter = rememberVectorPainter(Icons.Rounded.PlayArrow),
                        pausePainter = rememberVectorPainter(Icons.Rounded.Pause),
                        contentDescription = stringResource(if (isPlaying) R.string.pause else R.string.play),
                        tint = contentColor,
                        modifier = Modifier.size(playSize),
                    )
                }
            }
            MiniPlayerIconTap(
                onClick = {
                    haptics.play(Haptic.SkipNext)
                    nextMotion.onTap()
                    onNext()
                },
                enabled = !controlsLocked,
                modifier = Modifier.size(width = slotW, height = slotH),
            ) {
                MiniPlayerNextGlyph(
                    motion = nextMotion,
                    tint = contentColor.copy(alpha = enabledAlpha),
                    glyphSize = skipSize,
                )
            }
            if (showShuffleRepeat) {
                val repeatActive = tabletState.repeatMode != RepeatModes.OFF
                MiniPlayerIconTap(
                    onClick = {
                        haptics.play(Haptic.Select)
                        tabletState.onCycleRepeat()
                    },
                    enabled = !controlsLocked,
                    modifier = Modifier.size(width = slotW, height = slotH),
                ) {
                    Icon(
                        imageVector = if (tabletState.repeatMode == RepeatModes.ONE) {
                            Icons.Rounded.RepeatOne
                        } else {
                            OchordIcons.Repeat
                        },
                        contentDescription = "Repeat",
                        tint = (if (repeatActive) accentColor else secondaryColor)
                            .copy(alpha = if (controlsLocked) 0.3f else if (repeatActive) 1f else 0.72f),
                        modifier = Modifier.size(iconSize),
                    )
                }
            }
        }

        Spacer(Modifier.width((6f + 6f * heightT).dp))

        // Center zone: Cover Art + Song Title + Artist (shifted by content position slider)
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .weight(1f)
                .graphicsLayer { translationX = contentOffsetPx },
        ) {
            Box(
                modifier = Modifier
                    .size(artSize)
                    .playerDockArt(dock, miniPlayerArtCorner(artStyle, artSize), Modifier.clip(artShape).thumbnailBorder(artShape))
                    .background(MaterialTheme.colorScheme.surfaceVariant),
            ) {
                MiniPlayerArtwork(
                    song = song,
                    autoMixArtwork = autoMixArtwork,
                    spinning = spinning,
                )
            }
            Spacer(Modifier.width((6f + 4f * heightT).dp))
            Column(Modifier.weight(1f)) {
                val titleSp = 10.5f + 3f * heightT
                val titleLh = titleSp + 2.5f
                ExplicitSongTitle(
                    song = song,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontSize = androidx.compose.ui.unit.TextUnit(titleSp, androidx.compose.ui.unit.TextUnitType.Sp),
                        lineHeight = androidx.compose.ui.unit.TextUnit(titleLh, androidx.compose.ui.unit.TextUnitType.Sp),
                    ),
                    color = contentColor,
                    badgeColor = secondaryColor,
                    fadeOverflow = true,
                )
                if (!hideArtistLine) {
                    val artistSp = 9f + 2.5f * heightT
                    val artistLh = artistSp + 2.5f
                    FadingLine(
                        text = song.artist,
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontSize = androidx.compose.ui.unit.TextUnit(artistSp, androidx.compose.ui.unit.TextUnitType.Sp),
                            lineHeight = androidx.compose.ui.unit.TextUnit(artistLh, androidx.compose.ui.unit.TextUnitType.Sp),
                        ),
                        color = secondaryColor,
                    )
                }
            }
        }

        Spacer(Modifier.width((4f + 4f * heightT).dp))

        // Right zone: 3-dot Menu · Lyrics · Infinite / Autoplay
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(iconGap),
        ) {
            if (showMenu) {
                MiniPlayerIconTap(
                    onClick = {
                        haptics.play(Haptic.Tap)
                        tabletState.onOpenMenu()
                    },
                    modifier = Modifier.size(width = slotW, height = slotH).menuAnchor(),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.MoreVert,
                        contentDescription = stringResource(R.string.more),
                        tint = contentColor.copy(alpha = 0.85f),
                        modifier = Modifier.size(iconSize),
                    )
                }
            }
            if (showLyrics) {
                MiniPlayerIconTap(
                    onClick = {
                        haptics.play(Haptic.Tap)
                        tabletState.onOpenLyrics()
                    },
                    modifier = Modifier.size(width = slotW, height = slotH),
                ) {
                    Icon(
                        imageVector = OchordIcons.LyricsQuote,
                        contentDescription = "Lyrics",
                        tint = contentColor.copy(alpha = 0.85f),
                        modifier = Modifier.size(iconSize),
                    )
                }
            }
            if (showAutoplay) {
                MiniPlayerIconTap(
                    onClick = {
                        haptics.play(Haptic.Select)
                        tabletState.onToggleAutoplay()
                    },
                    enabled = !controlsLocked,
                    modifier = Modifier.size(width = slotW, height = slotH),
                ) {
                    Icon(
                        imageVector = OchordIcons.Infinity,
                        contentDescription = "Autoplay",
                        tint = (if (tabletState.autoplayEnabled) accentColor else secondaryColor)
                            .copy(alpha = if (controlsLocked) 0.3f else if (tabletState.autoplayEnabled) 1f else 0.72f),
                        modifier = Modifier.size(iconSize),
                    )
                }
            }
        }
    }
}

internal fun miniPlayerArtCorner(style: MiniPlayerArtStyle, artSize: Dp = 40.dp): Dp = when (style) {
    MiniPlayerArtStyle.ROUNDED -> artSize * 0.20f
    MiniPlayerArtStyle.CIRCLE -> artSize / 2f
    MiniPlayerArtStyle.SQUIRCLE -> artSize * 0.325f
    MiniPlayerArtStyle.SHARP -> 2.dp
    MiniPlayerArtStyle.SOFT_PILL -> artSize * 0.36f
}

internal fun miniPlayerArtShape(style: MiniPlayerArtStyle, artSize: Dp = 40.dp): RoundedCornerShape = when (style) {
    MiniPlayerArtStyle.ROUNDED -> RoundedCornerShape(artSize * 0.20f)
    MiniPlayerArtStyle.CIRCLE -> CircleShape
    MiniPlayerArtStyle.SQUIRCLE -> RoundedCornerShape(artSize * 0.325f)
    MiniPlayerArtStyle.SHARP -> RoundedCornerShape(2.dp)
    MiniPlayerArtStyle.SOFT_PILL -> RoundedCornerShape(percent = 36)
}

@Composable
internal fun MiniPlayerArtwork(
    song: Song,
    autoMixArtwork: (@Composable (String?, Modifier) -> Unit)?,
    spinning: Boolean = false,
) {
    val coverUrl = rememberRemoteArtworkUrl(song)
    val model = coverUrl?.artworkAt(ROW_ART_PX)
    val context = androidx.compose.ui.platform.LocalContext.current
    val fullBleed = com.music.ochord.data.settings.AppSettings.fullBleedArtwork.collectAsState().value
    LaunchedEffect(coverUrl, fullBleed) {
        if (fullBleed && !coverUrl.isNullOrBlank()) {
            try {
                com.music.ochord.ui.player.warmPlayerCover(context, coverUrl)
            } catch (cancel: kotlinx.coroutines.CancellationException) {
                throw cancel
            } catch (_: Exception) {
                // The visible player has its own retry and offline fallback.
            }
        }
    }
    val circleEnabled by AppSettings.miniPlayerSpinningArt.collectAsStateWithLifecycle()
    val rotation = remember(song.videoId, circleEnabled) { mutableFloatStateOf(0f) }
    LaunchedEffect(spinning, rotation) {
        if (!spinning) return@LaunchedEffect
        var lastFrameNs = 0L
        while (true) {
            withFrameNanos { frameNs ->
                if (lastFrameNs != 0L) {
                    val deltaSec = (frameNs - lastFrameNs) / 1_000_000_000f
                    rotation.floatValue = (rotation.floatValue + deltaSec * 45f) % 360f
                }
                lastFrameNs = frameNs
            }
        }
    }
    val modifier = Modifier
        .fillMaxSize()
        .graphicsLayer {
            rotationZ = rotation.floatValue
        }
    if (autoMixArtwork != null) {
        autoMixArtwork(model, modifier)
    } else {
        AsyncImage(model = model, contentDescription = null, contentScale = ContentScale.Crop, modifier = modifier)
    }
}

/**
 * The full player's skip-forward glyph, at the mini player's scale.
 *
 * Sized against the play glyph beside it the way the full player sizes it
 * against its own play button — about half as wide again and two thirds as
 * tall — and squashed by the same 0.85, so the two players' next buttons
 * read as one glyph at two sizes. Shared with the glass bar's docked player.
 */
@Composable
internal fun MiniPlayerNextGlyph(
    tint: Color,
    motion: PlayerSkipMotion,
    glyphSize: Dp = NEXT_GLYPH_SIZE,
) {
    PlayerSkipGlyph(
        motion = motion,
        contentDescription = stringResource(R.string.widget_next),
        tint = tint,
        modifier = Modifier
            .size(glyphSize)
            .graphicsLayer { scaleY = 0.85f },
    )
}

private val NEXT_GLYPH_SIZE = 28.dp
