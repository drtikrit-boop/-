package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.audio.AudioEngineState
import com.example.data.curriculum.LanguageCurriculum
import com.example.data.curriculum.LanguageLevel
import com.example.data.curriculum.LanguageSkillType
import com.example.ui.components.AudioControlPanel
import com.example.ui.components.FeedbackBanner
import com.example.ui.components.NotqniTopBar
import com.example.ui.theme.LavenderContainer
import com.example.ui.theme.LavenderTertiary
import com.example.ui.theme.MintGreen
import com.example.ui.theme.MintGreenContainer
import com.example.ui.theme.SkyBlueContainer
import com.example.ui.theme.SkyBluePrimary
import com.example.ui.theme.TurquoiseContainer
import com.example.ui.theme.TurquoiseSecondary

@Composable
fun LanguageDevelopmentScreen(
    audioState: AudioEngineState,
    onBack: () -> Unit,
    onSpeak: (String) -> Unit,
    onRepeat: () -> Unit,
    onStop: () -> Unit,
    onSpeedChange: (Float) -> Unit,
    onPlayFx: (Int) -> Unit,
    onStartRecording: (String, String) -> Unit,
    onStopRecording: () -> Unit,
    onLogResult: (LanguageLevel, Int, Int) -> Unit,
) {
    var activeLevel by remember { mutableStateOf<LanguageLevel?>(null) }

    if (activeLevel != null) {
        LanguageLevelPlayView(
            level = activeLevel!!,
            audioState = audioState,
            onBack = { activeLevel = null },
            onSpeak = onSpeak,
            onRepeat = onRepeat,
            onStop = onStop,
            onSpeedChange = onSpeedChange,
            onPlayFx = onPlayFx,
            onStartRecording = onStartRecording,
            onStopRecording = onStopRecording,
            onLogResult = onLogResult,
        )
        return
    }

    Scaffold(
        topBar = {
            NotqniTopBar(
                title = "تطوير اللغة",
                subtitle = "10 مستويات متدرجة (استيعابية وتعبيرية)",
                onBack = onBack,
            )
        },
        containerColor = MaterialTheme.colorScheme.background,
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            items(LanguageCurriculum.levels, key = { it.levelNumber }) { level ->
                val isReceptive = level.skillType == LanguageSkillType.RECEPTIVE
                val badgeBg = if (isReceptive) SkyBlueContainer else LavenderContainer
                val badgeFg = if (isReceptive) SkyBluePrimary else LavenderTertiary
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { activeLevel = level },
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(54.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(badgeBg),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(level.emoji, fontSize = 26.sp)
                        }
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                Text("المستوى ${level.levelNumber}", style = MaterialTheme.typography.labelMedium, color = TurquoiseSecondary)
                                Surface(color = badgeBg, shape = RoundedCornerShape(8.dp)) {
                                    Text(level.skillType.label, style = MaterialTheme.typography.labelSmall, color = badgeFg, modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
                                }
                            }
                            Text(level.title, style = MaterialTheme.typography.titleMedium)
                            Text(level.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LanguageLevelPlayView(
    level: LanguageLevel,
    audioState: AudioEngineState,
    onBack: () -> Unit,
    onSpeak: (String) -> Unit,
    onRepeat: () -> Unit,
    onStop: () -> Unit,
    onSpeedChange: (Float) -> Unit,
    onPlayFx: (Int) -> Unit,
    onStartRecording: (String, String) -> Unit,
    onStopRecording: () -> Unit,
    onLogResult: (LanguageLevel, Int, Int) -> Unit,
) {
    androidx.activity.compose.BackHandler(onBack = onBack)

    var index by remember { mutableIntStateOf(0) }
    var feedback by remember { mutableStateOf("") }
    var isCorrect by remember { mutableStateOf<Boolean?>(null) }
    var score by remember { mutableIntStateOf(0) }
    var wrong by remember { mutableIntStateOf(0) }
    var finished by remember { mutableStateOf(false) }

    val ex = level.exercises[index]

    Scaffold(
        topBar = {
            NotqniTopBar(
                title = "المستوى ${level.levelNumber}: ${level.title}",
                subtitle = "${level.skillType.label} • تمرين ${index + 1} من ${level.exercises.size}",
                onBack = onBack,
            )
        },
        containerColor = MaterialTheme.colorScheme.background,
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (finished) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(24.dp),
                        colors = CardDefaults.cardColors(containerColor = MintGreenContainer),
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Text("🎉", fontSize = 52.sp)
                            Text("أحسنت! أكملت المستوى ${level.levelNumber}", style = MaterialTheme.typography.headlineSmall, color = Color(0xFF146B4F))
                            Text("النتيجة: $score من ${level.exercises.size}", style = MaterialTheme.typography.titleMedium)
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                Button(onClick = {
                                    index = 0; score = 0; wrong = 0; finished = false; feedback = ""; isCorrect = null
                                }) { Text("إعادة التدريب") }
                                Button(onClick = onBack) { Text("عودة للمستويات") }
                            }
                        }
                    }
                }
            } else {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(22.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Text(ex.prompt, style = MaterialTheme.typography.headlineSmall, color = SkyBluePrimary)
                            Button(
                                onClick = { onSpeak(ex.spokenText) },
                                modifier = Modifier.height(48.dp),
                            ) {
                                Icon(Icons.AutoMirrored.Rounded.VolumeUp, contentDescription = null)
                                Spacer(Modifier.width(6.dp))
                                Text("استمع للتوجيه الصوتي")
                            }
                            ex.options.forEachIndexed { optIdx, (label, emoji) ->
                                Surface(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(16.dp))
                                        .clickable {
                                            if (optIdx == ex.correctIndex) {
                                                score++
                                                isCorrect = true
                                                feedback = "رائع! إجابة صحيحة 🎉"
                                                onPlayFx(R.raw.fx_correct)
                                            } else {
                                                wrong++
                                                isCorrect = false
                                                feedback = "محاولة جميلة! جرّب الاستماع مرة أخرى."
                                                onPlayFx(R.raw.fx_try_again)
                                            }
                                        },
                                    shape = RoundedCornerShape(16.dp),
                                    color = TurquoiseContainer.copy(alpha = 0.25f),
                                ) {
                                    Row(
                                        modifier = Modifier.padding(14.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                                    ) {
                                        Text(emoji, fontSize = 28.sp)
                                        Text(label, style = MaterialTheme.typography.titleMedium)
                                    }
                                }
                            }
                            FeedbackBanner(isCorrect, feedback)
                            Surface(
                                color = SkyBlueContainer.copy(alpha = 0.5f),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Text("نصيحة للأهل: ${ex.tip}", style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(10.dp))
                            }
                        }
                    }
                }

                if (ex.requiresRecording) {
                    item {
                        AudioControlPanel(
                            targetText = ex.spokenText,
                            audioState = audioState,
                            onSpeak = onSpeak,
                            onRepeat = onRepeat,
                            onStop = onStop,
                            onSpeedChange = onSpeedChange,
                            onStartRecording = { onStartRecording("تطوير اللغة - مستوى ${level.levelNumber}", "لغة_${level.levelNumber}") },
                            onStopRecording = onStopRecording,
                        )
                    }
                }

                item {
                    Button(
                        onClick = {
                            if (index + 1 < level.exercises.size) {
                                index++
                                feedback = ""
                                isCorrect = null
                            } else {
                                onPlayFx(R.raw.fx_celebration)
                                onLogResult(level, score, wrong)
                                finished = true
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp),
                        shape = RoundedCornerShape(16.dp),
                    ) {
                        Text(if (index + 1 < level.exercises.size) "التمرين التالي" else "إنهاء وحفظ التقدم")
                    }
                }
            }
        }
    }
}
