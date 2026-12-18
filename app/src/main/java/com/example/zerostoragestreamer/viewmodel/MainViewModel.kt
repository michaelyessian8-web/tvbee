package com.example.zerostoragestreamer.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.zerostoragestreamer.data.database.AppDatabase
import com.example.zerostoragestreamer.data.dao.MediaItemDao
import com.example.zerostoragestreamer.data.model.MediaItem
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class MainViewModel(application: Application) : AndroidViewModel(application) {
    private val database = AppDatabase.getInstance(application)
    private val dao = database.mediaItemDao()

    private val _movies = MutableStateFlow<List<MediaItem>>(emptyList())
    val movies: StateFlow<List<MediaItem>> = _movies

    private val _shows = MutableStateFlow<List<MediaItem>>(emptyList())
    val shows: StateFlow<List<MediaItem>> = _shows

    init {
        viewModelScope.launch {
            dao.getAllMovies().collect { _movies.value = it }
            dao.getAllShows().collect { _shows.value = it }
        }
    }

    fun addMediaItem(item: MediaItem) {
        viewModelScope.launch {
            dao.insert(item)
        }
    }
}