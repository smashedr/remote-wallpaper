package org.cssnr.remotewallpaper.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import org.cssnr.remotewallpaper.Analytics
import org.cssnr.remotewallpaper.data.SettingsRepository
import org.cssnr.remotewallpaper.data.ThemeMode

data class SettingsState(
    val dynamicColor: Boolean = true,
    val seedHue: Float = SettingsRepository.DEFAULT_SEED_HUE,
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val pureBlack: Boolean = false,
    val crashReporting: Boolean = true,
    val crashDisableCount: Int = 0,
    val analyticsEnabled: Boolean = true,
)

class SettingsViewModel(application: Application) : AndroidViewModel(application) {

    private val settingsRepository = SettingsRepository(application)

    val settings: StateFlow<SettingsState?> = combine(
        combine(
            settingsRepository.dynamicColor,
            settingsRepository.seedHue,
            settingsRepository.themeMode,
        ) { dynamicColor, seedHue, themeMode ->
            Triple(dynamicColor, seedHue, themeMode)
        },
        combine(
            settingsRepository.pureBlack,
            settingsRepository.crashReporting,
            settingsRepository.crashDisableCount,
        ) { pureBlack, crashReporting, crashDisableCount ->
            Triple(pureBlack, crashReporting, crashDisableCount)
        },
        settingsRepository.analyticsEnabled,
    ) { appearance, other, analyticsEnabled ->
        SettingsState(
            dynamicColor = appearance.first,
            seedHue = appearance.second,
            themeMode = appearance.third,
            pureBlack = other.first,
            crashReporting = other.second,
            crashDisableCount = other.third,
            analyticsEnabled = analyticsEnabled,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = null,
    )

    fun setDynamicColor(enabled: Boolean) {
        viewModelScope.launch {
            settingsRepository.setDynamicColor(enabled)
        }
    }

    fun setSeedHue(hue: Float) {
        viewModelScope.launch {
            settingsRepository.setSeedHue(hue)
        }
    }

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch {
            settingsRepository.setThemeMode(mode)
        }
    }

    fun setPureBlack(enabled: Boolean) {
        viewModelScope.launch {
            settingsRepository.setPureBlack(enabled)
        }
    }

    fun enableCrashReporting() {
        viewModelScope.launch {
            settingsRepository.enableCrashReporting()
        }
    }

    fun confirmCrashReportingDisable() {
        viewModelScope.launch {
            settingsRepository.confirmCrashReportingDisable()
            Analytics.trackEvent("disable_acra")
        }
    }

    fun setAnalyticsEnabled(enabled: Boolean) {
        if (enabled) {
            settingsRepository.setAnalyticsEnabled(true)
            Analytics.trackEvent("analytics_enabled")
        } else {
            Analytics.trackEvent("disable_analytics")
            settingsRepository.setAnalyticsEnabled(false)
        }
    }
}