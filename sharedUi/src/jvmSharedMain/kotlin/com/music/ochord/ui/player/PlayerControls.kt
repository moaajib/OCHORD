package com.music.ochord.ui.player

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.unit.isSpecified
import com.music.ochord.data.model.ArtistCredit
import com.music.ochord.data.model.CreditSegment
import com.music.ochord.data.model.creditSegments
import com.music.ochord.sharedui.resources.*
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.graphics.Shape
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.expandVertically
import dev.chrisbanes.haze.HazeState
import com.music.ochord.ui.components.liveMenuFrost
import com.music.ochord.ui.components.MenuFrostDark
import com.music.ochord.playback.PlaybackPosition
import androidx.compose.ui.semantics.Role
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.animation.AnimatedVisibility

import org.jetbrains.compose.resources.DrawableResource
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.zIndex
import androidx.compose.material.icons.rounded.Cast
import androidx.compose.foundation.clickable
import androidx.compose.foundation.indication
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.absolutePadding
import androidx.compose.ui.draw.alpha
import kotlinx.coroutines.delay
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Tv
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.State
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import androidx.compose.ui.AbsoluteAlignment
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import org.jetbrains.compose.resources.stringResource
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.vector.ImageVector
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.vectorResource
import androidx.compose.ui.layout.layout
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.music.ochord.ui.components.LINE_FADE
import com.music.ochord.ui.graphics.fadingEdges
import com.music.ochord.ui.haptics.Haptic
import com.music.ochord.ui.haptics.rememberHaptics
import com.music.ochord.ui.icons.OchordIcons
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.music.ochord.data.NerdStats
import com.music.ochord.data.settings.AudioQuality
import com.music.ochord.data.model.Song
import java.util.Locale
import java.util.concurrent.TimeUnit
import kotlin.math.roundToInt

/**
 * How long the shuffle glyph ignores further taps after one lands.
 *
 * Toggling shuffle replaces the upcoming stretch of the live queue. A second
 * tap while that command is crossing the session boundary could otherwise ask
 * to undo work that has not landed yet. One tap is all a toggle can usefully
 * mean in that window, so the rest are dropped rather than queued behind it.
 */
private const val SHUFFLE_TAP_WINDOW_MS = 400L
/**
 * The same gate for AutoPlay, held longer because its work is heavier: the
 * toggle crosses to the playback service, tears down the in-flight suggestion
 * load, and then either strips AutoPlay's tracks out of the queue or goes back
 * to the network for a fresh set of them.
 */
private const val AUTOPLAY_TAP_WINDOW_MS = 700L

/**
 * "Playing from …", "Played by …" or the radio station — what the player is
 * playing *out of*, in the words the caption uses.
 */
@Composable
internal fun playbackOriginText(song: Song, playedBy: String?): String =
    playedBy?.let {
        stringResource(Res.string.played_by, it)
    } ?: song.radioName?.let {
        stringResource(Res.string.playing_radio, it)
    } ?: stringResource(
        Res.string.playing_from,
        song.playbackSource ?: song.albumName ?: stringResource(Res.string.queue),
    )

/**
 * The small caption naming what the player is playing out of — see
 * [playbackOriginText]. Tappable, back to that place.
 */
@Composable
internal fun PlaybackOriginCaption(
    text: String,
    onClick: () -> Unit,
    textAlign: TextAlign,
    /** Inside the touch target, so it widens what a finger can hit. */
    contentPadding: PaddingValues,
    modifier: Modifier = Modifier,
) {
    val chrome = LocalPlayerChrome.current
    Text(
        text = text,
        style = MaterialTheme.typography.labelSmall.copy(
            shadow = Shadow(
                color = Color.Black.copy(alpha = 0.55f),
                offset = Offset(0f, 1f),
                blurRadius = 4f,
            ),
        ),
        color = Color.White.copy(alpha = if (chrome) CHROME_FULL_ALPHA else 1f),
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        textAlign = textAlign,
        modifier = modifier
            .additiveChrome(chrome)
            .clickable(onClick = onClick)
            .padding(contentPadding),
    )
}

/** How far [PlayerScrubber] draws its times above the slot they are laid out in. */
internal val SCRUBBER_LABEL_LIFT = 4.dp

/**
 * The seek bar, with elapsed and remaining either side under it and
 * [centerLabel] — the quality badge — between them.
 */
@Composable
internal fun PlayerScrubber(
    /**
     * Where the handle is, read in here so the playhead's tick recomposes the
     * bar and its two times rather than the player the bar sits in.
     */
    shown: () -> Float,
    durationMs: Long,
    /** A version switch's wait, drawn along the bar — see [ThinSlider.loading]. */
    loading: Boolean,
    /** An analysed Automix handoff, drawn as a travelling sheen. */
    mixing: Boolean,
    transitionWindow: ClosedFloatingPointRange<Float>?,
    onScrub: (Float) -> Unit,
    onScrubFinished: () -> Unit,
    orbitActive: Boolean = false,
    centerLabel: @Composable BoxScope.() -> Unit = {},
) {
    val shown = shown()
    val durationSettings = PlayerSettings
    val showTotalDuration by durationSettings.showTotalDuration.collectAsStateWithLifecycle()
    val totalDuration = durationMs.takeIf { it > 0L }
    Column(Modifier.fillMaxWidth()) {
        val ink = sliderInk()
        ThinSlider(
            value = shown,
            onValueChange = onScrub,
            onValueChangeFinished = onScrubFinished,
            loading = loading,
            mixing = false,
            transitionWindow = null,
            touchPadding = 12.dp,
            vibrant = ink != null,
            activeColor = ink?.active ?: Color.White.copy(alpha = 0.92f),
            inactiveColor = ink?.inactive ?: Color.White.copy(alpha = 0.26f),
            markerColor = ink?.marker ?: Color.White.copy(alpha = 0.5f),
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                // Fixed height keeps the progress bar anchored even when the
                // quality badge appears, pulses, or disappears on non-Hi-Res tracks.
                .height(34.dp)
                // The slider's touch target extends well past the drawn bar,
                // so pull the labels back up under it.
                .offset(y = -SCRUBBER_LABEL_LIFT),
        ) {
            // Dodged like the bottom row's glyphs — see [SCRUBBER_LABELS_DODGED].
            val chrome = LocalPlayerChrome.current
            val dodged = chrome && SCRUBBER_LABELS_DODGED
            val timeColor = if (dodged) brightRowInk() else chromeWhite(0.55f)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.Center)
                    .then(if (dodged) Modifier.brightRowChrome(true) else Modifier.additiveChrome(chrome)),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = formatTime((shown * durationMs).toLong()) + if (orbitActive) "  ·  8D" else "",
                    style = MaterialTheme.typography.labelMedium,
                    color = timeColor,
                )
                Text(
                    modifier = Modifier.clickable(enabled = totalDuration != null,
                        onClickLabel = if (showTotalDuration) "Show remaining time" else "Show total duration",
                        onClick = durationSettings::toggleDuration).padding(start = 8.dp, top = 4.dp, bottom = 4.dp),
                    text = if (showTotalDuration && totalDuration != null) {
                        formatTime(totalDuration)
                    } else {
                        "-" + formatTime(durationMs - (shown * durationMs).toLong())
                    },
                    style = MaterialTheme.typography.labelMedium,
                    color = timeColor,
                )
            }
            // Centered above the slider layer (zIndex) with generous hit area so
            // tapping the quality badge never triggers the seekbar underneath.
            Box(
                modifier = Modifier
                    .align(Alignment.Center)
                    .zIndex(2f)
                    .padding(horizontal = 42.dp),
            ) {
                centerLabel()
            }
        }
    }
}

/** How far "Upgrading quality" fades between breaths, and how long each half takes. */
private const val UPGRADING_PULSE_LOW = 0.4f
private const val UPGRADING_PULSE_MS = 900

/** The label dips only to half between beats: text fading further stops reading as a word. */
private const val MIXING_LABEL_REST = 0.5f

/**
 * Sp over labelMedium for the quality badge and what stands in for it. Was a
 * whole point at SemiBold, which shouted next to the timestamps either side.
 */
private const val BADGE_SIZE_BUMP = 0.5f

/**
 * The quality badge between the timestamps — "Lossless", "Hi-Res", a loading
 * shimmer while a lossless source is still being looked for.
 */
@Composable
internal fun PlaybackQualityLabel(
    song: Song,
    isLoading: Boolean,
    modifier: Modifier = Modifier,
) {
    val wifiQuality by PlayerSettings.audioQualityWifi.collectAsStateWithLifecycle()
    val cellularQuality by PlayerSettings.audioQualityCellular.collectAsStateWithLifecycle()
    val metered by PlayerSettings.meteredConnection.collectAsStateWithLifecycle()
    val nerdStats by NerdStats.current.collectAsStateWithLifecycle()
    // Whether this playback session is even asking for a lossless stream — the
    // same computation SourceResolver.requestForNow() makes, mirrored here so
    // "Loading lossless" only appears when a lossless fetch is actually in
    // flight, not on every buffering YouTube track.
    val effectiveQuality = if (metered == true) cellularQuality else wifiQuality
    // Whether a module is still racing YouTube for this exact track — see
    // [NerdStats.racingLossless]. YouTube can win that race and already be
    // playing while the module lookup is still running detached, and the badge
    // should keep saying "loading" through that stretch rather than going
    // blank only to possibly say "loading" again a moment later.
    val racingLossless by NerdStats.racingLossless.collectAsStateWithLifecycle()
    LosslessOrStats(
        isLoading = isLoading,
        stillRacing = song.videoId in racingLossless,
        losslessRequested = effectiveQuality == AudioQuality.LOSSLESS || effectiveQuality == AudioQuality.HI_RES_LOSSLESS,
        nerdStats = nerdStats,
        modifier = modifier,
    )
}

/**
 * The foot of the sleeve: stats for nerds while that setting is on, and under
 * them the Best Part button while there is one to offer. Either can be there
 * without the other; with neither, nothing is drawn.
 */
