package org.cssnr.remotewallpaper.work

import android.app.WallpaperManager
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.Log
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import org.cssnr.remotewallpaper.data.SettingsRepository
import org.cssnr.remotewallpaper.data.remote.Remote
import org.cssnr.remotewallpaper.data.remote.RemoteDatabase
import org.cssnr.remotewallpaper.data.remote.RemoteRepository
import java.net.HttpURLConnection
import java.net.URL
import java.util.concurrent.TimeUnit

/**
 * Periodic worker that applies remote wallpapers.
 *
 * The worker is intentionally small and reusable:
 * - selection is delegated to [RemoteSelectionStrategy] (round-robin by default)
 * - per-target state (last update, cursor) is stored via [SettingsRepository]
 * - download/apply are isolated helpers for easy reuse/testing later
 */
class WallpaperUpdateWorker(
    appContext: Context,
    params: WorkerParameters,
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val settingsRepository = SettingsRepository(applicationContext)
        val settings = settingsRepository.snapshot()
        val now = System.currentTimeMillis()

        val homeDue = isDue(settings.homeEnabled, settings.lastHomeUpdate, settings.homeIntervalMinutes, now)
        val lockDue = isDue(settings.lockEnabled, settings.lastLockUpdate, settings.lockIntervalMinutes, now)

        if (!homeDue && !lockDue) return Result.success()

        val dao = RemoteDatabase.getInstance(applicationContext).remoteDao()
        val enabledRemotes = RemoteRepository(dao).getEnabledRemotes()

        val homeCandidates = if (homeDue) enabledRemotes.filter { it.homeScreen } else emptyList()
        val lockCandidates = if (lockDue) enabledRemotes.filter { it.lockScreen } else emptyList()

        if (homeCandidates.isEmpty() && lockCandidates.isEmpty()) return Result.success()

        val selector = RoundRobinRemoteSelectionStrategy()
        val homeRemote = selector.select(homeCandidates, settings.homeRemoteCursor)
        val lockRemote = selector.select(lockCandidates, settings.lockRemoteCursor)

        if (homeRemote == null && lockRemote == null) return Result.success()

        val wallpaperManager = WallpaperManager.getInstance(applicationContext)

        return try {
            // If both targets are due and selected the same remote/URL, download once.
            if (homeRemote != null && lockRemote != null && homeRemote.url == lockRemote.url) {
                val bitmap = downloadBitmap(homeRemote.url) ?: return Result.retry()
                try {
                    val flags = WallpaperManager.FLAG_SYSTEM or WallpaperManager.FLAG_LOCK
                    Log.d(TAG, "Would set home and lock wallpaper from ${homeRemote.url} (flags=$flags)")
                    // wallpaperManager.setBitmap(
                    //     bitmap,
                    //     null,
                    //     true,
                    //     flags,
                    // )
                } finally {
                    bitmap.recycle()
                }
                settingsRepository.markApplied(
                    target = WallpaperTarget.HOME,
                    remoteId = homeRemote.id,
                    atMillis = now,
                )
                settingsRepository.markApplied(
                    target = WallpaperTarget.LOCK,
                    remoteId = lockRemote.id,
                    atMillis = now,
                )
                return Result.success()
            }

            var anySuccess = false
            var anyFailure = false

            if (homeRemote != null) {
                val ok = applyRemote(wallpaperManager, homeRemote.url, WallpaperManager.FLAG_SYSTEM)
                if (ok) {
                    settingsRepository.markApplied(WallpaperTarget.HOME, homeRemote.id, now)
                    anySuccess = true
                } else {
                    anyFailure = true
                }
            }

            if (lockRemote != null) {
                val ok = applyRemote(wallpaperManager, lockRemote.url, WallpaperManager.FLAG_LOCK)
                if (ok) {
                    settingsRepository.markApplied(WallpaperTarget.LOCK, lockRemote.id, now)
                    anySuccess = true
                } else {
                    anyFailure = true
                }
            }

            when {
                anyFailure && !anySuccess -> Result.retry()
                else -> Result.success()
            }
        } catch (_: Exception) {
            Result.retry()
        }
    }

    private fun isDue(enabled: Boolean, lastUpdate: Long, intervalMinutes: Int, now: Long): Boolean {
        if (!enabled) return false
        if (lastUpdate <= 0L) return true
        val intervalMillis = TimeUnit.MINUTES.toMillis(intervalMinutes.toLong())
        return now - lastUpdate >= intervalMillis
    }

    private fun applyRemote(
        wallpaperManager: WallpaperManager,
        url: String,
        flags: Int,
    ): Boolean {
        val bitmap = downloadBitmap(url) ?: return false
        return try {
            // NOTE: target only used for logging
            val target = when (flags) {
                WallpaperManager.FLAG_SYSTEM -> "home"
                WallpaperManager.FLAG_LOCK -> "lock"
                else -> "home and lock"
            }
            Log.d(TAG, "Would set $target wallpaper from $url (flags=$flags)")
            // wallpaperManager.setBitmap(bitmap, null, true, flags)
            true
        } catch (_: Exception) {
            false
        } finally {
            bitmap.recycle()
        }
    }

    private fun downloadBitmap(urlString: String): Bitmap? {
        val connection = (URL(urlString).openConnection() as HttpURLConnection).apply {
            connectTimeout = CONNECT_TIMEOUT_MS
            readTimeout = READ_TIMEOUT_MS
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

    companion object {
        private const val TAG = "WallpaperUpdateWorker"
        private const val CONNECT_TIMEOUT_MS = 15_000
        private const val READ_TIMEOUT_MS = 30_000
    }
}

enum class WallpaperTarget {
    HOME,
    LOCK,
}

/**
 * Strategy for choosing which remote to apply next. Keeps selection logic swappable.
 */
fun interface RemoteSelectionStrategy {
    fun select(candidates: List<Remote>, cursorRemoteId: Long): Remote?
}

/**
 * Round-robin selection ordered by remote id.
 *
 * Given cursor = last used remote id, picks the next candidate with id > cursor.
 * Wraps to the first candidate when at the end or when cursor is missing.
 */
class RoundRobinRemoteSelectionStrategy : RemoteSelectionStrategy {
    override fun select(candidates: List<Remote>, cursorRemoteId: Long): Remote? {
        if (candidates.isEmpty()) return null
        val ordered = candidates.sortedBy { it.id }
        return ordered.firstOrNull { it.id > cursorRemoteId } ?: ordered.first()
    }
}

private suspend fun SettingsRepository.markApplied(
    target: WallpaperTarget,
    remoteId: Long,
    atMillis: Long,
) {
    when (target) {
        WallpaperTarget.HOME -> {
            setLastHomeUpdate(atMillis)
            setHomeRemoteCursor(remoteId)
        }

        WallpaperTarget.LOCK -> {
            setLastLockUpdate(atMillis)
            setLockRemoteCursor(remoteId)
        }
    }
}
