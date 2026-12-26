package org.cssnr.remotewallpaper.work

import android.content.Context
import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import org.cssnr.remotewallpaper.data.SettingsRepository
import java.util.concurrent.TimeUnit

object WallpaperScheduler {

    const val UNIQUE_WORK_NAME = "wallpaper_update"
    const val MANUAL_WORK_NAME = "wallpaper_update_manual"

    suspend fun sync(context: Context) {
        val settings = SettingsRepository(context).snapshot()
        val workManager = WorkManager.getInstance(context)

        val enabledIntervals = buildList {
            if (settings.homeEnabled) add(settings.homeIntervalMinutes)
            if (settings.lockEnabled) add(settings.lockIntervalMinutes)
        }

        if (enabledIntervals.isEmpty()) {
            workManager.cancelUniqueWork(UNIQUE_WORK_NAME)
            return
        }

        val periodMinutes = enabledIntervals.min()
            .coerceAtLeast(SettingsRepository.MIN_UPDATE_INTERVAL_MINUTES)
            .toLong()

        val request = PeriodicWorkRequestBuilder<WallpaperUpdateWorker>(periodMinutes, TimeUnit.MINUTES)
            .setConstraints(
                Constraints.Builder()
                    .setRequiredNetworkType(NetworkType.CONNECTED)
                    .build(),
            )
            .build()

        workManager.enqueueUniquePeriodicWork(
            UNIQUE_WORK_NAME,
            ExistingPeriodicWorkPolicy.UPDATE,
            request,
        )
    }
}