@Composable
internal fun SleeveNerdStats(
    song: Song,
    modifier: Modifier = Modifier,
    /** The button under the stats; nothing where the player offers none. */
    bestPart: @Composable () -> Unit = {},
) {
    val showNerdStats by PlayerSettings.showNerdStats.collectAsStateWithLifecycle()
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier,
    ) {
        if (showNerdStats) NerdStatsLines(song)
        bestPart()
    }
}

/**
 * Stats for nerds: the measured stream, and under it what Automix's analysis
 * is doing.
 */
@Composable
private fun NerdStatsLines(song: Song) {
    val nerdStats by NerdStats.current.collectAsStateWithLifecycle()
    val nerdStyle = MaterialTheme.typography.labelSmall.copy(
        shadow = Shadow(
            color = Color.Black.copy(alpha = 0.55f),
            offset = Offset(0f, 1f),
            blurRadius = 4f,
        ),
    )
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        nerdStats?.describe()?.let { stats ->
            Text(
                text = stats,
                style = nerdStyle,
                color = Color.White.copy(alpha = 0.65f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center,
            )
        }
    }
}

/**
 * "Best Part": a glass pill on the artwork that skips to the part of the song
 * people replay most, or failing that to its chorus.
 *
 * Offered only while it is still ahead: once the playhead has reached the best
 * part, by the button or by just listening, it goes for the rest of the track.
 * A track with no best part known (no replay curve, no synced lyrics to find a
 * chorus in) never shows it, rather than guessing.
 *
 * The same material as the ⋯ menu: its frost, blurring the player under it,
 * with a light rim to read as glass over the artwork.
 */
@Composable
internal fun BestPartPill(
    song: Song,
    position: PlaybackPosition,
    /** Blurred under the pill: the player's own haze. Null draws it flat. */
    hazeState: HazeState?,
    onSeek: (Long) -> Unit,
    modifier: Modifier = Modifier,
    /**
     * Whether a drawer or the ⋯ menu is up over the player. Those blur the
     * player live themselves, so the pill goes flat under them rather than
     * paying for a second live blur nobody can see.
     */
    overlayOpen: () -> Boolean = { false },
) {
    val enabled by PlayerSettings.showBestPart.collectAsStateWithLifecycle()
    if (!enabled) return
    val start by produceState<Long?>(null, song.videoId) {
        value = runCatching { PlayerPlatform.host.bestPartMs(song) }.getOrNull()
    }
    // Remembered per track: having been heard is what puts the button away.
    var heard by remember(song.videoId) { mutableStateOf(false) }
    val at = start
    // Read through derivedStateOf, so the pill recomposes as the playhead
    // crosses the best part, not on every tick of it.
    val ahead by remember(at, position) {
        derivedStateOf { at != null && position.positionMs < at - AHEAD_SLACK_MS }
    }
    val reaching by remember(at, position) {
        // Only a playhead inside the best part counts as hearing it. Further on
        // is a reading left over from the last track, or a skip past it, and
        // the button should come back for a seek to before it.
        derivedStateOf { at != null && position.positionMs in (at - AHEAD_SLACK_MS)..(at + HEARD_WINDOW_MS) }
    }
    LaunchedEffect(reaching) { if (reaching) heard = true }

    val haptics = rememberHaptics()
    val reduceDynamicBlur by PlayerSettings.reduceDynamicBlur.collectAsStateWithLifecycle()
    val autoMixHold: () -> Boolean = { false }
    AnimatedVisibility(
        visible = at != null && ahead && !heard,
        // A fade either way. The room it takes opens and closes around the
        // fade, so the stats over it glide instead of jumping.
        enter = expandVertically(tween(BEST_PART_FADE_MS)) +
            fadeIn(tween(BEST_PART_FADE_MS, delayMillis = BEST_PART_FADE_MS / 2)),
        exit = fadeOut(tween(BEST_PART_FADE_MS)) +
            shrinkVertically(tween(BEST_PART_FADE_MS, delayMillis = BEST_PART_FADE_MS / 2)),
        modifier = modifier,
    ) {
        val shape = CircleShape
        val label = stringResource(Res.string.best_part)
        val description = stringResource(Res.string.best_part_description)
        val chrome = LocalPlayerChrome.current
        Box(
            modifier = Modifier
                .padding(top = 8.dp)
                .clip(shape)
                .glassFrost(hazeState, flat = reduceDynamicBlur || overlayOpen() || autoMixHold())
                .clickable(role = Role.Button) {
                    val target = at ?: return@clickable
                    haptics.play(Haptic.Tap)
                    heard = true
                    onSeek(target)
                }
                .semantics { contentDescription = description },
        ) {
            // The star and ⋯ discs' own fill over the frost, so the three
            // read as one material, then the rim over both.
            Box(
                Modifier
                    .matchParentSize()
                    .vibrantChrome(chrome)
                    .background(discFill(chrome)),
            )
            Box(Modifier.matchParentSize().glassRim(shape))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(start = 12.dp, end = 15.dp, top = 7.dp, bottom = 7.dp),
            ) {
                Icon(
                    imageVector = OchordIcons.MusicNote,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(15.dp),
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.W700,
                    color = Color.White,
                    maxLines = 1,
                )
            }
        }
    }
}

/** Just short of the best part already counts as there, so the pill doesn't flash back on a late reading. */
private const val AHEAD_SLACK_MS = 400L

/** How far into the best part a playhead still counts as having heard it. */
private const val HEARD_WINDOW_MS = 20_000L

private const val BEST_PART_FADE_MS = 280

/** Thinner than the menu's slab, so the glass reads as glass over the artwork. */
private const val GLASS_SLAB_ALPHA = 0.38f

/** The slab alone, with no blur under it, thick enough to hold the glyph on any cover. */
private const val GLASS_FLAT_ALPHA = 0.72f

/**
 * Previous, play/pause, next.
 *
 * [compact] is the landscape player on a phone, where the portrait player's
 * 100dp play target is a third of the window's height on its own.
 */
@Composable
internal fun TransportRow(
    isPlaying: Boolean,
    /** While the stream resolves and buffers, the play glyph would be a lie. */
    isLoading: Boolean,
    /**
     * Lit whenever back has something to do — a track to step to, or enough
     * elapsed to restart this one. Faded and inert, not removed, while a party
     * host holds the controls: the transport keeps its shape either way.
     */
    previousEnabled: Boolean,
    nextEnabled: Boolean,
    onPrevious: () -> Unit,
    onPlayPause: () -> Unit,
    onNext: () -> Unit,
    compact: Boolean = false,
    animationsActive: Boolean = true,
) {
    val playSize = if (compact) 58.dp else 74.dp
    val playTouch = if (compact) 76.dp else 74.dp
    val skipSize = if (compact) 44.dp else PLAYER_SKIP_ICON_SIZE
    val previousMotion = rememberPlayerSkipMotion(active = animationsActive, reduceMotion = false)
    val nextMotion = rememberPlayerSkipMotion(active = animationsActive, reduceMotion = false)
    val playVector = vectorResource(Res.drawable.ic_player_play)
    val pauseVector = vectorResource(Res.drawable.ic_player_pause)
    val playPauseMotion = rememberExpandedPlayPauseMotion(
        isPlaying = isPlaying,
        active = animationsActive && !isLoading && playVector.root.size > 0 && pauseVector.root.size > 0,
        reduceMotion = false,
    )
    Row(
        modifier = Modifier.fillMaxWidth(),
        // Tighter centered cluster matching Apple Music's ~103.5dp center-to-center spacing.
        horizontalArrangement = Arrangement.spacedBy(if (compact) 22.dp else 36.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        TransportGlyph(
            icon = Res.drawable.ic_player_previous,
            contentDescription = stringResource(Res.string.widget_previous),
            size = skipSize,
            touchSize = PLAYER_SKIP_TOUCH_SIZE,
            heightScale = PLAYER_SKIP_HEIGHT_SCALE,
            onClick = onPrevious,
            enabled = previousEnabled,
            haptic = Haptic.SkipPrevious,
            skipMotion = previousMotion,
            skipPrevious = true,
        )
        if (isLoading) {
            val chrome = LocalPlayerChrome.current
            // Same footprint as the play/pause target — a smaller box here
            // would shunt everything below it on every load.
            Box(Modifier.size(playTouch), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(
                    color = Color.White.copy(alpha = if (chrome) CHROME_PRIMARY_ALPHA else 1f),
                    strokeWidth = 3.dp,
                    modifier = Modifier
                        .size(if (compact) 30.dp else 38.dp)
                        .additiveChrome(chrome),
                )
            }
        } else {
            TransportGlyph(
                icon = if (isPlaying) Res.drawable.ic_player_pause else Res.drawable.ic_player_play,
                contentDescription = stringResource(if (isPlaying) Res.string.pause else Res.string.play),
                size = playSize,
                touchSize = playTouch,
                onClick = onPlayPause,
                haptic = if (isPlaying) Haptic.Pause else Haptic.Resume,
                playPauseMotion = playPauseMotion,
            )
        }
        TransportGlyph(
            icon = Res.drawable.ic_player_next,
            contentDescription = stringResource(Res.string.widget_next),
            size = skipSize,
            touchSize = PLAYER_SKIP_TOUCH_SIZE,
            heightScale = PLAYER_SKIP_HEIGHT_SCALE,
            onClick = onNext,
            enabled = nextEnabled,
            haptic = Haptic.SkipNext,
            skipMotion = nextMotion,
        )
    }
}

/** ThinSlider's fixed touch target at the volume bar's size: 10dp + 22dp. */
internal val VOLUME_ROW_HEIGHT = 32.dp

/** The volume bar between its two speaker glyphs. */
@Composable
internal fun VolumeRow(
    /**
     * Read inside the row, so the level's tween recomposes the row alone rather
     * than the whole player around it.
     */
    value: () -> Float,
    onValueChange: (Float) -> Unit,
    onValueChangeFinished: () -> Unit,
) {
    val chrome = LocalPlayerChrome.current
    val ticks = rememberHaptics()
    val checkpoint = remember { intArrayOf(-1) }
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            OchordIcons.QuietSpeaker,
            contentDescription = null,
            tint = if (chrome) brightRowInk() else chromeWhite(0.5f),
            modifier = Modifier.size(20.dp).brightRowChrome(chrome),
        )
        Spacer(Modifier.width(10.dp))
        val ink = sliderInk()
        ThinSlider(
            value = value(),
            onValueChange = { level ->
                val previous = if (checkpoint[0] < 0) (value() * 4).toInt() else checkpoint[0]
                val next = (level * 4).toInt()
                if (previous != next) ticks.play(Haptic.Select)
                checkpoint[0] = next
                onValueChange(level)
            },
            onValueChangeFinished = {
                checkpoint[0] = -1
                onValueChangeFinished()
            },
            idleHeight = 6.dp,
            activeHeight = 10.dp,
            modifier = Modifier.weight(1f),
            vibrant = ink != null,
            activeColor = ink?.active ?: Color.White.copy(alpha = 0.92f),
            inactiveColor = ink?.inactive ?: Color.White.copy(alpha = 0.26f),
        )
        Spacer(Modifier.width(10.dp))
        Icon(
            OchordIcons.LoudSpeaker,
            contentDescription = null,
            tint = if (chrome) brightRowInk() else chromeWhite(0.5f),
            modifier = Modifier.size(20.dp).brightRowChrome(chrome),
        )
    }
}

