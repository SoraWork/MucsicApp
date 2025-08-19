package com.hoaiphong.composeui.data.repository.impl

import com.hoaiphong.composeui.data.local.SongLocal
import com.hoaiphong.composeui.data.local.model.entity.Playlist
import com.hoaiphong.composeui.data.local.model.entity.PlaylistSongCrossRef
import com.hoaiphong.composeui.data.local.model.entity.Song
import com.hoaiphong.composeui.data.local.model.entity.relations.PlaylistWithSongs
import com.hoaiphong.composeui.data.local.room.dao.PlayListDAO
import com.hoaiphong.composeui.data.local.room.dao.PlaylistSongCrossRefDAO
import com.hoaiphong.composeui.data.local.room.dao.SongDAO
import com.hoaiphong.composeui.data.local.toEntity
import com.hoaiphong.composeui.data.repository.PlaylistRepository
import kotlinx.coroutines.flow.Flow

class PlaylistRepositoryImpl(
    private val playListDAO: PlayListDAO,
    private val songDAO: SongDAO,
    private val crossRefDAO: PlaylistSongCrossRefDAO
) : PlaylistRepository {

    override suspend fun getAllPlaylists(): List<Playlist> {
        return playListDAO.getAllPlaylist()
    }

    override suspend fun getPlaylistWithSongs(playlistId: Long): PlaylistWithSongs? {
        return playListDAO.getPlaylistWithSongsById(playlistId) 
    }

    override suspend fun getPlaylistByName(name: String, ownerUsername: String): Playlist? {
        return playListDAO.findByNameAndOwner(name, ownerUsername)
    }

    override suspend fun getPlaylistWithSongsById(id: Long): PlaylistWithSongs? {
        return playListDAO.getPlaylistWithSongsById(id)
    }

    override suspend fun addPlaylist(name: String, ownerUsername: String): Playlist? {
        val existing = playListDAO.findByNameAndOwner(name, ownerUsername)
        val playlistId = if (existing != null) {
            existing.playlistId
        } else {
            val newId = playListDAO.insertPlaylist(
                Playlist(name = name, ownerUsername = ownerUsername)
            )
            newId
        }
        return playListDAO.getPlaylistWithSongsById(playlistId)?.let { it.playlist }
    }

    override suspend fun addSongToPlaylist(playlistId: Long, song: SongLocal) {
        val songEntity = song.toEntity()
        songDAO.insertSong(songEntity)
        crossRefDAO.addSongToPlaylist(
            PlaylistSongCrossRef(
                playlistId = playlistId,
                songId = song.id
            )
        )
    }

    override suspend fun renamePlaylist(playlistId: Long, newName: String, ownerUsername: String): Boolean {
        val existing = playListDAO.findByNameAndOwner(newName, ownerUsername)
        if (existing != null) return false
        playListDAO.renamePlaylist(playlistId, newName, ownerUsername) 
        return true
    }

    override suspend fun removePlaylist(playlistId: Long) {
        playListDAO.deletePlaylistById(playlistId)
        crossRefDAO.deleteAllPlaylistSongCrossRefByPlaylistId(playlistId)
    }

    override suspend fun removeSongFromPlaylist(playlistId: Long, songId: Long) {
        crossRefDAO.deleteByPlaylistSongCrossRefIds(playlistId, songId)
    }

    override suspend fun getPlaylistsWithSongs(username: String): Flow<List<PlaylistWithSongs>> {
        return playListDAO.getPlaylistsWithSongsByUsername(username)
    }

    override suspend fun getPlaylistWithSongsByName(name: String, ownerUsername: String): PlaylistWithSongs? {
        val playlist = playListDAO.findByNameAndOwner(name, ownerUsername) ?: return null
        return playListDAO.getPlaylistWithSongsById(playlist.playlistId)
    }

    override suspend fun getSongsByIds(songIds: List<Long>): List<Song> {
        return songDAO.getSongsByIds(songIds)
    }
}
