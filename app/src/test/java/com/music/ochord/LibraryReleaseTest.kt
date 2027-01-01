package com.music.ochord

import com.music.ochord.data.LibraryIndex
import com.music.ochord.data.matchesSearch
import com.music.ochord.data.model.Song
import com.music.ochord.playback.albumSequence
import org.junit.Assert.*
import org.junit.Test

class LibraryReleaseTest {
    private val first = Song("a","Summer","François", null, albumId="9", albumName="Gold",trackNumber=1)
    private val second = first.copy(videoId="b",title="New",trackNumber=2)
    @Test fun nextSongKeepsOriginalTransition() {
        assertTrue(albumSequence(first, second))
        assertFalse(albumSequence(second, first))
        assertFalse(albumSequence(first, second.copy(albumId="10")))
        assertFalse(albumSequence(first, first))
        assertFalse(albumSequence(first, second.copy(trackNumber=5)))
    }
    @Test fun searchHonoursAlbumsUnicodeAndPartialWords() {
        val songs = listOf(first, second, Song("c","Azul","مرحبا",null))
        val index = LibraryIndex(songs)
        for (query in listOf("SUM","MM","ranç","FRANÇOIS","gold","Z","رح","XYZ"))
            assertEquals(songs.filter { it.matchesSearch(query) },index.find(query))
    }
    @Test fun guestBookmarksSurviveReloadAndDeduplicatePlaylistAliases() {
        val entry = GuestRelease("VLPL123", "Mix", "", null, true)
        val album = GuestRelease("MPRE1", "Album", "Artist", "cover", false)
        val restored = GuestRelease.decode(GuestRelease.encode(entry.update(listOf(album), true)))
        assertEquals(listOf(entry, album), restored)
        val alias = entry.copy(id = "PL123")
        assertEquals(listOf(alias, album), alias.update(restored, true))
        assertEquals(listOf(album), alias.update(restored, false))
    }
}
