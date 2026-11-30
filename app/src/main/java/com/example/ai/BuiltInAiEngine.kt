package com.example.ai

import com.example.model.StudioLanguage
import com.example.model.TemplateCategory

enum class AiTone(val id: String, val label: String) {
    FRIENDLY("friendly", "Friendly"),
    FESTIVE("festive", "Festive"),
    PROMOTIONAL("promotional", "Promotional"),
    FORMAL("formal", "Respectful")
}

enum class AiScenario(
    val id: String,
    val label: String,
    val defaultTone: AiTone,
    val defaultCategory: TemplateCategory
) {
    FESTIVAL_WISH("festival_wish", "Festival Wish", AiTone.FESTIVE, TemplateCategory.FESTIVALS),
    SHOP_OFFER("shop_offer", "Shop Offer", AiTone.PROMOTIONAL, TemplateCategory.BUSINESS),
    DAILY_MOTIVATION("daily_motivation", "Daily Motivation", AiTone.FRIENDLY, TemplateCategory.GREETINGS),
    EVENT_INVITE("event_invite", "Event Invite", AiTone.FORMAL, TemplateCategory.INVITATIONS);

    fun sampleTopic(language: StudioLanguage): String = when (this) {
        FESTIVAL_WISH -> when (language) {
            StudioLanguage.HINDI -> "दीपावली एवं धनतेरस शुभकामना"
            StudioLanguage.MARATHI -> "दिवाळी स्नेह शुभेच्छा"
            StudioLanguage.BENGALI -> "শুভ উৎসব ও শারদীয়া শুভেচ্ছা"
            StudioLanguage.TAMIL -> "தீபாவளி திருநாள் வாழ்த்து"
            StudioLanguage.TELUGU -> "దీపావళి పండుగ శుభాకాంక్షలు"
            StudioLanguage.GUJARATI -> "દિવાળી અને નવા વર્ષની શુભેચ્છા"
            StudioLanguage.KANNADA -> "ದೀಪಾವಳಿ ಹಬ್ಬದ ಶುಭಾಶಯ"
            StudioLanguage.MALAYALAM -> "ദീപാവലി ഓണാശംസകൾ"
            StudioLanguage.PUNJABI -> "ਤਿਉਹਾਰ ਦੀਆਂ ਲੱਖ ਵਧਾਈਆਂ"
            StudioLanguage.ODIA -> "ପାର୍ବଣ ଓ ଦୀପାବଳି ଶୁଭେଚ୍ଛା"
            StudioLanguage.ASSAMESE -> "বিহু আৰু দীপাৱলী শুভেচ্ছা"
            StudioLanguage.ENGLISH -> "Diwali Festival Greetings"
        }

        SHOP_OFFER -> when (language) {
            StudioLanguage.HINDI -> "त्योहार महा सेल 25% छूट"
            StudioLanguage.MARATHI -> "सणासुदीची खास २५% सूट"
            StudioLanguage.BENGALI -> "উৎসব স্পেশাল ২৫% ছাড়"
            StudioLanguage.TAMIL -> "பண்டிகை சிறப்பு 25% தள்ளுபடி"
            StudioLanguage.TELUGU -> "పండుగ ప్రత్యేక 25% తగ్గింపు"
            StudioLanguage.GUJARATI -> "ફેસ્ટિવલ સેલ ૨૫% છૂટ"
            StudioLanguage.KANNADA -> "ಹಬ್ಬದ ವಿಶೇಷ 25% ರಿಯಾಯಿತಿ"
            StudioLanguage.MALAYALAM -> "ഫെസ്റ്റിവൽ സെയിൽ 25% കിഴിവ്"
            StudioLanguage.PUNJABI -> "ਤਿਉਹਾਰ ਸੇਲ 25% ਛੋਟ"
            StudioLanguage.ODIA -> "ପାର୍ବଣ ମହା ବଚତ୍ ୨୫% ରିହାତି"
            StudioLanguage.ASSAMESE -> "উৎসৱ বিশেষ ২৫% ৰেহাই"
            StudioLanguage.ENGLISH -> "Festive Shop Sale 25% Off"
        }

        DAILY_MOTIVATION -> when (language) {
            StudioLanguage.HINDI -> "सुप्रभात और सकारात्मक सोच"
            StudioLanguage.MARATHI -> "सुप्रभात आणि नवा उत्साह"
            StudioLanguage.BENGALI -> "শুভ সকাল ও নতুন প্রেরণা"
            StudioLanguage.TAMIL -> "காலை வணக்கம் மற்றும் நம்பிக்கை"
            StudioLanguage.TELUGU -> "శుభోదయం మరియు కొత్త ఆశ"
            StudioLanguage.GUJARATI -> "સુપ્રભાત અને સકારાત્મક વિચાર"
            StudioLanguage.KANNADA -> "ಶುಭೋದಯ ಮತ್ತು ಸಕಾರಾತ್ಮಕ ಚಿಂತನೆ"
            StudioLanguage.MALAYALAM -> "സുപ്രഭാതം നല്ല ചിന്തകൾ"
            StudioLanguage.PUNJABI -> "ਸ਼ੁਭ ਸਵੇਰ ਅਤੇ ਚੜ੍ਹਦੀ ਕਲਾ"
            StudioLanguage.ODIA -> "ସୁପ୍ରଭାତ ଓ ନୂଆ ପ୍ରେରଣା"
            StudioLanguage.ASSAMESE -> "সুপ্ৰভাত আৰু নতুন উৎসাহ"
            StudioLanguage.ENGLISH -> "Morning Positivity & Growth"
        }

        EVENT_INVITE -> when (language) {
            StudioLanguage.HINDI -> "भव्य शुभारंभ एवं स्नेह मिलन"
            StudioLanguage.MARATHI -> "उद्घाटन सोहळा व स्नेह निमंत्रण"
            StudioLanguage.BENGALI -> "শুভ উদ্বোধন ও মিলন উৎসব"
            StudioLanguage.TAMIL -> "திறப்பு விழா மற்றும் குடும்ப அழைப்பு"
            StudioLanguage.TELUGU -> "ప్రారంభోత్సవ ఆహ్వానం"
            StudioLanguage.GUJARATI -> "ભવ્ય શુભારંભ આમંત્રણ"
            StudioLanguage.KANNADA -> "ಭವ್ಯ ಉದ್ಘಾಟನಾ ಆಹ್ವಾನ"
            StudioLanguage.MALAYALAM -> "ഉദ്ഘാടന ചടങ്ങിലേക്ക് ക്ഷണം"
            StudioLanguage.PUNJABI -> "ਸ਼ਾਨਦਾਰ ਉਦਘਾਟਨ ਸੱਦਾ"
            StudioLanguage.ODIA -> "ଶୁଭ ଉଦ୍‌ଘାଟନ ନିମନ୍ତ୍ରଣ"
            StudioLanguage.ASSAMESE -> "শুভ উদ্বোধনী নিমন্ত্ৰণ"
            StudioLanguage.ENGLISH -> "Grand Opening Celebration"
        }
    }
}

data class GeneratedPosterBundle(
    val headline: String,
    val subline: String,
    val whatsappCaption: String,
    val sourceLabel: String,
    val usedFallback: Boolean = false
)

/**
 * Zero-cost built-in AI engine that produces varied, natural headlines, sub-lines,
 * and WhatsApp captions across all 12 Indian languages with zero external API setup.
 */
object BuiltInAiEngine {

    private data class CopyVariant(
        val headline: String,
        val subline: String,
        val captionBody: String,
        val hashtags: String
    )

    fun generate(
        topic: String,
        language: StudioLanguage,
        tone: AiTone,
        category: TemplateCategory,
        shopOrOwnerName: String,
        variationIndex: Int
    ): GeneratedPosterBundle {
        val cleanTopic = topic.trim()
        val variants = buildVariants(
            topic = cleanTopic,
            language = language,
            tone = tone,
            category = category
        )
        val picked = variants[Math.floorMod(variationIndex, variants.size)]

        val signature = shopOrOwnerName.trim()
        val caption = buildString {
            appendLine(picked.headline)
            appendLine()
            appendLine(picked.subline)
            if (picked.captionBody.isNotBlank()) {
                appendLine(picked.captionBody)
            }
            if (signature.isNotBlank()) {
                appendLine("— $signature")
            }
            append(picked.hashtags)
        }.trim()

        return GeneratedPosterBundle(
            headline = picked.headline,
            subline = picked.subline,
            whatsappCaption = caption,
            sourceLabel = "Built-in Smart AI • ${language.nativeName} (${tone.label})",
            usedFallback = false
        )
    }

    private fun buildVariants(
        topic: String,
        language: StudioLanguage,
        tone: AiTone,
        category: TemplateCategory
    ): List<CopyVariant> {
        val hasTopic = topic.isNotBlank()
        return when (language) {
            StudioLanguage.HINDI -> hindiVariants(topic, hasTopic, tone, category)
            StudioLanguage.ENGLISH -> englishVariants(topic, hasTopic, tone, category)
            StudioLanguage.MARATHI -> marathiVariants(topic, hasTopic, tone)
            StudioLanguage.BENGALI -> bengaliVariants(topic, hasTopic, tone)
            StudioLanguage.TAMIL -> tamilVariants(topic, hasTopic, tone)
            StudioLanguage.TELUGU -> teluguVariants(topic, hasTopic, tone)
            StudioLanguage.GUJARATI -> gujaratiVariants(topic, hasTopic, tone)
            StudioLanguage.KANNADA -> kannadaVariants(topic, hasTopic, tone)
            StudioLanguage.MALAYALAM -> malayalamVariants(topic, hasTopic, tone)
            StudioLanguage.PUNJABI -> punjabiVariants(topic, hasTopic, tone)
            StudioLanguage.ODIA -> odiaVariants(topic, hasTopic, tone)
            StudioLanguage.ASSAMESE -> assameseVariants(topic, hasTopic, tone)
        }
    }

