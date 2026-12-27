package org.cssnr.remotewallpaper.data

import android.content.Context
import android.content.SharedPreferences
import android.preference.PreferenceManager
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.settingsDataStore: DataStore<Preferences> by preferencesDataStore(name = "settings")

enum class ThemeMode {
    SYSTEM,
    DARK,
    LIGHT;

    companion object {
        fun fromName(name: String?): ThemeMode =
            entries.firstOrNull { it.name == name } ?: SYSTEM
    }
}

class SettingsRepository(private val context: Context) {

    private object Keys {
        val DYNAMIC_COLOR = booleanPreferencesKey("dynamic_color")
        val SEED_HUE = floatPreferencesKey("seed_hue")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val PURE_BLACK = booleanPreferencesKey("pure_black")
        val HOME_ENABLED = booleanPreferencesKey("home_enabled")
        val LOCK_ENABLED = booleanPreferencesKey("lock_enabled")
        val HOME_INTERVAL_MINUTES = intPreferencesKey("home_interval_minutes")
        val LOCK_INTERVAL_MINUTES = intPreferencesKey("lock_interval_minutes")
        val LAST_HOME_UPDATE = longPreferencesKey("last_home_update")
        val LAST_LOCK_UPDATE = longPreferencesKey("last_lock_update")
        val HOME_REMOTE_CURSOR = longPreferencesKey("home_remote_cursor")
        val LOCK_REMOTE_CURSOR = longPreferencesKey("lock_remote_cursor")
        const val CRASH_REPORTING = "acra.enable"
        const val CRASH_DISABLE_COUNT = "ui_acra_disable_count"
        const val ANALYTICS_ENABLED = "analytics.enable"
    }

    // Preferences that must be readable synchronously (ACRA and Analytics).
    @Suppress("DEPRECATION")
    private val sharedPreferences: SharedPreferences =
        PreferenceManager.getDefaultSharedPreferences(context)

    // Dynamic defaults to true so a fresh install follows the wallpaper on Android 12+.
    // Below Android 12 the theme layer falls back to the baseline, so the default is harmless.
    // The static seed is a hue on the vivid ramp; the default is the hue of the Material 3
    // baseline purple, so the slider, preview, and theme all agree on one value.
    val dynamicColor: Flow<Boolean> = context.settingsDataStore.data
        .map { preferences -> preferences[Keys.DYNAMIC_COLOR] ?: true }

    val seedHue: Flow<Float> = context.settingsDataStore.data
        .map { preferences -> preferences[Keys.SEED_HUE] ?: DEFAULT_SEED_HUE }

    val themeMode: Flow<ThemeMode> = context.settingsDataStore.data
        .map { preferences ->
            ThemeMode.fromName(preferences[Keys.THEME_MODE])
        }

    val pureBlack: Flow<Boolean> = context.settingsDataStore.data
        .map { preferences -> preferences[Keys.PURE_BLACK] ?: false }

    val homeEnabled: Flow<Boolean> = context.settingsDataStore.data
        .map { preferences -> preferences[Keys.HOME_ENABLED] ?: false }

    val lockEnabled: Flow<Boolean> = context.settingsDataStore.data
        .map { preferences -> preferences[Keys.LOCK_ENABLED] ?: false }

    val homeIntervalMinutes: Flow<Int> = context.settingsDataStore.data
        .map { preferences -> preferences[Keys.HOME_INTERVAL_MINUTES] ?: DEFAULT_UPDATE_INTERVAL_MINUTES }

    val lockIntervalMinutes: Flow<Int> = context.settingsDataStore.data
        .map { preferences -> preferences[Keys.LOCK_INTERVAL_MINUTES] ?: DEFAULT_UPDATE_INTERVAL_MINUTES }

    val lastHomeUpdate: Flow<Long> = context.settingsDataStore.data
        .map { preferences -> preferences[Keys.LAST_HOME_UPDATE] ?: 0L }

