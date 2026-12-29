package com.example.audio

import android.content.Context
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import com.example.localization.AppLanguage
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.UUID

/**
 * Multi-language Text-to-Speech controller supporting Arabic, English, French, German, and Italian
 * with adjustable speaking speed and speaking indicator state.
 */
class SpeechController(context: Context) {
    private var tts: TextToSpeech? = null
    private var ready = false

    private val _isSpeaking = MutableStateFlow(false)
    val isSpeaking: StateFlow<Boolean> = _isSpeaking.asStateFlow()

    private val _statusMessage = MutableStateFlow<String?>(null)
    val statusMessage: StateFlow<String?> = _statusMessage.asStateFlow()

    @Volatile private var defaultSpeechRate: Float = 0.9f

    init {
        tts = TextToSpeech(context.applicationContext) { status ->
            ready = status == TextToSpeech.SUCCESS
            if (ready) {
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
                })
            } else {
                _statusMessage.value = "Text-to-Speech engine unavailable on this device."
            }
        }
    }

    fun setSpeechRate(rate: Float) {
        defaultSpeechRate = rate.coerceIn(0.45f, 1.6f)
    }

    fun speak(text: String, language: AppLanguage, slow: Boolean = false) {
        val engine = tts ?: return
        if (!ready || text.isBlank()) return
        val res = engine.setLanguage(language.locale)
        if (res == TextToSpeech.LANG_MISSING_DATA || res == TextToSpeech.LANG_NOT_SUPPORTED) {
            _statusMessage.value = "${language.englishName} voice pack not installed on device."
            engine.setLanguage(AppLanguage.ENGLISH.locale)
        } else {
            _statusMessage.value = null
        }
        val rate = if (slow) (defaultSpeechRate * 0.65f).coerceAtLeast(0.4f) else defaultSpeechRate
        engine.setSpeechRate(rate)
        engine.setPitch(1.04f)
        engine.speak(text, TextToSpeech.QUEUE_FLUSH, null, UUID.randomUUID().toString())
    }

    fun stop() {
        try {
            tts?.stop()
        } catch (_: Exception) {
        }
        _isSpeaking.value = false
    }

    fun release() {
        try {
            tts?.stop()
            tts?.shutdown()
        } catch (_: Exception) {
        }
        tts = null
        ready = false
    }
}
