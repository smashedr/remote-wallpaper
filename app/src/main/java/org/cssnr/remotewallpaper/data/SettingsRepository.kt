package org.cssnr.remotewallpaper.data

import android.content.Context
import android.content.SharedPreferences
import android.preference.PreferenceManager
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.map

private val Context.settingsDataStore: DataStore<Preferences> by preferencesDataStore(name = "settings")

class SettingsRepository(private val context: Context) {

    private object Keys {
        val DYNAMIC_COLOR = booleanPreferencesKey("dynamic_color")
        val SEED_COLOR = intPreferencesKey("seed_color")

        // Legacy key from the ColorSeed swatch picker. Kept read-only for one-shot migration:
        // DYNAMIC -> dynamic=true, any other entry -> dynamic=false + its seed ARGB.
        val LEGACY_COLOR_SEED = stringPreferencesKey("color_seed")
        const val CRASH_REPORTING = "acra.enable"
    }

    @Suppress("DEPRECATION")
    private val acraPreferences: SharedPreferences =
        PreferenceManager.getDefaultSharedPreferences(context)

    // Dynamic defaults to true so a fresh install follows the wallpaper on Android 12+.
    // Below Android 12 the theme layer falls back to the baseline, so the default is harmless.
    // Seed color defaults to the Material 3 baseline purple.
    // Migration: if the new keys are absent but the legacy color_seed exists, honor it once.
    val dynamicColor: Flow<Boolean> = context.settingsDataStore.data
        .map { preferences ->
            preferences[Keys.DYNAMIC_COLOR] ?: when (preferences[Keys.LEGACY_COLOR_SEED]) {
                null -> true
                "DYNAMIC" -> true
                else -> false
            }
        }

    val seedColor: Flow<Int> = context.settingsDataStore.data
        .map { preferences ->
            preferences[Keys.SEED_COLOR] ?: legacySeedToArgb(preferences[Keys.LEGACY_COLOR_SEED])
        }

    val crashReporting: Flow<Boolean> = callbackFlow {
        val listener = SharedPreferences.OnSharedPreferenceChangeListener { _, key ->
            if (key == Keys.CRASH_REPORTING) {
                trySend(acraPreferences.getBoolean(Keys.CRASH_REPORTING, true))
            }
        }
        acraPreferences.registerOnSharedPreferenceChangeListener(listener)
        trySend(acraPreferences.getBoolean(Keys.CRASH_REPORTING, true))
        awaitClose { acraPreferences.unregisterOnSharedPreferenceChangeListener(listener) }
    }

    suspend fun setDynamicColor(enabled: Boolean) {
        context.settingsDataStore.edit { preferences ->
            preferences[Keys.DYNAMIC_COLOR] = enabled
            preferences.remove(Keys.LEGACY_COLOR_SEED)
        }
    }

    suspend fun setSeedColor(argb: Int) {
        context.settingsDataStore.edit { preferences ->
            preferences[Keys.SEED_COLOR] = argb
            preferences.remove(Keys.LEGACY_COLOR_SEED)
        }
    }

    fun setCrashReporting(enabled: Boolean) {
        acraPreferences.edit().putBoolean(Keys.CRASH_REPORTING, enabled).apply()
    }

    companion object {
        // Material 3 baseline seed (0xFF6750A4). Also the fallback for DEFAULT and unknown names.
        const val DEFAULT_SEED_ARGB = 0xFF6750A4.toInt()

        fun legacySeedToArgb(name: String?): Int = when (name) {
            "BLUE" -> 0xFF16A1E0.toInt()
            "RED" -> 0xFFF44336.toInt()
            "ORANGE" -> 0xFFFFA000.toInt()
            "LIME" -> 0xFFAFB42B.toInt()
            "EMERALD" -> 0xFF00A86B.toInt()
            else -> DEFAULT_SEED_ARGB
        }
    }
}