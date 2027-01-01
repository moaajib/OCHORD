package com.music.ochord

import java.io.File
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class CacheStorageTest {
    @get:Rule val tmp = TemporaryFolder()

    @Test fun privateStorageExcludesPendingFilesAndCache() {
        val songs = tmp.newFolder("downloads")
        val offline = tmp.newFolder("offline-hls", "album")
        val song = songs.resolve("track.flac").apply { writeText("audio") }
        songs.resolve(".tagging-42.part").writeText("temporary")
        tmp.newFolder("cache").resolve("art").writeText("image")
        offline.resolve("segment").writeText("media")
        repeat(2) { assertEquals(10L, CacheStorage.privateDownloadBytes(tmp.root)) }
        assertEquals("audio", song.readText())
    }

    @Test fun partitionsNeverExceedSelectedCeiling() {
        for (mb in listOf(128, 512, 1024, 5120)) {
            val bytes = mb * 1048576L
            val media = CacheStorage.canvasBudget(bytes)
            assertEquals(0L, CacheStorage.canvasBudget(0L))
            assertEquals(Long.MAX_VALUE, CacheStorage.canvasBudget(Long.MAX_VALUE))
            assertTrue(media + (78 + 10 + 10 + 12) * 1048576L <= bytes)
        }
    }

    @Test fun translationsAreBoundedSeparatelyFromCredentials() {
        val folder = tmp.newFolder("captions")
        val settings = tmp.newFile("options")
        val text = "x".repeat(7 * 1048576)
        val first = File(folder, "a")
        val second = File(folder, "b")
        CacheStorage.saveTranslation(first, text)
        CacheStorage.saveTranslation(second, text)
        assertFalse(first.exists())
        assertTrue(second.exists())
        assertTrue(settings.exists())
    }

    @Test fun artworkEvictsOldestAndRejectsOversizeWithoutDeletingSiblings() {
        val dir = tmp.newFolder("embedded_art")
        val offline = tmp.newFile("offline")
        val first = File(dir, "one")
        val last = File(dir, "two")
        val bytes = ByteArray(6 * 1048576)
        CacheStorage.writeArt(first, bytes)
        CacheStorage.writeArt(last, bytes)
        assertFalse(first.exists())
        assertEquals(bytes.size.toLong(), last.length())
        assertTrue(runCatching { CacheStorage.writeArt(first, ByteArray(11 * 1048576)) }.isFailure)
        assertTrue(last.exists())
        assertTrue(offline.exists())
    }
}
