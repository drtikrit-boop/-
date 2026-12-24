package com.example.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import java.time.LocalDate
import java.time.Period
import java.time.format.DateTimeFormatter

@Entity(tableName = "child_profiles")
data class ChildProfile(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val birthDateIso: String, // yyyy-MM-dd
    val gender: String = "", // Optional: ذكر / أنثى / ""
    val mainConcern: String,
    val trainingLevel: String = "مبتدئ", // مبتدئ / متوسط / متقدم
    val clinicalNotes: String = "",
    val avatarColorIndex: Int = 0,
    val createdAt: Long = System.currentTimeMillis(),
) {
    fun calculateAgeLabel(): String {
        return try {
            val dob = LocalDate.parse(birthDateIso, DateTimeFormatter.ISO_LOCAL_DATE)
            val now = LocalDate.now()
            if (dob.isAfter(now)) return "تاريخ غير صالح"
            val period = Period.between(dob, now)
            val years = period.years
            val months = period.months
            when {
                years == 0 && months == 0 -> "أقل من شهر"
                years == 0 -> "$months ${if (months == 1) "شهر" else "أشهر"}"
                months == 0 -> "$years ${yearWord(years)}"
                else -> "$years ${yearWord(years)} و$months ${if (months == 1) "شهر" else "أشهر"}"
            }
        } catch (_: Exception) {
            "غير محدد"
        }
    }

    private fun yearWord(y: Int): String = when (y) {
        1 -> "سنة"
        2 -> "سنتان"
        in 3..10 -> "سنوات"
        else -> "سنة"
    }
}

@Entity(
    tableName = "practice_sessions",
    foreignKeys = [
        ForeignKey(
            entity = ChildProfile::class,
            parentColumns = ["id"],
            childColumns = ["childId"],
            onDelete = ForeignKey.CASCADE,
        )
    ],
    indices = [Index("childId")],
)
data class PracticeSession(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val childId: Long,
    val moduleKey: String,
    val moduleTitle: String,
    val activityTitle: String,
    val soundOrTarget: String = "",
    val wordsPracticed: String = "",
    val correctCount: Int = 0,
    val incorrectCount: Int = 0,
    val durationSeconds: Int = 0,
    val notes: String = "",
    val timestamp: Long = System.currentTimeMillis(),
)

@Entity(
    tableName = "recording_items",
    foreignKeys = [
        ForeignKey(
            entity = ChildProfile::class,
            parentColumns = ["id"],
            childColumns = ["childId"],
            onDelete = ForeignKey.CASCADE,
        )
    ],
    indices = [Index("childId")],
)
data class RecordingItem(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val childId: Long,
    val label: String,
    val targetWord: String,
    val filePath: String,
    val durationMs: Long = 0,
    val createdAt: Long = System.currentTimeMillis(),
)

@Entity(
    tableName = "assessment_results",
    foreignKeys = [
        ForeignKey(
            entity = ChildProfile::class,
            parentColumns = ["id"],
            childColumns = ["childId"],
            onDelete = ForeignKey.CASCADE,
        )
    ],
    indices = [Index("childId")],
)
data class AssessmentResult(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val childId: Long,
    val speechScore: Int,
    val speechTotal: Int,
    val receptiveScore: Int,
    val receptiveTotal: Int,
    val expressiveScore: Int,
    val expressiveTotal: Int,
    val auditoryScore: Int,
    val auditoryTotal: Int,
    val fluencyScore: Int,
    val fluencyTotal: Int,
    val summaryText: String,
    val createdAt: Long = System.currentTimeMillis(),
)
