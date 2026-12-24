package com.example.ui.components

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.DrawableRes
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import coil.compose.AsyncImage
import com.example.audio.AudioEngineState
import com.example.audio.TtsAvailability
import com.example.ui.theme.LavenderContainer
import com.example.ui.theme.LavenderTertiary
import com.example.ui.theme.MintGreen
import com.example.ui.theme.OnLavenderContainer
import com.example.ui.theme.SkyBlueContainer
import com.example.ui.theme.SkyBluePrimary
import com.example.ui.theme.SoftCoral
import com.example.ui.theme.TurquoiseContainer
import com.example.ui.theme.TurquoiseSecondary
import com.example.ui.theme.WarmAmber

val AvatarColors = listOf(
    SkyBluePrimary,
    TurquoiseSecondary,
    LavenderTertiary,
    SoftCoral,
    MintGreen,
    WarmAmber,
)

@Composable
fun NotqniLogoMark(size: Dp = 44.dp) {
    Box(
        modifier = Modifier
            .size(size)
            .clip(RoundedCornerShape(14.dp))
            .background(
                Brush.linearGradient(
                    listOf(SkyBluePrimary, TurquoiseSecondary)
                )
            ),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.size(size * 0.72f)) {
            val w = this.size.width
            val h = this.size.height
            // Speech bubble base
            drawRoundRect(
                color = Color.White,
                topLeft = Offset(w * 0.08f, h * 0.1f),
                size = Size(w * 0.84f, h * 0.68f),
                cornerRadius = CornerRadius(w * 0.28f, w * 0.28f),
            )
            // Sound wave bars
            val barColor = Color(0xFF0EA5A4)
            val barLavender = Color(0xFF7C5CBF)
            drawLine(barColor, Offset(w * 0.28f, h * 0.36f), Offset(w * 0.28f, h * 0.52f), strokeWidth = w * 0.08f, cap = StrokeCap.Round)
            drawLine(barLavender, Offset(w * 0.44f, h * 0.24f), Offset(w * 0.44f, h * 0.62f), strokeWidth = w * 0.08f, cap = StrokeCap.Round)
            drawLine(barColor, Offset(w * 0.6f, h * 0.3f), Offset(w * 0.6f, h * 0.56f), strokeWidth = w * 0.08f, cap = StrokeCap.Round)
            drawLine(barLavender, Offset(w * 0.74f, h * 0.38f), Offset(w * 0.74f, h * 0.5f), strokeWidth = w * 0.08f, cap = StrokeCap.Round)
            // Smile dot / tail
            drawArc(
                color = Color.White,
                startAngle = 0f,
                sweepAngle = 180f,
                useCenter = false,
                topLeft = Offset(w * 0.2f, h * 0.65f),
                size = Size(w * 0.25f, h * 0.2f),
                style = Stroke(width = w * 0.1f, cap = StrokeCap.Round),
            )
        }
    }
}

@Composable
fun LocalRasterBanner(
    @DrawableRes drawableRes: Int,
    contentDescription: String,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop,
) {
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(drawableRes)
    } else {
        null
    }
    AsyncImage(
        model = drawableRes,
        contentDescription = contentDescription,
        placeholder = previewPainter,
        error = previewPainter,
        modifier = modifier,
        contentScale = contentScale,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotqniTopBar(
    title: String,
    subtitle: String? = null,
    onBack: () -> Unit,
    actions: @Composable () -> Unit = {},
) {
    TopAppBar(
        title = {
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (!subtitle.isNullOrBlank()) {
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        },
        navigationIcon = {
            IconButton(
                onClick = onBack,
                modifier = Modifier.testTag("back_button"),
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = "العودة",
                )
            }
        },
        actions = { actions() },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.background,
            titleContentColor = MaterialTheme.colorScheme.onBackground,
        ),
    )
}

@Composable
fun ChildAvatarCircle(
    name: String,
    colorIndex: Int,
    size: Dp = 44.dp,
) {
    val bg = AvatarColors.getOrElse(colorIndex.coerceAtLeast(0) % AvatarColors.size) { SkyBluePrimary }
    val initial = name.trim().firstOrNull()?.toString() ?: "ط"
    Box(
        modifier = Modifier
            .size(size)
            .clip(CircleShape)
            .background(bg),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = initial,
            color = Color.White,
            style = MaterialTheme.typography.titleMedium.copy(fontSize = (size.value * 0.44f).sp),
            fontWeight = FontWeight.Bold,
        )
    }
}

@Composable
fun TtsStatusBanner(
    audioState: AudioEngineState,
    modifier: Modifier = Modifier,
) {
    AnimatedVisibility(visible = audioState.ttsAvailability != TtsAvailability.ARABIC_READY) {
        Surface(
            color = LavenderContainer,
            shape = RoundedCornerShape(16.dp),
            modifier = modifier.fillMaxWidth(),
        ) {
            Row(
                modifier = Modifier.padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Info,
                    contentDescription = "معلومة الصوت",
                    tint = OnLavenderContainer,
                )
                Text(
                    text = audioState.statusMessage,
                    style = MaterialTheme.typography.bodySmall,
                    color = OnLavenderContainer,
                )
            }
        }
    }
}

