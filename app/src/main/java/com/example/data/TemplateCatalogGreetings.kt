package com.example.data

import com.example.model.LocalizedTemplateCopy
import com.example.model.PosterBackdropStyle
import com.example.model.PosterTemplate
import com.example.model.StudioLanguage
import com.example.model.TemplateCategory

internal object GreetingTemplates {
    val list: List<PosterTemplate> = listOf(
        PosterTemplate(
            id = "good_morning",
            category = TemplateCategory.GREETINGS,
            emoji = "☀️",
            defaultThemeId = "marigold_saffron",
            defaultBackdrop = PosterBackdropStyle.MANDALA_FRAME,
            copies = mapOf(
                StudioLanguage.HINDI to LocalizedTemplateCopy(
                    badge = "सुप्रभात",
                    title = "शुभ प्रभात वंदन",
                    message = "नया सवेरा आपके जीवन में सुख, शांति, समृद्धि और नई ऊर्जा लेकर आए।",
                    defaultName = "राजेश शर्मा एवं परिवार",
                    defaultPhone = "+91 98765 43210",
                    defaultAddress = "सदैव मुस्कुराते रहें"
                ),
                StudioLanguage.ENGLISH to LocalizedTemplateCopy(
                    badge = "Good Morning",
                    title = "Warm Morning Wishes",
                    message = "May this bright morning bring peace, positive energy, and joyful moments to your day.",
                    defaultName = "Sharma Family & Friends",
                    defaultPhone = "+91 98765 43210",
                    defaultAddress = "Have a Blessed Day"
                ),
                StudioLanguage.MARATHI to LocalizedTemplateCopy(
                    badge = "सुप्रभात",
                    title = "मंगलमय सुप्रभात",
                    message = "नवीन पहाट तुमच्या आयुष्यात आनंद, आरोग्य आणि भरभराट घेऊन येवो.",
                    defaultName = "देशमुख परिवार",
                    defaultPhone = "+91 98765 43210",
                    defaultAddress = "आनंदी राहा, निरोगी राहा"
                ),
                StudioLanguage.BENGALI to LocalizedTemplateCopy(
                    badge = "সুপ্রভাত",
                    title = "শুভ সকালের শুভেচ্ছা",
                    message = "নতুন সকাল আপনার জীবনে আনন্দ, শান্তি ও সাফল্য বয়ে আনুক।",
                    defaultName = "চট্টোপাধ্যায় পরিবার",
                    defaultPhone = "+91 98765 43210",
                    defaultAddress = "সুন্দর কাটুক আজকের দিন"
                ),
                StudioLanguage.TAMIL to LocalizedTemplateCopy(
                    badge = "காலை வணக்கம்",
                    title = "இனிய காலை வணக்கம்",
                    message = "இந்த இனிய காலை உங்கள் வாழ்வில் மகிழ்ச்சி, அமைதி மற்றும் வெற்றியைத் தரட்டும்.",
                    defaultName = "அருண் குடும்பத்தினர்",
                    defaultPhone = "+91 98765 43210",
                    defaultAddress = "நல்லதே நினைப்போம்"
                ),
                StudioLanguage.TELUGU to LocalizedTemplateCopy(
                    badge = "శుభోదయం",
                    title = "శుభోదయ శుభాకాంక్షలు",
                    message = "ఈ కొత్త ఉదయం మీ జీవితంలో ఆనందం, ఆరోగ్యం మరియు విజయాన్ని తీసుకురావాలని కోరుకుంటున్నాను.",
                    defaultName = "రావు కుటుంబం",
                    defaultPhone = "+91 98765 43210",
                    defaultAddress = "మీ రోజు శుభప్రదంగా ఉండుగాక"
                ),
                StudioLanguage.GUJARATI to LocalizedTemplateCopy(
                    badge = "સુપ્રભાત",
                    title = "શુભ સવારની શુભેચ્છા",
                    message = "આજની નવી સવાર તમારા જીવનમાં સુખ, શાંતિ અને સમૃદ્ધિ લાવે તેવી પ્રાર્થના.",
                    defaultName = "પટેલ પરિવાર",
                    defaultPhone = "+91 98765 43210",
                    defaultAddress = "હંમેશા હસતા રહો"
                ),
                StudioLanguage.KANNADA to LocalizedTemplateCopy(
                    badge = "ಶುಭೋದಯ",
                    title = "ಶುಭೋದಯ ಶುಭಾಶಯಗಳು",
                    message = "ಈ ಹೊಸ ಮುಂಜಾನೆ ನಿಮ್ಮ ಬಾಳಲ್ಲಿ ಸುಖ, ಶಾಂತಿ ಮತ್ತು ಸಂತೋಷವನ್ನು ತರಲಿ.",
                    defaultName = "ಕುಲಕರ್ಣಿ ಕುಟುಂಬ",
                    defaultPhone = "+91 98765 43210",
                    defaultAddress = "ನಿಮ್ಮ ದಿನ ಶುಭವಾಗಲಿ"
                ),
                StudioLanguage.MALAYALAM to LocalizedTemplateCopy(
                    badge = "സുപ്രഭാതം",
                    title = "സ്നേഹപൂർവ്വം സുപ്രഭാതം",
                    message = "ഈ പുതിയ പ്രഭാതം നിങ്ങളുടെ ജീവിതത്തിൽ സന്തോഷവും സമാധാനവും ഐശ്വര്യവും നൽകട്ടെ.",
                    defaultName = "മേനോൻ കുടുംബം",
                    defaultPhone = "+91 98765 43210",
                    defaultAddress = "ശുഭദിനം നേരുന്നു"
                ),
                StudioLanguage.PUNJABI to LocalizedTemplateCopy(
                    badge = "ਸ਼ੁਭ ਸਵੇਰ",
                    title = "ਪਿਆਰ ਭਰੀ ਸਤਿ ਸ੍ਰੀ ਅਕਾਲ",
                    message = "ਇਹ ਨਵੀਂ ਸਵੇਰ ਤੁਹਾਡੀ ਜ਼ਿੰਦਗੀ ਵਿੱਚ ਖੁਸ਼ੀਆਂ, ਸਿਹਤ ਅਤੇ ਤਰੱਕੀ ਲੈ ਕੇ ਆਵੇ।",
                    defaultName = "ਗਿੱਲ ਪਰਿਵਾਰ",
                    defaultPhone = "+91 98765 43210",
                    defaultAddress = "ਹਮੇਸ਼ਾ ਚੜ੍ਹਦੀ ਕਲਾ ਵਿੱਚ ਰਹੋ"
                ),
                StudioLanguage.ODIA to LocalizedTemplateCopy(
                    badge = "ସୁପ୍ରଭାତ",
                    title = "ଶୁଭ ସକାଳର ଅଭିନନ୍ଦନ",
                    message = "ଆଜିର ଏହି ସୁନ୍ଦର ସକାଳ ଆପଣଙ୍କ ଜୀବନରେ ସୁଖ, ଶାନ୍ତି ଓ ସମୃଦ୍ଧି ଆଣୁ।",
                    defaultName = "ମହାନ୍ତି ପରିବାର",
                    defaultPhone = "+91 98765 43210",
                    defaultAddress = "ଆପଣଙ୍କ ଦିନ ମଙ୍ଗଳମୟ ହେଉ"
                ),
                StudioLanguage.ASSAMESE to LocalizedTemplateCopy(
                    badge = "সুপ্ৰভাত",
                    title = "শুভ ৰাতিপুৱাৰ শুভেচ্ছা",
                    message = "নতুন পুৱাই আপোনাৰ জীৱনলৈ সুখ, শান্তি আৰু সফলতা কঢ়িয়াই আনক।",
                    defaultName = "বৰুৱা পৰিয়াল",
                    defaultPhone = "+91 98765 43210",
                    defaultAddress = "আজিৰ দিনটো শুভ হওক"
                )
            )
        ),
        PosterTemplate(
            id = "good_night",
            category = TemplateCategory.GREETINGS,
            emoji = "🌙",
            defaultThemeId = "midnight_diya",
            defaultBackdrop = PosterBackdropStyle.MINIMAL_BORDER,
            copies = mapOf(
                StudioLanguage.HINDI to LocalizedTemplateCopy(
                    badge = "शुभ रात्रि",
                    title = "शांत एवं सुखद रात्रि",
                    message = "दिन भर की थकान भुलाकर मीठे सपनों के साथ विश्राम करें। कल का दिन नई उम्मीद लाए।",
                    defaultName = "अनिल वर्मा",
                    defaultPhone = "+91 98765 43210",
                    defaultAddress = "शुभ रात्रि, मधुर स्वप्न"
                ),
                StudioLanguage.ENGLISH to LocalizedTemplateCopy(
                    badge = "Good Night",
                    title = "Peaceful Good Night",
                    message = "Let go of today's worries and rest under the calm night sky. Brighter joys await tomorrow.",
                    defaultName = "Warm Wishes",
                    defaultPhone = "+91 98765 43210",
                    defaultAddress = "Sweet Dreams"
                ),
                StudioLanguage.MARATHI to LocalizedTemplateCopy(
                    badge = "शुभ रात्री",
                    title = "शांत आणि सुखद रात्र",
                    message = "आजचा थकवा विसरून गोड स्वप्नांसह निद्रा घ्या. उद्याचा दिवस नवीन उमेद घेऊन येवो.",
                    defaultName = "कुलकर्णी परिवार",
                    defaultPhone = "+91 98765 43210",
                    defaultAddress = "शुभ रात्री"
                ),
                StudioLanguage.BENGALI to LocalizedTemplateCopy(
                    badge = "শুভ রাত্রি",
                    title = "শান্ত ও সুন্দর রাত্রি",
                    message = "সারাদিনের ক্লান্তি ভুলে মিষ্টি স্বপ্নে ডুবে যান। আগামীকাল নতুন আশা নিয়ে আসুক।",
                    defaultName = "সেন পরিবার",
                    defaultPhone = "+91 98765 43210",
                    defaultAddress = "ভালো থাকুন, শুভ রাত্রি"
                ),
                StudioLanguage.TAMIL to LocalizedTemplateCopy(
                    badge = "இனிய இரவு",
                    title = "அமைதியான இரவு வணக்கம்",
                    message = "இன்றைய கவலைகளை மறந்து இனிய கனவுகளுடன் ஓய்வெடுங்கள். நாளை புதிய நம்பிக்கை பிறக்கும்.",
                    defaultName = "கார்த்திக் குடும்பம்",
                    defaultPhone = "+91 98765 43210",
                    defaultAddress = "இனிய கனவுகள்"
                ),
                StudioLanguage.TELUGU to LocalizedTemplateCopy(
                    badge = "శుభ రాత్రి",
                    title = "శాంతియుతమైన శుభ రాత్రి",
                    message = "రోజు అలసటను మరచి మధురమైన కలలతో విశ్రాంతి తీసుకోండి. రేపు కొత్త ఆశలను తెస్తుంది.",
                    defaultName = "శర్మ కుటుంబం",
                    defaultPhone = "+91 98765 43210",
                    defaultAddress = "మధుర స్వప్నాలు"
                ),
                StudioLanguage.GUJARATI to LocalizedTemplateCopy(
                    badge = "શુભ રાત્રિ",
                    title = "શાંત અને સુખદ રાત્રિ",
                    message = "આજનો થાક ભૂલી મીઠા સપનાઓ સાથે આરામ કરો. આવતીકાલ નવી આશા લાવે.",
                    defaultName = "મહેતા પરિવાર",
                    defaultPhone = "+91 98765 43210",
                    defaultAddress = "શુભ રાત્રિ"
                ),
                StudioLanguage.KANNADA to LocalizedTemplateCopy(
                    badge = "ಶುಭ ರಾತ್ರಿ",
                    title = "ಶಾಂತಿಯುತ ಶುಭ ರಾತ್ರಿ",
                    message = "ಇಂದಿನ ದಣಿವನ್ನು ಮರೆತು ಸಿಹಿ ಕನಸುಗಳೊಂದಿಗೆ ವಿಶ್ರಾಂತಿ ಪಡೆಯಿರಿ.",
                    defaultName = "ರಾವ್ ಕುಟುಂಬ",
                    defaultPhone = "+91 98765 43210",
                    defaultAddress = "ಶುಭ ರಾತ್ರಿ"
                ),
                StudioLanguage.MALAYALAM to LocalizedTemplateCopy(
                    badge = "ശുഭരാത്രി",
                    title = "സമാധാനപൂർണ്ണമായ ശുഭരാത്രി",
                    message = "ഇന്നത്തെ ക്ഷീണമെല്ലാം മറന്ന് മനോഹരമായ സ്വപ്നങ്ങളോടെ ഉറങ്ങുക.",
                    defaultName = "നായർ കുടുംബം",
                    defaultPhone = "+91 98765 43210",
                    defaultAddress = "ശുഭരാത്രി"
                ),
                StudioLanguage.PUNJABI to LocalizedTemplateCopy(
                    badge = "ਸ਼ੁਭ ਰਾਤ",
                    title = "ਮਿੱਠੇ ਸੁਪਨਿਆਂ ਭਰੀ ਰਾਤ",
                    message = "ਦਿਨ ਭਰ ਦੀ ਥਕਾਵਟ ਭੁੱਲ ਕੇ ਸ਼ਾਂਤੀ ਨਾਲ ਆਰਾਮ ਕਰੋ। ਕੱਲ੍ਹ ਦਾ ਦਿਨ ਖੁਸ਼ੀਆਂ ਭਰਿਆ ਹੋਵੇ।",
                    defaultName = "ਸੰਧੂ ਪਰਿਵਾਰ",
                    defaultPhone = "+91 98765 43210",
                    defaultAddress = "ਸ਼ੁਭ ਰਾਤਰੀ"
                ),
                StudioLanguage.ODIA to LocalizedTemplateCopy(
                    badge = "ଶୁଭ ରାତ୍ରି",
                    title = "ଶାନ୍ତିପୂର୍ଣ୍ଣ ଶୁଭ ରାତ୍ରି",
                    message = "ଦିନର କ୍ଳାନ୍ତି ଭୁଲି ମଧୁର ସ୍ୱପ୍ନ ସହ ବିଶ୍ରାମ ନିଅନ୍ତୁ। ଆସନ୍ତାକାଲି ନୂଆ ଆଶା ଆଣୁ।",
                    defaultName = "ପଟ୍ଟନାୟକ ପରିବାର",
                    defaultPhone = "+91 98765 43210",
                    defaultAddress = "ଶୁଭ ରାତ୍ରି"
                ),
                StudioLanguage.ASSAMESE to LocalizedTemplateCopy(
                    badge = "শুভ ৰাত্ৰি",
                    title = "শান্তিময় শুভ ৰাত্ৰি",
                    message = "দিনটোৰ ভাগৰ পাহৰি মিঠা সপোনৰ সৈতে জিৰণি লওক। কাইলৈ নতুন আশা আহিব।",
                    defaultName = "দাস পৰিয়াল",
                    defaultPhone = "+91 98765 43210",
                    defaultAddress = "শুভ ৰাত্ৰি"
                )
            )
        ),
        PosterTemplate(
            id = "suvichar",
            category = TemplateCategory.GREETINGS,
            emoji = "🪷",
            defaultThemeId = "ivory_temple",
            defaultBackdrop = PosterBackdropStyle.MANDALA_FRAME,
            copies = mapOf(
                StudioLanguage.HINDI to LocalizedTemplateCopy(
                    badge = "आज का सुविचार",
                    title = "सफलता का मूल मंत्र",
                    message = "सच्ची मेहनत और सकारात्मक सोच के आगे हर कठिन राह भी आसान हो जाती है।",
                    defaultName = "प्रेरणा केंद्र",
                    defaultPhone = "+91 98765 43210",
                    defaultAddress = "निरंतर प्रयास ही विजय है"
                ),
                StudioLanguage.ENGLISH to LocalizedTemplateCopy(
                    badge = "Daily Thought",
                    title = "Wisdom for Today",
                    message = "Small consistent efforts every single day quietly build extraordinary achievements.",
                    defaultName = "Daily Inspiration",
                    defaultPhone = "+91 98765 43210",
                    defaultAddress = "Keep Growing Forward"
                ),
                StudioLanguage.MARATHI to LocalizedTemplateCopy(
                    badge = "आजचा सुविचार",
                    title = "यशाचा मूलमंत्र",
                    message = "प्रामाणिक कष्ट आणि सकारात्मक विचार यांच्या जोरावर कोणतेही ध्येय साध्य करता येते.",
                    defaultName = "प्रेरणा मंच",
                    defaultPhone = "+91 98765 43210",
                    defaultAddress = "सदैव प्रयत्नशील राहा"
                ),
                StudioLanguage.BENGALI to LocalizedTemplateCopy(
                    badge = "আজকের সুবচন",
                    title = "সাফল্যের মূলমন্ত্র",
                    message = "নিষ্ঠা ও ইতিবাচক চিন্তার সামনে জীবনের প্রতিটি কঠিন পথ সহজ হয়ে যায়।",
                    defaultName = "প্রেরণা কেন্দ্র",
                    defaultPhone = "+91 98765 43210",
                    defaultAddress = "এগিয়ে চলুন আত্মবিশ্বাসে"
                ),
                StudioLanguage.TAMIL to LocalizedTemplateCopy(
                    badge = "இன்றைய சிந்தனை",
                    title = "வெற்றியின் ரகசியம்",
                    message = "விடாமுயற்சியும் நேர்மறை எண்ணமும் இருந்தால் எந்தத் தடையும் வெற்றிப் படியாக மாறும்.",
                    defaultName = "சிந்தனைக் களம்",
                    defaultPhone = "+91 98765 43210",
                    defaultAddress = "முயற்சி திருவினையாக்கும்"
                ),
                StudioLanguage.TELUGU to LocalizedTemplateCopy(
                    badge = "నేటి సుభాషితం",
                    title = "విజయానికి సోపానం",
                    message = "నిరంతర శ్రమ మరియు సానుకూల ఆలోచనతో ప్రతి కష్టమైన మార్గం సులభమవుతుంది.",
                    defaultName = "ప్రేరణ వేదిక",
                    defaultPhone = "+91 98765 43210",
                    defaultAddress = "ముందుకు సాగుతూ ఉండండి"
                ),
                StudioLanguage.GUJARATI to LocalizedTemplateCopy(
                    badge = "આજનો સુવિચાર",
                    title = "સફળતાનો મૂળમંત્ર",
                    message = "સાચી મહેનત અને સકારાત્મક વિચારોથી દરેક મુશ્કેલ રસ્તો પણ સરળ બની જાય છે.",
                    defaultName = "પ્રેરણા કેન્દ્ર",
                    defaultPhone = "+91 98765 43210",
                    defaultAddress = "સતત પ્રયાસ જ વિજય છે"
                ),
                StudioLanguage.KANNADA to LocalizedTemplateCopy(
                    badge = "ಇಂದಿನ ಸುಭಾಷಿತ",
                    title = "ಯಶಸ್ಸಿನ ಮೂಲಮಂತ್ರ",
                    message = "ನಿರಂತರ ಶ್ರಮ ಮತ್ತು ಸಕಾರಾತ್ಮಕ ಚಿಂತನೆಯ ಮುಂದೆ ಪ್ರತಿಯೊಂದು ಕಷ್ಟದ ದಾರಿಯೂ ಸುಲಭವಾಗುತ್ತದೆ.",
                    defaultName = "ಸ್ಫೂರ್ತಿ ಕೇಂದ್ರ",
                    defaultPhone = "+91 98765 43210",
                    defaultAddress = "ಪ್ರಯತ್ನವೇ ಪರಮ ಧರ್ಮ"
                ),
                StudioLanguage.MALAYALAM to LocalizedTemplateCopy(
                    badge = "ഇന്നത്തെ ചിന്ത",
                    title = "വിജയത്തിൻ്റെ താക്കോൽ",
                    message = "കഠിനാധ്വാനവും ശുഭാപ്തിവിശ്വാസവും ഉണ്ടെങ്കിൽ ഏത് പ്രയാസമുള്ള വഴിയും എളുപ്പമാകും.",
                    defaultName = "പ്രചോദന വേദി",
                    defaultPhone = "+91 98765 43210",
                    defaultAddress = "മുന്നോട്ട് കുതിക്കുക"
                ),
                StudioLanguage.PUNJABI to LocalizedTemplateCopy(
                    badge = "ਅੱਜ ਦਾ ਸੁਵਿਚਾਰ",
                    title = "ਸਫਲਤਾ ਦਾ ਮੂਲ ਮੰਤਰ",
                    message = "ਸੱਚੀ ਮਿਹਨਤ ਅਤੇ ਸਕਾਰਾਤਮਕ ਸੋਚ ਨਾਲ ਹਰ ਮੁਸ਼ਕਲ ਰਾਹ ਵੀ ਆਸਾਨ ਹੋ ਜਾਂਦੀ ਹੈ।",
                    defaultName = "ਪ੍ਰੇਰਣਾ ਮੰਚ",
                    defaultPhone = "+91 98765 43210",
                    defaultAddress = "ਮਿਹਨਤ ਕਦੇ ਵਿਅਰਥ ਨਹੀਂ ਜਾਂਦੀ"
                ),
                StudioLanguage.ODIA to LocalizedTemplateCopy(
                    badge = "ଆଜିର ସୁବିଚାର",
                    title = "ସଫଳତାର ମୂଳମନ୍ତ୍ର",
                    message = "ନିଷ୍ଠାପର ପରିଶ୍ରମ ଓ ସକାରାତ୍ମକ ଚିନ୍ତାଧାରା ଆଗରେ ପ୍ରତିଟି କଠିନ ପଥ ସହଜ ହୋଇଯାଏ।",
                    defaultName = "ପ୍ରେରଣା କେନ୍ଦ୍ର",
                    defaultPhone = "+91 98765 43210",
                    defaultAddress = "ନିରନ୍ତର ପ୍ରୟାସ ଜାରି ରଖନ୍ତୁ"
                ),
                StudioLanguage.ASSAMESE to LocalizedTemplateCopy(
                    badge = "আজিৰ সুবচন",
                    title = "সফলতাৰ মূলমন্ত্ৰ",
                    message = "সঁচা পৰিশ্ৰম আৰু ইতিবাচক চিন্তাৰ আগত প্ৰতিটো কঠিন পথ সহজ হৈ পৰে।",
                    defaultName = "প্ৰেৰণা মঞ্চ",
                    defaultPhone = "+91 98765 43210",
                    defaultAddress = "নিৰন্তৰ প্ৰচেষ্টাই জীৱন গঢ়ে"
                )
            )
        )
    )
}
