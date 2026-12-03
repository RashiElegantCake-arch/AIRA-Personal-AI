package com.example.voice

import android.content.Context
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.Locale
import java.util.UUID

class TextToSpeechManager(context: Context) {
    private var tts: TextToSpeech? = null
    private var isInitialized = false

    private val _isSpeaking = MutableStateFlow(false)
    val isSpeaking: StateFlow<Boolean> = _isSpeaking.asStateFlow()

    private val _isSinhalaSupported = MutableStateFlow(false)
    val isSinhalaSupported: StateFlow<Boolean> = _isSinhalaSupported.asStateFlow()

    private val _ttsReady = MutableStateFlow(false)
    val ttsReady: StateFlow<Boolean> = _ttsReady.asStateFlow()

    init {
        tts = TextToSpeech(context.applicationContext) { status ->
            if (status == TextToSpeech.SUCCESS) {
                isInitialized = true
                _ttsReady.value = true
                val siLocale = Locale.forLanguageTag("si-LK")
                val siStatus = tts?.isLanguageAvailable(siLocale) ?: TextToSpeech.LANG_NOT_SUPPORTED
                _isSinhalaSupported.value = siStatus >= TextToSpeech.LANG_AVAILABLE
                tts?.language = Locale.US
                tts?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                    override fun onStart(utteranceId: String?) {
                        _isSpeaking.value = true
                    }

                    override fun onDone(utteranceId: String?) {
                        _isSpeaking.value = false
                    }

                    @Deprecated("Deprecated in Java")
                    override fun onError(utteranceId: String?) {
                        _isSpeaking.value = false
                    }

                    override fun onError(utteranceId: String?, errorCode: Int) {
                        _isSpeaking.value = false
                    }
                })
            } else {
                _ttsReady.value = false
            }
        }
    }

    fun speak(text: String, languageCode: String, speechRate: Float = 1.0f) {
        val engine = tts ?: return
        if (!isInitialized || text.isBlank()) return

        val targetLocale = if (languageCode == "si" && _isSinhalaSupported.value) {
            Locale.forLanguageTag("si-LK")
        } else {
            Locale.US
        }

        engine.language = targetLocale
        engine.setSpeechRate(speechRate.coerceIn(0.6f, 1.5f))
        val cleanText = text.replace(Regex("\\[.*?]"), "").trim()
        if (cleanText.isNotEmpty()) {
            engine.speak(cleanText, TextToSpeech.QUEUE_FLUSH, null, UUID.randomUUID().toString())
        }
    }

    fun stop() {
        runCatching {
            tts?.stop()
        }
        _isSpeaking.value = false
    }

    fun shutdown() {
        runCatching {
            tts?.stop()
            tts?.shutdown()
        }
        tts = null
    }
}