@Composable
fun SupervisionBadge(modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        color = SkyBlueContainer.copy(alpha = 0.72f),
        shape = RoundedCornerShape(16.dp),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Icon(
                imageVector = Icons.Rounded.VerifiedUser,
                contentDescription = "إشراف مهني",
                tint = SkyBluePrimary,
                modifier = Modifier.size(18.dp),
            )
            Column {
                Text(
                    text = "إعداد وإشراف الدكتور أحمد أياد أنور",
                    style = MaterialTheme.typography.labelLarge,
                    color = SkyBluePrimary,
                )
                Text(
                    text = "اختصاص طب السمع والتخاطب والاتزان",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
fun EducationalDisclaimerCard(
    text: String = "ملاحظة: هذه الأداة مخصصة للدعم التعليمي ومتابعة التدريب فقط، ولا تُغني عن التقييم أو التشخيص الطبي المباشر.",
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
        shape = RoundedCornerShape(16.dp),
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = Icons.Rounded.Info,
                contentDescription = "ملاحظة مهنية",
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(20.dp),
            )
            Text(
                text = text,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
fun AudioControlPanel(
    targetText: String,
    audioState: AudioEngineState,
    onSpeak: (String) -> Unit,
    onRepeat: () -> Unit,
    onStop: () -> Unit,
    onSpeedChange: (Float) -> Unit,
    onStartRecording: () -> Unit,
    onStopRecording: () -> Unit,
    showSpeedSlider: Boolean = false,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    var permissionDeniedMsg by remember { mutableStateOf(false) }
    val micPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            permissionDeniedMsg = false
            onStartRecording()
        } else {
            permissionDeniedMsg = true
        }
    }

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Button(
                    onClick = { onSpeak(targetText) },
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("audio_play_button"),
                    shape = RoundedCornerShape(14.dp),
                ) {
                    Icon(Icons.AutoMirrored.Rounded.VolumeUp, contentDescription = "استماع", modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("استمع")
                }

                FilledTonalIconButton(
                    onClick = onRepeat,
                    colors = IconButtonDefaults.filledTonalIconButtonColors(containerColor = TurquoiseContainer),
                    modifier = Modifier.testTag("audio_repeat_button"),
                ) {
                    Icon(Icons.Rounded.Replay, contentDescription = "إعادة", tint = TurquoiseSecondary)
                }

                FilledTonalIconButton(
                    onClick = onStop,
                    colors = IconButtonDefaults.filledTonalIconButtonColors(containerColor = LavenderContainer),
                    modifier = Modifier.testTag("audio_stop_button"),
                ) {
                    Icon(Icons.Rounded.Stop, contentDescription = "إيقاف", tint = LavenderTertiary)
                }

                FilledTonalButton(
                    onClick = {
                        if (audioState.isRecording) {
                            onStopRecording()
                        } else {
                            val hasPerm = ContextCompat.checkSelfPermission(
                                context,
                                Manifest.permission.RECORD_AUDIO,
                            ) == PackageManager.PERMISSION_GRANTED
                            if (hasPerm) {
                                permissionDeniedMsg = false
                                onStartRecording()
                            } else {
                                micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                            }
                        }
                    },
                    colors = ButtonDefaults.filledTonalButtonColors(
                        containerColor = if (audioState.isRecording) SoftCoral else TurquoiseContainer,
                        contentColor = if (audioState.isRecording) Color.White else TurquoiseSecondary,
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("record_voice_button"),
                ) {
                    Icon(
                        if (audioState.isRecording) Icons.Rounded.Stop else Icons.Rounded.Mic,
                        contentDescription = if (audioState.isRecording) "إيقاف التسجيل" else "سجّل صوتك",
                        modifier = Modifier.size(20.dp),
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(if (audioState.isRecording) "إيقاف" else "سجّل")
                }
            }

            if (audioState.isRecording) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(SoftCoral.copy(alpha = 0.14f))
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(Icons.Rounded.GraphicEq, contentDescription = null, tint = SoftCoral)
                    Text(
                        "جارٍ تسجيل صوت الطفل محلياً... اضغط «إيقاف» عند الانتهاء.",
                        style = MaterialTheme.typography.bodySmall,
                        color = SoftCoral,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }

            if (permissionDeniedMsg) {
                Text(
                    "يحتاج التسجيل إلى إذن الميكروفون فقط عند بدء التسجيل. لا تُرفع التسجيلات أبداً إلى الإنترنت.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error,
                )
            }

            if (showSpeedSlider) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text("السرعة", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Slider(
                        value = audioState.speechRate,
                        onValueChange = onSpeedChange,
                        valueRange = 0.55f..1.35f,
                        modifier = Modifier.weight(1f),
                    )
                    Text(
                        "${String.format(java.util.Locale.US, "%.1f", audioState.speechRate)}x",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
            }
        }
    }
}

@Composable
fun FeedbackBanner(
    isCorrect: Boolean?,
    message: String,
    modifier: Modifier = Modifier,
) {
    AnimatedVisibility(visible = message.isNotBlank()) {
        val bg = when (isCorrect) {
            true -> MintGreen.copy(alpha = 0.16f)
            false -> WarmAmber.copy(alpha = 0.18f)
            null -> SkyBlueContainer
        }
        val fg = when (isCorrect) {
            true -> Color(0xFF146B4F)
            false -> Color(0xFF8A5400)
            null -> SkyBluePrimary
        }
        Box(
            modifier = modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(bg)
                .border(1.dp, fg.copy(alpha = 0.25f), RoundedCornerShape(16.dp))
                .padding(horizontal = 14.dp, vertical = 10.dp),
        ) {
            Text(
                text = message,
                style = MaterialTheme.typography.titleSmall,
                color = fg,
            )
        }
    }
}

@Composable
fun SectionHeader(
    title: String,
    subtitle: String? = null,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onBackground,
        )
        if (!subtitle.isNullOrBlank()) {
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
