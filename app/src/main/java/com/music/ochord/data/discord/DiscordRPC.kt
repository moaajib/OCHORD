package com.music.ochord.data.discord

import android.content.Context
import com.music.ochord.R
import com.music.ochord.data.model.Song
import com.music.ochord.data.model.artworkAt
import com.music.ochord.data.model.youTubeThumbnailFallback

import java.util.Locale

class DiscordRPC(private val context: Context) {
    private var closed = false
    suspend fun close() = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Main.immediate) {
        if (!closed) SocialSdk.clearCard()
    }
    suspend fun closeRPC() = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Main.immediate) {
        closed = true
    }

    suspend fun updateSong(
        song: Song,
        currentPlaybackTimeMillis: Long,
        durationMillis: Long,
        playbackSpeed: Float = 1.0f,
        useDetails: Boolean = false,

        button1Text: String = "",
        button1Visible: Boolean = true,
        button2Text: String = "",
        button2Visible: Boolean = true,
        activityType: String = "listening",
        activityName: String = "",
        audioQuality: String? = null,
    ) = runCatching {
        val currentTime = System.currentTimeMillis()

        val adjustedPlaybackTime = (currentPlaybackTimeMillis / playbackSpeed).toLong()
        val calculatedStartTime = currentTime - adjustedPlaybackTime

        val songTitleWithRate = if (playbackSpeed != 1.0f) {
            "${song.title} [${String.format(Locale.ROOT, "%.2fx", playbackSpeed)}]"
        } else {
            song.title
        }

        val remainingDuration = durationMillis - currentPlaybackTimeMillis
        val adjustedRemainingDuration = (remainingDuration / playbackSpeed).toLong()

        val buttonsList = mutableListOf<Pair<String, String>>()
        if (button1Visible) {
            val resolvedText = buttonLabel(button1Text, DEFAULT_BUTTON_1, song)
            buttonsList.add(resolvedText to watchUrl(song))
        }
        if (button2Visible && PROJECT_URL.isNotBlank()) {
            val resolvedText = buttonLabel(button2Text, DEFAULT_BUTTON_2, song)
            buttonsList.add(resolvedText to PROJECT_URL)
        }
        val type = when (activityType) {
            "playing" -> 0
            "watching" -> 3
            "competing" -> 5
            else -> 2
        }
        val art = song.artworkAt(ART_PX)?.let { youTubeThumbnailFallback(it) ?: it }
            ?.takeIf { it.startsWith("https://") && it.length <= 256 }.orEmpty()
        val fields = listOf(activityName.ifEmpty { appName() }, songTitleWithRate, song.artist)
            .map { it.take(128) } + listOf(watchUrl(song), art, audioQuality.orEmpty().take(128)) +
            List(2) { buttonsList.getOrNull(it) ?: ("" to "") }.flatMap { listOf(it.first, it.second) }
        kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Main.immediate) {
            if (!closed) SocialSdk.publish(fields, calculatedStartTime,
                if (durationMillis > 0) currentTime + adjustedRemainingDuration else 0, useDetails, type)
        }
    }

    /**
     * The name Discord puts after "Listening to". Taken from the app's own
     * label so it tracks a rename, with the dev flavor's suffix dropped —
     * a side-by-side dev install should still look like bitchord to everyone
     * else on Discord.
     */
    private fun appName(): String =
        context.getString(R.string.app_name).removeSuffix(" Dev")

    companion object {
        const val PROJECT_URL = "https://moaajib.github.io/OCHORD/"

        const val DEFAULT_BUTTON_1 = "Listen on YouTube Music"
        const val DEFAULT_BUTTON_2 = "Visit OCHORD"

        /** Discord draws the sleeve at roughly 96dp; 480px covers it on any density. */
        private const val ART_PX = 480

        internal fun shareable(id: String) = id.matches(Regex("[a-zA-Z0-9_-]{11}"))

        fun watchUrl(song: Song): String =
            "https://music.youtube.com/watch?v=${song.videoId}"

        /**
         * Resolves template variables in text.
         * Supported: {song_name}, {artist_name}, {album_name}
         */
        fun resolveVariables(text: String, song: Song): String {
            return text
                .replace("{song_name}", song.title)
                .replace("{artist_name}", song.artist)
                .replace("{album_name}", song.albumName ?: "")
        }

        /** Discord drops a whole activity whose button label isn't 1 to 32 characters. */
        const val BUTTON_LABEL_MAX = 32

        /**
         * A button's label with its variables filled in, kept to what Discord
         * accepts: cut to fit with an ellipsis, and [fallback] when it comes
         * out empty (an {album_name} for a single), so a long song name never
         * takes the whole card down (#1258).
         */
        fun buttonLabel(text: String, fallback: String, song: Song): String {
            val label = resolveVariables(text.ifEmpty { fallback }, song).trim()
            if (label.isEmpty()) return fallback
            if (label.codePointCount(0, label.length) <= BUTTON_LABEL_MAX) return label
            // By code point, so an emoji is never cut in half.
            val end = label.offsetByCodePoints(0, BUTTON_LABEL_MAX - 1)
            return label.substring(0, end).trimEnd() + "…"
        }
    }
}
