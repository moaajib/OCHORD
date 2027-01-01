package com.music.ochord.desktop.library

import org.junit.Assert.assertEquals
import org.junit.Test
import java.io.File
import java.nio.ByteBuffer
import java.nio.ByteOrder

class LocalAlbumTagsTest {

    @Test
    fun durationFormattingRoundTrips() {
        assertEquals("3:05", formatDurationMs(185_000L))
        assertEquals(185_000L, parseDurationTextMs("3:05"))
        assertEquals(3_661_000L, parseDurationTextMs("1:01:01"))
    }

    @Test
    fun parsesSyntheticWavHeader() {
        val tmp = File.createTempFile("ochord-test", ".wav")
        try {
            val sampleRate = 48_000
            val channels = 2
            val bitsPerSample = 24
            val byteRate = sampleRate * channels * (bitsPerSample / 8)
            val dataSize = byteRate * 2 // 2 seconds
            val buf = ByteBuffer.allocate(44).order(ByteOrder.LITTLE_ENDIAN)
            buf.put("RIFF".toByteArray(Charsets.US_ASCII))
            buf.putInt(36 + dataSize)
            buf.put("WAVE".toByteArray(Charsets.US_ASCII))
            buf.put("fmt ".toByteArray(Charsets.US_ASCII))
            buf.putInt(16)
            buf.putShort(1) // PCM
            buf.putShort(channels.toShort())
            buf.putInt(sampleRate)
            buf.putInt(byteRate)
            buf.putShort((channels * (bitsPerSample / 8)).toShort())
            buf.putShort(bitsPerSample.toShort())
            buf.put("data".toByteArray(Charsets.US_ASCII))
            buf.putInt(dataSize)
            tmp.writeBytes(buf.array())

            val parsed = LocalAlbumTags.parseWav(tmp)
            assertEquals(48_000, parsed.sampleRateHz)
            assertEquals(24, parsed.bitDepth)
            assertEquals(2_000L, parsed.durationMs)
        } finally {
            tmp.delete()
        }
    }

    @Test
    fun stableIdIsDeterministic() {
        val f = File("C:/Music/Album/01 Track.flac")
        assertEquals(LocalAlbumTags.stableId(f), LocalAlbumTags.stableId(f))
    }
}
