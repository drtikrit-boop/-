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
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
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
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.curriculum.AuditoryData
import com.example.ui.components.FeedbackBanner
import com.example.ui.components.LocalRasterBanner
import com.example.ui.components.NotqniTopBar
import com.example.ui.theme.LavenderContainer
import com.example.ui.theme.LavenderTertiary
import com.example.ui.theme.SkyBlueContainer
import com.example.ui.theme.SkyBluePrimary
import com.example.ui.theme.TurquoiseContainer
import com.example.ui.theme.TurquoiseSecondary
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun AuditorySkillsScreen(
    onBack: () -> Unit,
    onPlayAudio: (Int, Boolean) -> Unit,
    onSpeak: (String) -> Unit,
    onLogResult: (String, Int, Int) -> Unit,
) {
    val tabs = listOf("حيوانات", "بيئة", "تمييز", "ذاكرة سمعية", "اتجاه الصوت", "فهم سمعي")
    var selectedTab by remember { mutableIntStateOf(0) }
    val scope = rememberCoroutineScope()

    var feedback by remember { mutableStateOf("") }
    var isCorrect by remember { mutableStateOf<Boolean?>(null) }

    // Localization quiz state
    var targetLocIdx by remember { mutableIntStateOf(0) }

    // Auditory memory sequence state
    val memoryPool = remember { AuditoryData.animalSounds.take(4) }
    var memorySequence by remember { mutableStateOf(listOf(0, 1)) }
    var userInputSequence by remember { mutableStateOf(emptyList<Int>()) }
    var memoryPlaybackJob by remember { mutableStateOf<Job?>(null) }
    var mysteryChoiceByPair by remember { mutableStateOf(mapOf<String, Boolean>()) }

    Scaffold(
        topBar = {
            NotqniTopBar(
                title = "المهارات السمعية",
                subtitle = "أصوات حقيقية مدمجة للعمل دون إنترنت",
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
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                ) {
                    LocalRasterBanner(
                        drawableRes = R.drawable.img_auditory_banner_1798100323369,
                        contentDescription = "استكشاف أصوات الطبيعة والحيوانات",
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(16f / 7.5f),
                    )
                }
            }

            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(tabs.size) { idx ->
                        FilterChip(
                            selected = selectedTab == idx,
                            onClick = {
                                memoryPlaybackJob?.cancel()
                                selectedTab = idx
                                feedback = ""
                                isCorrect = null
                            },
                            label = { Text(tabs[idx]) },
                        )
                    }
                }
            }

            when (selectedTab) {
                0 -> { // Animal Sounds
                    val rows = AuditoryData.animalSounds.chunked(3)
                    items(rows.size) { r ->
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            rows[r].forEach { item ->
                                Card(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(112.dp)
                                        .clickable {
                                            onPlayAudio(item.audioRes, false)
                                            feedback = "هذا صوت: ${item.title} (${item.subtitle})"
                                            isCorrect = null
                                            onLogResult("أصوات الحيوانات", 0, 0)
                                        },
                                    shape = RoundedCornerShape(18.dp),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                ) {
                                    Column(
                                        modifier = Modifier.fillMaxSize().padding(8.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.Center,
                                    ) {
                                        Text(item.emoji, fontSize = 32.sp)
                                        Text(item.title, style = MaterialTheme.typography.titleSmall)
                                        Text(item.subtitle, style = MaterialTheme.typography.labelSmall, color = TurquoiseSecondary, maxLines = 1)
                                    }
                                }
                            }
                            repeat(3 - rows[r].size) { Spacer(Modifier.weight(1f)) }
                        }
                    }
                }

                1 -> { // Environmental sounds
                    items(AuditoryData.environmentalSounds) { item ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    onPlayAudio(item.audioRes, false)
                                    feedback = "صوت ${item.title}: ${item.subtitle}"
                                    isCorrect = null
                                    onLogResult("الأصوات البيئية", 0, 0)
                                },
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(50.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(SkyBlueContainer),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text(item.emoji, fontSize = 26.sp)
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(item.title, style = MaterialTheme.typography.titleMedium)
                                    Text(item.subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                Icon(Icons.AutoMirrored.Rounded.VolumeUp, contentDescription = "تشغيل", tint = SkyBluePrimary)
                            }
                        }
                    }
                }

                2 -> { // Discrimination pairs
                    items(AuditoryData.discriminationPairs) { pair ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        ) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Text(pair.title, style = MaterialTheme.typography.titleMedium, color = SkyBluePrimary)
                                Text(pair.promptText, style = MaterialTheme.typography.bodySmall)
                                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                                    Button(
                                        onClick = {
                                            onPlayAudio(pair.audioA, false)
                                            val mystery = mysteryChoiceByPair[pair.id]
                                            if (mystery != null) {
                                                if (mystery) {
                                                    isCorrect = true
                                                    feedback = "ممتاز! هذا هو الصوت «${pair.labelA}» 🎉"
                                                    onPlayAudio(R.raw.fx_correct, true)
                                                    onLogResult("التمييز السمعي", 1, 0)
                                                } else {
                                                    isCorrect = false
                                                    feedback = "الصوت الغامض كان «${pair.labelB}»، جرّب مرة أخرى."
                                                    onPlayAudio(R.raw.fx_try_again, true)
                                                    onLogResult("التمييز السمعي", 0, 1)
                                                }
                                                mysteryChoiceByPair = mysteryChoiceByPair - pair.id
                                            } else {
                                                onLogResult("التمييز السمعي", 0, 0)
                                            }
                                        },
                                        modifier = Modifier.weight(1f).height(52.dp),
                                    ) {
                                        Text("${pair.emojiA} ${pair.labelA}")
                                    }
                                    Button(
                                        onClick = {
                                            onPlayAudio(pair.audioB, false)
                                            val mystery = mysteryChoiceByPair[pair.id]
                                            if (mystery != null) {
                                                if (!mystery) {
                                                    isCorrect = true
                                                    feedback = "ممتاز! هذا هو الصوت «${pair.labelB}» 🎉"
                                                    onPlayAudio(R.raw.fx_correct, true)
                                                    onLogResult("التمييز السمعي", 1, 0)
                                                } else {
                                                    isCorrect = false
                                                    feedback = "الصوت الغامض كان «${pair.labelA}»، جرّب مرة أخرى."
                                                    onPlayAudio(R.raw.fx_try_again, true)
                                                    onLogResult("التمييز السمعي", 0, 1)
                                                }
                                                mysteryChoiceByPair = mysteryChoiceByPair - pair.id
                                            } else {
                                                onLogResult("التمييز السمعي", 0, 0)
                                            }
                                        },
                                        modifier = Modifier.weight(1f).height(52.dp),
                                    ) {
                                        Text("${pair.emojiB} ${pair.labelB}")
                                    }
                                }
                                FilterChip(
                                    selected = pair.id in mysteryChoiceByPair,
                                    onClick = {
                                        val pickA = listOf(true, false).random()
                                        mysteryChoiceByPair = mysteryChoiceByPair + (pair.id to pickA)
                                        onPlayAudio(if (pickA) pair.audioA else pair.audioB, false)
                                        feedback = "استمع جيداً! أي خيار سمعت للتو: «${pair.labelA}» أم «${pair.labelB}»؟"
                                        isCorrect = null
                                    },
                                    label = { Text("اختبر سمعك (صوت عشوائي)") },
                                )
                            }
                        }
                    }
                }

                3 -> { // Auditory Memory & Sequencing
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(22.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        ) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                Text("الذاكرة السمعية والتسلسل", style = MaterialTheme.typography.titleLarge, color = LavenderTertiary)
                                Text("استمع لتسلسل الأصوات ثم اضغط الحيوانات بنفس الترتيب الذي سمعته.", style = MaterialTheme.typography.bodySmall)
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Button(
                                        onClick = {
                                            memoryPlaybackJob?.cancel()
                                            userInputSequence = emptyList()
                                            memoryPlaybackJob = scope.launch {
                                                memorySequence.forEach { idx ->
                                                    onPlayAudio(memoryPool[idx].audioRes, false)
                                                    delay(1250L)
                                                }
                                            }
                                        },
                                        modifier = Modifier.height(48.dp),
                                    ) {
                                        Icon(Icons.Rounded.PlayArrow, contentDescription = null)
                                        Spacer(Modifier.width(4.dp))
                                        Text("شغّل التسلسل (${memorySequence.size})")
                                    }
                                    FilterChip(
                                        selected = false,
                                        onClick = {
                                            val newLen = if (memorySequence.size >= 3) 2 else memorySequence.size + 1
                                            memorySequence = List(newLen) { (0 until memoryPool.size).random() }
                                            userInputSequence = emptyList()
                                            feedback = "تم توليد تسلسل جديد من $newLen أصوات!"
                                            isCorrect = null
                                        },
                                        label = { Text("تسلسل جديد") },
                                    )
                                }
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    memoryPool.forEachIndexed { idx, item ->
                                        Surface(
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(84.dp)
                                                .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(16.dp))
                                                .clickable {
                                                    onPlayAudio(item.audioRes, false)
                                                    val next = userInputSequence + idx
                                                    userInputSequence = next
                                                    if (next.size == memorySequence.size) {
                                                        if (next == memorySequence) {
                                                            isCorrect = true
                                                            feedback = "ممتاز! تذكّرت التسلسل كاملاً 🎉"
                                                            onPlayAudio(R.raw.fx_correct, true)
                                                            onLogResult("الذاكرة السمعية", 1, 0)
                                                        } else {
                                                            isCorrect = false
                                                            feedback = "قريب جداً! أعد تشغيل التسلسل وجرّب مرة أخرى."
                                                            onPlayAudio(R.raw.fx_try_again, true)
                                                            onLogResult("الذاكرة السمعية", 0, 1)
                                                        }
                                                        userInputSequence = emptyList()
                                                    }
                                                },
                                            shape = RoundedCornerShape(16.dp),
                                            color = TurquoiseContainer.copy(alpha = 0.35f),
                                        ) {
                                            Column(
                                                horizontalAlignment = Alignment.CenterHorizontally,
                                                verticalArrangement = Arrangement.Center,
                                            ) {
                                                Text(item.emoji, fontSize = 28.sp)
                                                Text(item.title, style = MaterialTheme.typography.labelSmall)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                4 -> { // Stereo Sound Localization
                    item {
                        val currentLoc = AuditoryData.localizationItems[targetLocIdx]
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(22.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        ) {
                            Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Icon(Icons.Rounded.Headphones, contentDescription = null, tint = SkyBluePrimary)
                                    Text("تحديد اتجاه الصوت (تعليمي)", style = MaterialTheme.typography.titleMedium, color = SkyBluePrimary)
                                }
                                Text(
                                    "يُفضّل استخدام سماعات الرأس لهذا التمرين التعليمي. استمع وحدد من أي جهة صدر صوت الجرس.",
                                    style = MaterialTheme.typography.bodySmall,
                                )
                                Button(
                                    onClick = { onPlayAudio(currentLoc.audioRes, false) },
                                    modifier = Modifier.fillMaxWidth().height(50.dp),
                                ) {
                                    Icon(Icons.AutoMirrored.Rounded.VolumeUp, contentDescription = null)
                                    Spacer(Modifier.width(6.dp))
                                    Text("استمع لصوت الجرس")
                                }
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    listOf("right" to "يمين ➡️", "center" to "منتصف ⬆️", "left" to "يسار ⬅️").forEach { (dir, label) ->
                                        Button(
                                            onClick = {
                                                if (dir == currentLoc.expectedDirection) {
                                                    isCorrect = true
                                                    feedback = "أحسنت! (${currentLoc.label})"
                                                    onPlayAudio(R.raw.fx_correct, true)
                                                    onLogResult("تحديد اتجاه الصوت", 1, 0)
                                                    targetLocIdx = (targetLocIdx + 1) % AuditoryData.localizationItems.size
                                                } else {
                                                    isCorrect = false
                                                    feedback = "استمع مرة أخرى باستخدام السماعة وحدد الجهة."
                                                    onPlayAudio(R.raw.fx_try_again, true)
                                                    onLogResult("تحديد اتجاه الصوت", 0, 1)
                                                }
                                            },
                                            modifier = Modifier.weight(1f).height(50.dp),
                                        ) { Text(label, style = MaterialTheme.typography.labelMedium) }
                                    }
                                }
                            }
                        }
                    }
                }

                5 -> { // Listening Comprehension
                    items(AuditoryData.comprehensionItems) { item ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        ) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(item.storyText, style = MaterialTheme.typography.bodyLarge)
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Button(onClick = { onSpeak(item.storyText) }, modifier = Modifier.height(48.dp)) {
                                        Text("استمع للقصة")
                                    }
                                    FilterChip(
                                        selected = false,
                                        onClick = { onPlayAudio(item.cueAudio, false) },
                                        label = { Text("صوت مرافق") },
                                    )
                                }
                                Text(item.question, style = MaterialTheme.typography.titleSmall, color = SkyBluePrimary)
                                item.options.forEachIndexed { idx, opt ->
                                    Surface(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(14.dp))
                                            .clickable {
                                                if (idx == item.correctIndex) {
                                                    isCorrect = true
                                                    feedback = "ممتاز! إجابة صحيحة."
                                                    onPlayAudio(R.raw.fx_correct, true)
                                                    onLogResult("الفهم السمعي", 1, 0)
                                                } else {
                                                    isCorrect = false
                                                    feedback = "أعد الاستماع للقصة وجرّب مرة أخرى."
                                                    onPlayAudio(R.raw.fx_try_again, true)
                                                    onLogResult("الفهم السمعي", 0, 1)
                                                }
                                            },
                                        shape = RoundedCornerShape(14.dp),
                                        color = LavenderContainer.copy(alpha = 0.3f),
                                    ) {
                                        Text(opt, modifier = Modifier.padding(12.dp), style = MaterialTheme.typography.bodyMedium)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            item { FeedbackBanner(isCorrect, feedback) }
            item { Spacer(Modifier.height(16.dp)) }
        }
    }
}
