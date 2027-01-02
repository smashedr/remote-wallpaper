package org.cssnr.remotewallpaper.push

import android.util.Log
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage

class PushMessagingService : FirebaseMessagingService() {

    override fun onRegistered(installationId: String) {
        Log.d(TAG, "FCM registered installation ID: $installationId")
        PushRegistrationStore.setInstallationId(applicationContext, installationId)

        // TODO: send the installationId to the message server (e.g. POST /chat) once the
        //  server contract is finalized. Keep this as the single place that observes FID
        //  changes/refreshes.
    }

    @Deprecated("Legacy FCM registration token callback; FID is handled in onRegistered().")
    override fun onNewToken(token: String) {
        // Legacy FCM registration token callback. We use the FID-based registration path
        // (onRegistered + firebase_messaging_installation_id_enabled). Kept for visibility.
        Log.d(TAG, "FCM legacy token refreshed (length=${token.length})")
    }

    override fun onMessageReceived(message: RemoteMessage) {
        Log.d(
            TAG,
            "FCM message received" +
                " from=${message.from}" +
                " messageId=${message.messageId}" +
                " messageType=${message.messageType}" +
                " sentTime=${message.sentTime}" +
                " collapseKey=${message.collapseKey}" +
                " priority=${message.priority}/${message.originalPriority}" +
                " ttl=${message.ttl}" +
                " data=${message.data}" +
                " notificationTitle=${message.notification?.title}" +
                " notificationBody=${message.notification?.body}" +
                " notificationChannelId=${message.notification?.channelId}" +
                " notificationTag=${message.notification?.tag}" +
                " notificationClickAction=${message.notification?.clickAction}" +
                " notificationImageUrl=${message.notification?.imageUrl}",
        )
        // TODO: handle incoming support messages (data payload / notification payload) once the
        //  message-server contract is defined.
    }

    companion object {
        private const val TAG = "PushMessaging"
    }
}
