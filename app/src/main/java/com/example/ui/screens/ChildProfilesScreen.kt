package com.example.ui.screens

import android.app.DatePickerDialog
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ChildCare
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.ChildProfile
import com.example.ui.components.AvatarColors
import com.example.ui.components.ChildAvatarCircle
import com.example.ui.components.NotqniTopBar
import com.example.ui.theme.MintGreen
import com.example.ui.theme.MintGreenContainer
import com.example.ui.theme.SkyBluePrimary
import com.example.ui.theme.TurquoiseContainer
import com.example.ui.theme.TurquoiseSecondary
import java.time.LocalDate
import java.util.Locale

@Composable
fun ChildProfilesScreen(
    profiles: List<ChildProfile>,
    activeChild: ChildProfile?,
    onBack: () -> Unit,
    onSelect: (Long) -> Unit,
    onAdd: (String, String, String, String, String, String, Int) -> Unit,
    onUpdate: (ChildProfile) -> Unit,
    onDelete: (ChildProfile) -> Unit,
) {
    var showEditor by remember { mutableStateOf(false) }
    var editingProfile by remember { mutableStateOf<ChildProfile?>(null) }
    var profileToDelete by remember { mutableStateOf<ChildProfile?>(null) }

    Scaffold(
        topBar = {
            NotqniTopBar(
                title = "ملفات الأطفال",
                subtitle = "حفظ محلي آمن دون تسجيل حساب",
                onBack = onBack,
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    editingProfile = null
                    showEditor = true
                },
                containerColor = SkyBluePrimary,
                contentColor = Color.White,
                modifier = Modifier.testTag("add_child_fab"),
            ) {
                Icon(Icons.Rounded.Add, contentDescription = "إضافة ملف طفل")
            }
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
                Surface(
                    color = MintGreenContainer.copy(alpha = 0.7f),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(Icons.Rounded.Lock, contentDescription = null, tint = MintGreen)
                        Text(
                            "تُحفظ جميع بيانات الأطفال والتسجيلات الصوتية محلياً على هذا الجهاز فقط، ولا تُرسل إلى أي خادم خارجي.",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFF146B4F),
                        )
                    }
                }
            }

            if (profiles.isEmpty()) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(24.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(28.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Icon(
                                Icons.Rounded.ChildCare,
                                contentDescription = null,
                                tint = SkyBluePrimary,
                                modifier = Modifier.size(56.dp),
                            )
                            Text("لا يوجد ملف طفل بعد", style = MaterialTheme.typography.titleLarge)
                            Text(
                                "أضف ملف طفلك لمتابعة الجلسات، الأصوات المتدرب عليها، والتقارير المحلية بسهولة.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Spacer(Modifier.height(4.dp))
                            Button(
                                onClick = {
                                    editingProfile = null
                                    showEditor = true
                                },
                                modifier = Modifier.height(48.dp),
                            ) {
                                Icon(Icons.Rounded.Add, contentDescription = null)
                                Spacer(Modifier.width(6.dp))
                                Text("إنشاء أول ملف طفل")
                            }
                        }
                    }
                }
            } else {
                items(profiles, key = { it.id }) { profile ->
                    val isActive = profile.id == activeChild?.id
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(
                                width = if (isActive) 2.dp else 0.dp,
                                color = if (isActive) TurquoiseSecondary else Color.Transparent,
                                shape = RoundedCornerShape(22.dp),
                            )
                            .clickable { onSelect(profile.id) },
                        shape = RoundedCornerShape(22.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.cardElevation(defaultElevation = if (isActive) 3.dp else 1.dp),
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                ChildAvatarCircle(profile.name, profile.avatarColorIndex, size = 54.dp)
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    ) {
                                        Text(profile.name, style = MaterialTheme.typography.titleLarge)
                                        if (isActive) {
                                            Surface(color = TurquoiseContainer, shape = RoundedCornerShape(8.dp)) {
                                                Text(
                                                    "نشط",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = TurquoiseSecondary,
                                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                                )
                                            }
                                        }
                                    }
                                    Text(
                                        "العمر: ${profile.calculateAgeLabel()}${if (profile.gender.isNotBlank()) " • ${profile.gender}" else ""}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                                IconButton(
                                    onClick = {
                                        editingProfile = profile
                                        showEditor = true
                                    },
                                    modifier = Modifier.testTag("edit_child_${profile.id}"),
                                ) {
                                    Icon(Icons.Rounded.Edit, contentDescription = "تعديل", tint = SkyBluePrimary)
                                }
                                IconButton(
                                    onClick = { profileToDelete = profile },
                                    modifier = Modifier.testTag("delete_child_${profile.id}"),
                                ) {
                                    Icon(Icons.Rounded.Delete, contentDescription = "حذف", tint = MaterialTheme.colorScheme.error)
                                }
                            }
                            Text(
                                "المستوى: ${profile.trainingLevel}  |  الهدف: ${profile.mainConcern.ifBlank { "تطوير النطق والتواصل" }}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            if (profile.clinicalNotes.isNotBlank()) {
                                Surface(
                                    color = MaterialTheme.colorScheme.surfaceVariant,
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    Text(
                                        "ملاحظات: ${profile.clinicalNotes}",
                                        style = MaterialTheme.typography.bodySmall,
                                        modifier = Modifier.padding(10.dp),
                                    )
                                }
                            }
                            if (!isActive) {
                                TextButton(onClick = { onSelect(profile.id) }) {
                                    Icon(Icons.Rounded.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("تفعيل هذا الملف للتدريب")
                                }
                            }
                        }
                    }
                }
            }
            item { Spacer(Modifier.height(72.dp)) }
        }
    }

    if (showEditor) {
        ChildProfileEditorDialog(
            existing = editingProfile,
            onDismiss = { showEditor = false },
            onSave = { name, dob, gender, concern, level, notes, colorIdx ->
                val cur = editingProfile
                if (cur == null) {
                    onAdd(name, dob, gender, concern, level, notes, colorIdx)
                } else {
                    onUpdate(
                        cur.copy(
                            name = name,
                            birthDateIso = dob,
                            gender = gender,
                            mainConcern = concern,
                            trainingLevel = level,
                            clinicalNotes = notes,
                            avatarColorIndex = colorIdx,
                        )
                    )
                }
                showEditor = false
            },
        )
    }

    profileToDelete?.let { target ->
        AlertDialog(
            onDismissRequest = { profileToDelete = null },
            title = { Text("حذف ملف «${target.name}»؟") },
            text = { Text("سيتم حذف جميع جلسات التدريب والتسجيلات الصوتية المحلية المرتبطة بهذا الملف نهائياً من الجهاز.") },
            confirmButton = {
                Button(
                    onClick = {
                        onDelete(target)
                        profileToDelete = null
                    },
                ) { Text("حذف نهائي") }
            },
            dismissButton = {
                TextButton(onClick = { profileToDelete = null }) { Text("إلغاء") }
            },
        )
    }
}

