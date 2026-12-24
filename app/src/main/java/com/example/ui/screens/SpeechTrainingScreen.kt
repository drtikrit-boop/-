package com.example.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.audio.AudioEngineState
import com.example.data.local.RecordingItem
import com.example.ui.components.AudioControlPanel
import com.example.ui.components.NotqniTopBar
import com.example.ui.components.SectionHeader
import com.example.ui.components.TtsStatusBanner
import com.example.ui.theme.SkyBlueContainer
import com.example.ui.theme.SkyBluePrimary
import com.example.ui.theme.TurquoiseContainer
import com.example.ui.theme.TurquoiseSecondary

private data class WarmupCard(val title: String, val emoji: String, val steps: String, val spoken: String)

@Composable
fun SpeechTrainingScreen(
    audioState: AudioEngineState,
    recordings: List<RecordingItem>,
    onBack: () -> Unit,
    onOpenPhonemes: () -> Unit,
    onSpeak: (String) -> Unit,
    onRepeat: () -> Unit,
    onStop: () -> Unit,
    onSpeedChange: (Float) -> Unit,
    onStartRecording: (String, String) -> Unit,
    onStopRecording: () -> Unit,
    onPlayRecording: (String) -> Unit,
    onStopPlayingRecording: () -> Unit,
    onDeleteRecording: (RecordingItem) -> Unit,
    onLogPractice: (String) -> Unit,
) {
    val warmups = listOf(
        WarmupCard("لعبة نفخ الفقاعات", "🫧", "خذ نفساً هادئاً من الأنف، ثم انفخ الهواء برفق كأنك تطلق فقاعة صابون طويلة.", "خذ نفساً هادئاً وانفخ برفق مثل فقاعة الصابون"),
        WarmupCard("ابتسامة وشفتان مدوّرتان", "😊", "ابتسم ابتسامة عريضة لمدة 3 ثوانٍ، ثم دوّر الشفتين بلطف كحرف الواو (أو).", "ابتسم بلطف ثم دور شفتيك مثل صوت الواو"),
        WarmupCard("لسان القطة اللطيف", "🐱", "المس بطرف اللسان خلف الأسنان العليا برفق دون شدّ، ثم استرح وأعد المحاولة 3 مرات.", "المس بطرف لسانك خلف الأسنان العليا برفق"),
        WarmupCard("طنين النحلة الهادئ", "🐝", "أطبق الشفتين برفق وأصدر صوت طنين ناعم: مممم... ثم صوت النحلة: زززز.", "أصدر صوتاً ناعماً ومريحاً: مممم ثم زززز"),
    )

    Scaffold(
        topBar = {
            NotqniTopBar(
                title = "تدريبات النطق",
                subtitle = "إحماء لطيف واستوديو تسجيل صوتي محلي",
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
            item { TtsStatusBanner(audioState) }

            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = SkyBlueContainer),
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Icon(
                            Icons.Rounded.GraphicEq,
                            contentDescription = null,
                            tint = SkyBluePrimary,
                            modifier = Modifier.size(36.dp),
                        )
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text("تدريب الأصوات العربية (28)", style = MaterialTheme.typography.titleMedium, color = SkyBluePrimary)
                            Text("ابدأ بتدريب كل صوت في أول الكلمة ووسطها وآخرها.", style = MaterialTheme.typography.bodySmall)
                        }
                        Button(
                            onClick = onOpenPhonemes,
                            modifier = Modifier.height(48.dp),
                        ) {
                            Text("افتح")
                        }
                    }
                }
            }

            item {
                SectionHeader(
                    title = "استوديو تسجيل صوت الطفل",
                    subtitle = "سجّل نطق الكلمة واستمع له مباشرةً مع طفلك لتشجيعه.",
                )
            }

            item {
                AudioControlPanel(
                    targetText = "مرحباً يا بطل، هيا نردد معاً بصوت واضح ومريح: بَ، تَ، مَ، سَ",
                    audioState = audioState,
                    onSpeak = {
                        onSpeak(it)
                        onLogPractice("إحماء صوتي")
                    },
                    onRepeat = onRepeat,
                    onStop = onStop,
                    onSpeedChange = onSpeedChange,
                    onStartRecording = { onStartRecording("تدريب نطق حر", "نطق_حر") },
                    onStopRecording = onStopRecording,
                    showSpeedSlider = true,
                )
            }

            item { SectionHeader(title = "تمارين الإحماء الممتعة", subtitle = "دون ضغط أو إجبار — باللعب والمرح.") }

            items(warmups) { card ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(52.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(TurquoiseContainer),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(card.emoji, fontSize = 26.sp)
                        }
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(card.title, style = MaterialTheme.typography.titleMedium)
                            Text(card.steps, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        IconButton(onClick = {
                            onSpeak(card.spoken)
                            onLogPractice(card.title)
                        }) {
                            Icon(Icons.Rounded.PlayArrow, contentDescription = "استمع", tint = TurquoiseSecondary)
                        }
                    }
                }
            }

            item {
                SectionHeader(
                    title = "التسجيلات المحفوظة (${recordings.size})",
                    subtitle = "محفوظة محلياً فقط ويمكنك حذف أي تسجيل في أي وقت.",
                )
            }

            if (recordings.isEmpty()) {
                item {
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            "لا توجد تسجيلات بعد. اضغط «سجّل» أعلاه لبدء أول تسجيل صوتي محلي.",
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(14.dp),
                        )
                    }
                }
            } else {
                items(recordings, key = { it.id }) { rec ->
                    val isThisPlaying = audioState.isPlayingRecording && audioState.playingRecordingPath == rec.filePath
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            IconButton(
                                onClick = {
                                    if (isThisPlaying) onStopPlayingRecording() else onPlayRecording(rec.filePath)
                                }
                            ) {
                                Icon(
                                    if (isThisPlaying) Icons.Rounded.Stop else Icons.Rounded.PlayArrow,
                                    contentDescription = if (isThisPlaying) "إيقاف" else "تشغيل",
                                    tint = SkyBluePrimary,
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(rec.label, style = MaterialTheme.typography.titleSmall)
                                Text(
                                    "المدة: ${(rec.durationMs / 1000.0).let { String.format(java.util.Locale.US, "%.1f", it) }} ث",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            Spacer(Modifier.width(4.dp))
                            IconButton(onClick = { onDeleteRecording(rec) }) {
                                Icon(Icons.Rounded.Delete, contentDescription = "حذف التسجيل", tint = MaterialTheme.colorScheme.error)
                            }
                        }
                    }
                }
            }
        }
    }
}
