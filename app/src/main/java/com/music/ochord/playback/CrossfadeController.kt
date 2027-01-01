package com.music.ochord.playback

import android.os.SystemClock
import androidx.annotation.OptIn
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import com.music.ochord.data.listentogether.ListenTogether
import com.music.ochord.data.settings.AppSettings
import com.music.ochord.playback.audio.bitperfect.BitPerfectOutput
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.cos
import kotlin.math.PI
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * Equal-power handoff with a fixed or rhythm-dependent overlap.
 */
@OptIn(UnstableApi::class)
data class DeckHandoff(val outgoing: ExoPlayer, val incoming: ExoPlayer)

@OptIn(UnstableApi::class)
class CrossfadeController(
    private val scope: CoroutineScope,
    private val active: () -> ExoPlayer,
    private val standby: () -> ExoPlayer,
    private val onHandoff: (DeckHandoff) -> Unit,
    private val onArmIncoming: (MediaItem, String?) -> Unit = { _, _ -> },
    private val onBlendHeadroom: (Float) -> Unit = {},
    private val versionSwapActive: () -> Boolean = { false },
    private val onSettled: () -> Unit = {},
    private val nextStreamReady: (MediaItem) -> Boolean = { true },
) {

    private enum class Phase { IDLE, ARMING, FADING }

    private var phase: Phase = Phase.IDLE
    private var watchedPlayer: ExoPlayer? = null
    private var pollJob: Job? = null
    private var lastTransitionEndedAtMs: Long = Long.MIN_VALUE
    private var outgoingPlayer: ExoPlayer? = null
    private var incomingPlayer: ExoPlayer? = null
    private var fadeStartMs: Long = 0L
    private var fadeDurationMs: Long = 0L
    private var fadeBias = 0f
    private var armedMediaId: String? = null
    private var armedNextIndex: Int = C.INDEX_UNSET

    private val listener = object : Player.Listener {
        override fun onIsPlayingChanged(isPlaying: Boolean) {
            if (isPlaying) ensurePolling()
        }

        override fun onMediaItemTransition(mediaItem: MediaItem?, reason: Int) {
            if (reason == Player.MEDIA_ITEM_TRANSITION_REASON_SEEK && phase != Phase.IDLE) {
                cancelTransition()
            }
        }

        override fun onPlaybackStateChanged(playbackState: Int) {
            if (playbackState == Player.STATE_IDLE && phase != Phase.IDLE) {
                cancelTransition()
            }
        }
    }

    init {
        ensurePolling()
    }

    fun start() {
        ensurePolling()
    }

    fun listenTo(player: ExoPlayer) {
        if (watchedPlayer === player) return
        watchedPlayer?.removeListener(listener)
        watchedPlayer = player
        player.addListener(listener)
    }

    fun isTransitioning(): Boolean = phase != Phase.IDLE

    fun msSinceTransition(): Long =
        if (lastTransitionEndedAtMs == Long.MIN_VALUE) Long.MAX_VALUE
        else (SystemClock.elapsedRealtime() - lastTransitionEndedAtMs).coerceAtLeast(0L)

    fun onSkipRequested() {
        if (phase != Phase.IDLE) cancelTransition()
    }

    fun applyPlaybackSpeed(speed: Float) {
        active().setPlaybackSpeed(speed)
        standby().setPlaybackSpeed(speed)
    }

    private fun overlap(player: ExoPlayer, maximum: Long): Long {
        val next = player.nextMediaItemIndex
        if (AppSettings.albumAwareFade.value && next != C.INDEX_UNSET && next == player.currentMediaItemIndex + 1) {
            val first = player.currentMediaItem?.toSong()
            if (first != null && albumSequence(first, player.getMediaItemAt(next).toSong())) return 0
        }
        if (!AppSettings.smartFade.value || player.duration <= 0L) return maximum
        return SmartFade.duration(maximum, player.duration, player.currentMediaItem?.mediaId,
            if (next == C.INDEX_UNSET) null else player.getMediaItemAt(next).mediaId)
    }

    /** When the current track is scheduled to begin its manual crossfade, or null if off. */
    fun plannedTransitionFor(mediaId: String): Long? {
        val crossfadeMs = AppSettings.crossfadeSeconds.value * 1_000L
        if (crossfadeMs <= 0L || BitPerfectOutput.ready.value || ListenTogether.state.value.inParty) return null
        val player = runCatching { active() }.getOrNull() ?: return null
        if (player.currentMediaItem?.mediaId != mediaId) return null
        val duration = player.duration
        val actual = if (phase == Phase.ARMING) fadeDurationMs else overlap(player, crossfadeMs)
        if (duration == C.TIME_UNSET || duration <= actual || actual <= 0) return null
        return duration - actual
    }

    fun release() {
        SmartFade.observe(null)
        pollJob?.cancel()
        pollJob = null
        watchedPlayer?.removeListener(listener)
        watchedPlayer = null
        cancelTransition()
    }

    private fun ensurePolling() {
        if (pollJob?.isActive == true) return
        pollJob = scope.launch {
            while (isActive) {
                tick()
                delay(if (phase == Phase.FADING) FADE_TICK_MS else POLL_TICK_MS)
            }
        }
    }

    private fun tick() {
        val current = runCatching { active() }.getOrNull() ?: return
        SmartFade.observe(if (AppSettings.smartFade.value && current.isPlaying &&
            !BitPerfectOutput.ready.value && !ListenTogether.state.value.inParty)
            current.currentMediaItem?.mediaId else null)
        when (phase) {
            Phase.IDLE -> considerCrossfade(current)
            Phase.ARMING -> tickArming(current)
            Phase.FADING -> tickFading()
        }
    }

    private fun considerCrossfade(current: ExoPlayer) {
        val seconds = AppSettings.crossfadeSeconds.value
        if (seconds <= 0) return
        if (BitPerfectOutput.ready.value || ListenTogether.state.value.inParty) return
        if (versionSwapActive()) return
        if (!current.isPlaying || current.playbackState != Player.STATE_READY) return
        if (current.repeatMode == Player.REPEAT_MODE_ONE) return
        val nextIndex = current.nextMediaItemIndex
        if (nextIndex == C.INDEX_UNSET) return
        val nextItem = current.getMediaItemAt(nextIndex)
        if (!nextStreamReady(nextItem)) return

        val durationMs = current.duration
        if (durationMs == C.TIME_UNSET || durationMs - current.currentPosition > seconds * 1000L + ARM_LEAD_MS) return
        val crossfadeMs = overlap(current, seconds * 1_000L)
        if (crossfadeMs <= 0) return
        if (durationMs == C.TIME_UNSET || durationMs <= crossfadeMs + 1_000L) return
        val remainingMs = durationMs - current.currentPosition
        if (remainingMs > crossfadeMs + ARM_LEAD_MS || remainingMs <= 0L) return

        arm(current, nextIndex, nextItem, crossfadeMs)
    }

    private fun arm(outgoing: ExoPlayer, nextIndex: Int, nextItem: MediaItem, durationMs: Long) {
        val incoming = runCatching { standby() }.getOrNull() ?: return
        val count = outgoing.mediaItemCount
        val items = ArrayList<MediaItem>(count)
        for (i in 0 until count) items.add(outgoing.getMediaItemAt(i))
        val afterNextId = if (nextIndex + 1 < count) items[nextIndex + 1].mediaId else null

        outgoingPlayer = outgoing
        incomingPlayer = incoming
        armedMediaId = nextItem.mediaId
        armedNextIndex = nextIndex
        fadeDurationMs = durationMs
        fadeBias = if (AppSettings.smartFade.value) SmartFade.bias(outgoing.currentMediaItem?.mediaId, nextItem.mediaId) else 0f
        phase = Phase.ARMING

        onArmIncoming(nextItem, afterNextId)
        incoming.playWhenReady = false
        incoming.stop()
        incoming.clearMediaItems()
        incoming.volume = 0f
        incoming.repeatMode = outgoing.repeatMode
        incoming.shuffleModeEnabled = false
        incoming.setPlaybackSpeed(AppSettings.playbackSpeed.value)
        incoming.setMediaItems(items, nextIndex, 0L)
        incoming.prepare()
    }

    private fun tickArming(outgoing: ExoPlayer) {
        val incoming = incomingPlayer ?: return cancelTransition()
        if (AppSettings.crossfadeSeconds.value <= 0 || BitPerfectOutput.ready.value || ListenTogether.state.value.inParty) {
            return cancelTransition()
        }
        if (outgoing !== outgoingPlayer || !outgoing.playWhenReady ||
            outgoing.nextMediaItemIndex != armedNextIndex || armedNextIndex !in 0 until outgoing.mediaItemCount ||
            outgoing.getMediaItemAt(armedNextIndex).mediaId != armedMediaId
        ) return cancelTransition()
        if (!outgoing.isPlaying) return
        val durationMs = outgoing.duration
        if (durationMs == C.TIME_UNSET) return
        val remainingMs = durationMs - outgoing.currentPosition
        if (remainingMs > fadeDurationMs + ARM_LEAD_MS + 1_500L) {
            return cancelTransition()
        }
        if (remainingMs <= fadeDurationMs && incoming.playbackState == Player.STATE_READY) {
            if (AppSettings.smartFade.value) {
                fadeDurationMs = (remainingMs / outgoing.playbackParameters.speed.coerceAtLeast(0.1f))
                    .toLong().coerceIn(1L, AppSettings.crossfadeSeconds.value * 1000L)
            }
            fadeStartMs = SystemClock.elapsedRealtime()
            phase = Phase.FADING
            incoming.volume = 0f
            incoming.playWhenReady = true
            handoffTo(incoming)
        }
    }

    // Derive the retired deck from session ownership instead of passing two
    // interchangeable players through a positional callback.
    internal fun handoffTo(incoming: ExoPlayer) {
        val outgoing = active()
        if (incoming !== standby() || incoming === outgoing) {
            cancelTransition()
            return
        }
        listenTo(incoming)
        onHandoff(DeckHandoff(outgoing = outgoing, incoming = incoming))
    }

    private fun tickFading() {
        val incoming = incomingPlayer ?: return cancelTransition()
        val outgoing = outgoingPlayer ?: return cancelTransition()
        if (!incoming.playWhenReady || incoming.currentMediaItem?.mediaId != armedMediaId) return finish()
        if (!incoming.isPlaying && incoming.playbackState != Player.STATE_BUFFERING) {
            return finish()
        }
        val elapsed = (SystemClock.elapsedRealtime() - fadeStartMs).coerceAtLeast(0L)
        val t = (elapsed.toFloat() / fadeDurationMs.coerceAtLeast(1L)).coerceIn(0f, 1f)
        val angle = crossfadeAngle(t, fadeBias)
        val inGain = sin(angle).toFloat()
        val outGain = cos(angle).toFloat()
        incoming.volume = inGain
        outgoing.volume = outGain
        val trim = (1.0 / sqrt((inGain + outGain).coerceAtLeast(1.0f).toDouble())).toFloat()
        onBlendHeadroom(trim)
        if (t >= 1f) finish()
    }

    private fun finish() {
        val outgoing = outgoingPlayer
        incomingPlayer?.volume = 1f
        outgoing?.apply {
            playWhenReady = false
            stop()
            clearMediaItems()
            volume = 1f
        }
        onBlendHeadroom(1f)
        clearState()
        lastTransitionEndedAtMs = SystemClock.elapsedRealtime()
        onSettled()
    }

    private fun cancelTransition() {
        val incoming = incomingPlayer
        val outgoing = outgoingPlayer
        val wasFading = phase == Phase.FADING
        if (wasFading) {
            incoming?.volume = 1f
            outgoing?.apply {
                playWhenReady = false
                stop()
                clearMediaItems()
                volume = 1f
            }
        } else {
            incoming?.apply {
                playWhenReady = false
                stop()
                clearMediaItems()
                volume = 1f
            }
            outgoing?.volume = 1f
        }
        onBlendHeadroom(1f)
        clearState()
        onSettled()
    }

    private fun clearState() {
        phase = Phase.IDLE
        outgoingPlayer = null
        incomingPlayer = null
        armedMediaId = null
        armedNextIndex = C.INDEX_UNSET
        fadeDurationMs = 0L
        fadeStartMs = 0L
    }

    private companion object {
        const val POLL_TICK_MS = 250L
        const val FADE_TICK_MS = 24L
        const val ARM_LEAD_MS = 2_500L
    }
}

internal fun crossfadeAngle(t: Float, bias: Float): Double =
    SmartFade.progress(t.coerceIn(0f, 1f), bias) * (PI / 2.0)
