# Support Chat

A self-contained Android Compose chat screen for [cssnr/chat-server](https://github.com/cssnr/chat-server).
The server holds the AI API key, streams responses with the [AI SDK UI Message Stream protocol](https://ai-sdk.dev/docs/ai-sdk-ui/stream-protocol) (`POST /chat`), and the client keeps the active conversation on device so reopening the screen resumes it.

## Copy into another app

1. Copy this folder into your app's Java/Kotlin source tree (keep or rename the `package` line in each file).
2. Keep `org.jetbrains.kotlinx:kotlinx-serialization-json` in your dependencies (and the serialization plugin).
3. Add a navigation destination and call:

```kotlin
composable<Route.SupportChat> {
    SupportChatRoute(
        config = SupportChatConfig(
            endpoint = BuildConfig.CHAT_URL,
            authorization = BuildConfig.CHAT_AUTH.ifBlank { null },
            instructions = "You are support for My App. Be concise and helpful.",
        ),
        onBack = { navController.navigateUp() },
    )
}
```

4. Optional: add `chat.url` and `chat.auth` to `secret.properties` and expose them via `BuildConfig`. `chat.auth` is the full `Authorization` header value, e.g. `Basic Abc123=`.

## Files

| File                      | Purpose                                                   |
| ------------------------- | --------------------------------------------------------- |
| `SupportChatConfig.kt`    | Endpoint, auth, instructions, storage key, and UI labels  |
| `SupportChatScreen.kt`    | `SupportChatRoute` and Material 3 chat UI                 |
| `SupportChatViewModel.kt` | Conversation state, streaming lifecycle, new chat / stop  |
| `SupportChatStore.kt`     | Local JSON persistence in `filesDir`                      |
| `ChatClient.kt`           | SSE client using `HttpURLConnection` (no OkHttp required) |
| `ChatMessage.kt`          | Persisted message model and AI SDK v5 request body        |

No app resources, theme classes, or analytics calls are referenced, so the folder has no dependencies on the host app.
