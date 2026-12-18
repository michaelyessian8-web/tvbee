package com.example.zerostoragestreamer.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.zerostoragestreamer.repository.TorrServerRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class SettingsViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = TorrServerRepository(application)
    private val _isServerAlive = MutableStateFlow(false)
    val isServerAlive: StateFlow<Boolean> = _isServerAlive

    init {
        viewModelScope.launch {
            _isServerAlive.value = repository.isServerAlive()
        }
    }

    fun enforceRamMode() = viewModelScope.launch {
        repository.enforceRamOnlyMode()
    }

    fun releaseStream(hash: String) = viewModelScope.launch {
        repository.releaseStream(hash)
    }
}