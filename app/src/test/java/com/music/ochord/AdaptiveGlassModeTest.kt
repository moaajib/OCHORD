package com.music.ochord

import com.music.ochord.data.settings.AdaptiveGlassMode.*
import org.junit.Assert.*
import org.junit.Test

class AdaptiveGlassModeTest {
    @Test fun themeAwareUsesThemeBrightness() {
        assertTrue(THEME_AWARE.enabled)
        assertFalse(THEME_AWARE.artworkBrightness)
    }

    @Test fun dynamicUsesArtworkBrightness() {
        assertTrue(DYNAMIC.enabled)
        assertTrue(DYNAMIC.artworkBrightness)
    }

    @Test fun offHasNoArtworkOrBrightnessOverride() {
        assertFalse(OFF.enabled)
        assertFalse(OFF.artworkBrightness)
    }
}
