package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.audio.AudioEngineState
import com.example.data.curriculum.AuditoryData
import com.example.data.curriculum.PhonemeCurriculum
import com.example.ui.components.AudioControlPanel
import com.example.ui.components.FeedbackBanner
import com.example.ui.components.NotqniTopBar
import com.example.ui.theme.LavenderContainer
import com.example.ui.theme.MintGreenContainer
import com.example.ui.theme.SkyBlueContainer
import com.example.ui.theme.SkyBluePrimary
import com.example.ui.theme.TurquoiseContainer
import com.example.ui.theme.TurquoiseSecondary
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun GamePlayScreen(
    gameId: Int,
    audioState: AudioEngineState,
    onBack: () -> Unit,
    onSpeak: (String) -> Unit,
    onRepeat: () -> Unit,
    onStop: () -> Unit,
    onSpeedChange: (Float) -> Unit,
    onPlayAudio: (Int, Boolean) -> Unit,
    onStartRecording: (String, String) -> Unit,
    onStopRecording: () -> Unit,
    onLogGameResult: (String, Int, Int) -> Unit,
) {
    val gameInfo = AllTenGames.firstOrNull { it.id == gameId } ?: AllTenGames.first()
    var difficulty by remember { mutableStateOf("سهل") }
    var round by remember { mutableIntStateOf(0) }
    var score by remember { mutableIntStateOf(0) }
    var wrong by remember { mutableIntStateOf(0) }
    var feedback by remember { mutableStateOf("") }
    var isCorrect by remember { mutableStateOf<Boolean?>(null) }
    var seed by remember { mutableIntStateOf(0) }

    val optionCount = when (difficulty) {
        "سهل" -> 2
        "متوسط" -> 3
        else -> 4
    }

    fun restart() {
        round = 0; score = 0; wrong = 0; feedback = ""; isCorrect = null; seed++
    }

    Scaffold(
        topBar = {
            NotqniTopBar(
                title = "${gameInfo.emoji} ${gameInfo.title}",
                subtitle = "النقاط: $score  •  الجولة: ${round + 1}",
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
            // Difficulty & restart header
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("سهل", "متوسط", "متقدم").forEach { lv ->
                            FilterChip(
                                selected = difficulty == lv,
                                onClick = {
                                    difficulty = lv
                                    restart()
                                },
                                label = { Text(lv) },
                            )
                        }
                    }
                    OutlinedButton(onClick = { restart() }, modifier = Modifier.height(48.dp)) {
                        Icon(Icons.Rounded.Refresh, contentDescription = "إعادة", modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("إعادة")
                    }
                }
            }

            item {
                Surface(color = SkyBlueContainer.copy(alpha = 0.55f), shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
                    Text("التعليمات: ${gameInfo.desc}", style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(10.dp))
                }
            }

            when (gameId) {
                // 1: Identify picture, 2: Match sound & picture, 3: Find correct letter
                1, 2, 3 -> {
                    item {
                        val pool = remember(round, seed, optionCount) {
                            PhonemeCurriculum.allPhonemes.shuffled().take(optionCount)
                        }
                        val target = pool.first()
                        val shuffled = remember(pool) { pool.shuffled() }
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(22.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        ) {
                            Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                if (gameId == 3) {
                                    Text("ما الحرف الذي تبدأ به كلمة «${target.initial.wordMsa}»؟", style = MaterialTheme.typography.headlineSmall, color = SkyBluePrimary)
                                    Text(target.initial.emoji, fontSize = 54.sp, modifier = Modifier.align(Alignment.CenterHorizontally))
                                } else {
                                    Text(
                                        if (gameId == 1) "اختر صورة: «${target.initial.wordMsa}»" else "استمع للصوت ثم اختر الصورة المطابقة",
                                        style = MaterialTheme.typography.headlineSmall,
                                        color = SkyBluePrimary,
                                    )
                                }
                                Button(
                                    onClick = { onSpeak(if (gameId == 3) target.initial.wordMsa else target.initial.wordMsa) },
                                    modifier = Modifier.height(48.dp),
                                ) {
                                    Icon(Icons.AutoMirrored.Rounded.VolumeUp, contentDescription = null)
                                    Spacer(Modifier.width(6.dp))
                                    Text("استمع")
                                }
                                Column(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                                    shuffled.chunked(2).forEach { pair ->
                                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                                            pair.forEach { opt ->
                                                Surface(
                                                    modifier = Modifier
                                                        .weight(1f)
                                                        .height(92.dp)
                                                        .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(18.dp))
                                                        .clickable {
                                                            if (opt.id == target.id) {
                                                                score++
                                                                isCorrect = true
                                                                feedback = "أحسنت! إجابة صحيحة 🎉"
                                                                onPlayAudio(R.raw.fx_correct, true)
                                                                onLogGameResult(gameInfo.title, 1, 0)
                                                                round++
                                                            } else {
                                                                wrong++
                                                                isCorrect = false
                                                                feedback = "حاول مرة أخرى يا بطل!"
                                                                onPlayAudio(R.raw.fx_try_again, true)
                                                                onLogGameResult(gameInfo.title, 0, 1)
                                                            }
                                                        },
                                                    shape = RoundedCornerShape(18.dp),
                                                    color = TurquoiseContainer.copy(alpha = 0.28f),
                                                ) {
                                                    Column(
                                                        horizontalAlignment = Alignment.CenterHorizontally,
                                                        verticalArrangement = Arrangement.Center,
                                                    ) {
                                                        if (gameId == 3) {
                                                            val displayGlyph = if (opt.id == "hamza") "أ" else opt.symbol
                                                            Text(displayGlyph, fontSize = 36.sp, fontWeight = FontWeight.Bold, color = SkyBluePrimary)
                                                        } else {
                                                            Text(opt.initial.emoji, fontSize = 34.sp)
                                                            Text(opt.initial.wordMsa, style = MaterialTheme.typography.labelLarge)
                                                        }
                                                    }
                                                }
                                            }
                                            if (pair.size == 1) Spacer(Modifier.weight(1f))
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // 4: Listen and choose (environmental), 8: Animal sounds (real WAV!)
                4, 8 -> {
                    item {
                        val sourceList = if (gameId == 8) AuditoryData.animalSounds else AuditoryData.environmentalSounds
                        val pool = remember(round, seed, optionCount) {
                            sourceList.shuffled().take(optionCount.coerceAtMost(sourceList.size))
                        }
                        val target = pool.first()
                        val shuffled = remember(pool) { pool.shuffled() }
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(22.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        ) {
                            Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                Text("اضغط للاستماع ثم اختر الإجابة الصحيحة", style = MaterialTheme.typography.titleLarge, color = TurquoiseSecondary)
                                Button(
                                    onClick = { onPlayAudio(target.audioRes, false) },
                                    modifier = Modifier.fillMaxWidth().height(52.dp),
                                ) {
                                    Icon(Icons.AutoMirrored.Rounded.VolumeUp, contentDescription = null)
                                    Spacer(Modifier.width(6.dp))
                                    Text("شغّل الصوت الحقيقي")
                                }
                                Column(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                                    shuffled.chunked(2).forEach { pair ->
                                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                                            pair.forEach { opt ->
                                                Surface(
                                                    modifier = Modifier
                                                        .weight(1f)
                                                        .height(92.dp)
                                                        .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(18.dp))
                                                        .clickable {
                                                            if (opt.id == target.id) {
                                                                score++
                                                                isCorrect = true
                                                                feedback = "رائع! هذا صوت ${opt.title} 🎉"
                                                                onPlayAudio(R.raw.fx_correct, true)
                                                                onLogGameResult(gameInfo.title, 1, 0)
                                                                round++
                                                            } else {
                                                                wrong++
                                                                isCorrect = false
                                                                feedback = "استمع مرة أخرى وجرّب!"
                                                                onPlayAudio(R.raw.fx_try_again, true)
                                                                onLogGameResult(gameInfo.title, 0, 1)
                                                            }
                                                        },
                                                    shape = RoundedCornerShape(18.dp),
                                                    color = MintGreenContainer.copy(alpha = 0.45f),
                                                ) {
                                                    Column(
                                                        horizontalAlignment = Alignment.CenterHorizontally,
                                                        verticalArrangement = Arrangement.Center,
                                                    ) {
                                                        Text(opt.emoji, fontSize = 32.sp)
                                                        Text(opt.title, style = MaterialTheme.typography.titleSmall)
                                                    }
                                                }
                                            }
                                            if (pair.size == 1) Spacer(Modifier.weight(1f))
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // 5: Complete missing letter/word
                5 -> {
                    item {
                        val puzzles = remember {
                            listOf(
                                Triple("_َسَد", "أ", listOf("أ", "ب", "س")) to ("🦁" to "أسد"),
                                Triple("_َطَّة", "ب", listOf("ب", "ت", "م")) to ("🦆" to "بطة"),
                                Triple("_َمْس", "ش", listOf("ش", "ع", "ف")) to ("☀️" to "شمس"),
                                Triple("_َلَم", "ق", listOf("ق", "ن", "د")) to ("✏️" to "قلم"),
                                Triple("_َوْز", "م", listOf("م", "ر", "ز")) to ("🍌" to "موز"),
                                Triple("_َمَل", "ج", listOf("ج", "و", "ط")) to ("🐪" to "جمل"),
                                Triple("_ِفْدَع", "ض", listOf("ض", "غ", "ف")) to ("🐸" to "ضفدع"),
                                Triple("_َرْدَة", "و", listOf("و", "ص", "ل")) to ("🌹" to "وردة"),
                                Triple("_َرافَة", "ز", listOf("ز", "ظ", "ذ")) to ("🦒" to "زرافة"),
                                Triple("_يل", "ف", listOf("ف", "ك", "هـ")) to ("🐘" to "فيل"),
                            )
                        }
                        val (triple, meta) = puzzles[round % puzzles.size]
                        val (emoji, fullWord) = meta
                        val (masked, answer, choices) = triple
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(22.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        ) {
                            Column(
                                modifier = Modifier.padding(18.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                Text(emoji, fontSize = 54.sp)
                                Text(masked, fontSize = 38.sp, fontWeight = FontWeight.Bold, color = SkyBluePrimary)
                                Button(onClick = { onSpeak(fullWord) }, modifier = Modifier.height(48.dp)) {
                                    Icon(Icons.AutoMirrored.Rounded.VolumeUp, contentDescription = null)
                                    Spacer(Modifier.width(6.dp))
                                    Text("استمع للكلمة")
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                    choices.forEach { ch ->
                                        Button(
                                            onClick = {
                                                if (ch == answer) {
                                                    score++
                                                    isCorrect = true
                                                    feedback = "ممتاز! أكملت الكلمة بنجاح 🎉"
                                                    onPlayAudio(R.raw.fx_correct, true)
                                                    onLogGameResult(gameInfo.title, 1, 0)
                                                    round++
                                                } else {
                                                    wrong++
                                                    isCorrect = false
                                                    feedback = "جرّب حرفاً آخر!"
                                                    onPlayAudio(R.raw.fx_try_again, true)
                                                    onLogGameResult(gameInfo.title, 0, 1)
                                                }
                                            },
                                            modifier = Modifier.size(64.dp),
                                            shape = RoundedCornerShape(16.dp),
                                        ) {
                                            Text(ch, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // 6: Picture naming, 9: Repeat the word (with real mic recording!)
                6, 9 -> {
                    item {
                        val list = PhonemeCurriculum.allPhonemes
                        val item = list[(round + seed) % list.size]
                        val word = item.initial.wordMsa
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(22.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        ) {
                            Column(
                                modifier = Modifier.fillMaxWidth().padding(18.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Text(item.initial.emoji, fontSize = 64.sp)
                                Text(
                                    if (gameId == 6) "ما اسم هذه الصورة؟ انطقها وسجّل صوتك!" else "استمع وردّد الكلمة: «$word»",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = SkyBluePrimary,
                                )
                                Button(
                                    onClick = {
                                        score++
                                        isCorrect = true
                                        feedback = "بطل! أحسنت المحاولة 🌟"
                                        onPlayAudio(R.raw.fx_celebration, true)
                                        onLogGameResult(gameInfo.title, 1, 0)
                                        round++
                                    },
                                    modifier = Modifier.height(48.dp),
                                ) { Text("نطقت الكلمة — التالي!") }
                            }
                        }
                        Spacer(Modifier.height(10.dp))
                        AudioControlPanel(
                            targetText = word,
                            audioState = audioState,
                            onSpeak = onSpeak,
                            onRepeat = onRepeat,
                            onStop = onStop,
                            onSpeedChange = onSpeedChange,
                            onStartRecording = { onStartRecording("${gameInfo.title}: $word", item.symbol) },
                            onStopRecording = onStopRecording,
                        )
                    }
                }

                // 7: Memory cards game
                7 -> {
                    item {
                        MemoryCardsGame(
                            pairCount = when (difficulty) { "سهل" -> 3; "متوسط" -> 4; else -> 6 },
                            seed = seed,
                            onMatch = {
                                score++
                                isCorrect = true
                                feedback = "تطابق رائع! 🎉"
                                onPlayAudio(R.raw.fx_correct, true)
                                onLogGameResult(gameInfo.title, 1, 0)
                            },
                            onMiss = {
                                wrong++
                                isCorrect = false
                                feedback = "تذكّر أماكن البطاقات وجرّب مجدداً."
                            },
                            onComplete = {
                                onPlayAudio(R.raw.fx_celebration, true)
                                feedback = "فزت! طابقت جميع البطاقات 🏆"
                            },
                        )
                    }
                }

                // 10: Build sentences game
                else -> {
                    item {
                        val sentences = remember {
                            listOf(
                                listOf("البنت", "تأكل", "التفاحة") to "👧🍎",
                                listOf("السمكة", "تسبح", "في", "البحر") to "🐟🌊",
                                listOf("العصفور", "يغرد", "فوق", "الشجرة") to "🐦🌳",
                                listOf("الولد", "يقرأ", "الكتاب") to "👦📖",
                            )
                        }
                        val (targetWords, scene) = sentences[(round + seed) % sentences.size]
                        val scrambled = remember(round, seed) {
                            var attempt = targetWords.shuffled()
                            var tries = 0
                            while (attempt == targetWords && tries < 6) {
                                attempt = targetWords.shuffled()
                                tries++
                            }
                            attempt
                        }
                        val built = remember(round, seed) { mutableStateListOf<String>() }
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(22.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        ) {
                            Column(
                                modifier = Modifier.padding(18.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                Text(scene, fontSize = 48.sp, modifier = Modifier.align(Alignment.CenterHorizontally))
                                Text("اضغط على الكلمات بالترتيب الصحيح لتكوين الجملة:", style = MaterialTheme.typography.titleMedium)
                                Surface(
                                    color = LavenderContainer.copy(alpha = 0.6f),
                                    shape = RoundedCornerShape(16.dp),
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    Text(
                                        text = if (built.isEmpty()) "جملتك ستظهر هنا..." else built.joinToString(" "),
                                        style = MaterialTheme.typography.titleLarge,
                                        modifier = Modifier.padding(14.dp),
                                    )
                                }
                                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    scrambled.forEach { w ->
                                        val used = built.count { it == w } >= scrambled.count { it == w }
                                        FilterChip(
                                            selected = used,
                                            enabled = !used,
                                            onClick = { built.add(w) },
                                            label = { Text(w, style = MaterialTheme.typography.titleMedium) },
                                        )
                                    }
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedButton(
                                        onClick = { if (built.isNotEmpty()) built.removeAt(built.lastIndex) },
                                        enabled = built.isNotEmpty(),
                                        modifier = Modifier.height(48.dp),
                                    ) { Text("تراجع") }
                                    OutlinedButton(onClick = { built.clear() }, modifier = Modifier.height(48.dp)) { Text("مسح") }
                                    Button(
                                        onClick = {
                                            if (built.toList() == targetWords) {
                                                score++
                                                isCorrect = true
                                                feedback = "رائع! كوّنت جملة صحيحة 🎉"
                                                onSpeak(targetWords.joinToString(" "))
                                                onPlayAudio(R.raw.fx_celebration, true)
                                                onLogGameResult(gameInfo.title, 1, 0)
                                                round++
                                            } else {
                                                wrong++
                                                isCorrect = false
                                                feedback = "جرّب ترتيباً آخر ثم تحقق مجدداً."
                                                onPlayAudio(R.raw.fx_try_again, true)
                                                onLogGameResult(gameInfo.title, 0, 1)
                                            }
                                        },
                                        enabled = built.size == targetWords.size,
                                        modifier = Modifier.weight(1f).height(48.dp),
                                    ) { Text("تحقق من الجملة") }
                                }
                            }
                        }
                    }
                }
            }

            item { FeedbackBanner(isCorrect, feedback) }
        }
    }
}

@Composable
private fun MemoryCardsGame(
    pairCount: Int,
    seed: Int,
    onMatch: () -> Unit,
    onMiss: () -> Unit,
    onComplete: () -> Unit,
) {
    val scope = rememberCoroutineScope()
    val emojis = remember(pairCount, seed) {
        val base = listOf("🐱", "🦆", "🍎", "☀️", "🐦", "🚗", "🐸", "🌙").shuffled().take(pairCount)
        (base + base).shuffled()
    }
    val revealed = remember(pairCount, seed) { mutableStateListOf<Int>() }
    val matched = remember(pairCount, seed) { mutableStateListOf<Int>() }
    var busy by remember { mutableStateOf(false) }

    val cols = if (pairCount <= 3) 3 else 4
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        emojis.chunked(cols).forEachIndexed { rowIdx, row ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                row.forEachIndexed { colIdx, emoji ->
                    val idx = rowIdx * cols + colIdx
                    val isOpen = idx in revealed || idx in matched
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(78.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(
                                when {
                                    idx in matched -> MintGreenContainer
                                    isOpen -> SkyBlueContainer
                                    else -> SkyBluePrimary
                                }
                            )
                            .clickable(enabled = !busy && !isOpen) {
                                revealed.add(idx)
                                if (revealed.size == 2) {
                                    val (a, b) = revealed[0] to revealed[1]
                                    if (emojis[a] == emojis[b]) {
                                        matched.addAll(listOf(a, b))
                                        revealed.clear()
                                        onMatch()
                                        if (matched.size == emojis.size) onComplete()
                                    } else {
                                        busy = true
                                        onMiss()
                                        scope.launch {
                                            delay(700L)
                                            revealed.clear()
                                            busy = false
                                        }
                                    }
                                }
                            },
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = if (isOpen) emoji else "؟",
                            fontSize = 30.sp,
                            color = if (isOpen) Color.Unspecified else Color.White,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
            }
        }
    }
}
