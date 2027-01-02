package org.cssnr.remotewallpaper.push

import android.util.Log
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import org.cssnr.remotewallpaper.BuildConfig

/**
 * Request body for `POST /chat` on smashedr/message-server.
 *
 * Optional [title] and [messages] are omitted when null; the server then uses a timestamped
 * title and a "New support chat" body.
 */
@Serializable
data class SupportChatCreateRequest(
    val projectId: String,
    val installationId: String,
    val installationSecret: String,
    val title: String? = null,
    val messages: List<SupportMessage>? = null,
)

/** Message shape accepted in [SupportChatCreateRequest.messages] (no aliases accepted). */
@Serializable
data class SupportMessage(
    val role: String,
    val content: String,
)

/** Response returned by `POST /chat` with HTTP 201. */
@Serializable
data class CreateChatResponse(
    val id: String,
    val chat: CreatedChat,
)

@Serializable
data class CreatedChat(
    @SerialName("id") val id: String,
    @SerialName("project_id") val projectId: String,
    @SerialName("fcm_fid") val fcmFid: String,
    @SerialName("created_at") val createdAt: String,
)

/**
 * Client for the message server's `POST /chat` endpoint.
 *
 * [BuildConfig.MESSAGE_URL] holds the server base URL (or the full `/chat` endpoint); `/chat` is
 * appended when missing. [BuildConfig.MESSAGE_AUTH] is sent verbatim as the `Authorization`
 * header when set (e.g. Basic auth).
 */
object MessageServerClient {

    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = false
        explicitNulls = false
    }

    private const val CHAT_PATH = "/chat"
    private const val CONNECT_TIMEOUT_MS = 15_000
    private const val READ_TIMEOUT_MS = 15_000

    /**
     * Creates a support chat on the message server. Never logs [installationSecret].
     *
     * The server stores only `SHA-256(installationSecret)` and returns the new chat ID.
     */
    fun createSupportRequest(
        projectId: String,
        installationId: String,
        installationSecret: String,
        title: String? = null,
        messages: List<SupportMessage>? = null,
    ): Result<CreateChatResponse> = runCatching {
        require(projectId.isNotBlank()) { "projectId is required" }
        require(installationId.isNotBlank()) { "installationId is required (FCM not registered yet?)" }
        require(installationSecret.length in 32..256) {
            "installationSecret must be 32-256 characters"
        }

        val configuredUrl = BuildConfig.MESSAGE_URL.trim().trimEnd('/')
        val endpoint = if (configuredUrl.endsWith(CHAT_PATH)) {
            configuredUrl
        } else {
            configuredUrl + CHAT_PATH
        }
        val body = json.encodeToString(
            SupportChatCreateRequest(projectId, installationId, installationSecret, title, messages),
        )
        val connection = URL(endpoint).openConnection() as HttpURLConnection
        try {
            connection.requestMethod = "POST"
            connection.connectTimeout = CONNECT_TIMEOUT_MS
            connection.readTimeout = READ_TIMEOUT_MS
            connection.setRequestProperty("Content-Type", "application/json")
            connection.setRequestProperty("Accept", "application/json")
            if (BuildConfig.MESSAGE_AUTH.isNotBlank()) {
                connection.setRequestProperty("Authorization", BuildConfig.MESSAGE_AUTH.trim())
            }
            connection.doOutput = true
            connection.outputStream.use { it.write(body.toByteArray(Charsets.UTF_8)) }

            val code = connection.responseCode
            val response = runCatching {
                (if (code in 200..299) connection.inputStream else connection.errorStream)
                    ?.bufferedReader()?.use { it.readText() }.orEmpty()
            }.getOrDefault("")
            if (code !in 200..299) {
                val serverError = runCatching {
                    json.parseToJsonElement(response).jsonObject["error"]?.jsonPrimitive?.content
                }.getOrNull()
                throw IOException("Message server error ($code): ${serverError ?: response.take(300)}")
            }
            val created = json.decodeFromString<CreateChatResponse>(response)
            Log.i(TAG, "Support chat created: id=${created.id} projectId=${created.chat.projectId}")
            created
        } finally {
            connection.disconnect()
        }
    }

    private const val TAG = "MessageServerClient"
}
