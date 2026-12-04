package com.example.data

import com.example.model.GalleryFilterCategory
import com.example.model.LocalizedTemplateCopy
import com.example.model.PosterAspectRatio
import com.example.model.PosterBackdropStyle
import com.example.model.PosterTemplate
import com.example.model.StudioLanguage
import com.example.model.TemplateCategory

internal object Phase1TemplatePack {

    private fun build12LangCopies(
        entries: Map<StudioLanguage, LocalizedTemplateCopy>
    ): Map<StudioLanguage, LocalizedTemplateCopy> = entries

    val list: List<PosterTemplate> = listOf(
        // 1. Quotes: Daily Wisdom / Life Quote
        PosterTemplate(
            id = "daily_suvichar_quote",
            category = TemplateCategory.GREETINGS,
            emoji = "✨",
            defaultThemeId = "ivory_temple",
            defaultBackdrop = PosterBackdropStyle.MANDALA_FRAME,
            galleryTags = setOf(GalleryFilterCategory.QUOTES, GalleryFilterCategory.DAILY_WISHES),
            searchKeywords = "quote suvichar wisdom inspiration positive status",
            copies = build12LangCopies(
                mapOf(
                    StudioLanguage.HINDI to LocalizedTemplateCopy("आज का सुविचार", "सकारात्मक सोच ही सफलता की पहली सीढ़ी है", "छोटे-छोटे प्रयास हर दिन को महान बनाते हैं। मुस्कान के साथ आगे बढ़ें!", "सुविचार संगम", "", "प्रेरणादायक विचार"),
                    StudioLanguage.ENGLISH to LocalizedTemplateCopy("Quote of the Day", "Small Daily Steps Create Big Success", "Keep your heart calm, your mind focused, and share kindness wherever you go today.", "Daily Wisdom Studio", "", "Inspire • Grow • Shine"),
                    StudioLanguage.MARATHI to LocalizedTemplateCopy("आजचा सुविचार", "सकारात्मक विचारच यशाची खरी गुरुकिल्ली आहे", "सातत्य आणि प्रामाणिक प्रयत्न केल्यास प्रत्येक स्वप्न सत्यात उतरते.", "सुविचार मंच", "", "प्रेरणादायी विचार"),
                    StudioLanguage.BENGALI to LocalizedTemplateCopy("আজকের সুবচন", "ইতিবাচক ভাবনাই সাফল্যের প্রথম সোপান", "প্রতিদিন ছোট ছোট প্রয়াসই বড় পরিবর্তন আনে। হাসিমুখে এগিয়ে চলুন!", "প্রেরণা কথা", "", "সুন্দর ভাবনা"),
                    StudioLanguage.TAMIL to LocalizedTemplateCopy("இன்றைய பொன்மொழி", "நல்ல எண்ணமே வெற்றியின் முதல் படி", "சிறிய முயற்சிகளும் விடாமுயற்சியும் உங்கள் நாளை சிறப்பாக்கும்.", "அறிவுச் சுடர்", "", "நல்வாழ்க்கை சிந்தனை"),
                    StudioLanguage.TELUGU to LocalizedTemplateCopy("నేటి సూక్తి", "మంచి ఆలోచనే విజయానికి మొదటి మెట్టు", "చిన్న ప్రయత్నాలు ప్రతిరోజూ కొత్త ఆశలను నింపుతాయి.", "స్ఫూర్తి వేదిక", "", "శుభ ఆలోచన"),
                    StudioLanguage.GUJARATI to LocalizedTemplateCopy("આજનો સુવિચાર", "સકારાત્મક વિચાર જ સફળતાની ચાવી છે", "રોજના નાના પ્રયત્નો જીવનમાં મોટો બદલાવ લાવે છે.", "પ્રેરણા મંચ", "", "સુવિચાર સંગ્રહ"),
                    StudioLanguage.KANNADA to LocalizedTemplateCopy("ಇಂದಿನ ಸುಭಾಷಿತ", "ಸಕಾರಾತ್ಮಕ ಚಿಂತನೆಯೇ ಯಶಸ್ಸಿನ ಮೊದಲ ಮೆಟ್ಟಿಲು", "ಪ್ರತಿದಿನದ ಚಿಕ್ಕ ಪ್ರಯತ್ನಗಳು ದೊಡ್ಡ ಸಾಧನೆಗೆ ದಾರಿಯಾಗುತ್ತವೆ.", "ಸ್ಫೂರ್ತಿ ವೇದಿಕೆ", "", "ಉತ್ತಮ ಚಿಂತನೆ"),
                    StudioLanguage.MALAYALAM to LocalizedTemplateCopy("ഇന്നത്തെ ചിന്ത", "ശുഭാപ്തിവിശ്വാസമാണ് വിജയത്തിന്റെ ആദ്യ പടി", "ചെറിയ പരിശ്രമങ്ങൾ വലിയ മാറ്റങ്ങൾ സൃഷ്ടിക്കും. പുഞ്ചിരിയോടെ മുന്നേറൂ.", "പ്രചോദന വേദി", "", "നല്ല ചിന്തകൾ"),
                    StudioLanguage.PUNJABI to LocalizedTemplateCopy("ਅੱਜ ਦਾ ਵਿਚਾਰ", "ਸਕਾਰਾਤਮਕ ਸੋਚ ਹੀ ਸਫਲਤਾ ਦੀ ਪਹਿਲੀ ਪੌੜੀ ਹੈ", "ਹਰ ਰੋਜ਼ ਦੀ ਮਿਹਨਤ ਅਤੇ ਹੌਸਲਾ ਮੰਜ਼ਿਲ ਤੱਕ ਲੈ ਜਾਂਦਾ ਹੈ।", "ਸੁਨਹਿਰੀ ਬੋਲ", "", "ਚੜ੍ਹਦੀ ਕਲਾ"),
                    StudioLanguage.ODIA to LocalizedTemplateCopy("ଆଜିର ସୁବିଚାର", "ସକାରାତ୍ମକ ଚିନ୍ତା ହିଁ ସଫଳତାର ପ୍ରଥମ ପାହାଚ", "ପ୍ରତିଦିନର ଛୋଟ ପ୍ରୟାସ ବଡ଼ ସଫଳତା ଆଣିଦିଏ।", "ପ୍ରେରଣା ମଞ୍ଚ", "", "ଶୁଭ ଚିନ୍ତା"),
                    StudioLanguage.ASSAMESE to LocalizedTemplateCopy("আজিৰ সুবচন", "ইতিবাচক চিন্তাই সফলতাৰ প্ৰথম খোজ", "প্ৰতিদিনে কৰা সৰু সৰু চেষ্টাই ডাঙৰ সপোন পূৰণ কৰে।", "প্ৰেৰণা মঞ্চ", "", "সুন্দৰ চিন্তা")
                )
            )
        ),

        // 2. Social Posts: 9:16 WhatsApp Status / Reel Cover
        PosterTemplate(
            id = "social_status_story",
            category = TemplateCategory.BUSINESS,
            emoji = "📱",
            defaultThemeId = "neon_pop",
            defaultBackdrop = PosterBackdropStyle.MINIMAL_BORDER,
            galleryTags = setOf(GalleryFilterCategory.SOCIAL_POSTS, GalleryFilterCategory.QUOTES),
            searchKeywords = "social post status story reel instagram whatsapp cover",
            defaultAspectRatio = PosterAspectRatio.STORY,
            copies = build12LangCopies(
                mapOf(
                    StudioLanguage.HINDI to LocalizedTemplateCopy("ट्रेंडिंग स्टेटस", "आज कुछ नया और खास करें!", "अपने दोस्तों और ग्राहकों तक अपने ब्रांड की चमक पहुंचाएं — अभी शेयर करें।", "स्टूडियो क्रिएटर", "+91 98765 43210", "WhatsApp व Instagram के लिए"),
                    StudioLanguage.ENGLISH to LocalizedTemplateCopy("Social Story", "Make Today Unforgettable!", "Share vibrant festival vibes, shop updates, and daily wishes with your circle in 1 tap.", "Creator Studio", "+91 98765 43210", "Made for Stories & Status"),
                    StudioLanguage.MARATHI to LocalizedTemplateCopy("सोशल स्टेटस", "आजचा दिवस खास बनवा!", "मित्र आणि ग्राहकांपर्यंत तुमच्या ब्रँडचा संदेश पोहोचवा.", "क्रिएटर स्टुडिओ", "+91 98765 43210", "स्टेटस आणि स्टोरीसाठी"),
                    StudioLanguage.BENGALI to LocalizedTemplateCopy("সোশ্যাল স্টোরি", "আজকের দিনটি বিশেষ করুন!", "বন্ধু ও গ্রাহকদের সাথে রঙিন শুভেচ্ছা ও আপডেট শেয়ার করুন।", "ক্রিয়েটর স্টুডিও", "+91 98765 43210", "স্ট্যাটাস ও স্টোরির জন্য"),
                    StudioLanguage.TAMIL to LocalizedTemplateCopy("சோஷியல் ஸ்டேட்டஸ்", "இன்றைய நாளை சிறப்பாக்குங்கள்!", "உங்கள் நண்பர்கள் மற்றும் வாடிக்கையாளர்களுடன் பகிருங்கள்.", "கிரியேட்டர் ஸ்டுடியோ", "+91 98765 43210", "ஸ்டோரி & ஸ்டேட்டஸ்"),
                    StudioLanguage.TELUGU to LocalizedTemplateCopy("సోషల్ స్టేటస్", "ఈ రోజును ప్రత్యేకంగా మార్చండి!", "మీ బ్రాండ్ శుభాకాంక్షలు మరియు ఆఫర్లను అందరితో షేర్ చేయండి.", "క్రియేటర్ స్టూడియో", "+91 98765 43210", "స్టేటస్ & స్టోరీల కోసం"),
                    StudioLanguage.GUJARATI to LocalizedTemplateCopy("સોશિયલ સ્ટેટસ", "આજનો દિવસ ખાસ બનાવો!", "મિત્રો અને ગ્રાહકો સુધી તમારા બ્રાન્ડનો સંદેશ પહોંચાડો.", "ક્રિએટર સ્ટુડિયો", "+91 98765 43210", "સ્ટોરી અને સ્ટેટસ માટે"),
                    StudioLanguage.KANNADA to LocalizedTemplateCopy("ಸೋಶಿಯಲ್ ಸ್ಟೇಟಸ್", "ಇಂದಿನ ದಿನವನ್ನು ವಿಶೇಷಗೊಳಿಸಿ!", "ನಿಮ್ಮ ಬ್ರಾಂಡ್ ಶುಭಾಶಯಗಳನ್ನು ಎಲ್ಲರೊಂದಿಗೆ ಹಂಚಿಕೊಳ್ಳಿ.", "ಕ್ರಿಯೇಟರ್ ಸ್ಟುಡಿಯೋ", "+91 98765 43210", "ಸ್ಟೇಟಸ್ ಮತ್ತು ಸ್ಟೋರಿಗಾಗಿ"),
                    StudioLanguage.MALAYALAM to LocalizedTemplateCopy("സോഷ്യൽ സ്റ്റാറ്റസ്", "ഇന്നത്തെ ദിവസം മനോഹരമാക്കൂ!", "നിങ്ങളുടെ ആശംസകളും ഓഫറുകളും പ്രിയപ്പെട്ടവരുമായി പങ്കിടൂ.", "ക്രിയേറ്റർ സ്റ്റുഡിയോ", "+91 98765 43210", "സ്റ്റോറി & സ്റ്റാറ്റസ്"),
                    StudioLanguage.PUNJABI to LocalizedTemplateCopy("ਸੋਸ਼ਲ ਸਟੇਟਸ", "ਅੱਜ ਦਾ ਦਿਨ ਖਾਸ ਬਣਾਓ!", "ਦੋਸਤਾਂ ਅਤੇ ਗਾਹਕਾਂ ਨਾਲ ਆਪਣੀ ਖੁਸ਼ੀ ਅਤੇ ਸੁਨੇਹਾ ਸਾਂਝਾ ਕਰੋ।", "ਕ੍ਰਿਏਟਰ ਸਟੂਡੀਓ", "+91 98765 43210", "ਸਟੇਟਸ ਅਤੇ ਸਟੋਰੀ ਲਈ"),
                    StudioLanguage.ODIA to LocalizedTemplateCopy("ସୋସିଆଲ୍ ଷ୍ଟାଟସ୍", "ଆଜିର ଦିନକୁ ସ୍ୱତନ୍ତ୍ର କରନ୍ତୁ!", "ଆପଣଙ୍କ ବ୍ରାଣ୍ଡର ଶୁଭେଚ୍ଛା ସମସ୍ତଙ୍କ ସହ ସେୟାର କରନ୍ତୁ।", "କ୍ରିଏଟର୍ ଷ୍ଟୁଡିଓ", "+91 98765 43210", "ଷ୍ଟୋରି ଓ ଷ୍ଟାଟସ୍ ପାଇଁ"),
                    StudioLanguage.ASSAMESE to LocalizedTemplateCopy("চ’চিয়েল ষ্টেটাছ", "আজিৰ দিনটো বিশেষ কৰক!", "আপোনাৰ ব্ৰেণ্ডৰ শুভেচ্ছা আৰু অফাৰ সকলোৰে সৈতে শ্বেয়াৰ কৰক।", "ক্ৰিয়েটৰ ষ্টুডিঅ’", "+91 98765 43210", "ষ্ট’ৰী আৰু ষ্টেটাছৰ বাবে")
                )
            )
        ),

        // 3. Banners: 16:9 Wide Festive / Shop Banner
        PosterTemplate(
            id = "festival_mega_banner",
            category = TemplateCategory.BUSINESS,
            emoji = "🎌",
            defaultThemeId = "bold_desi",
            defaultBackdrop = PosterBackdropStyle.FESTIVE_BANNER,
            galleryTags = setOf(GalleryFilterCategory.BANNERS, GalleryFilterCategory.FESTIVALS),
            searchKeywords = "banner wide 16:9 shop sale header youtube facebook",
            defaultAspectRatio = PosterAspectRatio.BANNER,
            copies = build12LangCopies(
                mapOf(
                    StudioLanguage.HINDI to LocalizedTemplateCopy("मेगा बैनर ऑफ़र", "त्योहार महोत्सव — सभी उत्पादों पर 30% छूट!", "परिवार संग शॉपिंग करें — प्रीमियम क्वालिटी, ताज़ा स्टॉक और विशेष उपहार।", "श्री गणेश एम्पोरियम", "+91 98765 43210", "मुख्य बाज़ार रोड"),
                    StudioLanguage.ENGLISH to LocalizedTemplateCopy("Wide Shop Banner", "Festive Mega Event — Flat 30% Savings!", "Fresh festive stock, trusted quality, and special combo perks waiting in store today.", "Shree Ganesh Emporium", "+91 98765 43210", "Main Market Road"),
                    StudioLanguage.MARATHI to LocalizedTemplateCopy("भव्य सेल बैनर", "सण महोत्सव — सर्व वस्तूंवर ३०% सूट!", "उत्कृष्ट दर्जा आणि नवीन कलेक्शनसह आजच आमच्या दालनाला भेट द्या.", "श्री गणेश एम्पोरियम", "+91 98765 43210", "मुख्य बाजार रोड"),
                    StudioLanguage.BENGALI to LocalizedTemplateCopy("মেগা ব্যানার", "উৎসব মহোৎসব — সব পণ্যে ৩০% ছাড়!", "নতুন সম্ভার ও সেরা গুণমান নিয়ে আজই চলে আসুন আমাদের দোকানে।", "শ্রী গণেশ এম্পোরিয়াম", "+91 98765 43210", "মেইন মার্কেট রোড"),
                    StudioLanguage.TAMIL to LocalizedTemplateCopy("மெகா பேனர்", "பண்டிகை திருவிழா — 30% சிறப்பு தள்ளுபடி!", "புதிய சேகரிப்புகள் மற்றும் சிறந்த தரத்துடன் இன்றே வருக.", "ஸ்ரீ கணேஷ் எம்போரியம்", "+91 98765 43210", "மெயின் மார்க்கெட் ரோடு"),
                    StudioLanguage.TELUGU to LocalizedTemplateCopy("మెగా బ్యానర్", "పండుగ మహోత్సవం — 30% భారీ తగ్గింపు!", "కొత్త కలెక్షన్ మరియు నాణ్యమైన వస్తువుల కోసం ఈ రోజే రండి.", "శ్రీ గణేష్ ఎంపోరియం", "+91 98765 43210", "మెయిన్ మార్కెట్ రోడ్"),
                    StudioLanguage.GUJARATI to LocalizedTemplateCopy("મેગા બેનર", "તહેવાર મહોત્સવ — ૩૦% ખાસ ડિસ્કાઉન્ટ!", "નવા કલેક્શન અને શ્રેષ્ઠ ગુણવત્તા માટે આજે જ પધારો.", "શ્રી ગણેશ એમ્પોરિયમ", "+91 98765 43210", "મેઇન માર્કેટ રોડ"),
                    StudioLanguage.KANNADA to LocalizedTemplateCopy("ಮೆಗಾ ಬ್ಯಾನರ್", "ಹಬ್ಬದ ಮಹೋತ್ಸವ — 30% ವಿಶೇಷ ರಿಯಾಯಿತಿ!", "ಹೊಸ ಸಂಗ್ರಹ ಮತ್ತು ಉತ್ತಮ ಗುಣಮಟ್ಟಕ್ಕಾಗಿ ಇಂದೇ ಭೇಟಿ ನೀಡಿ.", "ಶ್ರೀ ಗಣೇಶ ಎಂಪೋರಿಯಂ", "+91 98765 43210", "ಮೇನ್ ಮಾರ್ಕೆಟ್ ರೋಡ್"),
                    StudioLanguage.MALAYALAM to LocalizedTemplateCopy("മെഗാ ബാനർ", "ഉത്സവ മഹോത്സവം — 30% കിഴിവ്!", "പുതിയ ശേഖരവും മികച്ച ഗുണമേന്മയും — ഇന്നുതന്നെ വരൂ.", "ശ্রী ഗണേഷ് എംപോറിയം", "+91 98765 43210", "മെയിൻ മാർക്കറ്റ് റോഡ്"),
                    StudioLanguage.PUNJABI to LocalizedTemplateCopy("ਮੈਗਾ ਬੈਨਰ", "ਤਿਉਹਾਰ ਮਹੋਤਸਵ — 30% ਖਾਸ ਛੋਟ!", "ਨਵੀਂ ਕਲੈਕਸ਼ਨ ਅਤੇ ਵਧੀਆ ਕੁਆਲਿਟੀ ਲਈ ਅੱਜ ਹੀ ਆਓ।", "ਸ਼੍ਰੀ ਗਣੇਸ਼ ਇੰਪੋਰੀਅਮ", "+91 98765 43210", "ਮੇਨ ਮਾਰਕੀਟ ਰੋਡ"),
                    StudioLanguage.ODIA to LocalizedTemplateCopy("ମେଗା ବ୍ୟାନର୍", "ପାର୍ବଣ ମହୋତ୍ସବ — ୩୦% ରିହାତି!", "ନୂଆ କଲେକ୍ସନ୍ ଓ ଉତ୍ତମ ମାନ ପାଇଁ ଆଜି ହିଁ ଆସନ୍ତୁ।", "ଶ୍ରୀ ଗଣେଶ ଏମ୍ପୋରିୟମ୍", "+91 98765 43210", "ମେନ୍ ମାର୍କେଟ୍ ରୋଡ୍"),
                    StudioLanguage.ASSAMESE to LocalizedTemplateCopy("মেগা বেনাৰ", "উৎসৱ মহোৎসৱ — ৩০% ৰেহাই!", "নতুন সংগ্ৰহ আৰু উন্নত মানৰ বাবে আজিই আহক।", "শ্ৰী গণেশ এম্প’ৰিয়াম", "+91 98765 43210", "মেইন মাৰ্কেট ৰোড")
                )
            )
        ),

        // 4. Daily Wishes: Evening / Gratitude Wish
        PosterTemplate(
            id = "shubh_sandhya_wish",
            category = TemplateCategory.GREETINGS,
            emoji = "🌆",
            defaultThemeId = "peacock_teal",
            defaultBackdrop = PosterBackdropStyle.MANDALA_FRAME,
            galleryTags = setOf(GalleryFilterCategory.DAILY_WISHES, GalleryFilterCategory.SOCIAL_POSTS),
            searchKeywords = "evening shubh sandhya gratitude blessing daily wish",
            copies = build12LangCopies(
                mapOf(
                    StudioLanguage.HINDI to LocalizedTemplateCopy("शुभ संध्या", "आनंदमयी शुभ संध्या वंदन", "शाम की शांत बेला आपके जीवन में सुकून, आभार और मधुर मुस्कान लेकर आए।", "आपका शुभचिंतक", "", "सदा खुश रहें"),
                    StudioLanguage.ENGLISH to LocalizedTemplateCopy("Evening Wish", "Peaceful Evening & Warmth", "Pause, breathe deeply, and enjoy a calm evening surrounded by peace and gratitude.", "Warm Regards", "", "Stay Blessed Always"),
                    StudioLanguage.MARATHI to LocalizedTemplateCopy("शुभ संध्या", "शांत व आनंददायी शुभ संध्याकाळ", "आजची संध्याकाळ तुमच्या आयुष्यात समाधान आणि आनंद घेऊन येवो.", "आपला स्नेही", "", "सदैव आनंदी राहा"),
                    StudioLanguage.BENGALI to LocalizedTemplateCopy("শুভ সন্ধ্যা", "শান্তিময় শুভ সন্ধ্যার শুভেচ্ছা", "সন্ধ্যার প্রদীপের মতোই উজ্জ্বল হোক আপনার মন ও পরিবার।", "আপনার শুভানুধ্যায়ী", "", "ভালো থাকুন"),
                    StudioLanguage.TAMIL to LocalizedTemplateCopy("மாலை வணக்கம்", "அமைதியான இனிய மாலை வாழ்த்துக்கள்", "இன்றைய மாலைப் பொழுது உங்கள் மனதில் நிம்மதியும் மகிழ்ச்சியும் தரட்டும்.", "அன்புடன்", "", "நலம் பெறுக"),
                    StudioLanguage.TELUGU to LocalizedTemplateCopy("శుభ సాయంత్రం", "ప్రశాంతమైన శుభ సాయంత్రం", "ఈ సాయంత్రం మీ ఇంట ఆనందం మరియు ప్రశాంతత నింపాలని కోరుకుంటున్నాము.", "మీ శ్రేయోభిలాషి", "", "సంతోషంగా ఉండండి"),
                    StudioLanguage.GUJARATI to LocalizedTemplateCopy("શુભ સંધ્યા", "શાંતિપૂર્ણ અને આનંદમય સંધ્યા", "આજની સાંજ આપના પરિવાર માટે ખુશી અને સુકૂન લાવે.", "આપનો શુભેચ્છક", "", "સદા ખુશ રહો"),
                    StudioLanguage.KANNADA to LocalizedTemplateCopy("ಶುಭ ಸಂಜೆ", "ಶಾಂತಿಯುತ ಶುಭ ಸಂಜೆಯ ಶುಭಾಶಯ", "ಈ ಸಂಜೆಯು ನಿಮ್ಮ ಬಾಳಲ್ಲಿ ನೆಮ್ಮದಿ ಮತ್ತು ನಗುವನ್ನು ತರಲಿ.", "ನಿಮ್ಮ ಹಿತೈಷಿ", "", "ಸದಾ ಸಂತೋಷವಾಗಿರಿ"),
                    StudioLanguage.MALAYALAM to LocalizedTemplateCopy("ശുഭ സന്ധ്യ", "ശാന്തവും മനോഹരവുമായ സായാഹ്നം", "ഈ സന്ധ്യ നിങ്ങളുടെ ജീവിതത്തിൽ സമാധാനവും സന്തോഷവും നിറയ്ക്കട്ടെ.", "സ്നേഹപൂർവ്വം", "", "നന്മകൾ നേരുന്നു"),
                    StudioLanguage.PUNJABI to LocalizedTemplateCopy("ਸ਼ੁਭ ਸ਼ਾਮ", "ਸ਼ਾਂਤ ਅਤੇ ਖੁਸ਼ੀਆਂ ਭਰੀ ਸ਼ਾਮ", "ਅੱਜ ਦੀ ਸ਼ਾਮ ਤੁਹਾਡੇ ਘਰ ਵਿੱਚ ਸੁੱਖ ਅਤੇ ਚੈਨ ਲੈ ਕੇ ਆਵੇ।", "ਤੁਹਾਡਾ ਸ਼ੁਭਚਿੰਤਕ", "", "ਹਮੇਸ਼ਾ ਖੁਸ਼ ਰਹੋ"),
                    StudioLanguage.ODIA to LocalizedTemplateCopy("ଶୁଭ ସନ୍ଧ୍ୟା", "ଶାନ୍ତିମୟ ଶୁଭ ସନ୍ଧ୍ୟାର ଶୁଭେଚ୍ଛା", "ଆଜିର ସନ୍ଧ୍ୟା ଆପଣଙ୍କ ପରିବାରରେ ସୁଖ ଓ ଶାନ୍ତି ଭରିଦେଉ।", "ଆପଣଙ୍କ ଶୁଭେଚ୍ଛୁ", "", "ସଦା ଖୁସିରେ ରୁହନ୍ତୁ"),
                    StudioLanguage.ASSAMESE to LocalizedTemplateCopy("শুভ সন্ধিয়া", "শান্তিপূৰ্ণ শুভ সন্ধিয়াৰ শুভেচ্ছা", "আজিৰ সন্ধিয়াই আপোনাৰ মনলৈ শান্তি আৰু হাঁহি কঢ়িয়াই আনক।", "আপোনাৰ শুভাকাংক্ষী", "", "সদায় সুখী হওক")
                )
            )
        )
    )
}
