package com.example.ui.screens

import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.curriculum.InteractiveStory
import com.example.data.curriculum.LanguageCurriculum
import com.example.ui.components.FeedbackBanner
import com.example.ui.components.LocalRasterBanner
import com.example.ui.components.NotqniTopBar
import com.example.ui.theme.LavenderContainer
import com.example.ui.theme.LavenderTertiary
import com.example.ui.theme.SkyBluePrimary

@Composable
fun StoriesScreen(
    onBack: () -> Unit,
    onSpeak: (String) -> Unit,
    onPlayFx: (Int) -> Unit,
    onLogStory: (String, Int, Int) -> Unit,
) {
    var activeStory by remember { mutableStateOf<InteractiveStory?>(null) }

    if (activeStory != null) {
        StoryReaderView(
            story = activeStory!!,
            onBack = { activeStory = null },
            onSpeak = onSpeak,
            onPlayFx = onPlayFx,
            onLogStory = onLogStory,
        )
        return
    }

    Scaffold(
        topBar = {
            NotqniTopBar(
                title = "القصص التفاعلية",
                subtitle = "قراءة بصوت عالٍ وأسئلة فهم ممتعة",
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
                Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(22.dp)) {
                    LocalRasterBanner(
                        drawableRes = R.drawable.img_stories_banner_1798100323657,
                        contentDescription = "عالم القصص التفاعلية للأطفال",
                        modifier = Modifier.fillMaxWidth().aspectRatio(16f / 7.5f),
                    )
                }
            }
            items(LanguageCurriculum.stories, key = { it.id }) { story ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { activeStory = story },
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        Text(story.coverEmoji, fontSize = 42.sp)
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(story.title, style = MaterialTheme.typography.titleLarge, color = SkyBluePrimary)
                            Text(story.targetFocus, style = MaterialTheme.typography.bodySmall, color = LavenderTertiary)
                            Text("${story.pages.size} صفحات تفاعلية", style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StoryReaderView(
    story: InteractiveStory,
    onBack: () -> Unit,
    onSpeak: (String) -> Unit,
    onPlayFx: (Int) -> Unit,
    onLogStory: (String, Int, Int) -> Unit,
) {
    androidx.activity.compose.BackHandler(onBack = onBack)

    var pageIdx by remember { mutableIntStateOf(0) }
    var feedback by remember { mutableStateOf("") }
    var isCorrect by remember { mutableStateOf<Boolean?>(null) }
    var score by remember { mutableIntStateOf(0) }
    var wrong by remember { mutableIntStateOf(0) }

    val page = story.pages[pageIdx]

    Scaffold(
        topBar = {
            NotqniTopBar(
                title = story.title,
                subtitle = "صفحة ${pageIdx + 1} من ${story.pages.size}",
                onBack = onBack,
            )
        },
        containerColor = MaterialTheme.colorScheme.background,
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        Text(page.emojiScene, fontSize = 54.sp)
                        Text(page.pageText, style = MaterialTheme.typography.headlineSmall)
                        Button(onClick = { onSpeak(page.pageText) }, modifier = Modifier.height(48.dp)) {
                            Icon(Icons.AutoMirrored.Rounded.VolumeUp, contentDescription = null)
                            Spacer(Modifier.width(6.dp))
                            Text("اقرأ القصة بصوت عالٍ")
                        }
                    }
                }
            }
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = LavenderContainer.copy(alpha = 0.55f)),
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("سؤال الفهم: ${page.question}", style = MaterialTheme.typography.titleMedium, color = LavenderTertiary)
                        page.options.forEachIndexed { idx, opt ->
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(14.dp))
                                    .clickable {
                                        if (idx == page.correctIndex) {
                                            score++
                                            isCorrect = true
                                            feedback = "رائع! إجابة ذكية 🎉"
                                            onPlayFx(R.raw.fx_correct)
                                        } else {
                                            wrong++
                                            isCorrect = false
                                            feedback = "أعد قراءة الصفحة واستمع جيداً!"
                                            onPlayFx(R.raw.fx_try_again)
                                        }
                                    },
                                shape = RoundedCornerShape(14.dp),
                                color = MaterialTheme.colorScheme.surface,
                            ) {
                                Text(opt, modifier = Modifier.padding(12.dp), style = MaterialTheme.typography.bodyLarge)
                            }
                        }
                        FeedbackBanner(isCorrect, feedback)
                    }
                }
            }
            item {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedButton(
                        onClick = {
                            if (pageIdx > 0) {
                                pageIdx--; feedback = ""; isCorrect = null
                            }
                        },
                        enabled = pageIdx > 0,
                        modifier = Modifier.weight(1f).height(50.dp),
                    ) { Text("السابقة") }
                    Button(
                        onClick = {
                            if (pageIdx + 1 < story.pages.size) {
                                pageIdx++; feedback = ""; isCorrect = null
                            } else {
                                onPlayFx(R.raw.fx_celebration)
                                onLogStory(story.title, score, wrong)
                                onBack()
                            }
                        },
                        modifier = Modifier.weight(1f).height(50.dp),
                    ) { Text(if (pageIdx + 1 < story.pages.size) "الصفحة التالية" else "إنهاء القصة") }
                }
            }
        }
    }
}
