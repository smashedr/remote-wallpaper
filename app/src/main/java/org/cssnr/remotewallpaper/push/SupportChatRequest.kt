package org.cssnr.remotewallpaper.push

import android.content.Context
import android.util.Log
import com.google.firebase.FirebaseApp

/**
 * Entry point for starting a human support chat session from anywhere in the app.
 *
 * Always checks/requests the notification permission first so FCM replies can be shown,
 * then sends the chat request with the current Firebase Installation ID (FID).
 */
object SupportChatRequest {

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
        val projectId = FirebaseApp.getInstance().options.projectId
        val installationId = PushRegistrationStore.currentInstallationId()
        val installationSecret = InstallationSecret.getOrCreate(context)
        Log.i(
            TAG,
            "Chat Request Details: " +
                    "projectId: $projectId " +
                    "installationId: $installationId " +
                    "installationSecret: $installationSecret ",
        )
        // TODO: POST the current Firebase Installation ID and installationSecret to the
        //  message-server /chat endpoint. Server should store only SHA-256(secret) and
        //  require it on every subsequent GET/POST for this installation.
    }

    private const val TAG = "SupportChatRequest"
}
