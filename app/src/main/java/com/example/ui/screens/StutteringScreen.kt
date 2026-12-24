package com.example.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.components.NotqniTopBar
import com.example.ui.components.SectionHeader
import com.example.ui.theme.LavenderContainer
import com.example.ui.theme.LavenderTertiary
import com.example.ui.theme.MintGreen
import com.example.ui.theme.MintGreenContainer
import com.example.ui.theme.SkyBlueContainer
import com.example.ui.theme.SkyBluePrimary
import com.example.ui.theme.TurquoiseContainer
import com.example.ui.theme.TurquoiseSecondary
import kotlinx.coroutines.delay

@Composable
fun StutteringScreen(
    onBack: () -> Unit,
    onSpeak: (String) -> Unit,
    onPlayBeat: (Int) -> Unit,
    onLogSession: (String) -> Unit,
) {
    var pacingActive by remember { mutableStateOf(false) }
    var beatCount by remember { mutableIntStateOf(0) }
    var turnOwner by remember { mutableStateOf("دورك أنت يا بطل") }
    var conversationIndex by remember { mutableIntStateOf(0) }

    val scale by animateFloatAsState(
        targetValue = if (pacingActive && beatCount % 2 == 0) 1.18f else 0.92f,
        animationSpec = tween(durationMillis = 650),
        label = "pacing_circle",
    )

    LaunchedEffect(pacingActive) {
        while (pacingActive) {
            beatCount++
            onPlayBeat(R.raw.fx_gentle_beat)
            delay(1300L)
        }
    }

    val conversationStarters = listOf(
        "أخبرني عن لعبتك المفضلة ولماذا تحبها؟",
        "لو زرتَ الحديقة غداً، ماذا تود أن تشاهد؟",
        "ما هي أجمل وجبة تحب أن تشاركها مع العائلة؟",
        "احكِ لنا شيئاً مضحكاً حدث معك هذا الأسبوع.",
    )

    val parentTips = listOf(
        "تقبّل كلام الطفل كما هو: لا تطلب منه أبداً كبت التأتأة أو «الكلام بدون تعثّر».",
        "امنح الطفل وقتاً كاملاً وهادئاً لإنهاء فكرته دون إكمال الجمل عنه أو مقاطعته.",
        "تحدّث أنت بوتيرة مريحة وبطيئة قليلاً مع وقفات طبيعية هادئة، ليكون النموذج مطمئناً.",
        "ثبّت التواصل البصري الدافئ وركّز على محتوى الرسالة لا على طريقة نطقها.",
        "شجّع الطفل على أن صوته قيّم ومسموع دائماً في البيت والمدرسة.",
    )

    Scaffold(
        topBar = {
            NotqniTopBar(
                title = "التأتأة والطلاقة",
                subtitle = "تواصل مريح • بناء الثقة دون ضغط",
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
            // Core philosophy banner
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = LavenderContainer),
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(Icons.Rounded.Favorite, contentDescription = null, tint = LavenderTertiary, modifier = Modifier.size(34.dp))
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text("رسالتنا الأساسية", style = MaterialTheme.typography.titleMedium, color = LavenderTertiary)
                            Text(
                                "أهم ما في الكلام هو الفكرة الجميلة التي تريد مشاركتها. لا نجبر الطفل على كبت التأتأة أبداً، بل نبني بيئة تواصل مريحة ومشجّعة.",
                                style = MaterialTheme.typography.bodySmall,
                            )
                        }
                    }
                }
            }

            // Gentle Pacing Activity with real audio metronome
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Text("نشاط الوتيرة الهادئة المريحة", style = MaterialTheme.typography.titleLarge, color = TurquoiseSecondary)
                        Text(
                            "تدرّب مع طفلك على التحدث بإيقاع لطيف ووقفات مريحة مثل حركة الموجة الهادئة (دون إجبار).",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Box(
                            modifier = Modifier
                                .size(112.dp)
                                .scale(scale)
                                .clip(CircleShape)
                                .background(TurquoiseContainer),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(if (pacingActive) "بهُدوء 🌊" else "ابدأ", style = MaterialTheme.typography.titleMedium, color = TurquoiseSecondary)
                        }
                        Button(
                            onClick = {
                                pacingActive = !pacingActive
                                if (pacingActive) onLogSession("نشاط الوتيرة الهادئة")
                            },
                            modifier = Modifier.height(48.dp),
                        ) {
                            Icon(if (pacingActive) Icons.Rounded.Stop else Icons.Rounded.PlayArrow, contentDescription = null)
                            Spacer(Modifier.width(6.dp))
                            Text(if (pacingActive) "إيقاف الإيقاع" else "تشغيل النغمة الهادئة")
                        }
                    }
                }
            }

            // Turn-Taking Card
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = SkyBlueContainer.copy(alpha = 0.7f)),
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Text("نشاط تبادل الأدوار في الحديث", style = MaterialTheme.typography.titleMedium, color = SkyBluePrimary)
                        Text("نستخدم بطاقة الدور حتى يشعر الطفل بأن الجميع ينصت إليه دون استعجال.", style = MaterialTheme.typography.bodySmall)
                        Surface(
                            color = Color.White,
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text(
                                text = "🎤 $turnOwner",
                                style = MaterialTheme.typography.titleLarge,
                                color = SkyBluePrimary,
                                modifier = Modifier.padding(16.dp),
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = {
                                    turnOwner = "دورك أنت يا بطل — نحن نستمع إليك بكل حب"
                                    onLogSession("تبادل الأدوار")
                                },
                                modifier = Modifier.weight(1f).height(48.dp),
                            ) { Text("دور الطفل") }
                            FilledTonalButton(
                                onClick = { turnOwner = "دور ماما / بابا الآن" },
                                modifier = Modifier.weight(1f).height(48.dp),
                            ) { Text("دور الأهل") }
                        }
                    }
                }
            }

            // Conversation starters & confidence
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = MintGreenContainer.copy(alpha = 0.65f)),
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Text("محادثة ممتعة لبناء الثقة", style = MaterialTheme.typography.titleMedium, color = Color(0xFF146B4F))
                        Text(conversationStarters[conversationIndex], style = MaterialTheme.typography.titleLarge)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = {
                                    onSpeak(conversationStarters[conversationIndex])
                                    onLogSession("محادثة وبناء الثقة")
                                },
                                modifier = Modifier.height(48.dp),
                            ) {
                                Icon(Icons.AutoMirrored.Rounded.VolumeUp, contentDescription = null)
                                Spacer(Modifier.width(6.dp))
                                Text("اقرأ السؤال")
                            }
                            FilledTonalButton(
                                onClick = { conversationIndex = (conversationIndex + 1) % conversationStarters.size },
                                modifier = Modifier.height(48.dp),
                            ) { Text("سؤال آخر") }
                        }
                    }
                }
            }

            item { SectionHeader(title = "إرشادات هامة للوالدين", subtitle = "كيف نجعل التواصل مريحاً وآمنًا كل يوم؟") }

            items(parentTips) { tip ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text("💛", fontSize = 20.sp)
                        Text(tip, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
        }
    }
}