@Composable
private fun ChildProfileEditorDialog(
    existing: ChildProfile?,
    onDismiss: () -> Unit,
    onSave: (String, String, String, String, String, String, Int) -> Unit,
) {
    val context = LocalContext.current
    var name by remember { mutableStateOf(existing?.name.orEmpty()) }
    var dob by remember { mutableStateOf(existing?.birthDateIso ?: LocalDate.now().minusYears(4).toString()) }
    var gender by remember { mutableStateOf(existing?.gender.orEmpty()) }
    var concern by remember { mutableStateOf(existing?.mainConcern ?: "مخارج الأصوات والنطق") }
    var level by remember { mutableStateOf(existing?.trainingLevel ?: "مبتدئ") }
    var notes by remember { mutableStateOf(existing?.clinicalNotes.orEmpty()) }
    var colorIndex by remember { mutableIntStateOf(existing?.avatarColorIndex ?: 0) }
    var nameError by remember { mutableStateOf(false) }

    val concerns = listOf("مخارج الأصوات والنطق", "تأخر لغوي", "الطلاقة والتأتأة", "المهارات السمعية", "الوعي الصوتي")
    val levels = listOf("مبتدئ", "متوسط", "متقدم")

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (existing == null) "إضافة ملف طفل جديد" else "تعديل ملف الطفل") },
        text = {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                item {
                    OutlinedTextField(
                        value = name,
                        onValueChange = {
                            name = it
                            nameError = false
                        },
                        label = { Text("اسم الطفل أو لقبه *") },
                        isError = nameError,
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("child_name_input"),
                    )
                }
                item {
                    OutlinedTextField(
                        value = dob,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("تاريخ الميلاد") },
                        trailingIcon = {
                            IconButton(
                                onClick = {
                                    val parsed = runCatching { LocalDate.parse(dob) }.getOrDefault(LocalDate.now().minusYears(4))
                                    val picker = DatePickerDialog(
                                        context,
                                        { _, y, m, d ->
                                            dob = String.format(Locale.US, "%04d-%02d-%02d", y, m + 1, d)
                                        },
                                        parsed.year,
                                        parsed.monthValue - 1,
                                        parsed.dayOfMonth,
                                    )
                                    picker.datePicker.maxDate = System.currentTimeMillis()
                                    picker.show()
                                }
                            ) {
                                Icon(Icons.Rounded.CalendarMonth, contentDescription = "اختيار التاريخ")
                            }
                        },
                        supportingText = {
                            val previewAge = ChildProfile(name = "", birthDateIso = dob, mainConcern = "").calculateAgeLabel()
                            Text("العمر المحسوب تلقائياً: $previewAge")
                        },
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
                item {
                    Text("الجنس (اختياري)", style = MaterialTheme.typography.labelLarge)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("ذكر", "أنثى", "").forEach { opt ->
                            FilterChip(
                                selected = gender == opt,
                                onClick = { gender = opt },
                                label = { Text(opt.ifBlank { "عدم التحديد" }) },
                            )
                        }
                    }
                }
                item {
                    Text("الاهتمام الأساسي بالتواصل", style = MaterialTheme.typography.labelLarge)
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        concerns.chunked(2).forEach { pair ->
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                pair.forEach { c ->
                                    FilterChip(
                                        selected = concern == c,
                                        onClick = { concern = c },
                                        label = { Text(c, style = MaterialTheme.typography.labelSmall) },
                                    )
                                }
                            }
                        }
                    }
                }
                item {
                    Text("مستوى التدريب", style = MaterialTheme.typography.labelLarge)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        levels.forEach { lv ->
                            FilterChip(
                                selected = level == lv,
                                onClick = { level = lv },
                                label = { Text(lv) },
                            )
                        }
                    }
                }
                item {
                    Text("لون الصورة الرمزية", style = MaterialTheme.typography.labelLarge)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        AvatarColors.forEachIndexed { idx, col ->
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(col)
                                    .border(
                                        width = if (colorIndex == idx) 3.dp else 0.dp,
                                        color = if (colorIndex == idx) MaterialTheme.colorScheme.onBackground else Color.Transparent,
                                        shape = CircleShape,
                                    )
                                    .clickable { colorIndex = idx },
                            )
                        }
                    }
                }
                item {
                    OutlinedTextField(
                        value = notes,
                        onValueChange = { notes = it },
                        label = { Text("ملاحظات سريرية أو منزلية (اختياري)") },
                        minLines = 2,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (name.isBlank()) {
                        nameError = true
                    } else {
                        onSave(name, dob, gender, concern, level, notes, colorIndex)
                    }
                },
                modifier = Modifier.testTag("save_child_button"),
            ) {
                Text("حفظ", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("إلغاء") }
        },
    )
}
