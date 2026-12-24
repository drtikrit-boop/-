package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.NotqniTopBar
import com.example.ui.theme.LavenderContainer
import com.example.ui.theme.MintGreenContainer
import com.example.ui.theme.SkyBlueContainer
import com.example.ui.theme.SoftCoralContainer
import com.example.ui.theme.TurquoiseContainer
import com.example.ui.theme.WarmAmberContainer

data class GameCatalogItem(val id: Int, val title: String, val desc: String, val emoji: String, val bg: Color)

val AllTenGames = listOf(
    GameCatalogItem(1, "تعرّف على الصورة", "اقرأ أو استمع للكلمة واختر الصورة", "🖼️", SkyBlueContainer),
    GameCatalogItem(2, "طابق الصوت والصورة", "اربط الصوت المسموع بصورته", "🔊", TurquoiseContainer),
    GameCatalogItem(3, "ابحث عن الحرف الصحيح", "اختر الحرف الذي تبدأ به الكلمة", "🔤", LavenderContainer),
    GameCatalogItem(4, "استمع واختر", "تمييز الأصوات السمعية الحقيقية", "👂", MintGreenContainer),
    GameCatalogItem(5, "أكمل الكلمة الناقصة", "أضف الحرف المفقود لإكمال الكلمة", "🧩", WarmAmberContainer),
    GameCatalogItem(6, "سمِّ الصورة", "انطق اسم الصورة وسجّل صوتك", "📸", SoftCoralContainer),
    GameCatalogItem(7, "بطاقات الذاكرة", "طابق الأزواج المتشابهة بتركيز", "🃏", LavenderContainer),
    GameCatalogItem(8, "أصوات الحيوانات", "استمع للصوت واعرف الحيوان", "🐾", MintGreenContainer),
    GameCatalogItem(9, "ردّد الكلمة", "استمع ثم سجّل نطقك بثقة", "🎤", TurquoiseContainer),
    GameCatalogItem(10, "كوّن جملة", "رتّب الكلمات لتكوين جملة مفيدة", "✍️", SkyBlueContainer),
)

@Composable
fun GamesHubScreen(
    onBack: () -> Unit,
    onOpenGame: (Int) -> Unit,
) {
    Scaffold(
        topBar = {
            NotqniTopBar(
                title = "الألعاب التعليمية (10)",
                subtitle = "مستويات صعوبة متعددة • تسجيل نقاط فوري",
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
            val rows = AllTenGames.chunked(2)
            items(rows.size) { r ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    rows[r].forEach { game ->
                        Card(
                            modifier = Modifier
                                .weight(1f)
                                .height(142.dp)
                                .clickable { onOpenGame(game.id) }
                                .testTag("game_card_${game.id}"),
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
                                            .size(46.dp)
                                            .clip(RoundedCornerShape(14.dp))
                                            .background(game.bg),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Text(game.emoji, fontSize = 24.sp)
                                    }
                                    Text("#${game.id}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                Column {
                                    Text(game.title, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text(game.desc, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 2)
                                }
                            }
                        }
                    }
                    if (rows[r].size == 1) Spacer(Modifier.weight(1f))
                }
            }
        }
    }
}
