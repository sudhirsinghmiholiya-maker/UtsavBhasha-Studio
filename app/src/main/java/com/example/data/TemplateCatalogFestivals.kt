package com.example.data

import com.example.model.LocalizedTemplateCopy
import com.example.model.PosterBackdropStyle
import com.example.model.PosterTemplate
import com.example.model.StudioLanguage
import com.example.model.TemplateCategory

internal object FestivalTemplates {
    val list: List<PosterTemplate> = listOf(
        PosterTemplate(
            id = "diwali",
            category = TemplateCategory.FESTIVALS,
            emoji = "🪔",
            defaultThemeId = "kumkum_gold",
            defaultBackdrop = PosterBackdropStyle.FESTIVE_BANNER,
            copies = mapOf(
                StudioLanguage.HINDI to LocalizedTemplateCopy(
                    badge = "शुभ दीपावली",
                    title = "दीपावली की हार्दिक शुभकामनाएं",
                    message = "माँ लक्ष्मी और भगवान गणेश की कृपा से आपका घर सुख, शांति और समृद्धि के दीपों से जगमगाए।",
                    defaultName = "श्री गणेश ज्वैलर्स",
                    defaultPhone = "+91 98765 43210",
                    defaultAddress = "सदर बाज़ार, मुख्य रोड"
                ),
                StudioLanguage.ENGLISH to LocalizedTemplateCopy(
                    badge = "Happy Diwali",
                    title = "Festival of Lights Wishes",
                    message = "May the warm glow of diyas bring endless happiness, prosperity, and harmony to your home.",
                    defaultName = "Shree Ganesh Jewellers",
                    defaultPhone = "+91 98765 43210",
                    defaultAddress = "Main Market Road"
                ),
                StudioLanguage.MARATHI to LocalizedTemplateCopy(
                    badge = "शुभ दीपावली",
                    title = "दिवाळीच्या मंगलमय शुभेच्छा",
                    message = "हा दीपोत्सव आपल्या जीवनात सुख, समृद्धी, उत्तम आरोग्य आणि आनंदाचा प्रकाश घेऊन येवो.",
                    defaultName = "महालक्ष्मी एंटरप्रायझेस",
                    defaultPhone = "+91 98765 43210",
                    defaultAddress = "शिवाजी चौक, मुख्य बाजारपेठ"
                ),
                StudioLanguage.BENGALI to LocalizedTemplateCopy(
                    badge = "শুভ দীপাবলি",
                    title = "দীপাবলির প্রীতি ও শুভেচ্ছা",
                    message = "আলোর উৎসব আপনার ও আপনার পরিবারের জীবনে আনন্দ, শান্তি ও সমৃদ্ধি বয়ে আনুক।",
                    defaultName = "শ্রী দুর্গা বস্ত্রালয়",
                    defaultPhone = "+91 98765 43210",
                    defaultAddress = "কলেজ স্ট্রিট মার্কেট"
                ),
                StudioLanguage.TAMIL to LocalizedTemplateCopy(
                    badge = "இனிய தீபாவளி",
                    title = "தீபாவளி நல்வாழ்த்துக்கள்",
                    message = "தீபங்களின் ஒளி உங்கள் இல்லத்தில் மகிழ்ச்சி, வளம் மற்றும் நல்வாழ்வை நிரப்பட்டும்.",
                    defaultName = "ஸ்ரீ முருகன் சில்க்ஸ்",
                    defaultPhone = "+91 98765 43210",
                    defaultAddress = "பிரதான சாலை, கடைவீதி"
                ),
                StudioLanguage.TELUGU to LocalizedTemplateCopy(
                    badge = "శుభ దీపావళి",
                    title = "దీపావళి శుభాకాంక్షలు",
                    message = "దీపాల కాంతి మీ ఇంట ఆనందం, ఆరోగ్యం మరియు అష్టైశ్వర్యాలను నింపాలని కోరుకుంటున్నాము.",
                    defaultName = "శ్రీ లక్ష్మి టెక్స్‌టైల్స్",
                    defaultPhone = "+91 98765 43210",
                    defaultAddress = "మెయిన్ రోడ్, బజార్"
                ),
                StudioLanguage.GUJARATI to LocalizedTemplateCopy(
                    badge = "શુભ દિવાળી",
                    title = "દિવાળી અને નૂતન વર્ષાભિનંદન",
                    message = "દીપાવલીનો પાવન પર્વ આપના જીવનમાં સુખ, શાંતિ અને સમૃદ્ધિના અજવાળા લાવે.",
                    defaultName = "અંબિકા સ્વીટ્સ એન્ડ નમકીન",
                    defaultPhone = "+91 98765 43210",
                    defaultAddress = "સ્ટેશન રોડ, મુખ્ય બજાર"
                ),
                StudioLanguage.KANNADA to LocalizedTemplateCopy(
                    badge = "ಶುಭ ದೀಪಾವಳಿ",
                    title = "ದೀಪಾವಳಿ ಹಬ್ಬದ ಶುಭಾಶಯಗಳು",
                    message = "ಬೆಳಕಿನ ಹಬ್ಬ ನಿಮ್ಮ ಮನೆಯಲ್ಲಿ ಸುಖ, ಶಾಂತಿ ಮತ್ತು ಸಮೃದ್ಧಿಯನ್ನು ತರಲಿ.",
                    defaultName = "ಶ್ರೀ ಗಣೇಶ್ ಸ್ಟೋರ್ಸ್",
                    defaultPhone = "+91 98765 43210",
                    defaultAddress = "ಎಂ.ಜಿ. ರೋಡ್ ಮಾರುಕಟ್ಟೆ"
                ),
                StudioLanguage.MALAYALAM to LocalizedTemplateCopy(
                    badge = "ശുഭ ദീപാവലി",
                    title = "ദീപാവലി ആശംസകൾ",
                    message = "ഈ ദീപാവലി നിങ്ങളുടെ ജീവിതത്തിൽ സന്തോഷവും ഐശ്വര്യവും പ്രകാശവും നിറയ്ക്കട്ടെ.",
                    defaultName = "ശ്രീ ലക്ഷ്മി ട്രേഡേഴ്‌സ്",
                    defaultPhone = "+91 98765 43210",
                    defaultAddress = "മെയിൻ റോഡ് മാർക്കറ്റ്"
                ),
                StudioLanguage.PUNJABI to LocalizedTemplateCopy(
                    badge = "ਸ਼ੁਭ ਦੀਵਾਲੀ",
                    title = "ਦੀਵਾਲੀ ਦੀਆਂ ਲੱਖ-ਲੱਖ ਵਧਾਈਆਂ",
                    message = "ਦੀਵਿਆਂ ਦੀ ਰੌਸ਼ਨੀ ਤੁਹਾਡੇ ਘਰ ਵਿੱਚ ਖੁਸ਼ੀਆਂ, ਸਿਹਤ ਅਤੇ ਤਰੱਕੀ ਲੈ ਕੇ ਆਵੇ।",
                    defaultName = "ਗੁਰੂ ਨਾਨਕ ਸਵੀਟ ਹਾਊਸ",
                    defaultPhone = "+91 98765 43210",
                    defaultAddress = "ਮੇਨ ਬਾਜ਼ਾਰ ਰੋਡ"
                ),
                StudioLanguage.ODIA to LocalizedTemplateCopy(
                    badge = "ଶୁଭ ଦୀପାବଳି",
                    title = "ଦୀପାବଳିର ହାର୍ଦ୍ଦିକ ଶୁଭେଚ୍ଛା",
                    message = "ଆଲୋକର ଏହି ପର୍ବ ଆପଣଙ୍କ ପରିବାରରେ ସୁଖ, ଶାନ୍ତି ଓ ସମୃଦ୍ଧି ଭରିଦେଉ।",
                    defaultName = "ମା ତାରିଣୀ ଭଣ୍ଡାର",
                    defaultPhone = "+91 98765 43210",
                    defaultAddress = "ମୁଖ୍ୟ ବଜାର ରାସ୍ତା"
                ),
                StudioLanguage.ASSAMESE to LocalizedTemplateCopy(
                    badge = "শুভ দীপাৱলী",
                    title = "দীপাৱলীৰ আন্তৰিক শুভেচ্ছা",
                    message = "পোহৰৰ উৎসৱে আপোনাৰ ঘৰখন সুখ, শান্তি আৰু সমৃদ্ধিৰে ভৰাই তোলক।",
                    defaultName = "কামাখ্যা এণ্টাৰপ্ৰাইজ",
                    defaultPhone = "+91 98765 43210",
                    defaultAddress = "মেইন বজাৰ পথ"
                )
            )
        ),
        PosterTemplate(
            id = "holi",
            category = TemplateCategory.FESTIVALS,
            emoji = "🎨",
            defaultThemeId = "gulal_rose",
            defaultBackdrop = PosterBackdropStyle.MANDALA_FRAME,
            copies = mapOf(
                StudioLanguage.HINDI to LocalizedTemplateCopy(
                    badge = "रंगोत्सव",
                    title = "होली की रंगभरी शुभकामनाएं",
                    message = "खुशियों के रंग, अपनों का संग! यह होली आपके जीवन को प्रेम और उमंग से भर दे।",
                    defaultName = "मिश्रा परिवार एवं मित्रगण",
                    defaultPhone = "+91 98765 43210",
                    defaultAddress = "प्रेम, सद्भाव और उल्लास"
                ),
                StudioLanguage.ENGLISH to LocalizedTemplateCopy(
                    badge = "Happy Holi",
                    title = "Festival of Colors Wishes",
                    message = "Celebrate the joy of colors, laughter, and togetherness with your loved ones today!",
                    defaultName = "Mishra Family",
                    defaultPhone = "+91 98765 43210",
                    defaultAddress = "Spread Joy & Colors"
                ),
                StudioLanguage.MARATHI to LocalizedTemplateCopy(
                    badge = "रंगपंचमी",
                    title = "होळी व धुळवडीच्या शुभेच्छा",
                    message = "सुख, समृद्धी आणि आनंदाच्या रंगांनी आपले आयुष्य सदैव बहरलेले राहो.",
                    defaultName = "पाटील परिवार",
                    defaultPhone = "+91 98765 43210",
                    defaultAddress = "सस्नेह शुभेच्छा"
                ),
                StudioLanguage.BENGALI to LocalizedTemplateCopy(
                    badge = "শুভ দোলযাত্রা",
                    title = "দোল পূর্ণিমা ও হোলির শুভেচ্ছা",
                    message = "আবির ও ভালোবাসার রঙে রঙিন হয়ে উঠুক আপনার প্রতিটি দিন।",
                    defaultName = "মুখোপাধ্যায় পরিবার",
                    defaultPhone = "+91 98765 43210",
                    defaultAddress = "আনন্দ ও সম্প্রীতির উৎসব"
                ),
                StudioLanguage.TAMIL to LocalizedTemplateCopy(
                    badge = "ஹோலி வாழ்த்துக்கள்",
                    title = "வண்ணமயமான ஹோலி நல்வாழ்த்து",
                    message = "மகிழ்ச்சி, அன்பு மற்றும் ஒற்றுமையின் வண்ணங்கள் உங்கள் வாழ்வில் பொங்கட்டும்.",
                    defaultName = "விஜய் குடும்பத்தினர்",
                    defaultPhone = "+91 98765 43210",
                    defaultAddress = "இனிய வாழ்த்துக்கள்"
                ),
                StudioLanguage.TELUGU to LocalizedTemplateCopy(
                    badge = "హోలీ శుభాకాంక్షలు",
                    title = "రంగుల హోలీ వేడుక",
                    message = "ప్రేమ, ఆనందం మరియు స్నేహపు రంగులతో మీ జీవితం ఎల్లప్పుడూ వెలిగిపోవాలి.",
                    defaultName = "కృష్ణ కుటుంబం",
                    defaultPhone = "+91 98765 43210",
                    defaultAddress = "సంతోషకరమైన హోలీ"
                ),
                StudioLanguage.GUJARATI to LocalizedTemplateCopy(
                    badge = "શુભ ધુળેટી",
                    title = "હોળી અને ધુળેટીની શુભેચ્છા",
                    message = "ખુશીઓ, પ્રેમ અને ઉત્સાહના રંગોથી આપનું જીવન સદા મહેકતું રહે.",
                    defaultName = "શાહ પરિવાર",
                    defaultPhone = "+91 98765 43210",
                    defaultAddress = "હાર્દિક શુભેચ્છાઓ"
                ),
                StudioLanguage.KANNADA to LocalizedTemplateCopy(
                    badge = "ಹೋಳಿ ಶುಭಾಶಯ",
                    title = "ರಂಗು ರಂಗಿನ ಹೋಳಿ ಹಬ್ಬ",
                    message = "ಪ್ರೀತಿ, ಸ್ನೇಹ ಮತ್ತು ಸಂತೋಷದ ಬಣ್ಣಗಳು ನಿಮ್ಮ ಬಾಳನ್ನು ಬೆಳಗಲಿ.",
                    defaultName = "ಭಟ್ ಕುಟುಂಬ",
                    defaultPhone = "+91 98765 43210",
                    defaultAddress = "ಹೋಳಿ ಶುಭಾಶಯಗಳು"
                ),
                StudioLanguage.MALAYALAM to LocalizedTemplateCopy(
                    badge = "ഹോളി ആശംസകൾ",
                    title = "വർണ്ണാഭമായ ഹോളി ആശംസകൾ",
                    message = "സ്നേഹത്തിൻ്റെയും സന്തോഷത്തിൻ്റെയും നിറങ്ങൾ നിങ്ങളുടെ ജീവിതത്തിൽ നിറയട്ടെ.",
                    defaultName = "വർമ്മ കുടുംബം",
                    defaultPhone = "+91 98765 43210",
                    defaultAddress = "സ്നേഹാശംസകൾ"
                ),
                StudioLanguage.PUNJABI to LocalizedTemplateCopy(
                    badge = "ਹੋਲੀ ਮੁਬਾਰਕ",
                    title = "ਖੁਸ਼ੀਆਂ ਅਤੇ ਰੰਗਾਂ ਭਰੀ ਹੋਲੀ",
                    message = "ਪਿਆਰ ਅਤੇ ਸਾਂਝ ਦੇ ਰੰਗ ਤੁਹਾਡੀ ਜ਼ਿੰਦਗੀ ਵਿੱਚ ਸਦਾ ਖਿੜੇ ਰਹਿਣ।",
                    defaultName = "ਢਿੱਲੋਂ ਪਰਿਵਾਰ",
                    defaultPhone = "+91 98765 43210",
                    defaultAddress = "ਹੋਲੀ ਦੀਆਂ ਵਧਾਈਆਂ"
                ),
                StudioLanguage.ODIA to LocalizedTemplateCopy(
                    badge = "ଶୁଭ ଦୋଳ ପୂର୍ଣ୍ଣିମା",
                    title = "ହୋଲିର ରଙ୍ଗୀନ ଶୁଭେଚ୍ଛା",
                    message = "ଆନନ୍ଦ, ପ୍ରେମ ଓ ଭାଇଚାରାର ରଙ୍ଗ ଆପଣଙ୍କ ଜୀବନକୁ ମଧୁମୟ କରୁ।",
                    defaultName = "ମିଶ୍ର ପରିବାର",
                    defaultPhone = "+91 98765 43210",
                    defaultAddress = "ଶୁଭ ହୋଲି"
                ),
                StudioLanguage.ASSAMESE to LocalizedTemplateCopy(
                    badge = "শুভ ফাকুৱা",
                    title = "দৌল উৎসৱ আৰু ফাকুৱাৰ শুভেচ্ছা",
                    message = "আনন্দ, প্ৰেম আৰু সম্প্ৰীতিৰ ৰঙেৰে আপোনাৰ জীৱন ৰঙীন হৈ উঠক।",
                    defaultName = "শৰ্মা পৰিয়াল",
                    defaultPhone = "+91 98765 43210",
                    defaultAddress = "হিয়াভৰা শুভেচ্ছা"
                )
            )
        ),
        PosterTemplate(
            id = "eid",
            category = TemplateCategory.FESTIVALS,
            emoji = "🌙",
            defaultThemeId = "peacock_teal",
            defaultBackdrop = PosterBackdropStyle.MANDALA_FRAME,
            copies = mapOf(
                StudioLanguage.HINDI to LocalizedTemplateCopy(
                    badge = "ईद मुबारक",
                    title = "ईद-उल-फ़ित्र की मुबारकबाद",
                    message = "अमन, भाईचारा, खुशी और बरकतों के इस पाक पर्व पर आपको और आपके परिवार को दिली मुबारकबाद।",
                    defaultName = "ख़ान परिवार एवं फ्रेंड्स",
                    defaultPhone = "+91 98765 43210",
                    defaultAddress = "प्रेम और सद्भाव का पैग़ाम"
                ),
                StudioLanguage.ENGLISH to LocalizedTemplateCopy(
                    badge = "Eid Mubarak",
                    title = "Warm Eid Wishes to All",
                    message = "May this blessed occasion fill your home with peace, gratitude, joy, and togetherness.",
                    defaultName = "Khan Family & Friends",
                    defaultPhone = "+91 98765 43210",
                    defaultAddress = "Peace, Love & Harmony"
                ),
                StudioLanguage.MARATHI to LocalizedTemplateCopy(
                    badge = "ईद मुबारक",
                    title = "ईदच्या मनःपूर्वक शुभेच्छा",
                    message = "बंधुता, शांती आणि आनंदाचा हा पवित्र सण आपल्या जीवनात सुख-समृद्धी घेऊन येवो.",
                    defaultName = "शेख परिवार",
                    defaultPhone = "+91 98765 43210",
                    defaultAddress = "सस्नेह शुभेच्छा"
                ),
                StudioLanguage.BENGALI to LocalizedTemplateCopy(
                    badge = "ঈদ মোবারক",
                    title = "পবিত্র ঈদের আন্তরিক শুভেচ্ছা",
                    message = "শান্তি, সম্প্রীতি ও আনন্দের এই দিনে আপনার পরিবারে নেমে আসুক অফুরন্ত কল্যাণ।",
                    defaultName = "রহমান পরিবার",
                    defaultPhone = "+91 98765 43210",
                    defaultAddress = "ঈদ মোবারক"
                ),
                StudioLanguage.TAMIL to LocalizedTemplateCopy(
                    badge = "ஈத் முபாரக்",
                    title = "இனிய ஈத் நல்வாழ்த்துக்கள்",
                    message = "அன்பு, அமைதி மற்றும் சகோதரத்துவம் உங்கள் வாழ்வில் என்றும் நிலைத்திருக்கட்டும்.",
                    defaultName = "அகமது குடும்பம்",
                    defaultPhone = "+91 98765 43210",
                    defaultAddress = "நல்வாழ்த்துக்கள்"
                ),
                StudioLanguage.TELUGU to LocalizedTemplateCopy(
                    badge = "ఈద్ ముబారక్",
                    title = "రంజాన్ శుభాకాంక్షలు",
                    message = "శాంతి, ప్రేమ మరియు సంతోషంతో కూడిన ఈ పండుగ మీ ఇంట సిరులు కురిపించాలని కోరుకుంటున్నాము.",
                    defaultName = "అలీ కుటుంబం",
                    defaultPhone = "+91 98765 43210",
                    defaultAddress = "ఈద్ ముబారక్"
                ),
                StudioLanguage.GUJARATI to LocalizedTemplateCopy(
                    badge = "ઈદ મુબારક",
                    title = "ઈદની હાર્દિક મુબારકબાદી",
                    message = "પ્રેમ, ભાઈચારો અને ખુશીઓનો આ પાવન તહેવાર આપના જીવનમાં બરકત લાવે.",
                    defaultName = "પઠાણ પરિવાર",
                    defaultPhone = "+91 98765 43210",
                    defaultAddress = "ઈદ મુબારક"
                ),
                StudioLanguage.KANNADA to LocalizedTemplateCopy(
                    badge = "ಈದ್ ಮುಬಾರಕ್",
                    title = "ಈದ್ ಹಬ್ಬದ ಶುಭಾಶಯಗಳು",
                    message = "ಶಾಂತಿ, ಸೌಹಾರ್ದತೆ ಮತ್ತು ಸಂತೋಷ ನಿಮ್ಮ ಕುಟುಂಬದಲ್ಲಿ ಸದಾ ನೆಲೆಸಿರಲಿ.",
                    defaultName = "ಅಹ್ಮದ್ ಕುಟುಂಬ",
                    defaultPhone = "+91 98765 43210",
                    defaultAddress = "ಈದ್ ಮುಬಾರಕ್"
                ),
                StudioLanguage.MALAYALAM to LocalizedTemplateCopy(
                    badge = "ഈദ് മുബാറക്",
                    title = "സ്നേഹം നിറഞ്ഞ ഈദ് ആശംസകൾ",
                    message = "സമാധാനവും സന്തോഷവും സാഹോദര്യവും നിറഞ്ഞ മനോഹരമായ ഈദ് ആശംസിക്കുന്നു.",
                    defaultName = "മുഹമ്മദ് കുടുംബം",
                    defaultPhone = "+91 98765 43210",
                    defaultAddress = "ഈദ് മുബാറക്"
                ),
                StudioLanguage.PUNJABI to LocalizedTemplateCopy(
                    badge = "ਈਦ ਮੁਬਾਰਕ",
                    title = "ਈਦ ਦੀਆਂ ਦਿਲੀ ਮੁਬਾਰਕਾਂ",
                    message = "ਪਿਆਰ, ਅਮਨ ਅਤੇ ਭਾਈਚਾਰੇ ਦਾ ਇਹ ਤਿਉਹਾਰ ਤੁਹਾਡੇ ਘਰ ਖੁਸ਼ੀਆਂ ਲੈ ਕੇ ਆਵੇ।",
                    defaultName = "ਅਹਿਮਦ ਪਰਿਵਾਰ",
                    defaultPhone = "+91 98765 43210",
                    defaultAddress = "ਈਦ ਮੁਬਾਰਕ"
                ),
                StudioLanguage.ODIA to LocalizedTemplateCopy(
                    badge = "ଇଦ୍ ମୁବାରକ୍",
                    title = "ପବିତ୍ର ଇଦ୍‌ର ଶୁଭେଚ୍ଛା",
                    message = "ଶାନ୍ତି, ଭାଇଚାରା ଓ ଆନନ୍ଦର ଏହି ପର୍ବ ଆପଣଙ୍କ ଜୀବନରେ ସୁଖ ଆଣୁ।",
                    defaultName = "ଖାନ ପରିବାର",
                    defaultPhone = "+91 98765 43210",
                    defaultAddress = "ଇଦ୍ ମୁବାରକ୍"
                ),
                StudioLanguage.ASSAMESE to LocalizedTemplateCopy(
                    badge = "ঈদ মোবাৰক",
                    title = "পৱিত্ৰ ঈদৰ আন্তৰিক শুভেচ্ছা",
                    message = "শান্তি, ভাতৃত্ববোধ আৰু আনন্দেৰে আপোনাৰ জীৱন ভৰি পৰক।",
                    defaultName = "হুছেইন পৰিয়াল",
                    defaultPhone = "+91 98765 43210",
                    defaultAddress = "ঈদ মোবাৰক"
                )
            )
        ),
        PosterTemplate(
            id = "independence_day",
            category = TemplateCategory.FESTIVALS,
            emoji = "🇮🇳",
            defaultThemeId = "marigold_saffron",
            defaultBackdrop = PosterBackdropStyle.MINIMAL_BORDER,
            copies = mapOf(
                StudioLanguage.HINDI to LocalizedTemplateCopy(
                    badge = "15 अगस्त",
                    title = "स्वतंत्रता दिवस की शुभकामनाएं",
                    message = "आज़ादी के महापर्व पर अमर शहीदों को नमन। आइए मिलकर सशक्त और समृद्ध भारत बनाएं।",
                    defaultName = "भारत विकास मंच",
                    defaultPhone = "+91 98765 43210",
                    defaultAddress = "जय हिन्द, वन्दे मातरम्"
                ),
                StudioLanguage.ENGLISH to LocalizedTemplateCopy(
                    badge = "15 August",
                    title = "Happy Independence Day",
                    message = "Saluting the spirit of freedom, unity, and progress across our proud nation.",
                    defaultName = "Navbharat Associates",
                    defaultPhone = "+91 98765 43210",
                    defaultAddress = "Jai Hind!"
                ),
                StudioLanguage.MARATHI to LocalizedTemplateCopy(
                    badge = "१५ ऑगस्ट",
                    title = "स्वातंत्र्य दिनाच्या हार्दिक शुभेच्छा",
                    message = "देशाच्या स्वातंत्र्यासाठी बलिदान दिलेल्या सर्व वीरांना विनम्र अभिवादन!",
                    defaultName = "सह्याद्री प्रतिष्ठान",
                    defaultPhone = "+91 98765 43210",
                    defaultAddress = "जय हिंद!"
                ),
                StudioLanguage.BENGALI to LocalizedTemplateCopy(
                    badge = "১৫ই আগস্ট",
                    title = "স্বাধীনতা দিবসের শ্রদ্ধা ও শুভেচ্ছা",
                    message = "স্বাধীনতার এই দিনে দেশের সকল বীর শহিদদের জানাই সশ্রদ্ধ প্রণাম।",
                    defaultName = "নবজাগরণ ক্লাব",
                    defaultPhone = "+91 98765 43210",
                    defaultAddress = "বন্দে মাতরম্"
                ),
                StudioLanguage.TAMIL to LocalizedTemplateCopy(
                    badge = "ஆகஸ்ட் 15",
                    title = "சுதந்திர தின நல்வாழ்த்துக்கள்",
                    message = "நாட்டின் விடுதலைக்காகப் பாடுபட்ட தியாகிகளைப் போற்றுவோம். ஜெய் ஹிந்த்!",
                    defaultName = "பாரதி நற்பணி மன்றம்",
                    defaultPhone = "+91 98765 43210",
                    defaultAddress = "வாழ்க பாரதம்"
                ),
                StudioLanguage.TELUGU to LocalizedTemplateCopy(
                    badge = "ఆగస్టు 15",
                    title = "స్వాతంత్ర్య దినోత్సవ శుభాకాంక్షలు",
                    message = "దేశ స్వాతంత్ర్యం కోసం పోరాడిన అమరవీరులకు ఘన నివాళి. జై హింద్!",
                    defaultName = "భారత్ యువజన సంఘం",
                    defaultPhone = "+91 98765 43210",
                    defaultAddress = "వందేమాతరం"
                ),
                StudioLanguage.GUJARATI to LocalizedTemplateCopy(
                    badge = "૧૫ ઓગસ્ટ",
                    title = "સ્વાતંત્ર્ય દિવસની શુભેચ્છાઓ",
                    message = "આઝાદીના પાવન પર્વે દેશના વીર શહીદોને કોટિ કોટિ વંદન. જય હિન્દ!",
                    defaultName = "નવસર્જન પરિવાર",
                    defaultPhone = "+91 98765 43210",
                    defaultAddress = "વંદે માતરમ્"
                ),
                StudioLanguage.KANNADA to LocalizedTemplateCopy(
                    badge = "ಆಗಸ್ಟ್ 15",
                    title = "ಸ್ವಾತಂತ್ರ್ಯ ದಿನಾಚರಣೆಯ ಶುಭಾಶಯ",
                    message = "ದೇಶದ ಸ್ವಾತಂತ್ರ್ಯಕ್ಕಾಗಿ ಶ್ರಮಿಸಿದ ವೀರ ಯೋಧರಿಗೆ ಶತಕೋಟಿ ನಮನಗಳು.",
                    defaultName = "ಭಾರತೀಯ ವೇದಿಕೆ",
                    defaultPhone = "+91 98765 43210",
                    defaultAddress = "ಜೈ ಹಿಂದ್!"
                ),
                StudioLanguage.MALAYALAM to LocalizedTemplateCopy(
                    badge = "ഓഗസ്റ്റ് 15",
                    title = "സ്വാതന്ത്ര്യദിന ആശംസകൾ",
                    message = "രാജ്യത്തിൻ്റെ സ്വാതന്ത്ര്യത്തിനായി പോരാടിയ ധീരദേശാഭിമാനികൾക്ക് പ്രണാമം.",
                    defaultName = "ഭാരത് സാംസ്കാരിക വേദി",
                    defaultPhone = "+91 98765 43210",
                    defaultAddress = "ജയ് ഹിന്ദ്!"
                ),
                StudioLanguage.PUNJABI to LocalizedTemplateCopy(
                    badge = "15 ਅਗਸਤ",
                    title = "ਆਜ਼ਾਦੀ ਦਿਵਸ ਦੀਆਂ ਵਧਾਈਆਂ",
                    message = "ਦੇਸ਼ ਦੀ ਆਜ਼ਾਦੀ ਲਈ ਕੁਰਬਾਨੀਆਂ ਦੇਣ ਵਾਲੇ ਸ਼ਹੀਦਾਂ ਨੂੰ ਸਲਾਮ। ਜੈ ਹਿੰਦ!",
                    defaultName = "ਦੇਸ਼ ਭਗਤ ਸਭਾ",
                    defaultPhone = "+91 98765 43210",
                    defaultAddress = "ਜੈ ਹਿੰਦ"
                ),
                StudioLanguage.ODIA to LocalizedTemplateCopy(
                    badge = "୧୫ ଅଗଷ୍ଟ",
                    title = "ସ୍ୱାଧୀନତା ଦିବସର ଶୁଭେଚ୍ଛା",
                    message = "ଦେଶର ସ୍ୱାଧୀନତା ପାଇଁ ପ୍ରାଣବଳି ଦେଇଥିବା ଅମର ଶହୀଦମାନଙ୍କୁ କୋଟି ପ୍ରଣାମ।",
                    defaultName = "ଉତ୍କଳ ଯୁବ ପରିଷଦ",
                    defaultPhone = "+91 98765 43210",
                    defaultAddress = "ଜୟ ହିନ୍ଦ୍"
                ),
                StudioLanguage.ASSAMESE to LocalizedTemplateCopy(
                    badge = "১৫ আগষ্ট",
                    title = "স্বাধীনতা দিৱসৰ শুভেচ্ছা",
                    message = "দেশৰ স্বাধীনতাৰ বাবে জীৱন উৎসৰ্গা কৰা বীৰ ছহিদসকলক শ্ৰদ্ধাৰে সুঁৱৰিছোঁ।",
                    defaultName = "অসম নাগৰিক মঞ্চ",
                    defaultPhone = "+91 98765 43210",
                    defaultAddress = "জয় হিন্দ"
                )
            )
        ),
        PosterTemplate(
            id = "republic_day",
            category = TemplateCategory.FESTIVALS,
            emoji = "🇮🇳",
            defaultThemeId = "peacock_teal",
            defaultBackdrop = PosterBackdropStyle.MINIMAL_BORDER,
            copies = mapOf(
                StudioLanguage.HINDI to LocalizedTemplateCopy(
                    badge = "26 जनवरी",
                    title = "गणतंत्र दिवस की हार्दिक बधाई",
                    message = "आइए भारतीय संविधान के मूल्यों—न्याय, स्वतंत्रता और बंधुत्व—को अपनाकर राष्ट्र को आगे बढ़ाएं।",
                    defaultName = "सर्वोदय संस्थान",
                    defaultPhone = "+91 98765 43210",
                    defaultAddress = "सत्यमेव जयते"
                ),
                StudioLanguage.ENGLISH to LocalizedTemplateCopy(
                    badge = "26 January",
                    title = "Happy Republic Day",
                    message = "Celebrating our Constitution, unity in diversity, and shared commitment to a bright future.",
                    defaultName = "Sarvodaya Academy",
                    defaultPhone = "+91 98765 43210",
                    defaultAddress = "Satyameva Jayate"
                ),
                StudioLanguage.MARATHI to LocalizedTemplateCopy(
                    badge = "२६ जानेवारी",
                    title = "प्रजासत्ताक दिनाच्या शुभेच्छा",
                    message = "संविधानातील समता, स्वातंत्र्य आणि बंधुता या मूल्यांचा सदैव गौरव करूया.",
                    defaultName = "शिवराय मित्र मंडळ",
                    defaultPhone = "+91 98765 43210",
                    defaultAddress = "जय भारत!"
                ),
                StudioLanguage.BENGALI to LocalizedTemplateCopy(
                    badge = "২৬শে জানুয়ারি",
                    title = "প্রজাতন্ত্র দিবসের শুভেচ্ছা",
                    message = "ভারতীয় সংবিধানের আদর্শ ও ঐক্যের চেতনায় এগিয়ে চলুক আমাদের প্রিয় দেশ।",
                    defaultName = "বিবেকানন্দ সংঘ",
                    defaultPhone = "+91 98765 43210",
                    defaultAddress = "জয় হিন্দ"
                ),
                StudioLanguage.TAMIL to LocalizedTemplateCopy(
                    badge = "ஜனவரி 26",
                    title = "குடியரசு தின வாழ்த்துக்கள்",
                    message = "இந்திய அரசியலமைப்பின் சமத்துவம் மற்றும் ஒற்றுமை நெறிகளைப் போற்றுவோம்.",
                    defaultName = "கலாம் கல்வி மையம்",
                    defaultPhone = "+91 98765 43210",
                    defaultAddress = "வாய்மையே வெல்லும்"
                ),
                StudioLanguage.TELUGU to LocalizedTemplateCopy(
                    badge = "జనవరి 26",
                    title = "గణతంత్ర దినోత్సవ శుభాకాంక్షలు",
                    message = "భారత రాజ్యాంగ స్ఫూర్తితో సమానత్వం మరియు దేశాభివృద్ధికి కృషి చేద్దాం.",
                    defaultName = "విజ్ఞాన భారతి",
                    defaultPhone = "+91 98765 43210",
                    defaultAddress = "సత్యమేవ జయతే"
                ),
                StudioLanguage.GUJARATI to LocalizedTemplateCopy(
                    badge = "૨૬ જાન્યુઆરી",
                    title = "પ્રજાસત્તાક દિનની શુભેચ્છા",
                    message = "ભારતીય બંધારણના મૂલ્યો અને રાષ્ટ્રીય એકતાને વંદન. જય ભારત!",
                    defaultName = "સરદાર યુવા કેન્દ્ર",
                    defaultPhone = "+91 98765 43210",
                    defaultAddress = "સત્યમેવ જયતે"
                ),
                StudioLanguage.KANNADA to LocalizedTemplateCopy(
                    badge = "ಜನವರಿ 26",
                    title = "ಗಣರಾಜ್ಯೋತ್ಸವದ ಶುಭಾಶಯಗಳು",
                    message = "ಭಾರತೀಯ ಸಂವಿಧಾನದ ಆಶಯಗಳಾದ ಸಮಾನತೆ ಮತ್ತು ಏಕತೆಯನ್ನು ಗೌರವಿಸೋಣ.",
                    defaultName = "ಕರ್ನಾಟಕ ಸಾಹಿತ್ಯ ಸಂಘ",
                    defaultPhone = "+91 98765 43210",
                    defaultAddress = "ಸತ್ಯಮೇವ ಜಯತೆ"
                ),
                StudioLanguage.MALAYALAM to LocalizedTemplateCopy(
                    badge = "ജനുവരി 26",
                    title = "റിപ്പബ്ലിക് ദിനാശംസകൾ",
                    message = "ഭരണഘടനയുടെ മൂല്യങ്ങളും ഐക്യവും കാത്തുസൂക്ഷിച്ച് നമുക്ക് മുന്നേറാം.",
                    defaultName = "ജനകീയ വായനശാല",
                    defaultPhone = "+91 98765 43210",
                    defaultAddress = "സത്യമേവ ജയതേ"
                ),
                StudioLanguage.PUNJABI to LocalizedTemplateCopy(
                    badge = "26 ਜਨਵਰੀ",
                    title = "ਗਣਤੰਤਰ ਦਿਵਸ ਦੀਆਂ ਵਧਾਈਆਂ",
                    message = "ਭਾਰਤੀ ਸੰਵਿਧਾਨ ਦੀ ਏਕਤਾ, ਸਮਾਨਤਾ ਅਤੇ ਭਾਈਚਾਰੇ ਦੀ ਭਾਵਨਾ ਨੂੰ ਸਲਾਮ।",
                    defaultName = "ਪੰਜਾਬ ਯੂਥ ਕਲੱਬ",
                    defaultPhone = "+91 98765 43210",
                    defaultAddress = "ਜੈ ਹਿੰਦ"
                ),
                StudioLanguage.ODIA to LocalizedTemplateCopy(
                    badge = "୨୬ ଜାନୁଆରୀ",
                    title = "ସାଧାରଣତନ୍ତ୍ର ଦିବସର ଶୁଭେଚ୍ଛା",
                    message = "ଭାରତୀୟ ସମ୍ବିଧାନର ନ୍ୟାୟ ଓ ସମାନତାର ଆଦର୍ଶକୁ ସମ୍ମାନ ଜଣାଇବା।",
                    defaultName = "କଳିଙ୍ଗ ସେବା ସଂଘ",
                    defaultPhone = "+91 98765 43210",
                    defaultAddress = "ସତ୍ୟମେବ ଜୟତେ"
                ),
                StudioLanguage.ASSAMESE to LocalizedTemplateCopy(
                    badge = "২৬ জানুৱাৰী",
                    title = "গণৰাজ্য দিৱসৰ শুভেচ্ছা",
                    message = "ভাৰতীয় সংবিধানৰ ঐক্য, সমতা আৰু ন্যায়ৰ আদৰ্শৰে দেশ আগুৱাই যাওক।",
                    defaultName = "ব্ৰহ্মপুত্ৰ সাংস্কৃতিক সমাজ",
                    defaultPhone = "+91 98765 43210",
                    defaultAddress = "সত্যমেৱ জয়তে"
                )
            )
        ),
        PosterTemplate(
            id = "birthday",
            category = TemplateCategory.FESTIVALS,
            emoji = "🎂",
            defaultThemeId = "gulal_rose",
            defaultBackdrop = PosterBackdropStyle.MANDALA_FRAME,
            copies = mapOf(
                StudioLanguage.HINDI to LocalizedTemplateCopy(
                    badge = "जन्मदिन",
                    title = "जन्मदिन की ढेरों बधाई!",
                    message = "ईश्वर आपको उत्तम स्वास्थ्य, लंबी उम्र और जीवन की हर खुशी प्रदान करें।",
                    defaultName = "प्रिय आरव के लिए",
                    defaultPhone = "+91 98765 43210",
                    defaultAddress = "परिवार की ओर से स्नेह"
                ),
                StudioLanguage.ENGLISH to LocalizedTemplateCopy(
                    badge = "Birthday",
                    title = "Happy Birthday Wishes!",
                    message = "Wishing you abundant joy, great health, and unforgettable milestones in the year ahead.",
                    defaultName = "For Aarav Sharma",
                    defaultPhone = "+91 98765 43210",
                    defaultAddress = "With Lots of Love"
                ),
                StudioLanguage.MARATHI to LocalizedTemplateCopy(
                    badge = "वाढदिवस",
                    title = "वाढदिवसाच्या मनःपूर्वक शुभेच्छा!",
                    message = "तुमच्या आयुष्यात आनंद, यश आणि उत्तम आरोग्य सदैव नांदो हीच सदिच्छा.",
                    defaultName = "शुभेच्छुक: मित्र परिवार",
                    defaultPhone = "+91 98765 43210",
                    defaultAddress = "सस्नेह शुभेच्छा"
                ),
                StudioLanguage.BENGALI to LocalizedTemplateCopy(
                    badge = "শুভ জন্মদিন",
                    title = "জন্মদিনের আন্তরিক শুভেচ্ছা!",
                    message = "আগামী দিনগুলো আপনার জীবনে সুখ, সুস্থতা ও সাফল্যে ভরে উঠুক।",
                    defaultName = "পরিবার ও বন্ধুগণ",
                    defaultPhone = "+91 98765 43210",
                    defaultAddress = "অনেক ভালোবাসা"
                ),
                StudioLanguage.TAMIL to LocalizedTemplateCopy(
                    badge = "பிறந்தநாள்",
                    title = "இனிய பிறந்தநாள் வாழ்த்துக்கள்!",
                    message = "நீண்ட ஆயுள், ஆரோக்கியம் மற்றும் எல்லா வெற்றிகளும் உங்களைத் தேடி வரட்டும்.",
                    defaultName = "அன்புடன் குடும்பத்தினர்",
                    defaultPhone = "+91 98765 43210",
                    defaultAddress = "என்றும் மகிழ்ச்சி"
                ),
                StudioLanguage.TELUGU to LocalizedTemplateCopy(
                    badge = "జన్మదినం",
                    title = "పుట్టినరోజు శుభాకాంక్షలు!",
                    message = "మీకు ఆయురారోగ్యాలు, సంతోషం మరియు విజయాలు కలగాలని మనస్ఫూర్తిగా కోరుకుంటున్నాము.",
                    defaultName = "ప్రేమతో కుటుంబ సభ్యులు",
                    defaultPhone = "+91 98765 43210",
                    defaultAddress = "శుభాకాంక్షలు"
                ),
                StudioLanguage.GUJARATI to LocalizedTemplateCopy(
                    badge = "જન્મદિવસ",
                    title = "જન્મદિવસની ખૂબ ખૂબ શુભેચ્છા!",
                    message = "ઈશ્વર તમને ઉત્તમ સ્વાસ્થ્ય, લાંબુ આયુષ્ય અને જીવનની દરેક ખુશી આપે.",
                    defaultName = "પ્રેમથી સમગ્ર પરિવાર",
                    defaultPhone = "+91 98765 43210",
                    defaultAddress = "સદા ખુશ રહો"
                ),
                StudioLanguage.KANNADA to LocalizedTemplateCopy(
                    badge = "ಹುಟ್ಟುಹಬ್ಬ",
                    title = "ಹುಟ್ಟುಹಬ್ಬದ ಹಾರ್ದಿಕ ಶುಭಾಶಯ!",
                    message = "ದೇವರು ನಿಮಗೆ ಉತ್ತಮ ಆರೋಗ್ಯ, ದೀರ್ಘಾಯುಷ್ಯ ಮತ್ತು ಸಕಲ ಯಶಸ್ಸನ್ನು ನೀಡಲಿ.",
                    defaultName = "ಪ್ರೀತಿಯ ಕುಟುಂಬ",
                    defaultPhone = "+91 98765 43210",
                    defaultAddress = "ಶುಭಾಶಯಗಳು"
                ),
                StudioLanguage.MALAYALAM to LocalizedTemplateCopy(
                    badge = "ജന്മദിനം",
                    title = "സന്തോഷ ജന്മദിനാശംസകൾ!",
                    message = "ദീർഘായുസ്സും ആരോഗ്യവും ജീവിതത്തിൽ നിറയെ സന്തോഷവും നേരുന്നു.",
                    defaultName = "സ്നേഹപൂർവ്വം കുടുംബാംഗങ്ങൾ",
                    defaultPhone = "+91 98765 43210",
                    defaultAddress = "ജന്മദിനാശംസകൾ"
                ),
                StudioLanguage.PUNJABI to LocalizedTemplateCopy(
                    badge = "ਜਨਮ ਦਿਨ",
                    title = "ਜਨਮ ਦਿਨ ਦੀਆਂ ਲੱਖ ਵਧਾਈਆਂ!",
                    message = "ਪ੍ਰਮਾਤਮਾ ਤੁਹਾਨੂੰ ਤੰਦਰੁਸਤੀ, ਲੰਮੀ ਉਮਰ ਅਤੇ ਹਰ ਖੁਸ਼ੀ ਬਖਸ਼ੇ।",
                    defaultName = "ਪਿਆਰ ਸਹਿਤ ਪਰਿਵਾਰ",
                    defaultPhone = "+91 98765 43210",
                    defaultAddress = "ਸਦਾ ਖੁਸ਼ ਰਹੋ"
                ),
                StudioLanguage.ODIA to LocalizedTemplateCopy(
                    badge = "ଜନ୍ମଦିନ",
                    title = "ଜନ୍ମଦିନର ଅନେକ ଅନେକ ଶୁଭେଚ୍ଛା!",
                    message = "ପ୍ରଭୁ ଆପଣଙ୍କୁ ଦୀର୍ଘାୟୁ, ସୁସ୍ଥ ଜୀବନ ଓ ଅପାର ଆନନ୍ଦ ପ୍ରଦାନ କରନ୍ତୁ।",
                    defaultName = "ପରିବାରବର୍ଗ",
                    defaultPhone = "+91 98765 43210",
                    defaultAddress = "ଶୁଭେଚ୍ଛା"
                ),
                StudioLanguage.ASSAMESE to LocalizedTemplateCopy(
                    badge = "ওপজা দিন",
                    title = "ওপজা দিনৰ হিয়াভৰা শুভেচ্ছা!",
                    message = "ঈশ্বৰে আপোনাক সুস্বাস্থ্য, দীৰ্ঘায়ু আৰু জীৱনৰ সকলো সুখ প্ৰদান কৰক।",
                    defaultName = "পৰিয়াল আৰু বন্ধুবৰ্গ",
                    defaultPhone = "+91 98765 43210",
                    defaultAddress = "বহুত মৰমেৰে"
                )
            )
        ),
        PosterTemplate(
            id = "anniversary",
            category = TemplateCategory.FESTIVALS,
            emoji = "💐",
            defaultThemeId = "ivory_temple",
            defaultBackdrop = PosterBackdropStyle.MANDALA_FRAME,
            copies = mapOf(
                StudioLanguage.HINDI to LocalizedTemplateCopy(
                    badge = "शुभ वर्षगांठ",
                    title = "विवाह वर्षगांठ की शुभकामनाएं",
                    message = "आप दोनों का साथ जन्मों-जन्मों तक प्रेम, विश्वास और खुशियों से महकता रहे।",
                    defaultName = "रोहित एवं प्रिया",
                    defaultPhone = "+91 98765 43210",
                    defaultAddress = "मंगल कामनाओं सहित"
                ),
                StudioLanguage.ENGLISH to LocalizedTemplateCopy(
                    badge = "Anniversary",
                    title = "Happy Wedding Anniversary",
                    message = "Wishing you many more years of love, laughter, and cherished memories together.",
                    defaultName = "Rohit & Priya",
                    defaultPhone = "+91 98765 43210",
                    defaultAddress = "Forever Together"
                ),
                StudioLanguage.MARATHI to LocalizedTemplateCopy(
                    badge = "लग्नाचा वाढदिवस",
                    title = "लग्नाच्या वाढदिवसाच्या शुभेच्छा",
                    message = "तुमच्या सहजीवनात प्रेम, विश्वास आणि आनंद अखंड नांदो हीच सदिच्छा.",
                    defaultName = "अमित आणि स्नेहा",
                    defaultPhone = "+91 98765 43210",
                    defaultAddress = "सस्नेह आशीर्वाद"
                ),
                StudioLanguage.BENGALI to LocalizedTemplateCopy(
                    badge = "বিবাহবার্ষিকী",
                    title = "শুভ বিবাহবার্ষিকীর শুভেচ্ছা",
                    message = "আপনাদের যুগল জীবন ভালোবাসা, শ্রদ্ধা ও আনন্দে চিরসুন্দর হয়ে থাকুক।",
                    defaultName = "সৌরভ ও অনন্যা",
                    defaultPhone = "+91 98765 43210",
                    defaultAddress = "আন্তরিক শুভকামনা"
                ),
                StudioLanguage.TAMIL to LocalizedTemplateCopy(
                    badge = "திருமண நாள்",
                    title = "இனிய திருமண நாள் வாழ்த்துக்கள்",
                    message = "உங்கள் இல்லற வாழ்வில் அன்பும் மகிழ்ச்சியும் என்றும் நிலைத்திருக்க வாழ்த்துகிறோம்.",
                    defaultName = "பிரபு & திவ்யா",
                    defaultPhone = "+91 98765 43210",
                    defaultAddress = "நல்வாழ்த்துக்கள்"
                ),
                StudioLanguage.TELUGU to LocalizedTemplateCopy(
                    badge = "వివాహ వార్షికోత్సవం",
                    title = "పెళ్ళిరోజు శుభాకాంక్షలు",
                    message = "మీ దాంపత్య జీవితం ప్రేమ, ఆనందం మరియు అన్యోన్యతతో కలకాలం వర్ధిల్లాలని కోరుకుంటున్నాము.",
                    defaultName = "సాయి & కావ్య",
                    defaultPhone = "+91 98765 43210",
                    defaultAddress = "శుభ ఆశీస్సులు"
                ),
                StudioLanguage.GUJARATI to LocalizedTemplateCopy(
                    badge = "લગ્નની વર્ષગાંઠ",
                    title = "લગ્નની વર્ષગાંઠની શુભેચ્છા",
                    message = "તમારું દાંપત્યજીવન પ્રેમ, વિશ્વાસ અને ખુશીઓથી સદા મહેકતું રહે.",
                    defaultName = "હર્ષ અને નિધિ",
                    defaultPhone = "+91 98765 43210",
                    defaultAddress = "હાર્દિક શુભેચ્છાઓ"
                ),
                StudioLanguage.KANNADA to LocalizedTemplateCopy(
                    badge = "ವಿವಾಹ ವಾರ್ಷಿಕೋತ್ಸವ",
                    title = "ಮದುವೆ ವಾರ್ಷಿಕೋತ್ಸವದ ಶುಭಾಶಯ",
                    message = "ನಿಮ್ಮ ದಾಂಪತ್ಯ ಜೀವನವು ಪ್ರೀತಿ, ನಂಬಿಕೆ ಮತ್ತು ಸಂತೋಷದಿಂದ ಸದಾ ತುಂಬಿರಲಿ.",
                    defaultName = "ನಿತಿನ್ & ರಶ್ಮಿ",
                    defaultPhone = "+91 98765 43210",
                    defaultAddress = "ಶುಭಾಶಯಗಳು"
                ),
                StudioLanguage.MALAYALAM to LocalizedTemplateCopy(
                    badge = "വിവാഹ വാർഷികം",
                    title = "വിവാഹ വാർഷിക ആശംസകൾ",
                    message = "നിങ്ങളുടെ ദാമ്പത്യ ജീവിതം സ്നേഹവും സന്തോഷവും നിറഞ്ഞതാകട്ടെ.",
                    defaultName = "അരുൺ & മീര",
                    defaultPhone = "+91 98765 43210",
                    defaultAddress = "സ്നേഹാശംസകൾ"
                ),
                StudioLanguage.PUNJABI to LocalizedTemplateCopy(
                    badge = "ਵਿਆਹ ਦੀ ਵਰ੍ਹੇਗੰਢ",
                    title = "ਵਿਆਹ ਦੀ ਵਰ੍ਹੇਗੰਢ ਮੁਬਾਰਕ",
                    message = "ਤੁਹਾਡੀ ਜੋੜੀ ਸਦਾ ਪਿਆਰ, ਵਿਸ਼ਵਾਸ ਅਤੇ ਖੁਸ਼ੀਆਂ ਨਾਲ ਸਜੀ ਰਹੇ।",
                    defaultName = "ਹਰਪ੍ਰੀਤ ਅਤੇ ਸਿਮਰਨ",
                    defaultPhone = "+91 98765 43210",
                    defaultAddress = "ਦਿਲੀ ਵਧਾਈਆਂ"
                ),
                StudioLanguage.ODIA to LocalizedTemplateCopy(
                    badge = "ବିବାହ ବାର୍ଷିକୀ",
                    title = "ବିବାହ ବାର୍ଷିକୀର ଶୁଭେଚ୍ଛା",
                    message = "ଆପଣଙ୍କ ଦାମ୍ପତ୍ୟ ଜୀବନ ପ୍ରେମ, ବିଶ୍ୱାସ ଓ ଆନନ୍ଦରେ ପରିପୂର୍ଣ୍ଣ ହେଉ।",
                    defaultName = "ସୁମନ ଓ ପ୍ରିୟଙ୍କା",
                    defaultPhone = "+91 98765 43210",
                    defaultAddress = "ମଙ୍ଗଳ କାମନା"
                ),
                StudioLanguage.ASSAMESE to LocalizedTemplateCopy(
                    badge = "বিবাহ বাৰ্ষিকী",
                    title = "শুভ বিবাহ বাৰ্ষিকীৰ শুভেচ্ছা",
                    message = "আপোনালোকৰ যুগ্ম জীৱন মৰম, বিশ্বাস আৰু সুখেৰে সদায় ভৰি থাকক।",
                    defaultName = "অংকুৰ আৰু পূজা",
                    defaultPhone = "+91 98765 43210",
                    defaultAddress = "আন্তৰিক শুভকামনা"
                )
            )
        )
    )
}