    val lastLockUpdate: Flow<Long> = context.settingsDataStore.data
        .map { preferences -> preferences[Keys.LAST_LOCK_UPDATE] ?: 0L }

    val homeRemoteCursor: Flow<Long> = context.settingsDataStore.data
        .map { preferences -> preferences[Keys.HOME_REMOTE_CURSOR] ?: 0L }

    val lockRemoteCursor: Flow<Long> = context.settingsDataStore.data
        .map { preferences -> preferences[Keys.LOCK_REMOTE_CURSOR] ?: 0L }

    val crashReporting: Flow<Boolean> = callbackFlow {
        val listener = SharedPreferences.OnSharedPreferenceChangeListener { _, key ->
            if (key == Keys.CRASH_REPORTING) {
                trySend(sharedPreferences.getBoolean(Keys.CRASH_REPORTING, true))
            }
        }
        sharedPreferences.registerOnSharedPreferenceChangeListener(listener)
        trySend(sharedPreferences.getBoolean(Keys.CRASH_REPORTING, true))
        awaitClose { sharedPreferences.unregisterOnSharedPreferenceChangeListener(listener) }
    }

    val crashDisableCount: Flow<Int> = callbackFlow {
        val listener = SharedPreferences.OnSharedPreferenceChangeListener { _, key ->
            if (key == Keys.CRASH_DISABLE_COUNT) {
                trySend(sharedPreferences.getInt(Keys.CRASH_DISABLE_COUNT, 0))
            }
        }
        sharedPreferences.registerOnSharedPreferenceChangeListener(listener)
        trySend(sharedPreferences.getInt(Keys.CRASH_DISABLE_COUNT, 0))
        awaitClose { sharedPreferences.unregisterOnSharedPreferenceChangeListener(listener) }
    }

    val analyticsEnabled: Flow<Boolean> = callbackFlow {
        val listener = SharedPreferences.OnSharedPreferenceChangeListener { _, key ->
            if (key == Keys.ANALYTICS_ENABLED) {
                trySend(sharedPreferences.getBoolean(Keys.ANALYTICS_ENABLED, true))
            }
        }
        sharedPreferences.registerOnSharedPreferenceChangeListener(listener)
        trySend(sharedPreferences.getBoolean(Keys.ANALYTICS_ENABLED, true))
        awaitClose { sharedPreferences.unregisterOnSharedPreferenceChangeListener(listener) }
    }

    suspend fun setDynamicColor(enabled: Boolean) {
        context.settingsDataStore.edit { preferences ->
            preferences[Keys.DYNAMIC_COLOR] = enabled
        }
    }

    suspend fun setSeedHue(hue: Float) {
        context.settingsDataStore.edit { preferences ->
            preferences[Keys.SEED_HUE] = hue
        }
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        context.settingsDataStore.edit { preferences ->
            preferences[Keys.THEME_MODE] = mode.name
        }
    }

    suspend fun setPureBlack(enabled: Boolean) {
        context.settingsDataStore.edit { preferences ->
            preferences[Keys.PURE_BLACK] = enabled
        }
    }

    suspend fun setHomeEnabled(enabled: Boolean) {
        context.settingsDataStore.edit { preferences ->
            preferences[Keys.HOME_ENABLED] = enabled
        }
    }

    suspend fun setLockEnabled(enabled: Boolean) {
        context.settingsDataStore.edit { preferences ->
            preferences[Keys.LOCK_ENABLED] = enabled
        }
    }

    suspend fun setHomeIntervalMinutes(minutes: Int) {
        context.settingsDataStore.edit { preferences ->
            preferences[Keys.HOME_INTERVAL_MINUTES] = minutes.coerceAtLeast(MIN_UPDATE_INTERVAL_MINUTES)
        }
    }

    suspend fun setLockIntervalMinutes(minutes: Int) {
        context.settingsDataStore.edit { preferences ->
            preferences[Keys.LOCK_INTERVAL_MINUTES] = minutes.coerceAtLeast(MIN_UPDATE_INTERVAL_MINUTES)
        }
    }

