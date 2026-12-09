package com.example.data

import com.example.model.GalleryFilterCategory
import com.example.model.LocalizedTemplateCopy
import com.example.model.PosterAspectRatio
import com.example.model.PosterBackdropStyle
import com.example.model.PosterTemplate
import com.example.model.StudioLanguage
import com.example.model.TemplateCategory

internal object CelebrationAndBhaktiPack {

    private fun localizedAll(
        hi: LocalizedTemplateCopy,
        en: LocalizedTemplateCopy,
        mr: LocalizedTemplateCopy? = null,
        bn: LocalizedTemplateCopy? = null,
        ta: LocalizedTemplateCopy? = null,
        te: LocalizedTemplateCopy? = null,
        gu: LocalizedTemplateCopy? = null,
        kn: LocalizedTemplateCopy? = null,
        ml: LocalizedTemplateCopy? = null,
        pa: LocalizedTemplateCopy? = null,
        orLang: LocalizedTemplateCopy? = null,
        asLang: LocalizedTemplateCopy? = null
    ): Map<StudioLanguage, LocalizedTemplateCopy> = buildMap {
        put(StudioLanguage.HINDI, hi)
        put(StudioLanguage.ENGLISH, en)
        mr?.let { put(StudioLanguage.MARATHI, it) }
        bn?.let { put(StudioLanguage.BENGALI, it) }
        ta?.let { put(StudioLanguage.TAMIL, it) }
        te?.let { put(StudioLanguage.TELUGU, it) }
        gu?.let { put(StudioLanguage.GUJARATI, it) }
        kn?.let { put(StudioLanguage.KANNADA, it) }
        ml?.let { put(StudioLanguage.MALAYALAM, it) }
        pa?.let { put(StudioLanguage.PUNJABI, it) }
        orLang?.let { put(StudioLanguage.ODIA, it) }
        asLang?.let { put(StudioLanguage.ASSAMESE, it) }
    }

