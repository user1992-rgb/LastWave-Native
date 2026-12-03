package com.lastwave.app.data.generate

import com.lastwave.app.data.local.db.SongPlayStatsEntity

/**
 * Taste built from what actually played on this device. Without Last.fm or a
 * YouTube account the profile used to fall back to global charts, so a guest
 * who only listens to metal got the same Home as everyone else even though
 * every play was already recorded in `song_play_stats`.
 */
internal data class LocalListeningTaste(
    val topTracks: List<GeneratedTrack>,
    val recentTracks: List<GeneratedTrack>,
    val topArtists: List<String>,
) {
    val isEmpty: Boolean get() = topTracks.isEmpty()

    companion object {
        /** Shorter than this and the song was sampled, not listened to. */
        const val MIN_LISTENED_MS = 45_000L
        const val WINDOW_DAYS = 90

        fun from(stats: List<SongPlayStatsEntity>, limit: Int = 50): LocalListeningTaste {
            // Mostly-skipped songs are a "no", not a taste signal.
            val listened = stats.filter {
                it.title.isNotBlank() && it.artist.isNotBlank() &&
                    it.totalPlayTimeMs >= MIN_LISTENED_MS && it.skipCount <= it.playCount
            }
            val top = listened.sortedByDescending { it.totalPlayTimeMs }.take(limit)
            val recent = listened.sortedByDescending { it.lastPlayedAtMillis }.take(limit)
            val artists = listened.groupBy { it.artist.trim().lowercase() }
                .values
                .sortedByDescending { plays -> plays.sumOf { it.totalPlayTimeMs } }
                .map { it.first().artist.trim() }
                .take(30)
            return LocalListeningTaste(top.map(::toTrack), recent.map(::toTrack), artists)
        }

        private fun toTrack(s: SongPlayStatsEntity) = GeneratedTrack(
            name = s.title,
            artist = s.artist,
            artworkUrl = s.artworkUrl,
            url = s.videoId?.takeIf(String::isNotBlank)?.let { "https://music.youtube.com/watch?v=$it" }.orEmpty(),
            playcount = s.playCount.toLong(),
        )
    }
}
