package com.music.ochord.data.canvas

import com.music.ochord.data.Http
import kotlinx.coroutines.*
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.serialization.json.*
import okhttp3.HttpUrl.Companion.toHttpUrl
import okhttp3.Request
import java.util.concurrent.TimeUnit

internal fun validReleaseCode(raw: String?): String? {
    val digits = raw?.trim() ?: return null
    if (digits.length !in 12..13 || digits.any { it !in '0'..'9' } || digits.all { it == '0' }) return null
    return digits.takeIf {
        digits.reversed().mapIndexed { i, c -> (c - '0') * if (i % 2 == 0) 1 else 3 }.sum() % 10 == 0
    }
}

private fun JsonObject.field(name: String) = (get(name) as? JsonPrimitive)?.contentOrNull
private fun JsonObject.rows(name: String) = (get(name) as? JsonArray).orEmpty().filterIsInstance<JsonObject>()

internal fun releaseCodeFrom(
    rows: List<JsonObject>, title: String, artist: String, year: String?, count: Int, explicit: Boolean?,
): String? {
    val candidates = rows.mapNotNull { row ->
        val mb = "artist-credit" in row
        val code = validReleaseCode(row.field(if (mb) "barcode" else "upc")) ?: return@mapNotNull null
        val credit = if (mb) row.rows("artist-credit").joinToString(", ") {
            it.field("name") ?: (it["artist"] as? JsonObject)?.field("name").orEmpty()
        } else (row["artist"] as? JsonObject)?.field("name")
        val attributes = buildJsonObject {
            put("artistName", credit)
            put("name", row.field("title"))
            put("trackCount", row.field(if (mb) "track-count" else "nb_tracks"))
            put("releaseDate", row.field(if (mb) "date" else "release_date"))
            row.field("explicit_lyrics")?.toBooleanStrictOrNull()?.let {
                put("contentRating", if (it) "explicit" else "clean")
            }
            put("upc", code)
        }
        val record = buildJsonObject { put("attributes", attributes) }
        if (matchEdition(listOf(record), title, artist, year, count, explicit) != null) code else null
    }
    return candidates.distinctBy { it.padStart(13, '0') }.singleOrNull()
}

internal object ReleaseCodes {
    private val gate = Mutex()
    private var next = 0L
    private val client by lazy { Http.client.newBuilder().callTimeout(5, TimeUnit.SECONDS).build() }
    private suspend fun read(url: String, query: String? = null): JsonObject? {
        currentCoroutineContext().ensureActive()
        return try {
            val address = url.toHttpUrl().newBuilder()
            if (query != null) address.addQueryParameter(if ("musicbrainz.org" in url) "query" else "q", query)
            val request = Request.Builder().url(address.build()).header("User-Agent", "OCHORD/3.0 (https://github.com/moaajib/OCHORD)").build()
            client.newCall(request).execute().use {
                if (!it.isSuccessful) null else Json.parseToJsonElement(it.body.string()) as? JsonObject
            }
        } catch (e: CancellationException) { throw e } catch (_: Exception) { null }
    }

    suspend fun find(title: String, artist: String, year: String?, count: Int, explicit: Boolean?): String? {
        fun match(rows: List<JsonObject>) = releaseCodeFrom(rows, title, artist, year, count, explicit)
        val name = title.replace('"', ' ').replace('\\', ' ')
        val credit = artist.replace('"', ' ').replace('\\', ' ')
        val mb = gate.withLock {
            delay((next - android.os.SystemClock.elapsedRealtime()).coerceAtLeast(0L))
            next = android.os.SystemClock.elapsedRealtime() + 1100L
            read("https://musicbrainz.org/ws/2/release/?fmt=json&limit=25",
                "release:\"$name\" AND artist:\"$credit\" AND tracks:$count")
        }
        match(mb?.rows("releases").orEmpty())?.let { return it }
        val results = read("https://api.deezer.com/search/album?limit=10",
            "artist:\"$credit\" album:\"$name\"") ?: return null
        val ids = results.rows("data").filter {
            it.field("title").equals(title, true) &&
                (it["artist"] as? JsonObject)?.field("name").equals(artist, true)
        }.mapNotNull { it.field("id")?.toLongOrNull() }.distinct()
        if (ids.size !in 1..3) return null
        return match(ids.mapNotNull { read("https://api.deezer.com/album/$it") })
    }
}
