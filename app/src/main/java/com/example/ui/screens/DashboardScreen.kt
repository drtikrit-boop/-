package com.example.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.ChildCare
import androidx.compose.material.icons.rounded.FactCheck
import androidx.compose.material.icons.rounded.FamilyRestroom
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Hearing
import androidx.compose.material.icons.rounded.Insights
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Spa
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.audio.AudioEngineState
import com.example.data.local.ChildProfile
import com.example.data.local.PracticeSession
import com.example.ui.components.ChildAvatarCircle
import com.example.ui.components.LocalRasterBanner
import com.example.ui.components.NotqniLogoMark
import com.example.ui.components.SupervisionBadge
import com.example.ui.components.TtsStatusBanner
import com.example.ui.navigation.NotqniRoutes
import com.example.ui.theme.LavenderContainer
import com.example.ui.theme.LavenderTertiary
import com.example.ui.theme.MintGreen
import com.example.ui.theme.MintGreenContainer
import com.example.ui.theme.SkyBlueContainer
import com.example.ui.theme.SkyBluePrimary
import com.example.ui.theme.SoftCoral
import com.example.ui.theme.SoftCoralContainer
import com.example.ui.theme.TurquoiseContainer
import com.example.ui.theme.TurquoiseSecondary
import com.example.ui.theme.WarmAmber
import com.example.ui.theme.WarmAmberContainer

private data class DashboardModule(
    val number: Int,
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val containerColor: Color,
    val accentColor: Color,
    val route: String,
    val testTag: String,
)

