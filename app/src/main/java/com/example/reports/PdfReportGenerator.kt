package com.example.reports

import android.content.Context
import android.content.Intent
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.text.Layout
import android.text.StaticLayout
import android.text.TextDirectionHeuristics
import android.text.TextPaint
import androidx.core.content.FileProvider
import androidx.core.content.res.ResourcesCompat
import com.example.R
import com.example.data.local.AssessmentResult
import com.example.data.local.ChildProfile
import com.example.data.local.PracticeSession
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object PdfReportGenerator {
    fun generateChildReportPdf(
        context: Context,
        child: ChildProfile,
        sessions: List<PracticeSession>,
        latestAssessment: AssessmentResult?,
    ): Result<File> = runCatching {
        val dir = File(context.filesDir, "reports")
        if (!dir.exists()) dir.mkdirs()
        val file = File(dir, "NOTQNI_Report_${child.id}_${System.currentTimeMillis()}.pdf")

        val pdf = PdfDocument()
        try {
            val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create() // A4 points
            val page = pdf.startPage(pageInfo)
            val canvas: Canvas = page.canvas

        val margin = 42f
        val contentWidth = (595f - margin * 2).toInt()
        var y = 42f

        // Header banner
        val bannerPaint = Paint().apply {
            color = Color.parseColor("#1B6CA8")
            isAntiAlias = true
        }
        canvas.drawRoundRect(margin, y, 595f - margin, y + 88f, 16f, 16f, bannerPaint)

        val cairoBase = runCatching { ResourcesCompat.getFont(context, R.font.cairo) }.getOrNull() ?: Typeface.DEFAULT
        val headerTextPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 19f
            typeface = Typeface.create(cairoBase, Typeface.BOLD)
            textAlign = Paint.Align.RIGHT
        }
        canvas.drawText("نطقني | NOTQNI — تقرير متابعة التدريب", 595f - margin - 20f, y + 36f, headerTextPaint)

        val subPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#D9EEFF")
            textSize = 12f
            typeface = cairoBase
            textAlign = Paint.Align.RIGHT
        }
        canvas.drawText("رحلتك نحو تواصل أفضل • إعداد وإشراف الدكتور أحمد أياد أنور", 595f - margin - 20f, y + 58f, subPaint)
        canvas.drawText("اختصاص طب السمع والتخاطب والاتزان", 595f - margin - 20f, y + 75f, subPaint)
        y += 110f

        val dateFmt = SimpleDateFormat("yyyy/MM/dd - HH:mm", Locale.US)
        val bodyPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#162B3D")
            textSize = 12.5f
            typeface = cairoBase
        }
        val titlePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#0EA5A4")
            textSize = 14.5f
            typeface = Typeface.create(cairoBase, Typeface.BOLD)
        }

        fun drawRtlBlock(text: String, paint: TextPaint, spacingAfter: Float = 8f) {
            val layout = StaticLayout.Builder.obtain(text, 0, text.length, paint, contentWidth)
                .setAlignment(Layout.Alignment.ALIGN_NORMAL)
                .setTextDirection(TextDirectionHeuristics.RTL)
                .setLineSpacing(2f, 1.15f)
                .build()
            canvas.save()
            canvas.translate(margin, y)
            layout.draw(canvas)
            canvas.restore()
            y += layout.height + spacingAfter
        }

        drawRtlBlock("بيانات ملف الطفل", titlePaint, 4f)
        val infoText = buildString {
            appendLine("الاسم: ${child.name}")
            appendLine("العمر المحسوب: ${child.calculateAgeLabel()}  |  تاريخ الميلاد: ${child.birthDateIso}")
            appendLine("مستوى التدريب: ${child.trainingLevel}  |  تاريخ التقرير: ${dateFmt.format(Date())}")
            appendLine("الاهتمام الأساسي بالتواصل: ${child.mainConcern.ifBlank { "غير محدد" }}")
            if (child.clinicalNotes.isNotBlank()) {
                appendLine("ملاحظات ولي الأمر / الاختصاصي: ${child.clinicalNotes}")
            }
        }
        drawRtlBlock(infoText.trim(), bodyPaint, 14f)

        // Divider
        val linePaint = Paint().apply {
            color = Color.parseColor("#CFE0EC")
            strokeWidth = 1.5f
        }
        canvas.drawLine(margin, y, 595f - margin, y, linePaint)
        y += 14f

        val totalCorrect = sessions.sumOf { it.correctCount }
        val totalIncorrect = sessions.sumOf { it.incorrectCount }
        val totalAttempts = totalCorrect + totalIncorrect
        val accuracyPct = if (totalAttempts > 0) (totalCorrect * 100 / totalAttempts) else 0
        val totalMinutes = sessions.sumOf { it.durationSeconds } / 60
        val practicedSounds = sessions.mapNotNull { it.soundOrTarget.takeIf(String::isNotBlank) }.distinct().joinToString("، ")

        val practicedWords = sessions.mapNotNull { it.wordsPracticed.takeIf(String::isNotBlank) }.distinct().take(12).joinToString("، ")

        val accuracyText = if (totalAttempts > 0) "$accuracyPct%" else "— (جلسات استماع)"

        drawRtlBlock("ملخص التقدم التدريبي", titlePaint, 4f)
        val statsText = buildString {
            appendLine("عدد جلسات التدريب المسجلة: ${sessions.size}")
            appendLine("الإجابات الصحيحة: $totalCorrect  |  المحاولات الأخرى: $totalIncorrect  |  نسبة الدقة: $accuracyText")
            appendLine("إجمالي زمن التدريب التقريبي: $totalMinutes دقيقة")
            appendLine("الأصوات والمهارات المتدرب عليها: ${practicedSounds.ifBlank { "لم تُسجّل بعد" }}")
            appendLine("الكلمات المتدرب عليها: ${practicedWords.ifBlank { "لم تُسجّل بعد" }}")
        }
        drawRtlBlock(statsText.trim(), bodyPaint, 14f)

        if (latestAssessment != null) {
            canvas.drawLine(margin, y, 595f - margin, y, linePaint)
            y += 14f
            drawRtlBlock("آخر استبيان متابعة مهارات أولي (غير تشخيصي)", titlePaint, 4f)
            val assessText = buildString {
                appendLine("النطق والأصوات: ${latestAssessment.speechScore}/${latestAssessment.speechTotal}")
                appendLine("اللغة الاستيعابية: ${latestAssessment.receptiveScore}/${latestAssessment.receptiveTotal}")
                appendLine("اللغة التعبيرية: ${latestAssessment.expressiveScore}/${latestAssessment.expressiveTotal}")
                appendLine("المهارات السمعية: ${latestAssessment.auditoryScore}/${latestAssessment.auditoryTotal}")
                appendLine("الطلاقة والتواصل: ${latestAssessment.fluencyScore}/${latestAssessment.fluencyTotal}")
                appendLine("الملخص: ${latestAssessment.summaryText}")
            }
            drawRtlBlock(assessText.trim(), bodyPaint, 14f)
        }

        if (sessions.isNotEmpty()) {
            canvas.drawLine(margin, y, 595f - margin, y, linePaint)
            y += 14f
            drawRtlBlock("أحدث جلسات التدريب (آخر 8 جلسات)", titlePaint, 4f)
            sessions.take(8).forEach { s ->
                if (y < 720f) {
                    val row = "• ${s.moduleTitle} — ${s.activityTitle} (صحيح: ${s.correctCount} | ${dateFmt.format(Date(s.timestamp))})"
                    drawRtlBlock(row, bodyPaint, 4f)
                }
            }
        }

        // Educational disclaimer box at bottom
        val boxTop = 746f
        val warnPaint = Paint().apply { color = Color.parseColor("#EDE6FF") }
        canvas.drawRoundRect(margin, boxTop, 595f - margin, boxTop + 62f, 12f, 12f, warnPaint)
        val warnTextPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#33205C")
            textSize = 10.5f
            typeface = cairoBase
        }
        val warnText = "إخلاء مسؤولية مهني: هذا التقرير مُولّد محلياً على الجهاز لأغراض المتابعة التعليمية والتدريبية فقط، ولا يُعد تشخيصاً طبياً أو بديلاً عن التقييم السريري المباشر لدى طبيب أو اختصاصي السمع والنطق. جميع بيانات الطفل محفوظة محلياً ولا تُرفع إلى أي خادم."
        val warnLayout = StaticLayout.Builder.obtain(warnText, 0, warnText.length, warnTextPaint, contentWidth - 20)
            .setAlignment(Layout.Alignment.ALIGN_NORMAL)
            .setTextDirection(TextDirectionHeuristics.RTL)
            .setLineSpacing(2f, 1.15f)
            .build()
        canvas.save()
        canvas.translate(margin + 10f, boxTop + 10f)
        warnLayout.draw(canvas)
        canvas.restore()

            pdf.finishPage(page)
            FileOutputStream(file).use { out -> pdf.writeTo(out) }
        } finally {
            runCatching { pdf.close() }
        }
        file
    }

    fun sharePdf(context: Context, pdfFile: File) {
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", pdfFile)
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "application/pdf"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, "تقرير نطقني | NOTQNI")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(intent, "مشاركة أو طباعة تقرير PDF"))
    }
}
