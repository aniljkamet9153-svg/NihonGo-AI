package com.example.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.ai.ChatTurn
import com.example.data.ai.SenseiAiRepository
import com.example.data.model.ChatMessageDoc
import com.example.data.model.JlptLevel
import com.example.data.model.SenseiChatMode
import com.example.data.repository.LearningRepository
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

private const val TAG = "SenseiViewModel"

sealed interface SenseiStreamState {
    data object Idle : SenseiStreamState
    data object Loading : SenseiStreamState
    data class Streaming(val partialText: String) : SenseiStreamState
    data class Error(val message: String, val lastPrompt: String) : SenseiStreamState
}

class SenseiViewModel(
    private val userId: String,
    private val learningRepository: LearningRepository,
    private val aiRepository: SenseiAiRepository
) : ViewModel() {

    val chatHistoryState: StateFlow<DataState<List<ChatMessageDoc>>> =
        learningRepository.observeChatMessages(userId)
            .map<List<ChatMessageDoc>, DataState<List<ChatMessageDoc>>> { DataState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                emit(DataState.Error((firestoreError ?: error).message ?: "Failed to load chat history"))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000L),
                initialValue = DataState.Loading
            )

    private val _selectedMode = MutableStateFlow(SenseiChatMode.FRIENDLY_CONVERSATION)
    val selectedMode: StateFlow<SenseiChatMode> = _selectedMode.asStateFlow()

    private val _streamState = MutableStateFlow<SenseiStreamState>(SenseiStreamState.Idle)
    val streamState: StateFlow<SenseiStreamState> = _streamState.asStateFlow()

    fun selectMode(mode: SenseiChatMode) {
        _selectedMode.value = mode
    }

    fun sendMessage(
        prompt: String,
        jlptLevel: JlptLevel,
        isOnline: Boolean
    ) {
        val clean = prompt.trim()
        if (clean.isEmpty()) return
        if (!isOnline) {
            _streamState.value = SenseiStreamState.Error(
                message = "Live Gemini AI Sensei requires an internet connection. Offline study modules (Kana, Kanji, Grammar, Vocabulary) remain available offline!",
                lastPrompt = clean
            )
            return
        }

        val currentMessages = (chatHistoryState.value as? DataState.Success)?.data.orEmpty()
        val historyTurns = currentMessages.map { ChatTurn(role = it.role, text = it.text) }
        val activeMode = _selectedMode.value

        viewModelScope.launch {
            _streamState.value = SenseiStreamState.Loading
            learningRepository.saveChatMessage(role = "user", mode = activeMode.name, text = clean)

            try {
                val reply = aiRepository.sendMessageStreaming(
                    userMessage = clean,
                    history = historyTurns,
                    mode = activeMode,
                    jlptLevel = jlptLevel,
                    onPartialText = { partial ->
                        _streamState.value = SenseiStreamState.Streaming(partial)
                    }
                )
                if (reply.isNotBlank()) {
                    learningRepository.saveChatMessage(role = "model", mode = activeMode.name, text = reply)
                    _streamState.value = SenseiStreamState.Idle
                } else {
                    _streamState.value = SenseiStreamState.Error(
                        message = "Sakura Sensei returned an empty reply. Please tap Retry.",
                        lastPrompt = clean
                    )
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "AI Sensei request timed out", e)
                _streamState.value = SenseiStreamState.Error(
                    message = "Request timed out due to slow network. Please try again.",
                    lastPrompt = clean
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "AI Sensei failed", e)
                _streamState.value = SenseiStreamState.Error(
                    message = e.localizedMessage ?: "Failed to connect to Gemini AI Sensei.",
                    lastPrompt = clean
                )
            }
        }
    }
}
