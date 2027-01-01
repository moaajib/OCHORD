package com.music.ochord

import com.music.ochord.ui.theme.TitleLayout
import org.junit.Assert.assertEquals
import org.junit.Test

class TitleLayoutTest {
    @Test fun restoresAllSliderValues() {
        assertEquals(44, TitleLayout.STEPS)
        for (percent in 75..300 step 5) {
            assertEquals(percent, TitleLayout.restore(percent))
        }
    }

    @Test fun clampsPreferencesAndPreservesDefaults() {
        assertEquals(100, TitleLayout.restore(null))
        assertEquals(75, TitleLayout.restore(50))
        assertEquals(300, TitleLayout.restore(301))
        assertEquals(3f, TitleLayout(300).scale, 0f)
    }
}