    private fun hindiVariants(
        topic: String,
        hasTopic: Boolean,
        tone: AiTone,
        category: TemplateCategory
    ): List<CopyVariant> {
        val t = if (hasTopic) topic else when (category) {
            TemplateCategory.GREETINGS -> "शुभ प्रभात"
            TemplateCategory.FESTIVALS -> "पावन पर्व"
            TemplateCategory.BUSINESS -> "स्पेशल ग्राहक ऑफ़र"
            TemplateCategory.INVITATIONS -> "शुभ समारोह"
        }
        return when (tone) {
            AiTone.FESTIVE -> listOf(
                CopyVariant(
                    headline = "🪔 $t की मंगल शुभकामनाएं",
                    subline = "अपनों के संग खुशियां बांटें — यह पावन अवसर आपके घर सुख, शांति और समृद्धि लाए।",
                    captionBody = "✨ मंगलमय उत्सव का आनंद लें और अपनों को शुभकामनाएं भेजें।",
                    hashtags = "#उत्सव #शुभकामनाएं #खुशियां #भारत"
                ),
                CopyVariant(
                    headline = "✨ खुशियों से सजा $t!",
                    subline = "दीपों की रौशनी और अपनों के प्यार से आपका हर दिन आनंदमय और उज्ज्वल बने।",
                    captionBody = "🌸 परिवार और मित्रों संग इस खास पल का जश्न मनाएं।",
                    hashtags = "#मंगलपर्व #परिवार #उत्सवभाषा"
                ),
                CopyVariant(
                    headline = "🌸 $t — आनंद एवं सौभाग्य",
                    subline = "नई उम्मीदें, मीठी यादें और घर-आंगन में खुशहाली की सौगात के साथ हार्दिक बधाई।",
                    captionBody = "🙏 सभी को स्नेहपूर्ण शुभकामनाएं!",
                    hashtags = "#हार्दिकबधाई #त्योहार #सुखसमृद्धि"
                ),
                CopyVariant(
                    headline = "🎊 शुभ $t का पावन संदेश",
                    subline = "प्रेम, सद्भाव और उत्सव के इस रंग में आपका जीवन सदैव मुस्कुराता रहे।",
                    captionBody = "💛 दिल से शुभकामनाएं साझा करें।",
                    hashtags = "#उल्लास #शुभसंदेश #भारतीयसंस्कृति"
                )
            )

            AiTone.PROMOTIONAL -> listOf(
                CopyVariant(
                    headline = "🔥 $t — शानदार बचत!",
                    subline = "प्रीमियम क्वालिटी, ताज़ा कलेक्शन और ग्राहकों के लिए विशेष दाम। आज ही पधारें!",
                    captionBody = "📞 ऑर्डर या जानकारी के लिए अभी कॉल / WhatsApp करें।",
                    hashtags = "#महाऑफ़र #बचत #स्थानीयदुकान #शॉपिंग"
                ),
                CopyVariant(
                    headline = "🏷️ सीमित समय: $t",
                    subline = "बेहतरीन प्रोडक्ट्स पर जबरदस्त डील — अपने परिवार संग खरीदारी का लाभ उठाएं।",
                    captionBody = "📍 हमारी दुकान पर आपका हार्दिक स्वागत है!",
                    hashtags = "#स्पेशलडील #छूट #नयाकलेक्शन"
                ),
                CopyVariant(
                    headline = "⭐ $t का धमाकेदार मौक़ा!",
                    subline = "भरोसेमंद क्वालिटी और किफ़ायती कीमतों का संगम — आज ही बुकिंग करें।",
                    captionBody = "💬 पसंद आए तो दोस्तों के साथ भी शेयर करें!",
                    hashtags = "#ग्राहकसेवा #ऑफ़र #सर्वोत्तमक्वालिटी"
                ),
                CopyVariant(
                    headline = "🛍️ आज का खास: $t",
                    subline = "नया स्टॉक आ चुका है! पहले आएं, मनपसंद डिज़ाइन और विशेष छूट पाएं।",
                    captionBody = "📲 जल्दी संपर्क करें और अपनी पसंद सुरक्षित करें।",
                    hashtags = "#ताज़ास्टॉक #मेगासेल #शॉपलोकल"
                )
            )

            AiTone.FRIENDLY -> listOf(
                CopyVariant(
                    headline = "☀️ $t — प्यारा संदेश",
                    subline = "छोटी-छोटी खुशियां ही जीवन को सुंदर बनाती हैं। मुस्कुराइए और दिन की शानदार शुरुआत करें!",
                    captionBody = "🌼 यह प्यारा विचार अपनों के साथ जरूर बांटें।",
                    hashtags = "#सुविचार #मुस्कान #प्यारासंदेश"
                ),
                CopyVariant(
                    headline = "💛 दिल से: $t",
                    subline = "आपकी मेहनत और सकारात्मक सोच हर दिन नए रास्ते खोलती है। आपका दिन शुभ हो!",
                    captionBody = "✨ अपने करीबियों को सकारात्मक ऊर्जा भेजें।",
                    hashtags = "#सकारात्मकता #सुप्रभात #शुभदिन"
                ),
                CopyVariant(
                    headline = "🌿 $t की मीठी याद",
                    subline = "जहां अपनापन और सच्ची मुस्कान हो, वहां हर दिन किसी उत्सव से कम नहीं होता।",
                    captionBody = "😊 सदा खुश रहें, स्वस्थ रहें!",
                    hashtags = "#अपनापन #खुशी #प्रेरणा"
                ),
                CopyVariant(
                    headline = "✨ नया दिन, नया उत्साह: $t",
                    subline = "उम्मीद और भरोसे के साथ आगे बढ़ें — आज का दिन आपके लिए ढेरों खुशियां लेकर आए।",
                    captionBody = "🌟 शुभ और आनंदमय दिन!",
                    hashtags = "#नईउम्मीद #जीवनमंत्र #उत्सवभाषा"
                )
            )

            AiTone.FORMAL -> listOf(
                CopyVariant(
                    headline = "🙏 सादर निवेदन: $t",
                    subline = "आपकी गरिमामयी उपस्थिति एवं स्नेहपूर्ण सहयोग हमारे लिए अत्यंत सम्मान का विषय है।",
                    captionBody = "📌 कृपया समय पर पधारकर कार्यक्रम की शोभा बढ़ाएं।",
                    hashtags = "#सादरआमंत्रण #सूचना #सम्मान"
                ),
                CopyVariant(
                    headline = "📜 विशेष सूचना — $t",
                    subline = "सभी सम्मानित सदस्यों एवं शुभचिंतकों को सविनय सूचित एवं सादर आमंत्रित किया जाता है।",
                    captionBody = "🤝 आपकी उपस्थिति प्रार्थनीय है।",
                    hashtags = "#आवश्यकसूचना #समारोह #सहयोग"
                ),
                CopyVariant(
                    headline = "💌 सस्नेह आमंत्रण: $t",
                    subline = "शुभ अवसर पर सपरिवार पधारकर हमें अनुग्रहीत करें और अपना आशीर्वाद प्रदान करें।",
                    captionBody = "📍 स्थान व समय की जानकारी नीचे देखें।",
                    hashtags = "#निमंत्रण #शुभअवसर #परिवार"
                ),
                CopyVariant(
                    headline = "🏛️ औपचारिक घोषणा: $t",
                    subline = "सभी नागरिकों और सदस्यों से विनम्र अनुरोध है कि निर्धारित समय पर अवश्य सम्मिलित हों।",
                    captionBody = "🙏 धन्यवाद एवं सादर अभिनंदन।",
                    hashtags = "#घोषणा #समुदाय #समारोह"
                )
            )
        }
    }

