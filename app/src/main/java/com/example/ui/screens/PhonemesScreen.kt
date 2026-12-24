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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.audio.AudioEngineState
import com.example.data.curriculum.ArticulationGroup
import com.example.data.curriculum.PhonemeCurriculum
import com.example.data.curriculum.PhonemeInfo
import com.example.data.curriculum.WordExample
import com.example.data.local.ArabicDialect
import com.example.data.local.RecordingItem
import com.example.ui.components.AudioControlPanel
import com.example.ui.components.FeedbackBanner
import com.example.ui.components.LocalRasterBanner
import com.example.ui.components.NotqniTopBar
import com.example.ui.components.TtsStatusBanner
import com.example.ui.theme.LavenderContainer
import com.example.ui.theme.LavenderTertiary
import com.example.ui.theme.MintGreen
import com.example.ui.theme.MintGreenContainer
import com.example.ui.theme.SkyBlueContainer
import com.example.ui.theme.SkyBluePrimary
import com.example.ui.theme.TurquoiseContainer
import com.example.ui.theme.TurquoiseSecondary

@Composable
fun PhonemesScreen(
    dialect: ArabicDialect,
    audioState: AudioEngineState,
    recordings: List<RecordingItem>,
    onBack: () -> Unit,
    onDialectChange: (ArabicDialect) -> Unit,
    onSpeak: (String) -> Unit,
    onRepeat: () -> Unit,
    onStop: () -> Unit,
    onSpeedChange: (Float) -> Unit,
    onPlayFx: (Int) -> Unit,
    onStartRecording: (String, String) -> Unit,
    onStopRecording: () -> Unit,
    onPlayRecording: (String) -> Unit,
    onStopPlayingRecording: () -> Unit,
    onDeleteRecording: (RecordingItem) -> Unit,
    onLogPhonemePractice: (PhonemeInfo, Int, Int, String) -> Unit,
) {
    var selectedGroup by remember { mutableStateOf(ArticulationGroup.ALL) }
    var selectedPhoneme by remember { mutableStateOf<PhonemeInfo?>(null) }

    val filtered = remember(selectedGroup) {
        if (selectedGroup == ArticulationGroup.ALL) PhonemeCurriculum.allPhonemes
        else PhonemeCurriculum.allPhonemes.filter { it.group == selectedGroup }
    }

    if (selectedPhoneme != null) {
        PhonemeDetailView(
            phoneme = selectedPhoneme!!,
            dialect = dialect,
            audioState = audioState,
            recordings = recordings.filter { it.targetWord == selectedPhoneme!!.symbol || it.label.contains(selectedPhoneme!!.symbol) },
            onBack = { selectedPhoneme = null },
            onDialectChange = onDialectChange,
            onSpeak = onSpeak,
            onRepeat = onRepeat,
            onStop = onStop,
            onSpeedChange = onSpeedChange,
            onPlayFx = onPlayFx,
            onStartRecording = onStartRecording,
            onStopRecording = onStopRecording,
            onPlayRecording = onPlayRecording,
            onStopPlayingRecording = onStopPlayingRecording,
            onDeleteRecording = onDeleteRecording,
            onLogPractice = onLogPhonemePractice,
        )
        return
    }

    Scaffold(
        topBar = {
            NotqniTopBar(
                title = "الأصوات العربية (28)",
                subtitle = "الفصحى والعراقية • مخارج الأصوات الصحيحة",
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
            // Mascot intro header
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = LavenderContainer.copy(alpha = 0.65f)),
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        LocalRasterBanner(
                            drawableRes = R.drawable.img_phoneme_mascot_1798100324533,
                            contentDescription = "صديق النطق الهدهد",
                            modifier = Modifier
                                .size(72.dp)
                                .clip(CircleShape),
                        )
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text("تدريب الصوت وليس اسم الحرف", style = MaterialTheme.typography.titleMedium, color = LavenderTertiary)
                            Text(
                                "اختر أي صوت للاستماع لمخرجه الصحيح ومواضعه (أول، وسط، آخر الكلمة) مع تمارين تمييز وتسجيل.",
                                style = MaterialTheme.typography.bodySmall,
                            )
                        }
                    }
                }
            }

            // Dialect toggle
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("اللهجة:", style = MaterialTheme.typography.titleSmall)
                    ArabicDialect.entries.forEach { d ->
                        FilterChip(
                            selected = dialect == d,
                            onClick = { onDialectChange(d) },
                            label = { Text(d.label) },
                            modifier = Modifier.testTag("dialect_${d.code}"),
                        )
                    }
                }
            }

            // Articulation group filters
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(ArticulationGroup.entries) { grp ->
                        FilterChip(
                            selected = selectedGroup == grp,
                            onClick = { selectedGroup = grp },
                            label = { Text(grp.label) },
                        )
                    }
                }
            }

            item { TtsStatusBanner(audioState) }

            // Grid of 28 phonemes (4 per row)
            val rows = filtered.chunked(4)
            items(rows.size) { rowIdx ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    rows[rowIdx].forEach { p ->
                        PhonemeTile(
                            phoneme = p,
                            onClick = { selectedPhoneme = p },
                            modifier = Modifier.weight(1f),
                        )
                    }
                    repeat(4 - rows[rowIdx].size) { Spacer(Modifier.weight(1f)) }
                }
            }
        }
    }
}

