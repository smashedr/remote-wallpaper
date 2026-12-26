package org.cssnr.remotewallpaper.work

import android.app.WallpaperManager
import android.content.Context
import android.graphics.BitmapFactory
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import org.cssnr.remotewallpaper.data.SettingsRepository
import org.cssnr.remotewallpaper.data.remote.RemoteDatabase
import org.cssnr.remotewallpaper.data.remote.RemoteRepository
import java.net.HttpURLConnection
import java.net.URL
import java.util.concurrent.TimeUnit

class WallpaperUpdateWorker(
    appContext: Context,
    params: WorkerParameters,
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val settingsRepository = SettingsRepository(applicationContext)
        val settings = settingsRepository.snapshot()
        val now = System.currentTimeMillis()

        val homeDue = settings.homeEnabled && isDue(
            lastUpdate = settings.lastHomeUpdate,
            intervalMinutes = settings.homeIntervalMinutes,
            now = now,
        )
        val lockDue = settings.lockEnabled && isDue(
            lastUpdate = settings.lastLockUpdate,
            intervalMinutes = settings.lockIntervalMinutes,
            now = now,
        )

        if (!homeDue && !lockDue) return Result.success()

        val dao = RemoteDatabase.getInstance(applicationContext).remoteDao()
        val enabledRemotes = RemoteRepository(dao).getEnabledRemotes()

        val homeRemote = if (homeDue) enabledRemotes.filter { it.homeScreen }.randomOrNull() else null
        val lockRemote = if (lockDue) enabledRemotes.filter { it.lockScreen }.randomOrNull() else null

        if (homeRemote == null && lockRemote == null) return Result.success()

        val wallpaperManager = WallpaperManager.getInstance(applicationContext)

        try {
            // If both targets are due and can use the same remote/URL, download once.
            if (homeRemote != null && lockRemote != null && homeRemote.url == lockRemote.url) {
                val bitmap = downloadBitmap(homeRemote.url) ?: return Result.retry()
                try {
                    wallpaperManager.setBitmap(
                        bitmap,
                        null,
                        true,
                        WallpaperManager.FLAG_SYSTEM or WallpaperManager.FLAG_LOCK,
                    )
                } finally {
                    bitmap.recycle()
                }
                settingsRepository.setLastHomeUpdate(now)
                settingsRepository.setLastLockUpdate(now)
                return Result.success()
            }

            var anySuccess = false
            var anyFailure = false

            if (homeRemote != null) {
                val ok = applyRemote(wallpaperManager, homeRemote.url, WallpaperManager.FLAG_SYSTEM)
                if (ok) {
                    settingsRepository.setLastHomeUpdate(now)
                    anySuccess = true
                } else {
                    anyFailure = true
                }
            }

            if (lockRemote != null) {
                val ok = applyRemote(wallpaperManager, lockRemote.url, WallpaperManager.FLAG_LOCK)
                if (ok) {
                    settingsRepository.setLastLockUpdate(now)
                    anySuccess = true
                } else {
                    anyFailure = true
                }
            }

            return when {
                anyFailure && !anySuccess -> Result.retry()
                else -> Result.success()
            }
        } catch (_: Exception) {
            return Result.retry()
        }
    }

    private fun applyRemote(
        wallpaperManager: WallpaperManager,
        url: String,
        flags: Int,
    ): Boolean {
        val bitmap = try {
            downloadBitmap(url)
        } catch (_: Exception) {
            null
        } ?: return false

        return try {
            wallpaperManager.setBitmap(bitmap, null, true, flags)
            true
        } catch (_: Exception) {
            false
        } finally {
            bitmap.recycle()
        }
    }

    private fun isDue(lastUpdate: Long, intervalMinutes: Int, now: Long): Boolean {
        if (lastUpdate <= 0L) return true
        val intervalMillis = TimeUnit.MINUTES.toMillis(intervalMinutes.toLong())
        return now - lastUpdate >= intervalMillis
    }

    private fun downloadBitmap(urlString: String): android.graphics.Bitmap? {
        val connection = (URL(urlString).openConnection() as HttpURLConnection).apply {
            connectTimeout = 15_000
            readTimeout = 30_000
            instanceFollowRedirects = true
        }
        return try {
            connection.inputStream.use { input ->
                BitmapFactory.decodeStream(input)
            }
        } finally {
            connection.disconnect()
        }
    }
}
