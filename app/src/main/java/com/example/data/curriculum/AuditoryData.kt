package com.example.data.curriculum

import androidx.annotation.RawRes
import com.example.R

data class SoundCardItem(
    val id: String,
    val title: String,
    val subtitle: String,
    val emoji: String,
    @RawRes val audioRes: Int,
)

data class DiscriminationPair(
    val id: String,
    val title: String,
    val promptText: String,
    val labelA: String,
    val emojiA: String,
    @RawRes val audioA: Int,
    val labelB: String,
    val emojiB: String,
    @RawRes val audioB: Int,
)

data class LocalizationExercise(
    val id: String,
    val label: String,
    val expectedDirection: String, // "left", "center", "right"
    @RawRes val audioRes: Int,
)

data class ComprehensionItem(
    val id: String,
    val storyText: String,
    val question: String,
    val options: List<String>,
    val correctIndex: Int,
    @RawRes val cueAudio: Int,
)

object AuditoryData {
    val animalSounds: List<SoundCardItem> = listOf(
        SoundCardItem("cat", "قطة", "مواء ناعم", "🐱", R.raw.sound_cat),
        SoundCardItem("dog", "كلب", "نباح متقطع", "🐶", R.raw.sound_dog),
        SoundCardItem("bird", "عصفور", "زقزقة لطيفة", "🐦", R.raw.sound_bird),
        SoundCardItem("sheep", "خروف", "ثغاء متموج", "🐑", R.raw.sound_sheep),
        SoundCardItem("cow", "بقرة", "خوار عميق", "🐄", R.raw.sound_cow),
        SoundCardItem("duck", "بطة", "بطبطة متتالية", "🦆", R.raw.sound_duck),
        SoundCardItem("frog", "ضفدع", "نقيق إيقاعي", "🐸", R.raw.sound_frog),
        SoundCardItem("lion", "أسد", "زئير منخفض", "🦁", R.raw.sound_lion),
        SoundCardItem("bee", "نحلة", "طنين هادئ", "🐝", R.raw.sound_bee),
    )

    val environmentalSounds: List<SoundCardItem> = listOf(
        SoundCardItem("bell", "جرس", "رنين صافٍ", "🔔", R.raw.sound_bell),
        SoundCardItem("rain", "مطر", "صوت قطرات ناعم", "🌧️", R.raw.sound_rain),
        SoundCardItem("drum", "طبل", "إيقاع منتظم", "🥁", R.raw.sound_drum),
        SoundCardItem("clap", "تصفيق", "ثلاث صفقات", "👏", R.raw.sound_clap),
        SoundCardItem("car", "سيارة", "بوق لطيف", "🚗", R.raw.sound_car_horn),
        SoundCardItem("clock", "ساعة", "تِك - تاك", "⏰", R.raw.sound_clock),
        SoundCardItem("whistle", "صافرة", "نغمة متصاعدة", "🎶", R.raw.sound_whistle),
    )

    val discriminationPairs: List<DiscriminationPair> = listOf(
        DiscriminationPair(
            id = "pitch",
            title = "طبقة الصوت: عالٍ أم منخفض؟",
            promptText = "استمع إلى الصوت ثم اختر إن كان عالياً (رفيعاً) أم منخفضاً (غليظاً).",
            labelA = "عالٍ (رفيع)", emojiA = "⬆️", audioA = R.raw.tone_high,
            labelB = "منخفض (غليظ)", emojiB = "⬇️", audioB = R.raw.tone_low,
        ),
        DiscriminationPair(
            id = "loudness",
            title = "شدة الصوت: هادئ أم قوي؟",
            promptText = "استمع وانتبه لشدة الصوت، هل هو ناعم وهادئ أم قوي وواضح؟",
            labelA = "هادئ / ناعم", emojiA = "🤫", audioA = R.raw.tone_soft,
            labelB = "قوي / مرتفع", emojiB = "📢", audioB = R.raw.tone_loud,
        ),
        DiscriminationPair(
            id = "duration",
            title = "مدة الصوت: قصير أم طويل؟",
            promptText = "هل استمرت النغمة لوقت قصير أم لوقت طويل؟",
            labelA = "قصير", emojiA = "⚡", audioA = R.raw.tone_short,
            labelB = "طويل", emojiB = "〰️", audioB = R.raw.tone_long,
        ),
        DiscriminationPair(
            id = "tempo",
            title = "سرعة الإيقاع: سريع أم بطيء؟",
            promptText = "استمع للنبضات، هل تسير بسرعة أم ببطء؟",
            labelA = "سريع", emojiA = "🐇", audioA = R.raw.tone_fast,
            labelB = "بطيء", emojiB = "🐢", audioB = R.raw.tone_slow,
        ),
    )

    val localizationItems: List<LocalizationExercise> = listOf(
        LocalizationExercise("l1", "جرس من الجهة اليسرى", "left", R.raw.loc_left),
        LocalizationExercise("c1", "جرس من المنتصف", "center", R.raw.loc_center),
        LocalizationExercise("r1", "جرس من الجهة اليمنى", "right", R.raw.loc_right),
    )

    val comprehensionItems: List<ComprehensionItem> = listOf(
        ComprehensionItem(
            id = "comp1",
            storyText = "في الصباح سمع سامي صوت الديك، ثم نزل المطر ففتح مظلته الزرقاء.",
            question = "ماذا فتح سامي عندما نزل المطر؟",
            options = listOf("مظلته الزرقاء", "حقيبته الحمراء", "نافذة الغرفة"),
            correctIndex = 0,
            cueAudio = R.raw.sound_rain,
        ),
        ComprehensionItem(
            id = "comp2",
            storyText = "سمعت ليلى جرس الباب فرأت جدتها تحمل سلة فيها تفاح وموز.",
            question = "ماذا كان يوجد في سلة الجدة؟",
            options = listOf("كتب وأقلام", "تفاح وموز", "ألعاب ودمى"),
            correctIndex = 1,
            cueAudio = R.raw.sound_bell,
        ),
        ComprehensionItem(
            id = "comp3",
            storyText = "كان الأرنب يسمع زقزقة العصفور فوق الشجرة الكبيرة، فلوّح له بيده.",
            question = "أين كان العصفور يغرد؟",
            options = listOf("داخل الماء", "فوق الشجرة", "تحت السرير"),
            correctIndex = 1,
            cueAudio = R.raw.sound_bird,
        ),
    )
}
