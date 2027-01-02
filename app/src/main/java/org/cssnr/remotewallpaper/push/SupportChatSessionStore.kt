package org.cssnr.remotewallpaper.push

import android.content.Context

/**
 * Persists the chat ID returned when creating a support request on the message server.
 *
 * Backed by SharedPreferences so no database migration is needed; clearing app data clears it.
 */
object SupportChatSessionStore {

    private const val PREFS_NAME = "support_chat_session"
    private const val KEY_CHAT_ID = "chat_id"

    @Synchronized
    fun save(context: Context, chatId: String) {
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_CHAT_ID, chatId)
            .commit()
    }

    @Synchronized
    fun current(context: Context): String? =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(KEY_CHAT_ID, null)

    @Synchronized
    fun clear(context: Context) {
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .remove(KEY_CHAT_ID)
            .commit()
    }
}