/** Lyrics, output (and party when shown), and queue in every player pane. */
@Composable
internal fun PlayerActionRow(
    onToggleShuffle: () -> Unit,
    onCycleRepeat: () -> Unit,
    lyricsOpen: Boolean,
    queueOpen: Boolean,
    repeatMode: Int,
    shuffleEnabled: Boolean,
    autoplayEnabled: Boolean,
    queueRepeatBadgePresence: State<Float>,
    queueAutoplayBadgePresence: State<Float>,
    onToggleLyrics: () -> Unit,
    onToggleQueue: () -> Unit,
    onOpenOutput: () -> Unit,
    onOpenPipeline: () -> Unit,
    /** Opens [ListenTogetherMembersSheet] rather than settings directly. */
    onOpenListenTogetherMembers: () -> Unit,
) {
    val configured by PlayerSettings.bottomActions.collectAsStateWithLifecycle()
    val showAudioOutputButton by PlayerSettings.showAudioOutputButton.collectAsStateWithLifecycle()
    val party = rememberPartyBadge()
    val actions = configured.toMutableList().apply {
        if (showAudioOutputButton) add(1, "Output")
        if (party.inParty) {
            if (size >= 4) removeAt(indexOfLast { it != "Lyrics" && it != "Queue" })
            add(1, "Party")
        }
    }
    BoxWithConstraints(Modifier.fillMaxWidth()) {
        val inset = ((maxWidth - BOTTOM_ACTION_SIZE * actions.size) / 2).coerceIn(0.dp, if (actions.size == 4) 32.dp else 52.dp)
        Row(Modifier.fillMaxWidth().padding(horizontal = inset),
            horizontalArrangement = androidx.compose.foundation.layout.Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically) {
            actions.forEach { action ->
                when (action) {
                    "Lyrics" -> BottomGlyph(
                    icon = OchordIcons.LyricsQuote,
                    contentDescription = stringResource(if (lyricsOpen) Res.string.close_lyrics else Res.string.open_lyrics),
                    // Lyrics and the queue are two things to show in one place, so
                    // opening either closes the other; lit to say which is up.
                    onClick = onToggleLyrics,
                    highlighted = lyricsOpen,
                    vibrant = true,
                )
                    "Shuffle" -> BottomGlyph(OchordIcons.QueueShuffle, "Shuffle", onToggleShuffle, highlighted = shuffleEnabled, iconSize = 28.dp, vibrant = true)
                    "Loop" -> BottomGlyph(if (repeatMode == RepeatModes.ONE) OchordIcons.QueueRepeatOne else OchordIcons.QueueRepeat,
                        "Loop", onCycleRepeat, highlighted = repeatMode != RepeatModes.OFF, iconSize = 29.dp, vibrant = true)
                "Cast" -> BottomGlyph(Icons.Rounded.Cast, "Cast", PlayerPlatform.host::openCastSettings, iconSize = 23.dp, vibrant = true)
                "Audio pipeline" -> BottomGlyph(OchordIcons.AirPlay, "Audio pipeline", onOpenPipeline, iconSize = 22.dp, vibrant = true)
                "Output" -> BottomGlyph(Icons.Rounded.Headphones, stringResource(Res.string.audio_output), onOpenOutput, vibrant = true)
                "Party" -> BottomGlyph(Icons.Rounded.Person,
                    stringResource(Res.string.listen_together_open_count, party.members),
                    onOpenListenTogetherMembers, highlighted = true)
                    "Queue" -> {
                        val (badgeIcon, badgeStatus) = when {
                            repeatMode == RepeatModes.ONE -> OchordIcons.QueueRepeatOne to Res.string.repeat_one
                            shuffleEnabled -> OchordIcons.QueueShuffle to Res.string.shuffle_on
                            repeatMode == RepeatModes.ALL -> OchordIcons.QueueRepeat to Res.string.repeat_all
                            else -> null to null
                        }
                        // AutoPlay takes the opposite corner, so it shows beside whichever
                        // of shuffle and repeat is up rather than competing for one spot.
                        val anyBadge = badgeIcon != null || autoplayEnabled
                        // Keep the glyphs' shared artwork blend, but lay the press disc
                        // behind that layer so its translucency isn't dodged with the ink.
                        val blendInParent = anyBadge && LocalPlayerChrome.current
                        val status = listOfNotNull(
                            badgeStatus?.let { stringResource(it) },
                            if (autoplayEnabled) stringResource(Res.string.autoplay_on) else null,
                        ).joinToString(", ").takeIf { it.isNotEmpty() && !queueOpen }
                        Box(
                            Modifier
                                
                                .then(if (badgeIcon != null) Modifier.queueRepeatDisc(queueRepeatBadgePresence) else Modifier)
                                .then(if (autoplayEnabled) Modifier.queueRepeatDisc(queueAutoplayBadgePresence, bottom = true) else Modifier)
                                .then(
                                    when {
                                        blendInParent && queueOpen && !BOTTOM_ROW_BRIGHT -> Modifier.additiveChrome(true)
                                        blendInParent -> Modifier.brightRowChrome(blendInParent)
                                        // Even in plain mode, the cut-out must erase only queue ink.
                                        anyBadge -> Modifier.graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
                                        else -> Modifier
                                    },
                                ),
                        ) {
                            BottomGlyph(
                                icon = OchordIcons.Queue,
                                contentDescription = stringResource(Res.string.up_next),
                                onClick = onToggleQueue,
                                highlighted = queueOpen,
                                haptic = if (queueOpen) Haptic.Tap else Haptic.Expand,
                                vibrant = true,
                                statusDescription = status,
                                blendInParent = blendInParent,
                            )
                            if (badgeIcon != null) {
                                // Draw above the selected cut-out, not into it. This overlay
                                // measures only after the unchanged button fixes the size.
                                QueueRepeatBadge(badgeIcon, queueRepeatBadgePresence, blendInParent, Modifier.matchParentSize())
                            }
                            if (autoplayEnabled) {
                                QueueRepeatBadge(
                                    OchordIcons.Infinity,
                                    queueAutoplayBadgePresence,
                                    blendInParent,
                                    Modifier.matchParentSize(),
                                    bottom = true,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
internal fun rememberQueueRepeatBadgePresence(queueOpen: Boolean, repeatMode: Int, shuffleEnabled: Boolean): State<Float> {
    val showBadge = !queueOpen && (shuffleEnabled || repeatMode == RepeatModes.ALL || repeatMode == RepeatModes.ONE)
    return rememberQueueBadgePresence(showBadge, "queueRepeatBadge")
}

/** The AutoPlay mark in the queue glyph's lower corner, while AutoPlay is on. */
@Composable
internal fun rememberQueueAutoplayBadgePresence(queueOpen: Boolean, autoplayEnabled: Boolean): State<Float> =
    rememberQueueBadgePresence(!queueOpen && autoplayEnabled, "queueAutoplayBadge")

@Composable
private fun rememberQueueBadgePresence(showBadge: Boolean, label: String): State<Float> {
    val target = if (showBadge) 1f else 0f
    return animateFloatAsState(
        targetValue = target,
        animationSpec = tween(180, easing = FastOutSlowInEasing),
        label = label,
    )
}

@Composable
private fun QueueRepeatBadge(
    icon: ImageVector,
    presence: State<Float>,
    chrome: Boolean,
    modifier: Modifier,
    /** In the glyph's lower corner rather than its upper one. */
    bottom: Boolean = false,
) {
    val ink = if (chrome) brightRowInk() else chromeWhite(0.95f)
    Box(
        // Knock the overlapping list stroke out before adding the badge ink.
        modifier = modifier.queueRepeatDisc(presence, cutout = true, bottom = bottom)
            .absolutePadding(
                top = if (bottom) 0.dp else QueueRepeatBadgeInset,
                bottom = if (bottom) QueueRepeatBadgeInset else 0.dp,
                right = QueueRepeatBadgeInset,
            ),
        contentAlignment = if (bottom) AbsoluteAlignment.BottomRight else AbsoluteAlignment.TopRight,
    ) {
        Box(
            modifier = Modifier.size(QueueRepeatBadgeSize)
                .graphicsLayer {
                    val shown = presence.value
                    alpha = shown
                    val scale = queueRepeatBadgeScale(shown)
                    scaleX = scale
                    scaleY = scale
                },
            contentAlignment = Alignment.Center,
        ) {
            Icon(icon, contentDescription = null, tint = ink, modifier = Modifier.size(13.dp))
        }
    }
}

private val QueueRepeatBadgeInset = 4.dp
private val QueueRepeatBadgeSize = 17.dp
private fun queueRepeatBadgeScale(shown: Float) = 0.8f + 0.2f * shown

private fun Modifier.queueRepeatDisc(
    presence: State<Float>,
    cutout: Boolean = false,
    bottom: Boolean = false,
): Modifier = drawWithCache {
    val radius = QueueRepeatBadgeSize.roundToPx() / 2f
    val inset = QueueRepeatBadgeInset.roundToPx()
    val center = Offset(size.width - inset - radius, if (bottom) size.height - inset - radius else inset + radius)
    val brush = if (cutout) playerPressCircleBrush(Color.Black, center, radius, alpha = 1f)
    else playerPressCircleBrush(Color.White, center, radius)
    val blendMode = if (cutout) BlendMode.DstOut else BlendMode.SrcOver
    onDrawBehind {
        val shown = presence.value
        if (shown > 0f) {
            scale(queueRepeatBadgeScale(shown), pivot = center) {
                drawCircle(brush, radius, center, alpha = shown, blendMode = blendMode)
            }
        }
    }
}

/** The queue's playback modes; the caller keeps this above the list viewport. */
@Composable
internal fun QueuePlaybackControls(
    shuffleEnabled: Boolean,
    repeatMode: Int,
    autoplayEnabled: Boolean,
    onToggleShuffle: () -> Unit,
    onCycleRepeat: () -> Unit,
    onToggleAutoplay: () -> Unit,
) {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(top = 4.dp, bottom = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            QueuePlaybackPill(
                icon = OchordIcons.QueueShuffle,
                label = stringResource(Res.string.queue_shuffle),
                state = stringResource(if (shuffleEnabled) Res.string.shuffle_on else Res.string.shuffle_off),
                active = shuffleEnabled,
                haptic = if (shuffleEnabled) Haptic.ToggleOff else Haptic.ToggleOn,
                onClick = onToggleShuffle,
                modifier = Modifier.weight(1f),
                tapWindowMs = SHUFFLE_TAP_WINDOW_MS,
            )
            QueuePlaybackPill(
                icon = if (repeatMode == RepeatModes.ONE) OchordIcons.QueueRepeatOne else OchordIcons.QueueRepeat,
                label = stringResource(Res.string.queue_repeat),
                state = when (repeatMode) {
                    RepeatModes.ONE -> stringResource(Res.string.repeat_one)
                    RepeatModes.ALL -> stringResource(Res.string.repeat_all)
                    else -> stringResource(Res.string.repeat_off)
                },
                active = repeatMode != RepeatModes.OFF,
                haptic = when (repeatMode) {
                    RepeatModes.OFF -> Haptic.ToggleOn
                    RepeatModes.ONE -> Haptic.ToggleOff
                    else -> Haptic.Select
                },
                onClick = onCycleRepeat,
                modifier = Modifier.weight(1f),
            )
            QueuePlaybackPill(
                icon = OchordIcons.Infinity,
                label = stringResource(Res.string.autoplay),
                state = stringResource(if (autoplayEnabled) Res.string.autoplay_on else Res.string.autoplay_off),
                active = autoplayEnabled,
                haptic = if (autoplayEnabled) Haptic.ToggleOff else Haptic.ToggleOn,
                onClick = onToggleAutoplay,
                modifier = Modifier.weight(1f),
                tapWindowMs = AUTOPLAY_TAP_WINDOW_MS,
            )
        }
    }
}

@Composable
private fun QueuePlaybackPill(
    icon: ImageVector,
    label: String,
    state: String,
    active: Boolean,
    haptic: Haptic,
    onClick: () -> Unit,
    modifier: Modifier,
    tapWindowMs: Long = 0L,
    enabled: Boolean = true,
) {
    // Both fills tint the live player backdrop, so they follow its palette and
    // transitions without extracting a second color or introducing a fixed accent.
    val fill by animateColorAsState(Color.White.copy(alpha = if (active) 0.76f else 0.14f), label = "queuePillFill")
    val ink by animateColorAsState(if (active) Color.Black.copy(alpha = 0.9f) else Color.White, label = "queuePillInk")
    val haptics = rememberHaptics()
    val lastTap = remember { mutableLongStateOf(-tapWindowMs) }
    val interaction = remember { MutableInteractionSource() }
    Box(
        modifier = modifier
            .height(48.dp)
            .alpha(if (enabled) 1f else 0.38f)
            .clickable(
                interactionSource = interaction,
                indication = null,
                enabled = enabled,
                role = Role.Button,
            ) {
                val now = uptimeMillis()
                if (now - lastTap.longValue >= tapWindowMs) {
                    lastTap.longValue = now
                    haptics.play(haptic)
                    onClick()
                }
            }
            .semantics {
                contentDescription = label
                stateDescription = state
            },
        contentAlignment = Alignment.Center,
    ) {
        // Keep the full touch target; center and clip press feedback to the slimmer capsule.
        Box(
            modifier = Modifier.fillMaxWidth()
                .height(36.dp)
                .clip(CircleShape)
                .background(fill)
                .indication(interaction, ripple(bounded = false, color = ink)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(icon, contentDescription = null, tint = ink, modifier = Modifier.size(24.dp))
        }
    }
}

/** How much more of the ink [CircleGlyph]'s disc takes than its plain white — 0.45 at rest, 0.85 lit. */
private const val CIRCLE_DISC_DODGE_GAIN = 2.5f

/** The star and ⋯ discs' fill at rest. */
private const val CIRCLE_DISC_ALPHA = 0.18f

/**
 * The lyrics, output and queue glyphs, and the volume bar's speakers, dodged
 * harder than the rest of the chrome: a thin glyph shows far less of a blend
 * than a filled disc does, and at the usual strength they read as dim on any
 * cover that isn't already bright. More of the cover's own colour, not more
 * white. False puts them back as they were.
 */
private const val BOTTOM_ROW_BRIGHT = true

/**
 * The bottom row's ink: solid, and a lighter grey than [VibrantChromeInk] for
 * a dodge of about 3x rather than 2.5x. Short of the 3.4x that flattened
 * bright, saturated covers to one loud colour.
 */
private val BrightChromeInk = Color(0xFFAAAAAA)

/**
 * The timestamps and the quality badge between them dodged as the bottom row's
 * glyphs are, rather than added in white. False puts them back.
 */
private const val SCRUBBER_LABELS_DODGED = true

/** The volume bar's two speakers and secondary blended player ink. */
@Composable
@ReadOnlyComposable
internal fun brightRowInk(): Color = when {
    !BOTTOM_ROW_BRIGHT -> VibrantChromeInk
    LocalChromeSoftened.current -> SoftenedChromeInk
    else -> BrightChromeInk
}

/** [BrightChromeInk] a touch down, about 2.75x, for [LocalChromeSoftened]. */
private val SoftenedChromeInk = Color(0xFFA2A2A2)

private fun Modifier.brightRowChrome(chrome: Boolean): Modifier = vibrantChrome(chrome)

/**
 * The seek and volume bars dodged as the bottom row's glyphs are, rather than
 * laid over the cover in white. False puts them back.
 */
private const val SLIDERS_DODGED = true

/**
 * The bars' ink: a shade lighter than the bottom row's, for about 3.2x. A bar
 * is a thin line too, and at the glyphs' strength it read as dim.
 */
private val SliderChromeInk = Color(0xFFB0B0B0)

/** [SliderChromeInk] a touch down, about 2.9x, for [LocalChromeSoftened]. */
private val SoftenedSliderInk = Color(0xFFA8A8A8)

@Composable
@ReadOnlyComposable
private fun sliderChromeInk(): Color =
    if (LocalChromeSoftened.current) SoftenedSliderInk else SliderChromeInk

/** The unplayed track's share of [SliderChromeInk]. */
private const val SLIDER_TRACK_ALPHA = 0.6f

/** Played, unplayed and the Automix window, in the bars' ink. */
private data class SliderInk(val active: Color, val inactive: Color, val marker: Color)

/** Null where the bars are drawn as they always were. */
@Composable
private fun sliderInk(): SliderInk? =
    if (LocalPlayerChrome.current && SLIDERS_DODGED) {
        SliderInk(
            active = sliderChromeInk(),
            // Enough of the cover to read as track, well short of the played part.
            inactive = sliderChromeInk().copy(alpha = SLIDER_TRACK_ALPHA),
            marker = sliderChromeInk().copy(alpha = 0.75f),
        )
    } else {
        null
    }

/**
 * Circular hit target used for the track menu and the like control.
 *
 * [showDisc] controls the optional disc and rim without changing the hit target.
 */
@Composable
internal fun CircleGlyph(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    active: Boolean = false,
    haptic: Haptic = Haptic.Tap,
    modifier: Modifier = Modifier,
    showDisc: Boolean = true,
    iconSize: androidx.compose.ui.unit.Dp = 19.dp,
) {
    val haptics = rememberHaptics()
    val discAlpha by animateFloatAsState(
        targetValue = if (active) 0.24f else CIRCLE_DISC_ALPHA,
        label = "glyphDisc",
    )
    val chrome = LocalPlayerChrome.current
    Box(
        modifier = modifier
            .size(34.dp)
            .clip(CircleShape)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
            ) {
                haptics.play(haptic)
                onClick()
            },
        contentAlignment = Alignment.Center,
    ) {
        if (showDisc) {
            // Flat, borderless circular translucent backdrop (no stroke or
            // glossy rim). Under additiveChrome it absorbs the live moving
            // canvas hue cleanly; with Blend off it stays unblended translucent white.
            Box(
                Modifier
                    .matchParentSize()
                    .additiveChrome(chrome)
                    .background(Color.White.copy(alpha = discAlpha), CircleShape),
            )
        }
        Crossfade(
            targetState = icon,
            animationSpec = tween(durationMillis = 180),
            label = "playerMenuGlyph",
            modifier = Modifier.additiveChrome(chrome),
        ) { glyph ->
            Icon(
                imageVector = glyph,
                contentDescription = contentDescription,
                tint = Color.White.copy(alpha = if (chrome) CHROME_PRIMARY_ALPHA else 1f),
                modifier = Modifier.size(iconSize),
            )
        }
    }
}

/**
 * The star and ⋯ discs' fill at [alpha]: under the blend, the ink at a few
 * times that strength, since a dodge laid on this thinly is next to nothing.
 */
private fun discFill(chrome: Boolean, alpha: Float = CIRCLE_DISC_ALPHA): Color =
    if (chrome) {
        VibrantChromeInk.copy(alpha = (alpha * CIRCLE_DISC_DODGE_GAIN).coerceAtMost(1f))
    } else {
        Color.White.copy(alpha = alpha)
    }

/**
 * Whether an AutoMix transition is armed or mixing. The glass goes flat for it, as it
 * does under a drawer: re-blurring a playing Canvas (and, while armed, a standby
 * decoder warming up behind it) every frame cost the GPU most of its frame budget
 * through the handover. Read in composition, but only changes at the phase edges.
 */
@Composable
internal fun rememberAutoMixFrostHold(): () -> Boolean = { false }

/**
 * Glass's body: the ⋯ menu's frost, blurring the player live under a thin
 * charcoal slab. [flat] (dynamic blur reduced, or a drawer or the ⋯ menu up
 * over it, which blur the player live themselves) and a missing [hazeState]
 * draw the slab alone, thicker, and blur nothing.
 */
internal fun Modifier.glassFrost(hazeState: HazeState?, flat: Boolean): Modifier =
    if (flat || hazeState == null) {
        background(MenuFrostDark.copy(alpha = GLASS_FLAT_ALPHA))
    } else {
        liveMenuFrost(hazeState, MenuFrostDark, alpha = GLASS_SLAB_ALPHA)
    }

/**
 * Glass's edge: a hairline rim, brighter along the top where the light would
 * catch it. One rim for the Best Part pill and the star and ⋯ discs, so they
 * read as the same material.
 */
internal fun Modifier.glassRim(shape: Shape): Modifier = border(
    width = 1.dp,
    brush = Brush.verticalGradient(
        0f to Color.White.copy(alpha = 0.42f),
        1f to Color.White.copy(alpha = 0.14f),
    ),
    shape = shape,
)

/**
 * Transport / bottom glyphs. The circular clip belongs on the touch target,
 * never on the [Icon] — clipping the icon itself shaves the corners off wide
 * glyphs like fast-forward and the queue list.
 */
@Composable
private fun TransportGlyph(
    icon: DrawableResource,
    contentDescription: String,
    size: androidx.compose.ui.unit.Dp,
    touchSize: androidx.compose.ui.unit.Dp = size,
    onClick: () -> Unit,
    enabled: Boolean = true,
    haptic: Haptic = Haptic.Tap,
    /** Vertical squash of the glyph alone; its width and touch box are untouched. */
    heightScale: Float = 1f,
    skipMotion: PlayerSkipMotion? = null,
    skipPrevious: Boolean = false,
    playPauseMotion: ExpandedPlayPauseMotion? = null,
) {
    val haptics = rememberHaptics()
    val interactionSource = remember { MutableInteractionSource() }
    val chrome = LocalPlayerChrome.current
    // Full opacity when Blend is disabled; slightly dropped under additiveChrome
    // so transport glyphs absorb the live canvas hue while remaining crisp on dark frames.
    val glyphTint = Color.White.copy(alpha = if (chrome) CHROME_PRIMARY_ALPHA else 1f)
    Box(
        modifier = Modifier
            .size(touchSize)
            .then(
                if (skipMotion != null) Modifier.playerSkipPressCircle(
                    motion = skipMotion,
                    interactionSource = interactionSource,
                    enabled = enabled,
                    tint = Color.White,
                    glyphSize = size,
                    diameter = PLAYER_PRESS_CIRCLE_DIAMETER,
                ) else if (playPauseMotion != null) Modifier.expandedPlayPausePressCircle(
                    motion = playPauseMotion,
                    interactionSource = interactionSource,
                    tint = Color.White,
                    glyphSize = size,
                    diameter = PLAYER_PRESS_CIRCLE_DIAMETER,
                ) else Modifier,
            )
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                enabled = enabled,
            ) {
                haptics.play(haptic)
                skipMotion?.onTap()
                playPauseMotion?.onTap()
                onClick()
            },
        contentAlignment = Alignment.Center,
    ) {
        if (skipMotion != null) {
            PlayerSkipGlyph(
                motion = skipMotion,
                contentDescription = contentDescription,
                tint = glyphTint,
                modifier = Modifier
                    .size(size)
                    .then(if (heightScale != 1f) Modifier.graphicsLayer { scaleY = heightScale } else Modifier)
                    .additiveChrome(chrome),
                previous = skipPrevious,
            )
        } else if (playPauseMotion != null) {
            ExpandedPlayPauseGlyph(
                motion = playPauseMotion,
                interactionSource = interactionSource,
                playPainter = painterResource(Res.drawable.ic_player_play),
                pausePainter = painterResource(Res.drawable.ic_player_pause),
                contentDescription = contentDescription,
                tint = glyphTint,
                modifier = Modifier
                    .size(size)
                    .additiveChrome(chrome),
            )
        } else {
            Icon(
                painter = painterResource(icon),
                contentDescription = contentDescription,
                tint = glyphTint,
                modifier = Modifier
                    .size(size)
                    .then(if (heightScale != 1f) Modifier.graphicsLayer { scaleY = heightScale } else Modifier)
                    .additiveChrome(chrome),
            )
        }
    }
}

/** The skip glyphs' width, and their touch box, beside the larger play button. */
private val PLAYER_SKIP_ICON_SIZE = 53.dp
private val PLAYER_SKIP_TOUCH_SIZE = 53.dp

/** Draw-only diameter shared by expanded playback controls; hit targets stay unchanged. */
private val PLAYER_PRESS_CIRCLE_DIAMETER = 60.dp

/**
 * The skip glyphs are drawn a little flatter than they are wide, so the pair
 * reads lower and longer next to the play button without losing any width.
 */
private const val PLAYER_SKIP_HEIGHT_SCALE = 0.85f

private val BOTTOM_ACTION_SIZE = 48.dp

/** What the lyrics and queue glyphs are drawn at inside [BOTTOM_ACTION_SIZE]. */
private val BOTTOM_ICON_SIZE = 25.dp

private val BOTTOM_ACTIVE_TILE_SIZE = 35.dp
private val BOTTOM_ACTIVE_TILE_CORNER = 7.dp
private const val BOTTOM_ACTIVE_TILE_ALPHA = 0.62f

private data class PartyBadge(
    val inParty: Boolean,
    val members: Int,
)

private fun PartyUi.badge(): PartyBadge = PartyBadge(
    inParty = inParty,
    members = members.size,
)

/**
 * Whether the host has taken control of the party this device is listening in.
 *
 * Same `distinctUntilChanged` treatment as [rememberPartyBadge], and for the
 * same reason: this answer changes about twice a party, while the state it is
 * read from is replaced every few seconds.
 *
 * @see ListenTogether.State.controlsLocked
 */
@Composable
internal fun rememberControlsLocked(): Boolean {
    val locked = remember {
        PlayerPlatform.host.party.map { it.controlsLocked }.distinctUntilChanged()
    }
    return locked
        .collectAsStateWithLifecycle(initialValue = PlayerPlatform.host.party.value.controlsLocked)
        .value
}

/**
 * [PartyBadge] as it changes, and only when it actually does.
 *
 * `distinctUntilChanged` is the point of this: the party's own state is
 * replaced on every heartbeat and every position report, none of which move any
 * of these fields.
 */
@Composable
private fun rememberPartyBadge(): PartyBadge {
    val badges = remember {
        PlayerPlatform.host.party.map { it.badge() }.distinctUntilChanged()
    }
    return badges
        .collectAsStateWithLifecycle(initialValue = PlayerPlatform.host.party.value.badge())
        .value
}

@Composable
private fun BottomGlyph(
    icon: ImageVector?,
    contentDescription: String,
    onClick: () -> Unit,
    highlighted: Boolean = false,
    haptic: Haptic = Haptic.Tap,
    label: String? = null,
    iconSize: Dp = BOTTOM_ICON_SIZE,
    /**
     * Shortest gap between taps that both reach [onClick]. A tap inside the
     * window of the last one is dropped whole — haptic included, so a swallowed
     * tap doesn't buzz as though something happened. The default lets every tap
     * through: only the glyphs whose work is too heavy to repeat at finger speed
     * ask for a window.
     */
    tapWindowMs: Long = 0L,
    /** Dodged rather than added, for the bottom row's glyphs — see [vibrantChrome]. */
    vibrant: Boolean = false,
    statusDescription: String? = null,
    blendInParent: Boolean = false,
) {
    val haptics = rememberHaptics()
    // Read only from the click handler, never during composition, so writing it
    // costs no recomposition. Starts a full window in the past so the first tap
    // is never the one that gets swallowed.
    val lastTap = remember { mutableLongStateOf(-tapWindowMs) }
    val tileChrome = LocalPlayerChrome.current
    // The lit tile dodged like the glyphs around it, so lyrics or the queue
    // being up reads in the cover's colour rather than as a white patch.
    val tileDodged = tileChrome && vibrant && BOTTOM_ROW_BRIGHT
    val tileColor = if (tileDodged) brightRowInk() else chromeWhite(BOTTOM_ACTIVE_TILE_ALPHA)
    Box(
        modifier = Modifier
            .size(BOTTOM_ACTION_SIZE)
            // Lit: a rounded tile with the glyph cut out of it, the
            // artwork showing through. The glyph is drawn first and the tile over
            // it with SrcOut, which keeps the tile only where the glyph is not.
            // Offscreen only while lit, so an unlit glyph costs no extra layer.
            // A local blend isolates the tile; a shared blend needs a separate
            // cut-out layer so SrcOut never sees the repeat badge.
            .then(
                if (highlighted) {
                    (
                        when {
                            !blendInParent && tileDodged -> Modifier.vibrantChrome(true)
                            !blendInParent && tileChrome -> Modifier.additiveChrome(true)
                            else -> Modifier.graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
                        }
                    )
                        .drawWithContent {
                            drawContent()
                            val side = BOTTOM_ACTIVE_TILE_SIZE.toPx()
                            val corner = BOTTOM_ACTIVE_TILE_CORNER.toPx()
                            drawRoundRect(
                                color = tileColor,
                                topLeft = Offset((size.width - side) / 2f, (size.height - side) / 2f),
                                size = Size(side, side),
                                cornerRadius = CornerRadius(corner, corner),
                                blendMode = BlendMode.SrcOut,
                            )
                        }
                } else {
                    Modifier
                },
            )
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
            ) {
                val now = uptimeMillis()
                if (now - lastTap.longValue >= tapWindowMs) {
                    lastTap.longValue = now
                    haptics.play(haptic)
                    onClick()
                }
            }
            .semantics {
                this.contentDescription = contentDescription
                if (statusDescription != null) stateDescription = statusDescription
            },
        contentAlignment = Alignment.Center,
    ) {
        // Not while lit: the tile's cut-out needs the glyph drawn plainly in the
        // layer above, which is blended as a whole.
        val chrome = LocalPlayerChrome.current && !highlighted
        val tint = when {
            vibrant && chrome -> brightRowInk()
            highlighted -> Color.White
            else -> chromeWhite(0.75f)
        }
        val glyphChrome = when {
            blendInParent -> Modifier
            vibrant -> Modifier.vibrantChrome(chrome)
            else -> Modifier.additiveChrome(chrome)
        }
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = tint,
                modifier = Modifier.size(iconSize).then(glyphChrome),
            )
        } else if (label != null) {
            Text(
                text = label,
                color = tint,
                fontSize = 19.sp,
                fontWeight = FontWeight.Bold,
                modifier = glyphChrome,
            )
        }
    }
}

/** A credit that links somewhere, when [browseId] is known. */
internal fun Modifier.opensPage(browseId: String?, onOpen: (String) -> Unit): Modifier =
    if (browseId == null) {
        this
    } else {
        clip(LinkPressShape).clickable { onOpen(browseId) }
    }

/**
 * The press shape of anything in the player that links somewhere.
 *
 * Shared with [opensPage] so a credited name inside the artist line and a whole
 * title row above it answer a finger the same way, rather than one drawing a
 * rounded ripple and the other a square one.
 */
private val LinkPressShape = RoundedCornerShape(6.dp)

/** How fast the title/artist marquee crawls — unhurried, not a ticker. */
private const val MARQUEE_DP_PER_SEC = 26f

/** Clear air between the tail of the line and the copy chasing it round. */
private val MARQUEE_GAP = 48.dp

/** How long a line sits back at its start before the next pass — the "5 seconds" rest. */
private const val MARQUEE_REST_MS = 5_000L

/** Artist's head start is ceded to the title when both are scrolling, so they don't start as one block. */
internal const val MARQUEE_ARTIST_STAGGER_MS = 3_000L

/**
 * A single line of text that scrolls in place, only when it is too long for
 * [modifier]'s width to show in full.
 *
 * Idle text never animates — the scroll only kicks in once measurement proves
 * an ellipsis would otherwise be needed. When it does, the line is drawn twice
 * with [MARQUEE_GAP] between the copies and the pair is crawled leftwards by
 * exactly one copy-plus-gap: the trailing copy chases the leading one in from
 * the right and lands precisely where it started, so the offset reset at the
 * end of the pass falls under a copy already in position and cannot be seen.
 * The line therefore only ever travels one way — right to left, round and back
 * to its resting place — rather than bouncing back the way it came.
 *
 * A pass is: wait [startDelayMillis] (used to stagger the artist line behind
 * the title), crawl one full loop, then rest [MARQUEE_REST_MS] at the start
 * before going again. [onOverflowChange] reports whether this line is scrolling
 * at all, so a sibling line can decide whether it needs to stagger behind it.
 *
 * A line too long for its width fades out at its end rather than stopping at
 * a hard edge, as Apple's does, and once it is crawling at its start too — see
 * [marqueeFade]. [leading] and [trailing] sit either side of the line,
 * outside the crawl — the explicit badge goes before the title.
 *
 * With [enabled] false the line holds still at its start — no copies, no
 * animation, nothing left running off screen — and only fades at its end.
 */
@Composable
internal fun MarqueeText(
    text: String,
    style: TextStyle,
    color: Color,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    startDelayMillis: Long = 0L,
    leading: (@Composable () -> Unit)? = null,
    trailing: (@Composable () -> Unit)? = null,
    onOverflowChange: (Boolean) -> Unit = {},
) {
    val density = LocalDensity.current
    val textMeasurer = rememberTextMeasurer()
    Row(modifier = modifier, verticalAlignment = Alignment.CenterVertically) {
        if (leading != null) {
            leading()
            Spacer(Modifier.width(6.dp))
        }
        BoxWithConstraints(Modifier.weight(1f, fill = false).clipToBounds()) {
            val maxWidthPx = constraints.maxWidth
            val layout = remember(text, style, maxWidthPx) {
                textMeasurer.measure(text = text, style = style, maxLines = 1, softWrap = false)
            }
            val overflowing = layout.size.width > maxWidthPx
            val crawls = enabled && overflowing
            LaunchedEffect(crawls) { onOverflowChange(crawls) }

            // One whole copy plus the gap behind it: that is the distance at
            // which the second copy is sitting exactly where the first was.
            val travelPx = if (crawls) {
                layout.size.width + with(density) { MARQUEE_GAP.roundToPx() }
            } else {
                0
            }

            val offsetX = remember { Animatable(0f) }
            LaunchedEffect(text, travelPx, startDelayMillis) {
                offsetX.snapTo(0f)
                if (travelPx <= 0) return@LaunchedEffect
                val pxPerMs = with(density) { MARQUEE_DP_PER_SEC.dp.toPx() } / 1000f
                val scrollMs = (travelPx / pxPerMs).roundToInt().coerceAtLeast(400)
                delay(startDelayMillis)
                while (true) {
                    offsetX.animateTo(-travelPx.toFloat(), tween(scrollMs, easing = LinearEasing))
                    // Invisible: the trailing copy has arrived at the leading
                    // one's starting mark, so the line is already back where
                    // this puts it.
                    offsetX.snapTo(0f)
                    delay(MARQUEE_REST_MS)
                }
            }

            Row(
                // Measured unbounded so the copies actually lay out at their
                // full width, wider than the clipped box around them — bounded,
                // the text is truncated during its own measurement and sliding
                // it sideways just moves an already-cut string.
                modifier = Modifier
                    .marqueeFade(overflowing, travelPx) { offsetX.value }
                    .wrapContentWidth(align = Alignment.Start, unbounded = true)
                    .offset { IntOffset(offsetX.value.roundToInt(), 0) },
                verticalAlignment = Alignment.CenterVertically,
            ) {
                MarqueeLine(text = text, style = style, color = color)
                if (crawls) {
                    Spacer(Modifier.width(MARQUEE_GAP))
                    MarqueeLine(text = text, style = style, color = color)
                }
            }
        }
        if (trailing != null) {
            Spacer(Modifier.width(6.dp))
            trailing()
        }
    }
}

/**
 * A marquee line's fades, where it [overflows] its box: out at its end always,
 * and at its start while it is away from its resting place — in over the first
 * fade's width of a pass of [travelPx] and back out over the last, by when the
 * copy chasing it has arrived where it started. [offset] is read as it draws.
 */
private fun Modifier.marqueeFade(overflows: Boolean, travelPx: Int, offset: () -> Float): Modifier =
    if (!overflows) {
        this
    } else {
        composed {
            val fadePx = with(LocalDensity.current) { LINE_FADE.toPx() }
            fadingEdges(
                LINE_FADE,
                start = {
                    val moved = -offset()
                    minOf(moved, travelPx - moved) / fadePx
                },
                end = { 1f },
            )
        }
    }

/** One copy of a marquee's line, laid out at its full width rather than clipped. */
@Composable
private fun MarqueeLine(text: String, style: TextStyle, color: Color) {
    Text(
        text = text,
        style = style,
        color = color,
        maxLines = 1,
        softWrap = false,
        overflow = TextOverflow.Clip,
    )
}

/**
 * The artist line: [MarqueeText] again, with every credited name in it tappable.
 *
 * ## Why not a scrolling row of links
 *
 * It was tried, and it is the obvious thing to reach for. It cannot be made to
 * work: a scroll state has to mutate to move the text, and every mutation
 * cancels whatever the finger was doing. With the crawl advancing the row every
 * frame, a tap that landed was a tap on whatever name the crawl had moved a name
 * into the finger's place — tapping "Blacha 2115" opened "Bedoes 2115". The
 * crawl also ran a scroll mutation per frame, which is what stopped a drag from
 * ever holding the row still.
 *
 * [MarqueeText] has neither problem, because it never scrolls anything. It
 * measures the string, draws it twice, and slides the pair with an
 * `Animatable` — no scroll state, no pointer interaction, and a tap lands on the
 * name that is under it. So this is that component, unchanged in every respect
 * that can be seen: same measurement, same clip, same two copies with the same
 * gap, same travel, same pace, same rest, same stagger, same ellipsis-free
 * clipping.
 *
 * The only difference is inside the copies, where the single line of text is now
 * the stretches [creditSegments] cut it into. The stretches are laid out back to
 * back with no gap of their own, so the line measures and draws the same; only
 * the stretches that are credited carry a tap target, and a credit with no
 * channel behind it carries none.
 */
@Composable
internal fun ArtistCreditsMarquee(
    /** The credit line as the source spelled it — this is what gets drawn. */
    text: String,
    credits: List<ArtistCredit>,
    style: TextStyle,
    color: Color,
    onOpenArtist: (browseId: String?, name: String) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    startDelayMillis: Long = 0L,
) {
    val density = LocalDensity.current
    val textMeasurer = rememberTextMeasurer()
    val segments = remember(text, credits) { creditSegments(text, credits) }

    Row(modifier = modifier, verticalAlignment = Alignment.CenterVertically) {
        BoxWithConstraints(Modifier.weight(1f, fill = false).clipToBounds()) {
            val maxWidthPx = constraints.maxWidth
            // Measured as one string, exactly as the single-line version measured
            // it, so the line starts crawling at the same moment and travels the
            // same distance.
            val layout = remember(text, style, maxWidthPx) {
                textMeasurer.measure(text = text, style = style, maxLines = 1, softWrap = false)
            }
            val overflowing = layout.size.width > maxWidthPx
            val crawls = enabled && overflowing
            val travelPx = if (crawls) {
                layout.size.width + with(density) { MARQUEE_GAP.roundToPx() }
            } else {
                0
            }

            val offsetX = remember { Animatable(0f) }
            LaunchedEffect(text, travelPx, startDelayMillis) {
                offsetX.snapTo(0f)
                if (travelPx <= 0) return@LaunchedEffect
                val pxPerMs = with(density) { MARQUEE_DP_PER_SEC.dp.toPx() } / 1000f
                val scrollMs = (travelPx / pxPerMs).roundToInt().coerceAtLeast(400)
                delay(startDelayMillis)
                while (true) {
                    offsetX.animateTo(-travelPx.toFloat(), tween(scrollMs, easing = LinearEasing))
                    // Invisible, for the reason the single-line version's is: the
                    // trailing copy has arrived where the leading one started.
                    offsetX.snapTo(0f)
                    delay(MARQUEE_REST_MS)
                }
            }

            Row(
                modifier = Modifier
                    .marqueeFade(overflowing, travelPx) { offsetX.value }
                    .wrapContentWidth(align = Alignment.Start, unbounded = true)
                    .offset { IntOffset(offsetX.value.roundToInt(), 0) },
                verticalAlignment = Alignment.CenterVertically,
            ) {
                CreditLine(segments = segments, style = style, color = color, onOpenArtist = onOpenArtist)
                if (crawls) {
                    Spacer(Modifier.width(MARQUEE_GAP))
                    CreditLine(segments = segments, style = style, color = color, onOpenArtist = onOpenArtist)
                }
            }
        }
    }
}

/**
 * One copy of the credit line: its stretches laid end to end, each credited one
 * tappable.
 *
 * No padding and no gap around a name, because any air of the project's own
 * would be air the single-line version never had — a name's tap target is its
 * glyphs, which is what the title above it does too.
 */
@Composable
private fun CreditLine(
    segments: List<CreditSegment>,
    style: TextStyle,
    color: Color,
    onOpenArtist: (browseId: String?, name: String) -> Unit,
) {
    segments.forEach { segment ->
        val credit = segment.credit
        Text(
            text = segment.text,
            style = style,
            color = color,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Clip,
            modifier = if (credit == null) {
                Modifier
            } else {
                Modifier
                    // The same shape a whole linked row presses with, so a name
                    // answers a finger the way the title above it does.
                    .clip(LinkPressShape)
                    // Tappable even with no channel behind it. YouTube links the
                    // credited artists inconsistently — the same album leaves
                    // one name linked and another not — so a name without an id
                    // is a name the reader still expects to be able to open, and
                    // the host resolves it by asking for that exact name and
                    // opening only what answers to it exactly.
                    .clickable { onOpenArtist(credit.browseId, credit.name) }
            },
        )
    }
}

/**
 * Measure a child wider than its slot by [gutter] on each side and place it back
 * over that margin, still reporting the original width to the parent.
 *
 * The lists are the only things in the player you can scroll, and the side
 * padding left a strip of bare sheet down each edge. A finger that drifted into
 * one scrolled nothing and closed the player instead. Matching content padding
 * puts every row back exactly where it was drawn, so this is invisible.
 */
internal fun Modifier.bleedHorizontally(gutter: Dp): Modifier = layout { measurable, constraints ->
    val extra = gutter.roundToPx() * 2
    val widened = if (constraints.hasBoundedWidth) {
        constraints.copy(
            minWidth = constraints.minWidth + extra,
            maxWidth = constraints.maxWidth + extra,
        )
    } else {
        constraints
    }
    val placeable = measurable.measure(widened)
    val width = (placeable.width - extra).coerceAtLeast(0)
    layout(width, placeable.height) {
        placeable.place(-(placeable.width - width) / 2, 0)
    }
}

private fun formatTime(ms: Long): String {
    if (ms <= 0) return "0:00"
    val minutes = TimeUnit.MILLISECONDS.toMinutes(ms)
    val seconds = TimeUnit.MILLISECONDS.toSeconds(ms) % 60
    return "%d:%02d".format(Locale.ROOT, minutes, seconds)
}

/**
 * The gap between the two timestamps under the seek bar: just the "Lossless"
 * badge when one applies, and nothing otherwise. The stats line that used to
 * fall back to lives inside the sleeve now (see the bottom-centre overlay on
 * the artwork Box above), so there is no tap here to swap it in — the two say
 * the same thing at different resolutions, both read off the stream being
 * decoded rather than off what a source offered to send.
 */
@Composable
private fun LosslessOrStats(
    isLoading: Boolean,
    stillRacing: Boolean,
    losslessRequested: Boolean,
    nerdStats: NerdStats.Snapshot?,
    modifier: Modifier = Modifier,
) {
    var showQualityDialog by remember { mutableStateOf(false) }

    val badgeState = when {
        (stillRacing && nerdStats?.isLossless != true) ||
            (isLoading && losslessRequested && nerdStats == null) -> QualityDialogInfo(
            title = stringResource(Res.string.upgrading_quality),
            subtitle = buildQualityDetailSubtitle(nerdStats, fallback = "Looking for the highest available quality stream"),
            iconPainter = painterResource(Res.drawable.ic_lossless),
            iconSize = Dp.Unspecified,
            animated = false,
            pulsing = true,
        )
        nerdStats?.isLossless == true -> {
            val hiRes = nerdStats.isHiRes
            QualityDialogInfo(
                title = stringResource(if (hiRes) Res.string.hi_res_lossless else Res.string.lossless),
                subtitle = buildQualityDetailSubtitle(
                    nerdStats,
                    fallback = if (hiRes) "24-bit/96 kHz Lossless" else "16-bit/44.1 kHz Lossless",
                ),
                iconPainter = painterResource(Res.drawable.ic_lossless),
                iconSize = Dp.Unspecified,
                animated = true,
                pulsing = false,
            )
        }
        nerdStats?.isDolbyAtmos == true -> QualityDialogInfo(
            title = "Dolby Atmos",
            subtitle = buildQualityDetailSubtitle(nerdStats, fallback = "Spatial audio stream"),
            iconPainter = painterResource(Res.drawable.ic_dolby_atmos),
            iconSize = Dp.Unspecified,
            animated = true,
            pulsing = false,
        )
        nerdStats?.isHiQuality == true -> QualityDialogInfo(
            title = stringResource(Res.string.high_quality),
            subtitle = buildQualityDetailSubtitle(nerdStats, fallback = "High-bitrate lossy stream"),
            iconPainter = rememberVectorPainter(Icons.Rounded.Headphones),
            iconSize = 10.5.dp,
            animated = false,
            pulsing = false,
        )
        else -> null
    }

    if (badgeState != null) {
        LosslessLabel(
            text = badgeState.title,
            animated = badgeState.animated,
            iconPainter = badgeState.iconPainter,
            pulsing = badgeState.pulsing,
            iconSize = badgeState.iconSize,
            onClick = { showQualityDialog = true },
            modifier = modifier,
        )
    } else {
        Spacer(modifier = modifier.height(34.dp))
    }

    if (showQualityDialog && badgeState != null) {
        AudioQualityInfoDialog(
            info = badgeState,
            onOpenSettings = {
                showQualityDialog = false
                com.music.ochord.ui.components.AppMotion.onOpenAudioQualitySettings?.invoke()
            },
            onDismiss = { showQualityDialog = false },
        )
    }
}

private data class QualityDialogInfo(
    val title: String,
    val subtitle: String,
    val iconPainter: Painter,
    val iconSize: Dp,
    val animated: Boolean,
    val pulsing: Boolean,
)

private fun buildQualityDetailSubtitle(stats: NerdStats.Snapshot?, fallback: String): String {
    if (stats == null) return fallback
    val codec = when {
        stats.container?.equals("ALAC", true) == true || stats.mimeType?.contains("alac", true) == true -> "ALAC"
        stats.mimeType?.contains("flac", true) == true -> "FLAC"
        stats.mimeType?.contains("dsd", true) == true -> stats.container?.uppercase(Locale.ROOT) ?: "DSD"
        stats.mimeType?.contains("eac3", true) == true || stats.mimeType?.contains("ec-3", true) == true -> "E-AC-3 JOC"
        stats.mimeType?.contains("ac4", true) == true -> "AC-4"
        stats.mimeType?.contains("opus", true) == true -> "Opus"
        stats.mimeType?.contains("mp4a", true) == true || stats.mimeType?.contains("aac", true) == true -> "AAC"
        stats.mimeType?.contains("mpeg", true) == true -> "MP3"
        stats.mimeType?.contains("raw", true) == true -> "PCM"
        else -> stats.mimeType?.substringAfter('/')?.uppercase(Locale.ROOT)
    }
    val rateStr = stats.sampleRateHz?.let { hz ->
        if (hz >= 1_000_000) {
            String.format(Locale.ROOT, "%.4f MHz", hz / 1_000_000.0)
        } else {
            val khz = hz / 1000.0
            if (khz % 1.0 == 0.0) "${khz.toInt()} kHz" else String.format(Locale.ROOT, "%.1f kHz", khz)
        }
    }
    val bitRate = if (stats.bitDepth != null && rateStr != null) {
        "${stats.bitDepth}-bit/$rateStr"
    } else {
        stats.bitDepth?.let { "$it-bit" } ?: rateStr
    }
    return when {
        stats.isLossless && bitRate != null && codec != null -> "$bitRate $codec"
        stats.isLossless && bitRate != null -> bitRate
        stats.isDolbyAtmos && codec != null -> listOfNotNull(codec, stats.bitrateKbps?.let { "$it kbps" }).joinToString(" · ")
        codec != null || stats.bitrateKbps != null || rateStr != null ->
            listOfNotNull(codec, stats.bitrateKbps?.let { "$it kbps" }, rateStr).joinToString(" · ")
        else -> fallback
    }
}

@Composable
private fun AudioQualityInfoDialog(
    info: QualityDialogInfo,
    onOpenSettings: () -> Unit,
    onDismiss: () -> Unit,
) {
    val dark = MaterialTheme.colorScheme.background.luminance() < 0.5f
    val cardColor = if (dark) Color(0xFF1C1C1E) else Color.White
    val fg = if (dark) Color.White else Color.Black
    val muted = if (dark) Color.White.copy(alpha = 0.65f) else Color.Black.copy(alpha = 0.55f)
    val accent = Color(0xFF0A84FF)
    val motionLevel by com.music.ochord.ui.components.AppMotion.level.collectAsStateWithLifecycle()
    val scale = remember { Animatable(0.90f) }
    val alpha = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        scale.animateTo(1f, com.music.ochord.ui.components.AppMotion.popupSpring(motionLevel))
    }
    LaunchedEffect(Unit) {
        alpha.animateTo(1f, com.music.ochord.ui.components.AppMotion.enterTween(motionLevel))
    }
    androidx.compose.ui.window.Dialog(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .graphicsLayer {
                    scaleX = scale.value
                    scaleY = scale.value
                    this.alpha = alpha.value
                }
                .clip(RoundedCornerShape(24.dp))
                .then(LocalPlayerPanel.current(24.dp, cardColor))
                .padding(horizontal = 24.dp, vertical = 26.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Spacer(Modifier.height(6.dp))
            Icon(
                painter = info.iconPainter,
                contentDescription = info.title,
                tint = fg,
                modifier = if (info.iconSize.isSpecified) Modifier.size(56.dp) else Modifier.height(52.dp),
            )
            Spacer(Modifier.height(16.dp))
            Text(
                text = info.title,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                ),
                color = fg,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = info.subtitle,
                style = MaterialTheme.typography.bodyMedium.copy(fontSize = 14.sp),
                color = muted,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(22.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Settings",
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = FontWeight.Medium,
                        fontSize = 15.sp,
                    ),
                    color = accent,
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .clickable(onClick = onOpenSettings)
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = "OK",
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                    ),
                    color = accent,
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .clickable(onClick = onDismiss)
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                )
            }
        }
    }
}

