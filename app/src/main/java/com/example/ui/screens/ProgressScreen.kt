package com.example.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Insights
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.ChildProfile
import com.example.data.local.PracticeSession
import com.example.ui.components.EducationalDisclaimerCard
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
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProgressScreen(
    activeChild: ChildProfile?,
    sessions: List<PracticeSession>,
    onBack: () -> Unit,
) {
    val totalCorrect = sessions.sumOf { it.correctCount }
    val totalIncorrect = sessions.sumOf { it.incorrectCount }
    val totalAttempts = totalCorrect + totalIncorrect
    val accuracyRatio = if (totalAttempts > 0) totalCorrect.toFloat() / totalAttempts else 0f
    val accuracyPct = (accuracyRatio * 100).toInt()
    val totalMinutes = sessions.sumOf { it.durationSeconds } / 60
    val practicedSounds = sessions.mapNotNull { it.soundOrTarget.takeIf(String::isNotBlank) }.distinct()
    val dateFmt = SimpleDateFormat("yyyy/MM/dd HH:mm", Locale.US)

    val moduleCounts = sessions
        .groupBy { it.moduleTitle }
        .mapValues { it.value.size }
        .entries
        .sortedByDescending { it.value }
        .take(6)

    Scaffold(
        topBar = {
            NotqniTopBar(
                title = "متابعة التقدم",
                subtitle = activeChild?.let { "إحصائيات ${it.name} المحلية" } ?: "السجل التدريبي المحلي",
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
                EducationalDisclaimerCard(
                    text = "تعرض هذه الشاشة مؤشرات التفاعل والتدريب المنزلي فقط، ولا تقوم بتشخيص أي اضطراب نطقي أو لغوي تلقائياً."
                )
            }

            if (sessions.isEmpty()) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(24.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(28.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Icon(Icons.Rounded.Insights, contentDescription = null, tint = SkyBluePrimary, modifier = Modifier.size(54.dp))
                            Text("لا توجد جلسات مسجّلة بعد", style = MaterialTheme.typography.titleLarge)
                            Text(
                                "ابدأ أي تدريب صوتي أو لعبة أو قصة وسوف تظهر هنا الرسوم البيانية وسجل التقدم تلقائياً.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            } else {
                // Accuracy Ring Chart + Metrics
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(24.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(18.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(18.dp),
                        ) {
                            Box(modifier = Modifier.size(116.dp), contentAlignment = Alignment.Center) {
                                Canvas(modifier = Modifier.size(112.dp)) {
                                    val stroke = Stroke(width = 14.dp.toPx(), cap = StrokeCap.Round)
                                    drawArc(
                                        color = Color(0xFFE2ECF4),
                                        startAngle = 0f,
                                        sweepAngle = 360f,
                                        useCenter = false,
                                        style = stroke,
                                    )
                                    drawArc(
                                        color = TurquoiseSecondary,
                                        startAngle = -90f,
                                        sweepAngle = 360f * accuracyRatio,
                                        useCenter = false,
                                        style = stroke,
                                    )
                                }
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(
                                        if (totalAttempts > 0) "$accuracyPct%" else "—",
                                        style = MaterialTheme.typography.headlineSmall,
                                        color = SkyBluePrimary,
                                        fontWeight = FontWeight.Bold,
                                    )
                                    Text(if (totalAttempts > 0) "دقة" else "استماع", style = MaterialTheme.typography.labelSmall)
                                }
                            }
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                StatLine("الجلسات المكتملة", "${sessions.size}", SkyBlueContainer, SkyBluePrimary)
                                StatLine("الإجابات الصحيحة", "$totalCorrect", MintGreenContainer, MintGreen)
                                StatLine("الوقت التدريبي", "$totalMinutes دقيقة", LavenderContainer, LavenderTertiary)
                            }
                        }
                    }
                }

                // Module Distribution Bar Chart
                if (moduleCounts.isNotEmpty()) {
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(22.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        ) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Text("توزيع الجلسات حسب القسم", style = MaterialTheme.typography.titleMedium, color = SkyBluePrimary)
                                val maxCount = moduleCounts.maxOf { it.value }.coerceAtLeast(1)
                                moduleCounts.forEach { (title, count) ->
                                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                            Text(title, style = MaterialTheme.typography.bodySmall)
                                            Text("$count", style = MaterialTheme.typography.labelMedium, color = SkyBluePrimary)
                                        }
                                        Canvas(modifier = Modifier.fillMaxWidth().height(10.dp)) {
                                            drawRoundRect(
                                                color = Color(0xFFE7F0F7),
                                                size = size,
                                                cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx()),
                                            )
                                            val w = size.width * (count.toFloat() / maxCount)
                                            drawRoundRect(
                                                color = SkyBluePrimary,
                                                topLeft = Offset.Zero,
                                                size = Size(w, size.height),
                                                cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx()),
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Practiced Sounds Chips
                if (practicedSounds.isNotEmpty()) {
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        ) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text("الأصوات التي تم التدرب عليها (${practicedSounds.size})", style = MaterialTheme.typography.titleMedium, color = TurquoiseSecondary)
                                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    practicedSounds.forEach { s ->
                                        Surface(color = TurquoiseContainer, shape = RoundedCornerShape(10.dp)) {
                                            Text(s, style = MaterialTheme.typography.labelLarge, color = TurquoiseSecondary, modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp))
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                item { SectionHeader(title = "سجل الجلسات الأخيرة", subtitle = "محفوظة محلياً على الجهاز") }

                items(sessions.take(20), key = { it.id }) { s ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text("${s.moduleTitle} • ${s.activityTitle}", style = MaterialTheme.typography.titleSmall)
                                Text(dateFmt.format(Date(s.timestamp)), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            val isPassive = s.correctCount == 0 && s.incorrectCount == 0
                            Surface(
                                color = if (isPassive) SkyBlueContainer else MintGreenContainer,
                                shape = RoundedCornerShape(10.dp),
                            ) {
                                Text(
                                    if (isPassive) "استماع" else "✓ ${s.correctCount}",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (isPassive) SkyBluePrimary else Color(0xFF146B4F),
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                )
                            }
                        }
                    }
                }
            }
            item { Spacer(Modifier.height(16.dp)) }
        }
    }
}

@Composable
private fun StatLine(label: String, value: String, bg: Color, fg: Color) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(bg.copy(alpha = 0.65f))
            .padding(horizontal = 10.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(label, style = MaterialTheme.typography.labelSmall)
        Text(value, style = MaterialTheme.typography.titleSmall, color = fg)
    }
}
