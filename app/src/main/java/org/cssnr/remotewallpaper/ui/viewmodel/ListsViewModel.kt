package org.cssnr.remotewallpaper.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import org.cssnr.remotewallpaper.data.SettingsRepository
import org.cssnr.remotewallpaper.data.RemoteWallpaperDatabase
import org.cssnr.remotewallpaper.data.RemoteWallpaperEntity
import org.cssnr.remotewallpaper.data.RemoteWallpaperRepository

class ListsViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = RemoteWallpaperRepository(RemoteWallpaperDatabase.get(application).todoListDao())
    private val settingsRepository = SettingsRepository(application)

    val lists: StateFlow<List<RemoteWallpaperEntity>> = repository.observeLists()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList(),
        )

    val listsLoaded: StateFlow<Boolean> = repository.observeLists()
        .map { true }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = false,
        )

    fun onOpenList(listId: Long) {
        viewModelScope.launch {
            settingsRepository.setLastOpenedListId(listId)
        }
    }

    fun addList(name: String) {
        viewModelScope.launch {
            repository.addList(name)
        }
    }

    fun deleteList(list: RemoteWallpaperEntity) {
        viewModelScope.launch {
            repository.deleteList(list)
        }
    }

    fun renameList(list: TodoListEntity, newName: String) {
        viewModelScope.launch {
            repository.renameList(list, newName)
        }
    }
}