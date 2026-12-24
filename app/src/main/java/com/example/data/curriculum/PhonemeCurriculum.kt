package com.example.data.curriculum

enum class ArticulationGroup(val label: String) {
    ALL("الكل"),
    LIPS("شفوية"),
    TEETH_TONGUE("أسنانية ولثوية"),
    PALATE("غارية وحنكية"),
    PHARYNX_GLOTTIS("حلقية وحنجرية"),
    APPROXIMANT("شبه صامتة / مدية"),
}

data class WordExample(
    val wordMsa: String,
    val wordIraqi: String,
    val emoji: String,
    val positionLabel: String,
)

data class PhonemeInfo(
    val id: String,
    val symbol: String,
    val letterName: String,
    val phonemeSound: String,
    val ipa: String,
    val group: ArticulationGroup,
    val placeOfArticulation: String,
    val mannerOfArticulation: String,
    val voicing: String,
    val articulationTip: String,
    val initial: WordExample,
    val medial: WordExample,
    val final: WordExample,
    val sentenceMsa: String,
    val sentenceIraqi: String,
)

object PhonemeCurriculum {
    val allPhonemes: List<PhonemeInfo> = listOf(
        PhonemeInfo(
            id = "hamza", symbol = "ء", letterName = "همزة", phonemeSound = "أَ / إِ / أُ", ipa = "/ʔ/",
            group = ArticulationGroup.PHARYNX_GLOTTIS,
            placeOfArticulation = "الحنجرة (الأوتار الصوتية)", mannerOfArticulation = "انفجاري (وقفي)", voicing = "مهموس",
            articulationTip = "تُغلق الأوتار الصوتية لحظة قصيرة ثم تُفتح فجأة مع خروج هواء خفيف. الصوت هو وقفة قصيرة قبل الحركة، وليس اسم الحرف «همزة».",
            initial = WordExample("أَسَد", "أسد", "🦁", "أول الكلمة"),
            medial = WordExample("سَألَ", "سِئَل", "❓", "وسط الكلمة"),
            final = WordExample("ماء", "ماي / ماء", "💧", "آخر الكلمة"),
            sentenceMsa = "أَكَلَ الأَسَدُ وَشَرِبَ الماءَ.",
            sentenceIraqi = "أحمد شَرَب الماي البارد."
        ),
        PhonemeInfo(
            id = "ba", symbol = "ب", letterName = "باء", phonemeSound = "بْ / بَ", ipa = "/b/",
            group = ArticulationGroup.LIPS,
            placeOfArticulation = "شفوي (الشفة العليا والسفلى)", mannerOfArticulation = "انفجاري (وقفي)", voicing = "مجهور",
            articulationTip = "نُطبق الشفتين برفق مع اهتزاز بسيط في الحلق ثم نُطلقهما بصوت /بَ/. فرّق بين صوت الحرف «بَ» واسمه «باء».",
            initial = WordExample("بَطَّة", "بطة", "🦆", "أول الكلمة"),
            medial = WordExample("خُبْز", "خبز", "🍞", "وسط الكلمة"),
            final = WordExample("باب", "باب", "🚪", "آخر الكلمة"),
            sentenceMsa = "البَطَّةُ قُرْبَ البابِ وَتَأكُلُ الخُبْزَ.",
            sentenceIraqi = "البطة طلعت من يَم الباب."
        ),
        PhonemeInfo(
            id = "ta", symbol = "ت", letterName = "تاء", phonemeSound = "تْ / تَ", ipa = "/t/",
            group = ArticulationGroup.TEETH_TONGUE,
            placeOfArticulation = "أسناني لثوي (طرف اللسان مع أصول الثنايا العليا)", mannerOfArticulation = "انفجاري (وقفي)", voicing = "مهموس",
            articulationTip = "يلمس طرف اللسان اللثة خلف الأسنان العليا دون اهتزاز في الحلق، ثم يخرج نفس خفيف بصوت /تَ/.",
            initial = WordExample("تُفّاح", "تفاح", "🍎", "أول الكلمة"),
            medial = WordExample("كِتاب", "كتاب", "📖", "وسط الكلمة"),
            final = WordExample("بَيْت", "بيت", "🏠", "آخر الكلمة"),
            sentenceMsa = "أَقْرَأُ الكِتابَ في البَيْتِ وآكُلُ تُفّاحاً.",
            sentenceIraqi = "أكلت تفاحة حلوة بالبيت."
        ),
        PhonemeInfo(
            id = "tha", symbol = "ث", letterName = "ثاء", phonemeSound = "ثْ / ثَ", ipa = "/θ/",
            group = ArticulationGroup.TEETH_TONGUE,
            placeOfArticulation = "بين أسناني (طرف اللسان بين الأسنان)", mannerOfArticulation = "احتكاكي", voicing = "مهموس",
            articulationTip = "نضع طرف اللسان برفق بين الأسنان العليا والسفلى وننفخ هواءً ناعماً بصوت /ثثث/ دون شدّ.",
            initial = WordExample("ثَعْلَب", "ثعلب", "🦊", "أول الكلمة"),
            medial = WordExample("مُثَلَّث", "مثلث", "🔺", "وسط الكلمة"),
            final = WordExample("لَيْث", "ليث", "🦁", "آخر الكلمة"),
            sentenceMsa = "الثَّعْلَبُ واللَّيْثُ رَسَما مُثَلَّثاً.",
            sentenceIraqi = "بالقصة الثعلب شاف مثلث."
        ),
        PhonemeInfo(
            id = "jim", symbol = "ج", letterName = "جيم", phonemeSound = "جْ / جَ", ipa = "/dʒ/",
            group = ArticulationGroup.PALATE,
            placeOfArticulation = "لثوي غاري (مقدم اللسان مع الحنك الصلب)", mannerOfArticulation = "انفجاري احتكاكي (مزجي)", voicing = "مجهور",
            articulationTip = "يرتفع مقدم اللسان نحو وسط الحنك الصلب، يُحبس الهواء لحظة ثم يُطلق مع اهتزاز صوتي /جَ/.",
            initial = WordExample("جَمَل", "جمل / بَعير", "🐪", "أول الكلمة"),
            medial = WordExample("شَجَرَة", "شجرة", "🌳", "وسط الكلمة"),
            final = WordExample("بُرْج", "برج / ثلج", "🧊", "آخر الكلمة"),
            sentenceMsa = "الجَمَلُ يَقِفُ تَحْتَ الشَّجَرَةِ.",
            sentenceIraqi = "الجمل وكف جوه الشجرة."
        ),
        PhonemeInfo(
            id = "ha", symbol = "ح", letterName = "حاء", phonemeSound = "حْ / حَ", ipa = "/ħ/",
            group = ArticulationGroup.PHARYNX_GLOTTIS,
            placeOfArticulation = "حلقي (وسط الحلق)", mannerOfArticulation = "احتكاكي", voicing = "مهموس",
            articulationTip = "يضيق وسط الحلق قليلاً فيمر هواء دافئ صافٍ كما لو كنت تدفئ يديك /ححح/ بدون صوت أو خشن.",
            initial = WordExample("حَصان", "حصان", "🐴", "أول الكلمة"),
            medial = WordExample("بَحْر", "بحر / شط", "🌊", "وسط الكلمة"),
            final = WordExample("تُفّاح", "تفاح", "🍏", "آخر الكلمة"),
            sentenceMsa = "الحِصانُ يَرْكُضُ قُرْبَ البَحْرِ.",
            sentenceIraqi = "الحصان يركض يم البحر."
        ),
        PhonemeInfo(
            id = "kha", symbol = "خ", letterName = "خاء", phonemeSound = "خْ / خَ", ipa = "/x/",
            group = ArticulationGroup.PHARYNX_GLOTTIS,
            placeOfArticulation = "طبقي لهوي (أقصى اللسان مع الحنك الرخو)", mannerOfArticulation = "احتكاكي", voicing = "مهموس",
            articulationTip = "يقترب مؤخر اللسان من سقف الحلق الخلفي مع تمرير هواء يسبب احتكاكاً لطيفاً /خخخ/.",
            initial = WordExample("خَروف", "خروف / طلي", "🐑", "أول الكلمة"),
            medial = WordExample("نَخْلَة", "نخلة", "🌴", "وسط الكلمة"),
            final = WordExample("خَوْخ", "خوخ", "🍑", "آخر الكلمة"),
            sentenceMsa = "الخَروفُ يأكُلُ تَمْراً مِنَ النَّخْلَةِ.",
            sentenceIraqi = "الخروف كعد جوه النخلة."
        ),
        PhonemeInfo(
            id = "dal", symbol = "د", letterName = "دال", phonemeSound = "دْ / دَ", ipa = "/d/",
            group = ArticulationGroup.TEETH_TONGUE,
            placeOfArticulation = "أسناني لثوي", mannerOfArticulation = "انفجاري (وقفي)", voicing = "مجهور",
            articulationTip = "مثل صوت /تَ/ لكن مع اهتزاز واضح في الأوتار الصوتية بالحلق: ضع يدك برفق على الحنجرة لتشعر بالاهتزاز.",
            initial = WordExample("دُبّ", "دب", "🐻", "أول الكلمة"),
            medial = WordExample("وَرْدَة", "وردة", "🌸", "وسط الكلمة"),
            final = WordExample("يَد", "إيد / يد", "✋", "آخر الكلمة"),
            sentenceMsa = "في يَدِ الدُّبِّ وَرْدَةٌ.",
            sentenceIraqi = "الدب شايل وردة بيده."
        ),
        PhonemeInfo(
            id = "dhal", symbol = "ذ", letterName = "ذال", phonemeSound = "ذْ / ذَ", ipa = "/ð/",
            group = ArticulationGroup.TEETH_TONGUE,
            placeOfArticulation = "بين أسناني", mannerOfArticulation = "احتكاكي", voicing = "مجهور",
            articulationTip = "ضع طرف اللسان برفق بين الأسنان العليا والسفلى مع إخراج صوت مهتز ناعم /ذذذ/.",
            initial = WordExample("ذُرَة", "ذرة", "🌽", "أول الكلمة"),
            medial = WordExample("أُذُن", "أذن", "👂", "وسط الكلمة"),
            final = WordExample("تِلْميذ", "تلميذ", "🎒", "آخر الكلمة"),
            sentenceMsa = "التِّلْميذُ يُحِبُّ الذُّرَةَ.",
            sentenceIraqi = "التلميذ يحب الذرة المشوية."
        ),
        PhonemeInfo(
            id = "ra", symbol = "ر", letterName = "راء", phonemeSound = "رْ / رَ", ipa = "/r/",
            group = ArticulationGroup.TEETH_TONGUE,
            placeOfArticulation = "لثوي (طرف اللسان مع اللثة العليا)", mannerOfArticulation = "تكراري (مرفرف)", voicing = "مجهور",
            articulationTip = "يلمس طرف اللسان اللثة العليا لمسة سريعة خفيفة مع اهتزاز مرن /رَ/. تدرب عليه أولاً مع حركات خفيفة دون ضغط.",
            initial = WordExample("ريشَة", "ريشة", "🪶", "أول الكلمة"),
            medial = WordExample("كُرَة", "كرة", "⚽", "وسط الكلمة"),
            final = WordExample("قَمَر", "كمر / قمر", "🌙", "آخر الكلمة"),
            sentenceMsa = "القَمَرُ مِثْلُ الكُرَةِ.",
            sentenceIraqi = "القمر طلع حلو بالسما."
        ),
        PhonemeInfo(
            id = "zay", symbol = "ز", letterName = "زاي", phonemeSound = "زْ / زَ", ipa = "/z/",
            group = ArticulationGroup.TEETH_TONGUE,
            placeOfArticulation = "أسناني لثوي (صفيري)", mannerOfArticulation = "احتكاكي", voicing = "مجهور",
            articulationTip = "الأسنان متقاربة وطرف اللسان خلف الأسنان السفلى مع صوت يشبه طنين النحلة /ززز/.",
            initial = WordExample("زَرافَة", "زرافة", "🦒", "أول الكلمة"),
            medial = WordExample("جَزَر", "جزر", "🥕", "وسط الكلمة"),
            final = WordExample("مَوْز", "موز", "🍌", "آخر الكلمة"),
            sentenceMsa = "الزَّرافَةُ تأكُلُ الجَزَرَ والمَوْزَ.",
            sentenceIraqi = "الزرافة تاكل جزر وموز."
        ),
        PhonemeInfo(
            id = "sin", symbol = "س", letterName = "سين", phonemeSound = "سْ / سَ", ipa = "/s/",
            group = ArticulationGroup.TEETH_TONGUE,
            placeOfArticulation = "أسناني لثوي (صفيري)", mannerOfArticulation = "احتكاكي", voicing = "مهموس",
            articulationTip = "نقرّب الأسنان برفق ونمرر تيار هواء صافياً من وسط اللسان بصوت /سسس/ مع ابتسامة لطيفة.",
            initial = WordExample("سَمَكَة", "سمجة / سمكة", "🐟", "أول الكلمة"),
            medial = WordExample("عَسَل", "عسل", "🍯", "وسط الكلمة"),
            final = WordExample("شَمْس", "شمس", "☀️", "آخر الكلمة"),
            sentenceMsa = "السَّمَكَةُ تَسْبَحُ تَحْتَ الشَّمْسِ.",
            sentenceIraqi = "السمجة تسبح تحت الشمس."
        ),
        PhonemeInfo(
            id = "shin", symbol = "ش", letterName = "شين", phonemeSound = "شْ / شَ", ipa = "/ʃ/",
            group = ArticulationGroup.PALATE,
            placeOfArticulation = "لثوي غاري", mannerOfArticulation = "احتكاكي (تفشي)", voicing = "مهموس",
            articulationTip = "نقرّب الشفتين قليلاً للأمام وننشر الهواء من وسط اللسان بصوت ناعم /ششش/ كما نهدئ طفلاً صغيراً.",
            initial = WordExample("شَمْس", "شمس", "☀️", "أول الكلمة"),
            medial = WordExample("مِشْمِش", "مشمش", "🍑", "وسط الكلمة"),
            final = WordExample("عُشّ", "عش العصفور", "🪺", "آخر الكلمة"),
            sentenceMsa = "العُصْفورُ في العُشِّ تَحْتَ الشَّمْسِ.",
            sentenceIraqi = "العصفور كاعد بعشه الصبح."
        ),
        PhonemeInfo(
            id = "sad", symbol = "ص", letterName = "صاد", phonemeSound = "صْ / صَ", ipa = "/sˤ/",
            group = ArticulationGroup.TEETH_TONGUE,
            placeOfArticulation = "أسناني لثوي مفخّم", mannerOfArticulation = "احتكاكي", voicing = "مهموس",
            articulationTip = "مثل صوت /سَ/ لكن مع رفع مؤخر اللسان للخلف لتخرج النبرة عميقة ومفخّمة /صَ/.",
            initial = WordExample("صاروخ", "صاروخ", "🚀", "أول الكلمة"),
            medial = WordExample("عُصْفور", "عصفور", "🐦", "وسط الكلمة"),
            final = WordExample("مِقَصّ", "مقص", "✂️", "آخر الكلمة"),
            sentenceMsa = "الصّاروخُ يَطيرُ مِثْلَ العُصْفورِ.",
            sentenceIraqi = "العصفور طار بعيد يم القفص."
        ),
        PhonemeInfo(
            id = "dad", symbol = "ض", letterName = "ضاد", phonemeSound = "ضْ / ضَ", ipa = "/dˤ/",
            group = ArticulationGroup.TEETH_TONGUE,
            placeOfArticulation = "أسناني لثوي مفخّم", mannerOfArticulation = "انفجاري (وقفي)", voicing = "مجهور",
            articulationTip = "صوت /دَ/ مفخّم: يضغط طرف اللسان مع جانبَي اللسان على الأضراس العليا بخفة، مع اهتزاز في الحلق.",
            initial = WordExample("ضِفْدَع", "ضفدع", "🐸", "أول الكلمة"),
            medial = WordExample("أَخْضَر", "أخضر", "🟢", "وسط الكلمة"),
            final = WordExample("بَيْض", "بيض", "🥚", "آخر الكلمة"),
            sentenceMsa = "الضِّفْدَعُ الأَخْضَرُ يَقْفِزُ.",
            sentenceIraqi = "الضفدع الأخضر كمز بالمي."
        ),
        PhonemeInfo(
            id = "tta", symbol = "ط", letterName = "طاء", phonemeSound = "طْ / طَ", ipa = "/tˤ/",
            group = ArticulationGroup.TEETH_TONGUE,
            placeOfArticulation = "أسناني لثوي مفخّم", mannerOfArticulation = "انفجاري (وقفي)", voicing = "مهموس",
            articulationTip = "مثل صوت /تَ/ لكن مع ارتفاع مؤخر اللسان وتفخيم واضح في تجويف الفم /طَ/.",
            initial = WordExample("طائِرَة", "طيارة", "✈️", "أول الكلمة"),
            medial = WordExample("بَطَّة", "بطة", "🦆", "وسط الكلمة"),
            final = WordExample("خَيْط", "خيط", "🧵", "آخر الكلمة"),
            sentenceMsa = "الطّائِرَةُ في السَّماءِ فَوْقَ البَطَّةِ.",
            sentenceIraqi = "الطيارة طارت فوك البطات."
        ),
        PhonemeInfo(
            id = "dha", symbol = "ظ", letterName = "ظاء", phonemeSound = "ظْ / ظَ", ipa = "/ðˤ/",
            group = ArticulationGroup.TEETH_TONGUE,
            placeOfArticulation = "بين أسناني مفخّم", mannerOfArticulation = "احتكاكي", voicing = "مجهور",
            articulationTip = "مثل صوت /ذَ/ (طرف اللسان بين الأسنان) مع تفخيم مؤخر اللسان لصوت عميق /ظَ/.",
            initial = WordExample("ظَرْف", "ظرف", "✉️", "أول الكلمة"),
            medial = WordExample("نَظّارَة", "مناظر / نظارة", "👓", "وسط الكلمة"),
            final = WordExample("حِفاظ", "حفظ", "📚", "آخر الكلمة"),
            sentenceMsa = "النَّظّارَةُ بِجانِبِ الظَّرْفِ.",
            sentenceIraqi = "النظارة محطوطة يم الظرف."
        ),
        PhonemeInfo(
            id = "ayn", symbol = "ع", letterName = "عين", phonemeSound = "عْ / عَ", ipa = "/ʕ/",
            group = ArticulationGroup.PHARYNX_GLOTTIS,
            placeOfArticulation = "حلقي (وسط الحلق)", mannerOfArticulation = "احتكاكي", voicing = "مجهور",
            articulationTip = "مثل موضع /حَ/ في وسط الحلق لكن مع اهتزاز صوتي دافئ من الأوتار الصوتية /عَ/.",
            initial = WordExample("عِنَب", "عنب", "🍇", "أول الكلمة"),
            medial = WordExample("مِلْعَقَة", "ملعقة", "🥄", "وسط الكلمة"),
            final = WordExample("شَمْع", "شمع", "🕯️", "آخر الكلمة"),
            sentenceMsa = "العِنَبُ في الصَّحْنِ مَعَ المِلْعَقَةِ.",
            sentenceIraqi = "أكلت عنب حلو بالعصر."
        ),
        PhonemeInfo(
            id = "ghayn", symbol = "غ", letterName = "غين", phonemeSound = "غْ / غَ", ipa = "/ʁ/",
            group = ArticulationGroup.PHARYNX_GLOTTIS,
            placeOfArticulation = "طبقي لهوي", mannerOfArticulation = "احتكاكي", voicing = "مجهور",
            articulationTip = "مثل موضع /خَ/ لكن بصوت مجهور لطيف كصوت غرغرة الماء الخفيفة /غغغ/.",
            initial = WordExample("غَزال", "غزال", "🦌", "أول الكلمة"),
            medial = WordExample("مِغْسَلَة", "مغسلة", "🚰", "وسط الكلمة"),
            final = WordExample("صَمْغ", "صمغ", "🧴", "آخر الكلمة"),
            sentenceMsa = "الغَزالُ يَرْكُضُ في الغابَةِ.",
            sentenceIraqi = "الغزال يركض بالغابة بسرعة."
        ),
        PhonemeInfo(
            id = "fa", symbol = "ف", letterName = "فاء", phonemeSound = "فْ / فَ", ipa = "/f/",
            group = ArticulationGroup.LIPS,
            placeOfArticulation = "شفوي أسناني (الأسنان العليا مع الشفة السفلى)", mannerOfArticulation = "احتكاكي", voicing = "مهموس",
            articulationTip = "تلامس الأسنان العليا الشفة السفلى برقة مع نفخ هواء متواصل ناعم /ففف/.",
            initial = WordExample("فيل", "فيل", "🐘", "أول الكلمة"),
            medial = WordExample("تُفّاحَة", "تفاحة", "🍎", "وسط الكلمة"),
            final = WordExample("خَروف", "خروف", "🐑", "آخر الكلمة"),
            sentenceMsa = "الفيلُ يُحِبُّ التُّفّاحَةَ.",
            sentenceIraqi = "الفيل أكل تفاحة كبيرة."
        ),
        PhonemeInfo(
            id = "qaf", symbol = "ق", letterName = "قاف", phonemeSound = "قْ / قَ", ipa = "/q/",
            group = ArticulationGroup.PALATE,
            placeOfArticulation = "لهوي (أقصى اللسان مع اللهاة)", mannerOfArticulation = "انفجاري (وقفي)", voicing = "مهموس",
            articulationTip = "يرتفع أقصى اللسان إلى الخلف عند اللهاة، ويُطلق الهواء بنبرة مفخمة واضحة /قَ/.",
            initial = WordExample("قَلَم", "قلم", "✏️", "أول الكلمة"),
            medial = WordExample("بَقَرَة", "بقرة", "🐄", "وسط الكلمة"),
            final = WordExample("وَرَق", "ورق", "📄", "آخر الكلمة"),
            sentenceMsa = "أَرْسُمُ بالقَلَمِ عَلى الوَرَقِ.",
            sentenceIraqi = "رسمت بقرة بالقلم على الورق."
        ),
        PhonemeInfo(
            id = "kaf", symbol = "ك", letterName = "كاف", phonemeSound = "كْ / كَ", ipa = "/k/",
            group = ArticulationGroup.PALATE,
            placeOfArticulation = "طبقي (مؤخر اللسان مع الحنك الرخو)", mannerOfArticulation = "انفجاري (وقفي)", voicing = "مهموس",
            articulationTip = "يتقدم اللسان قليلاً عن مخرج القاف، نرفع مؤخر اللسان بخفة ونطلق الهواء بصوت /كَ/.",
            initial = WordExample("كوب", "كوب", "🥤", "أول الكلمة"),
            medial = WordExample("سَمَكَة", "سمكة", "🐟", "وسط الكلمة"),
            final = WordExample("ديك", "ديك", "🐓", "آخر الكلمة"),
            sentenceMsa = "شَرِبَ الدّيكُ الماءَ مِنَ الكوبِ.",
            sentenceIraqi = "الكوب يم السمكة بالصورة."
        ),
        PhonemeInfo(
            id = "lam", symbol = "ل", letterName = "لام", phonemeSound = "لْ / لَ", ipa = "/l/",
            group = ArticulationGroup.TEETH_TONGUE,
            placeOfArticulation = "لثوي جانبي", mannerOfArticulation = "جانبي (مجهور)", voicing = "مجهور",
            articulationTip = "يرفع طرف اللسان إلى اللثة خلف الأسنان العليا بينما ينساب الصوت برقة من جانبَي اللسان /للل/.",
            initial = WordExample("لَيْمون", "ليمون", "🍋", "أول الكلمة"),
            medial = WordExample("قَلَم", "قلم", "✏️", "وسط الكلمة"),
            final = WordExample("جَمَل", "جمل", "🐪", "آخر الكلمة"),
            sentenceMsa = "أَكَلَ الجَمَلُ اللَّيْمونَ.",
            sentenceIraqi = "القلم لونه مثل الليمون."
        ),
        PhonemeInfo(
            id = "mim", symbol = "م", letterName = "ميم", phonemeSound = "مْ / مَ", ipa = "/m/",
            group = ArticulationGroup.LIPS,
            placeOfArticulation = "شفوي", mannerOfArticulation = "أنفي (غُنّة)", voicing = "مجهور",
            articulationTip = "نُطبق الشفتين برقة ونُخرج الصوت مع رنين خفيف من الأنف /مممم/.",
            initial = WordExample("مَوْز", "موز", "🍌", "أول الكلمة"),
            medial = WordExample("شَمْس", "شمس", "☀️", "وسط الكلمة"),
            final = WordExample("قَلَم", "قلم", "✏️", "آخر الكلمة"),
            sentenceMsa = "أَكَلْتُ مَوْزَةً تَحْتَ الشَّمْسِ.",
            sentenceIraqi = "ماما جابت موز وقلم حلو."
        ),
        PhonemeInfo(
            id = "nun", symbol = "ن", letterName = "نون", phonemeSound = "نْ / نَ", ipa = "/n/",
            group = ArticulationGroup.TEETH_TONGUE,
            placeOfArticulation = "لثوي", mannerOfArticulation = "أنفي (غُنّة)", voicing = "مجهور",
            articulationTip = "يلمس طرف اللسان اللثة العليا ويخرج الرنين اللطيف من الأنف /ننن/.",
            initial = WordExample("نَحْلَة", "نحلة", "🐝", "أول الكلمة"),
            medial = WordExample("أَرْنَب", "أرنب", "🐰", "وسط الكلمة"),
            final = WordExample("عَيْن", "عين", "👁️", "آخر الكلمة"),
            sentenceMsa = "النَّحْلَةُ تَطيرُ قُرْبَ الأَرْنَبِ.",
            sentenceIraqi = "النحلة شافت الأرنب بالحديقة."
        ),
        PhonemeInfo(
            id = "ha_light", symbol = "هـ", letterName = "هاء", phonemeSound = "هـْ / هَ", ipa = "/h/",
            group = ArticulationGroup.PHARYNX_GLOTTIS,
            placeOfArticulation = "حنجري", mannerOfArticulation = "احتكاكي", voicing = "مهموس",
            articulationTip = "نفتح الفم برفق ونخرج نفساً خفيفاً ومريحاً جداً كما عند الضحكة الهادئة /ها ها/.",
            initial = WordExample("هُدْهُد", "هدهد", "🐦", "أول الكلمة"),
            medial = WordExample("فَهْد", "فهد", "🐆", "وسط الكلمة"),
            final = WordExample("وَجْه", "وجه", "😊", "آخر الكلمة"),
            sentenceMsa = "الهُدْهُدُ طائِرٌ جَميلٌ.",
            sentenceIraqi = "الهدهد يغني ويبتسم وجهه."
        ),
        PhonemeInfo(
            id = "waw", symbol = "و", letterName = "واو", phonemeSound = "وْ / وَ", ipa = "/w/",
            group = ArticulationGroup.APPROXIMANT,
            placeOfArticulation = "شفوي طبقي", mannerOfArticulation = "شبه صامت (انسيابي)", voicing = "مجهور",
            articulationTip = "ندوّر الشفتين برفق للأمام كما لو ننفخ فقاعة صابون، ثم نطلق الصوت بسلاسة /وووَ/.",
            initial = WordExample("وَرْدَة", "وردة", "🌹", "أول الكلمة"),
            medial = WordExample("مَوْز", "موز", "🍌", "وسط الكلمة"),
            final = WordExample("دَلْو", "دلو", "🪣", "آخر الكلمة"),
            sentenceMsa = "الوَرْدَةُ قُرْبَ الدَّلْوِ.",
            sentenceIraqi = "سقيت الوردة بالدلو."
        ),
        PhonemeInfo(
            id = "ya", symbol = "ي", letterName = "ياء", phonemeSound = "يْ / يَ", ipa = "/j/",
            group = ArticulationGroup.APPROXIMANT,
            placeOfArticulation = "غاري (وسط اللسان مع الحنك الصلب)", mannerOfArticulation = "شبه صامت (انسيابي)", voicing = "مجهور",
            articulationTip = "نبتسم بلطف ونرفع وسط اللسان قليلاً نحو سقف الفم مع خروج صوت انسيابي /يييَ/.",
            initial = WordExample("يَد", "يد", "✋", "أول الكلمة"),
            medial = WordExample("بَيْت", "بيت", "🏠", "وسط الكلمة"),
            final = WordExample("كُرْسِيّ", "كرسي", "🪑", "آخر الكلمة"),
            sentenceMsa = "البَيْتُ فيهِ كُرْسِيٌّ جَميلٌ.",
            sentenceIraqi = "الكرسي الحلو بالبيت."
        ),
    )
}
