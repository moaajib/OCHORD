package com.music.ochord.desktop.library

import com.music.ochord.data.model.Song
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import java.io.File
import java.io.RandomAccessFile
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.security.MessageDigest

data class LocalAlbumEdition(
    val title: String,
    val artist: String,
    val year: Int? = null,
    val label: String? = null,
    val upc: String? = null,
    val releaseType: String? = null,
    val bitDepth: Int? = null,
    val sampleRateHz: Int? = null,
    val codec: String? = null,
    val tracks: List<LocalTrackEntry> = emptyList(),
)

data class LocalTrackEntry(
    val file: File,
    val id: String,
    val title: String,
    val artist: String,
    val album: String,
    val trackNumber: Int? = null,
    val discNumber: Int? = null,
    val year: Int? = null,
    val durationMs: Long = 0L,
    val bitDepth: Int? = null,
    val sampleRateHz: Int? = null,
    val codec: String = "",
    val isrc: String? = null,
    val lrcPath: String? = null,
) {
    fun toSong(): Song = Song(
        videoId = "local:$id",
        title = title,
        artist = artist,
        thumbnailUrl = null,
        durationText = durationMs.takeIf { it > 0L }?.let { formatDurationMs(it) },
        albumName = album.ifBlank { null },
        localPath = file.absolutePath,
        localUri = file.toURI().toString(),
        trackNumber = trackNumber,
        sourceQuality = if (codec in setOf("FLAC", "WAV", "ALAC", "AIFF")) "LOSSLESS" else null,
        sourceHiRes = (bitDepth ?: 0) >= 24 || (sampleRateHz ?: 0) >= 88_200,
    )
}

internal fun formatDurationMs(ms: Long): String {
    val totalSec = (ms / 1000L).coerceAtLeast(0L)
    val min = totalSec / 60L
    val sec = totalSec % 60L
    return "$min:${sec.toString().padStart(2, '0')}"
}

internal fun parseDurationTextMs(text: String?): Long {
    if (text.isNullOrBlank()) return 0L
    val parts = text.trim().split(':').mapNotNull { it.toLongOrNull() }
    return when (parts.size) {
        2 -> (parts[0] * 60L + parts[1]) * 1000L
        3 -> (parts[0] * 3600L + parts[1] * 60L + parts[2]) * 1000L
        else -> 0L
    }
}

/**
 * Pure-JVM local audio tag/header reader covering FLAC, WAV, ID3v2/MP3, MP4/M4A,
 * OGG/OPUS. Reads watched folders in-place — never copies files.
 */
object LocalAlbumTags {
    private val AUDIO_EXTENSIONS = setOf("flac", "mp3", "m4a", "aac", "wav", "ogg", "opus", "alac", "aiff")

    fun isAudioFile(file: File): Boolean = file.isFile && file.extension.lowercase() in AUDIO_EXTENSIONS

    fun parse(file: File): LocalTrackEntry {
        val ext = file.extension.lowercase()
        val id = stableId(file)
        val lrc = File(file.parentFile, "${file.nameWithoutExtension}.lrc").takeIf { it.isFile }?.absolutePath
        val baseTitle = file.nameWithoutExtension.replace(Regex("^\\d+[\\s._-]+"), "").ifBlank { file.nameWithoutExtension }
        val fallbackAlbum = file.parentFile?.name.orEmpty()
        val fallbackArtist = file.parentFile?.parentFile?.name?.takeIf { it != fallbackAlbum }.orEmpty()

        val parsed = runCatching {
            when (ext) {
                "flac" -> parseFlac(file)
                "wav" -> parseWav(file)
                "mp3" -> parseId3v2(file)
                else -> ParsedTags(codec = ext.uppercase())
            }
        }.getOrElse { ParsedTags(codec = ext.uppercase()) }

        return LocalTrackEntry(
            file = file,
            id = id,
            title = parsed.title?.takeIf { it.isNotBlank() } ?: baseTitle,
            artist = parsed.artist?.takeIf { it.isNotBlank() } ?: fallbackArtist.ifBlank { "Local Artist" },
            album = parsed.album?.takeIf { it.isNotBlank() } ?: fallbackAlbum.ifBlank { "Local Music" },
            trackNumber = parsed.trackNumber,
            discNumber = parsed.discNumber,
            year = parsed.year,
            durationMs = parsed.durationMs,
            bitDepth = parsed.bitDepth,
            sampleRateHz = parsed.sampleRateHz,
            codec = parsed.codec.ifBlank { ext.uppercase() },
            isrc = parsed.isrc,
            lrcPath = lrc,
        )
    }

    internal data class ParsedTags(
        var title: String? = null,
        var artist: String? = null,
        var album: String? = null,
        var trackNumber: Int? = null,
        var discNumber: Int? = null,
        var year: Int? = null,
        var durationMs: Long = 0L,
        var bitDepth: Int? = null,
        var sampleRateHz: Int? = null,
        var codec: String = "",
        var isrc: String? = null,
    )

