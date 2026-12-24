package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.ui.navigation.NotqniRoutes
import com.example.ui.screens.AssessmentScreen
import com.example.ui.screens.AuditorySkillsScreen
import com.example.ui.screens.ChildProfilesScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.GamePlayScreen
import com.example.ui.screens.GamesHubScreen
import com.example.ui.screens.LanguageDevelopmentScreen
import com.example.ui.screens.ParentGuideScreen
import com.example.ui.screens.PhonemesScreen
import com.example.ui.screens.PhonologicalAwarenessScreen
import com.example.ui.screens.ProgressScreen
import com.example.ui.screens.SpeechTrainingScreen
import com.example.ui.screens.StoriesScreen
import com.example.ui.screens.StutteringScreen
import com.example.ui.theme.NotqniTheme
import com.example.ui.viewmodel.NotqniViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val vm: NotqniViewModel = viewModel()
            val prefs by vm.preferences.collectAsStateWithLifecycle()
            val profiles by vm.profiles.collectAsStateWithLifecycle()
            val activeChild by vm.activeChild.collectAsStateWithLifecycle()
            val sessions by vm.activeChildSessions.collectAsStateWithLifecycle()
            val recordings by vm.activeChildRecordings.collectAsStateWithLifecycle()
            val assessments by vm.activeChildAssessments.collectAsStateWithLifecycle()
            val audioState by vm.audioState.collectAsStateWithLifecycle()
            val toastMessage by vm.toastMessage.collectAsStateWithLifecycle()

            val navController = rememberNavController()
            val snackbarHostState = remember { SnackbarHostState() }

            LaunchedEffect(toastMessage) {
                val msg = toastMessage ?: return@LaunchedEffect
                snackbarHostState.showSnackbar(msg)
                vm.clearMessage()
            }

            NotqniTheme(darkTheme = prefs.darkThemeEnabled) {
                Scaffold(
                    snackbarHost = { SnackbarHost(snackbarHostState) },
                    modifier = Modifier.fillMaxSize(),
                ) { innerPadding ->
                    Box(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
                        NavHost(
                            navController = navController,
                            startDestination = NotqniRoutes.DASHBOARD,
                        ) {
                            composable(NotqniRoutes.DASHBOARD) {
                                DashboardScreen(
                                    activeChild = activeChild,
                                    sessions = sessions,
                                    audioState = audioState,
                                    onNavigate = { route -> navController.navigate(route) },
                                )
                            }

                            composable(NotqniRoutes.PROFILES) {
                                ChildProfilesScreen(
                                    profiles = profiles,
                                    activeChild = activeChild,
                                    onBack = { navController.popBackStack() },
                                    onSelect = vm::selectChild,
                                    onAdd = vm::addChild,
                                    onUpdate = vm::updateChild,
                                    onDelete = vm::deleteChild,
                                )
                            }

                            composable(NotqniRoutes.ASSESSMENT) {
                                AssessmentScreen(
                                    latestAssessment = assessments.firstOrNull(),
                                    onBack = { navController.popBackStack() },
                                    onSaveAssessment = vm::saveAssessment,
                                )
                            }

                            composable(NotqniRoutes.SPEECH_TRAINING) {
                                SpeechTrainingScreen(
                                    audioState = audioState,
                                    recordings = recordings,
                                    onBack = { navController.popBackStack() },
                                    onOpenPhonemes = { navController.navigate(NotqniRoutes.PHONEMES) },
                                    onSpeak = vm::speak,
                                    onRepeat = vm::repeatSpeech,
                                    onStop = vm::stopAudio,
                                    onSpeedChange = vm::setSpeechRate,
                                    onStartRecording = vm::startRecording,
                                    onStopRecording = vm::stopAndSaveRecording,
                                    onPlayRecording = vm::playRecording,
                                    onStopPlayingRecording = vm::stopPlayingRecording,
                                    onDeleteRecording = vm::deleteRecording,
                                    onLogPractice = { act ->
                                        vm.logSession("speech_training", "تدريبات النطق", act, correctCount = 0, incorrectCount = 0, durationSeconds = 45)
                                    },
                                )
                            }

                            composable(NotqniRoutes.PHONEMES) {
                                PhonemesScreen(
                                    dialect = prefs.dialect,
                                    audioState = audioState,
                                    recordings = recordings,
                                    onBack = { navController.popBackStack() },
                                    onDialectChange = vm::setDialect,
                                    onSpeak = vm::speak,
                                    onRepeat = vm::repeatSpeech,
                                    onStop = vm::stopAudio,
                                    onSpeedChange = vm::setSpeechRate,
                                    onPlayFx = { resId -> vm.playBundled(resId, isFx = true) },
                                    onStartRecording = vm::startRecording,
                                    onStopRecording = vm::stopAndSaveRecording,
                                    onPlayRecording = vm::playRecording,
                                    onStopPlayingRecording = vm::stopPlayingRecording,
                                    onDeleteRecording = vm::deleteRecording,
                                    onLogPhonemePractice = { phoneme, ok, wrong, word ->
                                        vm.logSession(
                                            moduleKey = "phonemes",
                                            moduleTitle = "التدريب على الأصوات",
                                            activityTitle = "صوت ${phoneme.phonemeSound}",
                                            soundOrTarget = phoneme.symbol,
                                            wordsPracticed = word,
                                            correctCount = ok,
                                            incorrectCount = wrong,
                                            durationSeconds = 35,
                                        )
                                    },
                                )
                            }

                            composable(NotqniRoutes.LANGUAGE_DEV) {
                                LanguageDevelopmentScreen(
                                    audioState = audioState,
                                    onBack = { navController.popBackStack() },
                                    onSpeak = vm::speak,
                                    onRepeat = vm::repeatSpeech,
                                    onStop = vm::stopAudio,
                                    onSpeedChange = vm::setSpeechRate,
                                    onPlayFx = { resId -> vm.playBundled(resId, isFx = true) },
                                    onStartRecording = vm::startRecording,
                                    onStopRecording = vm::stopAndSaveRecording,
                                    onLogResult = { level, ok, wrong ->
                                        vm.logSession(
                                            moduleKey = "language",
                                            moduleTitle = "تطوير اللغة",
                                            activityTitle = "المستوى ${level.levelNumber}: ${level.title}",
                                            correctCount = ok,
                                            incorrectCount = wrong,
                                            durationSeconds = 90,
                                        )
                                    },
                                )
                            }

                            composable(NotqniRoutes.STUTTERING) {
                                StutteringScreen(
                                    onBack = { navController.popBackStack() },
                                    onSpeak = vm::speak,
                                    onPlayBeat = { resId -> vm.playBundled(resId, isFx = false) },
                                    onLogSession = { act ->
                                        vm.logSession("stuttering", "التأتأة والطلاقة", act, correctCount = 0, incorrectCount = 0, durationSeconds = 90)
                                    },
                                )
                            }

                            composable(NotqniRoutes.AUDITORY) {
                                AuditorySkillsScreen(
                                    onBack = { navController.popBackStack() },
                                    onPlayAudio = { resId, isFx -> vm.playBundled(resId, isFx) },
                                    onSpeak = vm::speak,
                                    onLogResult = { act, ok, wrong ->
                                        vm.logSession("auditory", "المهارات السمعية", act, correctCount = ok, incorrectCount = wrong, durationSeconds = 40)
                                    },
                                )
                            }

                            composable(NotqniRoutes.PHONOLOGICAL) {
                                PhonologicalAwarenessScreen(
                                    onBack = { navController.popBackStack() },
                                    onSpeak = vm::speak,
                                    onPlayFx = { resId -> vm.playBundled(resId, isFx = true) },
                                    onLogResult = { ok, wrong ->
                                        vm.logSession("phonological", "الوعي الصوتي", "تدريب شامل", correctCount = ok, incorrectCount = wrong, durationSeconds = 120)
                                    },
                                )
                            }

                            composable(NotqniRoutes.GAMES) {
                                GamesHubScreen(
                                    onBack = { navController.popBackStack() },
                                    onOpenGame = { id -> navController.navigate(NotqniRoutes.gamePlayRoute(id)) },
                                )
                            }

                            composable(
                                route = NotqniRoutes.GAME_PLAY,
                                arguments = listOf(navArgument("gameId") { type = NavType.IntType }),
                            ) { backStackEntry ->
                                val gameId = backStackEntry.arguments?.getInt("gameId") ?: 1
                                GamePlayScreen(
                                    gameId = gameId,
                                    audioState = audioState,
                                    onBack = { navController.popBackStack() },
                                    onSpeak = vm::speak,
                                    onRepeat = vm::repeatSpeech,
                                    onStop = vm::stopAudio,
                                    onSpeedChange = vm::setSpeechRate,
                                    onPlayAudio = { resId, isFx -> vm.playBundled(resId, isFx) },
                                    onStartRecording = vm::startRecording,
                                    onStopRecording = vm::stopAndSaveRecording,
                                    onLogGameResult = { title, ok, wrong ->
                                        vm.logSession("games", "الألعاب التعليمية", title, correctCount = ok, incorrectCount = wrong, durationSeconds = 30)
                                    },
                                )
                            }

                            composable(NotqniRoutes.STORIES) {
                                StoriesScreen(
                                    onBack = { navController.popBackStack() },
                                    onSpeak = vm::speak,
                                    onPlayFx = { resId -> vm.playBundled(resId, isFx = true) },
                                    onLogStory = { title, ok, wrong ->
                                        vm.logSession("stories", "القصص التفاعلية", title, correctCount = ok, incorrectCount = wrong, durationSeconds = 150)
                                    },
                                )
                            }

                            composable(NotqniRoutes.PROGRESS) {
                                ProgressScreen(
                                    activeChild = activeChild,
                                    sessions = sessions,
                                    onBack = { navController.popBackStack() },
                                )
                            }

                            composable(NotqniRoutes.PARENT_GUIDE) {
                                ParentGuideScreen(
                                    activeChild = activeChild,
                                    sessions = sessions,
                                    latestAssessment = assessments.firstOrNull(),
                                    preferences = prefs,
                                    audioState = audioState,
                                    onBack = { navController.popBackStack() },
                                    onUpdateChildNotes = vm::updateChild,
                                    onSpeechRateChange = vm::setSpeechRate,
                                    onSelectVoice = vm::selectVoice,
                                    onDialectChange = vm::setDialect,
                                    onSoundFxChange = vm::setSoundEffects,
                                    onDarkThemeChange = vm::setDarkTheme,
                                    onShowMessage = vm::showMessage,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
