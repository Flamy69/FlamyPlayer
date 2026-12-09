package io.github.flamy69.flamyplayer.data

/**
 * Where music playback stopped, so it can be continued after an audiobook or a restart.
 * Audiobook progress is kept separately and does not replace this.
 */
data class MusicResume(
    val trackId: Long,
    val positionMs: Long,
    /** Playlist file this came from, or `null` for the one big playlist of all music. */
    val playlistPath: String? = null,
    /**
     * Place in that playlist file. A playlist may name the same track more than once,
     * so the id alone does not say which one was playing.
     */
    val playlistIndex: Int? = null,
) {
    /**
     * Index of the track to continue in [tracks], or `null` when this position does not
     * point at any of them any more.
     */
    fun indexIn(tracks: List<Track>): Int? {
        val at = playlistIndex
        if (at != null && at in tracks.indices && tracks[at].id == trackId) return at
        val found = tracks.indexOfFirst { it.id == trackId }
        return found.takeIf { it >= 0 }
    }
}

/**
 * Whether music can be continued from where it stopped.
 *
 * [hasMusicLoaded] is true when the player already has a music queue. [onlyPlaylistPath]
 * limits the check to one playlist file, as on that playlist's own screen; the music
 * screen passes `null` and accepts the big playlist as well.
 */
fun canContinueMusic(
    hasMusicLoaded: Boolean,
    loadedPlaylistPath: String?,
    resume: MusicResume?,
    tracks: List<Track>?,
    playlists: List<Playlist>,
    onlyPlaylistPath: String? = null,
): Boolean {
    if (hasMusicLoaded && (onlyPlaylistPath == null || loadedPlaylistPath == onlyPlaylistPath)) return true
    val saved = resume ?: return false
    val path = saved.playlistPath
    if (onlyPlaylistPath != null && path != onlyPlaylistPath) return false
    val queue = if (path == null) tracks else playlists.firstOrNull { it.path == path }?.tracks
    return queue != null && saved.indexIn(queue) != null
}