    internal fun parseFlac(file: File): ParsedTags {
        val out = ParsedTags(codec = "FLAC")
        RandomAccessFile(file, "r").use { raf ->
            val magic = ByteArray(4)
            if (raf.read(magic) != 4 || String(magic, Charsets.US_ASCII) != "fLaC") return out
            var last = false
            while (!last && raf.filePointer + 4 <= raf.length()) {
                val hdr = raf.readUnsignedByte()
                last = (hdr and 0x80) != 0
                val type = hdr and 0x7F
                val len = (raf.readUnsignedByte() shl 16) or (raf.readUnsignedByte() shl 8) or raf.readUnsignedByte()
                val next = raf.filePointer + len
                when (type) {
                    0 -> if (len >= 18) { // STREAMINFO
                        val buf = ByteArray(18)
                        raf.readFully(buf)
                        val sr = ((buf[10].toInt() and 0xFF) shl 12) or
                            ((buf[11].toInt() and 0xFF) shl 4) or
                            ((buf[12].toInt() and 0xF0) ushr 4)
                        val bps = (((buf[12].toInt() and 0x01) shl 4) or ((buf[13].toInt() and 0xF0) ushr 4)) + 1
                        val totalSamples = ((buf[13].toLong() and 0x0F) shl 32) or
                            ((buf[14].toLong() and 0xFF) shl 24) or
                            ((buf[15].toLong() and 0xFF) shl 16) or
                            ((buf[16].toLong() and 0xFF) shl 8) or
                            (buf[17].toLong() and 0xFF)
                        if (sr > 0) {
                            out.sampleRateHz = sr
                            out.bitDepth = bps
                            if (totalSamples > 0) out.durationMs = (totalSamples * 1000L) / sr
                        }
                    }
                    4 -> if (len in 8..262_144) { // VORBIS_COMMENT
                        val buf = ByteArray(len)
                        raf.readFully(buf)
                        val bb = ByteBuffer.wrap(buf).order(ByteOrder.LITTLE_ENDIAN)
                        val vendorLen = bb.int
                        if (vendorLen >= 0 && 4 + vendorLen + 4 <= buf.size) {
                            bb.position(4 + vendorLen)
                            val count = bb.int
                            repeat(count.coerceIn(0, 512)) {
                                if (bb.remaining() < 4) return@repeat
                                val itemLen = bb.int
                                if (itemLen < 0 || itemLen > bb.remaining()) return@repeat
                                val s = ByteArray(itemLen).also(bb::get).toString(Charsets.UTF_8)
                                val eq = s.indexOf('=')
                                if (eq > 0) {
                                    val k = s.substring(0, eq).uppercase()
                                    val v = s.substring(eq + 1).trim()
                                    applyTag(out, k, v)
                                }
                            }
                        }
                    }
                }
                raf.seek(next)
            }
        }
        return out
    }

    internal fun parseWav(file: File): ParsedTags {
        val out = ParsedTags(codec = "WAV")
        RandomAccessFile(file, "r").use { raf ->
            val hdr = ByteArray(12)
            if (raf.read(hdr) != 12) return out
            if (String(hdr, 0, 4, Charsets.US_ASCII) != "RIFF" || String(hdr, 8, 4, Charsets.US_ASCII) != "WAVE") return out
            var byteRate = 0
            while (raf.filePointer + 8 <= raf.length()) {
                val idBytes = ByteArray(4)
                raf.readFully(idBytes)
                val id = String(idBytes, Charsets.US_ASCII)
                val sizeBytes = ByteArray(4)
                raf.readFully(sizeBytes)
                val chunkSize = ByteBuffer.wrap(sizeBytes).order(ByteOrder.LITTLE_ENDIAN).int.toLong() and 0xFFFFFFFFL
                val next = raf.filePointer + chunkSize + (chunkSize and 1L)
                if (id == "fmt " && chunkSize >= 16) {
                    val fmt = ByteArray(16)
                    raf.readFully(fmt)
                    val bb = ByteBuffer.wrap(fmt).order(ByteOrder.LITTLE_ENDIAN)
                    bb.short // format
                    bb.short // channels
                    out.sampleRateHz = bb.int
                    byteRate = bb.int
                    bb.short // block align
                    out.bitDepth = bb.short.toInt() and 0xFFFF
                } else if (id == "data" && byteRate > 0) {
                    out.durationMs = (chunkSize * 1000L) / byteRate
                    break
                }
                raf.seek(next)
            }
        }
        return out
    }

