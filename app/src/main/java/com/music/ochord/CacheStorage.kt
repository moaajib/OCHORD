package com.music.ochord

import android.content.Context
import android.system.Os
import android.system.OsConstants
import android.os.Process
import android.net.TrafficStats
import coil3.SingletonImageLoader
import com.music.ochord.data.canvas.CanvasCache
import com.music.ochord.data.settings.AppSettings
import com.music.ochord.playback.AudioCache
import java.io.File
import kotlinx.coroutines.*

@androidx.media3.common.util.UnstableApi
internal object CacheStorage {
    private const val MB = 1048576L
    private val worker = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    // Coil (78), embedded/remote artwork (10 each), translations (12).
    // Automatic song storage stays off. Animated covers use the remaining space.
    fun canvasBudget(limit: Long = AppSettings.audioCacheLimitBytes.value) =
        if (limit == Long.MAX_VALUE) limit else (limit - 110 * MB).coerceAtLeast(0L)
    private fun budget(mb: Long) = if (AppSettings.audioCacheLimitBytes.value == 0L) 0L else mb * MB

    private fun File.bytes() = walkTopDown().filter { it.isFile }.sumOf { it.length() }
    private fun File.artFiles() = listFiles().orEmpty().filter { it.isFile }.sortedBy { it.lastModified() }
    @Synchronized private fun trim(dir: File, limit: Long) {
        val files = dir.artFiles()
        var total = files.sumOf { it.length() }
        for (f in files) {
            if (total <= limit) break
            val length = f.length()
            if (f.delete()) total -= length
        }
        check(total <= limit)
    }
    @Synchronized fun saveTranslation(file: File, text: String) {
        val bytes = text.toByteArray()
        if (bytes.size > budget(12)) return
        trim(requireNotNull(file.parentFile), budget(12) - bytes.size)
        file.writeBytes(bytes)
    }
    @Synchronized fun writeArt(file: File, data: ByteArray) {
        if (file.exists() || budget(10) == 0L) return
        require(data.size <= budget(10))
        trim(requireNotNull(file.parentFile), budget(10) - data.size)
        try { file.writeBytes(data) } catch (e: Exception) { file.delete(); throw e }
    }

    // A process restart ends tag, manifest and upload work. Shared URIs can outlive it.
    private val started by lazy { System.currentTimeMillis() -
        (android.os.SystemClock.elapsedRealtime() - android.os.Process.getStartElapsedRealtime()) }
    private fun staged(c: Context) = c.cacheDir.listFiles().orEmpty().filter {
        it.isFile && ((it.name.startsWith("tagging-") || it.name.startsWith("manifest-")) && it.extension == "flac" ||
            it.name.startsWith("webdav-upload") && it.extension == "tmp" ||
            it.name.startsWith("studio") && it.extension == "jpg" ||
            it.name.startsWith("carart") && it.extension == "tmp")
    } + listOf("shared", "updates").flatMap { c.cacheDir.resolve(it).artFiles() }

    private fun expired(c: Context) = staged(c).filter {
        it.lastModified() < started && (it.parentFile == c.cacheDir ||
            System.currentTimeMillis() - it.lastModified() > 86400000L)
    }
    private fun cleanup(c: Context) {
        c.filesDir.resolve("downloads").listFiles().orEmpty().filter {
            it.name.matches(Regex("[.]tagging--?[0-9]+[.]part")) && it.lastModified() < started
        }.forEach { it.delete() }
        for (name in listOf("embedded_art", "remote_art")) trim(c.cacheDir.resolve(name), budget(10))
        trim(c.noBackupFilesDir.resolve("intelligence/captions"), budget(12))
        expired(c).forEach { if (!it.delete()) android.util.Log.w("CacheStorage", "Unable to reclaim a temporary file") }
    }
    // Older FLAC rewrites could retain the cache GID after rename. Never
    // truncate, move or replace audio. Check ownership on the opened inode.
    private fun repairDownloads(c: Context) {
        val dir = c.filesDir.resolve("downloads")
        if (!dir.isDirectory) return
        val cacheGroup = Os.stat(c.cacheDir.path).st_gid
        val dataGroup = Os.stat(dir.path).st_gid
        if (cacheGroup == dataGroup || dataGroup != Os.getgid()) return
        dir.listFiles().orEmpty().filter { it.extension.equals("flac", true) }.forEach { file ->
            runCatching {
                val fd = Os.open(file.path, OsConstants.O_RDONLY or OsConstants.O_NOFOLLOW or OsConstants.O_NONBLOCK, 0)
                try {
                    val info = Os.fstat(fd)
                    if (OsConstants.S_ISREG(info.st_mode) && info.st_uid == Process.myUid() &&
                        info.st_gid == cacheGroup) {
                        Os.fchown(fd, -1, dataGroup)
                        check(Os.fstat(fd).st_gid == dataGroup)
                    }
                } finally { Os.close(fd) }
            }.onFailure { android.util.Log.w("CacheStorage", "Download accounting repair deferred", it) }
        }
    }

