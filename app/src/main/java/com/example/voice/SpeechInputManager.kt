package com.example.voice

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import com.example.domain.model.AppLanguage
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

sealed interface SpeechInputState {
    data object Idle : SpeechInputState
    data class Listening(val rmsDb: Float = 0f, val partialText: String = "") : SpeechInputState
    data class Success(val recognizedText: String) : SpeechInputState
    data class Error(val message: String) : SpeechInputState
}

class SpeechInputManager(private val context: Context) {
    private var speechRecognizer: SpeechRecognizer? = null

    private val _state = MutableStateFlow<SpeechInputState>(SpeechInputState.Idle)
    val state: StateFlow<SpeechInputState> = _state.asStateFlow()

    val isAvailable: Boolean
        get() = SpeechRecognizer.isRecognitionAvailable(context)

    fun startListening(language: AppLanguage) {
        if (!isAvailable) {
            _state.value = SpeechInputState.Error(
                if (language == AppLanguage.SINHALA) {
                    "මෙම උපාංගයේ හඬ හඳුනාගැනීම (Speech Recognition) ලබා ගත නොහැක. කරුණාකර ටයිප් කරන්න."
                } else {
                    "Speech recognition service is unavailable on this device. Please type your message."
                }
            )
            return
        }

        stopListening()

        val recognizer = SpeechRecognizer.createSpeechRecognizer(context)
        speechRecognizer = recognizer

        recognizer.setRecognitionListener(object : RecognitionListener {
            override fun onReadyForSpeech(params: Bundle?) {
                _state.value = SpeechInputState.Listening(rmsDb = 0f, partialText = "")
            }

            override fun onBeginningOfSpeech() {}

            override fun onRmsChanged(rmsdB: Float) {
                val current = _state.value
                if (current is SpeechInputState.Listening) {
                    _state.value = current.copy(rmsDb = rmsdB.coerceIn(0f, 12f))
                }
            }

            override fun onBufferReceived(buffer: ByteArray?) {}

            override fun onEndOfSpeech() {}

            override fun onError(error: Int) {
                val msg = mapErrorMessage(error, language)
                _state.value = SpeechInputState.Error(msg)
            }

            override fun onResults(results: Bundle?) {
                val matches = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                val text = matches?.firstOrNull()?.trim().orEmpty()
                if (text.isNotEmpty()) {
                    _state.value = SpeechInputState.Success(text)
                } else {
                    _state.value = SpeechInputState.Error(
                        if (language == AppLanguage.SINHALA) "හඬ පැහැදිලිව හඳුනාගත නොහැකි විය."
                        else "Didn't catch that. Please try speaking again."
                    )
                }
            }

            override fun onPartialResults(partialResults: Bundle?) {
                val partial = partialResults
                    ?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                    ?.firstOrNull()
                    ?.trim()
                    .orEmpty()
                val current = _state.value
                if (current is SpeechInputState.Listening && partial.isNotEmpty()) {
                    _state.value = current.copy(partialText = partial)
                }
            }

            override fun onEvent(eventType: Int, params: Bundle?) {}
        })

        val localeTag = when (language) {
            AppLanguage.SINHALA -> "si-LK"
            AppLanguage.ENGLISH -> "en-US"
            AppLanguage.BILINGUAL -> "en-US"
        }

        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(
                RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                RecognizerIntent.LANGUAGE_MODEL_FREE_FORM
            )
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, localeTag)
            putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
            putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 3)
        }

        runCatching {
            recognizer.startListening(intent)
        }.onFailure {
            _state.value = SpeechInputState.Error(
                "Could not start voice recognizer: ${it.localizedMessage ?: "unknown error"}"
            )
        }
    }

    fun stopListening() {
        runCatching {
            speechRecognizer?.stopListening()
            speechRecognizer?.destroy()
        }
        speechRecognizer = null
        if (_state.value is SpeechInputState.Listening) {
            _state.value = SpeechInputState.Idle
        }
    }

    fun resetState() {
        _state.value = SpeechInputState.Idle
    }

    private fun mapErrorMessage(error: Int, language: AppLanguage): String {
        val isSi = language == AppLanguage.SINHALA
        return when (error) {
            SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS ->
                if (isSi) "මයික්‍රෆෝන අවසරය අවශ්‍යයි." else "Microphone permission is required."
            SpeechRecognizer.ERROR_NO_MATCH, SpeechRecognizer.ERROR_SPEECH_TIMEOUT ->
                if (isSi) "හඬක් හමු නොවීය. නැවත උත්සාහ කරන්න." else "No speech detected. Tap the mic and try again."
            SpeechRecognizer.ERROR_NETWORK, SpeechRecognizer.ERROR_NETWORK_TIMEOUT ->
                if (isSi) "හඬ හඳුනාගැනීමට අන්තර්ජාලය හෝ Offline Voice Data අවශ්‍ය විය හැක." else "Voice recognition network unavailable; try typing or check offline voice packs."
            else ->
                if (isSi) "හඬ හඳුනාගැනීමේ දෝෂයකි ($error). ටයිප් කරන්න." else "Voice input unavailable (code $error). You can type anytime."
        }
    }
}