@Composable
private fun PhonemeTile(
    phoneme: PhonemeInfo,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val bg = when (phoneme.group) {
        ArticulationGroup.LIPS -> SkyBlueContainer
        ArticulationGroup.TEETH_TONGUE -> TurquoiseContainer
        ArticulationGroup.PALATE -> LavenderContainer
        ArticulationGroup.PHARYNX_GLOTTIS -> MintGreenContainer
        else -> MaterialTheme.colorScheme.surfaceVariant
    }
    val fg = when (phoneme.group) {
        ArticulationGroup.LIPS -> SkyBluePrimary
        ArticulationGroup.TEETH_TONGUE -> TurquoiseSecondary
        ArticulationGroup.PALATE -> LavenderTertiary
        ArticulationGroup.PHARYNX_GLOTTIS -> MintGreen
        else -> SkyBluePrimary
    }
    Card(
        modifier = modifier
            .height(92.dp)
            .clickable(onClick = onClick)
            .testTag("phoneme_tile_${phoneme.id}"),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = bg.copy(alpha = 0.78f)),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Text(
                text = phoneme.symbol,
                fontSize = 30.sp,
                fontWeight = FontWeight.Bold,
                color = fg,
            )
            Text(
                text = phoneme.letterName,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun PhonemeDetailView(
    phoneme: PhonemeInfo,
    dialect: ArabicDialect,
    audioState: AudioEngineState,
    recordings: List<RecordingItem>,
    onBack: () -> Unit,
    onDialectChange: (ArabicDialect) -> Unit,
    onSpeak: (String) -> Unit,
    onRepeat: () -> Unit,
    onStop: () -> Unit,
    onSpeedChange: (Float) -> Unit,
    onPlayFx: (Int) -> Unit,
    onStartRecording: (String, String) -> Unit,
    onStopRecording: () -> Unit,
    onPlayRecording: (String) -> Unit,
    onStopPlayingRecording: () -> Unit,
    onDeleteRecording: (RecordingItem) -> Unit,
    onLogPractice: (PhonemeInfo, Int, Int, String) -> Unit,
) {
    androidx.activity.compose.BackHandler(onBack = onBack)

    var quizFeedback by remember { mutableStateOf("") }
    var quizIsCorrect by remember { mutableStateOf<Boolean?>(null) }

    val activeSentence = if (dialect == ArabicDialect.IRAQI) phoneme.sentenceIraqi else phoneme.sentenceMsa
    val targetWordForQuiz = if (dialect == ArabicDialect.IRAQI) phoneme.initial.wordIraqi else phoneme.initial.wordMsa
    val distractors = remember(phoneme.id, dialect) {
        PhonemeCurriculum.allPhonemes
            .filter { it.id != phoneme.id }
            .shuffled()
            .take(2)
            .map { if (dialect == ArabicDialect.IRAQI) it.initial.wordIraqi to it.initial.emoji else it.initial.wordMsa to it.initial.emoji }
    }
    val quizOptions = remember(phoneme.id, dialect) {
        (listOf(targetWordForQuiz to phoneme.initial.emoji) + distractors).shuffled()
    }

    Scaffold(
        topBar = {
            NotqniTopBar(
                title = "صوت ${phoneme.phonemeSound}",
                subtitle = "اسم الحرف: ${phoneme.letterName}  •  الرمز الصوتي: ${phoneme.ipa}",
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
            // Big phoneme display + articulation properties
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(16.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(84.dp)
                                    .clip(RoundedCornerShape(22.dp))
                                    .background(SkyBlueContainer),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    phoneme.symbol,
                                    fontSize = 46.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = SkyBluePrimary,
                                )
                            }
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text("الصوت: ${phoneme.phonemeSound}", style = MaterialTheme.typography.titleLarge, color = SkyBluePrimary)
                                Text("اسم الحرف (مختلف عن الصوت): ${phoneme.letterName}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text("${phoneme.placeOfArticulation}", style = MaterialTheme.typography.labelLarge, color = TurquoiseSecondary)
                                Text("${phoneme.mannerOfArticulation} • ${phoneme.voicing}", style = MaterialTheme.typography.labelSmall)
                            }
                        }
                        Surface(
                            color = TurquoiseContainer.copy(alpha = 0.5f),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text(
                                text = "وصف المخرج: ${phoneme.articulationTip}",
                                style = MaterialTheme.typography.bodyMedium,
                                modifier = Modifier.padding(12.dp),
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            ArabicDialect.entries.forEach { d ->
                                FilterChip(
                                    selected = dialect == d,
                                    onClick = { onDialectChange(d) },
                                    label = { Text(d.label) },
                                )
                            }
                        }
                    }
                }
            }

            // Audio control & recording panel
            item {
                AudioControlPanel(
                    targetText = targetWordForQuiz,
                    audioState = audioState,
                    onSpeak = {
                        onSpeak(it)
                        onLogPractice(phoneme, 0, 0, targetWordForQuiz)
                    },
                    onRepeat = onRepeat,
                    onStop = onStop,
                    onSpeedChange = onSpeedChange,
                    onStartRecording = { onStartRecording("تدريب صوت ${phoneme.symbol} - $targetWordForQuiz", phoneme.symbol) },
                    onStopRecording = onStopRecording,
                    showSpeedSlider = true,
                )
            }

            // Word positions: Initial, Medial, Final
            item {
                Text("مواضع الصوت في الكلمة (${dialect.label})", style = MaterialTheme.typography.titleLarge)
            }

            val positions = listOf(phoneme.initial, phoneme.medial, phoneme.final)
            items(positions) { ex: WordExample ->
                val word = if (dialect == ArabicDialect.IRAQI) ex.wordIraqi else ex.wordMsa
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            onSpeak(word)
                            onLogPractice(phoneme, 0, 0, word)
                        },
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Text(ex.emoji, fontSize = 32.sp)
                        Column(modifier = Modifier.weight(1f)) {
                            Text(ex.positionLabel, style = MaterialTheme.typography.labelSmall, color = TurquoiseSecondary)
                            Text(word, style = MaterialTheme.typography.titleLarge)
                        }
                        IconButton(onClick = {
                            onSpeak(word)
                            onLogPractice(phoneme, 0, 0, word)
                        }) {
                            Icon(Icons.AutoMirrored.Rounded.VolumeUp, contentDescription = "نطق الكلمة", tint = SkyBluePrimary)
                        }
                    }
                }
            }

            // Sentence practice
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = LavenderContainer.copy(alpha = 0.65f)),
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text("تدريب الجملة (${dialect.label})", style = MaterialTheme.typography.titleMedium, color = LavenderTertiary)
                        Text(activeSentence, style = MaterialTheme.typography.titleLarge)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = {
                                    onSpeak(activeSentence)
                                    onLogPractice(phoneme, 0, 0, activeSentence)
                                },
                                modifier = Modifier.height(48.dp),
                            ) {
                                Icon(Icons.AutoMirrored.Rounded.VolumeUp, contentDescription = null)
                                Spacer(Modifier.width(6.dp))
                                Text("استمع للجملة")
                            }
                            OutlinedButton(
                                onClick = {
                                    onPlayFx(R.raw.fx_correct)
                                    onLogPractice(phoneme, 1, 0, "إتقان الجملة")
                                },
                                modifier = Modifier.height(48.dp),
                            ) {
                                Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = MintGreen)
                                Spacer(Modifier.width(4.dp))
                                Text("أحسنت!")
                            }
                        }
                    }
                }
            }

            // Interactive Sound & Picture Identification Mini-Quiz
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Text("اختبار تمييز الصوت والصورة", style = MaterialTheme.typography.titleMedium, color = SkyBluePrimary)
                        Text("اختر الصورة التي تبدأ بصوت «${phoneme.phonemeSound}»:", style = MaterialTheme.typography.bodyMedium)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            quizOptions.forEach { (word, emoji) ->
                                Surface(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(86.dp)
                                        .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(16.dp))
                                        .clickable {
                                            val correct = word == targetWordForQuiz
                                            if (correct) {
                                                quizIsCorrect = true
                                                quizFeedback = "ممتاز! كلمة «$word» تبدأ بصوت «${phoneme.phonemeSound}»."
                                                onPlayFx(R.raw.fx_correct)
                                                onLogPractice(phoneme, 1, 0, word)
                                            } else {
                                                quizIsCorrect = false
                                                quizFeedback = "محاولة رائعة! جرّب الاستماع مرة أخرى وابحث عن صوت «${phoneme.symbol}»."
                                                onPlayFx(R.raw.fx_try_again)
                                                onLogPractice(phoneme, 0, 1, word)
                                            }
                                        },
                                    shape = RoundedCornerShape(16.dp),
                                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                                ) {
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.Center,
                                    ) {
                                        Text(emoji, fontSize = 28.sp)
                                        Text(word, style = MaterialTheme.typography.labelMedium)
                                    }
                                }
                            }
                        }
                        FeedbackBanner(quizIsCorrect, quizFeedback)
                    }
                }
            }

            // Saved recordings for this phoneme
            if (recordings.isNotEmpty()) {
                item { Text("تسجيلاتك لهذا الصوت", style = MaterialTheme.typography.titleMedium) }
                items(recordings, key = { it.id }) { rec ->
                    val playing = audioState.isPlayingRecording && audioState.playingRecordingPath == rec.filePath
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            IconButton(onClick = { if (playing) onStopPlayingRecording() else onPlayRecording(rec.filePath) }) {
                                Icon(if (playing) Icons.Rounded.Stop else Icons.Rounded.PlayArrow, contentDescription = "تشغيل", tint = SkyBluePrimary)
                            }
                            Text(rec.label, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
                            IconButton(onClick = { onDeleteRecording(rec) }) {
                                Icon(Icons.Rounded.Delete, contentDescription = "حذف", tint = MaterialTheme.colorScheme.error)
                            }
                        }
                    }
                }
            }
            item { Spacer(Modifier.height(20.dp)) }
        }
    }
}