    private fun englishVariants(
        topic: String,
        hasTopic: Boolean,
        tone: AiTone,
        category: TemplateCategory
    ): List<CopyVariant> {
        val t = if (hasTopic) topic else when (category) {
            TemplateCategory.GREETINGS -> "Morning Positivity"
            TemplateCategory.FESTIVALS -> "Festive Celebrations"
            TemplateCategory.BUSINESS -> "Special Store Offer"
            TemplateCategory.INVITATIONS -> "Special Celebration"
        }
        return when (tone) {
            AiTone.FESTIVE -> listOf(
                CopyVariant(
                    headline = "🪔 Joyful $t Wishes!",
                    subline = "May light, laughter, and cherished moments fill your home with lasting harmony.",
                    captionBody = "✨ Wishing you and your loved ones a radiant celebration!",
                    hashtags = "#FestiveWishes #Celebration #JoyTogether"
                ),
                CopyVariant(
                    headline = "✨ Warm $t Blessings",
                    subline = "Celebrating traditions, togetherness, and brighter beginnings with family and friends.",
                    captionBody = "🌸 Share the warmth with someone special today.",
                    hashtags = "#Tradition #FamilyJoy #UtsavBhasha"
                ),
                CopyVariant(
                    headline = "🎊 Happy $t to All!",
                    subline = "Wishing your household abundant peace, good health, and endless reasons to smile.",
                    captionBody = "💛 Celebrate every moment in style!",
                    hashtags = "#HappyCelebrations #PeaceAndJoy"
                ),
                CopyVariant(
                    headline = "🌟 Shine Bright This $t",
                    subline = "May every diya and smile bring renewed hope and prosperity to your doorstep.",
                    captionBody = "🙏 Warmest festive regards!",
                    hashtags = "#FestivalVibes #Blessings"
                )
            )

            AiTone.PROMOTIONAL -> listOf(
                CopyVariant(
                    headline = "🔥 $t — Limited Deal!",
                    subline = "Fresh arrivals, trusted local quality, and exclusive family savings. Visit us today!",
                    captionBody = "📞 Call or message us on WhatsApp to reserve yours now.",
                    hashtags = "#SpecialOffer #ShopLocal #BestDeals"
                ),
                CopyVariant(
                    headline = "🏷️ Don't Miss: $t",
                    subline = "Upgrade your shopping with unbeatable seasonal prices and friendly neighborhood service.",
                    captionBody = "🛍️ Hurry—valid while stocks last!",
                    hashtags = "#MegaSale #NewArrivals #SmartSavings"
                ),
                CopyVariant(
                    headline = "⭐ Exclusive: $t",
                    subline = "Handpicked collection at honest prices—step into our store today for special perks.",
                    captionBody = "📍 Drop by or reach out directly below!",
                    hashtags = "#LocalBusiness #QualityFirst #Offer"
                ),
                CopyVariant(
                    headline = "🎁 Big Savings on $t",
                    subline = "Celebrate more and spend less with our special curated deals crafted just for you.",
                    captionBody = "📲 Share this offer with friends and family!",
                    hashtags = "#FestiveDeal #ValueShopping"
                )
            )

            AiTone.FRIENDLY -> listOf(
                CopyVariant(
                    headline = "☀️ $t — Bright Note",
                    subline = "A calm mind, kind words, and steady steps turn ordinary mornings into great memories.",
                    captionBody = "🌼 Send a smile to your circle today!",
                    hashtags = "#GoodVibes #DailyThought #StayPositive"
                ),
                CopyVariant(
                    headline = "💛 Warm Note: $t",
                    subline = "May today bring simple joys, meaningful conversations, and gentle progress.",
                    captionBody = "😊 Have a wonderful day ahead!",
                    hashtags = "#MorningWish #Gratitude"
                ),
                CopyVariant(
                    headline = "🌿 Keep Shining: $t",
                    subline = "Every small act of kindness and effort ripples out further than we imagine.",
                    captionBody = "✨ Keep moving forward with confidence.",
                    hashtags = "#Motivation #EverydayJoy"
                ),
                CopyVariant(
                    headline = "☕ Fresh Start: $t",
                    subline = "Pause, breathe, and welcome today with warmth and optimism.",
                    captionBody = "🌟 Wishing you peace and energy!",
                    hashtags = "#PositiveEnergy #WarmWishes"
                )
            )

            AiTone.FORMAL -> listOf(
                CopyVariant(
                    headline = "💌 Cordial Invitation: $t",
                    subline = "We respectfully request the honor of your gracious presence with family and colleagues.",
                    captionBody = "📌 Kindly view venue and timing details below.",
                    hashtags = "#OfficialInvitation #SaveTheDate"
                ),
                CopyVariant(
                    headline = "📜 Important Notice: $t",
                    subline = "All respected members and guests are kindly requested to attend on time.",
                    captionBody = "🤝 Your cooperation and presence are deeply valued.",
                    hashtags = "#Announcement #CommunityNotice"
                ),
                CopyVariant(
                    headline = "🏛️ Formal Invite — $t",
                    subline = "Your blessings and participation will make this auspicious occasion truly memorable.",
                    captionBody = "🙏 Warm regards and looking forward to welcoming you.",
                    hashtags = "#AuspiciousOccasion #FormalInvite"
                ),
                CopyVariant(
                    headline = "📣 Community Update: $t",
                    subline = "Please take note of the scheduled program and share with fellow members.",
                    captionBody = "✅ Thank you for your timely attention.",
                    hashtags = "#OfficialUpdate #Community"
                )
            )
        }
    }

    private fun marathiVariants(topic: String, hasTopic: Boolean, tone: AiTone): List<CopyVariant> {
        val t = if (hasTopic) topic else "मंगल प्रसंग"
        return when (tone) {
            AiTone.FESTIVE -> listOf(
                CopyVariant("🪔 $t — मंगलमय शुभेच्छा!", "हा आनंददायी सोहळा आपल्या घरात सुख, समृद्धी आणि उत्तम आरोग्य घेऊन येवो.", "✨ सर्वांना सस्नेह शुभेच्छा!", "#मराठी #शुभेच्छा #उत्सव"),
                CopyVariant("🌸 आनंदाचा उत्सव: $t", "नात्यांमधील गोडवा आणि उत्साहाचे रंग सदैव बहरलेले राहो हीच सदिच्छा.", "💛 कुटुंबासह हा क्षण साजरा करा!", "#सणउत्सव #आनंद"),
                CopyVariant("✨ शुभ $t व सस्नेह वंदन", "नव्या उमेदीने आणि मंगल आशेने तुमचा प्रत्येक दिवस उजळून निघो.", "🙏 मनापासून शुभेच्छा!", "#मंगलमय #उत्सवभाषा"),
                CopyVariant("🎊 $t च्या हार्दिक शुभेच्छा", "प्रेम, एकोपा आणि भरभराटीचा प्रकाश तुमच्या जीवनात सदैव तेवत राहो.", "🪔 सस्नेह शुभेच्छा!", "#महाराष्ट्र #सदिच्छा")
            )
            AiTone.PROMOTIONAL -> listOf(
                CopyVariant("🔥 $t — खास ग्राहकांसाठी!", "उत्कृष्ट दर्जा, नवीन डिझाईन्स आणि सणासुदीची आकर्षक सूट. आजच भेट द्या!", "📞 बुकिंगसाठी आत्ताच कॉल करा!", "#ऑफर #बचत #मराठीव्यवसाय"),
                CopyVariant("🏷️ महाबचत सवलत: $t", "मर्यादित कालावधीसाठी खास दर — आपल्या परिवारासह आजच खरेदीचा आनंद घ्या.", "🛍️ आमच्या दालनाला नक्की भेट द्या!", "#सेल #खाससूट"),
                CopyVariant("⭐ नवीन कलेक्शन: $t", "विश्वासू सेवा आणि योग्य किंमत म्हणजेच आमची ओळख. आजच संपर्क साधा!", "📍 पत्ता खालीलप्रमाणे.", "#नवीनस्टॉक #खरेदी"),
                CopyVariant("🎁 ग्राहकांसाठी मेजवानी: $t", "आजच्या खास ऑफरचा लाभ घ्या आणि सणाची खरेदी अधिक खास बनवा.", "📲 मित्रांसोबत नक्की शेअर करा!", "#धमाकाऑफर #शॉपलोकल")
            )
            AiTone.FRIENDLY -> listOf(
                CopyVariant("☀️ $t — गोड सुविचार", "सकारात्मक विचार आणि चेहऱ्यावरील स्मितहास्य कोणताही दिवस सुंदर बनवते.", "🌼 आपला दिवस आनंदात जावो!", "#सुप्रभात #सुविचार"),
                CopyVariant("💛 स्नेहभरा संदेश: $t", "प्रयत्न आणि आत्मविश्वासाची जोड असेल तर प्रत्येक स्वप्न सत्यात उतरते.", "😊 सदैव आनंदी राहा!", "#प्रेरणा #मराठीविचार"),
                CopyVariant("🌿 नवा दिवस, नवी उमेद: $t", "आपुलकीच्या माणसांसोबत घालवलेला प्रत्येक क्षण हा खरा ठेवा असतो.", "✨ शुभ दिवस!", "#आपुलकी #सकारात्मकता"),
                CopyVariant("✨ मनापासून सदिच्छा: $t", "आरोग्य, शांतता आणि यशाची सुंदर साथ तुम्हाला सदैव लाभो.", "🌸 सुप्रभात!", "#शुभसकाळ #उत्सवभाषा")
            )
            AiTone.FORMAL -> listOf(
                CopyVariant("💌 सस्नेह निमंत्रण: $t", "या मंगल सोहळ्यास आपली सपरिवार स्नेहपूर्ण उपस्थिती आमच्यासाठी सन्मानाची राहील.", "📌 कृपया वेळेवर उपस्थित राहावे.", "#निमंत्रण #सोहळा"),
                CopyVariant("📜 महत्त्वाची सूचना: $t", "सर्व सन्माननीय सभासद व नागरिकांना कळविण्यात येते की कार्यक्रमास अवश्य उपस्थित राहावे.", "🙏 आपले सहकार्य प्रार्थनीय आहे.", "#सूचना #सभा"),
                CopyVariant("🙏 आदरपूर्वक आमंत्रण: $t", "शुभ प्रसंगी उपस्थित राहून आम्हास आशीर्वाद व शुभेच्छा द्याव्यात ही विनंती.", "📍 स्थळ आणि वेळ खाली पहा.", "#आमंत्रण #मंगलप्रसंग"),
                CopyVariant("🏛️ विशेष निवेदन: $t", "संस्थेच्या वतीने आयोजित विशेष कार्यक्रमात सर्वांनी सहभागी व्हावे ही नम्र विनंती.", "🤝 धन्यवाद!", "#निवेदन #सहभाग")
            )
        }
    }

