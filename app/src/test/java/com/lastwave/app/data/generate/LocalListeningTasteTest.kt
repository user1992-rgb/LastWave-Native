package com.lastwave.app.data.generate

import com.lastwave.app.data.local.db.SongPlayStatsEntity
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class LocalListeningTasteTest {

    private fun stat(title: String, artist: String, listenedMs: Long, plays: Int, skips: Int = 0, lastPlayed: Long = 0) =
        SongPlayStatsEntity(
            trackKey = "$title|$artist".lowercase(), title = title, artist = artist, videoId = "id-$title",
            totalPlayTimeMs = listenedMs, playCount = plays, skipCount = skips, lastPlayedAtMillis = lastPlayed,
        )

    private val history = listOf(
        stat("Cyanide", "Normandie", 900_000, 4, lastPlayed = 5),
        stat("Just Pretend", "Bad Omens", 1_200_000, 5, lastPlayed = 3),
        stat("Like A Villain", "Bad Omens", 600_000, 3, lastPlayed = 1),
        stat("Lofi beat", "Lofi Girl", 20_000, 0, skips = 1, lastPlayed = 9),
        stat("Pop hit", "Someone", 200_000, 1, skips = 3, lastPlayed = 8),
    )

    @Test
    fun `ranks what was really listened to and drops samples and skips`() {
        val taste = LocalListeningTaste.from(history)

        assertEquals(listOf("Just Pretend", "Cyanide", "Like A Villain"), taste.topTracks.map { it.name })
        assertEquals("Cyanide", taste.recentTracks.first().name)
        assertEquals(listOf("Bad Omens", "Normandie"), taste.topArtists)
    }

    @Test
    fun `tracks stay playable and empty history stays empty`() {
        assertEquals("https://music.youtube.com/watch?v=id-Just Pretend", LocalListeningTaste.from(history).topTracks.first().url)
        assertTrue(LocalListeningTaste.from(emptyList()).isEmpty)
    }
}
