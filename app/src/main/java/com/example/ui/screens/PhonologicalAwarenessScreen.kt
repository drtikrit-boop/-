package com.example.ui.screens

import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.curriculum.LanguageCurriculum
import com.example.ui.components.FeedbackBanner
import com.example.ui.components.NotqniTopBar
import com.example.ui.theme.LavenderContainer
import com.example.ui.theme.MintGreenContainer
import com.example.ui.theme.SkyBluePrimary
import com.example.ui.theme.WarmAmber
import com.example.ui.theme.WarmAmberContainer

@Composable
fun PhonologicalAwarenessScreen(
    onBack: () -> Unit,
    onSpeak: (String) -> Unit,
    onPlayFx: (Int) -> Unit,
    onLogResult: (Int, Int) -> Unit,
) {
    val items = LanguageCurriculum.phonologicalItems
    var idx by remember { mutableIntStateOf(0) }
    var score by remember { mutableIntStateOf(0) }
    var wrong by remember { mutableIntStateOf(0) }
    var feedback by remember { mutableStateOf("") }
    var isCorrect by remember { mutableStateOf<Boolean?>(null) }
    var done by remember { mutableStateOf(false) }

    val current = items[idx]

    Scaffold(
        topBar = {
            NotqniTopBar(
                title = "الوعي الصوتي",
                subtitle = "القافية • المقاطع • الصوت الأول • الدمج",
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
            if (done) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(24.dp),
                        colors = CardDefaults.cardColors(containerColor = MintGreenContainer),
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(26.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Text("🌟 رائع! أكملت تدريبات الوعي الصوتي", style = MaterialTheme.typography.headlineSmall)
                            Text("النتيجة: $score إجابة صحيحة من ${items.size}", style = MaterialTheme.typography.titleMedium)
                            Button(onClick = {
                                idx = 0; score = 0; wrong = 0; feedback = ""; isCorrect = null; done = false
                            }) { Text("إعادة التدريب") }
                        }
                    }
                }
            } else {
                item {
                    LinearProgressIndicator(
                        progress = { (idx + 1f) / items.size },
                        modifier = Modifier.fillMaxWidth().height(10.dp),
                        strokeCap = StrokeCap.Round,
                    )
                }
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(22.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    ) {
                        Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Surface(color = WarmAmberContainer, shape = RoundedCornerShape(10.dp)) {
                                Text(current.category, style = MaterialTheme.typography.labelLarge, color = WarmAmber, modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp))
                            }
                            Text(current.question, style = MaterialTheme.typography.headlineSmall, color = SkyBluePrimary)
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(onClick = { onSpeak(current.spokenCue) }, modifier = Modifier.height(48.dp)) {
                                    Icon(Icons.AutoMirrored.Rounded.VolumeUp, contentDescription = null)
                                    Spacer(Modifier.width(6.dp))
                                    Text("استمع للكلمة")
                                }
                                Button(onClick = { onPlayFx(R.raw.sound_clap) }, modifier = Modifier.height(48.dp)) {
                                    Text("👏 تصفيق")
                                }
                            }
                            current.options.forEachIndexed { oIdx, opt ->
                                Surface(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(16.dp))
                                        .clickable {
                                            if (oIdx == current.correctIndex) {
                                                score++
                                                isCorrect = true
                                                feedback = "أحسنت! ${current.explanation}"
                                                onPlayFx(R.raw.fx_correct)
                                            } else {
                                                wrong++
                                                isCorrect = false
                                                feedback = "محاولة جميلة! جرّب الاستماع والتصفيق مع المقاطع."
                                                onPlayFx(R.raw.fx_try_again)
                                            }
                                        },
                                    shape = RoundedCornerShape(16.dp),
                                    color = LavenderContainer.copy(alpha = 0.3f),
                                ) {
                                    Text(opt, style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(14.dp))
                                }
                            }
                            FeedbackBanner(isCorrect, feedback)
                        }
                    }
                }
                item {
                    Button(
                        onClick = {
                            if (idx + 1 < items.size) {
                                idx++; feedback = ""; isCorrect = null
                            } else {
                                onPlayFx(R.raw.fx_celebration)
                                onLogResult(score, wrong)
                                done = true
                            }
                        },
                        modifier = Modifier.fillMaxWidth().height(52.dp),
                        shape = RoundedCornerShape(16.dp),
                    ) {
                        Text(if (idx + 1 < items.size) "السؤال التالي" else "إنهاء وحفظ النتيجة")
                    }
                }
            }
        }
    }
}
