package com.example.zerostoragestreamer.repository

import com.example.zerostoragestreamer.data.database.AppDatabase
import com.example.zerostoragestreamer.data.dao.MediaItemDao
import com.example.zerostoragestreamer.data.model.MediaItem
import kotlinx.coroutines.flow.Flow

class MediaRepository(private val dao: MediaItemDao) {

    fun getAllMovies(): Flow<List<MediaItem>> = dao.getAllMovies()
    fun getAllShows(): Flow<List<MediaItem>> = dao.getAllShows()
    fun getEpisodes(tmdbId: Int, season: Int): Flow<List<MediaItem>> = dao.getEpisodes(tmdbId, season)
    suspend fun insert(item: MediaItem) = dao.insert(item)
    suspend fun delete(item: MediaItem) = dao.delete(item)
}