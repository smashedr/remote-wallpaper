package org.cssnr.remotewallpaper

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import android.widget.Toast
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import org.acra.config.httpSender
import org.acra.config.toast
import org.acra.data.StringFormat
import org.acra.ktx.initAcra
import org.acra.sender.HttpSender
import org.cssnr.remotewallpaper.push.PushRegistrationStore
import org.cssnr.remotewallpaper.work.WallpaperScheduler

class MainApplication : Application() {

    private val applicationScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    override fun attachBaseContext(base: Context) {
        super.attachBaseContext(base)
        initAcra {
            // core configuration
            buildConfigClass = BuildConfig::class.java
            reportFormat = StringFormat.JSON
            httpSender {
                uri = BuildConfig.ACRA_URI
                basicAuthLogin = BuildConfig.ACRA_USER
                basicAuthPassword = BuildConfig.ACRA_PASS
                httpMethod = HttpSender.Method.POST
            }
            // toast configuration
            toast {
                text = base.getString(R.string.acra_toast_text)
                length = Toast.LENGTH_LONG
            }
        }
    }

    override fun onCreate() {
        super.onCreate()
        Analytics.initialize(this)
        PushRegistrationStore.initialize(this)
        createFcmNotificationChannel()
        applicationScope.launch {
            WallpaperScheduler.sync(this@MainApplication)
        }
    }

    private fun createFcmNotificationChannel() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val channelId = getString(R.string.default_fcm_channel_id)
        val channel = NotificationChannel(
            channelId,
            getString(R.string.default_fcm_channel_name),
            NotificationManager.IMPORTANCE_DEFAULT,
        ).apply {
            description = "Messages from support"
        }
        val manager = getSystemService(NotificationManager::class.java)
        manager?.createNotificationChannel(channel)
    }
}
