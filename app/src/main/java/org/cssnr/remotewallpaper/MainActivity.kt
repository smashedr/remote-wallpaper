package org.cssnr.remotewallpaper

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.aptabase.Aptabase
import org.cssnr.remotewallpaper.data.SettingsRepository
import org.cssnr.remotewallpaper.data.ThemeMode
import org.cssnr.remotewallpaper.ui.RemoteWallpaperApp
import org.cssnr.remotewallpaper.ui.theme.RemoteWallpaperTheme

class MainActivity : ComponentActivity() {

    private val settingsViewModel: org.cssnr.remotewallpaper.ui.viewmodel.SettingsViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Track UI launches here so background Worker process starts are not counted.
        Aptabase.instance.trackEvent("app_started")
        enableEdgeToEdge()
        setContent {
            val settings by settingsViewModel.settings.collectAsStateWithLifecycle()
            RemoteWallpaperTheme(
                dynamic = settings?.dynamicColor ?: true,
                seedHue = settings?.seedHue ?: SettingsRepository.DEFAULT_SEED_HUE,
                themeMode = settings?.themeMode ?: ThemeMode.SYSTEM,
                pureBlack = settings?.pureBlack ?: false,
            ) {
                Surface(modifier = Modifier.fillMaxSize()) {
                    RemoteWallpaperApp()
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun RemoteWallpaperAppPreview() {
    RemoteWallpaperTheme {
        RemoteWallpaperApp()
    }
}