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

class RemotesViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = RemoteRepository(
        RemoteDatabase.getInstance(application).remoteDao(),
    )

    val remotes: StateFlow<List<Remote>> = repository.remotes.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = emptyList(),
    )

    suspend fun getRemote(id: Long): Remote? = repository.getById(id)

    fun addRemote(
        url: String,
        lockScreen: Boolean,
        homeScreen: Boolean,
        enabled: Boolean,
        onDone: () -> Unit = {},
    ) {
        val trimmed = url.trim()
        if (trimmed.isEmpty()) return
        viewModelScope.launch {
            repository.add(
                Remote(
                    url = trimmed,
                    lockScreen = lockScreen,
                    homeScreen = homeScreen,
                    enabled = enabled,
                ),
            )
            onDone()
        }
    }

    fun updateRemote(
        id: Long,
        url: String,
        lockScreen: Boolean,
        homeScreen: Boolean,
        enabled: Boolean,
        onDone: () -> Unit = {},
    ) {
        val trimmed = url.trim()
        if (trimmed.isEmpty()) return
        viewModelScope.launch {
            repository.getById(id)?.let { remote ->
                repository.update(
                    remote.copy(
                        url = trimmed,
                        lockScreen = lockScreen,
                        homeScreen = homeScreen,
                        enabled = enabled,
                    ),
                )
            }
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

    fun deleteByIds(ids: Set<Long>) {
        if (ids.isEmpty()) return
        // Stay comfortably below SQLite's bound-parameter limit for large selections.
        viewModelScope.launch {
            ids.chunked(500).forEach { chunk ->
                repository.deleteByIds(chunk)
            }
        }
    }
}
