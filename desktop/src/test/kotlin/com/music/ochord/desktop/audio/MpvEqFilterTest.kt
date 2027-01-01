package com.music.ochord.desktop.audio

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class MpvEqFilterTest {

    @Test
    fun disabledOrFlatProducesEmptyFilter() {
        assertEquals("", MpvEqFilter.build(List(10) { 3f }, enabled = false))
        assertEquals("", MpvEqFilter.build(List(10) { 0f }, enabled = true))
    }

    @Test
    fun positiveBoostAddsNegativeHeadroom() {
        val bands = listOf(4f, 0f, 0f, 0f, 0f, 0f, 0f, 0f, 2f, 0f)
        val filter = MpvEqFilter.build(bands, enabled = true)
        assertTrue(filter.startsWith("lavfi=["))
        assertTrue(filter.contains("volume=-4.00dB"))
        assertTrue(filter.contains("equalizer=f=31:t=q:w=1.41:g=4.00"))
        assertTrue(filter.contains("equalizer=f=8000:t=q:w=1.41:g=2.00"))
    }
}
