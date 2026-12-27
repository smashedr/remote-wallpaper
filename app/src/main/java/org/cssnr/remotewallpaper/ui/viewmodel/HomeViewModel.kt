package org.cssnr.remotewallpaper.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import org.cssnr.remotewallpaper.data.SettingsRepository
import org.cssnr.remotewallpaper.data.remote.RemoteDatabase
import org.cssnr.remotewallpaper.data.remote.RemoteRepository
import org.cssnr.remotewallpaper.work.WallpaperScheduler

data class HomeState(
    val homeEnabled: Boolean = false,
    val lockEnabled: Boolean = false,
    val homeIntervalMinutes: Int = SettingsRepository.DEFAULT_UPDATE_INTERVAL_MINUTES,
    val lockIntervalMinutes: Int = SettingsRepository.DEFAULT_UPDATE_INTERVAL_MINUTES,
    val homeEnabledRemoteCount: Int = 0,
    val lockEnabledRemoteCount: Int = 0,
)

class HomeViewModel(application: Application) : AndroidViewModel(application) {

    private val settingsRepository = SettingsRepository(application)
    private val remoteRepository = RemoteRepository(
        RemoteDatabase.getInstance(application).remoteDao(),
    )

    val state: StateFlow<HomeState?> = combine(
        settingsRepository.homeEnabled,
        settingsRepository.lockEnabled,
        settingsRepository.homeIntervalMinutes,
        settingsRepository.lockIntervalMinutes,
        remoteRepository.remotes,
    ) { homeEnabled, lockEnabled, homeIntervalMinutes, lockIntervalMinutes, remotes ->
        val enabledRemotes = remotes.filter { it.enabled }
        HomeState(
            homeEnabled = homeEnabled,
            lockEnabled = lockEnabled,
            homeIntervalMinutes = homeIntervalMinutes,
            lockIntervalMinutes = lockIntervalMinutes,
            homeEnabledRemoteCount = enabledRemotes.count { it.homeScreen },
            lockEnabledRemoteCount = enabledRemotes.count { it.lockScreen },
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = null,
    )

    fun setHomeEnabled(enabled: Boolean) {
        viewModelScope.launch {
            settingsRepository.setHomeEnabled(enabled)
            WallpaperScheduler.sync(getApplication())
        }
    }

    fun setLockEnabled(enabled: Boolean) {
        viewModelScope.launch {
            settingsRepository.setLockEnabled(enabled)
            WallpaperScheduler.sync(getApplication())
        }
    }

    fun setHomeIntervalMinutes(minutes: Int) {
        viewModelScope.launch {
            settingsRepository.setHomeIntervalMinutes(minutes)
            WallpaperScheduler.sync(getApplication())
        }
    }

    fun setLockIntervalMinutes(minutes: Int) {
        viewModelScope.launch {
            settingsRepository.setLockIntervalMinutes(minutes)
            WallpaperScheduler.sync(getApplication())
        }
    }
}
