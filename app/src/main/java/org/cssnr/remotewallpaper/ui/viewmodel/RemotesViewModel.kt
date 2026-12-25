package org.cssnr.remotewallpaper.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import org.cssnr.remotewallpaper.data.remote.Remote
import org.cssnr.remotewallpaper.data.remote.RemoteDatabase
import org.cssnr.remotewallpaper.data.remote.RemoteRepository
import org.cssnr.remotewallpaper.data.remote.ScreenTarget

class RemotesViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = RemoteRepository(
        RemoteDatabase.getInstance(application).remoteDao(),
    )

    val remotes: StateFlow<List<Remote>> = repository.remotes.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = emptyList(),
    )

    fun addRemote(
        url: String,
        screenTarget: ScreenTarget,
        enabled: Boolean,
        onDone: () -> Unit = {},
    ) {
        val trimmed = url.trim()
        if (trimmed.isEmpty()) return
        viewModelScope.launch {
            repository.add(
                Remote(
                    url = trimmed,
                    screenTargetName = screenTarget.name,
                    enabled = enabled,
                ),
            )
            onDone()
        }
    }

    fun setEnabled(remote: Remote, enabled: Boolean) {
        viewModelScope.launch {
            repository.update(remote.copy(enabled = enabled))
        }
    }

    fun delete(remote: Remote) {
        viewModelScope.launch {
            repository.delete(remote)
        }
    }
}
