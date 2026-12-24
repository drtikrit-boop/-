package com.example.audio

import android.content.Context
import android.media.MediaPlayer
import android.media.MediaRecorder
import android.os.Build
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.speech.tts.Voice
import android.util.Log
import androidx.annotation.RawRes
import com.example.R
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.io.File
import java.util.Locale

enum class TtsAvailability {
    INITIALIZING,
    ARABIC_READY,
    ARABIC_DATA_MISSING,
    ERROR,
}

data class AudioEngineState(
    val ttsAvailability: TtsAvailability = TtsAvailability.INITIALIZING,
    val statusMessage: String = "جارٍ تجهيز محرك الصوت العربي...",
    val availableArabicVoices: List<String> = emptyList(),
    val selectedVoiceName: String = "",
    val isSpeaking: Boolean = false,
    val lastSpokenText: String = "",
    val isRecording: Boolean = false,
    val isPlayingRecording: Boolean = false,
    val playingRecordingPath: String = "",
    val speechRate: Float = 0.85f,
    val soundFxEnabled: Boolean = true,
)

class AudioEngine(private val context: Context) {
    private val tag = "NotqniAudioEngine"
    private var tts: TextToSpeech? = null
    private var fxPlayer: MediaPlayer? = null
    private var refAudioPlayer: MediaPlayer? = null
    private var recordingPlayer: MediaPlayer? = null
    private var mediaRecorder: MediaRecorder? = null
    private var currentRecordingFile: File? = null
    private var recordingStartTimeMs: Long = 0L

    private var arabicVoicesMap: Map<String, Voice> = emptyMap()
    private var preferredVoiceName: String = ""

    private val _state = MutableStateFlow(AudioEngineState())
    val state: StateFlow<AudioEngineState> = _state.asStateFlow()

    init {
        initTts()
    }

    private fun initTts() {
        runCatching {
            tts = TextToSpeech(context.applicationContext) { status ->
                if (status == TextToSpeech.SUCCESS) {
                    configureArabicTts()
                } else {
                    _state.value = _state.value.copy(
                        ttsAvailability = TtsAvailability.ERROR,
                        statusMessage = "محرك النطق الآلي غير متوفر على هذا الجهاز. تتوفر الأصوات المسجّلة داخل التطبيق للعمل دون إنترنت.",
                    )
                }
            }
        }.onFailure { err ->
            Log.e(tag, "TTS init failed", err)
            _state.value = _state.value.copy(
                ttsAvailability = TtsAvailability.ERROR,
                statusMessage = "تعذر تشغيل محرك النطق الآلي. استخدم التسجيلات المدمجة كبديل فوري.",
            )
        }
    }

