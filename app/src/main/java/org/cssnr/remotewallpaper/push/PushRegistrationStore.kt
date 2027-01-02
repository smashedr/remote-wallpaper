package org.cssnr.remotewallpaper.push

import android.content.Context
import android.preference.PreferenceManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Holds the app's current FCM registration identifier (Firebase Installation ID).
 *
 * The ID is provided by [PushMessagingService.onRegistered] and is persisted so it can be
 * sent to the message server when the user starts a support chat. The actual upload to the
 * server is intentionally left as a TODO until the server endpoint is finalized.
 */
object PushRegistrationStore {

    private const val KEY_INSTALLATION_ID = "fcm_installation_id"

    private val _installationId = MutableStateFlow<String?>(null)
    val installationId: StateFlow<String?> = _installationId.asStateFlow()

    @Synchronized
    fun initialize(context: Context) {
        val appContext = context.applicationContext
        @Suppress("DEPRECATION")
        val prefs = PreferenceManager.getDefaultSharedPreferences(appContext)
        _installationId.value = prefs.getString(KEY_INSTALLATION_ID, null)
    }

    @Synchronized
    fun setInstallationId(context: Context, installationId: String) {
        val appContext = context.applicationContext
        @Suppress("DEPRECATION")
        PreferenceManager.getDefaultSharedPreferences(appContext)
            .edit()
            .putString(KEY_INSTALLATION_ID, installationId)
            .apply()
        _installationId.value = installationId
    }

    fun currentInstallationId(): String? = _installationId.value
}
