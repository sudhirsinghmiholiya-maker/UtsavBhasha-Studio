package com.example.ai

import com.example.model.PosterBackdropStyle
import com.example.model.StudioLanguage

internal object FestivalQuickPresets {

    private enum class FestivalMoodType {
        HARVEST_KITE,
        PATRIOTIC,
        COLORS_LOVE,
        DEVOTIONAL,
        LIGHTS_PROSPERITY,
        HARMONY_PEACE
    }

    private data class FestivalSpec(
        val id: String,
        val emoji: String,
        val themeId: String,
        val backdrop: PosterBackdropStyle,
        val moodType: FestivalMoodType,
        val names: Map<StudioLanguage, String>
    )

    private val specs = listOf(
        FestivalSpec(
            id = "makar_sankranti",
            emoji = "🪁",
            themeId = "marigold_saffron",
            backdrop = PosterBackdropStyle.MANDALA_FRAME,
            moodType = FestivalMoodType.HARVEST_KITE,
            names = mapOf(
                StudioLanguage.HINDI to "मकर संक्रांति",
                StudioLanguage.ENGLISH to "Makar Sankranti",
                StudioLanguage.MARATHI to "मकर संक्रांत",
                StudioLanguage.BENGALI to "মকর সংক্রান্তি",
                StudioLanguage.TAMIL to "மகர சங்கராந்தி",
                StudioLanguage.TELUGU to "మకర సంక్రాంతి",
                StudioLanguage.GUJARATI to "મકર સંક્રાંતિ",
                StudioLanguage.KANNADA to "ಮಕರ ಸಂಕ್ರಾಂತಿ",
                StudioLanguage.MALAYALAM to "മകര സംക്രാന്തി",
                StudioLanguage.PUNJABI to "ਮਕਰ ਸੰਕ੍ਰਾਂਤੀ",
                StudioLanguage.ODIA to "ମକର ସଂକ୍ରାନ୍ତି",
                StudioLanguage.ASSAMESE to "মকৰ সংক্ৰান্তি"
            )
        ),
        FestivalSpec(
            id = "republic_day",
            emoji = "🇮🇳",
            themeId = "ivory_temple",
            backdrop = PosterBackdropStyle.MINIMAL_BORDER,
            moodType = FestivalMoodType.PATRIOTIC,
            names = mapOf(
                StudioLanguage.HINDI to "गणतंत्र दिवस",
                StudioLanguage.ENGLISH to "Republic Day",
                StudioLanguage.MARATHI to "प्रजासत्ताक दिन",
                StudioLanguage.BENGALI to "প্রজাতন্ত্র দিবস",
                StudioLanguage.TAMIL to "குடியரசு தினம்",
                StudioLanguage.TELUGU to "గణతంత్ర దినోత్సవం",
                StudioLanguage.GUJARATI to "પ્રજાસત્તાક દિન",
                StudioLanguage.KANNADA to "ಗಣರಾಜ್ಯೋತ್ಸವ",
                StudioLanguage.MALAYALAM to "റിപ്പബ്ലിക് ദിനം",
                StudioLanguage.PUNJABI to "ਗਣਤੰਤਰ ਦਿਵਸ",
                StudioLanguage.ODIA to "ସାଧାରଣତନ୍ତ୍ର ଦିବସ",
                StudioLanguage.ASSAMESE to "গণৰাজ্য দিৱস"
            )
        ),
        FestivalSpec(
            id = "basant_panchami",
            emoji = "🌼",
            themeId = "marigold_saffron",
            backdrop = PosterBackdropStyle.MANDALA_FRAME,
            moodType = FestivalMoodType.DEVOTIONAL,
            names = mapOf(
                StudioLanguage.HINDI to "बसंत पंचमी",
                StudioLanguage.ENGLISH to "Basant Panchami",
                StudioLanguage.MARATHI to "वसंत पंचमी",
                StudioLanguage.BENGALI to "বসন্ত পঞ্চমী",
                StudioLanguage.TAMIL to "வசந்த பஞ்சமி",
                StudioLanguage.TELUGU to "వసంత పంచమి",
                StudioLanguage.GUJARATI to "વસંત પંચમી",
                StudioLanguage.KANNADA to "ವಸಂತ ಪಂಚಮಿ",
                StudioLanguage.MALAYALAM to "വസന്ത പഞ്ചമി",
                StudioLanguage.PUNJABI to "ਬਸੰਤ ਪੰਚਮੀ",
                StudioLanguage.ODIA to "ବସନ୍ତ ପଞ୍ଚମୀ",
                StudioLanguage.ASSAMESE to "বসন্ত পঞ্চমী"
            )
        ),
        FestivalSpec(
            id = "maha_shivratri",
            emoji = "🔱",
            themeId = "midnight_diya",
            backdrop = PosterBackdropStyle.MANDALA_FRAME,
            moodType = FestivalMoodType.DEVOTIONAL,
            names = mapOf(
                StudioLanguage.HINDI to "महाशिवरात्रि",
                StudioLanguage.ENGLISH to "Maha Shivratri",
                StudioLanguage.MARATHI to "महाशिवरात्री",
                StudioLanguage.BENGALI to "মহাশিবরাত্রি",
                StudioLanguage.TAMIL to "மகா சிவராத்திரி",
                StudioLanguage.TELUGU to "మహా శివరాత్రి",
                StudioLanguage.GUJARATI to "મહાશિવરાત્રી",
                StudioLanguage.KANNADA to "ಮಹಾ ಶಿವರಾತ್ರಿ",
                StudioLanguage.MALAYALAM to "മഹാശിവരാത്രി",
                StudioLanguage.PUNJABI to "ਮਹਾਂ ਸ਼ਿਵਰਾਤਰੀ",
                StudioLanguage.ODIA to "ମହାଶିବରାତ୍ରି",
                StudioLanguage.ASSAMESE to "মহাশিৱৰাত্ৰি"
            )
        ),
        FestivalSpec(
            id = "holi",
            emoji = "🎨",
            themeId = "gulal_rose",
            backdrop = PosterBackdropStyle.FESTIVE_BANNER,
            moodType = FestivalMoodType.COLORS_LOVE,
            names = mapOf(
                StudioLanguage.HINDI to "होली",
                StudioLanguage.ENGLISH to "Holi",
                StudioLanguage.MARATHI to "होळी",
                StudioLanguage.BENGALI to "দোল / হোলি",
                StudioLanguage.TAMIL to "ஹோலி",
                StudioLanguage.TELUGU to "హోలీ",
                StudioLanguage.GUJARATI to "હોળી",
                StudioLanguage.KANNADA to "ಹೋಳಿ",
                StudioLanguage.MALAYALAM to "ഹോളി",
                StudioLanguage.PUNJABI to "ਹੋਲੀ",
                StudioLanguage.ODIA to "ହୋଲି",
                StudioLanguage.ASSAMESE to "ফাকুৱা / হোলী"
            )
        ),
        FestivalSpec(
            id = "ugadi_gudi_padwa",
            emoji = "🌿",
            themeId = "kumkum_gold",
            backdrop = PosterBackdropStyle.MANDALA_FRAME,
            moodType = FestivalMoodType.HARVEST_KITE,
            names = mapOf(
                StudioLanguage.HINDI to "गुड़ी पड़वा / उगादि",
                StudioLanguage.ENGLISH to "Ugadi / Gudi Padwa",
                StudioLanguage.MARATHI to "गुढीपाडवा",
                StudioLanguage.BENGALI to "উগাদি / গুড়ি পাড়ওয়া",
                StudioLanguage.TAMIL to "யுகாதி / புத்தாண்டு",
                StudioLanguage.TELUGU to "ఉగాది",
                StudioLanguage.GUJARATI to "ગુડી પડવો / ઉગાદિ",
                StudioLanguage.KANNADA to "ಯುಗಾದಿ",
                StudioLanguage.MALAYALAM to "യുഗാദി",
                StudioLanguage.PUNJABI to "ਉਗਾਦੀ / ਗੁੜੀ ਪੜਵਾ",
                StudioLanguage.ODIA to "ଉଗାଦି / ଗୁଡ଼ି ପଡ଼ୱା",
                StudioLanguage.ASSAMESE to "উগাদি / গুড়ি পড়ৱা"
            )
        ),
        FestivalSpec(
            id = "ram_navami",
            emoji = "🏹",
            themeId = "marigold_saffron",
            backdrop = PosterBackdropStyle.MANDALA_FRAME,
            moodType = FestivalMoodType.DEVOTIONAL,
            names = mapOf(
                StudioLanguage.HINDI to "राम नवमी",
                StudioLanguage.ENGLISH to "Ram Navami",
                StudioLanguage.MARATHI to "रामनवमी",
                StudioLanguage.BENGALI to "রাম নবমী",
                StudioLanguage.TAMIL to "ராம நவமி",
                StudioLanguage.TELUGU to "శ్రీరామ నవమి",
                StudioLanguage.GUJARATI to "રામ નવમી",
                StudioLanguage.KANNADA to "ಶ್ರೀ ರಾಮ ನವಮಿ",
                StudioLanguage.MALAYALAM to "ശ്രീരാമ നവമി",
                StudioLanguage.PUNJABI to "ਰਾਮ ਨੌਮੀ",
                StudioLanguage.ODIA to "ଶ୍ରୀରାମ ନବମୀ",
                StudioLanguage.ASSAMESE to "ৰাম নৱমী"
            )
        ),
        FestivalSpec(
            id = "mahavir_jayanti",
            emoji = "🕊️",
            themeId = "ivory_temple",
            backdrop = PosterBackdropStyle.MINIMAL_BORDER,
            moodType = FestivalMoodType.HARMONY_PEACE,
            names = mapOf(
                StudioLanguage.HINDI to "महावीर जयंती",
                StudioLanguage.ENGLISH to "Mahavir Jayanti",
                StudioLanguage.MARATHI to "महावीर जयंती",
                StudioLanguage.BENGALI to "মহাবীর জয়ন্তী",
                StudioLanguage.TAMIL to "மகாவீரர் ஜெயந்தி",
                StudioLanguage.TELUGU to "మహావీర్ జయంతి",
                StudioLanguage.GUJARATI to "મહાવીર જયંતિ",
                StudioLanguage.KANNADA to "ಮಹಾವೀರ ಜಯಂತಿ",
                StudioLanguage.MALAYALAM to "മഹാവീർ ജയന്തി",
                StudioLanguage.PUNJABI to "ਮਹਾਵੀਰ ਜਯੰਤੀ",
                StudioLanguage.ODIA to "ମହାବୀର ଜୟନ୍ତୀ",
                StudioLanguage.ASSAMESE to "মহাবীৰ জয়ন্তী"
            )
        ),
        FestivalSpec(
            id = "baisakhi",
            emoji = "🌾",
            themeId = "marigold_saffron",
            backdrop = PosterBackdropStyle.FESTIVE_BANNER,
            moodType = FestivalMoodType.HARVEST_KITE,
            names = mapOf(
                StudioLanguage.HINDI to "बैसाखी",
                StudioLanguage.ENGLISH to "Baisakhi",
                StudioLanguage.MARATHI to "बैसाखी",
                StudioLanguage.BENGALI to "বৈশাখী",
                StudioLanguage.TAMIL to "பைசாகி",
                StudioLanguage.TELUGU to "బైసాఖీ",
                StudioLanguage.GUJARATI to "બૈસાખી",
                StudioLanguage.KANNADA to "ಬೈಸಾಖಿ",
                StudioLanguage.MALAYALAM to "ബൈശാഖി",
                StudioLanguage.PUNJABI to "ਵਿਸਾਖੀ",
                StudioLanguage.ODIA to "ବୈଶାଖୀ",
                StudioLanguage.ASSAMESE to "বৈশাখী / বহাগ"
            )
        ),
        FestivalSpec(
            id = "eid_ul_fitr",
            emoji = "🌙",
            themeId = "peacock_teal",
            backdrop = PosterBackdropStyle.MANDALA_FRAME,
            moodType = FestivalMoodType.HARMONY_PEACE,
            names = mapOf(
                StudioLanguage.HINDI to "ईद-उल-फ़ित्र",
                StudioLanguage.ENGLISH to "Eid-ul-Fitr",
                StudioLanguage.MARATHI to "ईद-उल-फित्र",
                StudioLanguage.BENGALI to "ঈদ-উল-ফিতর",
                StudioLanguage.TAMIL to "ஈத்-உல்-பித்ர்",
                StudioLanguage.TELUGU to "ఈద్-ఉల్-ఫితర్",
                StudioLanguage.GUJARATI to "ઈદ-ઉલ-ફિત્ર",
                StudioLanguage.KANNADA to "ಈದ್-ಉಲ್-ಫಿತರ್",
                StudioLanguage.MALAYALAM to "ഈദ്-ഉൽ-ഫിത്ർ",
                StudioLanguage.PUNJABI to "ਈਦ-ਉਲ-ਫ਼ਿਤਰ",
                StudioLanguage.ODIA to "ଇଦ୍-ଉଲ୍-ଫିତର୍",
                StudioLanguage.ASSAMESE to "ঈদ-উল-ফিতৰ"
            )
        ),
        FestivalSpec(
            id = "buddha_purnima",
            emoji = "🪷",
            themeId = "ivory_temple",
            backdrop = PosterBackdropStyle.MANDALA_FRAME,
            moodType = FestivalMoodType.HARMONY_PEACE,
            names = mapOf(
                StudioLanguage.HINDI to "बुद्ध पूर्णिमा",
                StudioLanguage.ENGLISH to "Buddha Purnima",
                StudioLanguage.MARATHI to "बुद्ध पौर्णिमा",
                StudioLanguage.BENGALI to "বুদ্ধ পূর্ণিমা",
                StudioLanguage.TAMIL to "புத்த பூர்ணிமா",
                StudioLanguage.TELUGU to "బుద్ధ పూర్ణిమ",
                StudioLanguage.GUJARATI to "બુદ્ધ પૂર્ણિમા",
                StudioLanguage.KANNADA to "ಬುದ್ಧ ಪೂರ್ಣಿಮಾ",
                StudioLanguage.MALAYALAM to "ബുദ്ധ പൂർണ്ണിമ",
                StudioLanguage.PUNJABI to "ਬੁੱਧ ਪੂਰਨਿਮਾ",
                StudioLanguage.ODIA to "ବୁଦ୍ଧ ପୂର୍ଣ୍ଣିମା",
                StudioLanguage.ASSAMESE to "বুদ্ধ পূৰ্ণিমা"
            )
        ),
        FestivalSpec(
            id = "rath_yatra",
            emoji = "🛕",
            themeId = "kumkum_gold",
            backdrop = PosterBackdropStyle.FESTIVE_BANNER,
            moodType = FestivalMoodType.DEVOTIONAL,
            names = mapOf(
                StudioLanguage.HINDI to "रथ यात्रा",
                StudioLanguage.ENGLISH to "Rath Yatra",
                StudioLanguage.MARATHI to "रथयात्रा",
                StudioLanguage.BENGALI to "রথযাত্রা",
                StudioLanguage.TAMIL to "ரத யாத்திரை",
                StudioLanguage.TELUGU to "రథయాత్ర",
                StudioLanguage.GUJARATI to "રથયાત્રા",
                StudioLanguage.KANNADA to "ರಥಯಾತ್ರೆ",
                StudioLanguage.MALAYALAM to "രഥയാത്ര",
                StudioLanguage.PUNJABI to "ਰੱਥ ਯਾਤਰਾ",
                StudioLanguage.ODIA to "ରଥଯାତ୍ରା",
                StudioLanguage.ASSAMESE to "ৰথ যাত্ৰা"
            )
        ),
        FestivalSpec(
            id = "guru_purnima",
            emoji = "🙏",
            themeId = "ivory_temple",
            backdrop = PosterBackdropStyle.MANDALA_FRAME,
            moodType = FestivalMoodType.DEVOTIONAL,
            names = mapOf(
                StudioLanguage.HINDI to "गुरु पूर्णिमा",
                StudioLanguage.ENGLISH to "Guru Purnima",
                StudioLanguage.MARATHI to "गुरुपौर्णिमा",
                StudioLanguage.BENGALI to "গুরু পূর্ণিমা",
                StudioLanguage.TAMIL to "குரு பூர்ணிமா",
                StudioLanguage.TELUGU to "గురు పూర్ణిమ",
                StudioLanguage.GUJARATI to "ગુરુ પૂર્ણિમા",
                StudioLanguage.KANNADA to "ಗುರು ಪೂರ್ಣಿಮಾ",
                StudioLanguage.MALAYALAM to "ഗുരു പൂർണ്ണിമ",
                StudioLanguage.PUNJABI to "ਗੁਰੂ ਪੂਰਨਿਮਾ",
                StudioLanguage.ODIA to "ଗୁରୁ ପୂର୍ଣ୍ଣିମା",
                StudioLanguage.ASSAMESE to "গুৰু পূৰ্ণিমা"
            )
        ),
        FestivalSpec(
            id = "raksha_bandhan",
            emoji = "🧵",
            themeId = "gulal_rose",
            backdrop = PosterBackdropStyle.MANDALA_FRAME,
            moodType = FestivalMoodType.COLORS_LOVE,
            names = mapOf(
                StudioLanguage.HINDI to "रक्षाबंधन",
                StudioLanguage.ENGLISH to "Raksha Bandhan",
                StudioLanguage.MARATHI to "रक्षाबंधन",
                StudioLanguage.BENGALI to "রাখি বন্ধন",
                StudioLanguage.TAMIL to "ரக்‌ஷா பந்தன்",
                StudioLanguage.TELUGU to "రక్షా బంధన్",
                StudioLanguage.GUJARATI to "રક્ષાબંધન",
                StudioLanguage.KANNADA to "ರಕ್ಷಾ ಬಂಧನ",
                StudioLanguage.MALAYALAM to "രക്ഷാബന്ധൻ",
                StudioLanguage.PUNJABI to "ਰੱਖੜੀ",
                StudioLanguage.ODIA to "ରକ୍ଷା ବନ୍ଧନ",
                StudioLanguage.ASSAMESE to "ৰাখী বন্ধন"
            )
        ),
        FestivalSpec(
            id = "independence_day",
            emoji = "🇮🇳",
            themeId = "peacock_teal",
            backdrop = PosterBackdropStyle.MINIMAL_BORDER,
            moodType = FestivalMoodType.PATRIOTIC,
            names = mapOf(
                StudioLanguage.HINDI to "स्वतंत्रता दिवस",
                StudioLanguage.ENGLISH to "Independence Day",
                StudioLanguage.MARATHI to "स्वातंत्र्य दिन",
                StudioLanguage.BENGALI to "স্বাধীনতা দিবস",
                StudioLanguage.TAMIL to "சுதந்திர தினம்",
                StudioLanguage.TELUGU to "స్వాతంత్ర్య దినోత్సవం",
                StudioLanguage.GUJARATI to "સ્વાતંત્ર્ય દિન",
                StudioLanguage.KANNADA to "ಸ್ವಾತಂತ್ರ್ಯ ದಿನಾಚರಣೆ",
                StudioLanguage.MALAYALAM to "സ്വാതന്ത്ര്യ ദിനം",
                StudioLanguage.PUNJABI to "ਆਜ਼ਾਦੀ ਦਿਵਸ",
                StudioLanguage.ODIA to "ସ୍ୱାଧୀନତା ଦିବସ",
                StudioLanguage.ASSAMESE to "স্বাধীনতা দিৱস"
            )
        ),
        FestivalSpec(
            id = "janmashtami",
            emoji = "🦚",
            themeId = "midnight_diya",
            backdrop = PosterBackdropStyle.MANDALA_FRAME,
            moodType = FestivalMoodType.DEVOTIONAL,
            names = mapOf(
                StudioLanguage.HINDI to "कृष्ण जन्माष्टमी",
                StudioLanguage.ENGLISH to "Janmashtami",
                StudioLanguage.MARATHI to "गोकुळाष्टमी",
                StudioLanguage.BENGALI to "জন্মাষ্টমী",
                StudioLanguage.TAMIL to "கிருஷ்ண ஜெயந்தி",
                StudioLanguage.TELUGU to "శ్రీకృష్ణాష్టమి",
                StudioLanguage.GUJARATI to "જન્માષ્ટમી",
                StudioLanguage.KANNADA to "ಕೃಷ್ಣ ಜನ್ಮಾಷ್ಟಮಿ",
                StudioLanguage.MALAYALAM to "ശ്രീകൃഷ്ണ ജയന്തി",
                StudioLanguage.PUNJABI to "ਜਨਮ ਅਸ਼ਟਮੀ",
                StudioLanguage.ODIA to "ଜନ୍ମାଷ୍ଟମୀ",
                StudioLanguage.ASSAMESE to "জন্মাষ্টমী"
            )
        ),
        FestivalSpec(
            id = "ganesh_chaturthi",
            emoji = "🐘",
            themeId = "kumkum_gold",
            backdrop = PosterBackdropStyle.FESTIVE_BANNER,
            moodType = FestivalMoodType.DEVOTIONAL,
            names = mapOf(
                StudioLanguage.HINDI to "गणेश चतुर्थी",
                StudioLanguage.ENGLISH to "Ganesh Chaturthi",
                StudioLanguage.MARATHI to "गणेश चतुर्थी",
                StudioLanguage.BENGALI to "গণেশ চতুর্থী",
                StudioLanguage.TAMIL to "விநாயகர் சதுர்த்தி",
                StudioLanguage.TELUGU to "వినాయక చవితి",
                StudioLanguage.GUJARATI to "ગણેશ ચતુર્થી",
                StudioLanguage.KANNADA to "ಗಣೇಶ ಚತುರ್ಥಿ",
                StudioLanguage.MALAYALAM to "വിനായക ചതുർത്ഥി",
                StudioLanguage.PUNJABI to "ਗਣੇਸ਼ ਚਤੁਰਥੀ",
                StudioLanguage.ODIA to "ଗଣେଶ ଚତୁର୍ଥୀ",
                StudioLanguage.ASSAMESE to "গণেশ চতুৰ্থୀ"
            )
        ),
        FestivalSpec(
            id = "onam",
            emoji = "🌺",
            themeId = "peacock_teal",
            backdrop = PosterBackdropStyle.MANDALA_FRAME,
            moodType = FestivalMoodType.HARVEST_KITE,
            names = mapOf(
                StudioLanguage.HINDI to "ओणम",
                StudioLanguage.ENGLISH to "Onam",
                StudioLanguage.MARATHI to "ओणम",
                StudioLanguage.BENGALI to "ওনাম",
                StudioLanguage.TAMIL to "ஓணம்",
                StudioLanguage.TELUGU to "ఓనం",
                StudioLanguage.GUJARATI to "ઓણમ",
                StudioLanguage.KANNADA to "ಓಣಂ",
                StudioLanguage.MALAYALAM to "തിരുവോണം",
                StudioLanguage.PUNJABI to "ਓਣਮ",
                StudioLanguage.ODIA to "ଓଣମ୍",
                StudioLanguage.ASSAMESE to "ওনাম"
            )
        ),
        FestivalSpec(
            id = "navratri",
            emoji = "🔱",
            themeId = "kumkum_gold",
            backdrop = PosterBackdropStyle.FESTIVE_BANNER,
            moodType = FestivalMoodType.LIGHTS_PROSPERITY,
            names = mapOf(
                StudioLanguage.HINDI to "नवरात्रि",
                StudioLanguage.ENGLISH to "Navratri",
                StudioLanguage.MARATHI to "नवरात्री",
                StudioLanguage.BENGALI to "নবরাত্রি / দুর্গাপূজা",
                StudioLanguage.TAMIL to "நவராத்திரி",
                StudioLanguage.TELUGU to "నవరాత్రి",
                StudioLanguage.GUJARATI to "નવરાત્રી",
                StudioLanguage.KANNADA to "ನವರಾತ್ರಿ",
                StudioLanguage.MALAYALAM to "നവരാത്രി",
                StudioLanguage.PUNJABI to "ਨਵਰਾਤਰੀ",
                StudioLanguage.ODIA to "ନବରାତ୍ରି",
                StudioLanguage.ASSAMESE to "নৱৰাত্ৰি / দুৰ্গাপূজা"
            )
        ),
        FestivalSpec(
            id = "dussehra",
            emoji = "🏹",
            themeId = "marigold_saffron",
            backdrop = PosterBackdropStyle.FESTIVE_BANNER,
            moodType = FestivalMoodType.LIGHTS_PROSPERITY,
            names = mapOf(
                StudioLanguage.HINDI to "दशहरा",
                StudioLanguage.ENGLISH to "Dussehra",
                StudioLanguage.MARATHI to "दसरा",
                StudioLanguage.BENGALI to "বিজয়া দশমী",
                StudioLanguage.TAMIL to "விஜயதசமி",
                StudioLanguage.TELUGU to "దసరా",
                StudioLanguage.GUJARATI to "દશેરા",
                StudioLanguage.KANNADA to "ದಸರಾ",
                StudioLanguage.MALAYALAM to "വിജയദശമി",
                StudioLanguage.PUNJABI to "ਦੁਸਹਿਰਾ",
                StudioLanguage.ODIA to "ଦଶହରା",
                StudioLanguage.ASSAMESE to "দশেৰা / বিজয়া দশমী"
            )
        ),
        FestivalSpec(
            id = "karwa_chauth",
            emoji = "🌕",
            themeId = "midnight_diya",
            backdrop = PosterBackdropStyle.MANDALA_FRAME,
            moodType = FestivalMoodType.COLORS_LOVE,
            names = mapOf(
                StudioLanguage.HINDI to "करवा चौथ",
                StudioLanguage.ENGLISH to "Karwa Chauth",
                StudioLanguage.MARATHI to "करवा चौथ",
                StudioLanguage.BENGALI to "করবা চৌথ",
                StudioLanguage.TAMIL to "கர்வா சௌத்",
                StudioLanguage.TELUGU to "కర్వా చౌత్",
                StudioLanguage.GUJARATI to "કરવા ચોથ",
                StudioLanguage.KANNADA to "ಕರ್ವಾ ಚೌತ್",
                StudioLanguage.MALAYALAM to "കർവാ ചൗത്ത്",
                StudioLanguage.PUNJABI to "ਕਰਵਾ ਚੌਥ",
                StudioLanguage.ODIA to "କରୱା ଚୌଥ",
                StudioLanguage.ASSAMESE to "কৰৱা চৌথ"
            )
        ),
        FestivalSpec(
            id = "dhanteras",
            emoji = "🪙",
            themeId = "kumkum_gold",
            backdrop = PosterBackdropStyle.MANDALA_FRAME,
            moodType = FestivalMoodType.LIGHTS_PROSPERITY,
            names = mapOf(
                StudioLanguage.HINDI to "धनतेरस",
                StudioLanguage.ENGLISH to "Dhanteras",
                StudioLanguage.MARATHI to "धनत्रयोदशी",
                StudioLanguage.BENGALI to "ধনতেরাস",
                StudioLanguage.TAMIL to "தந்தேராஸ்",
                StudioLanguage.TELUGU to "ధనత్రయోదశి",
                StudioLanguage.GUJARATI to "ધનતેરસ",
                StudioLanguage.KANNADA to "ಧನತ್ರಯೋದಶಿ",
                StudioLanguage.MALAYALAM to "ധന്തേരസ്",
                StudioLanguage.PUNJABI to "ਧਨਤੇਰਸ",
                StudioLanguage.ODIA to "ଧନତେରସ୍",
                StudioLanguage.ASSAMESE to "ধনতেৰাছ"
            )
        ),
        FestivalSpec(
            id = "diwali",
            emoji = "🪔",
            themeId = "kumkum_gold",
            backdrop = PosterBackdropStyle.FESTIVE_BANNER,
            moodType = FestivalMoodType.LIGHTS_PROSPERITY,
            names = mapOf(
                StudioLanguage.HINDI to "दीपावली",
                StudioLanguage.ENGLISH to "Diwali",
                StudioLanguage.MARATHI to "दिवाळी",
                StudioLanguage.BENGALI to "দীপাবলি",
                StudioLanguage.TAMIL to "தீபாவளி",
                StudioLanguage.TELUGU to "దీపావళి",
                StudioLanguage.GUJARATI to "દિવાળી",
                StudioLanguage.KANNADA to "ದೀಪಾವಳಿ",
                StudioLanguage.MALAYALAM to "ദീപാവലി",
                StudioLanguage.PUNJABI to "ਦੀਵਾਲੀ",
                StudioLanguage.ODIA to "ଦୀପାବଳି",
                StudioLanguage.ASSAMESE to "দীপাৱলী"
            )
        ),
        FestivalSpec(
            id = "bhai_dooj",
            emoji = "💛",
            themeId = "gulal_rose",
            backdrop = PosterBackdropStyle.MANDALA_FRAME,
            moodType = FestivalMoodType.COLORS_LOVE,
            names = mapOf(
                StudioLanguage.HINDI to "भाई दूज",
                StudioLanguage.ENGLISH to "Bhai Dooj",
                StudioLanguage.MARATHI to "भाऊबीज",
                StudioLanguage.BENGALI to "ভাইফোঁটা",
                StudioLanguage.TAMIL to "பாய் தூஜ்",
                StudioLanguage.TELUGU to "భాయ్ దూజ్",
                StudioLanguage.GUJARATI to "ભાઈબીજ",
                StudioLanguage.KANNADA to "ಭಾಯಿ ದೂಜ್",
                StudioLanguage.MALAYALAM to "ഭായ് ദൂജ്",
                StudioLanguage.PUNJABI to "ਭਾਈ ਦੂਜ",
                StudioLanguage.ODIA to "ଭାଇ ଦୂଜ",
                StudioLanguage.ASSAMESE to "ভাই ফোঁটা"
            )
        ),
        FestivalSpec(
            id = "chhath_puja",
            emoji = "🌅",
            themeId = "marigold_saffron",
            backdrop = PosterBackdropStyle.MANDALA_FRAME,
            moodType = FestivalMoodType.DEVOTIONAL,
            names = mapOf(
                StudioLanguage.HINDI to "छठ पूजा",
                StudioLanguage.ENGLISH to "Chhath Puja",
                StudioLanguage.MARATHI to "छठ पूजा",
                StudioLanguage.BENGALI to "ছট পূজা",
                StudioLanguage.TAMIL to "சத் பூஜை",
                StudioLanguage.TELUGU to "ఛఠ్ పూజ",
                StudioLanguage.GUJARATI to "છઠ પૂજા",
                StudioLanguage.KANNADA to "ಛಠ್ ಪೂಜೆ",
                StudioLanguage.MALAYALAM to "ഛഠ് പൂജ",
                StudioLanguage.PUNJABI to "ਛੱਠ ਪੂਜਾ",
                StudioLanguage.ODIA to "ଛଠ୍ ପୂଜା",
                StudioLanguage.ASSAMESE to "ছট পূজা"
            )
        ),
        FestivalSpec(
            id = "guru_nanak_jayanti",
            emoji = "✨",
            themeId = "ivory_temple",
            backdrop = PosterBackdropStyle.MINIMAL_BORDER,
            moodType = FestivalMoodType.HARMONY_PEACE,
            names = mapOf(
                StudioLanguage.HINDI to "गुरु नानक जयंती",
                StudioLanguage.ENGLISH to "Guru Nanak Jayanti",
                StudioLanguage.MARATHI to "गुरु नानक जयंती",
                StudioLanguage.BENGALI to "গুরু নানক জয়ন্তী",
                StudioLanguage.TAMIL to "குரு நானக் ஜெயந்தி",
                StudioLanguage.TELUGU to "గురు నానక్ జయంతి",
                StudioLanguage.GUJARATI to "ગુરુ નાનક જયંતિ",
                StudioLanguage.KANNADA to "ಗುರು ನಾನಕ್ ಜಯಂತಿ",
                StudioLanguage.MALAYALAM to "ഗുരു നാനാക്ക് ജയന്തി",
                StudioLanguage.PUNJABI to "ਗੁਰਪੁਰਬ",
                StudioLanguage.ODIA to "ଗୁରୁ ନାନକ ଜୟନ୍ତୀ",
                StudioLanguage.ASSAMESE to "গুৰু নানক জয়ন্তী"
            )
        ),
        FestivalSpec(
            id = "christmas",
            emoji = "🎄",
            themeId = "peacock_teal",
            backdrop = PosterBackdropStyle.FESTIVE_BANNER,
            moodType = FestivalMoodType.HARMONY_PEACE,
            names = mapOf(
                StudioLanguage.HINDI to "क्रिसमस",
                StudioLanguage.ENGLISH to "Christmas",
                StudioLanguage.MARATHI to "नाताळ",
                StudioLanguage.BENGALI to "বড়দিন",
                StudioLanguage.TAMIL to "கிறிஸ்துமஸ்",
                StudioLanguage.TELUGU to "క్రిస్మస్",
                StudioLanguage.GUJARATI to "ક્રિસમસ",
                StudioLanguage.KANNADA to "ಕ್ರಿಸ್‌ಮಸ್",
                StudioLanguage.MALAYALAM to "ക്രിസ്മസ്",
                StudioLanguage.PUNJABI to "ਕ੍ਰਿਸਮਸ",
                StudioLanguage.ODIA to "ଖ୍ରୀଷ୍ଟମାସ",
                StudioLanguage.ASSAMESE to "বৰদিন"
            )
        )
    )

