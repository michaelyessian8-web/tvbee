package com.example.zerostoragestreamer.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.zerostoragestreamer.data.database.AppDatabase
import com.example.zerostoragestreamer.data.dao.MediaItemDao
import com.example.zerostoragestreamer.data.model.MediaItem
import com.example.zerostoragestreamer.network.TmdbRepository
import com.example.zerostoragestreamer.util.MagnetParser
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class AddMagnetViewModel(application: Application) : AndroidViewModel(application) {
    private val database = AppDatabase.getInstance(application)
    private val dao = database.mediaItemDao()
    private val tmdbRepo = TmdbRepository(BuildConfig.TMDB_API_KEY, application)

    private val _magnetResult = MutableStateFlow<Result<MediaItem>>(Result.success(null))
    val magnetResult: StateFlow<Result<MediaItem>> = _magnetResult

    fun parseMagnetAndSearch(uri: String) {
        viewModelScope.launch {
            val parsed = MagnetParser.parse(uri)
            if (parsed == null) {
                _magnetResult.value = Result.failure(IllegalArgumentException("Invalid magnet URI"))
                return@launch
            }

            val item = tmdbRepo.searchAndCreateItem(uri)
            _magnetResult.value = item?.let { Result.success(it) } ?: Result.failure(IllegalStateException("Failed to resolve TMDB data"))
        }
    }

    fun saveItem(item: MediaItem) {
        viewModelScope.launch {
            dao.insert(item)
        }
    }
}