    internal fun privateDownloadBytes(root: File): Long =
        listOf("downloads", "offline-hls").sumOf { name ->
            root.resolve(name).walkTopDown().filter { it.isFile && it.extension != "part" }.sumOf { it.length() }
        }

    data class Usage(val downloads: Long, val wifi: Long, val mobile: Long, val sinceBoot: Long)

    @Suppress("DEPRECATION")
    fun usage(c: Context): Usage {
        val uid = Process.myUid()
        val now = System.currentTimeMillis()
        val start = java.time.LocalDate.now().withDayOfMonth(1)
            .atStartOfDay(java.time.ZoneId.systemDefault()).toInstant().toEpochMilli()
        fun traffic(type: Int) = runCatching {
            val manager = c.getSystemService(android.app.usage.NetworkStatsManager::class.java)!!
            val stats = manager.queryDetailsForUid(type, null, start, now, uid)!!
            try {
                val bucket = android.app.usage.NetworkStats.Bucket()
                var total = 0L
                while (stats.getNextBucket(bucket)) total += bucket.rxBytes + bucket.txBytes
                total
            } finally { stats.close() }
        }.getOrDefault(-1L)
        val rx = TrafficStats.getUidRxBytes(uid)
        val tx = TrafficStats.getUidTxBytes(uid)
        return Usage(privateDownloadBytes(c.filesDir), traffic(android.net.ConnectivityManager.TYPE_WIFI),
            traffic(android.net.ConnectivityManager.TYPE_MOBILE), if (rx < 0 || tx < 0) -1 else rx + tx)
    }

    fun start(c: Context) {
        worker.launch {
            runCatching { repairDownloads(c) }
                .onFailure { android.util.Log.w("CacheStorage", "Download check deferred", it) }
        }
        worker.launch {
            AppSettings.audioCacheLimitBytes.collect { limit ->
                runCatching {
                    CanvasCache.resize(canvasBudget(limit))
                    if (limit == 0L) {
                        SingletonImageLoader.get(c).diskCache?.clear()
                        cleanup(c)
                    }
                }.onFailure { android.util.Log.w("CacheStorage", "Resize failed", it) }
            }
        }
        worker.launch {
            while (isActive) {
                runCatching { cleanup(c) }.onFailure { android.util.Log.w("CacheStorage", "Cleanup incomplete", it) }
                delay(900000L)
            }
        }
    }
    val names = listOf("Streamed audio", "Artwork", "Animated covers", "Expired temporary files", "Lyric translations")
    fun measure(c: Context): List<Long> = listOf(
        c.noBackupFilesDir.resolve("audio_cache").walkTopDown().filter { it.extension == "exo" }.sumOf { it.length() },
        listOf("image_cache","remote_art","embedded_art").sumOf { c.cacheDir.resolve(it).bytes() },
        c.cacheDir.resolve("canvas").walkTopDown().filter { it.extension == "exo" }.sumOf { it.length() },
        expired(c).sumOf { it.length() },
        c.noBackupFilesDir.resolve("intelligence/captions").bytes(),
        staged(c).sumOf { it.length() } - expired(c).sumOf { it.length() },
        c.cacheDir.bytes() + c.codeCacheDir.bytes(),
        runCatching {
            c.getSystemService(android.app.usage.StorageStatsManager::class.java)!!
                .queryStatsForUid(c.getSystemService(android.os.storage.StorageManager::class.java)!!.getUuidForPath(c.cacheDir), android.os.Process.myUid()).cacheBytes
        }.getOrDefault(-1L)
    )
    fun format(bytes: Long) = if (bytes < 0) "Unavailable" else if (bytes < MB) ((bytes + 1023) / 1024).toString() + " KB" else "%.1f MB".format(bytes.toDouble() / MB)
    suspend fun clear(c: Context, index: Int): String {
        val before = measure(c)
        val failed = mutableListOf<String>()
        val selected = names.indices.filter { index == it || index == -1 }
        selected.forEach { i ->
            runCatching {
                when (i) {
                    0 -> AudioCache.clearBlocking()
                    1 -> {
                        val loader = SingletonImageLoader.get(c)
                        loader.memoryCache?.clear()
                        loader.diskCache?.clear()
                        for (name in listOf("embedded_art","remote_art")) trim(c.cacheDir.resolve(name), 0)
                    }
                    2 -> CanvasCache.clearDisk()
                    4 -> com.music.ochord.ui.screens.Intelligence.clear()
                    else -> expired(c).forEach { check(it.delete() || !it.exists()) }
                }
            }.onFailure { failed.add(names[i]) }
        }
        val after = measure(c)
        val freed = selected.sumOf { before[it] - after[it] }.coerceAtLeast(0)
        val left = selected.sumOf { after[it] }
        if (left > 0 && failed.isEmpty()) failed.add("all files (active or recreated)")
        return "Freed " + format(freed) + " · Remaining " + format(left) +
            if (failed.isEmpty()) "" else " · Could not clear " + failed.joinToString()
    }
}