    suspend fun setLastHomeUpdate(epochMillis: Long) {
        context.settingsDataStore.edit { preferences ->
            preferences[Keys.LAST_HOME_UPDATE] = epochMillis
        }
    }

    suspend fun setLastLockUpdate(epochMillis: Long) {
        context.settingsDataStore.edit { preferences ->
            preferences[Keys.LAST_LOCK_UPDATE] = epochMillis
        }
    }

    suspend fun setHomeRemoteCursor(remoteId: Long) {
        context.settingsDataStore.edit { preferences ->
            preferences[Keys.HOME_REMOTE_CURSOR] = remoteId
        }
    }

    suspend fun setLockRemoteCursor(remoteId: Long) {
        context.settingsDataStore.edit { preferences ->
            preferences[Keys.LOCK_REMOTE_CURSOR] = remoteId
        }
    }

    suspend fun snapshot(): WallpaperSettingsSnapshot {
        val prefs = context.settingsDataStore.data.first()
        return WallpaperSettingsSnapshot(
            homeEnabled = prefs[Keys.HOME_ENABLED] ?: false,
            lockEnabled = prefs[Keys.LOCK_ENABLED] ?: false,
            homeIntervalMinutes = prefs[Keys.HOME_INTERVAL_MINUTES] ?: DEFAULT_UPDATE_INTERVAL_MINUTES,
            lockIntervalMinutes = prefs[Keys.LOCK_INTERVAL_MINUTES] ?: DEFAULT_UPDATE_INTERVAL_MINUTES,
            lastHomeUpdate = prefs[Keys.LAST_HOME_UPDATE] ?: 0L,
            lastLockUpdate = prefs[Keys.LAST_LOCK_UPDATE] ?: 0L,
            homeRemoteCursor = prefs[Keys.HOME_REMOTE_CURSOR] ?: 0L,
            lockRemoteCursor = prefs[Keys.LOCK_REMOTE_CURSOR] ?: 0L,
        )
    }

    fun isAnalyticsEnabled(): Boolean =
        sharedPreferences.getBoolean(Keys.ANALYTICS_ENABLED, true)

    fun setAnalyticsEnabled(enabled: Boolean) {
        sharedPreferences.edit().putBoolean(Keys.ANALYTICS_ENABLED, enabled).apply()
    }

    fun enableCrashReporting() {
        sharedPreferences.edit().putBoolean(Keys.CRASH_REPORTING, true).apply()
    }

    fun confirmCrashReportingDisable() {
        val count = sharedPreferences.getInt(Keys.CRASH_DISABLE_COUNT, 0)
        sharedPreferences.edit()
            .putBoolean(Keys.CRASH_REPORTING, false)
            .putInt(
                Keys.CRASH_DISABLE_COUNT,
                (count + 1).coerceAtMost(MAX_CRASH_DISABLE_PROMPTS),
            )
            .apply()
    }

    companion object {
        // Hue of the Material 3 baseline purple (#6750A4) on the vivid (S=V=1) ramp.
        const val DEFAULT_SEED_HUE = 256.43f
        const val MAX_CRASH_DISABLE_PROMPTS = 2
        const val MIN_UPDATE_INTERVAL_MINUTES = 15
        const val DEFAULT_UPDATE_INTERVAL_MINUTES = 60
        val UPDATE_INTERVAL_OPTIONS_MINUTES = listOf(15, 30, 60, 180, 360, 720, 1440)
    }
}

data class WallpaperSettingsSnapshot(
    val homeEnabled: Boolean,
    val lockEnabled: Boolean,
    val homeIntervalMinutes: Int,
    val lockIntervalMinutes: Int,
    val lastHomeUpdate: Long,
    val lastLockUpdate: Long,
    val homeRemoteCursor: Long,
    val lockRemoteCursor: Long,
)