package com.music.ochord.desktop.lyrics

import com.music.ochord.desktop.library.LocalLibraryIndex
import org.junit.Assert.assertEquals
import org.junit.Test

class DesktopLyricsParserTest {

    @Test
    fun parsesMultiTimestampAndFractionsSorted() {
        val svc = DesktopLyricsService(LocalLibraryIndex())
        val lrc = """
            [01:02.50][00:10.5]Repeated line
            [00:05.123]Opening line
            [00:20.00]Third line
        """.trimIndent()
        val lines = svc.parseLrcText(lrc)
        assertEquals(4, lines.size)
        assertEquals(5_123L, lines[0].timeMs)
        assertEquals("Opening line", lines[0].text)
        assertEquals(10_500L, lines[1].timeMs)
        assertEquals(62_500L, lines[3].timeMs)
    }
}
