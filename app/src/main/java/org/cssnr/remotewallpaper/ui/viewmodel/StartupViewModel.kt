package org.cssnr.remotewallpaper.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.seconds

class StartupViewModel(application: Application) : AndroidViewModel(application) {

    private val _shouldKeepSplash = MutableStateFlow(true)
    val shouldKeepSplash: StateFlow<Boolean> = _shouldKeepSplash

    init {
        viewModelScope.launch {
            delay(5.seconds)
            _shouldKeepSplash.value = false
        }
    }

    fun markReady() {
        _shouldKeepSplash.value = false
    }
}