    private fun bengaliVariants(topic: String, hasTopic: Boolean, tone: AiTone): List<CopyVariant> {
        val t = if (hasTopic) topic else "শুভ উৎসব"
        return when (tone) {
            AiTone.FESTIVE -> listOf(
                CopyVariant("🪔 $t — আন্তরিক শুভেচ্ছা!", "আনন্দ, শান্তি ও সমৃদ্ধির আলোয় ভরে উঠুক আপনার এবং আপনার পরিবারের প্রতিটি দিন।", "✨ প্রিয়জনদের সাথে খুশি ভাগ করে নিন!", "#বাংলা #শুভেচ্ছা #উৎসব"),
                CopyVariant("🌸 শুভ $t ও প্রীতি শুভেচ্ছা", "ভালোবাসা ও মিলনের এই শুভক্ষণে সবার জীবন হয়ে উঠুক মধুময়।", "💛 অনেক ভালোবাসা ও শুভকামনা!", "#আনন্দ #বাঙালিয়ানা"),
                CopyVariant("✨ আলোর উৎসব: $t", "নতুন আশা ও সুখের বার্তা নিয়ে আসুক এই পবিত্র দিন।", "🙏 ভালো থাকুন, সুস্থ থাকুন!", "#শুভক্ষণ #উৎসবভাষা"),
                CopyVariant("🎊 $t-এর প্রীতি ও ভালোবাসা", "পরিবার ও বন্ধুদের নিয়ে আনন্দে কাটুক আজকের বিশেষ দিন।", "🌺 আন্তরিক শুভেচ্ছা!", "#সম্প্রীতি #উৎসব")
            )
            AiTone.PROMOTIONAL -> listOf(
                CopyVariant("🔥 $t — দারুণ সাশ্রয়!", "নতুন কালেকশন, সেরা গুণমান আর আকর্ষণীয় ছাড়! আজই চলে আসুন আমাদের দোকানে।", "📞 অর্ডার বা তথ্যের জন্য এখনই কল করুন!", "#বিশেষছাড় #শপিং #বাংলা"),
                CopyVariant("🏷️ উৎসব স্পেশাল: $t", "সীমিত সময়ের অফার! পরিবার নিয়ে কেনাকাটা করুন সাধ্যের মধ্যে সেরা দামে।", "🛍️ আপনার প্রতীক্ষায় আছি!", "#মেগাসেল #নতুনস্টক"),
                CopyVariant("⭐ গ্রাহকদের জন্য: $t", "খাঁটি মান ও নির্ভরযোগ্য পরিষেবার প্রতিশ্রুতি। আজই ভিজিট করুন!", "📍 ঠিকানা নিচে দেখুন।", "#দোকান #অফার"),
                CopyVariant("🎁 আজকের সেরা ডিল: $t", "পছন্দের সব সামগ্রীতে বিশেষ মূল্যহ্রাস — সুযোগ হাতছাড়া করবেন না!", "📲 বন্ধুদের সাথে শেয়ার করুন!", "#সাশ্রয় #ডিজিটালকার্ড")
            )
            AiTone.FRIENDLY -> listOf(
                CopyVariant("☀️ $t — সুন্দর ভাবনা", "প্রতিটি নতুন সকাল আমাদের নতুন করে শুরু করার শক্তি ও আশা জোগায়।", "🌼 আপনার দিনটি শুভ হোক!", "#সুপ্রভাত #সুবচন"),
                CopyVariant("💛 ভালোবাসার বার্তা: $t", "ছোট ছোট হাসি ও কৃতজ্ঞতাই জীবনকে অসাধারণ করে তোলে।", "😊 হাসিমুখে এগিয়ে চলুন!", "#ইতিবাচকতা #বাংলাভাবনা"),
                CopyVariant("🌿 প্রেরণার আলো: $t", "নিষ্ঠা এবং ধৈর্য থাকলে কোনো পথই অসম্ভব নয়।", "✨ শুভ সকাল ও শুভকামনা!", "#প্রেরণা #শুভদিন"),
                CopyVariant("✨ মনের কথা: $t", "সুস্থ থাকুন, আনন্দে থাকুন আর প্রিয়জনদের পাশে থাকুন।", "🌸 অনেক শুভকামনা!", "#সুস্থতা #উৎসবভাষা")
            )
            AiTone.FORMAL -> listOf(
                CopyVariant("💌 সাদর আমন্ত্রণ: $t", "সপরিবারে আপনার সাদর উপস্থিতি আমাদের এই অনুষ্ঠানকে সার্থক ও আনন্দময় করবে।", "📌 সময় ও স্থান নিচে উল্লেখ করা হলো।", "#আমন্ত্রণ #অনুষ্ঠান"),
                CopyVariant("📜 জরুরি বিজ্ঞপ্তি: $t", "সকল সম্মানীয় সদস্যকে নির্ধারিত সময়ে উপস্থিত থাকার জন্য সনির্বন্ধ অনুরোধ জানানো হচ্ছে।", "🙏 আপনার সহযোগিতা একান্ত কাম্য।", "#বিজ্ঞপ্তি #সভা"),
                CopyVariant("🙏 বিনম্র নিবেদন: $t", "শুভ অনুষ্ঠানে অংশগ্রহণ করে আমাদের অনুপ্রাণিত করুন।", "📍 বিস্তারিত তথ্য নিচে দেখুন।", "#শুভঅনুষ্ঠান #স্বাগতম"),
                CopyVariant("🏛️ আনুষ্ঠানিক ঘোষণা: $t", "সংশ্লিষ্ট সকলের অবগতির জন্য জানানো যাচ্ছে যে কর্মসূচি যথাসময়ে অনুষ্ঠিত হবে।", "🤝 ধন্যবাদান্তে।", "#ঘোষণা #সমিতি")
            )
        }
    }

    private fun tamilVariants(topic: String, hasTopic: Boolean, tone: AiTone): List<CopyVariant> {
        val t = if (hasTopic) topic else "நன்னாள்"
        return when (tone) {
            AiTone.FESTIVE -> listOf(
                CopyVariant("🪔 $t — இனிய நல்வாழ்த்துக்கள்!", "உங்கள் இல்லத்தில் மகிழ்ச்சி, அமைதி மற்றும் வளம் என்றென்றும் நிறைந்திருக்கட்டும்.", "✨ அன்புடன் வாழ்த்துகிறோம்!", "#தமிழ் #வாழ்த்துக்கள் #பண்டிகை"),
                CopyVariant("🌸 மகிழ்ச்சியான $t!", "குடும்ப ஒற்றுமையும் அன்பும் பெருகும் இனிய திருநாள் நல்வாழ்த்துக்கள்.", "💛 அனைவருக்கும் இனிய வாழ்த்துக்கள்!", "#மகிழ்ச்சி #விழா"),
                CopyVariant("✨ ஒளிமயமான $t வாழ்த்து", "புதிய நம்பிக்கையும் ஆரோக்கியமும் உங்கள் வாழ்வில் மலரட்டும்.", "🙏 நல்வாழ்த்துக்கள்!", "#தமிழ்வாழ்த்து #உத்சவ்பாஷா"),
                CopyVariant("🎊 $t சிறக்கட்டும்!", "சந்தோஷமும் வெற்றியும் உங்கள் இல்லம் தேடி வர வாழ்த்துகிறோம்.", "🪔 வாழ்க வளமுடன்!", "#கொண்டாட்டம் #அன்பு")
            )
            AiTone.PROMOTIONAL -> listOf(
                CopyVariant("🔥 $t — சிறப்புத் தள்ளுபடி!", "உயர்ந்த தரம், புதிய வடிவமைப்பு மற்றும் நம்பமுடியாத விலை! இன்றே வாருங்கள்.", "📞 விவரங்களுக்கு உடனே அழைக்கவும்!", "#சலுகை #தள்ளுபடி #தமிழ்"),
                CopyVariant("🏷️ மெகா விற்பனை: $t", "குறிப்பிட்ட கால சலுகை! குடும்பத்துடன் வந்து சிறந்த சேவையைப் பெறுங்கள்.", "🛍️ எங்கள் கடைக்கு வருக!", "#விற்பனை #புதியவரவு"),
                CopyVariant("⭐ வாடிக்கையாளர் சலுகை: $t", "நம்பகமான தரம் மற்றும் நியாயமான விலையில் இன்றே வாங்குங்கள்.", "📍 முகவரி கீழே உள்ளது.", "#நம்பிக்கை #வியாபாரம்"),
                CopyVariant("🎁 இன்றைய சிறப்பு: $t", "அழகிய சேகரிப்புகளில் அசத்தலான சேமிப்பு — தவறவிடாதீர்கள்!", "📲 நண்பர்களுடன் பகிருங்கள்!", "#சேமிப்பு #உத்சவ்பாஷா")
            )
            AiTone.FRIENDLY -> listOf(
                CopyVariant("☀️ $t — இனிய சிந்தனை", "நல்ல எண்ணங்களும் விடாமுயற்சியும் ஒவ்வொரு நாளையும் வெற்றியாக்கும்.", "🌼 இனிய நாள் அமையட்டும்!", "#காலைவணக்கம் #சிந்தனை"),
                CopyVariant("💛 அன்பான செய்தி: $t", "புன்னகையோடும் நம்பிக்கையோடும் இன்றைய நாளைத் தொடங்குங்கள்.", "😊 எப்போதும் மகிழ்ச்சியாக இருங்கள்!", "#நம்பிக்கை #தமிழ்"),
                CopyVariant("🌿 வாழ்வியல் ஒளி: $t", "சிறிய முயற்சிகளே பெரிய சாதனைகளுக்கு அடித்தளமாக அமைகின்றன.", "✨ வாழ்க வளமுடன்!", "#முயற்சி #வெற்றி"),
                CopyVariant("✨ இனிய காலை: $t", "உடல் நலமும் மன அமைதியும் என்றும் உங்களோடு இருக்கட்டும்.", "🌸 நல்வாழ்த்துக்கள்!", "#அமைதி #உத்சவ்பாஷா")
            )
            AiTone.FORMAL -> listOf(
                CopyVariant("💌 அன்பான அழைப்பு: $t", "குடும்பத்துடன் வருகை தந்து விழாவைச் சிறப்பிக்குமாறு அன்புடன் அழைக்கிறோம்.", "📌 நேரம் மற்றும் இடம் கீழே.", "#அழைப்பிதழ் #விழா"),
                CopyVariant("📜 முக்கிய அறிவிப்பு: $t", "அனைத்து உறுப்பினர்களும் தவறாது குறித்த நேரத்தில் கலந்துகொள்ள வேண்டுகிறோம்.", "🙏 நன்றி மற்றும் வணக்கம்.", "#அறிவிப்பு #சங்கம்"),
                CopyVariant("🙏 மரியாதைக்குரிய அழைப்பு: $t", "தங்கள் மேலான வருகையும் ஆசியும் எங்களுக்குப் பெருமை சேர்க்கும்.", "📍 வருகை தருக!", "#மங்களவிழா #அழைப்பு"),
                CopyVariant("🏛️ பொது அறிவிப்பு: $t", "நிகழ்ச்சி விவரங்களைப் பார்த்து அனைவருக்கும் பகிருமாறு கேட்டுக்கொள்கிறோம்.", "🤝 நன்றி!", "#செய்தி #தமிழ்")
            )
        }
    }

