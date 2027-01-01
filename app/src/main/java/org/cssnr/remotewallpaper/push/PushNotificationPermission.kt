package org.cssnr.remotewallpaper.push

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.core.content.ContextCompat

/**
 * Reusable `POST_NOTIFICATIONS` permission check/request for FCM notifications.
 *
 * On Android 13+ (API 33) notifications are not shown until the user grants this runtime
 * permission. Below API 33 the permission is granted implicitly.
 */
object PushNotificationPermission {

    fun isGranted(context: Context): Boolean =
        Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS,
            ) == PackageManager.PERMISSION_GRANTED

    @Composable
    fun rememberRequester(): Requester {
        val pendingCallback = remember { mutableStateOf<((Boolean) -> Unit)?>(null) }
        val launcher = rememberLauncherForActivityResult(
            ActivityResultContracts.RequestPermission(),
        ) { granted ->
            pendingCallback.value?.invoke(granted)
            pendingCallback.value = null
        }
        return remember(launcher, pendingCallback) { Requester(launcher, pendingCallback) }
    }

    class Requester internal constructor(
        private val launcher: ActivityResultLauncher<String>,
        private val pendingCallback: MutableState<((Boolean) -> Unit)?>,
    ) {
        /**
         * Invokes [onResult] immediately when permission is already granted; otherwise asks the
         * user and invokes [onResult] with the result once the system dialog closes.
         */
        fun checkAndRequest(context: Context, onResult: (Boolean) -> Unit) {
            if (isGranted(context)) {
                onResult(true)
                return
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                pendingCallback.value = onResult
                launcher.launch(Manifest.permission.POST_NOTIFICATIONS)
            } else {
                onResult(true)
            }
        }
    }
}
