package io.github.flamy69.flamyplayer.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class MusicResumeTest {

    private fun track(id: Long) = Track(id, "t$id", null, null, 180_000, "/music/$id.mp3")

    private val tracks = listOf(track(1), track(2), track(2), track(4))
    private val playlist = Playlist("/music/driving.m3u", "driving", tracks)

    @Test
    fun findsTheTrackThatWasPlaying() {
        assertEquals(3, MusicResume(trackId = 4, positionMs = 12_000).indexIn(tracks))
        assertEquals(0, MusicResume(trackId = 1, positionMs = 0).indexIn(listOf(tracks[0], tracks[3])))
    }

    @Test
    fun playlistIndexWinsWhenTheSameTrackIsNamedTwice() {
        val resume = MusicResume(trackId = 2, positionMs = 4_000, playlistPath = playlist.path, playlistIndex = 2)
        assertEquals(2, resume.indexIn(tracks))
    }

    @Test
    fun stalePlaylistIndexFallsBackToTheTrackId() {
        val resume = MusicResume(trackId = 4, positionMs = 9_000, playlistPath = playlist.path, playlistIndex = 0)
        assertEquals(3, resume.indexIn(tracks))
    }

    @Test
    fun missingTrackCannotBeContinued() {
        val resume = MusicResume(trackId = 99, positionMs = 500, playlistIndex = 9)
        assertNull(resume.indexIn(tracks))
        assertNull(resume.indexIn(emptyList()))
        assertFalse(
            canContinueMusic(
                hasMusicLoaded = false,
                loadedPlaylistPath = null,
                resume = resume,
                tracks = tracks,
                playlists = listOf(playlist),
            ),
        )
    }

    @Test
    fun loadedMusicCanBeContinuedWithoutAStoredPosition() {
        assertTrue(
            canContinueMusic(
                hasMusicLoaded = true,
                loadedPlaylistPath = null,
                resume = null,
                tracks = tracks,
                playlists = emptyList(),
            ),
        )
        assertFalse(
            canContinueMusic(
                hasMusicLoaded = true,
                loadedPlaylistPath = null,
                resume = null,
                tracks = tracks,
                playlists = listOf(playlist),
                onlyPlaylistPath = playlist.path,
            ),
        )
    }

    @Test
    fun storedPositionContinuesThePlaylistItBelongsTo() {
        val resume = MusicResume(trackId = 1, positionMs = 30_000, playlistPath = playlist.path, playlistIndex = 0)
        assertTrue(
            canContinueMusic(
                hasMusicLoaded = false,
                loadedPlaylistPath = null,
                resume = resume,
                tracks = tracks,
                playlists = listOf(playlist),
            ),
        )
        assertTrue(
            canContinueMusic(
                hasMusicLoaded = false,
                loadedPlaylistPath = null,
                resume = resume,
                tracks = tracks,
                playlists = listOf(playlist),
                onlyPlaylistPath = playlist.path,
            ),
        )
        assertFalse(
            canContinueMusic(
                hasMusicLoaded = false,
                loadedPlaylistPath = null,
                resume = resume,
                tracks = tracks,
                playlists = listOf(playlist),
                onlyPlaylistPath = "/music/other.m3u",
            ),
        )
    }

    @Test
    fun nothingStoredAndNothingLoadedCannotContinue() {
        assertFalse(
            canContinueMusic(
                hasMusicLoaded = false,
                loadedPlaylistPath = null,
                resume = null,
                tracks = emptyList(),
                playlists = emptyList(),
            ),
        )
        assertFalse(
            canContinueMusic(
                hasMusicLoaded = false,
                loadedPlaylistPath = null,
                resume = MusicResume(trackId = 1, positionMs = 1_000),
                tracks = emptyList(),
                playlists = emptyList(),
            ),
        )
    }
}