    private fun teluguVariants(topic: String, hasTopic: Boolean, tone: AiTone): List<CopyVariant> {
        val t = if (hasTopic) topic else "శుభ దినం"
        return when (tone) {
            AiTone.FESTIVE -> listOf(
                CopyVariant("🪔 $t — హృదయపూర్వక శుభాకాంక్షలు!", "మీ ఇంట సుఖశాంతులు, ఆరోగ్యం మరియు ఆనందం ఎల్లప్పుడూ వెల్లివిరియాలని కోరుకుంటున్నాము.", "✨ అందరికీ శుభాకాంక్షలు!", "#తెలుగు #శుభాకాంక్షలు #పండుగ"),
                CopyVariant("🌸 ఆనందమయ $t!", "ప్రేమ, ఐక్యత మరియు సంప్రదాయాల వెలుగులో ఈ వేడుకను జరుపుకోండి.", "💛 కుటుంబ సభ్యులతో సంతోషంగా ఉండండి!", "#వేడుక #ఆనందం"),
                CopyVariant("✨ శుభ $t ఆశీస్సులు", "కొత్త ఆశలు మరియు విజయాలతో మీ జీవితం మరింత ప్రకాశించాలని ఆశిస్తున్నాము.", "🙏 శుభాకాంక్షలు!", "#శుభం #ఉత్సవభాషా"),
                CopyVariant("🎊 $t శుభ సందర్భంగా...", "ప్రతి ఇంటా చిరునవ్వులు, సిరిసంపదలు కలగాలని మనస్ఫూర్తిగా కోరుతున్నాము.", "🪔 శుభోదయం & శుభాకాంక్షలు!", "#సంతోషం #తెలుగు")
            )
            AiTone.PROMOTIONAL -> listOf(
                CopyVariant("🔥 $t — ప్రత్యేక ఆఫర్!", "అత్యుత్తమ నాణ్యత, కొత్త కలెక్షన్ మరియు అద్భుతమైన తగ్గింపు ధరలు. ఈ రోజే రండి!", "📞 వివరాలకు ఇప్పుడే కాల్ చేయండి!", "#ఆఫర్ #డిస్కౌంట్ #తెలుగు"),
                CopyVariant("🏷️ మెగా సేల్: $t", "పరిమిత కాలపు ఆఫర్! మీ కుటుంబంతో కలిసి సరసమైన ధరలకు షాపింగ్ చేయండి.", "🛍️ మా షాప్‌కు స్వాగతం!", "#సేల్ #షాపింగ్"),
                CopyVariant("⭐ కస్టమర్ స్పెషల్: $t", "నమ్మకమైన సేవ మరియు నాణ్యమైన వస్తువులు — ఇప్పుడే సంప్రదించండి.", "📍 చిరునామా క్రింద చూడండి.", "#వ్యాపారం #నాణ్యత"),
                CopyVariant("🎁 నేటి బెస్ట్ డీల్: $t", "మీకు నచ్చిన వస్తువులపై భారీ పొదుపు — ఈ అవకాశాన్ని కోల్పోకండి!", "📲 స్నేహితులతో షేర్ చేయండి!", "#పొదుపు #ఉత్సవభాషా")
            )
            AiTone.FRIENDLY -> listOf(
                CopyVariant("☀️ $t — మధుర సందేశం", "మంచి ఆలోచన మరియు నిరంతర శ్రమ ప్రతి రోజును అందమైన జ్ఞాపకంగా మారుస్తాయి.", "🌼 మీ రోజు శుభప్రదంగా ఉండుగాక!", "#శుభోదయం #సుభాషితం"),
                CopyVariant("💛 ప్రేమపూర్వక మాట: $t", "చిరునవ్వుతో మరియు నమ్మకంతో ఈ రోజును ప్రారంభించండి.", "😊 ఎల్లప్పుడూ సంతోషంగా ఉండండి!", "#స్పూర్తి #తెలుగు"),
                CopyVariant("🌿 కొత్త ఉత్సాహం: $t", "చిన్న చిన్న ప్రయత్నాలే గొప్ప విజయాలకు దారి తీస్తాయి.", "✨ శుభం కలుగుగాక!", "#విజయం #ఆనందం"),
                CopyVariant("✨ శుభ భావన: $t", "ఆరోగ్యం, శాంతి మరియు సంతోషం మీ వెంటే ఉండాలని కోరుకుంటున్నాను.", "🌸 శుభాకాంక్షలు!", "#శాంతి #ఉత్సవభాషా")
            )
            AiTone.FORMAL -> listOf(
                CopyVariant("💌 ఆత్మీయ ఆహ్వానం: $t", "కుటుంబ సమేతంగా విచ్చేసి ఈ శుభ కార్యక్రమాన్ని జయప్రదం చేయగలరని ప్రార్థన.", "📌 తేదీ మరియు స్థలం క్రింద చూడండి.", "#ఆహ్వానం #శుభకార్యం"),
                CopyVariant("📜 ముఖ్య ప్రకటన: $t", "సభ్యులందరూ సకాలంలో హాజరై సహకరించగలరని కోరుచున్నాము.", "🙏 ధన్యవాదాలు.", "#ప్రకటన #సమావేశం"),
                CopyVariant("🙏 గౌరవపూర్వక పిలుపు: $t", "మీ శుభ రాక మరియు ఆశీస్సులు మాకు ఎంతో ఆనందాన్ని ఇస్తాయి.", "📍 తప్పక విచ్చేయండి!", "#వేడుక #ఆహ్వానం"),
                CopyVariant("🏛️ అధికారిక సమాచారం: $t", "కార్యక్రమ వివరాలను గమనించి అందరికీ తెలియజేయగలరు.", "🤝 ధన్యవాదములు!", "#సమాచారం #తెలుగు")
            )
        }
    }

    private fun gujaratiVariants(topic: String, hasTopic: Boolean, tone: AiTone): List<CopyVariant> {
        val t = if (hasTopic) topic else "શુભ પ્રસંગ"
        return when (tone) {
            AiTone.FESTIVE -> listOf(
                CopyVariant("🪔 $t — હાર્દિક શુભેચ્છાઓ!", "આ પાવન અવસરે આપના ઘરમાં સુખ, શાંતિ અને સમૃદ્ધિના અજવાળા થાય.", "✨ સૌને પ્રેમભરી શુભેચ્છાઓ!", "#ગુજરાતી #શુભેચ્છા #તહેવાર"),
                CopyVariant("🌸 આનંદનો ઉત્સવ: $t", "પ્રેમ, ઉત્સાહ અને પરિવારના સ્નેહથી દરેક દિવસ બને ખાસ.", "💛 હાર્દિક અભિનંદન!", "#ઉત્સવ #પરિવાર"),
                CopyVariant("✨ શુભ $t અને વંદન", "નવી આશા અને ઉત્તમ સ્વાસ્થ્ય સાથે જીવનમાં ખુશીઓ છલકાય.", "🙏 મંગલ કામનાઓ!", "#મંગલમય #ઉત્સવભાષા")
            )
            AiTone.PROMOTIONAL -> listOf(
                CopyVariant("🔥 $t — મેગા બચત!", "શ્રેષ્ઠ ગુણવત્તા, નવું કલેક્શન અને ખાસ ડિસ્કાઉન્ટ! આજે જ પધારો.", "📞 વધુ માહિતી માટે હમણાં જ કોલ કરો!", "#ઓફર #સેલ #ગુજરાત"),
                CopyVariant("🏷️ ખાસ ઓફર: $t", "મર્યાદિત સમય માટે ધમાકેદાર ભાવ — પરિવાર સાથે ખરીદીની મજા માણો.", "🛍️ અમારી દુકાને પધારો!", "#ડિસ્કાઉન્ટ #નવોસ્ટોક"),
                CopyVariant("⭐ ગ્રાહકો માટે: $t", "વિશ્વાસપાત્ર સેવા અને વ્યાજબી ભાવ — આજે જ મુલાકાત લો.", "📍 સરનામું નીચે મુજબ છે.", "#વ્યાપાર #શોપિંગ")
            )
            AiTone.FRIENDLY -> listOf(
                CopyVariant("☀️ $t — મીઠો સુવિચાર", "સકારાત્મક વિચાર અને સ્મિત સાથે કરેલી શરૂઆત હંમેશા સફળતા આપે છે.", "🌼 આપનો દિવસ શુભ રહે!", "#સુપ્રભાત #સુવિચાર"),
                CopyVariant("💛 પ્રેમભર્યો સંદેશ: $t", "નાની ખુશીઓ જ જીવનને સુંદર બનાવે છે. સદા હસતા રહો!", "😊 શુભ સવાર!", "#ખુશી #ગુજરાતી"),
                CopyVariant("🌿 નવો ઉત્સાહ: $t", "સાચી મહેનત અને ધીરજથી દરેક સપનું સાકાર થાય છે.", "✨ શુભેચ્છાઓ!", "#પ્રેરણા #ઉત્સવભાષા")
            )
            AiTone.FORMAL -> listOf(
                CopyVariant("💌 સ્નેહભર્યું આમંત્રણ: $t", "આપના સહપરિવાર આગમનથી અમારો આનંદ બમણો થશે.", "📌 સમય અને સ્થળ નીચે જુઓ.", "#આમંત્રણ #સમારોહ"),
                CopyVariant("📜 અગત્યની સૂચના: $t", "તમામ સભ્યોને સમયસર હાજર રહેવા વિનંતી કરવામાં આવે છે.", "🙏 આપનો સહકાર આવકાર્ય છે.", "#સૂચના #સભા"),
                CopyVariant("🙏 સાદર નિમંત્રણ: $t", "શુભ પ્રસંગે પધારી અમને આશીર્વાદ આપશો એવી નમ્ર અપેક્ષા.", "📍 અવશ્ય પધારશો!", "#મંગલપ્રસંગ #આમંત્રણ")
            )
        }
    }

