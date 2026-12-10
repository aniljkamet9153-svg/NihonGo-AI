package com.example.data.speech

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.Locale

data class SpeechStatus(
    val ttsReady: Boolean = false,
    val japaneseTtsSupported: Boolean = false,
    val isSpeaking: Boolean = false,
    val isListening: Boolean = false,
    val recognizedText: String = "",
    val speechError: String? = null
)

class JapaneseSpeechEngine(context: Context) {
    private val appContext = context.applicationContext
    private var tts: TextToSpeech? = null
    private var speechRecognizer: SpeechRecognizer? = null
    private var playbackRate: Float = 0.85f

    private val _status = MutableStateFlow(SpeechStatus())
    val status: StateFlow<SpeechStatus> = _status.asStateFlow()

    init {
        tts = TextToSpeech(appContext) { initStatus ->
            if (initStatus == TextToSpeech.SUCCESS) {
                val jpResult = tts?.setLanguage(Locale.JAPANESE)
                val jpSupported = jpResult != TextToSpeech.LANG_MISSING_DATA &&
                    jpResult != TextToSpeech.LANG_NOT_SUPPORTED
                tts?.setSpeechRate(playbackRate)
                _status.value = _status.value.copy(
                    ttsReady = true,
                    japaneseTtsSupported = jpSupported
                )
            } else {
                _status.value = _status.value.copy(
                    ttsReady = false,
                    japaneseTtsSupported = false,
                    speechError = "Text-to-Speech engine unavailable on this device."
                )
            }
        }
    }

    fun setPlaybackSpeed(speed: Float) {
        playbackRate = speed.coerceIn(0.5f, 1.3f)
        tts?.setSpeechRate(playbackRate)
    }

    fun speakJapanese(text: String) {
        if (text.isBlank()) return
        val engine = tts ?: return
        engine.setSpeechRate(playbackRate)
        engine.speak(text, TextToSpeech.QUEUE_FLUSH, null, "jp_${System.currentTimeMillis()}")
        _status.value = _status.value.copy(isSpeaking = true, speechError = null)
    }

    fun stopSpeaking() {
        tts?.stop()
        _status.value = _status.value.copy(isSpeaking = false)
    }

    fun startJapaneseListening(
        onResult: (String) -> Unit,
        onError: (String) -> Unit
    ) {
        if (!SpeechRecognizer.isRecognitionAvailable(appContext)) {
            val msg = "Japanese speech recognition service is not available on this device."
            _status.value = _status.value.copy(isListening = false, speechError = msg)
            onError(msg)
            return
        }

        try {
            speechRecognizer?.destroy()
            speechRecognizer = SpeechRecognizer.createSpeechRecognizer(appContext).apply {
                setRecognitionListener(object : RecognitionListener {
                    override fun onReadyForSpeech(params: Bundle?) {
                        _status.value = _status.value.copy(isListening = true, speechError = null)
                    }

                    override fun onBeginningOfSpeech() {}
                    override fun onRmsChanged(rmsdB: Float) {}
                    override fun onBufferReceived(buffer: ByteArray?) {}
                    override fun onEndOfSpeech() {
                        _status.value = _status.value.copy(isListening = false)
                    }

                    override fun onError(error: Int) {
                        val readable = when (error) {
                            SpeechRecognizer.ERROR_AUDIO -> "Audio recording error"
                            SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS -> "Microphone permission required"
                            SpeechRecognizer.ERROR_NETWORK, SpeechRecognizer.ERROR_NETWORK_TIMEOUT ->
                                "Network needed for speech recognition on this device"
                            SpeechRecognizer.ERROR_NO_MATCH -> "Could not recognize Japanese speech — try speaking clearly"
                            SpeechRecognizer.ERROR_SPEECH_TIMEOUT -> "No speech detected — tap mic and speak"
                            else -> "Speech recognition unavailable (code $error)"
                        }
                        _status.value = _status.value.copy(isListening = false, speechError = readable)
                        onError(readable)
                    }

                    override fun onResults(results: Bundle?) {
                        val matches = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                        val spoken = matches?.firstOrNull().orEmpty()
                        _status.value = _status.value.copy(
                            isListening = false,
                            recognizedText = spoken,
                            speechError = null
                        )
                        onResult(spoken)
                    }

                    override fun onPartialResults(partialResults: Bundle?) {
                        val partial = partialResults
                            ?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                            ?.firstOrNull()
                        if (!partial.isNullOrBlank()) {
                            _status.value = _status.value.copy(recognizedText = partial)
                        }
                    }

                    override fun onEvent(eventType: Int, params: Bundle?) {}
                })
            }

            val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                putExtra(RecognizerIntent.EXTRA_LANGUAGE, "ja-JP")
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, "ja-JP")
                putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
            }
            speechRecognizer?.startListening(intent)
        } catch (e: Exception) {
            val msg = e.localizedMessage ?: "Failed to start microphone recognition."
            _status.value = _status.value.copy(isListening = false, speechError = msg)
            onError(msg)
        }
    }

    fun stopListening() {
        try {
            speechRecognizer?.stopListening()
        } catch (_: Exception) {
        }
        _status.value = _status.value.copy(isListening = false)
    }

    fun release() {
        try {
            tts?.stop()
            tts?.shutdown()
            speechRecognizer?.destroy()
        } catch (_: Exception) {
        }
        tts = null
        speechRecognizer = null
    }
}
