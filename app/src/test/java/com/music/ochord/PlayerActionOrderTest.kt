package com.music.ochord

import com.music.ochord.data.settings.AppSettings
import org.junit.Assert.assertEquals
import org.junit.Test

class PlayerActionOrderTest {
    @Test fun corruptPreferencesCannotCrowdThePlayer() {
        assertEquals(listOf("Lyrics", "Loop", "Cast", "Queue"),
            AppSettings.normalizeActions(listOf("bad", "Loop", "Loop", "Cast", "Shuffle", "Audio pipeline")))
        assertEquals(listOf("Lyrics", "Queue"), AppSettings.normalizeActions(emptyList()))
    }

    @Test fun anyTwoShortcutsCanBeReorderedWithTheFixedControls() {
        val options = listOf("Shuffle", "Cast", "Loop", "Audio pipeline")
        for (first in options) for (second in options - first) {
            val order = listOf(first, "Queue", second, "Lyrics")
            assertEquals(order, AppSettings.normalizeActions(order))
        }
    }
}
