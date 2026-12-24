package com.example.ui.screens

import android.content.Intent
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.audio.AudioEngineState
import com.example.audio.TtsAvailability
import com.example.data.curriculum.LanguageCurriculum
import com.example.data.local.AppPreferences
import com.example.data.local.ArabicDialect
import com.example.data.local.AssessmentResult
import com.example.data.local.ChildProfile
import com.example.data.local.PracticeSession
import com.example.reports.PdfReportGenerator
import com.example.ui.components.EducationalDisclaimerCard
import com.example.ui.components.NotqniTopBar
import com.example.ui.components.SectionHeader
import com.example.ui.components.SupervisionBadge
import com.example.ui.theme.LavenderContainer
import com.example.ui.theme.SkyBlueContainer
import com.example.ui.theme.SkyBluePrimary
import com.example.ui.theme.TurquoiseSecondary

@Composable
fun ParentGuideScreen(
    activeChild: ChildProfile?,
    sessions: List<PracticeSession>,
    latestAssessment: AssessmentResult?,
    preferences: AppPreferences,
    audioState: AudioEngineState,
    onBack: () -> Unit,
    onUpdateChildNotes: (ChildProfile) -> Unit,
    onSpeechRateChange: (Float) -> Unit,
    onSelectVoice: (String) -> Unit,
    onDialectChange: (ArabicDialect) -> Unit,
    onSoundFxChange: (Boolean) -> Unit,
    onDarkThemeChange: (Boolean) -> Unit,
    onShowMessage: (String) -> Unit,
) {
    val context = LocalContext.current
    var clinicalNotes by remember(activeChild?.id, activeChild?.clinicalNotes) {
        mutableStateOf(activeChild?.clinicalNotes.orEmpty())
    }

    Scaffold(
        topBar = {
            NotqniTopBar(
                title = "دليل أولياء الأمور والاختصاصي",
                subtitle = "إعدادات الصوت، الملاحظات، وتقارير PDF",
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
            item { SupervisionBadge(modifier = Modifier.fillMaxWidth()) }

            item {
                EducationalDisclaimerCard(
                    text = "هذا القسم يجمع بين المتابعة التعليمية المنزلية والملاحظات المهنية، مع تمييز واضح بين مراقبة التقدم والتشخيص السريري المباشر."
                )
            }

            // PDF Report export card
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = SkyBlueContainer.copy(alpha = 0.72f)),
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("تصدير وطباعة تقرير PDF محلي", style = MaterialTheme.typography.titleMedium, color = SkyBluePrimary)
                        Text(
                            if (activeChild != null) {
                                "يولّد تقريراً عربياً كاملاً لملف «${activeChild.name}» يشمل الجلسات، الأصوات، ونتائج الاستبيان الأولي دون إنترنت."
                            } else {
                                "أنشئ ملف طفل أولاً لتتمكن من تصدير تقرير المتابعة بصيغة PDF."
                            },
                            style = MaterialTheme.typography.bodySmall,
                        )
                        Button(
                            onClick = {
                                val child = activeChild
                                if (child == null) {
                                    onShowMessage("يرجى إنشاء ملف طفل أولاً")
                                } else {
                                    val res = PdfReportGenerator.generateChildReportPdf(context, child, sessions, latestAssessment)
                                    res.onSuccess { pdfFile ->
                                        onShowMessage("تم توليد تقرير PDF بنجاح")
                                        runCatching { PdfReportGenerator.sharePdf(context, pdfFile) }
                                    }.onFailure {
                                        onShowMessage("تعذر توليد ملف PDF: ${it.localizedMessage}")
                                    }
                                }
                            },
                            enabled = activeChild != null,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("export_pdf_button"),
                            shape = RoundedCornerShape(14.dp),
                        ) {
                            Icon(Icons.Rounded.PictureAsPdf, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text("إنشاء ومشاركة تقرير PDF")
                        }
                    }
                }
            }

            // Clinical Notes Editor for active child
            if (activeChild != null) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text("ملاحظات ولي الأمر / الاختصاصي (${activeChild.name})", style = MaterialTheme.typography.titleMedium)
                            OutlinedTextField(
                                value = clinicalNotes,
                                onValueChange = { clinicalNotes = it },
                                label = { Text("دوّن ملاحظات الجلسات أو توصيات الطبيب") },
                                minLines = 3,
                                modifier = Modifier.fillMaxWidth(),
                            )
                            Button(
                                onClick = {
                                    onUpdateChildNotes(activeChild.copy(clinicalNotes = clinicalNotes.trim()))
                                },
                                modifier = Modifier.height(48.dp),
                            ) {
                                Icon(Icons.Rounded.Save, contentDescription = null)
                                Spacer(Modifier.width(6.dp))
                                Text("حفظ الملاحظات")
                            }
                        }
                    }
                }
            }

            // Audio Engine & App Settings
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text("إعدادات محرك الصوت العربي والتطبيق", style = MaterialTheme.typography.titleMedium, color = TurquoiseSecondary)
                        Surface(color = LavenderContainer.copy(alpha = 0.6f), shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                            Text(audioState.statusMessage, style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(10.dp))
                        }

                        if (audioState.ttsAvailability != TtsAvailability.ARABIC_READY) {
                            OutlinedButton(
                                onClick = {
                                    runCatching {
                                        context.startActivity(Intent("com.android.settings.TTS_SETTINGS"))
                                    }.onFailure {
                                        onShowMessage("افتح إعدادات الجهاز ← تحويل النص إلى كلام لتثبيت حزمة الصوت العربي.")
                                    }
                                },
                                modifier = Modifier.fillMaxWidth().height(48.dp),
                            ) {
                                Text("فتح إعدادات تثبيت الصوت العربي")
                            }
                        }

                        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("سرعة القراءة", style = MaterialTheme.typography.bodyMedium)
                            Slider(
                                value = preferences.speechRate,
                                onValueChange = onSpeechRateChange,
                                valueRange = 0.55f..1.35f,
                                modifier = Modifier.weight(1f),
                            )
                            Text("${String.format("%.1f", preferences.speechRate)}x", style = MaterialTheme.typography.labelLarge, color = SkyBluePrimary)
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                            Text("اللهجة:", style = MaterialTheme.typography.bodyMedium)
                            ArabicDialect.entries.forEach { d ->
                                FilterChip(
                                    selected = preferences.dialect == d,
                                    onClick = { onDialectChange(d) },
                                    label = { Text(d.label) },
                                )
                            }
                        }

                        if (audioState.availableArabicVoices.isNotEmpty()) {
                            Text("الأصوات العربية المتوفرة على الجهاز:", style = MaterialTheme.typography.labelLarge)
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                audioState.availableArabicVoices.take(4).forEach { vName ->
                                    FilterChip(
                                        selected = audioState.selectedVoiceName == vName,
                                        onClick = { onSelectVoice(vName) },
                                        label = { Text(vName, style = MaterialTheme.typography.labelSmall, maxLines = 1) },
                                    )
                                }
                            }
                        }

                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text("المؤثرات الصوتية التشجيعية", style = MaterialTheme.typography.bodyMedium)
                            Switch(checked = preferences.soundEffectsEnabled, onCheckedChange = onSoundFxChange)
                        }

                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text("الوضع الداكن الهادئ", style = MaterialTheme.typography.bodyMedium)
                            Switch(checked = preferences.darkThemeEnabled, onCheckedChange = onDarkThemeChange)
                        }
                    }
                }
            }

            item { SectionHeader(title = "إرشادات للوالدين", subtitle = "خطوات عملية يومية لدعم تواصل طفلك") }

            items(LanguageCurriculum.parentGuideSections) { (title, body) ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(title, style = MaterialTheme.typography.titleMedium, color = SkyBluePrimary)
                        Text(body, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }

            item { Spacer(Modifier.height(18.dp)) }
        }
    }
}