    val list: List<PosterTemplate> = listOf(
        // ================= INVITATIONS (6 new high-demand invitations) =================

        // 1. Engagement / Ring Ceremony Invite
        PosterTemplate(
            id = "engagement_ring_invite",
            category = TemplateCategory.INVITATIONS,
            emoji = "💍",
            defaultThemeId = "velvet_crimson",
            defaultBackdrop = PosterBackdropStyle.MANDALA_FRAME,
            galleryTags = setOf(GalleryFilterCategory.INVITATIONS, GalleryFilterCategory.SOCIAL_POSTS),
            searchKeywords = "engagement sagai ring ceremony tilak roka invitation bulava",
            copies = localizedAll(
                hi = LocalizedTemplateCopy("💍 सगाई / इंगेजमेंट निमंत्रण", "शुभ सगाई समारोह — सपरिवार पधारने का स्नेहभरा न्योता", "दो दिलों व दो परिवारों के मधुर मिलन पर आपका आशीर्वाद व उपस्थिति हमारे लिए अनमोल है।", "शर्मा एवं गुप्ता परिवार", "+91 98765 43210", "शनिवार • सायं 6 बजे • रॉयल पैलेस"),
                en = LocalizedTemplateCopy("💍 Engagement Invite", "Ring Ceremony & Celebration — Save the Date", "Join our families as we exchange rings and celebrate love, joy, and new beginnings.", "Sharma & Gupta Family", "+91 98765 43210", "Saturday • 6:00 PM • Royal Palace"),
                mr = LocalizedTemplateCopy("💍 साखरपुडा निमंत्रण", "शुभ साखरपुडा सोहळा — सहकुटुंब आग्रहाचे निमंत्रण", "दोन मनांच्या आणि कुटुंबांच्या या आनंदाच्या क्षणी आपले आशीर्वाद हवेत.", "शर्मा व गुप्ता परिवार", "+91 98765 43210", "शनिवार • सायंकाळी ६ वा. • रॉयल पॅलेस"),
                gu = LocalizedTemplateCopy("💍 સગાઈ નિમંત્રણ", "શુભ સગાઈ પ્રસંગ — સહપરિવાર પધારશો", "આ શુભ પ્રસંગે આપની સ્નેહભરી ઉપસ્થિતિ અને આશીર્વાદની અપેક્ષા છે.", "શર્મા અને ગુપ્તા પરિવાર", "+91 98765 43210", "શનિવાર • સાંજે 6 વાગ્યે • રોયલ પેલેસ")
            )
        ),

        // 2. Wedding Haldi, Sangeet & Baraat Invite
        PosterTemplate(
            id = "wedding_haldi_sangeet",
            category = TemplateCategory.INVITATIONS,
            emoji = "🎊",
            defaultThemeId = "marigold_saffron",
            defaultBackdrop = PosterBackdropStyle.FESTIVE_BANNER,
            galleryTags = setOf(GalleryFilterCategory.INVITATIONS),
            searchKeywords = "wedding haldi mehndi sangeet baraat reception shadi bulava",
            copies = localizedAll(
                hi = LocalizedTemplateCopy("🎊 हल्दी • मेहंदी • संगीत", "मंगल उत्सव व संगीत संध्या — सस्नेह आमंत्रण", "हल्दी के रंग, ढोल की थाप और अपनों के संग खुशियों की रात — ज़रूर पधारें!", "सिंह एवं चौहान परिवार", "+91 98765 43210", "हल्दी सुबह 11 बजे • संगीत शाम 7 बजे"),
                en = LocalizedTemplateCopy("🎊 Haldi & Sangeet", "Wedding Celebrations — Haldi, Sangeet & Feast", "Dress in festive yellow & join us for music, dance, rituals, and family blessings.", "Singh & Chauhan Family", "+91 98765 43210", "Haldi 11 AM • Sangeet 7 PM"),
                mr = LocalizedTemplateCopy("🎊 हळद आणि संगीत", "हळद, मेहंदी व संगीत सोहळा — सस्नेह निमंत्रण", "सूर, ताल आणि हळदीच्या रंगात न्हालेल्या या मंगल सोहळ्यात नक्की या!", "सिंह व चव्हाण परिवार", "+91 98765 43210", "हळद सकाळी ११ वा. • संगीत रात्री ७ वा."),
                pa = LocalizedTemplateCopy("🎊 ਹਲਦੀ ਤੇ ਸੰਗੀਤ", "ਜਾਗੋ, ਹਲਦੀ ਤੇ ਸੰਗੀਤ ਸਮਾਗਮ — ਪਿਆਰ ਭਰਿਆ ਸੱਦਾ", "ਢੋਲ ਦੇ ਡਗੇ ਅਤੇ ਖੁਸ਼ੀਆਂ ਭਰੀ ਸ਼ਾਮ ਵਿੱਚ ਪਰਿਵਾਰ ਸਮੇਤ ਜ਼ਰੂਰ ਪਧਾਰੋ!", "ਸਿੰਘ ਅਤੇ ਚੌਹਾਨ ਪਰਿવાર", "+91 98765 43210", "ਹਲਦੀ ਸਵੇਰੇ 11 • ਸੰਗੀਤ ਸ਼ਾਮ 7 ਵਜੇ")
            )
        ),

        // 3. Wedding Anniversary Party Invite
        PosterTemplate(
            id = "anniversary_party_invite",
            category = TemplateCategory.INVITATIONS,
            emoji = "🥂",
            defaultThemeId = "gulal_rose",
            defaultBackdrop = PosterBackdropStyle.MANDALA_FRAME,
            galleryTags = setOf(GalleryFilterCategory.INVITATIONS, GalleryFilterCategory.DAILY_WISHES),
            searchKeywords = "anniversary salgirah party celebration dinner invitation silver golden jubilee",
            copies = localizedAll(
                hi = LocalizedTemplateCopy("🥂 सालगिरह उत्सव निमंत्रण", "शादी की सालगिरह — स्नेहभोज में सपरिवार आमंत्रण", "साथ निभाए वर्षों की मधुर यादों का जश्न अपनों के साथ मनाने के लिए ज़रूर पधारें।", "मिश्रा परिवार", "+91 98765 43210", "रविवार • रात्रि 7:30 बजे • गोल्डन लॉन"),
                en = LocalizedTemplateCopy("🥂 Anniversary Invite", "Celebrating Years of Love — Dinner Invitation", "Join us to toast cherished memories, laughter, and many more blessed years together!", "Mishra Family", "+91 98765 43210", "Sunday • 7:30 PM • Golden Lawn"),
                mr = LocalizedTemplateCopy("🥂 लग्नाचा वाढदिवस", "सालगिरह सोहळा व स्नेहभोजन — निमंत्रण", "प्रेम आणि विश्वासाच्या या सुंदर प्रवासाचा आनंद साजरा करण्यासाठी नक्की या!", "मिश्रा परिवार", "+91 98765 43210", "रविवार • रात्री ७:३० वा. • गोल्डन लॉन"),
                gu = LocalizedTemplateCopy("🥂 વર્ષગાંઠ આમંત્રણ", "લગ્નની વર્ષગાંઠ — સ્નેહભોજન નિમંત્રણ", "સાથ અને સ્નેહના આ પાવન પ્રસંગની ઉજવણીમાં પરિવાર સહિત પધારશો.", "મિશ્રા પરિવાર", "+91 98765 43210", "રવિવાર • રાત્રે 7:30 • ગોલ્ડન લોન")
            )
        ),

        // 4. Birthday Party Invite
        PosterTemplate(
            id = "birthday_party_invite",
            category = TemplateCategory.INVITATIONS,
            emoji = "🎂",
            defaultThemeId = "turquoise_festive",
            defaultBackdrop = PosterBackdropStyle.FESTIVE_BANNER,
            galleryTags = setOf(GalleryFilterCategory.INVITATIONS, GalleryFilterCategory.DAILY_WISHES),
            searchKeywords = "birthday party kids invite celebration cake bash janamdin",
            copies = localizedAll(
                hi = LocalizedTemplateCopy("🎂 जन्मदिन पार्टी निमंत्रण", "केक, मस्ती और खुशियों की शाम — सपरिवार आएं!", "हमारी लाडली/लाडले के जन्मदिन पर आपकी मौजूदगी और आशीर्वाद पार्टी को खास बनाएगी।", "तिवारी परिवार", "+91 98765 43210", "शाम 6 बजे • केक कटिंग व डिनर"),
                en = LocalizedTemplateCopy("🎂 Birthday Party Invite", "You're Invited for Cake, Music & Joy!", "Come celebrate a joyful birthday evening filled with laughter, games, and festive dinner.", "Tiwari Family", "+91 98765 43210", "6:00 PM • Cake Cutting & Dinner"),
                mr = LocalizedTemplateCopy("🎂 वाढदिवस पार्टी निमंत्रण", "केक, आनंद आणि मैफिल — नक्की या!", "वाढदिवसाच्या या आनंद सोहळ्यात तुमच्या शुभेच्छांनी रंगत येईल.", "तिवारी परिवार", "+91 98765 43210", "सायंकाळी ६ वा. • केक आणि स्नेहभोजन")
            )
        ),

        // 5. Namkaran / Mundan Ceremony Invite
        PosterTemplate(
            id = "namkaran_mundan_invite",
            category = TemplateCategory.INVITATIONS,
            emoji = "👶",
            defaultThemeId = "ivory_temple",
            defaultBackdrop = PosterBackdropStyle.MANDALA_FRAME,
            galleryTags = setOf(GalleryFilterCategory.INVITATIONS),
            searchKeywords = "namkaran mundan baby naming ceremony annaprashan sanskar invite",
            copies = localizedAll(
                hi = LocalizedTemplateCopy("👶 नामकरण व मुंडन संस्कार", "नन्हें मेहमान के नामकरण व आशीर्वाद समारोह में पधारें", "घर में आई नई खुशियों को आपका स्नेह और शुभाशीष दिलाने के लिए सस्नेह निमंत्रण।", "यादव परिवार", "+91 98765 43210", "सुबह 11 बजे पूजा • दोपहर 1 बजे भोज"),
                en = LocalizedTemplateCopy("👶 Naming Ceremony Invite", "Namkaran & Blessing Ceremony — Join With Family", "Shower your love and warm blessings on our little bundle of joy at this auspicious ceremony.", "Yadav Family", "+91 98765 43210", "11:00 AM Puja • 1:00 PM Lunch")
            )
        ),

        // 6. Satyanarayan Katha / Bhandara Invite
        PosterTemplate(
            id = "satyanarayan_katha_invite",
            category = TemplateCategory.INVITATIONS,
            emoji = "🙏",
            defaultThemeId = "kumkum_gold",
            defaultBackdrop = PosterBackdropStyle.MANDALA_FRAME,
            galleryTags = setOf(GalleryFilterCategory.INVITATIONS, GalleryFilterCategory.FESTIVALS),
            searchKeywords = "satyanarayan katha puja bhandara prasad bhajan kirtan invite",
            copies = localizedAll(
                hi = LocalizedTemplateCopy("🙏 पावन कथा व प्रसाद", "श्री सत्यनारायण कथा एवं महाप्रसाद — सादर आमंत्रण", "ईश्वर की कृपा व भक्ति भाव से सजे इस पावन आयोजन में सपरिवार पधारकर प्रसाद ग्रहण करें।", "पांडेय परिवार", "+91 98765 43210", "सायं 4 बजे कथा • 7 बजे महाप्रसाद"),
                en = LocalizedTemplateCopy("🙏 Sacred Katha & Prasad", "Satyanarayan Puja, Bhajan & Prasad Invite", "Seeking your auspicious presence with family for evening Katha, Aarti, and festive Prasad.", "Pandey Family", "+91 98765 43210", "4:00 PM Katha • 7:00 PM Prasad")
            )
        ),

        // ================= GREETINGS, BHAKTI & QUOTES (8 new daily templates) =================

        // 7. Mahadev Bhakti Monday / Morning
        PosterTemplate(
            id = "mahadev_bhakti_morning",
            category = TemplateCategory.GREETINGS,
            emoji = "🔱",
            defaultThemeId = "midnight_diya",
            defaultBackdrop = PosterBackdropStyle.MANDALA_FRAME,
            galleryTags = setOf(GalleryFilterCategory.DAILY_WISHES, GalleryFilterCategory.QUOTES, GalleryFilterCategory.SOCIAL_POSTS),
            searchKeywords = "mahadev shiv bholenath om namah shivay somwar monday bhakti",
            copies = localizedAll(
                hi = LocalizedTemplateCopy("🔱 हर हर महादेव", "ॐ नमः शिवाय — भोलेनाथ की कृपा सदैव बनी रहे", "बाबा महाकाल आपके हर कष्ट दूर करें और परिवार को सुख, शांति व असीम शक्ति प्रदान करें।", "भक्ति संगम", "", "शुभ सोमवार • जय श्री महाकाल"),
                en = LocalizedTemplateCopy("🔱 Har Har Mahadev", "Om Namah Shivaya — Divine Peace & Strength", "May Lord Shiva calm every storm in your life and fill your home with grace and courage.", "Bhakti Sangam", "", "Blessed Day • Stay Protected")
            )
        ),

        // 8. Krishna Bhakti Morning
        PosterTemplate(
            id = "krishna_bhakti_wish",
            category = TemplateCategory.GREETINGS,
            emoji = "🦚",
            defaultThemeId = "peacock_teal",
            defaultBackdrop = PosterBackdropStyle.MANDALA_FRAME,
            galleryTags = setOf(GalleryFilterCategory.DAILY_WISHES, GalleryFilterCategory.QUOTES, GalleryFilterCategory.SOCIAL_POSTS),
            searchKeywords = "krishna radhe govind bhakti geeta morning wish",
            copies = localizedAll(
                hi = LocalizedTemplateCopy("🦚 जय श्री कृष्ण", "राधे-राधे! श्रीकृष्ण की मधुर बांसुरी सी सुखमय हो हर सुबह", "कर्म करते जाओ, सच्चाई से जुड़े रहो — कान्हा हर कदम पर आपका साथ निभाएंगे।", "कृष्ण भक्ति", "", "शुभ दिन • राधे कृष्णा"),
                en = LocalizedTemplateCopy("🦚 Jai Shree Krishna", "Radhe Radhe — Harmony, Grace & Joy", "Walk with faith, do your duty joyfully, and trust Lord Krishna to guide every step.", "Krishna Bhakti", "", "Peaceful Morning • Radhe Radhe")
            )
        ),

        // 9. Hanuman Mangalwar Wish
        PosterTemplate(
            id = "hanuman_mangalwar_wish",
            category = TemplateCategory.GREETINGS,
            emoji = "🚩",
            defaultThemeId = "marigold_saffron",
            defaultBackdrop = PosterBackdropStyle.FESTIVE_BANNER,
            galleryTags = setOf(GalleryFilterCategory.DAILY_WISHES, GalleryFilterCategory.SOCIAL_POSTS),
            searchKeywords = "hanuman bajrangbali mangalwar shaniwar tuesday bhakti jai shree ram",
            copies = localizedAll(
                hi = LocalizedTemplateCopy("🚩 जय बजरंगबली", "जय श्री राम — संकट मोचन हनुमान जी सब मंगल करें", "बजरंगबली का नाम लेते ही हर डर और बाधा दूर हो जाती है। आपका दिन मंगलमय हो!", "राम भक्त मंच", "", "शुभ मंगलवार व शनिवार"),
                en = LocalizedTemplateCopy("🚩 Jai Bajrangbali", "Fearless Faith & Strength — Jai Shree Ram", "With Lord Hanuman's grace, step forward boldly and turn every obstacle into victory.", "Devotional Wishes", "", "Blessed Tuesday")
            )
        ),

        // 10. Ganesh Budhwar Wish
        PosterTemplate(
            id = "ganesh_budhwar_wish",
            category = TemplateCategory.GREETINGS,
            emoji = "🪔",
            defaultThemeId = "kumkum_gold",
            defaultBackdrop = PosterBackdropStyle.MANDALA_FRAME,
            galleryTags = setOf(GalleryFilterCategory.DAILY_WISHES, GalleryFilterCategory.SOCIAL_POSTS),
            searchKeywords = "ganesh ganpati bappa budhwar shubh labh morning business start",
            copies = localizedAll(
                hi = LocalizedTemplateCopy("🪔 श्री गणेशाय नमः", "विघ्नहर्ता श्री गणेश हर नए काम में सफलता दें", "शुभ-लाभ व रिद्धि-सिद्धि आपके व्यापार और घर में सदा निवास करें। गणपति बप्पा मोरया!", "शुभचिंतक", "", "शुभ बुधवार • शुभ आरंभ"),
                en = LocalizedTemplateCopy("🪔 Shree Ganeshaya Namah", "Auspicious Beginnings & Wisdom Always", "May Lord Ganesha clear every path and bless your work and home with prosperity.", "Warm Wishes", "", "Ganpati Bappa Morya")
            )
        ),

        // 11. Wedding Anniversary Romantic Wish
        PosterTemplate(
            id = "anniversary_romantic_wish",
            category = TemplateCategory.GREETINGS,
            emoji = "💕",
            defaultThemeId = "velvet_crimson",
            defaultBackdrop = PosterBackdropStyle.MANDALA_FRAME,
            galleryTags = setOf(GalleryFilterCategory.DAILY_WISHES, GalleryFilterCategory.GREETINGS, GalleryFilterCategory.SOCIAL_POSTS),
            searchKeywords = "wedding anniversary wish salgirah couple love blessings",
            copies = localizedAll(
                hi = LocalizedTemplateCopy("💕 सालगिरह मुबारक", "शादी की सालगिरह की अनंत शुभकामनाएं!", "आप दोनों की प्यारी जोड़ी यूं ही जन्म-जन्म तक मुस्कान, विश्वास और स्नेह से सजी रहे।", "सस्नेह शुभकामनाएं", "", "सदा खुशहाल जोड़ी"),
                en = LocalizedTemplateCopy("💕 Happy Anniversary", "Celebrating Endless Love & Togetherness!", "Wishing the wonderful couple another year filled with laughter, warmth, and cherished memories.", "Warmest Wishes", "", "Blessed Together Forever"),
                mr = LocalizedTemplateCopy("💕 लग्नाचा वाढदिवस", "लग्नाच्या वाढदिवसाच्या लक्ष लक्ष शुभेच्छा!", "तुमच्या संसारातील प्रेम, विश्वास आणि आनंद सदैव बहरत राहो हीच सदिच्छा.", "मनःपूर्वक शुभेच्छा", "", "सदैव सुखी राहा"),
                gu = LocalizedTemplateCopy("💕 શુભ વર્ષગાંઠ", "લગ્નની વર્ષગાંઠની ખૂબ ખૂબ શુભેચ્છાઓ!", "આપની સુંદર જોડી જીવનભર સ્નેહ, સુખ અને સમૃದ್ಧિથી મહેકતી રહે.", "હાર્દિક શુભેચ્છા", "", "સદા ખુશહાલ રહો")
            )
        ),

        // 12. Business & Life Suvichar Quote
        PosterTemplate(
            id = "business_suvichar_quote",
            category = TemplateCategory.GREETINGS,
            emoji = "💡",
            defaultThemeId = "emerald_gold",
            defaultBackdrop = PosterBackdropStyle.MINIMAL_BORDER,
            galleryTags = setOf(GalleryFilterCategory.QUOTES, GalleryFilterCategory.BUSINESS, GalleryFilterCategory.SOCIAL_POSTS),
            searchKeywords = "business quote chanakya success motivation karma entrepreneurship",
            copies = localizedAll(
                hi = LocalizedTemplateCopy("💡 व्यापार व जीवन सूत्र", "ग्राहक का विश्वास ही सबसे बड़ी कमाई है", "मीठी वाणी, ईमानदार काम और समय की कद्र — यही तीनों किसी भी व्यापार को शिखर पर ले जाते हैं।", "सफलता मंत्र", "", "हर दिन कुछ नया सीखें"),
                en = LocalizedTemplateCopy("💡 Success Mantra", "Customer Trust Is Your Greatest Asset", "Honest quality, warm service, and consistency quietly build brands that last for generations.", "Daily Growth Quote", "", "Grow With Integrity")
            )
        ),

        // 13. Shradhanjali / Condolence Tribute
        PosterTemplate(
            id = "shradhanjali_tribute",
            category = TemplateCategory.GREETINGS,
            emoji = "🕊️",
            defaultThemeId = "ivory_temple",
            defaultBackdrop = PosterBackdropStyle.MINIMAL_BORDER,
            galleryTags = setOf(GalleryFilterCategory.GREETINGS, GalleryFilterCategory.SOCIAL_POSTS),
            searchKeywords = "shradhanjali tribute punyatithi rip condolence",
            copies = localizedAll(
                hi = LocalizedTemplateCopy("🕊️ विनम्र श्रद्धांजलि", "भावपूर्ण स्मरण एवं विनम्र श्रद्धांजलि", "ईश्वर दिवंगत आत्मा को अपने श्रीचरणों में स्थान दें और शोकाकुल परिवार को संबल प्रदान करें। ॐ शांति।", "शोकाकुल परिवार", "", "भावभीनी श्रद्धांजलि"),
                en = LocalizedTemplateCopy("🕊️ Humble Tribute", "In Loving Memory & Heartfelt Tribute", "May the departed noble soul rest in eternal peace and may loved ones find strength and solace.", "With Deepest Prayers", "", "Om Shanti • Forever Remembered")
            )
        ),

        // 14. Congratulations / Achievement Wish
        PosterTemplate(
            id = "congratulations_success",
            category = TemplateCategory.GREETINGS,
            emoji = "🎉",
            defaultThemeId = "turquoise_festive",
            defaultBackdrop = PosterBackdropStyle.FESTIVE_BANNER,
            galleryTags = setOf(GalleryFilterCategory.DAILY_WISHES, GalleryFilterCategory.GREETINGS, GalleryFilterCategory.SOCIAL_POSTS),
            searchKeywords = "congratulations badhai success promotion result exam new car home",
            copies = localizedAll(
                hi = LocalizedTemplateCopy("🎉 हार्दिक बधाई", "शानदार सफलता पर कोटि-कोटि बधाई व शुभकामनाएं!", "आपकी मेहनत और लगन ने आज यह स्वर्णिम मुकाम हासिल किया है — आगे भी यूं ही चमकते रहें!", "हार्दिक शुभकामनाएं", "", "उज्ज्वल भविष्य की कामना"),
                en = LocalizedTemplateCopy("🎉 Congratulations!", "Heartfelt Congrats on Your Big Achievement!", "Your dedication and hard work truly paid off — wishing you endless milestones ahead!", "Warmest Regards", "", "Proud & Celebratory")
            )
        )
    )
}
