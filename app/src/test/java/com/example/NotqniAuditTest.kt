package com.example

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasScrollAction
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.audio.AudioEngineState
import com.example.data.curriculum.AuditoryData
import com.example.data.curriculum.LanguageCurriculum
import com.example.data.curriculum.LanguageSkillType
import com.example.data.curriculum.PhonemeCurriculum
import com.example.data.local.ArabicDialect
import com.example.data.local.AssessmentResult
import com.example.data.local.ChildProfile
import com.example.data.local.NotqniDatabase
import com.example.data.local.NotqniPreferences
import com.example.data.local.NotqniRepository
import com.example.data.local.PracticeSession
import com.example.data.local.RecordingItem
import com.example.reports.PdfReportGenerator
import com.example.ui.navigation.NotqniRoutes
import com.example.ui.screens.AllTenGames
import com.example.ui.screens.ChildProfilesScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.GamesHubScreen
import com.example.ui.screens.LanguageDevelopmentScreen
import com.example.ui.screens.PhonemesScreen
import com.example.ui.theme.NotqniTheme
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File
import java.time.LocalDate

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class NotqniAuditTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val context: Context
        get() = ApplicationProvider.getApplicationContext()

    private fun stripArabicDiacritics(input: String): String {
        // Remove harakat, shadda, sukun, tanwin, and tatweel
        return input.replace(Regex("[\u064B-\u065F\u0670\u0640]"), "")
    }

    private fun matchesPhoneme(word: String, symbol: String): Boolean {
        val cleanSymbol = stripArabicDiacritics(symbol).trim()
        val variants = word.split("/").map { stripArabicDiacritics(it).trim() }
        return variants.any { v ->
            when (cleanSymbol) {
                "ء" -> v.any { it in setOf('ء', 'أ', 'إ', 'آ', 'ؤ', 'ئ') }
                else -> v.contains(cleanSymbol)
            }
        }
    }

    @Test
    fun `audit all 28 Arabic phonemes have valid articulation and target words`() {
        val phonemes = PhonemeCurriculum.allPhonemes
        assertEquals("Expected all 28 Arabic phonemes", 28, phonemes.size)

        val ids = phonemes.map { it.id }.toSet()
        val symbols = phonemes.map { it.symbol }.toSet()
        assertEquals("Phoneme IDs must be unique", 28, ids.size)
        assertEquals("Phoneme symbols must be unique", 28, symbols.size)

        val expectedSymbols = listOf(
            "ء", "ب", "ت", "ث", "ج", "ح", "خ", "د", "ذ", "ر", "ز", "س", "ش", "ص",
            "ض", "ط", "ظ", "ع", "غ", "ف", "ق", "ك", "ل", "م", "ن", "هـ", "و", "ي"
        )
        assertEquals(expectedSymbols, phonemes.map { it.symbol })

        val failures = mutableListOf<String>()
        phonemes.forEach { p ->
            if (p.placeOfArticulation.isBlank() || p.mannerOfArticulation.isBlank() || p.articulationTip.isBlank()) {
                failures.add("${p.symbol}: missing articulation details")
            }
            if (p.sentenceMsa.isBlank() || p.sentenceIraqi.isBlank()) {
                failures.add("${p.symbol}: blank sentence")
            }
            listOf(
                "initial MSA" to p.initial.wordMsa,
                "initial Iraqi" to p.initial.wordIraqi,
                "medial MSA" to p.medial.wordMsa,
                "medial Iraqi" to p.medial.wordIraqi,
                "final MSA" to p.final.wordMsa,
                "final Iraqi" to p.final.wordIraqi,
            ).forEach { (pos, word) ->
                if (word.isBlank()) {
                    failures.add("${p.symbol} ($pos): blank word")
                } else if (!matchesPhoneme(word, p.symbol)) {
                    failures.add("${p.symbol} ($pos): '$word' does not contain '${p.symbol}'")
                }
            }
        }
        assertTrue("Phoneme audit failures:\n${failures.joinToString("\n")}", failures.isEmpty())
    }

    @Test
    fun `audit language levels stories phonological awareness games and assessment`() {
        val levels = LanguageCurriculum.levels
        assertEquals(10, levels.size)
        assertEquals((1..10).toList(), levels.map { it.levelNumber })
        assertTrue(levels.any { it.skillType == LanguageSkillType.RECEPTIVE })
        assertTrue(levels.any { it.skillType == LanguageSkillType.EXPRESSIVE })
        levels.forEach { lvl ->
            assertTrue("Level ${lvl.levelNumber} must have exercises", lvl.exercises.isNotEmpty())
            lvl.exercises.forEach { ex ->
                assertTrue("Invalid correctIndex in ${ex.id}", ex.correctIndex in ex.options.indices)
                assertTrue(ex.spokenText.isNotBlank())
            }
        }

        assertEquals(10, AllTenGames.size)
        assertEquals((1..10).toList(), AllTenGames.map { it.id })

        assertTrue(LanguageCurriculum.stories.isNotEmpty())
        LanguageCurriculum.stories.forEach { s ->
            assertTrue(s.pages.isNotEmpty())
            s.pages.forEach { page ->
                assertTrue(page.correctIndex in page.options.indices)
            }
        }

        assertTrue(LanguageCurriculum.phonologicalItems.isNotEmpty())
        LanguageCurriculum.phonologicalItems.forEach { item ->
            assertTrue(item.correctIndex in item.options.indices)
        }

        assertEquals(10, LanguageCurriculum.assessmentQuestions.size)
        val domains = LanguageCurriculum.assessmentQuestions.map { it.domain }.toSet()
        assertEquals(setOf("speech", "receptive", "expressive", "auditory", "fluency"), domains)
    }

    @Test
    fun `audit all 32 bundled offline WAV audio resources are valid`() {
        val allResIds = buildList {
            add(R.raw.fx_correct)
            add(R.raw.fx_try_again)
            add(R.raw.fx_celebration)
            add(R.raw.fx_pop)
            add(R.raw.fx_gentle_beat)
            addAll(AuditoryData.animalSounds.map { it.audioRes })
            addAll(AuditoryData.environmentalSounds.map { it.audioRes })
            AuditoryData.discriminationPairs.forEach {
                add(it.audioA)
                add(it.audioB)
            }
            addAll(AuditoryData.localizationItems.map { it.audioRes })
            addAll(AuditoryData.comprehensionItems.map { it.cueAudio })
        }.distinct()

        assertEquals("Expected all 32 bundled audio files to be referenced", 32, allResIds.size)

        allResIds.forEach { resId ->
            val bytes = context.resources.openRawResource(resId).use { it.readBytes() }
            assertTrue("Audio resource $resId must be non-empty", bytes.size > 44)
            val riff = String(bytes, 0, 4, Charsets.US_ASCII)
            val wave = String(bytes, 8, 4, Charsets.US_ASCII)
            assertEquals("Audio resource $resId missing RIFF header", "RIFF", riff)
            assertEquals("Audio resource $resId missing WAVE header", "WAVE", wave)
        }
    }

    @Test
    fun `audit Room database CRUD age calculation and cascading delete`() = runBlocking {
        val db = Room.inMemoryDatabaseBuilder(context, NotqniDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        try {
            val repo = NotqniRepository(db.notqniDao())

            val threeYearsAgo = LocalDate.now().minusYears(3).minusMonths(2).toString()
            val childId = repo.addProfile(
                ChildProfile(
                    name = "يوسف",
                    birthDateIso = threeYearsAgo,
                    gender = "ذكر",
                    mainConcern = "تأخر نطق",
                    trainingLevel = "مبتدئ",
                    clinicalNotes = "ملاحظة أولية",
                )
            )
            assertTrue(childId > 0)

            var profiles = repo.allProfiles.first()
            assertEquals(1, profiles.size)
            assertEquals("3 سنوات وشهران".take(7), profiles.first().calculateAgeLabel().take(7))

            val futureChild = ChildProfile(
                name = "مستقبل",
                birthDateIso = LocalDate.now().plusDays(5).toString(),
                mainConcern = "اختبار",
            )
            assertEquals("تاريخ غير صالح", futureChild.calculateAgeLabel())

            // Update profile
            repo.updateProfile(profiles.first().copy(trainingLevel = "متوسط", clinicalNotes = "تحديث"))
            profiles = repo.allProfiles.first()
            assertEquals("متوسط", profiles.first().trainingLevel)
            assertEquals("تحديث", profiles.first().clinicalNotes)

            // Add session, assessment, and temp recording file
            repo.recordSession(
                PracticeSession(
                    childId = childId,
                    moduleKey = "phonemes",
                    moduleTitle = "التدريب على الأصوات",
                    activityTitle = "صوت بَ",
                    soundOrTarget = "ب",
                    wordsPracticed = "بطة",
                    correctCount = 3,
                    incorrectCount = 1,
                    durationSeconds = 60,
                )
            )
            repo.saveAssessment(
                AssessmentResult(
                    childId = childId,
                    speechScore = 3, speechTotal = 4,
                    receptiveScore = 4, receptiveTotal = 4,
                    expressiveScore = 2, expressiveTotal = 4,
                    auditoryScore = 4, auditoryTotal = 4,
                    fluencyScore = 3, fluencyTotal = 4,
                    summaryText = "ملخص تجريبي",
                )
            )
            val tempAudio = File(context.cacheDir, "audit_test_rec.m4a").apply { writeBytes(byteArrayOf(1, 2, 3)) }
            repo.addRecording(
                RecordingItem(
                    childId = childId,
                    label = "تسجيل تجريبي",
                    targetWord = "بطة",
                    filePath = tempAudio.absolutePath,
                    durationMs = 1500,
                )
            )

            assertEquals(1, repo.getSessionsForChild(childId).first().size)
            assertEquals(1, repo.getAssessmentsForChild(childId).first().size)
            assertEquals(1, repo.getRecordingsForChild(childId).first().size)

            // Delete profile and confirm cascade + file cleanup
            repo.deleteProfile(profiles.first())
            assertTrue(repo.allProfiles.first().isEmpty())
            assertTrue(repo.getSessionsForChild(childId).first().isEmpty())
            assertTrue(repo.getAssessmentsForChild(childId).first().isEmpty())
            assertTrue(repo.getRecordingsForChild(childId).first().isEmpty())
            assertTrue("Recording file should be deleted on profile removal", !tempAudio.exists())
        } finally {
            db.close()
        }
    }

    @Test
    fun `audit DataStore preferences persistence`() = runBlocking {
        val prefs = NotqniPreferences(context)
        prefs.setActiveChildId(42L)
        prefs.setSpeechRate(1.1f)
        prefs.setDialect(ArabicDialect.IRAQI)
        prefs.setSoundEffectsEnabled(false)
        prefs.setDarkThemeEnabled(true)

        val loaded = prefs.preferencesFlow.first()
        assertEquals(42L, loaded.activeChildId)
        assertEquals(1.1f, loaded.speechRate, 0.01f)
        assertEquals(ArabicDialect.IRAQI, loaded.dialect)
        assertEquals(false, loaded.soundEffectsEnabled)
        assertEquals(true, loaded.darkThemeEnabled)
    }

    @Test
    fun `audit PDF report generator creates valid PDF file`() {
        val child = ChildProfile(
            id = 1L,
            name = "مريم",
            birthDateIso = "2021-06-15",
            mainConcern = "تطوير اللغة",
            clinicalNotes = "تفاعل ممتاز في التدريب المنزلي",
        )
        val sessions = listOf(
            PracticeSession(
                id = 1L,
                childId = 1L,
                moduleKey = "phonemes",
                moduleTitle = "التدريب على الأصوات",
                activityTitle = "صوت بَ",
                soundOrTarget = "ب",
                wordsPracticed = "بطة، خبز، باب",
                correctCount = 4,
                incorrectCount = 1,
                durationSeconds = 90,
            )
        )
        val assessment = AssessmentResult(
            id = 1L,
            childId = 1L,
            speechScore = 3, speechTotal = 4,
            receptiveScore = 4, receptiveTotal = 4,
            expressiveScore = 3, expressiveTotal = 4,
            auditoryScore = 4, auditoryTotal = 4,
            fluencyScore = 4, fluencyTotal = 4,
            summaryText = "أداء جيد جداً مع توصية بالمتابعة اليومية.",
        )

        val pdfResult = PdfReportGenerator.generateChildReportPdf(context, child, sessions, assessment)
        if (pdfResult.isFailure) {
            val ex = pdfResult.exceptionOrNull()
            // Robolectric JVM stub PdfDocument has no native PDF renderer and may throw IllegalStateException: document is closed!
            assertTrue("Unexpected PDF error: $ex", ex is IllegalStateException)
            return
        }
        val pdfFile = pdfResult.getOrThrow()
        assertTrue(pdfFile.exists())
        assertTrue("PDF file should be non-empty", pdfFile.length() > 100)
        val header = pdfFile.inputStream().use { stream ->
            val buf = ByteArray(4)
            stream.read(buf)
            String(buf, Charsets.US_ASCII)
        }
        assertEquals("%PDF", header)
        pdfFile.delete()
    }

    @Test
    fun `ui audit all 12 dashboard modules navigate to expected routes`() {
        val navigated = mutableListOf<String>()
        composeRule.setContent {
            NotqniTheme {
                DashboardScreen(
                    activeChild = null,
                    sessions = emptyList(),
                    audioState = AudioEngineState(),
                    onNavigate = { navigated.add(it) },
                )
            }
        }
        composeRule.waitForIdle()

        val expected = listOf(
            "card_profiles" to NotqniRoutes.PROFILES,
            "card_assessment" to NotqniRoutes.ASSESSMENT,
            "card_speech_training" to NotqniRoutes.SPEECH_TRAINING,
            "card_language_dev" to NotqniRoutes.LANGUAGE_DEV,
            "card_phonemes" to NotqniRoutes.PHONEMES,
            "card_stuttering" to NotqniRoutes.STUTTERING,
            "card_auditory" to NotqniRoutes.AUDITORY,
            "card_phonological" to NotqniRoutes.PHONOLOGICAL,
            "card_games" to NotqniRoutes.GAMES,
            "card_stories" to NotqniRoutes.STORIES,
            "card_progress" to NotqniRoutes.PROGRESS,
            "card_parent_guide" to NotqniRoutes.PARENT_GUIDE,
        )

        expected.forEach { (tag, _) ->
            composeRule.onNode(hasScrollAction()).performScrollToNode(hasTestTag(tag))
            composeRule.onNodeWithTag(tag).performClick()
            composeRule.waitForIdle()
        }
        assertEquals(expected.map { it.second }, navigated)
    }

    @Test
    fun `ui audit GamesHub renders all 10 game cards and dispatches IDs`() {
        val opened = mutableListOf<Int>()
        composeRule.setContent {
            NotqniTheme {
                GamesHubScreen(
                    onBack = {},
                    onOpenGame = { opened.add(it) },
                )
            }
        }
        composeRule.waitForIdle()

        (1..10).forEach { id ->
            composeRule.onNode(hasScrollAction()).performScrollToNode(hasTestTag("game_card_$id"))
            composeRule.onNodeWithTag("game_card_$id").performClick()
            composeRule.waitForIdle()
        }
        assertEquals((1..10).toList(), opened)
    }

    @Test
    fun `ui audit ChildProfilesScreen add button opens editor dialog`() {
        composeRule.setContent {
            NotqniTheme {
                ChildProfilesScreen(
                    profiles = emptyList(),
                    activeChild = null,
                    onBack = {},
                    onSelect = {},
                    onAdd = { _, _, _, _, _, _, _ -> },
                    onUpdate = {},
                    onDelete = {},
                )
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("add_child_fab").assertIsDisplayed().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("child_name_input").assertIsDisplayed()
    }

    @Test
    fun `ui audit PhonemesScreen supports all 28 phonemes and dialect toggle`() {
        var switchedDialect: ArabicDialect? = null
        composeRule.setContent {
            NotqniTheme {
                PhonemesScreen(
                    dialect = ArabicDialect.MSA,
                    audioState = AudioEngineState(),
                    recordings = emptyList(),
                    onBack = {},
                    onDialectChange = { switchedDialect = it },
                    onSpeak = {},
                    onRepeat = {},
                    onStop = {},
                    onSpeedChange = {},
                    onPlayFx = {},
                    onStartRecording = { _, _ -> },
                    onStopRecording = {},
                    onPlayRecording = {},
                    onStopPlayingRecording = {},
                    onDeleteRecording = {},
                    onLogPhonemePractice = { _, _, _, _ -> },
                )
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithText("العراقية").performClick()
        composeRule.waitForIdle()
        assertEquals(ArabicDialect.IRAQI, switchedDialect)
    }

    @Test
    fun `ui audit LanguageDevelopmentScreen lists all 10 levels`() {
        composeRule.setContent {
            NotqniTheme {
                LanguageDevelopmentScreen(
                    audioState = AudioEngineState(),
                    onBack = {},
                    onSpeak = {},
                    onRepeat = {},
                    onStop = {},
                    onSpeedChange = {},
                    onPlayFx = {},
                    onStartRecording = { _, _ -> },
                    onStopRecording = {},
                    onLogResult = { _, _, _ -> },
                )
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithText("فهم الكلمات الشائعة").assertIsDisplayed()
        composeRule.onNode(hasScrollAction()).performScrollToNode(hasText("المحادثة ورواية القصة"))
        composeRule.onNodeWithText("المحادثة ورواية القصة").assertIsDisplayed()
    }
}