private val QualityBadgeShape = RoundedCornerShape(5.dp)

/**
 * Flat, borderless, adaptive translucent quality badge matching Apple Music
 * across dark, gray, lavender, gold, rose, red, purple, and plum backdrops.
 * Intentionally avoids the Navigation Bar's frosted/glass helper (which adds
 * a glossy edge highlight/rim).
 */
@Composable
private fun LosslessLabel(
    text: String,
    animated: Boolean,
    iconPainter: Painter,
    modifier: Modifier = Modifier,
    /** Fades the whole label in and out, for a state that is still in progress. */
    pulsing: Boolean = false,
    /** Unspecified draws [iconPainter] at its own size. */
    iconSize: Dp = Dp.Unspecified,
    onClick: (() -> Unit)? = null,
) {
    // Only while asked for, and not at all under "Reduce animation": the
    // label then just holds still, which says "waiting" well enough.
    val pulse = if (pulsing) {
        rememberInfiniteTransition(label = "upgradingPulse").animateFloat(
            initialValue = 1f,
            targetValue = UPGRADING_PULSE_LOW,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = UPGRADING_PULSE_MS, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse,
            ),
            label = "upgradingPulseAlpha",
        )
    } else {
        null
    }
    val chrome = LocalPlayerChrome.current
    val badgeOpacity by PlayerSettings.qualityBadgeOpacity.collectAsStateWithLifecycle()
    val badgeFill = Color.White.copy(alpha = badgeOpacity.coerceIn(0f, 1f))
    val badgeInk = Color.White.copy(alpha = if (chrome) CHROME_PRIMARY_ALPHA else 0.90f)
    val badgeFontSize = 11.5.sp
    val badgeTextStyle = MaterialTheme.typography.labelSmall.copy(
        fontWeight = FontWeight.Medium,
        fontSize = badgeFontSize,
        lineHeight = 14.sp,
    )
    Box(
        modifier = modifier
            .heightIn(min = 34.dp)
            .pointerInput(onClick) {
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    down.consume()
                    val up = waitForUpOrCancellation()
                    if (up != null) {
                        up.consume()
                        onClick?.invoke()
                    }
                }
            },
        contentAlignment = Alignment.Center,
    ) {
        Row(
            // Place additiveChrome outside the pulse layer so both the translucent
            // pill fill and the icon/label absorb the moving backdrop hue cleanly.
            modifier = Modifier
                .additiveChrome(chrome)
                .graphicsLayer {
                    alpha = pulse?.value ?: 1f
                    compositingStrategy = CompositingStrategy.ModulateAlpha
                }
                .heightIn(min = 21.dp)
                .clip(QualityBadgeShape)
                .background(badgeFill)
                .padding(horizontal = 8.dp, vertical = 2.5.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                painter = iconPainter,
                contentDescription = null,
                tint = badgeInk,
                modifier = if (iconSize.isSpecified) {
                    Modifier.size(iconSize)
                } else {
                    Modifier.height(11.dp)
                },
            )
            Spacer(Modifier.width(4.dp))
            if (animated) {
                ShimmerText(
                    text = text,
                    style = badgeTextStyle,
                    baseAlpha = if (chrome) 0.62f else 0.76f,
                    peakAlpha = if (chrome) 0.86f else 0.92f,
                )
            } else {
                Text(
                    text = text,
                    style = badgeTextStyle,
                    color = badgeInk,
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

/**
 * "Lossless", with a highlight band sweeping left to right across it every
 * three seconds — confirmed, not just claimed, so it's worth the shine.
 *
 * The band's width is measured off the text itself via [onSizeChanged]
 * rather than assumed, so the sweep always clears the word fully at both
 * ends instead of being sized for whatever length happened to be typical.
 *
 * [style] and [baseAlpha] default to the quality badge's own look; the output
 * caption under the transport passes its own so the same sweep can run across
 * a differently-sized, centred line without the badge's styling leaking in.
 */
@Composable
private fun ShimmerText(
    text: String,
    modifier: Modifier = Modifier,
    style: TextStyle = MaterialTheme.typography.labelMedium.copy(
        fontWeight = FontWeight.Medium,
        fontSize = (MaterialTheme.typography.labelMedium.fontSize.value + BADGE_SIZE_BUMP).sp,
    ),
    baseAlpha: Float = 0.55f,
    peakAlpha: Float? = null,
) {
    val transition = rememberInfiniteTransition(label = "lossless-shimmer")
    val progress = transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3_000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "lossless-shimmer-progress",
    )
    val tint = Color.White.copy(
        alpha = peakAlpha ?: if (LocalPlayerChrome.current) CHROME_FULL_ALPHA else 1f,
    )
    val baseColor = if (peakAlpha != null) Color.White.copy(alpha = baseAlpha) else chromeWhite(baseAlpha)
    // The glyphs are laid out and drawn once, in the plain tint, and the moving
    // band is painted over them in the draw phase with SrcIn — which keeps the
    // glyphs' coverage and takes the gradient's colour, the same pixels a
    // brush in the text style draws. As a brush the band was part of the
    // style, so every frame of the sweep recomposed the text for the whole
    // length of a lossless track.
    Text(
        text = text,
        style = style,
        color = tint,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        modifier = modifier
            .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
            .drawWithContent {
                drawContent()
                val width = size.width
                val band = width * 0.6f
                val center = -band + progress.value * (width + 2 * band)
                drawRect(
                    brush = Brush.linearGradient(
                        colorStops = arrayOf(0f to baseColor, 0.5f to tint, 1f to baseColor),
                        start = Offset(center - band, 0f),
                        end = Offset(center + band, 0f),
                    ),
                    blendMode = BlendMode.SrcIn,
                )
            },
    )
}

/**
 * "FLAC · 24-bit · 96.0 kHz · 4608 kbps · Stereo" — whichever of those the
 * player has actually reported. A figure it hasn't is dropped rather than
 * filled in, so a short line means little was known, never that something was
 * invented.
 *
 * Bitrate is stated for a lossless stream too, and is the rate its samples
 * decode to — 1411 for 16-bit/44.1kHz, 4608 for 24-bit/96kHz. It is the same
 * figure Tidal, Qobuz and Apple Music print next to a lossless track, and the
 * one a listener can carry from track to track; a FLAC's compressed rate
 * cannot, because it says more about how compressible that recording was than
 * about the copy being played.
 */
@Composable
private fun NerdStats.Snapshot.describe(): String? {
    val parts = buildList {
        codecLabel(mimeType)?.let(::add)
        bitDepth?.let { add(stringResource(Res.string.bit_depth, it)) }
        sampleRateHz?.let { add(NerdStats.megahertzLabel(it) ?: "%.1f kHz".format(Locale.ROOT, it / 1000f)) }
        bitrateKbps?.let { add("$it kbps") }
        channels?.let {
            add(
                when (it) {
                    1 -> stringResource(Res.string.mono)
                    2 -> stringResource(Res.string.stereo)
                    else -> stringResource(Res.string.channel_count, it)
                },
            )
        }
    }
    return parts.joinToString(" · ").takeIf { it.isNotEmpty() }
}

/** The codec under its usual name rather than its MIME type. */
private fun codecLabel(mimeType: String?): String? = when {
    mimeType == null -> null
    mimeType.endsWith("opus") -> "Opus"
    mimeType.endsWith("mp4a-latm") -> "AAC"
    mimeType.endsWith("vorbis") -> "Vorbis"
    mimeType.endsWith("mpeg") -> "MP3"
    mimeType.endsWith("flac") -> "FLAC"
    mimeType.endsWith("alac") -> "ALAC"
    else -> mimeType.substringAfter('/').uppercase(Locale.ROOT)
}