    private fun kannadaVariants(topic: String, hasTopic: Boolean, tone: AiTone): List<CopyVariant> {
        val t = if (hasTopic) topic else "ಶುಭ ದಿನ"
        return when (tone) {
            AiTone.FESTIVE -> listOf(
                CopyVariant("🪔 $t — ಹಾರ್ದಿಕ ಶುಭಾಶಯಗಳು!", "ಈ ಶುಭ ಸಂದರ್ಭವು ನಿಮ್ಮ ಮನೆಯಲ್ಲಿ ಸುಖ, ಶಾಂತಿ ಮತ್ತು ಸಮೃದ್ಧಿಯನ್ನು ತರಲಿ.", "✨ ಎಲ್ಲರಿಗೂ ಶುಭಾಶಯಗಳು!", "#ಕನ್ನಡ #ಶುಭಾಶಯ #ಹಬ್ಬ"),
                CopyVariant("🌸 ಸಂಭ್ರಮದ $t!", "ಪ್ರೀತಿ, ಸೌಹಾರ್ದತೆ ಮತ್ತು ಸಂತೋಷದ ಕ್ಷಣಗಳು ನಿಮ್ಮದಾಗಲಿ.", "💛 ಕುಟುಂಬದೊಂದಿಗೆ ಸಂಭ್ರಮಿಸಿ!", "#ಸಂಭ್ರಮ #ಉತ್ಸವಭಾಷಾ"),
                CopyVariant("✨ ಶುಭ $t ಆಶಯಗಳು", "ಹೊಸ ಭರವಸೆ ಮತ್ತು ಉತ್ತಮ ಆರೋಗ್ಯ ಸದಾ ನಿಮ್ಮೊಂದಿಗಿರಲಿ.", "🙏 ಶುಭವಾಗಲಿ!", "#ಮಂಗಳಕರ #ಹಬ್ಬ")
            )
            AiTone.PROMOTIONAL -> listOf(
                CopyVariant("🔥 $t — ವಿಶೇಷ ಆಫರ್!", "ಉತ್ತಮ ಗುಣಮಟ್ಟ, ಹೊಸ ಸಂಗ್ರಹ ಮತ್ತು ಆಕರ್ಷಕ ರಿಯಾಯಿತಿ! ಇಂದೇ ಭೇಟಿ ನೀಡಿ.", "📞 ಹೆಚ್ಚಿನ ಮಾಹಿತಿಗೆ ಕರೆ ಮಾಡಿ!", "#ಆಫರ್ #ರಿಯಾಯಿತಿ #ಕನ್ನಡ"),
                CopyVariant("🏷️ ಹಬ್ಬದ ಸೇಲ್: $t", "ಸೀಮಿತ ಅವಧಿಯ ಕೊಡುಗೆ — ಕುಟುಂಬ ಸಮೇತ ಖರೀದಿಯ ಆನಂದ ಪಡೆಯಿರಿ.", "🛍️ ನಮ್ಮ ಮಳಿಗೆಗೆ ಸ್ವಾಗತ!", "#ಸೇಲ್ #ಶಾಪಿಂಗ್"),
                CopyVariant("⭐ ಗ್ರಾಹಕರ ವಿಶೇಷ: $t", "ನಂಬಿಗಸ್ತ ಸೇವೆ ಮತ್ತು ಕೈಗೆಟುಕುವ ದರದಲ್ಲಿ ಇಂದೇ ಖರೀದಿಸಿ.", "📍 ವಿಳಾಸ ಕೆಳಗಿದೆ.", "#ವ್ಯಾಪಾರ #ಗುಣಮಟ್ಟ")
            )
            AiTone.FRIENDLY -> listOf(
                CopyVariant("☀️ $t — ಶುಭ ಸುಭಾಷಿತ", "ಸಕಾರಾತ್ಮಕ ಚಿಂತನೆ ಮತ್ತು ನಗುವಿನೊಂದಿಗೆ ದಿನವನ್ನು ಆರಂಭಿಸಿ.", "🌼 ನಿಮ್ಮ ದಿನ ಶುಭವಾಗಲಿ!", "#ಶುಭೋದಯ #ಸುಭಾಷಿತ"),
                CopyVariant("💛 ಪ್ರೀತಿಯ ಸಂದೇಶ: $t", "ಸಣ್ಣ ಪ್ರಯತ್ನಗಳು ನಿರಂತರವಾಗಿದ್ದರೆ ದೊಡ್ಡ ಯಶಸ್ಸು ಖಚಿತ.", "😊 ಸದಾ ಸಂತೋಷವಾಗಿರಿ!", "#ಸ್ಫೂರ್ತಿ #ಕನ್ನಡ"),
                CopyVariant("🌿 ಹೊಸ ಉತ್ಸಾಹ: $t", "ಆರೋಗ್ಯ, ನೆಮ್ಮದಿ ಮತ್ತು ಯಶಸ್ಸು ನಿಮ್ಮ ಬಾಳಲ್ಲಿ ತುಂಬಿರಲಿ.", "✨ ಶುಭ ದಿನ!", "#ಆಶಯ #ಉತ್ಸವಭಾಷಾ")
            )
            AiTone.FORMAL -> listOf(
                CopyVariant("💌 ಪ್ರೀತಿಯ ಆಹ್ವಾನ: $t", "ಕುಟುಂಬ ಸಮೇತ ಆಗಮಿಸಿ ಸಮಾರಂಭವನ್ನು ಯಶಸ್ವಿಗೊಳಿಸಲು ವಿನಂತಿ.", "📌 ಸ್ಥಳ ಮತ್ತು ಸಮಯ ಕೆಳಗೆ ನೋಡಿ.", "#ಆಹ್ವಾನ #ಸಮಾರಂಭ"),
                CopyVariant("📜 ಪ್ರಮುಖ ಪ್ರಕಟಣೆ: $t", "ಎಲ್ಲಾ ಗೌರವಾನ್ವಿತ ಸದಸ್ಯರು ಸಮಯಕ್ಕೆ ಸರಿಯಾಗಿ ಹಾಜರಿರಲು ಕೋರಲಾಗಿದೆ.", "🙏 ಧನ್ಯವಾದಗಳು.", "#ಪ್ರಕಟಣೆ #ಸಭೆ"),
                CopyVariant("🙏 ಗೌರವಪೂರ್ವಕ ಆಮಂತ್ರಣ: $t", "ತಮ್ಮ ಶುಭ ಹಾರೈಕೆ ಮತ್ತು ಉಪಸ್ಥಿತಿ ನಮಗೆ ಅತ್ಯಂತ ಸಂತೋಷ ತರುತ್ತದೆ.", "📍 ದಯವಿಟ್ಟು ಬನ್ನಿ!", "#ಮಂಗಳಕಾರ್ಯ #ಆಹ್ವಾನ")
            )
        }
    }

    private fun malayalamVariants(topic: String, hasTopic: Boolean, tone: AiTone): List<CopyVariant> {
        val t = if (hasTopic) topic else "ശുഭദിനം"
        return when (tone) {
            AiTone.FESTIVE -> listOf(
                CopyVariant("🪔 $t — ഹൃദയം നിറഞ്ഞ ആശംസകൾ!", "ഈ ശുഭവേള നിങ്ങളുടെ ജീവിതത്തിൽ സന്തോഷവും സമാധാനവും ഐശ്വര്യവും നിറയ്ക്കട്ടെ.", "✨ ഏവർക്കും സ്നേഹാശംസകൾ!", "#മലയാളം #ആശംസകൾ #ഉത്സവം"),
                CopyVariant("🌸 സന്തോഷത്തിൻ്റെ $t!", "സ്നേഹവും ഒത്തൊരുമയും നിറഞ്ഞ മനോഹരമായ നിമിഷങ്ങൾ ആശംസിക്കുന്നു.", "💛 കുടുംബത്തോടൊപ്പം ആഘോഷിക്കൂ!", "#ആഘോഷം #ഉത്സവഭാഷ"),
                CopyVariant("✨ ശുഭ $t മംഗളങ്ങൾ", "പുതിയ പ്രതീക്ഷകളും നല്ല ആരോഗ്യവും എന്നും നിങ്ങളോടൊപ്പം ഉണ്ടാകട്ടെ.", "🙏 സ്നേഹപൂർവ്വം!", "#മംഗളാശംസ #കേരളം")
            )
            AiTone.PROMOTIONAL -> listOf(
                CopyVariant("🔥 $t — സ്പെഷ്യൽ ഓഫർ!", "മികച്ച ഗുണമേന്മ, പുതിയ ശേഖരം, ആകർഷകമായ വിലക്കിഴിവ്! ഇന്നുതന്നെ വരൂ.", "📞 ബുക്കിംഗിനായി ഇപ്പോൾ വിളിക്കൂ!", "#ഓഫർ #സെയിൽ #മലയാളം"),
                CopyVariant("🏷️ ഫെസ്റ്റിവൽ സെയിൽ: $t", "പരിമിത കാലത്തേക്ക് മാത്രം! കുടുംബസമേതം മികച്ച ഷോപ്പിംഗ് അനുഭവം നേടൂ.", "🛍️ ഞങ്ങളുടെ കടയിലേക്ക് സ്വാഗതം!", "#ഡിസ്കൗണ്ട് #ഷോപ്പിംഗ്"),
                CopyVariant("⭐ ഉപഭോക്താക്കൾക്കായി: $t", "വിശ്വസ്തമായ സേവനവും ന്യായമായ വിലയും — ഇന്നുതന്നെ സന്ദർശിക്കൂ.", "📍 വിലാസം താഴെ കാണുക.", "#ബിസിനസ് #ഗുണമേന്മ")
            )
            AiTone.FRIENDLY -> listOf(
                CopyVariant("☀️ $t — നല്ല ചിന്ത", "ശുഭാപ്തിവിശ്വാസവും പുഞ്ചിരിയും നിറഞ്ഞ പ്രഭാതം ജീവിതത്തെ മനോഹരമാക്കുന്നു.", "🌼 ശുഭദിനം നേരുന്നു!", "#സുപ്രഭാതം #ചിന്തകൾ"),
                CopyVariant("💛 സ്നേഹ സന്ദേശം: $t", "ചെറിയ ചുവടുകളാണ് വലിയ വിജയങ്ങളിലേക്ക് നയിക്കുന്നത്.", "😊 എന്നും സന്തോഷമായിരിക്കൂ!", "#പ്രചോദനം #മലയാളം"),
                CopyVariant("🌿 പുതിയ ഉണർവ്: $t", "ആരോഗ്യവും സമാധാനവും എന്നും നിങ്ങളുടെ കൂടെയുണ്ടാകട്ടെ.", "✨ ശുഭം!", "#സന്തോഷം #ഉത്സവഭാഷ")
            )
            AiTone.FORMAL -> listOf(
                CopyVariant("💌 സ്നേഹപൂർവ്വം ക്ഷണം: $t", "കുടുംബസമേതം എത്തിച്ചേർന്ന് ചടങ്ങ് മനോഹരമാക്കാൻ വിനീതമായി ക്ഷണിക്കുന്നു.", "📌 തീയതിയും സമയവും താഴെ.", "#ക്ഷണക്കത്ത് #ചടങ്ങ്"),
                CopyVariant("📜 പ്രധാന അറിയിപ്പ്: $t", "എല്ലാ ബഹുമാന്യ അംഗങ്ങളും കൃത്യസമയത്ത് പങ്കെടുക്കാൻ അഭ്യർത്ഥിക്കുന്നു.", "🙏 നന്ദി, നമസ്കാരം.", "#അറിയിപ്പ് #യോഗം"),
                CopyVariant("🙏 ആദരപൂർവ്വം സ്വാഗതം: $t", "നിങ്ങളുടെ സാന്നിധ്യവും ആശംസകളും ഞങ്ങൾക്ക് വലിയ സന്തോഷമാണ്.", "📍 ഏവരെയും സ്വാഗതം ചെയ്യുന്നു!", "#ശുഭചടങ്ങ് #ക്ഷണം")
            )
        }
    }