    private fun buildCopy(spec: FestivalSpec, lang: StudioLanguage): QuickPresetCopy {
        val name = spec.names[lang] ?: spec.names[StudioLanguage.ENGLISH] ?: spec.id
        val badge = "${spec.emoji} $name"
        return when (lang) {
            StudioLanguage.HINDI -> QuickPresetCopy(
                chipLabel = name,
                badge = badge,
                headline = "$name की हार्दिक शुभकामनाएं",
                message = when (spec.moodType) {
                    FestivalMoodType.HARVEST_KITE -> "नई फसल, मीठी मुस्कान और पतंगों सी ऊँची उड़ान — $name आपके जीवन में खुशहाली और उमंग भर दे।"
                    FestivalMoodType.PATRIOTIC -> "तिरंगे की शान और देश के प्रति सम्मान — आइए $name पर एकता, प्रगति और गौरव का संकल्प लें।"
                    FestivalMoodType.COLORS_LOVE -> "दिलों को जोड़ते रंग और अपनों का प्यार — $name की यह प्यारी शाम मुस्कान और अपनापन बिखेरे।"
                    FestivalMoodType.DEVOTIONAL -> "श्रद्धा, भक्ति और दिव्य आशीर्वाद से सजे $name के पावन अवसर पर घर-आंगन सुख-शांति से महके।"
                    FestivalMoodType.LIGHTS_PROSPERITY -> "दीपों की रौशनी, लक्ष्मी का वास और अपनों का साथ — $name आपके जीवन में उजाला और समृद्धि लाए।"
                    FestivalMoodType.HARMONY_PEACE -> "प्रेम, करुणा और भाईचारे का उजाला — $name पर हर दिल में शांति, मुस्कान और खुशियों की सौगात हो।"
                },
                topic = "$name शुभकामना"
            )

            StudioLanguage.ENGLISH -> QuickPresetCopy(
                chipLabel = name,
                badge = badge,
                headline = "Happy $name Wishes!",
                message = when (spec.moodType) {
                    FestivalMoodType.HARVEST_KITE -> "Fresh harvests, bright skies, and sweet moments — may $name fill your home with joy and abundance."
                    FestivalMoodType.PATRIOTIC -> "Saluting unity, pride, and progress — wishing every citizen a proud and inspiring $name!"
                    FestivalMoodType.COLORS_LOVE -> "Bright colors, warm hugs, and cherished bonds — may $name bring endless smiles to your loved ones."
                    FestivalMoodType.DEVOTIONAL -> "With faith, grace, and pure devotion — may this auspicious $name bless your home with peace and strength."
                    FestivalMoodType.LIGHTS_PROSPERITY -> "Golden diyas, festive cheer, and bright beginnings — wishing you prosperity and harmony this $name."
                    FestivalMoodType.HARMONY_PEACE -> "Peace, kindness, and heartfelt togetherness — may $name illuminate your life with warmth and hope."
                },
                topic = "$name Celebration"
            )

            StudioLanguage.MARATHI -> QuickPresetCopy(
                chipLabel = name,
                badge = badge,
                headline = "$name च्या हार्दिक शुभेच्छा!",
                message = when (spec.moodType) {
                    FestivalMoodType.HARVEST_KITE -> "गोड आठवणी आणि नवा उत्साह — हा $name सोहळा तुमच्या आयुष्यात सुख, आरोग्य आणि समृद्धी घेऊन येवो."
                    FestivalMoodType.PATRIOTIC -> "तिरंग्याचा अभिमान आणि एकतेचा संदेश — सर्वांना अभिमानास्पद $name च्या मनःपूर्वक शुभेच्छा!"
                    FestivalMoodType.COLORS_LOVE -> "नात्यांमधील गोडवा आणि आनंदाचे रंग — $name निमित्त घराघरात हास्य आणि प्रेम बहरू दे."
                    FestivalMoodType.DEVOTIONAL -> "श्रद्धा, भक्ती आणि मांगल्याची उधळण — $name चा पावन सोहळा तुमच्या घरात शांतता आणि तेज आणो."
                    FestivalMoodType.LIGHTS_PROSPERITY -> "आनंदाचे दिवे आणि भरभराटीची साथ — $name तुमच्या कुटुंबासाठी नवे यश आणि उजाळा घेऊन येवो."
                    FestivalMoodType.HARMONY_PEACE -> "प्रेम, करुणा आणि बंधुभावाचा संदेश — $name निमित्त प्रत्येक मनात आनंद आणि शांतता नांदो."
                },
                topic = "$name शुभेच्छा"
            )

            StudioLanguage.BENGALI -> QuickPresetCopy(
                chipLabel = name,
                badge = badge,
                headline = "শুভ $name — আন্তরিক শুভেচ্ছা!",
                message = when (spec.moodType) {
                    FestivalMoodType.HARVEST_KITE -> "নতুন ফসল ও মিষ্টি ভালোবাসার ছোঁয়ায় $name হয়ে উঠুক আনন্দ ও সমৃদ্ধিময়।"
                    FestivalMoodType.PATRIOTIC -> "একতা, গর্ব ও দেশপ্রেমের চেতনায় সকলকে জানাই $name-এর আন্তরিক শুভেচ্ছা!"
                    FestivalMoodType.COLORS_LOVE -> "রঙের উৎসব আর ভালোবাসার বন্ধনে $name বয়ে আনুক হাসি ও অফুরন্ত খুশি।"
                    FestivalMoodType.DEVOTIONAL -> "ভক্তি, শ্রদ্ধা ও পবিত্র আশীর্বাদে $name আপনার পরিবারে শান্তি ও কল্যাণ নিয়ে আসুক।"
                    FestivalMoodType.LIGHTS_PROSPERITY -> "আলোর ঝরনা ও মঙ্গলের বার্তায় $name ভরে তুলুক আপনার প্রতিটি দিন।"
                    FestivalMoodType.HARMONY_PEACE -> "ভালোবাসা, সম্প্রীতি ও শান্তির আলোয় আলোকিত হোক এবারের $name।"
                },
                topic = "$name শুভেচ্ছা"
            )

            StudioLanguage.TAMIL -> QuickPresetCopy(
                chipLabel = name,
                badge = badge,
                headline = "இனிய $name நல்வாழ்த்துக்கள்!",
                message = when (spec.moodType) {
                    FestivalMoodType.HARVEST_KITE -> "புதிய நம்பிக்கையும் வளமும் பொங்கும் இந்த $name திருநாள் உங்கள் இல்லத்தில் மகிழ்ச்சி தரட்டும்."
                    FestivalMoodType.PATRIOTIC -> "ஒற்றுமையும் தேசப்பற்றும் ஒளிரும் இனிய $name நல்வாழ்த்துக்கள்!"
                    FestivalMoodType.COLORS_LOVE -> "அன்பும் பாசமும் வண்ணங்களாய் மிளிரும் மகிழ்ச்சியான $name வாழ்த்துக்கள்."
                    FestivalMoodType.DEVOTIONAL -> "பக்தியும் இறையருளும் நிறைந்த $name திருநாள் உங்கள் வாழ்வில் அமைதியும் வெற்றியும் அளிக்கட்டும்."
                    FestivalMoodType.LIGHTS_PROSPERITY -> "தீப ஒளியும் செல்வ வளமும் பெருகும் இனிய $name வாழ்த்துக்கள்!"
                    FestivalMoodType.HARMONY_PEACE -> "அன்பு, அமைதி மற்றும் சகோதரத்துவம் தழைக்க $name நல்வாழ்த்துக்கள்."
                },
                topic = "$name வாழ்த்து"
            )

            StudioLanguage.TELUGU -> QuickPresetCopy(
                chipLabel = name,
                badge = badge,
                headline = "$name శుభాకాంక్షలు!",
                message = when (spec.moodType) {
                    FestivalMoodType.HARVEST_KITE -> "కొత్త ఆశలు, తీపి గుర్తులతో $name మీ ఇంట సిరిసంపదలు మరియు ఆనందం నింపాలని కోరుకుంటున్నాము."
                    FestivalMoodType.PATRIOTIC -> "దేశభక్తి మరియు ఐక్యతకు ప్రతీకైన $name సందర్భంగా అందరికీ శుభాకాంక్షలు!"
                    FestivalMoodType.COLORS_LOVE -> "ప్రేమ, ఆప్యాయతల రంగులతో $name మీ జీవితంలో చిరునవ్వులు విరబూయించాలి."
                    FestivalMoodType.DEVOTIONAL -> "భక్తి, శ్రద్ధ మరియు దైవానుగ్రహంతో ఈ $name మీ కుటుంబంలో శాంతి సౌభాగ్యాలను తీసుకురావాలి."
                    FestivalMoodType.LIGHTS_PROSPERITY -> "వెలుగుల పండుగ $name మీ ఇంట ఆరోగ్యం, విజయం మరియు ఐశ్వర్యాన్ని అందించాలని ఆశిస్తున్నాము."
                    FestivalMoodType.HARMONY_PEACE -> "ప్రేమ, కరుణ మరియు సౌభ్రాతృత్వంతో కూడిన $name శుభాకాంక్షలు."
                },
                topic = "$name శుభాకాంక్షలు"
            )

            StudioLanguage.GUJARATI -> QuickPresetCopy(
                chipLabel = name,
                badge = badge,
                headline = "$name ની હાર્દિક શુભેચ્છાઓ!",
                message = when (spec.moodType) {
                    FestivalMoodType.HARVEST_KITE -> "મીઠી યાદો અને નવા ઉમંગ સાથે $name આપના ઘરમાં સુખ અને સમૃદ્ધિ લાવે."
                    FestivalMoodType.PATRIOTIC -> "રાષ્ટ્રપ્રેમ અને એકતાની ભાવના સાથે સૌને $name ની ખૂબ ખૂબ શુભેચ્છાઓ!"
                    FestivalMoodType.COLORS_LOVE -> "સ્નેહના રંગો અને પરિવારના પ્રેમથી $name આપનું જીવન ખુશીઓથી ભરી દે."
                    FestivalMoodType.DEVOTIONAL -> "શ્રદ્ધા, ભક્તિ અને ઈશ્વરના આશીર્વાદથી $name આપને શાંતિ અને સફળતા અર્પે."
                    FestivalMoodType.LIGHTS_PROSPERITY -> "દીવડાઓના અજવાળા અને પ્રગતિની રોશની સાથે $name ની મંગલ શુભેચ્છાઓ."
                    FestivalMoodType.HARMONY_PEACE -> "પ્રેમ, શાંતિ અને ભાઈચારાની સુવાસ સાથે સૌને $name મુબારક!"
                },
                topic = "$name શુભેચ્છા"
            )

            StudioLanguage.KANNADA -> QuickPresetCopy(
                chipLabel = name,
                badge = badge,
                headline = "$name ಹಾರ್ದಿಕ ಶುಭಾಶಯಗಳು!",
                message = when (spec.moodType) {
                    FestivalMoodType.HARVEST_KITE -> "ಹೊಸ ಭರವಸೆ ಮತ್ತು ಸಿಹಿ ನೆನಪುಗಳೊಂದಿಗೆ $name ನಿಮ್ಮ ಮನೆಯಲ್ಲಿ ಸುಖ ಸಮೃದ್ಧಿ ತರಲಿ."
                    FestivalMoodType.PATRIOTIC -> "ದೇಶಪ್ರೇಮ ಮತ್ತು ಒಗ್ಗಟ್ಟಿನ ಸಂಕೇತವಾದ $name ಹಬ್ಬದ ಶುಭಾಶಯಗಳು!"
                    FestivalMoodType.COLORS_LOVE -> "ಪ್ರೀತಿ, ಬಾಂಧವ್ಯ ಮತ್ತು ಸಂತೋಷದ ಬಣ್ಣಗಳು $name ಹಬ್ಬದಲ್ಲಿ ಸದಾ ಮಿನುಗಲಿ."
                    FestivalMoodType.DEVOTIONAL -> "ಭಕ್ತಿ ಮತ್ತು ದೈವಾನುಗ್ರಹದಿಂದ $name ನಿಮ್ಮ ಕುಟುಂಬಕ್ಕೆ ಶಾಂತಿ ಮತ್ತು ಆರೋಗ್ಯ ನೀಡಲಿ."
                    FestivalMoodType.LIGHTS_PROSPERITY -> "ಬೆಳಕಿನ ಹಬ್ಬ $name ನಿಮ್ಮ ಜೀವನದಲ್ಲಿ ಹೊಸ ಯಶಸ್ಸು ಮತ್ತು ಸಂತಸ ತುಂಬಲಿ."
                    FestivalMoodType.HARMONY_PEACE -> "ಪ್ರೀತಿ, ಕರುಣೆ ಮತ್ತು ಸಹಬಾಳ್ವೆಯ ಸಂದೇಶ ಸಾರುವ $name ಶುಭಾಶಯಗಳು."
                },
                topic = "$name ಶುಭಾಶಯ"
            )

            StudioLanguage.MALAYALAM -> QuickPresetCopy(
                chipLabel = name,
                badge = badge,
                headline = "ഏവർക്കും $name ആശംസകൾ!",
                message = when (spec.moodType) {
                    FestivalMoodType.HARVEST_KITE -> "സമൃദ്ധിയുടെയും സ്നേഹത്തിന്റെയും നല്ല നാളുകൾ ആശംസിച്ചുകൊണ്ട് ഹൃദയം നിറഞ്ഞ $name ആശംസകൾ."
                    FestivalMoodType.PATRIOTIC -> "ഐക്യത്തിന്റെയും അഭിമാനത്തിന്റെയും $name ആശംസകൾ നേരുന്നു!"
                    FestivalMoodType.COLORS_LOVE -> "സ്നേഹവും സന്തോഷവും നിറഞ്ഞ മനോഹര നിമിഷങ്ങളുമായി $name ആശംസകൾ."
                    FestivalMoodType.DEVOTIONAL -> "ഭക്തിയും ദൈവാനുഗ്രഹവും നിറഞ്ഞ ഈ $name ജീവിതത്തിൽ സമാധാനവും ഐശ്വര്യവും നിറയ്ക്കട്ടെ."
                    FestivalMoodType.LIGHTS_PROSPERITY -> "പ്രകാശവും പ്രതീക്ഷയും പകരുന്ന ഈ $name എല്ലാവർക്കും നന്മയും വിജയവും നൽകട്ടെ."
                    FestivalMoodType.HARMONY_PEACE -> "സ്നേഹത്തിന്റെയും സമാധാനത്തിന്റെയും ഒത്തൊരുമയുടെയും $name ആശംസകൾ."
                },
                topic = "$name ആശംസകൾ"
            )

            StudioLanguage.PUNJABI -> QuickPresetCopy(
                chipLabel = name,
                badge = badge,
                headline = "$name ਦੀਆਂ ਲੱਖ-ਲੱਖ ਵਧਾਈਆਂ!",
                message = when (spec.moodType) {
                    FestivalMoodType.HARVEST_KITE -> "ਖੁਸ਼ੀਆਂ, ਖੇੜੇ ਅਤੇ ਬਰਕਤਾਂ ਭਰਿਆ $name ਤੁਹਾਡੇ ਘਰ ਸਦਾ ਰੌਣਕਾਂ ਲੈ ਕੇ ਆਵੇ।"
                    FestivalMoodType.PATRIOTIC -> "ਦੇਸ਼ ਭਗਤੀ ਅਤੇ ਏਕਤਾ ਦੇ ਜਜ਼ਬੇ ਨਾਲ ਸਭ ਨੂੰ $name ਦੀਆਂ ਦਿਲੀ ਵਧਾਈਆਂ!"
                    FestivalMoodType.COLORS_LOVE -> "ਪਿਆਰ ਅਤੇ ਸਾਂਝ ਦੇ ਰੰਗਾਂ ਨਾਲ ਸਜਿਆ $name ਹਰ ਦਿਲ ਵਿੱਚ ਮੁਸਕਾਨ ਬਖੇਰੇ।"
                    FestivalMoodType.DEVOTIONAL -> "ਸ਼ਰਧਾ, ਭਗਤੀ ਅਤੇ ਬਖਸ਼ਿਸ਼ਾਂ ਭਰਿਆ $name ਤੁਹਾਡੇ ਪਰਿਵਾਰ ਵਿੱਚ ਸੁੱਖ-ਸ਼ਾਂਤੀ ਲਿਆਵੇ।"
                    FestivalMoodType.LIGHTS_PROSPERITY -> "ਰੌਸ਼ਨੀਆਂ ਅਤੇ ਖੁਸ਼ਹਾਲੀ ਭਰਿਆ $name ਤੁਹਾਡੇ ਜੀਵਨ ਨੂੰ ਸਦਾ ਚਮਕਾਉਂਦਾ ਰਹੇ।"
                    FestivalMoodType.HARMONY_PEACE -> "ਪਿਆਰ, ਸਾਂਝ ਅਤੇ ਅਮਨ ਦਾ ਪੈਗਾਮ — ਸਭ ਨੂੰ $name ਦੀਆਂ ਮੁਬਾਰਕਾਂ!"
                },
                topic = "$name ਵਧਾਈਆਂ"
            )

            StudioLanguage.ODIA -> QuickPresetCopy(
                chipLabel = name,
                badge = badge,
                headline = "ଶୁଭ $name — ହାର୍ଦ୍ଦିକ ଶୁଭେଚ୍ଛା!",
                message = when (spec.moodType) {
                    FestivalMoodType.HARVEST_KITE -> "ନୂଆ ଆଶା ଓ ମିଠା ଖୁସି ସହ $name ଆପଣଙ୍କ ପରିବାରରେ ସୁଖ ସମୃଦ୍ଧି ଆଣୁ।"
                    FestivalMoodType.PATRIOTIC -> "ଏକତା ଓ ଦେଶପ୍ରେମର ଏହି ପବିତ୍ର $name ଅବସରରେ ସମସ୍ତଙ୍କୁ ଶୁଭେଚ୍ଛା!"
                    FestivalMoodType.COLORS_LOVE -> "ସ୍ନେହ ଓ ଭଲପାଇବାର ରଙ୍ଗରେ $name ଆପଣଙ୍କ ଜୀବନକୁ ଆନନ୍ଦମୟ କରୁ।"
                    FestivalMoodType.DEVOTIONAL -> "ଭକ୍ତି ଓ ଶୁଭ ଆଶୀର୍ବାଦ ସହ $name ଆପଣଙ୍କ ଘରେ ଶାନ୍ତି ଓ ମଙ୍ଗଳ ଆଣୁ।"
                    FestivalMoodType.LIGHTS_PROSPERITY -> "ଆଲୋକ ଓ ସଫଳତାର ପର୍ବ $name ଆପଣଙ୍କ ଜୀବନକୁ ଉଜ୍ଜ୍ୱଳ କରୁ।"
                    FestivalMoodType.HARMONY_PEACE -> "ପ୍ରେମ, ଶାନ୍ତି ଓ ଭାଇଚାରାର ବାର୍ତ୍ତା ସହ $name ଅଭିନନ୍ଦନ!"
                },
                topic = "$name ଶୁଭେଚ୍ଛା"
            )

            StudioLanguage.ASSAMESE -> QuickPresetCopy(
                chipLabel = name,
                badge = badge,
                headline = "শুভ $name — আন্তৰিক শুভেচ্ছা!",
                message = when (spec.moodType) {
                    FestivalMoodType.HARVEST_KITE -> "নতুন আশা আৰু মৰমৰ ছাঁয়াত $name আপোনাৰ পৰিয়াললৈ আনন্দ আৰু সমৃদ্ধি কঢ়িয়াই আনক।"
                    FestivalMoodType.PATRIOTIC -> "একতা আৰু দেশপ্ৰেমৰ চেতনাৰে সকলোলৈ $name-ৰ আন্তৰিক শুভেচ্ছা!"
                    FestivalMoodType.COLORS_LOVE -> "ৰং আৰু আপোনজনৰ মৰমেৰে $name-ত আপোনাৰ জীৱন হাঁহিৰে ভৰি উঠক।"
                    FestivalMoodType.DEVOTIONAL -> "ভক্তি, শ্ৰদ্ধা আৰু আশীৰ্বাদেৰে $name আপোনাৰ ঘৰত শান্তি আৰু কল্যাণ আনক।"
                    FestivalMoodType.LIGHTS_PROSPERITY -> "পোহৰ আৰু শুভকামনাৰে ভৰা $name আপোনাৰ বাবে সফলতা লৈ আনক।"
                    FestivalMoodType.HARMONY_PEACE -> "প্ৰেম, শান্তি আৰু সম্প্ৰীতিৰ বাৰ্তাৰে সকলোলৈ $name-ৰ শুভেচ্ছা!"
                },
                topic = "$name শুভেচ্ছা"
            )

            StudioLanguage.SPANISH -> QuickPresetCopy(
                chipLabel = name,
                badge = badge,
                headline = "¡Feliz $name!",
                message = when (spec.moodType) {
                    FestivalMoodType.HARVEST_KITE -> "Nuevos comienzos, luz y momentos dulces: que $name llene tu hogar de alegría y abundancia."
                    FestivalMoodType.PATRIOTIC -> "Celebrando la unidad y el orgullo: ¡feliz y memorable $name para todos!"
                    FestivalMoodType.COLORS_LOVE -> "Colores vivos, abrazos cálidos y sonrisas compartidas en este hermoso $name."
                    FestivalMoodType.DEVOTIONAL -> "Con fe, gratitud y paz: que $name bendiga tu hogar con salud y serenidad."
                    FestivalMoodType.LIGHTS_PROSPERITY -> "Luces doradas y prosperidad: te deseamos éxito y armonía en este $name."
                    FestivalMoodType.HARMONY_PEACE -> "Paz, bondad y unión familiar: ¡que $name ilumine cada rincón de tu vida!"
                },
                topic = "Celebración de $name"
            )

            StudioLanguage.ARABIC -> QuickPresetCopy(
                chipLabel = name,
                badge = badge,
                headline = "أجمل التهاني بمناسبة $name!",
                message = when (spec.moodType) {
                    FestivalMoodType.HARVEST_KITE -> "بدايات مباركة وخيرات وفيرة — نتمنى لكم في $name دوام الفرح والبركة."
                    FestivalMoodType.PATRIOTIC -> "بكل فخر ووحدة — كل عام والجميع بخير وسلام في مناسبة $name."
                    FestivalMoodType.COLORS_LOVE -> "أجواء من المحبة والبهجة والابتسامة تجمعكم بأحبابكم في $name."
                    FestivalMoodType.DEVOTIONAL -> "بالسكينة والدعاء والبركة — نسأل الله أن يملأ $name بيوتكم سلاماً وطمأنينة."
                    FestivalMoodType.LIGHTS_PROSPERITY -> "أنوار وأمل وتوفيق — نتمنى لكم الازدهار والسعادة في $name."
                    FestivalMoodType.HARMONY_PEACE -> "محبة وسلام وتآلف — كل عام وأنتم وعائلاتكم بخير بمناسبة $name."
                },
                topic = "تهنئة $name"
            )

            StudioLanguage.FRENCH -> QuickPresetCopy(
                chipLabel = name,
                badge = badge,
                headline = "Joyeux $name !",
                message = when (spec.moodType) {
                    FestivalMoodType.HARVEST_KITE -> "Nouveaux élans et doux moments : que $name apporte joie et abondance chez vous."
                    FestivalMoodType.PATRIOTIC -> "Unité, fierté et espérance — très belle fête de $name à toutes et à tous !"
                    FestivalMoodType.COLORS_LOVE -> "Couleurs éclatantes, sourires et partage pour célébrer ensemble $name."
                    FestivalMoodType.DEVOTIONAL -> "Paix intérieure, lumière et sérénité : tous nos vœux pour ce beau $name."
                    FestivalMoodType.LIGHTS_PROSPERITY -> "Éclat, réussite et chaleur familiale : merveilleux $name à vous et vos proches."
                    FestivalMoodType.HARMONY_PEACE -> "Bienveillance, paix et harmonie — que $name illumine chacun de vos jours."
                },
                topic = "Fête de $name"
            )

            StudioLanguage.PORTUGUESE -> QuickPresetCopy(
                chipLabel = name,
                badge = badge,
                headline = "Feliz $name!",
                message = when (spec.moodType) {
                    FestivalMoodType.HARVEST_KITE -> "Novos ciclos e momentos doces: que o $name traga alegria e prosperidade ao seu lar."
                    FestivalMoodType.PATRIOTIC -> "União, orgulho e esperança — desejamos a todos um feliz $name!"
                    FestivalMoodType.COLORS_LOVE -> "Cores vibrantes, carinho e sorrisos compartilhados neste lindo $name."
                    FestivalMoodType.DEVOTIONAL -> "Com fé, gratidão e paz: que o $name abençoe sua família com saúde e luz."
                    FestivalMoodType.LIGHTS_PROSPERITY -> "Luzes douradas, sucesso e harmonia: desejamos um radiante $name!"
                    FestivalMoodType.HARMONY_PEACE -> "Paz, bondade e união — que o $name ilumine seu caminho com esperança."
                },
                topic = "Celebração de $name"
            )

            StudioLanguage.INDONESIAN -> QuickPresetCopy(
                chipLabel = name,
                badge = badge,
                headline = "Selamat $name!",
                message = when (spec.moodType) {
                    FestivalMoodType.HARVEST_KITE -> "Harapan baru dan momen manis — semoga $name membawa kebahagiaan dan keberkahan."
                    FestivalMoodType.PATRIOTIC -> "Salam persatuan dan kebanggaan — selamat merayakan $name bersama orang tercinta!"
                    FestivalMoodType.COLORS_LOVE -> "Penuh warna, kehangatan, dan senyuman indah di hari spesial $name."
                    FestivalMoodType.DEVOTIONAL -> "Dengan doa, ketulusan, dan kedamaian — semoga $name membawa berkah bagi keluarga Anda."
                    FestivalMoodType.LIGHTS_PROSPERITY -> "Cahaya kebaikan dan kesuksesan — selamat merayakan $name dengan penuh suka cita."
                    FestivalMoodType.HARMONY_PEACE -> "Kedamaian, kasih sayang, dan kebersamaan di hari bahagia $name."
                },
                topic = "Perayaan $name"
            )

            StudioLanguage.GERMAN -> QuickPresetCopy(
                chipLabel = name,
                badge = badge,
                headline = "Frohes $name!",
                message = "Wir wünschen Ihnen und Ihrer Familie zu $name viel Glück, Gesundheit und unvergessliche Momente.",
                topic = "$name Feier"
            )

            StudioLanguage.ITALIAN -> QuickPresetCopy(
                chipLabel = name,
                badge = badge,
                headline = "Buon $name!",
                message = "Tanti auguri di gioia, serenità e prosperità per questo splendido $name insieme ai tuoi cari.",
                topic = "Festa di $name"
            )

            StudioLanguage.RUSSIAN -> QuickPresetCopy(
                chipLabel = name,
                badge = badge,
                headline = "С праздником $name!",
                message = "Желаем мира, радости, благополучия и светлых моментов в этот прекрасный день $name.",
                topic = "Праздник $name"
            )

            StudioLanguage.TURKISH -> QuickPresetCopy(
                chipLabel = name,
                badge = badge,
                headline = "Mutlu $name!",
                message = "$name vesilesiyle size ve sevdiklerinize sağlık, huzur, bereket ve mutluluk dileriz.",
                topic = "$name Kutlaması"
            )

            StudioLanguage.CHINESE -> QuickPresetCopy(
                chipLabel = name,
                badge = badge,
                headline = "$name 快乐！",
                message = "值此 $name 佳节之际，祝愿您和家人幸福安康、万事顺意、财源广进！",
                topic = "$name 庆典"
            )

            StudioLanguage.JAPANESE -> QuickPresetCopy(
                chipLabel = name,
                badge = badge,
                headline = "$name おめでとうございます！",
                message = "素敵な $name が皆様に笑顔と幸せ、実りある毎日をもたらしますように。",
                topic = "$name のお祝い"
            )

            StudioLanguage.KOREAN -> QuickPresetCopy(
                chipLabel = name,
                badge = badge,
                headline = "행복한 $name 되세요!",
                message = "${name}을 맞아 가정에 건강과 기쁨, 풍요로운 행복이 가득하시길 기원합니다.",
                topic = "$name 축하"
            )

            StudioLanguage.MALAY -> QuickPresetCopy(
                chipLabel = name,
                badge = badge,
                headline = "Selamat Menyambut $name!",
                message = "Semoga $name membawa kebahagiaan, keberkatan dan kejayaan kepada anda sekeluarga.",
                topic = "Sambutan $name"
            )

            StudioLanguage.THAI -> QuickPresetCopy(
                chipLabel = name,
                badge = badge,
                headline = "สุขสันต์วัน $name!",
                message = "ขอให้เทศกาล $name นำพาความสุข ความเจริญ และรอยยิ้มมาสู่คุณและครอบครัว",
                topic = "ฉลอง $name"
            )

            StudioLanguage.VIETNAMESE -> QuickPresetCopy(
                chipLabel = name,
                badge = badge,
                headline = "Chúc Mừng $name!",
                message = "Kính chúc bạn và gia đình một mùa $name an khang, hạnh phúc và tràn ngập niềm vui.",
                topic = "Lễ hội $name"
            )
        }
    }

    val all: List<IndianQuickPreset> = specs.map { spec ->
        IndianQuickPreset(
            id = spec.id,
            scenario = AiScenario.FESTIVAL_WISH,
            emoji = spec.emoji,
            themeId = spec.themeId,
            backdropStyle = spec.backdrop,
            copies = StudioLanguage.entries.associateWith { lang -> buildCopy(spec, lang) }
        )
    }
}
