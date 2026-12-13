package com.example.utils

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import com.example.data.local.AppLanguage
import com.example.ui.navigation.NexusRoutes
import java.util.Locale
import java.util.UUID

class VoiceEngine(private val context: Context) {
    private var tts: TextToSpeech? = null
    private var ttsReady: Boolean = false
    private var speechRecognizer: SpeechRecognizer? = null
    private var onSpeakDoneCallback: (() -> Unit)? = null

    init {
        tts = TextToSpeech(context.applicationContext) { status ->
            ttsReady = (status == TextToSpeech.SUCCESS)
            if (ttsReady) {
                tts?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                    override fun onStart(utteranceId: String?) {}
                    override fun onDone(utteranceId: String?) {
                        onSpeakDoneCallback?.invoke()
                        onSpeakDoneCallback = null
                    }
                    @Deprecated("Deprecated in Java")
                    override fun onError(utteranceId: String?) {
                        onSpeakDoneCallback = null
                    }
                })
            }
        }
    }

    fun speak(
        text: String,
        language: AppLanguage,
        rate: Float = 1.0f,
        onDone: (() -> Unit)? = null
    ) {
        if (!ttsReady || text.isBlank()) {
            onDone?.invoke()
            return
        }
        val locale = if (language == AppLanguage.HI) Locale.forLanguageTag("hi-IN") else Locale.US
        tts?.language = locale
        tts?.setSpeechRate(rate)
        onSpeakDoneCallback = onDone
        val utteranceId = UUID.randomUUID().toString()
        tts?.speak(text.take(1000), TextToSpeech.QUEUE_FLUSH, null, utteranceId)
    }

    fun stopSpeaking() {
        onSpeakDoneCallback = null
        tts?.stop()
    }

    fun isSpeechRecognitionAvailable(): Boolean =
        SpeechRecognizer.isRecognitionAvailable(context)

    fun startListening(
        language: AppLanguage,
        onRmsChanged: (Float) -> Unit,
        onPartial: (String) -> Unit,
        onFinal: (String) -> Unit,
        onError: (String) -> Unit
    ) {
        if (!isSpeechRecognitionAvailable()) {
            onError(
                if (language == AppLanguage.HI) "इस डिवाइस पर स्पीच रिकग्निशन उपलब्ध नहीं है।"
                else "Speech recognition service is unavailable on this device."
            )
            return
        }
        stopListening()
        val recognizer = SpeechRecognizer.createSpeechRecognizer(context)
        speechRecognizer = recognizer
        recognizer.setRecognitionListener(object : RecognitionListener {
            override fun onReadyForSpeech(params: Bundle?) {}
            override fun onBeginningOfSpeech() {}
            override fun onRmsChanged(rmsdB: Float) {
                onRmsChanged(rmsdB.coerceIn(0f, 12f) / 12f)
            }
            override fun onBufferReceived(buffer: ByteArray?) {}
            override fun onEndOfSpeech() {
                onRmsChanged(0f)
            }
            override fun onError(error: Int) {
                onRmsChanged(0f)
                val msg = when (error) {
                    SpeechRecognizer.ERROR_AUDIO -> "Audio recording error"
                    SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS -> "Microphone permission required"
                    SpeechRecognizer.ERROR_NETWORK, SpeechRecognizer.ERROR_NETWORK_TIMEOUT -> "Network error during speech recognition"
                    SpeechRecognizer.ERROR_NO_MATCH -> "Didn't catch that. Please speak again."
                    SpeechRecognizer.ERROR_SPEECH_TIMEOUT -> "Listening timed out. Tap mic to retry."
                    else -> "Voice input error ($error)"
                }
                onError(msg)
            }
            override fun onResults(results: Bundle?) {
                onRmsChanged(0f)
                val matches = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                val text = matches?.firstOrNull().orEmpty()
                if (text.isNotBlank()) onFinal(text)
                else onError("No speech detected.")
            }
            override fun onPartialResults(partialResults: Bundle?) {
                val matches = partialResults?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                val text = matches?.firstOrNull().orEmpty()
                if (text.isNotBlank()) onPartial(text)
            }
            override fun onEvent(eventType: Int, params: Bundle?) {}
        })

        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, if (language == AppLanguage.HI) "hi-IN" else "en-IN")
            putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
            putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 1)
        }
        recognizer.startListening(intent)
    }

    fun stopListening() {
        speechRecognizer?.stopListening()
        speechRecognizer?.destroy()
        speechRecognizer = null
    }

    fun release() {
        stopListening()
        stopSpeaking()
        tts?.shutdown()
        tts = null
    }

    companion object {
        fun detectNavigationRoute(transcript: String): String? {
            val lower = transcript.lowercase()
            val hasNavVerb = listOf("open", "go to", "launch", "start", "show", "खोलो", "चलो", "दिखाओ")
                .any { lower.contains(it) }
            if (!hasNavVerb) return null
            return when {
                lower.contains("kali") || lower.contains("linux") || lower.contains("terminal") || lower.contains("काली") -> NexusRoutes.KALI
                lower.contains("cod") || lower.contains("python") || lower.contains("html") || lower.contains("कोडिंग") -> NexusRoutes.CODING
                lower.contains("educat") || lower.contains("bihar") || lower.contains("study") || lower.contains("शिक्षा") || lower.contains("पढ़ाई") -> NexusRoutes.EDUCATION
                lower.contains("kisan") || lower.contains("farm") || lower.contains("crop") || lower.contains("किसान") || lower.contains("खेती") -> NexusRoutes.KISAN
                lower.contains("form") || lower.contains("job") || lower.contains("scholar") || lower.contains("फॉर्म") -> NexusRoutes.FORMSAATHI
                lower.contains("english") || lower.contains("grammar") || lower.contains("अंग्रेजी") -> NexusRoutes.ENGLISH
                lower.contains("gaon") || lower.contains("village") || lower.contains("shop") || lower.contains("गाँव") -> NexusRoutes.GAONCONNECT
                lower.contains("creator") || lower.contains("logo") || lower.contains("poster") || lower.contains("क्रिएटर") -> NexusRoutes.CREATOR
                lower.contains("assistant") || lower.contains("chat") || lower.contains("चैट") -> NexusRoutes.ASSISTANT
                lower.contains("setting") || lower.contains("सेटिंग") -> NexusRoutes.SETTINGS
                lower.contains("profile") || lower.contains("प्रोफ़ाइल") -> NexusRoutes.PROFILE
                lower.contains("camera") || lower.contains("vision") || lower.contains("कैमरा") || lower.contains("देखो") -> NexusRoutes.CAMERA_VISION
                lower.contains("companion") || lower.contains("screen") || lower.contains("privacy") || lower.contains("कंपैनियन") || lower.contains("स्क्रीन") -> NexusRoutes.COMPANION
                lower.contains("home") || lower.contains("dashboard") || lower.contains("होम") -> NexusRoutes.DASHBOARD
                else -> null
            }
        }
    }
}
