package org.cssnr.remotewallpaper

import android.app.Application
import android.content.Context
import android.widget.Toast
import com.aptabase.Aptabase
import com.aptabase.InitOptions
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import org.acra.config.httpSender
import org.acra.config.toast
import org.acra.data.StringFormat
import org.acra.ktx.initAcra
import org.acra.sender.HttpSender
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
        Aptabase.instance.initialize(
            applicationContext,
            APTABASE_KEY,
            InitOptions(host = APTABASE_HOST),
        )
        applicationScope.launch {
            WallpaperScheduler.sync(this@MainApplication)
        }
    }

    companion object {
        // Aptabase app keys are public client keys. A-SH-* requires a self-hosted host,
        // and the SDK appends "/api/v0/event", so omit any trailing slash.
        private const val APTABASE_KEY = "A-SH-7129565073"
        private const val APTABASE_HOST = "https://intranet.cssnr.com"
    }
}
