package com.music.ochord

import com.music.ochord.data.LibraryIndex
import com.music.ochord.data.model.Song
import com.music.ochord.data.sources.SourceResolver
import org.junit.Assert.assertEquals
import org.junit.Test

class InstantLibraryTest {
    @Test fun narrowingAndDeleting() {
        val songs = List(40) { Song(it.toString(),if (it==5) "Zebra" else "Moon", "River",null) }
        val index = LibraryIndex(songs)
        for (term in listOf("ze","zeb","zebra","zebras","ze","river","moon","Moon")) {
            assertEquals(songs.filter { it.title.contains(term,true) || it.artist.contains(term,true) },index.find(term))
        }
    }
}