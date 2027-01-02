package org.cssnr.remotewallpaper.push

import android.content.Context
import android.util.Log
import com.google.firebase.FirebaseApp
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import org.cssnr.remotewallpaper.BuildConfig
import org.cssnr.remotewallpaper.R

/**
 * Entry point for starting a human support chat session from anywhere in the app.
 *
 * Always checks/requests the notification permission first so FCM replies can be shown,
 * then sends the chat request with the current Firebase Installation ID (FID).
 */
object SupportChatRequest {

    private val requestScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    fun start(
        context: Context,
        permissionRequester: PushNotificationPermission.Requester,
    ) {
        permissionRequester.checkAndRequest(context.applicationContext) { granted ->
            if (granted) {
                sendChatRequest(context.applicationContext)
            } else {
                Log.w(TAG, "Support chat cancelled: POST_NOTIFICATIONS denied")
            }
        }
    }

    private fun sendChatRequest(context: Context) {
        requestScope.launch {
            runCatching {
                val projectId = FirebaseApp.getInstance().options.projectId.orEmpty()
                val installationId = PushRegistrationStore.currentInstallationId()
                val installationSecret = InstallationSecret.getOrCreate(context)
                Log.i(
                    TAG,
                    "Chat Request Details: projectId=$projectId installationId=$installationId",
                )
                if (BuildConfig.MESSAGE_URL.isBlank()) {
                    Log.w(TAG, "MESSAGE_URL is not configured; skipping support chat request")
                    return@runCatching
                }
                val date = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault()).format(Date())
                val title = "${context.getString(R.string.app_name)} Chat $date"
                MessageServerClient.createSupportRequest(
                    projectId = projectId,
                    installationId = installationId.orEmpty(),
                    installationSecret = installationSecret,
                    title = title,
                ).onSuccess { created ->
                    SupportChatSessionStore.save(context, created.id)
                }.onFailure { error ->
                    Log.e(TAG, "Failed to create support chat request", error)
                }
            }.onFailure { error ->
                Log.e(TAG, "Failed to prepare support chat request", error)
            }
        }
    }

    private const val TAG = "SupportChatRequest"
}
