package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface CustomPlaylistDao {
    @Query("SELECT * FROM custom_playlists ORDER BY createdAt DESC")
    fun getAllPlaylists(): Flow<List<CustomPlaylistEntity>>

    @Query("SELECT * FROM playlist_items ORDER BY playlistId ASC, position ASC, addedAt ASC")
    fun getAllPlaylistItems(): Flow<List<PlaylistItemEntity>>

    @Query("SELECT * FROM playlist_items WHERE playlistId = :playlistId ORDER BY position ASC, addedAt ASC")
    suspend fun getItemsForPlaylistOnce(playlistId: String): List<PlaylistItemEntity>

    @Query("SELECT COALESCE(MAX(position), -1) FROM playlist_items WHERE playlistId = :playlistId")
    suspend fun getMaxPosition(playlistId: String): Int

    @Upsert
    suspend fun upsertPlaylist(playlist: CustomPlaylistEntity)

    @Query("UPDATE custom_playlists SET name = :newName WHERE id = :playlistId")
    suspend fun renamePlaylist(playlistId: String, newName: String)

    @Query("DELETE FROM custom_playlists WHERE id = :playlistId")
    suspend fun deletePlaylist(playlistId: String)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertPlaylistItem(item: PlaylistItemEntity)

    @Query("DELETE FROM playlist_items WHERE playlistId = :playlistId AND cartoonId = :cartoonId")
    suspend fun removePlaylistItem(playlistId: String, cartoonId: String)

    @Query("UPDATE playlist_items SET position = :position WHERE playlistId = :playlistId AND cartoonId = :cartoonId")
    suspend fun updateItemPosition(playlistId: String, cartoonId: String, position: Int)

    @Transaction
    suspend fun reorderPlaylistItems(playlistId: String, orderedCartoonIds: List<String>) {
        orderedCartoonIds.forEachIndexed { index, id ->
            updateItemPosition(playlistId, id, index)
        }
    }

    @Query("DELETE FROM custom_playlists")
    suspend fun clearAllPlaylists()
}