    private fun punjabiVariants(topic: String, hasTopic: Boolean, tone: AiTone): List<CopyVariant> {
        val t = if (hasTopic) topic else "ਸ਼ੁਭ ਦਿਨ"
        return when (tone) {
            AiTone.FESTIVE -> listOf(
                CopyVariant("🪔 $t — ਲੱਖ-ਲੱਖ ਵਧਾਈਆਂ!", "ਇਹ ਖੁਸ਼ੀਆਂ ਭਰਿਆ ਦਿਨ ਤੁਹਾਡੇ ਘਰ ਵਿੱਚ ਸੁੱਖ, ਸ਼ਾਂਤੀ ਅਤੇ ਬਰਕਤਾਂ ਲੈ ਕੇ ਆਵੇ।", "✨ ਸਭ ਨੂੰ ਪਿਆਰ ਭਰੀਆਂ ਵਧਾਈਆਂ!", "#ਪੰਜਾਬੀ #ਵਧਾਈਆਂ #ਤਿਉਹਾਰ"),
                CopyVariant("🌸 ਰੌਣਕਾਂ ਭਰਿਆ $t!", "ਪਿਆਰ, ਸਾਂਝ ਅਤੇ ਚੜ੍ਹਦੀ ਕਲਾ ਨਾਲ ਹਰ ਪਲ ਨੂੰ ਖੁਸ਼ਹਾਲ ਬਣਾਓ।", "💛 ਪਰਿਵਾਰ ਸਮੇਤ ਖੁਸ਼ੀਆਂ ਮਨਾਓ!", "#ਖੁਸ਼ੀਆਂ #ਉਤਸਵਭਾਸ਼ਾ"),
                CopyVariant("✨ ਸ਼ੁਭ $t ਦੀਆਂ ਮੁਬਾਰਕਾਂ", "ਨਵੀਆਂ ਉਮੀਦਾਂ ਅਤੇ ਤੰਦਰੁਸਤੀ ਸਦਾ ਤੁਹਾਡੇ ਅੰਗ-ਸੰਗ ਰਹਿਣ।", "🙏 ਦਿਲੀ ਸ਼ੁਭਕਾਮਨਾਵਾਂ!", "#ਸ਼ੁਭਕਾਮਨਾਵਾਂ #ਪੰਜਾਬ")
            )
            AiTone.PROMOTIONAL -> listOf(
                CopyVariant("🔥 $t — ਖਾਸ ਬਚਤ ਆਫ਼ਰ!", "ਵਧੀਆ ਕੁਆਲਿਟੀ, ਨਵੀਂ ਕਲੈਕਸ਼ਨ ਅਤੇ ਸ਼ਾਨਦਾਰ ਛੋਟ! ਅੱਜ ਹੀ ਪਧਾਰੋ।", "📞 ਆਰਡਰ ਲਈ ਹੁਣੇ ਕਾਲ ਕਰੋ!", "#ਆਫ਼ਰ #ਸੇਲ #ਪੰਜਾਬੀ"),
                CopyVariant("🏷️ ਵੱਡੀ ਸੇਲ: $t", "ਸੀਮਤ ਸਮੇਂ ਲਈ ਖਾਸ ਕੀਮਤਾਂ — ਪਰਿਵਾਰ ਸਮੇਤ ਖਰੀਦਦਾਰੀ ਦਾ ਲਾਭ ਉਠਾਓ।", "🛍️ ਸਾਡੀ ਦੁਕਾਨ 'ਤੇ ਜੀ ਆਇਆਂ ਨੂੰ!", "#ਛੋਟ #ਸ਼ਾਪਿੰਗ"),
                CopyVariant("⭐ ਗਾਹਕਾਂ ਲਈ ਤੋਹਫ਼ਾ: $t", "ਭਰੋਸੇਮੰਦ ਸੇਵਾ ਅਤੇ ਸਹੀ ਕੀਮਤ — ਅੱਜ ਹੀ ਸੰਪਰਕ ਕਰੋ।", "📍 ਪਤਾ ਹੇਠਾਂ ਦਿੱਤਾ ਹੈ।", "#ਵਪਾਰ #ਨਵਾਂਸਟਾਕ")
            )
            AiTone.FRIENDLY -> listOf(
                CopyVariant("☀️ $t — ਸੁਨਹਿਰੀ ਵਿਚਾਰ", "ਸਕਾਰਾਤਮਕ ਸੋਚ ਅਤੇ ਮਿੱਠੀ ਮੁਸਕਾਨ ਹਰ ਦਿਨ ਨੂੰ ਖੂਬਸੂਰਤ ਬਣਾਉਂਦੀ ਹੈ।", "🌼 ਤੁਹਾਡਾ ਦਿਨ ਸ਼ੁਭ ਹੋਵੇ!", "#ਸ਼ੁਭਸਵੇਰ #ਸੁਵਿਚਾਰ"),
                CopyVariant("💛 ਪਿਆਰ ਭਰਿਆ ਸੁਨੇਹਾ: $t", "ਸੱਚੀ ਮਿਹਨਤ ਅਤੇ ਹੌਸਲੇ ਨਾਲ ਹਰ ਮੰਜ਼ਿਲ ਸਰ ਹੋ ਜਾਂਦੀ ਹੈ।", "😊 ਹਮੇਸ਼ਾ ਖੁਸ਼ ਰਹੋ!", "#ਚੜ੍ਹਦੀਕਲਾ #ਪੰਜਾਬੀ"),
                CopyVariant("🌿 ਨਵਾਂ ਦਿਨ, ਨਵਾਂ ਜੋਸ਼: $t", "ਤੰਦਰੁਸਤੀ ਅਤੇ ਖੁਸ਼ਹਾਲੀ ਸਦਾ ਤੁਹਾਡੇ ਘਰ ਵਸੇ।", "✨ ਸ਼ੁਭਕਾਮਨਾਵਾਂ!", "#ਪ੍ਰੇਰਣਾ #ਉਤਸਵਭਾਸ਼ਾ")
            )
            AiTone.FORMAL -> listOf(
                CopyVariant("💌 ਪਿਆਰ ਭਰਿਆ ਸੱਦਾ: $t", "ਪਰਿਵਾਰ ਸਮੇਤ ਪਧਾਰਨ ਦੀ ਕਿਰਪਾਲਤਾ ਕਰਨੀ ਜੀ, ਤੁਹਾਡੀ ਮੌਜੂਦਗੀ ਸਾਡੇ ਲਈ ਮਾਣ ਹੋਵੇਗੀ।", "📌 ਸਮਾਂ ਅਤੇ ਸਥਾਨ ਹੇਠਾਂ ਦੇਖੋ।", "#ਸੱਦਾਪੱਤਰ #ਸਮਾਗਮ"),
                CopyVariant("📜 ਜ਼ਰੂਰੀ ਸੂਚਨਾ: $t", "ਸਾਰੇ ਸਤਿਕਾਰਯੋਗ ਮੈਂਬਰਾਂ ਨੂੰ ਸਮੇਂ ਸਿਰ ਪਹੁੰਚਣ ਦੀ ਬੇਨਤੀ ਕੀਤੀ ਜਾਂਦੀ ਹੈ।", "🙏 ਧੰਨਵਾਦ ਸਹਿਤ।", "#ਸੂਚਨਾ #ਮੀਟਿੰਗ"),
                CopyVariant("🙏 ਸਤਿਕਾਰ ਸਹਿਤ ਸੱਦਾ: $t", "ਸ਼ੁਭ ਮੌਕੇ 'ਤੇ ਆ ਕੇ ਅਸੀਸਾਂ ਦੇਣ ਦੀ ਕ੍ਰਿਪਾ ਕਰਨੀ ਜੀ।", "📍 ਜ਼ਰੂਰ ਪਧਾਰੋ!", "#ਸ਼ੁਭਕਾਰਜ #ਸੱਦਾ")
            )
        }
    }

