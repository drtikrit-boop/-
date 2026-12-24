package com.example.ui.viewmodel

import android.app.Application
import androidx.annotation.RawRes
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.AudioEngine
import com.example.audio.AudioEngineState
import com.example.data.local.AppPreferences
import com.example.data.local.ArabicDialect
import com.example.data.local.AssessmentResult
import com.example.data.local.ChildProfile
import com.example.data.local.NotqniDatabase
import com.example.data.local.NotqniPreferences
import com.example.data.local.NotqniRepository
import com.example.data.local.PracticeSession
import com.example.data.local.RecordingItem
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class NotqniViewModel(application: Application) : AndroidViewModel(application) {
    private val db = NotqniDatabase.getInstance(application)
    private val repository = NotqniRepository(db.notqniDao())
    private val prefsStore = NotqniPreferences(application)
    val audioEngine = AudioEngine(application)

    val preferences: StateFlow<AppPreferences> = prefsStore.preferencesFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), AppPreferences())

    val profiles: StateFlow<List<ChildProfile>> = repository.allProfiles
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val activeChild: StateFlow<ChildProfile?> = combine(profiles, preferences) { list, prefs ->
        list.firstOrNull { it.id == prefs.activeChildId } ?: list.firstOrNull()
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val activeChildSessions: StateFlow<List<PracticeSession>> = activeChild
        .flatMapLatest { child ->
            if (child != null) repository.getSessionsForChild(child.id) else flowOf(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val activeChildRecordings: StateFlow<List<RecordingItem>> = activeChild
        .flatMapLatest { child ->
            if (child != null) repository.getRecordingsForChild(child.id) else flowOf(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val activeChildAssessments: StateFlow<List<AssessmentResult>> = activeChild
        .flatMapLatest { child ->
            if (child != null) repository.getAssessmentsForChild(child.id) else flowOf(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val audioState: StateFlow<AudioEngineState> = audioEngine.state

    private val _toastMessage = MutableStateFlow<String?>(null)
    val toastMessage: StateFlow<String?> = _toastMessage.asStateFlow()

    private var pendingRecordingLabel: String = "تسجيل"
    private var pendingRecordingWord: String = ""

    init {
        viewModelScope.launch {
            preferences.collect { p ->
                audioEngine.setSpeechRate(p.speechRate)
                audioEngine.setSoundFxEnabled(p.soundEffectsEnabled)
                if (p.selectedVoiceName.isNotBlank()) {
                    audioEngine.selectVoice(p.selectedVoiceName)
                }
            }
        }
    }

    fun showMessage(msg: String) {
        _toastMessage.value = msg
    }

    fun clearMessage() {
        _toastMessage.value = null
    }

    // Profiles CRUD
    fun selectChild(childId: Long) {
        viewModelScope.launch {
            prefsStore.setActiveChildId(childId)
            showMessage("تم تفعيل ملف الطفل بنجاح")
        }
    }

    fun addChild(
        name: String,
        birthDateIso: String,
        gender: String,
        mainConcern: String,
        trainingLevel: String,
        clinicalNotes: String,
        avatarColorIndex: Int,
    ) {
        viewModelScope.launch {
            val id = repository.addProfile(
                ChildProfile(
                    name = name.trim(),
                    birthDateIso = birthDateIso.trim(),
                    gender = gender.trim(),
                    mainConcern = mainConcern.trim(),
                    trainingLevel = trainingLevel,
                    clinicalNotes = clinicalNotes.trim(),
                    avatarColorIndex = avatarColorIndex,
                )
            )
            prefsStore.setActiveChildId(id)
            showMessage("تم إنشاء ملف الطفل محلياً")
        }
    }

    fun updateChild(profile: ChildProfile) {
        viewModelScope.launch {
            repository.updateProfile(profile)
            showMessage("تم حفظ التعديلات")
        }
    }

    fun deleteChild(profile: ChildProfile) {
        viewModelScope.launch {
            repository.deleteProfile(profile)
            showMessage("تم حذف الملف وتسجيلاته المحلية")
        }
    }

    // Preferences
    fun setSpeechRate(rate: Float) {
        viewModelScope.launch {
            prefsStore.setSpeechRate(rate)
            audioEngine.setSpeechRate(rate)
        }
    }

    fun selectVoice(voiceName: String) {
        viewModelScope.launch {
            prefsStore.setSelectedVoiceName(voiceName)
            audioEngine.selectVoice(voiceName)
        }
    }

    fun setDialect(dialect: ArabicDialect) {
        viewModelScope.launch { prefsStore.setDialect(dialect) }
    }

    fun setSoundEffects(enabled: Boolean) {
        viewModelScope.launch {
            prefsStore.setSoundEffectsEnabled(enabled)
            audioEngine.setSoundFxEnabled(enabled)
        }
    }

    fun setDarkTheme(enabled: Boolean) {
        viewModelScope.launch { prefsStore.setDarkThemeEnabled(enabled) }
    }

    // Audio helpers
    fun speak(text: String) = audioEngine.speak(text)
    fun repeatSpeech() = audioEngine.repeatLast()
    fun stopAudio() = audioEngine.stopSpeaking()
    fun playBundled(@RawRes resId: Int, isFx: Boolean = false) = audioEngine.playBundledAudio(resId, isFx)

    fun startRecording(label: String, targetWord: String) {
        val childId = activeChild.value?.id ?: 0L
        pendingRecordingLabel = label
        pendingRecordingWord = targetWord
        val result = audioEngine.startRecording(childId, targetWord.ifBlank { label })
        if (result.isFailure) {
            showMessage("تعذر بدء التسجيل. يرجى التحقق من إذن الميكروفون.")
        }
    }

    fun stopAndSaveRecording() {
        val saved = audioEngine.stopRecording()
        if (saved == null) {
            showMessage("التسجيل قصير جداً أو لم يُحفظ، حاول مرة أخرى.")
            return
        }
        val child = activeChild.value
        val (file, durationMs) = saved
        if (child == null) {
            showMessage("تم حفظ التسجيل مؤقتاً. أنشئ ملف طفل لحفظه ضمن السجل الدائم.")
            return
        }
        viewModelScope.launch {
            repository.addRecording(
                RecordingItem(
                    childId = child.id,
                    label = pendingRecordingLabel,
                    targetWord = pendingRecordingWord,
                    filePath = file.absolutePath,
                    durationMs = durationMs,
                )
            )
            showMessage("تم حفظ تسجيل صوت الطفل محلياً")
        }
    }

    fun playRecording(path: String) = audioEngine.playRecording(path)
    fun stopPlayingRecording() = audioEngine.stopPlayingRecording()

    fun deleteRecording(item: RecordingItem) {
        viewModelScope.launch {
            audioEngine.stopPlayingRecording()
            repository.deleteRecording(item)
            showMessage("تم حذف التسجيل")
        }
    }

    // Progress & Sessions
    fun logSession(
        moduleKey: String,
        moduleTitle: String,
        activityTitle: String,
        soundOrTarget: String = "",
        wordsPracticed: String = "",
        correctCount: Int = 1,
        incorrectCount: Int = 0,
        durationSeconds: Int = 60,
        notes: String = "",
    ) {
        val child = activeChild.value ?: return
        viewModelScope.launch {
            repository.recordSession(
                PracticeSession(
                    childId = child.id,
                    moduleKey = moduleKey,
                    moduleTitle = moduleTitle,
                    activityTitle = activityTitle,
                    soundOrTarget = soundOrTarget,
                    wordsPracticed = wordsPracticed,
                    correctCount = correctCount,
                    incorrectCount = incorrectCount,
                    durationSeconds = durationSeconds,
                    notes = notes,
                )
            )
        }
    }

    fun saveAssessment(
        speechScore: Int,
        speechTotal: Int,
        receptiveScore: Int,
        receptiveTotal: Int,
        expressiveScore: Int,
        expressiveTotal: Int,
        auditoryScore: Int,
        auditoryTotal: Int,
        fluencyScore: Int,
        fluencyTotal: Int,
        summaryText: String,
    ) {
        val child = activeChild.value
        if (child == null) {
            showMessage("يرجى إنشاء ملف طفل أولاً لحفظ نتيجة المتابعة")
            return
        }
        viewModelScope.launch {
            repository.saveAssessment(
                AssessmentResult(
                    childId = child.id,
                    speechScore = speechScore,
                    speechTotal = speechTotal,
                    receptiveScore = receptiveScore,
                    receptiveTotal = receptiveTotal,
                    expressiveScore = expressiveScore,
                    expressiveTotal = expressiveTotal,
                    auditoryScore = auditoryScore,
                    auditoryTotal = auditoryTotal,
                    fluencyScore = fluencyScore,
                    fluencyTotal = fluencyTotal,
                    summaryText = summaryText,
                )
            )
            logSession(
                moduleKey = "assessment",
                moduleTitle = "تقييم المهارات الأولي",
                activityTitle = "استبيان متابعة أولي",
                correctCount = speechScore + receptiveScore + expressiveScore + auditoryScore + fluencyScore,
                incorrectCount = (speechTotal + receptiveTotal + expressiveTotal + auditoryTotal + fluencyTotal) -
                    (speechScore + receptiveScore + expressiveScore + auditoryScore + fluencyScore),
                durationSeconds = 180,
            )
            showMessage("تم حفظ ملخص متابعة المهارات محلياً")
        }
    }

    override fun onCleared() {
        super.onCleared()
        audioEngine.release()
    }
}
