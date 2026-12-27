package org.cssnr.remotewallpaper.chat

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class SupportChatUiState(
    val messages: List<ChatMessage> = emptyList(),
    val input: String = "",
    val isStreaming: Boolean = false,
    val error: String? = null,
)

/**
 * Owns the active conversation, its local persistence, and the streaming request.
 *
 * On creation the saved conversation is loaded so the screen resumes where it left off;
 * [startNewChat] clears both memory and disk.
 */
class SupportChatViewModel(
    application: Application,
    private val config: SupportChatConfig,
) : AndroidViewModel(application) {

    private val store = SupportChatStore(application, config.storageKey)
    private var streamJob: Job? = null
    private var generation = 0
    private var resolvedInstructions: String? = null
    private var instructionsResolved = false

    private val _state = MutableStateFlow(
        SupportChatUiState(messages = store.load().messages.filter { it.text.isNotEmpty() || it.reasoning.isNotEmpty() }),
    )
    val state: StateFlow<SupportChatUiState> = _state.asStateFlow()

    fun onInputChange(value: String) {
        _state.update { it.copy(input = value) }
    }

    fun dismissError() {
        _state.update { it.copy(error = null) }
    }

    fun send(text: String) {
        val trimmed = text.trim()
        if (trimmed.isEmpty() || _state.value.isStreaming) return

        val userMessage = ChatMessage(role = ChatMessage.Role.USER, text = trimmed)
        val assistantMessage = ChatMessage(role = ChatMessage.Role.ASSISTANT)
        val messages = _state.value.messages + userMessage + assistantMessage
        val myGeneration = generation
        persist(messages)
        _state.update {
            it.copy(messages = messages, input = "", error = null, isStreaming = true)
        }

        streamJob = viewModelScope.launch {
            val instructions = resolveInstructions()
            val request = ChatRequest(
                messages = messages.dropLast(1).toUIMessages(),
                instructions = instructions,
            )
            var streamError: String? = null
            try {
                ChatClient.stream(config, request).collect { event ->
                    when (event) {
                        is ChatEvent.TextDelta ->
                            updateAssistant { it.copy(text = it.text + event.delta) }
                        is ChatEvent.ReasoningDelta ->
                            updateAssistant { it.copy(reasoning = it.reasoning + event.delta) }
                        is ChatEvent.Error -> streamError = event.message
                        ChatEvent.Done -> Unit
                    }
                }
            } catch (e: CancellationException) {
                // Stopped by the user or a new chat: keep whatever text already streamed.
                throw e
            } finally {
                if (generation == myGeneration) {
                    val finalMessages = _state.value.messages.filterNot {
                        it.role == ChatMessage.Role.ASSISTANT &&
                            it.text.isEmpty() &&
                            it.reasoning.isEmpty()
                    }
                    _state.update {
                        it.copy(
                            messages = finalMessages,
                            isStreaming = false,
                            error = streamError ?: it.error,
                        )
                    }
                    persist(finalMessages)
                }
            }
        }
    }

    /** Aborts the in-flight stream while keeping the conversation so far. */
    fun stop() {
        streamJob?.cancel()
        streamJob = null
    }

    fun startNewChat() {
        generation++
        streamJob?.cancel()
        streamJob = null
        _state.value = SupportChatUiState()
        persist(emptyList())
    }

    private fun updateAssistant(transform: (ChatMessage) -> ChatMessage) {
        _state.update { state ->
            val lastIndex = state.messages.lastIndex
            if (lastIndex < 0 || state.messages[lastIndex].role != ChatMessage.Role.ASSISTANT) {
                state
            } else {
                state.copy(
                    messages = state.messages.toMutableList().also {
                        it[lastIndex] = transform(it[lastIndex])
                    },
                )
            }
        }
    }

    private fun persist(messages: List<ChatMessage>) {
        viewModelScope.launch(Dispatchers.IO) {
            store.save(ChatHistory(messages))
        }
    }

    /**
     * Builds the final instructions once: [SupportChatConfig.instructions] followed by the
     * bundled README.md (when present) as reference knowledge.
     */
    private suspend fun resolveInstructions(): String? {
        if (instructionsResolved) return resolvedInstructions
        val app = getApplication<Application>()
        val result = withContext(Dispatchers.IO) {
            val base = config.instructions?.trim().orEmpty()
            val readme = runCatching {
                app.assets.open("README.md").bufferedReader().use { it.readText() }.trim()
            }.getOrNull().orEmpty()
            when {
                base.isNotEmpty() && readme.isNotEmpty() ->
                    "$base\n\nKnowledge (reference material):\n\n--- README.md ---\n$readme"
                base.isNotEmpty() -> base
                readme.isNotEmpty() -> readme
                else -> null
            }
        }
        resolvedInstructions = result
        instructionsResolved = true
        return result
    }
}
