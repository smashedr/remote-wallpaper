package org.cssnr.remotewallpaper

import android.content.Context
import com.aptabase.Aptabase
import com.aptabase.InitOptions
import org.cssnr.remotewallpaper.data.SettingsRepository

/**
 * Thin wrapper around Aptabase that honors the user's "Enable Analytics" setting.
 *
 * The SDK has no disable API, so events are gated here before reaching it. The preference is read
 * synchronously, so toggling it takes effect immediately without requiring an app restart.
 */
object Analytics {

    // Aptabase app keys are public client keys. A-SH-* requires a self-hosted host,
    // and the SDK appends "/api/v0/event", so omit any trailing slash.
    private const val APP_KEY = "A-SH-7129565073"
    private const val HOST = "https://intranet.cssnr.com"

    private var settingsRepository: SettingsRepository? = null

    fun initialize(context: Context) {
        settingsRepository = SettingsRepository(context.applicationContext)
        Aptabase.instance.initialize(
            context.applicationContext,
            APP_KEY,
            InitOptions(host = HOST),
        )
    }

    fun trackEvent(name: String, props: Map<String, Any> = emptyMap()) {
        if (settingsRepository?.isAnalyticsEnabled() != false) {
            Aptabase.instance.trackEvent(name, props)
        }
    }
}