@Composable
fun DashboardScreen(
    activeChild: ChildProfile?,
    sessions: List<PracticeSession>,
    audioState: AudioEngineState,
    onNavigate: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val modules = listOf(
        DashboardModule(1, "ملف الطفل", "إدارة الملفات والعمر", Icons.Rounded.ChildCare, SkyBlueContainer, SkyBluePrimary, NotqniRoutes.PROFILES, "card_profiles"),
        DashboardModule(2, "تقييم المهارات الأولي", "استبيان متابعة غير تشخيصي", Icons.Rounded.FactCheck, LavenderContainer, LavenderTertiary, NotqniRoutes.ASSESSMENT, "card_assessment"),
        DashboardModule(3, "تدريبات النطق", "إحماء وتسجيل صوتي", Icons.Rounded.RecordVoiceOver, TurquoiseContainer, TurquoiseSecondary, NotqniRoutes.SPEECH_TRAINING, "card_speech_training"),
        DashboardModule(4, "تطوير اللغة", "10 مستويات تفاعلية", Icons.Rounded.School, MintGreenContainer, MintGreen, NotqniRoutes.LANGUAGE_DEV, "card_language_dev"),
        DashboardModule(5, "التدريب على الأصوات", "جميع الأصوات العربية (28)", Icons.Rounded.GraphicEq, SkyBlueContainer, SkyBluePrimary, NotqniRoutes.PHONEMES, "card_phonemes"),
        DashboardModule(6, "التأتأة والطلاقة", "تواصل مريح ووتيرة هادئة", Icons.Rounded.Spa, LavenderContainer, LavenderTertiary, NotqniRoutes.STUTTERING, "card_stuttering"),
        DashboardModule(7, "المهارات السمعية", "أصوات حقيقية وتمييز سمعي", Icons.Rounded.Hearing, TurquoiseContainer, TurquoiseSecondary, NotqniRoutes.AUDITORY, "card_auditory"),
        DashboardModule(8, "الوعي الصوتي", "قافية ومقاطع ودمج أصوات", Icons.Rounded.Psychology, WarmAmberContainer, WarmAmber, NotqniRoutes.PHONOLOGICAL, "card_phonological"),
        DashboardModule(9, "الألعاب التعليمية", "10 ألعاب ناطقة وممتعة", Icons.Rounded.SportsEsports, SoftCoralContainer, SoftCoral, NotqniRoutes.GAMES, "card_games"),
        DashboardModule(10, "القصص التفاعلية", "قراءة بصوت عالٍ وأسئلة", Icons.Rounded.AutoStories, LavenderContainer, LavenderTertiary, NotqniRoutes.STORIES, "card_stories"),
        DashboardModule(11, "متابعة التقدم", "رسوم بيانية وسجل محلي", Icons.Rounded.Insights, MintGreenContainer, MintGreen, NotqniRoutes.PROGRESS, "card_progress"),
        DashboardModule(12, "دليل أولياء الأمور", "إرشادات وتقارير PDF", Icons.Rounded.FamilyRestroom, SkyBlueContainer, SkyBluePrimary, NotqniRoutes.PARENT_GUIDE, "card_parent_guide"),
    )

    val totalCorrect = sessions.sumOf { it.correctCount }
    val totalAttempts = totalCorrect + sessions.sumOf { it.incorrectCount }
    val accuracy = if (totalAttempts > 0) (totalCorrect * 100 / totalAttempts) else 0
    val accuracyLabel = if (totalAttempts > 0) "$accuracy%" else "—"
    val practicedSoundsCount = sessions.mapNotNull { it.soundOrTarget.takeIf(String::isNotBlank) }.distinct().size

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        // Brand Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    NotqniLogoMark(size = 48.dp)
                    Column {
                        Text(
                            text = "نطقني | NOTQNI",
                            style = MaterialTheme.typography.headlineMedium,
                            color = SkyBluePrimary,
                        )
                        Text(
                            text = "رحلتك نحو تواصل أفضل",
                            style = MaterialTheme.typography.bodySmall,
                            color = TurquoiseSecondary,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                }
                Surface(
                    color = MintGreenContainer,
                    shape = RoundedCornerShape(14.dp),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Lock,
                            contentDescription = "يعمل دون إنترنت",
                            tint = MintGreen,
                            modifier = Modifier.size(14.dp),
                        )
                        Text(
                            text = "محلي 100%",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFF146B4F),
                        )
                    }
                }
            }
        }

        // Hero Banner Card with generated illustration
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(26.dp)),
                shape = RoundedCornerShape(26.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
            ) {
                Box(modifier = Modifier.fillMaxWidth().aspectRatio(16f / 8.2f)) {
                    LocalRasterBanner(
                        drawableRes = R.drawable.img_hero_dashboard_1798100324204,
                        contentDescription = "رحلة نطقني نحو تواصل أفضل",
                        modifier = Modifier.fillMaxSize(),
                    )
                    // Subtle RTL right-side scrim for crisp Arabic headline readability
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.horizontalGradient(
                                    0f to Color.White.copy(alpha = 0.0f),
                                    0.48f to Color.White.copy(alpha = 0.78f),
                                    1f to Color.White.copy(alpha = 0.94f),
                                )
                            )
                    )
                    Column(
                        modifier = Modifier
                            .align(Alignment.CenterStart)
                            .fillMaxWidth(0.56f)
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Text(
                            text = if (activeChild != null) "أهلاً بك، ${activeChild.name}!" else "مرحباً بك في نطقني",
                            style = MaterialTheme.typography.titleLarge,
                            color = SkyBluePrimary,
                            maxLines = 2,
                        )
                        Text(
                            text = "تدريبات نطق ولغة عربية آمنة وممتعة تعمل دون إنترنت",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onBackground,
                        )
                        Surface(
                            onClick = { onNavigate(NotqniRoutes.PHONEMES) },
                            color = SkyBluePrimary,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .padding(top = 4.dp)
                                .testTag("hero_start_phonemes_button"),
                        ) {
                            Text(
                                text = "ابدأ تدريب الأصوات",
                                style = MaterialTheme.typography.labelMedium,
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            )
                        }
                    }
                }
            }
        }

        // Supervision badge + Active child switcher
        item {
            SupervisionBadge(modifier = Modifier.fillMaxWidth())
        }

        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onNavigate(NotqniRoutes.PROFILES) }
                    .testTag("active_child_card"),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    if (activeChild != null) {
                        ChildAvatarCircle(activeChild.name, activeChild.avatarColorIndex, size = 48.dp)
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "الملف النشط: ${activeChild.name}",
                                style = MaterialTheme.typography.titleMedium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = "${activeChild.calculateAgeLabel()} • مستوى: ${activeChild.trainingLevel}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    } else {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(SkyBlueContainer),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(Icons.Rounded.ChildCare, contentDescription = null, tint = SkyBluePrimary)
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text("أضف ملف الطفل لبدء المتابعة", style = MaterialTheme.typography.titleMedium)
                            Text(
                                "لا حاجة لتسجيل حساب — جميع البيانات محلية",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                    Surface(
                        color = TurquoiseContainer,
                        shape = RoundedCornerShape(12.dp),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Icon(Icons.Rounded.SwapHoriz, contentDescription = "تبديل", tint = TurquoiseSecondary, modifier = Modifier.size(18.dp))
                            Text("تبديل", style = MaterialTheme.typography.labelMedium, color = TurquoiseSecondary)
                        }
                    }
                }
            }
        }

        // Quick Progress Strip
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                QuickStatChip(
                    value = "${sessions.size}",
                    label = "جلسة تدريب",
                    bg = SkyBlueContainer.copy(alpha = 0.65f),
                    fg = SkyBluePrimary,
                    modifier = Modifier.weight(1f),
                )
                QuickStatChip(
                    value = "$practicedSoundsCount / 28",
                    label = "صوت متدرّب",
                    bg = TurquoiseContainer.copy(alpha = 0.7f),
                    fg = TurquoiseSecondary,
                    modifier = Modifier.weight(1f),
                )
                QuickStatChip(
                    value = accuracyLabel,
                    label = "دقة التفاعل",
                    bg = LavenderContainer.copy(alpha = 0.8f),
                    fg = LavenderTertiary,
                    modifier = Modifier.weight(1f),
                )
            }
        }

        // Honest Arabic TTS Availability Banner if missing
        item {
            TtsStatusBanner(audioState = audioState)
        }

        // Section title for all 12 modules
        item {
            Text(
                text = "أقسام نطقني التدريبية (12 قسماً)",
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.padding(top = 4.dp),
            )
        }

        // 2-Column Grid of all 12 modules
        val rows = modules.chunked(2)
        items(rows.size) { rowIdx ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                rows[rowIdx].forEach { module ->
                    ModuleCard(
                        module = module,
                        onClick = { onNavigate(module.route) },
                        modifier = Modifier.weight(1f),
                    )
                }
                if (rows[rowIdx].size == 1) {
                    Spacer(Modifier.weight(1f))
                }
            }
        }

        // Footer disclaimer
        item {
            Text(
                text = "إعداد وإشراف الدكتور أحمد أياد أنور • اختصاص طب السمع والتخاطب والاتزان\nدعم تعليمي وتدريبي محلي • لا يقدّم التطبيق تشخيصاً طبياً تلقائياً.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
            )
        }
    }
}

@Composable
private fun QuickStatChip(
    value: String,
    label: String,
    bg: Color,
    fg: Color,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        color = bg,
        shape = RoundedCornerShape(16.dp),
    ) {
        Column(
            modifier = Modifier.padding(vertical = 10.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(value, style = MaterialTheme.typography.titleLarge, color = fg)
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
        }
    }
}

@Composable
private fun ModuleCard(
    module: DashboardModule,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier
            .height(132.dp)
            .clickable(onClick = onClick)
            .testTag(module.testTag),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(14.dp),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(module.containerColor),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = module.icon,
                        contentDescription = module.title,
                        tint = module.accentColor,
                        modifier = Modifier.size(24.dp),
                    )
                }
                Text(
                    text = "${module.number}",
                    style = MaterialTheme.typography.labelSmall,
                    color = module.accentColor.copy(alpha = 0.7f),
                    fontWeight = FontWeight.Bold,
                )
            }
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = module.title,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = module.subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}
