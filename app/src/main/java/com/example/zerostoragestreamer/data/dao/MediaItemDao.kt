package com.example.zerostoragestreamer.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.example.zerostoragestreamer.data.model.MediaItem
import kotlinx.coroutines.flow.Flow

@Dao
interface MediaItemDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(item: MediaItem): Long

    @Query("SELECT * FROM media_items WHERE mediaType = 'movie' ORDER BY addedAt DESC")
    fun getAllMovies(): Flow<List<MediaItem>>

    @Query("SELECT * FROM media_items WHERE mediaType = 'tv' ORDER BY tmdbId, seasonNumber, episodeNumber")
    fun getAllShows(): Flow<List<MediaItem>>

    @Query("SELECT * FROM media_items WHERE tmdbId = :tmdbId AND seasonNumber = :season ORDER BY episodeNumber")
    fun getEpisodes(tmdbId: Int, season: Int): Flow<List<MediaItem>>

    @Query("SELECT * FROM media_items WHERE id = :id")
    suspend fun getById(id: Long): MediaItem?

    @Query("DELETE FROM media_items WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Transaction
    suspend fun upsert(item: MediaItem) {
        if (existsById(item.id)) {
            update(item)
        } else {
            insert(item)
        }
    }

    @Query("SELECT EXISTS(SELECT 1 FROM media_items WHERE id = :id)")
    suspend fun existsById(id: Long): Boolean

    @Query("UPDATE media_items SET title = :title, overview = :overview, posterUrl = :posterUrl, backdropUrl = :backdropUrl, magnetUri = :magnetUri, seasonNumber = :season, episodeNumber = :episode, addedAt = :addedAt WHERE id = :id")
    suspend fun update(item: MediaItem)

    @Query("DELETE FROM media_items WHERE id = :id")
    suspend fun delete(item: MediaItem)
}