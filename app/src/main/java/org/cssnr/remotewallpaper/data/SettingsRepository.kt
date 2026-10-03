package org.cssnr.remotewallpaper.data

import android.content.Context
import android.content.SharedPreferences
import android.preference.PreferenceManager
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.map

private val Context.settingsDataStore: DataStore<Preferences> by preferencesDataStore(name = "settings")

class SettingsRepository(private val context: Context) {

    private object Keys {
        val COLOR_SEED = stringPreferencesKey("color_seed")
        const val CRASH_REPORTING = "acra.enable"
    }

    @Suppress("DEPRECATION")
    private val acraPreferences: SharedPreferences =
        PreferenceManager.getDefaultSharedPreferences(context)

    // The seed is stored by name rather than index so reordering or inserting an entry in
    // ColorSeed can never silently repoint an existing user's choice at a different color.
    // Renaming an entry is the one case this does not cover: fromName falls back to DYNAMIC, so
    // a rename quietly resets anyone who had picked that entry. Keep the old names alive as
    // deprecated constants if an entry ever has to be renamed.
    val colorSeed: Flow<ColorSeed> = context.settingsDataStore.data
        .map { preferences -> ColorSeed.fromName(preferences[Keys.COLOR_SEED]) }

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

    suspend fun setColorSeed(seed: ColorSeed) {
        context.settingsDataStore.edit { preferences ->
            preferences[Keys.COLOR_SEED] = seed.name
        }
    }

    fun setCrashReporting(enabled: Boolean) {
        acraPreferences.edit().putBoolean(Keys.CRASH_REPORTING, enabled).apply()
    }
}