    private fun odiaVariants(topic: String, hasTopic: Boolean, tone: AiTone): List<CopyVariant> {
        val t = if (hasTopic) topic else "ଶୁଭ ଅବସର"
        return when (tone) {
            AiTone.FESTIVE -> listOf(
                CopyVariant("🪔 $t — ହାର୍ଦ୍ଦିକ ଶୁଭେଚ୍ଛା!", "ଏହି ପବିତ୍ର ଅବସର ଆପଣଙ୍କ ପରିବାରରେ ସୁଖ, ଶାନ୍ତି ଓ ସମୃଦ୍ଧି ଆଣୁ।", "✨ ସମସ୍ତଙ୍କୁ ଅନେକ ଶୁଭେଚ୍ଛା!", "#ଓଡ଼ିଆ #ଶୁଭେଚ୍ଛା #ପର୍ବ"),
                CopyVariant("🌸 ଆନନ୍ଦର ପର୍ବ: $t", "ସ୍ନେହ, ଭାଇଚାରା ଓ ଉତ୍ସାହରେ ପ୍ରତିଟି ଦିନ ଉଜ୍ଜ୍ୱଳ ହେଉ।", "💛 ପରିବାର ସହ ଖୁସି ବାଣ୍ଟନ୍ତୁ!", "#ଉତ୍ସବ #ଉତ୍ସବଭାଷା"),
                CopyVariant("✨ ଶୁଭ $t ଅଭିନନ୍ଦନ", "ନୂଆ ଆଶା ଓ ଉତ୍ତମ ସ୍ୱାସ୍ଥ୍ୟ ସର୍ବଦା ଆପଣଙ୍କ ସାଥିରେ ରହୁ।", "🙏 ମଙ୍ଗଳ କାମନା!", "#ଶୁଭକାମନା #ଓଡ଼ିଶା")
            )
            AiTone.PROMOTIONAL -> listOf(
                CopyVariant("🔥 $t — ମହା ବଚତ୍ ଅଫର୍!", "ଉତ୍ତମ ଗୁଣବତ୍ତା, ନୂଆ କଲେକ୍ସନ୍ ଓ ଆକର୍ଷଣୀୟ ରିହାତି! ଆଜି ହିଁ ଆସନ୍ତୁ।", "📞 ବୁକିଂ ପାଇଁ ଏବେ କଲ୍ କରନ୍ତୁ!", "#ଅଫର୍ #ରିହାତି #ଓଡ଼ିଆ"),
                CopyVariant("🏷️ ପାର୍ବଣ ସେଲ୍: $t", "ସୀମିତ ସମୟ ପାଇଁ ବିଶେଷ ଦର — ପରିବାର ସହ କିଣାକିଣିର ଆନନ୍ଦ ନିଅନ୍ତୁ।", "🛍️ ଆମ ଦୋକାନକୁ ସ୍ୱାଗତ!", "#ସେଲ୍ #ଶପିଂ"),
                CopyVariant("⭐ ଗ୍ରାହକଙ୍କ ପାଇଁ: $t", "ବିଶ୍ୱସ୍ତ ସେବା ଓ ସୁଲଭ ମୂଲ୍ୟ — ଆଜି ହିଁ ଯୋଗାଯୋଗ କରନ୍ତୁ।", "📍 ଠିକଣା ତଳେ ଦେଖନ୍ତୁ।", "#ବ୍ୟବସାୟ #ନୂଆଷ୍ଟକ୍")
            )
            AiTone.FRIENDLY -> listOf(
                CopyVariant("☀️ $t — ସୁନ୍ଦର ସୁବିଚାର", "ସକାରାତ୍ମକ ଚିନ୍ତା ଓ ହସଖୁସି ମନ ପ୍ରତିଟି ଦିନକୁ ସୁନ୍ଦର କରିଥାଏ।", "🌼 ଆପଣଙ୍କ ଦିନ ମଙ୍ଗଳମୟ ହେଉ!", "#ସୁପ୍ରଭାତ #ସୁବିଚାର"),
                CopyVariant("💛 ସ୍ନେହପୂର୍ଣ୍ଣ ବାର୍ତ୍ତା: $t", "ନିଷ୍ଠା ଓ ପରିଶ୍ରମ ଦ୍ୱାରା ପ୍ରତିଟି ଲକ୍ଷ୍ୟ ହାସଲ ହୋଇପାରେ।", "😊 ସଦା ଖୁସିରେ ରୁହନ୍ତୁ!", "#ପ୍ରେରଣା #ଓଡ଼ିଆ"),
                CopyVariant("🌿 ନୂଆ ଉତ୍ସାହ: $t", "ସୁସ୍ଥ ଜୀବନ ଓ ଶାନ୍ତି ସର୍ବଦା ଆପଣଙ୍କ ସହ ରହୁ।", "✨ ଶୁଭ ଦିନ!", "#ଶୁଭକାମନା #ଉତ୍ସବଭାଷା")
            )
            AiTone.FORMAL -> listOf(
                CopyVariant("💌 ସାଦର ନିମନ୍ତ୍ରଣ: $t", "ସପରିବାର ଯୋଗଦେଇ ଆମର ଏହି ଶୁଭ କାର୍ଯ୍ୟକ୍ରମକୁ ସଫଳ କରିବାକୁ ଅନୁରୋଧ।", "📌 ସମୟ ଓ ସ୍ଥାନ ତଳେ ଦେଖନ୍ତୁ।", "#ନିମନ୍ତ୍ରଣ #ଉତ୍ସବ"),
                CopyVariant("📜 ଆବଶ୍ୟକ ସୂଚନା: $t", "ସମସ୍ତ ସମ୍ମାନିତ ସଦସ୍ୟଙ୍କୁ ସମୟାନୁଯାୟୀ ଉପସ୍ଥିତ ରହିବାକୁ ଅନୁରୋଧ।", "🙏 ଧନ୍ୟବାଦ।", "#ସୂଚନା #ବୈଠକ"),
                CopyVariant("🙏 ବିନମ୍ର ଆମନ୍ତ୍ରଣ: $t", "ଆପଣଙ୍କ ଶୁଭ ଉପସ୍ଥିତି ଓ ଆଶୀର୍ବାଦ ଆମ ପାଇଁ ଅତ୍ୟନ୍ତ ଆନନ୍ଦଦାୟକ ହେବ।", "📍 ନିଶ୍ଚୟ ଆସନ୍ତୁ!", "#ଶୁଭକାର୍ଯ୍ୟ #ନିମନ୍ତ୍ରଣ")
            )
        }
    }

    private fun assameseVariants(topic: String, hasTopic: Boolean, tone: AiTone): List<CopyVariant> {
        val t = if (hasTopic) topic else "শুভ দিন"
        return when (tone) {
            AiTone.FESTIVE -> listOf(
                CopyVariant("🪔 $t — আন্তৰিক শুভেচ্ছা!", "এই পৱিত্ৰ ক্ষণে আপোনাৰ পৰিয়াললৈ সুখ, শান্তি আৰু সমৃদ্ধি কঢ়িয়াই আনক।", "✨ সকলোলৈকে বহুত শুভেচ্ছা!", "#অসমীয়া #শুভেচ্ছা #উৎসৱ"),
                CopyVariant("🌸 আনন্দৰ উৎসৱ: $t", "মৰম, সম্প্ৰীতি আৰু হাঁহিৰে প্ৰতিটো দিন উজ্জ্বল হৈ উঠক।", "💛 পৰিয়ালৰ সৈতে আনন্দ উদযাপন কৰক!", "#আনন্দ #উৎসৱভাষা"),
                CopyVariant("✨ শুভ $t ওলগ", "নতুন আশা আৰু সুস্বাস্থ্য সদায় আপোনাৰ সংগী হওক।", "🙏 মংগল কামনা!", "#শুভকামনা #অসম")
            )
            AiTone.PROMOTIONAL -> listOf(
                CopyVariant("🔥 $t — বিশেষ ৰেহাই!", "উন্নত মানদণ্ড, নতুন সংগ্ৰহ আৰু আকৰ্ষণীয় মূল্য হ্ৰাস! আজিই আহক।", "📞 অৰ্ডাৰৰ বাবে এতিয়াই ফোন কৰক!", "#অফাৰ #ৰেহাই #অসমীয়া"),
                CopyVariant("🏷️ উৎসৱ চেল: $t", "সীমিত সময়ৰ বাবে বিশেষ মূল্য — পৰিয়ালৰ সৈতে বজাৰ কৰাৰ আনন্দ লওক।", "🛍️ আমাৰ দোকানলৈ স্বাগতম!", "#চেল #বজাৰ"),
                CopyVariant("⭐ গ্ৰাহকৰ বাবে: $t", "বিশ্বাসযোগ্য সেৱা আৰু সুলভ দাম — আজিই যোগাযোগ কৰক।", "📍 ঠিকনা তলত চাওক।", "#ব্যৱসায় #নতুনষ্টক")
            )
            AiTone.FRIENDLY -> listOf(
                CopyVariant("☀️ $t — সুন্দৰ চিন্তা", "ইতিবাচক মন আৰু মিঠা হাঁহিয়ে প্ৰতিটো দিনকে ধুনীয়া কৰি তোলে।", "🌼 আপোনাৰ দিনটো শুভ হওক!", "#সুপ্ৰভাত #সুবচন"),
                CopyVariant("💛 মৰমৰ বাৰ্তা: $t", "নিষ্ঠা আৰু পৰিশ্ৰমে সকলো সপোন বাস্তৱত ৰূপান্তৰ কৰে।", "😊 সদায় সুখী হৈ থাকক!", "#প্ৰেৰণা #অসমীয়া"),
                CopyVariant("🌿 নতুন উৎসাহ: $t", "সুস্বাস্থ্য আৰু শান্তি সদায় আপোনাৰ জীৱনত বিৰাজ কৰক।", "✨ শুভ দিন!", "#শুভকামনা #উৎসৱভাষা")
            )
            AiTone.FORMAL -> listOf(
                CopyVariant("💌 সাদৰ নিমন্ত্ৰণ: $t", "সপৰিয়ালে উপস্থিত থাকি আমাৰ এই শুভ অনুষ্ঠানৰ শোভা বঢ়াবলৈ অনুৰোধ জনালোঁ।", "📌 সময় আৰু স্থান তলত চাওক।", "#নিমন্ত্ৰণ #অনুষ্ঠান"),
                CopyVariant("📜 গুৰুত্বপূৰ্ণ জাননী: $t", "সন্মানীয় সকলো সদস্যক সময়মতে উপস্থিত থাকিবলৈ বিনম্ৰ অনুৰোধ জনোৱা হ’ল।", "🙏 ধন্যবাদ।", "#জাননী #সভা"),
                CopyVariant("🙏 বিনম্ৰ আমন্ত্ৰণ: $t", "আপোনাৰ উপস্থিতি আৰু আশীৰ্বাদ আমাৰ বাবে অতি মূল্যৱান।", "📍 অনুগ্ৰহ কৰি আহিব!", "#শুভঅনুষ্ঠান #নিমন্ত্ৰণ")
            )
        }
    }
}
