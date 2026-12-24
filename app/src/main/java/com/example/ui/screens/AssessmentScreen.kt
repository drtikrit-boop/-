package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.curriculum.LanguageCurriculum
import com.example.data.local.AssessmentResult
import com.example.ui.components.EducationalDisclaimerCard
import com.example.ui.components.NotqniTopBar
import com.example.ui.theme.SkyBlueContainer
import com.example.ui.theme.SkyBluePrimary
import com.example.ui.theme.TurquoiseSecondary

@Composable
fun AssessmentScreen(
    latestAssessment: AssessmentResult?,
    onBack: () -> Unit,
    onSaveAssessment: (Int, Int, Int, Int, Int, Int, Int, Int, Int, Int, String) -> Unit,
) {
    val questions = LanguageCurriculum.assessmentQuestions
    // 2 = غالباً (2), 1 = أحياناً (1), 0 = يحتاج دعماً (0)
    val answers = remember { mutableStateMapOf<String, Int>() }
    var submittedSummary by remember { mutableStateOf<String?>(null) }

    Scaffold(
        topBar = {
            NotqniTopBar(
                title = "تقييم المهارات الأولي",
                subtitle = "استبيان متابعة للأهل — غير تشخيصي",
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
                    text = "هذا الاستبيان يساعد الأهل على تنظيم ملاحظاتهم لاختيار أنشطة التدريب المناسبة، ولا يصدر أي تشخيص طبي أو نطقي تلقائي."
                )
            }

            if (latestAssessment != null) {
                item {
                    Surface(
                        color = SkyBlueContainer.copy(alpha = 0.7f),
                        shape = RoundedCornerShape(18.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Text("آخر متابعة محفوظة", style = MaterialTheme.typography.titleSmall, color = SkyBluePrimary)
                            Text(latestAssessment.summaryText, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }

            items(questions, key = { it.id }) { q ->
                val selected = answers[q.id]
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text(q.domainLabel, style = MaterialTheme.typography.labelMedium, color = TurquoiseSecondary)
                        Text(q.question, style = MaterialTheme.typography.bodyLarge)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            listOf(2 to "غالباً", 1 to "أحياناً", 0 to "يحتاج دعماً").forEach { (value, label) ->
                                FilterChip(
                                    selected = selected == value,
                                    onClick = { answers[q.id] = value },
                                    label = { Text(label) },
                                )
                            }
                        }
                    }
                }
            }

            item {
                Button(
                    onClick = {
                        fun sumDomain(d: String) = questions.filter { it.domain == d }.sumOf { answers[it.id] ?: 1 }
                        fun maxDomain(d: String) = questions.count { it.domain == d } * 2
                        val sp = sumDomain("speech")
                        val rc = sumDomain("receptive")
                        val ex = sumDomain("expressive")
                        val au = sumDomain("auditory")
                        val fl = sumDomain("fluency")
                        val summary = "النطق: $sp/${maxDomain("speech")} • الاستيعاب: $rc/${maxDomain("receptive")} • التعبير: $ex/${maxDomain("expressive")} • السمع: $au/${maxDomain("auditory")} • الطلاقة: $fl/${maxDomain("fluency")}. يُنصح بالبدء بالتدريبات اليومية الممتعة، ومراجعة اختصاصي السمع والنطق عند أي قلق مستمر."
                        submittedSummary = summary
                        onSaveAssessment(
                            sp, maxDomain("speech"),
                            rc, maxDomain("receptive"),
                            ex, maxDomain("expressive"),
                            au, maxDomain("auditory"),
                            fl, maxDomain("fluency"),
                            summary,
                        )
                    },
                    enabled = answers.size >= 4,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("save_assessment_button"),
                    shape = RoundedCornerShape(16.dp),
                ) {
                    Text("حفظ ملخص المتابعة (${answers.size}/${questions.size})")
                }
            }

            submittedSummary?.let { text ->
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Text("ملخص الملاحظات التعليمية", style = MaterialTheme.typography.titleMedium, color = SkyBluePrimary)
                            val progress = (answers.values.sum().toFloat() / (questions.size * 2f)).coerceIn(0f, 1f)
                            LinearProgressIndicator(
                                progress = { progress },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(10.dp),
                                strokeCap = StrokeCap.Round,
                            )
                            Text(text, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
            }

            item { Spacer(Modifier.height(18.dp)) }
        }
    }
}
