package com.music.ochord.desktop.lyrics

import com.music.ochord.data.lyrics.LyricLine
import com.music.ochord.data.lyrics.LyricsRepository
import com.music.ochord.data.lyrics.LyricsSource
import com.music.ochord.data.model.Song
import com.music.ochord.desktop.library.LocalLibraryIndex
import com.music.ochord.desktop.library.parseDurationTextMs
import com.music.ochord.ui.LyricsProviderState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.util.concurrent.ConcurrentHashMap

data class DesktopLyricsResult(
    val source: LyricsSource?,
    val lines: List<LyricLine>?,
    val providerStates: Map<LyricsSource, LyricsProviderState> = emptyMap(),
)

/**
 * Fetches lyrics via `:shared`'s [LyricsRepository] (including OCHORD's live
 * LyricsPlus Worker at `ochord-lyrics.aajib.workers.dev`, LRCLIB, BetterLyrics,
 * etc.) with local `.lrc` sidecar priority for local library files.
 */
class DesktopLyricsService(
    private val localLibrary: LocalLibraryIndex,
) {
    private val cache = ConcurrentHashMap<String, DesktopLyricsResult>()
    private val timeRegex = Regex("""\[(\d{1,2}):(\d{2})(?:[.:](\d{1,3}))?]""")

    suspend fun fetch(
        song: Song,
        order: List<LyricsSource>,
        preferredSource: LyricsSource? = null,
    ): DesktopLyricsResult {
        val cacheKey = "${song.videoId}:${preferredSource?.name ?: "auto"}"
        cache[cacheKey]?.let { return it }

        // Check sidecar .lrc for local files first
        if (preferredSource == null && song.videoId.startsWith("local:")) {
            val lrcPath = localLibrary.findByVideoId(song.videoId)?.lrcPath
            if (lrcPath != null) {
                val parsed = withContext(Dispatchers.IO) { parseLrcFile(File(lrcPath)) }
                if (parsed.isNotEmpty()) {
                    return DesktopLyricsResult(source = LyricsSource.LRCLIB, lines = parsed).also {
                        cache[cacheKey] = it
                    }
                }
            }
        }

        val states = ConcurrentHashMap<LyricsSource, LyricsProviderState>()
        val targetOrder = if (preferredSource != null) listOf(preferredSource) else order
        val enabled = targetOrder.toSet()
        val found = runCatching {
            LyricsRepository.lyrics(
                videoId = song.videoId,
                title = song.title,
                artist = song.artist,
                durationMs = parseDurationTextMs(song.durationText),
                album = song.albumName,
                sources = enabled,
                order = targetOrder,
                prioritizeSyllableSync = preferredSource == null,
                onSourceStarted = { src -> states[src] = LyricsProviderState.FETCHING },
                onSourceResult = { src, hit ->
                    states[src] = if (hit != null) LyricsProviderState.FOUND else LyricsProviderState.NOT_FOUND
                },
            )
        }.getOrNull()

        val result = DesktopLyricsResult(
            source = found?.source,
            lines = found?.lines,
            providerStates = states.toMap(),
        )
        cache[cacheKey] = result
        return result
    }

    fun cacheRemote(videoId: String, lines: List<LyricLine>, source: LyricsSource? = null) {
        cache["$videoId:auto"] = DesktopLyricsResult(source = source, lines = lines)
    }

    fun clear() = cache.clear()

    internal fun parseLrcFile(file: File): List<LyricLine> {
        if (!file.isFile) return emptyList()
        return parseLrcText(file.readText(Charsets.UTF_8))
    }

    internal fun parseLrcText(raw: String): List<LyricLine> {
        val out = ArrayList<LyricLine>()
        for (line in raw.lineSequence()) {
            val matches = timeRegex.findAll(line).toList()
            if (matches.isEmpty()) continue
            val text = line.substring(matches.last().range.last + 1).trim()
            for (m in matches) {
                val min = m.groupValues[1].toLongOrNull() ?: continue
                val sec = m.groupValues[2].toLongOrNull() ?: continue
                val fracRaw = m.groupValues[3]
                val ms = when (fracRaw.length) {
                    1 -> fracRaw.toLong() * 100L
                    2 -> fracRaw.toLong() * 10L
                    3 -> fracRaw.toLong()
                    else -> 0L
                }
                val startMs = min * 60_000L + sec * 1_000L + ms
                out += LyricLine(timeMs = startMs, text = text)
            }
        }
        return out.sortedBy { it.timeMs }
    }
}