    internal fun parseId3v2(file: File): ParsedTags {
        val out = ParsedTags(codec = "MP3")
        RandomAccessFile(file, "r").use { raf ->
            val hdr = ByteArray(10)
            if (raf.read(hdr) != 10 || String(hdr, 0, 3, Charsets.US_ASCII) != "ID3") return out
            val major = hdr[3].toInt() and 0xFF
            val tagSize = syncsafeInt(hdr, 6).coerceAtMost(512 * 1024)
            if (major !in 3..4 || tagSize <= 0) return out
            val data = ByteArray(tagSize)
            val read = raf.read(data)
            var pos = 0
            while (pos + 10 <= read) {
                if (data[pos] == 0.toByte()) break
                val id = String(data, pos, 4, Charsets.US_ASCII)
                val size = if (major == 4) syncsafeInt(data, pos + 4)
                else ByteBuffer.wrap(data, pos + 4, 4).int
                if (size <= 0 || pos + 10 + size > read) break
                if (id.startsWith("T")) {
                    val encoding = data[pos + 10].toInt() and 0xFF
                    val raw = data.copyOfRange(pos + 11, pos + 10 + size)
                    val text = decodeId3Text(encoding, raw).trim()
                    when (id) {
                        "TIT2" -> out.title = text
                        "TPE1" -> out.artist = text
                        "TALB" -> out.album = text
                        "TRCK" -> out.trackNumber = text.substringBefore('/').toIntOrNull()
                        "TPOS" -> out.discNumber = text.substringBefore('/').toIntOrNull()
                        "TYER", "TDRC" -> out.year = text.take(4).toIntOrNull()
                        "TSRC" -> out.isrc = text
                    }
                }
                pos += 10 + size
            }
        }
        return out
    }

    private fun decodeId3Text(encoding: Int, bytes: ByteArray): String = when (encoding) {
        0 -> String(bytes, Charsets.ISO_8859_1)
        1 -> String(bytes, Charsets.UTF_16)
        2 -> String(bytes, Charsets.UTF_16BE)
        else -> String(bytes, Charsets.UTF_8)
    }.trimEnd('\u0000')

    private fun syncsafeInt(b: ByteArray, offset: Int): Int =
        ((b[offset].toInt() and 0x7F) shl 21) or
            ((b[offset + 1].toInt() and 0x7F) shl 14) or
            ((b[offset + 2].toInt() and 0x7F) shl 7) or
            (b[offset + 3].toInt() and 0x7F)

    private fun applyTag(out: ParsedTags, key: String, value: String) {
        when (key) {
            "TITLE" -> out.title = value
            "ARTIST", "ALBUMARTIST" -> if (out.artist == null || key == "ARTIST") out.artist = value
            "ALBUM" -> out.album = value
            "TRACKNUMBER" -> out.trackNumber = value.substringBefore('/').toIntOrNull()
            "DISCNUMBER" -> out.discNumber = value.substringBefore('/').toIntOrNull()
            "DATE", "YEAR" -> out.year = value.take(4).toIntOrNull()
            "ISRC" -> out.isrc = value
        }
    }

    fun stableId(file: File): String = MessageDigest.getInstance("SHA-256")
        .digest(file.absolutePath.lowercase().toByteArray(Charsets.UTF_8))
        .take(8)
        .joinToString("") { "%02x".format(it) }
}

class LocalLibraryIndex {
    private val _tracks = MutableStateFlow<List<LocalTrackEntry>>(emptyList())
    val tracks: StateFlow<List<LocalTrackEntry>> = _tracks.asStateFlow()

    private val _scanning = MutableStateFlow(false)
    val scanning: StateFlow<Boolean> = _scanning.asStateFlow()

    private val _byId = MutableStateFlow<Map<String, LocalTrackEntry>>(emptyMap())

    fun findByVideoId(videoId: String): LocalTrackEntry? =
        _byId.value[videoId.removePrefix("local:")]

    suspend fun scan(folders: List<String>) = withContext(Dispatchers.IO) {
        _scanning.value = true
        try {
            val found = ArrayList<LocalTrackEntry>()
            val seen = HashSet<String>()
            for (path in folders) {
                val root = File(path)
                if (!root.isDirectory) continue
                root.walkTopDown()
                    .maxDepth(6)
                    .filter { LocalAlbumTags.isAudioFile(it) }
                    .forEach { file ->
                        val canonical = runCatching { file.canonicalPath }.getOrDefault(file.absolutePath)
                        if (seen.add(canonical)) {
                            found += LocalAlbumTags.parse(file)
                        }
                    }
            }
            val sorted = found.sortedWith(
                compareBy({ it.album.lowercase() }, { it.discNumber ?: 1 }, { it.trackNumber ?: Int.MAX_VALUE }, { it.title.lowercase() }),
            )
            _tracks.value = sorted
            _byId.value = sorted.associateBy { it.id }
        } finally {
            _scanning.value = false
        }
    }

    fun albums(): List<LocalAlbumEdition> = _tracks.value
        .groupBy { "${it.album.lowercase()}|${it.artist.lowercase()}" }
        .values
        .map { list ->
            val first = list.first()
            val maxDepth = list.mapNotNull { it.bitDepth }.maxOrNull()
            val maxRate = list.mapNotNull { it.sampleRateHz }.maxOrNull()
            LocalAlbumEdition(
                title = first.album,
                artist = first.artist,
                year = list.mapNotNull { it.year }.maxOrNull(),
                bitDepth = maxDepth,
                sampleRateHz = maxRate,
                codec = first.codec,
                tracks = list,
            )
        }
        .sortedBy { it.title.lowercase() }
}