    private fun configureArabicTts() {
        val engine = tts ?: return
        val candidateLocales = listOf(
            Locale.forLanguageTag("ar-IQ"),
            Locale.forLanguageTag("ar-SA"),
            Locale.forLanguageTag("ar"),
        )
        var foundLocale: Locale? = null
        var bestResult = TextToSpeech.LANG_MISSING_DATA

        for (loc in candidateLocales) {
            val res = engine.isLanguageAvailable(loc)
            if (res >= TextToSpeech.LANG_AVAILABLE) {
                foundLocale = loc
                bestResult = res
                break
            }
        }

        val arVoices = runCatching {
            engine.voices
                ?.filter { it.locale.language.equals("ar", ignoreCase = true) }
                ?.sortedBy { if (it.isNetworkConnectionRequired) 1 else 0 }
                .orEmpty()
        }.getOrDefault(emptyList())

        arabicVoicesMap = arVoices.associateBy { it.name }

        engine.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
            override fun onStart(utteranceId: String?) {
                _state.value = _state.value.copy(isSpeaking = true)
            }

            override fun onDone(utteranceId: String?) {
                _state.value = _state.value.copy(isSpeaking = false)
            }

            @Deprecated("Deprecated in Java")
            override fun onError(utteranceId: String?) {
                _state.value = _state.value.copy(isSpeaking = false)
            }
        })

        if (foundLocale != null && bestResult >= TextToSpeech.LANG_AVAILABLE) {
            engine.language = foundLocale
            engine.setSpeechRate(_state.value.speechRate)
            val defaultVoice = arVoices.firstOrNull { it.name == preferredVoiceName }
                ?: arVoices.firstOrNull { !it.isNetworkConnectionRequired }
                ?: arVoices.firstOrNull()
            if (defaultVoice != null) {
                runCatching { engine.voice = defaultVoice }
            }
            val offlineReady = arVoices.any { !it.isNetworkConnectionRequired }
            val msg = if (offlineReady) {
                "الصوت العربي جاهز للعمل دون إنترنت (${foundLocale.displayName})."
            } else {
                "يتوفر صوت عربي على الجهاز، وقد يتطلب تنزيل حزمة اللغة العربية من إعدادات الجهاز للعمل دون إنترنت."
            }
            _state.value = _state.value.copy(
                ttsAvailability = TtsAvailability.ARABIC_READY,
                statusMessage = msg,
                availableArabicVoices = arVoices.map { it.name },
                selectedVoiceName = defaultVoice?.name.orEmpty(),
            )
        } else {
            _state.value = _state.value.copy(
                ttsAvailability = TtsAvailability.ARABIC_DATA_MISSING,
                statusMessage = "بيانات الصوت العربي غير مثبّتة على الجهاز. يمكنك تثبيتها من إعدادات تحويل النص إلى كلام، أو استخدام الأصوات التعليمية المدمجة.",
                availableArabicVoices = emptyList(),
            )
        }
    }

    fun setSpeechRate(rate: Float) {
        val clamped = rate.coerceIn(0.5f, 1.4f)
        tts?.setSpeechRate(clamped)
        _state.value = _state.value.copy(speechRate = clamped)
    }

    fun setSoundFxEnabled(enabled: Boolean) {
        _state.value = _state.value.copy(soundFxEnabled = enabled)
    }

    fun selectVoice(voiceName: String) {
        preferredVoiceName = voiceName
        val voice = arabicVoicesMap[voiceName] ?: return
        runCatching {
            tts?.voice = voice
            _state.value = _state.value.copy(selectedVoiceName = voiceName)
        }
    }

    fun speak(text: String, queueFlush: Boolean = true) {
        val cleaned = text.trim()
        if (cleaned.isEmpty()) return
        _state.value = _state.value.copy(lastSpokenText = cleaned)
        val engine = tts
        if (engine == null || _state.value.ttsAvailability != TtsAvailability.ARABIC_READY) {
            // Fall back cleanly to a gentle audible cue so user never gets silent dead click
            playBundledAudio(R.raw.fx_pop, isFx = true)
            return
        }
        engine.setSpeechRate(_state.value.speechRate)
        val mode = if (queueFlush) TextToSpeech.QUEUE_FLUSH else TextToSpeech.QUEUE_ADD
        val utteranceId = "notqni_${System.currentTimeMillis()}"
        engine.speak(cleaned, mode, null, utteranceId)
    }

    fun repeatLast() {
        val last = _state.value.lastSpokenText
        if (last.isNotEmpty()) {
            speak(last)
        }
    }

    fun stopSpeaking() {
        runCatching { tts?.stop() }
        stopRefAudio()
        _state.value = _state.value.copy(isSpeaking = false)
    }

    fun playBundledAudio(@RawRes resId: Int, isFx: Boolean = false, onComplete: (() -> Unit)? = null) {
        if (isFx && !_state.value.soundFxEnabled) {
            onComplete?.invoke()
            return
        }
        runCatching {
            val targetPlayer = if (isFx) {
                fxPlayer?.release()
                MediaPlayer.create(context, resId).also { fxPlayer = it }
            } else {
                refAudioPlayer?.release()
                MediaPlayer.create(context, resId).also { refAudioPlayer = it }
            }
            targetPlayer?.setOnCompletionListener { mp ->
                mp.release()
                if (isFx && fxPlayer === mp) fxPlayer = null
                if (!isFx && refAudioPlayer === mp) refAudioPlayer = null
                onComplete?.invoke()
            }
            targetPlayer?.start()
        }.onFailure { err ->
            Log.e(tag, "Failed to play bundled audio res=$resId", err)
            onComplete?.invoke()
        }
    }

    fun stopRefAudio() {
        runCatching {
            refAudioPlayer?.stop()
            refAudioPlayer?.release()
            refAudioPlayer = null
        }
    }

    fun startRecording(childId: Long, label: String): Result<File> {
        stopSpeaking()
        stopPlayingRecording()
        return runCatching {
            val dir = File(context.filesDir, "recordings/$childId")
            if (!dir.exists()) dir.mkdirs()
            val safeLabel = label.replace(Regex("[^a-zA-Z0-9_]"), "_").take(16)
            val file = File(dir, "rec_${System.currentTimeMillis()}_$safeLabel.m4a")
            val recorder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                MediaRecorder(context)
            } else {
                @Suppress("DEPRECATION")
                MediaRecorder()
            }
            recorder.apply {
                setAudioSource(MediaRecorder.AudioSource.MIC)
                setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
                setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
                setAudioEncodingBitRate(96000)
                setAudioSamplingRate(44100)
                setOutputFile(file.absolutePath)
                prepare()
                start()
            }
            mediaRecorder = recorder
            currentRecordingFile = file
            recordingStartTimeMs = System.currentTimeMillis()
            _state.value = _state.value.copy(isRecording = true)
            file
        }.onFailure { err ->
            Log.e(tag, "Start recording failed", err)
            releaseRecorder()
            _state.value = _state.value.copy(isRecording = false)
        }
    }

    fun stopRecording(): Pair<File, Long>? {
        val file = currentRecordingFile ?: return null
        val durationMs = (System.currentTimeMillis() - recordingStartTimeMs).coerceAtLeast(300L)
        val stoppedOk = runCatching {
            mediaRecorder?.stop()
            true
        }.getOrDefault(false)
        releaseRecorder()
        currentRecordingFile = null
        _state.value = _state.value.copy(isRecording = false)
        return if (stoppedOk && file.exists() && file.length() > 0L) {
            file to durationMs
        } else {
            runCatching { file.delete() }
            null
        }
    }

    private fun releaseRecorder() {
        runCatching { mediaRecorder?.reset() }
        runCatching { mediaRecorder?.release() }
        mediaRecorder = null
    }

    fun playRecording(filePath: String) {
        stopSpeaking()
        stopPlayingRecording()
        val file = File(filePath)
        if (!file.exists()) return
        runCatching {
            val player = MediaPlayer().apply {
                setDataSource(file.absolutePath)
                prepare()
                setOnCompletionListener { mp ->
                    mp.release()
                    if (recordingPlayer === mp) recordingPlayer = null
                    _state.value = _state.value.copy(
                        isPlayingRecording = false,
                        playingRecordingPath = "",
                    )
                }
                start()
            }
            recordingPlayer = player
            _state.value = _state.value.copy(
                isPlayingRecording = true,
                playingRecordingPath = filePath,
            )
        }.onFailure { err ->
            Log.e(tag, "Playback failed for $filePath", err)
            _state.value = _state.value.copy(
                isPlayingRecording = false,
                playingRecordingPath = "",
            )
        }
    }

    fun stopPlayingRecording() {
        runCatching {
            recordingPlayer?.stop()
            recordingPlayer?.release()
            recordingPlayer = null
        }
        _state.value = _state.value.copy(
            isPlayingRecording = false,
            playingRecordingPath = "",
        )
    }

    fun release() {
        releaseRecorder()
        stopPlayingRecording()
        stopRefAudio()
        runCatching {
            fxPlayer?.release()
            fxPlayer = null
        }
        runCatching {
            tts?.stop()
            tts?.shutdown()
            tts = null
        }
    }
}
