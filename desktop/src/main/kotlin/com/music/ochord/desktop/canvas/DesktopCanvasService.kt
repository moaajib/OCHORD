package com.music.ochord.desktop.canvas

import com.music.ochord.data.Http
import com.music.ochord.data.canvas.CanvasArtwork
import com.music.ochord.data.canvas.CanvasSource
import com.music.ochord.data.model.Song
import com.music.ochord.desktop.settings.DesktopSettingsStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import okhttp3.Request
import java.io.File
import java.util.concurrent.ConcurrentHashMap

@Serializable
private data class CanvasManifest(
    val items: List<CanvasManifestItem> = emptyList(),
)

@Serializable
private data class CanvasManifestItem(
    val title: String = "",
    val artist: String = "",
    val url: String = "",
    val album: String? = null,
    val videoId: String? = null,
)

/**
 * Fetches OCHORD's live Motion Canvas manifest from
 * `https://ochord-canvas.aajib.workers.dev/canvas.json` and stores offline
 * motion clips under `%LOCALAPPDATA%\OCHORD\motion\`.
 */
class DesktopCanvasService(
    private val manifestUrl: String = MANIFEST_URL,
    private val cacheDir: File = File(DesktopSettingsStore.localAppDataDir(), "motion"),
) {
    private val json = Json { ignoreUnknownKeys = true }
    private val cache = ConcurrentHashMap<String, CanvasArtwork>()

    @Volatile
    private var manifest: List<CanvasManifestItem>? = null

    init {
        cacheDir.mkdirs()
    }

    fun cached(song: Song): CanvasArtwork? = cache[song.videoId]

    suspend fun lookup(song: Song, enabled: Boolean): CanvasArtwork? {
        if (!enabled) return null
        cache[song.videoId]?.let { return it }
        val items = ensureManifest()
        val t = normalize(song.title)
        val a = normalize(song.artist)
        val match = items.firstOrNull { it.videoId != null && it.videoId == song.videoId }
            ?: items.firstOrNull { normalize(it.title) == t && normalize(it.artist).contains(a.take(6)) }
            ?: return null
        if (match.url.isBlank()) return null
        val art = CanvasArtwork(
            url = match.url,
            source = CanvasSource.SPOTIFY,
        )
        cache[song.videoId] = art
        return art
    }

    private suspend fun ensureManifest(): List<CanvasManifestItem> {
        manifest?.let { return it }
        return withContext(Dispatchers.IO) {
            runCatching {
                val req = Request.Builder().url(manifestUrl).build()
                Http.client.newCall(req).execute().use { resp ->
                    if (!resp.isSuccessful) return@runCatching emptyList()
                    val body = resp.body.string()
                    json.decodeFromString<CanvasManifest>(body).items
                }
            }.getOrDefault(emptyList()).also { manifest = it }
        }
    }

    private fun normalize(s: String): String =
        s.lowercase().replace(Regex("[^a-z0-9]+"), " ").trim()

    companion object {
        const val MANIFEST_URL = "https://ochord-canvas.aajib.workers.dev/canvas.json"
    }
}
