package com.music.ochord

import com.music.ochord.data.canvas.*
import kotlinx.serialization.json.*
import org.junit.Assert.*
import org.junit.Test

class ReleaseCodesTest {
    private val mb = Json.parseToJsonElement("""{"title":"Rain","artist-credit":[{"name":"Example"}],"date":"2024-01-01","track-count":2,"barcode":"4006381333931"}""").jsonObject
    private val dz = Json.parseToJsonElement("""{"title":"Rain","artist":{"name":"Example"},"release_date":"2024-01-01","nb_tracks":2,"upc":"036000291452","explicit_lyrics":false}""").jsonObject

    @Test fun matchesBothCatalogues() {
        assertEquals("4006381333931", releaseCodeFrom(listOf(mb), "Rain", "Example", "2024", 2, null))
        assertEquals("036000291452", releaseCodeFrom(listOf(dz), "Rain", "Example", "2024", 2, false))
    }

    @Test fun rejectsAmbiguityAndMismatchedEditions() {
        assertNull(releaseCodeFrom(listOf(mb, dz), "Rain", "Example", "2024", 2, null))
        assertNull(releaseCodeFrom(listOf(dz), "Rain", "Example", "2024", 2, true))
        assertNull(releaseCodeFrom(listOf(mb), "Rain", "Example", "2023", 2, null))
        assertNull(releaseCodeFrom(listOf(mb), "Rain", "Example", "2024", 3, null))
    }

    @Test fun rejectsInvalidCodes() {
        listOf(null, "000000000000", "036000291451", "4006381333930", "not-a-number").forEach {
            assertNull(validReleaseCode(it))
        }
    }
}
