package com.example.ai

import com.example.model.PosterBackdropStyle
import com.example.model.StudioLanguage

data class QuickPresetCopy(
    val chipLabel: String,
    val badge: String,
    val headline: String,
    val message: String,
    val topic: String
)

data class IndianQuickPreset(
    val id: String,
    val scenario: AiScenario,
    val emoji: String,
    val themeId: String,
    val backdropStyle: PosterBackdropStyle,
    val copies: Map<StudioLanguage, QuickPresetCopy>
) {
    fun copyFor(language: StudioLanguage): QuickPresetCopy =
        copies[language] ?: copies[StudioLanguage.ENGLISH] ?: copies.values.first()
}

object IndianQuickPresets {

    private data class ScenarioPresetSpec(
        val id: String,
        val scenario: AiScenario,
        val emoji: String,
        val themeId: String,
        val backdrop: PosterBackdropStyle,
        val localizedLabels: Map<StudioLanguage, String>,
        val localizedHeadlines: Map<StudioLanguage, String>,
        val localizedMessages: Map<StudioLanguage, String>
    )

    private val shopOfferSpecs = listOf(
        ScenarioPresetSpec(
            id = "shop_mega_sale",
            scenario = AiScenario.SHOP_OFFER,
            emoji = "🔥",
            themeId = "bold_desi",
            backdrop = PosterBackdropStyle.MINIMAL_BORDER,
            localizedLabels = mapOf(
                StudioLanguage.HINDI to "त्योहार महा सेल",
                StudioLanguage.ENGLISH to "Festive Mega Sale",
                StudioLanguage.MARATHI to "सणासुदीचा महासेल",
                StudioLanguage.BENGALI to "উৎসব মেগা সেল",
                StudioLanguage.TAMIL to "பண்டிகை மெகா சேல்",
                StudioLanguage.TELUGU to "పండుగ మెగా సేల్",
                StudioLanguage.GUJARATI to "ફેસ્ટિવલ મેગા સેલ",
                StudioLanguage.KANNADA to "ಹಬ್ಬದ ಮೆಗಾ ಸೇಲ್",
                StudioLanguage.MALAYALAM to "ഫെസ്റ്റിവൽ മെഗാ സെയിൽ",
                StudioLanguage.PUNJABI to "ਤਿਉਹਾਰ ਮੇਗਾ ਸੇਲ",
                StudioLanguage.ODIA to "ପାର୍ବଣ ମେଗା ସେଲ୍",
                StudioLanguage.ASSAMESE to "উৎসৱ মেগা চেল"
            ),
            localizedHeadlines = mapOf(
                StudioLanguage.HINDI to "त्योहार महा सेल — 30% तक छूट!",
                StudioLanguage.ENGLISH to "Festive Mega Sale — Up to 30% Off!",
                StudioLanguage.MARATHI to "सणासुदीचा महासेल — ३०% पर्यंत सूट!",
                StudioLanguage.BENGALI to "উৎসব মেগা সেল — ৩০% পর্যন্ত ছাড়!",
                StudioLanguage.TAMIL to "பண்டிகை மெகா சேல் — 30% வரை தள்ளுபடி!",
                StudioLanguage.TELUGU to "పండుగ మెగా సేల్ — 30% వరకు తగ్గింపు!",
                StudioLanguage.GUJARATI to "ફેસ્ટિવલ મેગા સેલ — ૩૦% સુધી છૂટ!",
                StudioLanguage.KANNADA to "ಹಬ್ಬದ ಮೆಗಾ ಸೇಲ್ — 30% ವರೆಗೆ ರಿಯಾಯಿತಿ!",
                StudioLanguage.MALAYALAM to "ഫെസ്റ്റിവൽ മെഗാ സെയിൽ — 30% വരെ കിഴിവ്!",
                StudioLanguage.PUNJABI to "ਤਿਉਹਾਰ ਮੇਗਾ ਸੇਲ — 30% ਤੱਕ ਛੋਟ!",
                StudioLanguage.ODIA to "ପାର୍ବଣ ମେଗା ସେଲ୍ — ୩୦% ପର୍ଯ୍ୟନ୍ତ ରିହାତି!",
                StudioLanguage.ASSAMESE to "উৎসৱ মেগা চেল — ৩০% লৈকে ৰেহাই!"
            ),
            localizedMessages = mapOf(
                StudioLanguage.HINDI to "ताज़ा कलेक्शन, भरोसेमंद क्वालिटी और परिवार संग खरीदारी पर शानदार बचत। आज ही पधारें!",
                StudioLanguage.ENGLISH to "Fresh seasonal stock, trusted quality, and unbeatable family savings. Visit our store today!",
                StudioLanguage.MARATHI to "नवीन कलेक्शन, विश्वासू दर्जा आणि कुटुंबासह खरेदीवर जबरदस्त बचत. आजच भेट द्या!",
                StudioLanguage.BENGALI to "নতুন কালেকশন, সেরা মান ও পরিবারের সবার জন্য আকর্ষণীয় ছাড়। আজই চলে আসুন!",
                StudioLanguage.TAMIL to "புதிய கலெக்‌ஷன், நம்பகமான தரம் மற்றும் குடும்ப சேமிப்பு சலுகைகள். இன்றே வருகை தாருங்கள்!",
                StudioLanguage.TELUGU to "కొత్త కలెక్షన్, నాణ్యమైన వస్తువులు మరియు కుటుంబ షాపింగ్ పై భారీ ఆదా. ఈ రోజే రండి!",
                StudioLanguage.GUJARATI to "નવું કલેક્શન, શ્રેષ્ઠ ગુણવત્તા અને પરિવાર માટે ધમાકેદાર બચત. આજે જ મુલાકાત લો!",
                StudioLanguage.KANNADA to "ಹೊಸ ಸಂಗ್ರಹ, ಉತ್ತಮ ಗುಣಮಟ್ಟ ಮತ್ತು ಕುಟುಂಬದ ಖರೀದಿಗೆ ಭರ್ಜರಿ ಉಳಿತಾಯ. ಇಂದೇ ಭೇಟಿ ನೀಡಿ!",
                StudioLanguage.MALAYALAM to "പുതിയ ശേഖരം, മികച്ച ഗുണമേന്മ, ആകർഷകമായ വിലക്കിഴിവ്. ഇന്നുതന്നെ കട സന്ദർശിക്കൂ!",
                StudioLanguage.PUNJABI to "ਨਵੀਂ ਕਲੈਕਸ਼ਨ, ਵਧੀਆ ਕੁਆਲਿਟੀ ਅਤੇ ਪਰਿਵਾਰਕ ਖਰੀਦਦਾਰੀ 'ਤੇ ਸ਼ਾਨਦਾਰ ਬਚਤ। ਅੱਜ ਹੀ ਪਧਾਰੋ!",
                StudioLanguage.ODIA to "ନୂଆ କଲେକ୍ସନ୍, ଉତ୍ତମ ଗୁଣବତ୍ତା ଓ ପରିବାର ସହ କିଣାକିଣିରେ ବିଶେଷ ରିହାତି। ଆଜି ହିଁ ଆସନ୍ତୁ!",
                StudioLanguage.ASSAMESE to "নতুন সংগ্ৰহ, উন্নত মানদণ্ড আৰু পৰিয়ালৰ বজাৰত বিশেষ ৰেহাই। আজিই আমাৰ দোকানলৈ আহক!"
            )
        ),
        ScenarioPresetSpec(
            id = "shop_new_arrival",
            scenario = AiScenario.SHOP_OFFER,
            emoji = "✨",
            themeId = "peacock_teal",
            backdrop = PosterBackdropStyle.MANDALA_FRAME,
            localizedLabels = mapOf(
                StudioLanguage.HINDI to "नया कलेक्शन आया",
                StudioLanguage.ENGLISH to "New Stock Arrival",
                StudioLanguage.MARATHI to "नवीन स्टॉक दाखल",
                StudioLanguage.BENGALI to "নতুন স্টক এসেছে",
                StudioLanguage.TAMIL to "புதிய வரவுகள்",
                StudioLanguage.TELUGU to "కొత్త స్టాక్ వచ్చింది",
                StudioLanguage.GUJARATI to "નવો સ્ટોક આવ્યો છે",
                StudioLanguage.KANNADA to "ಹೊಸ ಸ್ಟಾಕ್ ಬಂದಿದೆ",
                StudioLanguage.MALAYALAM to "പുതിയ സ്റ്റോക്ക് എത്തി",
                StudioLanguage.PUNJABI to "ਨਵਾਂ ਸਟਾਕ ਆ ਗਿਆ",
                StudioLanguage.ODIA to "ନୂଆ ଷ୍ଟକ୍ ପହଞ୍ଚିଛି",
                StudioLanguage.ASSAMESE to "নতুন ষ্টক আহিল"
            ),
            localizedHeadlines = mapOf(
                StudioLanguage.HINDI to "बिल्कुल नया कलेक्शन अब उपलब्ध है!",
                StudioLanguage.ENGLISH to "Brand New Collection Now In Store!",
                StudioLanguage.MARATHI to "नवीन व आकर्षक कलेक्शन आता उपलब्ध!",
                StudioLanguage.BENGALI to "একদম নতুন কালেকশন এখন দোকানে!",
                StudioLanguage.TAMIL to "புத்தம் புதிய கலெக்‌ஷன் இப்போது கடையில்!",
                StudioLanguage.TELUGU to "సరికొత్త కలెక్షన్ ఇప్పుడు స్టోర్ లో సిద్ధం!",
                StudioLanguage.GUJARATI to "બિલકુલ નવું કલેક્શન હવે સ્ટોરમાં!",
                StudioLanguage.KANNADA to "ಹೊಸ ಟ್ರೆಂಡಿಂಗ್ ಸಂಗ್ರಹ ಈಗ ಲಭ್ಯ!",
                StudioLanguage.MALAYALAM to "പുത്തൻ ട്രെൻഡിംഗ് കളക്ഷൻ ഇപ്പോൾ കടയിൽ!",
                StudioLanguage.PUNJABI to "ਬਿਲਕੁਲ ਨਵੀਂ ਕਲੈਕਸ਼ਨ ਹੁਣ ਸਟੋਰ ਵਿੱਚ!",
                StudioLanguage.ODIA to "ସମ୍ପୂର୍ଣ୍ଣ ନୂଆ କଲେକ୍ସନ୍ ଏବେ ଦୋକାନରେ!",
                StudioLanguage.ASSAMESE to "সম্পূৰ্ণ নতুন সংগ্ৰহ এতিয়া আমাৰ দোকানত!"
            ),
            localizedMessages = mapOf(
                StudioLanguage.HINDI to "मनपसंद डिज़ाइन और वाजिब दाम — स्टॉक खत्म होने से पहले अपनी पसंद बुक करें।",
                StudioLanguage.ENGLISH to "Handpicked designs at honest local prices — drop in early to grab your favorites.",
                StudioLanguage.MARATHI to "निवडक डिझाईन्स आणि योग्य दर — आवडीची वस्तू आजच बुक करा.",
                StudioLanguage.BENGALI to "সেরা ডিজাইন আর সাধ্যের মধ্যে দাম — স্টক ফুরানোর আগেই সংগ্রহ করুন।",
                StudioLanguage.TAMIL to "சிறந்த வடிவமைப்புகள் மற்றும் நியாயமான விலை — இன்றே நேரில் வாருங்கள்.",
                StudioLanguage.TELUGU to "అందమైన డిజైన్లు మరియు సరసమైన ధరలు — ఇప్పుడే విచ్చేసి ఎంచుకోండి.",
                StudioLanguage.GUJARATI to "શ્રેષ્ઠ ડિઝાઇન અને વ્યાજબી ભાવ — આજે જ પધારી મનપસંદ પસંદગી કરો.",
                StudioLanguage.KANNADA to "ಆಯ್ದ ವಿನ್ಯಾಸಗಳು ಮತ್ತು ಕೈಗೆಟುಕುವ ದರ — ಇಂದೇ ಬಂದು ನೋಡಿ.",
                StudioLanguage.MALAYALAM to "മനോഹരമായ ഡിസൈനുകളും മിതമായ നിരക്കും — ഇന്നുതന്നെ വരൂ.",
                StudioLanguage.PUNJABI to "ਵਧੀਆ ਡਿਜ਼ਾਈਨ ਅਤੇ ਸਹੀ ਕੀਮਤਾਂ — ਅੱਜ ਹੀ ਆਪਣੀ ਪਸੰਦ ਬੁੱਕ ਕਰੋ।",
                StudioLanguage.ODIA to "ସୁନ୍ଦର ଡିଜାଇନ୍ ଓ ସୁଲଭ ଦାମ୍ — ଷ୍ଟକ୍ ସରିବା ପୂର୍ବରୁ ଆଜି ଆସନ୍ତୁ।",
                StudioLanguage.ASSAMESE to "মনপছন্দৰ ডিজাইন আৰু সঠিক দাম — পলম নকৰি আজিই আহক।"
            )
        ),
        ScenarioPresetSpec(
            id = "shop_free_delivery",
            scenario = AiScenario.SHOP_OFFER,
            emoji = "🛵",
            themeId = "kumkum_gold",
            backdrop = PosterBackdropStyle.MINIMAL_BORDER,
            localizedLabels = mapOf(
                StudioLanguage.HINDI to "फ़्री होम डिलीवरी",
                StudioLanguage.ENGLISH to "Free Home Delivery",
                StudioLanguage.MARATHI to "मोफत घरपोच सेवा",
                StudioLanguage.BENGALI to "ফ্রি হোম ডেলিভারি",
                StudioLanguage.TAMIL to "இலவச ஹோம் டெலிவரி",
                StudioLanguage.TELUGU to "ఉచిత హోమ్ డెలివరీ",
                StudioLanguage.GUJARATI to "ફ્રી હોમ ડિલિવરી",
                StudioLanguage.KANNADA to "ಉಚಿತ ಹೋಮ್ ಡೆಲಿವರಿ",
                StudioLanguage.MALAYALAM to "സൗജന്യ ഹോം ഡെലിവറി",
                StudioLanguage.PUNJABI to "ਮੁਫ਼ਤ ਹੋਮ ਡਿਲੀਵਰੀ",
                StudioLanguage.ODIA to "ମାଗଣା ହୋମ୍ ଡେଲିଭରି",
                StudioLanguage.ASSAMESE to "বিনামূলীয়া হোম ডেলিভাৰী"
            ),
            localizedHeadlines = mapOf(
                StudioLanguage.HINDI to "अब WhatsApp से ऑर्डर करें — फ़्री डिलीवरी!",
                StudioLanguage.ENGLISH to "Order on WhatsApp — Fast Free Delivery!",
                StudioLanguage.MARATHI to "आता WhatsApp वर ऑर्डर करा — मोफत घरपोच!",
                StudioLanguage.BENGALI to "এখন WhatsApp-এ অর্ডার করুন — ফ্রি ডেলিভারি!",
                StudioLanguage.TAMIL to "WhatsApp-இல் ஆர்டர் செய்யுங்கள் — இலவச டெலிவரி!",
                StudioLanguage.TELUGU to "WhatsApp లో ఆర్డర్ చేయండి — ఉచిత డెలివరీ!",
                StudioLanguage.GUJARATI to "હવે WhatsApp પર ઓર્ડર કરો — ફ્રી ડિલિવરી!",
                StudioLanguage.KANNADA to "WhatsApp ನಲ್ಲಿ ಆರ್ಡರ್ ಮಾಡಿ — ಉಚಿತ ಡೆಲಿವರಿ!",
                StudioLanguage.MALAYALAM to "WhatsApp വഴി ഓർഡർ ചെയ്യൂ — സൗജന്യ ഡെലിവറി!",
                StudioLanguage.PUNJABI to "WhatsApp 'ਤੇ ਆਰਡਰ ਕਰੋ — ਮੁਫ਼ਤ ਡਿਲੀਵਰੀ!",
                StudioLanguage.ODIA to "WhatsApp ରେ ଅର୍ଡର କରନ୍ତୁ — ମାଗଣା ଡେଲିଭରି!",
                StudioLanguage.ASSAMESE to "WhatsApp-ত অৰ্ডাৰ কৰক — বিনামূলীয়া ডেলিভাৰী!"
            ),
            localizedMessages = mapOf(
                StudioLanguage.HINDI to "ताज़ा सामान सीधे आपके घर तक। नीचे दिए नंबर पर अभी कॉल या मैसेज करें!",
                StudioLanguage.ENGLISH to "Fresh products delivered right to your doorstep. Call or message below to order now!",
                StudioLanguage.MARATHI to "ताजे व दर्जेदार साहित्य थेट आपल्या दारी. खालील नंबरवर संपर्क साधा!",
                StudioLanguage.BENGALI to "তাজা ও খাঁটি সামগ্রী সরাসরি আপনার বাড়িতে পৌঁছে যাবে। নিচের নম্বরে যোগাযোগ করুন!",
                StudioLanguage.TAMIL to "தரமான பொருட்கள் நேரடியாக உங்கள் வீட்டிற்கே! கீழே உள்ள எண்ணில் தொடர்பு கொள்ளவும்.",
                StudioLanguage.TELUGU to "నాణ్యమైన వస్తువులు నేరుగా మీ ఇంటి వద్దకే. ఆర్డర్ కోసం క్రింది నంబర్ కు కాల్ చేయండి!",
                StudioLanguage.GUJARATI to "તાજો અને શુદ્ધ સામાન સીધો આપના ઘરે. હમણાં જ નીચેના નંબર પર મેસેજ કરો!",
                StudioLanguage.KANNADA to "ಗುಣಮಟ್ಟದ ವಸ್ತುಗಳು ನೇರವಾಗಿ ನಿಮ್ಮ ಮನೆ ಬಾಗಿಲಿಗೆ. ಈಗಲೇ ಕರೆ ಮಾಡಿ!",
                StudioLanguage.MALAYALAM to "മികച്ച ഉൽപ്പന്നങ്ങൾ നിങ്ങളുടെ വീട്ടുമുറ്റത്തേക്ക്. താഴെയുള്ള നമ്പറിൽ ബന്ധപ്പെടൂ!",
                StudioLanguage.PUNJABI to "ਤਾਜ਼ਾ ਅਤੇ ਵਧੀਆ ਸਮਾਨ ਸਿੱਧਾ ਤੁਹਾਡੇ ਘਰ ਤੱਕ। ਹੁਣੇ ਕਾਲ ਜਾਂ ਮੈਸੇਜ ਕਰੋ!",
                StudioLanguage.ODIA to "ତାଜା ଓ ଉତ୍ତମ ସାମଗ୍ରୀ ସିଧା ଆପଣଙ୍କ ଘରେ। ଏବେ ତଳେ ଥିବା ନମ୍ବରରେ ଯୋଗାଯୋଗ କରନ୍ତୁ!",
                StudioLanguage.ASSAMESE to "সতেজ আৰু উৎকৃষ্ট সামগ্ৰী পোনপটীয়াকৈ আপোনাৰ ঘৰলৈ। তলৰ নম্বৰত কল বা মেছেজ কৰক!"
            )
        )
    )

    private val motivationSpecs = listOf(
        ScenarioPresetSpec(
            id = "mot_shubh_prabhat",
            scenario = AiScenario.DAILY_MOTIVATION,
            emoji = "☀️",
            themeId = "marigold_saffron",
            backdrop = PosterBackdropStyle.MANDALA_FRAME,
            localizedLabels = mapOf(
                StudioLanguage.HINDI to "सुप्रभात शायरी",
                StudioLanguage.ENGLISH to "Morning Positivity",
                StudioLanguage.MARATHI to "सुप्रभात सुविचार",
                StudioLanguage.BENGALI to "সুপ্রভাত ভাবনা",
                StudioLanguage.TAMIL to "காலை சிந்தனை",
                StudioLanguage.TELUGU to "శుభోదయ సందేశం",
                StudioLanguage.GUJARATI to "સુપ્રભાત સુવિચાર",
                StudioLanguage.KANNADA to "ಶುಭೋದಯ ಸುಭಾಷಿತ",
                StudioLanguage.MALAYALAM to "സുപ്രഭാത ചിന്ത",
                StudioLanguage.PUNJABI to "ਸ਼ੁਭ ਸਵੇਰ ਵਿਚਾਰ",
                StudioLanguage.ODIA to "ସୁପ୍ରଭାତ ସୁବିଚାର",
                StudioLanguage.ASSAMESE to "সুপ্ৰভাত চিন্তা"
            ),
            localizedHeadlines = mapOf(
                StudioLanguage.HINDI to "सुप्रभात — मुस्कान से दिन संवारें",
                StudioLanguage.ENGLISH to "Good Morning — Rise & Shine!",
                StudioLanguage.MARATHI to "सुप्रभात — हसऱ्या मनाने नवी सुरुवात",
                StudioLanguage.BENGALI to "সুপ্রভাত — হাসিমুখে নতুন সকাল",
                StudioLanguage.TAMIL to "இனிய காலை வணக்கம்!",
                StudioLanguage.TELUGU to "శుభోదయం — కొత్త ఆశతో ఆరంభం",
                StudioLanguage.GUJARATI to "સુપ્રભાત — સ્મિત સાથે નવી સવાર",
                StudioLanguage.KANNADA to "ಶುಭೋದಯ — ನಗುವಿನೊಂದಿಗೆ ದಿನ ಆರಂಭಿಸಿ",
                StudioLanguage.MALAYALAM to "സുപ്രഭാതം — പുഞ്ചിരിയോടെ തുടങ്ങാം",
                StudioLanguage.PUNJABI to "ਸ਼ੁਭ ਸਵੇਰ — ਚੜ੍ਹਦੀ ਕਲਾ ਨਾਲ ਦਿਨ ਸ਼ੁਰੂ ਕਰੋ",
                StudioLanguage.ODIA to "ସୁପ୍ରଭାତ — ହସଖୁସିରେ ନୂଆ ସକାଳ",
                StudioLanguage.ASSAMESE to "সুপ্ৰভাত — হাঁহিৰে আৰম্ভ কৰক দিনটো"
            ),
            localizedMessages = mapOf(
                StudioLanguage.HINDI to "सूरज की हर किरण कहती है — जो बीत गया उसे जाने दो, आज कुछ नया कर दिखाने की ठान लो!",
                StudioLanguage.ENGLISH to "Every sunrise whispers softly: let go of yesterday and step into today with courage and kindness.",
                StudioLanguage.MARATHI to "सकाळचा प्रत्येक किरण सांगतो — कालचा ताण सोडा आणि नव्या उमेदीने आजचे पाऊल उचला!",
                StudioLanguage.BENGALI to "ভোরের প্রতিটি আলো বলে — নতুন আশা নিয়ে এগিয়ে চলো, আজকের দিনটি তোমারই!",
                StudioLanguage.TAMIL to "புதிய விடியல் தரும் நம்பிக்கை — நேற்றைய கவலைகளை விட்டுவிட்டு புன்னகையுடன் முன்னேறுங்கள்!",
                StudioLanguage.TELUGU to "ఉదయపు ప్రతి కిరణం కొత్త ధైర్యాన్ని ఇస్తుంది — చిరునవ్వుతో ఈ రోజును గెలవండి!",
                StudioLanguage.GUJARATI to "સવારનું દરેક કિરણ કહે છે — ગઈકાલ ભૂલી નવી ઉર્જા અને સ્મિત સાથે આગળ વધો!",
                StudioLanguage.KANNADA to "ಪ್ರತಿ ಸೂರ್ಯೋದಯವೂ ಹೊಸ ಭರವಸೆ ತರುತ್ತದೆ — ನಗುವಿನಿಂದ ಇಂದಿನ ದಿನವನ್ನು ಸುಂದರಗೊಳಿಸಿ!",
                StudioLanguage.MALAYALAM to "ഓരോ പ്രഭാതവും പുതിയ പ്രതീക്ഷയാണ് — ധൈര്യത്തോടും പുഞ്ചിരിയോടും മുന്നോട്ടു പോകാം!",
                StudioLanguage.PUNJABI to "ਸਵੇਰ ਦੀ ਹਰ ਕਿਰਨ ਕਹਿੰਦੀ ਹੈ — ਹੌਸਲੇ ਤੇ ਮੁਸਕਾਨ ਨਾਲ ਅੱਜ ਦਾ ਦਿਨ ਖ਼ੂਬਸੂਰਤ ਬਣਾਓ!",
                StudioLanguage.ODIA to "ସକାଳର ପ୍ରତିଟି କିରଣ କହେ — ନୂଆ ଉତ୍ସାହ ଓ ହସ ସହ ଆଜିର ଦିନକୁ ସୁନ୍ଦର କର!",
                StudioLanguage.ASSAMESE to "ৰাতিপুৱাৰ প্ৰতিটো কিৰণে কয় — নতুন আশা আৰু সাহসেৰে আজিৰ দিনটো উজ্জ্বল কৰক!"
            )
        ),
        ScenarioPresetSpec(
            id = "mot_karma_success",
            scenario = AiScenario.DAILY_MOTIVATION,
            emoji = "🚀",
            themeId = "midnight_diya",
            backdrop = PosterBackdropStyle.MINIMAL_BORDER,
            localizedLabels = mapOf(
                StudioLanguage.HINDI to "मेहनत और सफलता",
                StudioLanguage.ENGLISH to "Hard Work & Success",
                StudioLanguage.MARATHI to "परिश्रम आणि यश",
                StudioLanguage.BENGALI to "পরিশ্রম ও সাফল্য",
                StudioLanguage.TAMIL to "உழைப்பும் வெற்றியும்",
                StudioLanguage.TELUGU to "శ్రమ మరియు విజయం",
                StudioLanguage.GUJARATI to "મહેનત અને સફળતા",
                StudioLanguage.KANNADA to "ಪರಿಶ್ರಮ ಮತ್ತು ಯಶಸ್ಸು",
                StudioLanguage.MALAYALAM to "പരിശ്രമവും വിജയവും",
                StudioLanguage.PUNJABI to "ਮਿਹਨਤ ਅਤੇ ਕਾਮਯਾਬੀ",
                StudioLanguage.ODIA to "ପରିଶ୍ରମ ଓ ସଫଳତା",
                StudioLanguage.ASSAMESE to "পৰিশ্ৰম আৰু সফলতা"
            ),
            localizedHeadlines = mapOf(
                StudioLanguage.HINDI to "सच्ची मेहनत कभी व्यर्थ नहीं जाती",
                StudioLanguage.ENGLISH to "Consistent Effort Builds Greatness",
                StudioLanguage.MARATHI to "सतत परिश्रम यशाची किल्ली आहे",
                StudioLanguage.BENGALI to "নিরলস চেষ্টাই সাফল্যের চাবিকাঠি",
                StudioLanguage.TAMIL to "விடாமுயற்சியே வெற்றியின் திறவுகோல்",
                StudioLanguage.TELUGU to "నిరంతర శ్రమతోనే ఘన విజయం",
                StudioLanguage.GUJARATI to "સાચી મહેનત હંમેશા રંગ લાવે છે",
                StudioLanguage.KANNADA to "ನಿರಂತರ ಶ್ರಮವೇ ದೊಡ್ಡ ಯಶಸ್ಸಿನ ಗುಟ್ಟು",
                StudioLanguage.MALAYALAM to "സ്ഥിരമായ പരിശ്രമം വിജയത്തിലേക്ക് നയിക്കും",
                StudioLanguage.PUNJABI to "ਸੱਚੀ ਮਿਹਨਤ ਕਦੇ ਬੇਕਾਰ ਨਹੀਂ ਜਾਂਦੀ",
                StudioLanguage.ODIA to "ସଚ୍ଚା ପରିଶ୍ରମ ସର୍ବଦା ସଫଳତା ଆଣେ",
                StudioLanguage.ASSAMESE to "নিৰলস পৰিশ্ৰমেই সফলতাৰ চাবিকাঠি"
            ),
            localizedMessages = mapOf(
                StudioLanguage.HINDI to "मंज़िल उन्हीं को मिलती है जिनके सपनों में जान होती है — पंखों से कुछ नहीं होता, हौसलों से उड़ान होती है!",
                StudioLanguage.ENGLISH to "Small disciplined steps repeated every day quietly turn big dreams into real milestones.",
                StudioLanguage.MARATHI to "लहान पण प्रामाणिक पावले दररोज टाकली, की मोठी स्वप्ने सहज पूर्ण होतात.",
                StudioLanguage.BENGALI to "প্রতিদিনের ছোট ছোট প্রচেষ্টাই একদিন বড় স্বপ্নের বাস্তব রূপ দেয়।",
                StudioLanguage.TAMIL to "தினமும் எடுக்கும் சிறிய முயற்சிகளே நாளை பெரிய சாதனையாக மாறும்.",
                StudioLanguage.TELUGU to "రోజూ వేసే చిన్న అడుగులే రేపటి పెద్ద విజయాలకు పునాది అవుతాయి.",
                StudioLanguage.GUJARATI to "રોજનું નાનું પણ મક્કમ પગલું એક દિવસ મોટા સપનાને સાકાર કરે છે.",
                StudioLanguage.KANNADA to "ಪ್ರತಿದಿನದ ಚಿಕ್ಕ ಪ್ರಯತ್ನವೇ ದೊಡ್ಡ ಗುರಿಯನ್ನು ತಲುಪಲು ದಾರಿಯಾಗುತ್ತದೆ.",
                StudioLanguage.MALAYALAM to "ഓരോ ദിവസത്തെയും ചെറിയ പരിശ്രമങ്ങളാണ് വലിയ വിജയങ്ങളായി മാറുന്നത്.",
                StudioLanguage.PUNJABI to "ਮੰਜ਼ਿਲਾਂ ਹੌਸਲਿਆਂ ਨਾਲ ਮਿਲਦੀਆਂ ਨੇ — ਹਰ ਰੋਜ਼ ਸੱਚੀ ਲਗਨ ਨਾਲ ਅੱਗੇ ਵਧਦੇ ਰਹੋ!",
                StudioLanguage.ODIA to "ପ୍ରତିଦିନର ଛୋଟ ଛୋଟ ପ୍ରୟାସ ହିଁ ବଡ଼ ସ୍ୱପ୍ନକୁ ସାକାର କରିଥାଏ।",
                StudioLanguage.ASSAMESE to "প্ৰতিদিনৰ সৰু সৰু চেষ্টাই এদিন ডাঙৰ সপোন বাস্তৱত ৰূপান্তৰ কৰে।"
            )
        ),
        ScenarioPresetSpec(
            id = "mot_chai_shayari",
            scenario = AiScenario.DAILY_MOTIVATION,
            emoji = "☕",
            themeId = "ivory_temple",
            backdrop = PosterBackdropStyle.MANDALA_FRAME,
            localizedLabels = mapOf(
                StudioLanguage.HINDI to "चाय और दिल की बात",
                StudioLanguage.ENGLISH to "Chai & Warm Thought",
                StudioLanguage.MARATHI to "चहा आणि गोड विचार",
                StudioLanguage.BENGALI to "চা আর মনের কথা",
                StudioLanguage.TAMIL to "தேநீரும் புன்னகையும்",
                StudioLanguage.TELUGU to "టీ మరియు చిరునవ్వు",
                StudioLanguage.GUJARATI to "ચા અને દિલની વાત",
                StudioLanguage.KANNADA to "ಚಹಾ ಮತ್ತು ಶುಭ ಮಾತು",
                StudioLanguage.MALAYALAM to "ചായയും നല്ല ചിന്തയും",
                StudioLanguage.PUNJABI to "ਚਾਹ ਅਤੇ ਦਿਲ ਦੀ ਗੱਲ",
                StudioLanguage.ODIA to "ଚା ଓ ମନର କଥା",
                StudioLanguage.ASSAMESE to "চাহ আৰু মনৰ কথা"
            ),
            localizedHeadlines = mapOf(
                StudioLanguage.HINDI to "गरमागरम चाय और अपनों की मुस्कान",
                StudioLanguage.ENGLISH to "Warm Chai, Calm Mind & Good Vibes",
                StudioLanguage.MARATHI to "गरमागरम चहा आणि निखळ आनंद",
                StudioLanguage.BENGALI to "এক কাপ চা আর প্রাণখোলা হাসি",
                StudioLanguage.TAMIL to "சூடான தேநீரும் இனிமையான மனதும்",
                StudioLanguage.TELUGU to "వేడి టీ తో ప్రశాంతమైన మనస్సు",
                StudioLanguage.GUJARATI to "ગરમાગરમ ચા અને હળવું સ્મિત",
                StudioLanguage.KANNADA to "ಬಿಸಿ ಚಹಾ ಮತ್ತು ನೆಮ್ಮದಿಯ ಮಾತು",
                StudioLanguage.MALAYALAM to "ഒരു കപ്പ് ചായയും ശാന്തമായ മനസ്സും",
                StudioLanguage.PUNJABI to "ਗਰਮਾ-ਗਰਮ ਚਾਹ ਤੇ ਸੱਜਣਾਂ ਦੀ ਯਾਦ",
                StudioLanguage.ODIA to "ଗରମ ଚା ଓ ଆପଣାର ହସ",
                StudioLanguage.ASSAMESE to "একাপ গৰম চাহ আৰু মিঠা হাঁহি"
            ),
            localizedMessages = mapOf(
                StudioLanguage.HINDI to "रिश्तों में मिठास और चाय में इलायची हो, तो हर शाम किसी त्योहार से कम नहीं लगती!",
                StudioLanguage.ENGLISH to "A warm cup of chai, a thankful heart, and genuine smiles make any ordinary day feel festive.",
                StudioLanguage.MARATHI to "मनात आपुलकी आणि हातात चहाचा कप असेल, तर प्रत्येक दिवस उत्सवासारखा वाटतो.",
                StudioLanguage.BENGALI to "সম্পর্কে ভালোবাসা আর হাতে এক কাপ চা থাকলে প্রতিটি বিকেলই আনন্দময়।",
                StudioLanguage.TAMIL to "அன்பான மனிதர்களும் ஒரு கோப்பை தேநீரும் இருந்தால் எந்த நாளும் அழகாகும்.",
                StudioLanguage.TELUGU to "ఆత్మీయుల పలకరింపు, ఒక కప్పు టీ ఉంటే ఏ రోజైనా పండుగలాగే ఉంటుంది.",
                StudioLanguage.GUJARATI to "સંબંધોમાં મીઠાશ અને કપમાં ગરમ ચા હોય તો દરેક સાંજ સુંદર બની જાય છે.",
                StudioLanguage.KANNADA to "ಪ್ರೀತಿಯ ಮಾತು ಮತ್ತು ಒಂದು ಕಪ್ ಚಹಾ ಇದ್ದರೆ ಪ್ರತಿದಿನವೂ ಸಂಭ್ರಮವೇ ಸರಿ.",
                StudioLanguage.MALAYALAM to "സ്നേഹമുള്ളവരും ഒരു കപ്പ് ചായയും കൂടെയുണ്ടെങ്കിൽ ഏതു ദിവസവും സുന്ദരമാണ്.",
                StudioLanguage.PUNJABI to "ਰਿਸ਼ਤਿਆਂ ਵਿੱਚ ਮਿਠਾਸ ਤੇ ਚਾਹ ਵਿੱਚ ਇਲਾਇਚੀ ਹੋਵੇ, ਤਾਂ ਹਰ ਸ਼ਾਮ ਤਿਉਹਾਰ ਬਣ ਜਾਂਦੀ ਏ!",
                StudioLanguage.ODIA to "ସମ୍ପର୍କରେ ମିଠାସ ଓ ହାତରେ ଗରମ ଚା କପ୍ ଥିଲେ ପ୍ରତିଟି ସନ୍ଧ୍ୟା ସୁନ୍ଦର ଲାଗେ।",
                StudioLanguage.ASSAMESE to "সম্পৰ্কত মৰম আৰু হাতত একাপ চাহ থাকিলে প্ৰতিটো সন্ধিয়াই উৎসৱ যেন লাগে।"
            )
        )
    )

    private val eventInviteSpecs = listOf(
        ScenarioPresetSpec(
            id = "invite_grand_opening",
            scenario = AiScenario.EVENT_INVITE,
            emoji = "🎀",
            themeId = "kumkum_gold",
            backdrop = PosterBackdropStyle.FESTIVE_BANNER,
            localizedLabels = mapOf(
                StudioLanguage.HINDI to "भव्य शुभारंभ निमंत्रण",
                StudioLanguage.ENGLISH to "Shop Grand Opening",
                StudioLanguage.MARATHI to "भव्य उद्घाटन सोहळा",
                StudioLanguage.BENGALI to "শুভ উদ্বোধন আমন্ত্রণ",
                StudioLanguage.TAMIL to "திறப்பு விழா அழைப்பு",
                StudioLanguage.TELUGU to "శుభారంభ ఆహ్వానం",
                StudioLanguage.GUJARATI to "ભવ્ય શુભારંભ આમંત્રણ",
                StudioLanguage.KANNADA to "ಭವ್ಯ ಉದ್ಘಾಟನಾ ಆಹ್ವಾನ",
                StudioLanguage.MALAYALAM to "ഉദ്ഘാടന ക്ഷണം",
                StudioLanguage.PUNJABI to "ਸ਼ਾਨਦਾਰ ਉਦਘਾਟਨ ਸੱਦਾ",
                StudioLanguage.ODIA to "ଶୁଭ ଉଦ୍‌ଘାଟନ ନିମନ୍ତ୍ରଣ",
                StudioLanguage.ASSAMESE to "শুভ উদ্বোধনী নিমন্ত্ৰণ"
            ),
            localizedHeadlines = mapOf(
                StudioLanguage.HINDI to "भव्य शुभारंभ — सस्नेह आमंत्रण",
                StudioLanguage.ENGLISH to "You're Invited — Grand Opening!",
                StudioLanguage.MARATHI to "भव्य उद्घाटन सोहळा — सस्नेह निमंत्रण",
                StudioLanguage.BENGALI to "শুভ উদ্বোধন — সাদর আমন্ত্রণ",
                StudioLanguage.TAMIL to "மகத்தான திறப்பு விழா அழைப்பிதழ்",
                StudioLanguage.TELUGU to "భవ్య శుభారంభ వేడుకకు ఆహ్వానం",
                StudioLanguage.GUJARATI to "ભવ્ય શુભારંભ — સ્નેહભર્યું આમંત્રણ",
                StudioLanguage.KANNADA to "ಭವ್ಯ ಉದ್ಘಾಟನಾ ಸಮಾರಂಭಕ್ಕೆ ಆಹ್ವಾನ",
                StudioLanguage.MALAYALAM to "മഹത്തായ ഉദ്ഘാടന ചടങ്ങിലേക്ക് ക്ഷണം",
                StudioLanguage.PUNJABI to "ਸ਼ਾਨਦਾਰ ਉਦਘਾਟਨ — ਪਿਆਰ ਭਰਿਆ ਸੱਦਾ",
                StudioLanguage.ODIA to "ଶୁଭ ଉଦ୍‌ଘାଟନ — ସାଦର ନିମନ୍ତ୍ରଣ",
                StudioLanguage.ASSAMESE to "শুভ উদ্বোধন — সাদৰ নিমন্ত্ৰণ"
            ),
            localizedMessages = mapOf(
                StudioLanguage.HINDI to "हमारे नए प्रतिष्ठान के शुभ अवसर पर सपरिवार पधारकर अपना स्नेह व आशीर्वाद प्रदान करें।",
                StudioLanguage.ENGLISH to "Join us with family and friends to celebrate our brand new store launch and special opening offers.",
                StudioLanguage.MARATHI to "आमच्या नवीन दालनाच्या उद्घाटन सोहळ्यास सपरिवार उपस्थित राहून शुभाशीर्वाद द्यावेत ही विनंती.",
                StudioLanguage.BENGALI to "আমাদের নতুন প্রতিষ্ঠানের শুভ উদ্বোধনে সপরিবারে উপস্থিত থেকে অনুষ্ঠানকে আনন্দময় করে তুলুন।",
                StudioLanguage.TAMIL to "எங்கள் புதிய கடையின் திறப்பு விழாவிற்கு குடும்பத்துடன் வருகை தந்து வாழ்த்துமாறு அன்புடன் அழைக்கிறோம்.",
                StudioLanguage.TELUGU to "మా నూతన షాప్ ప్రారంభోత్సవ శుభ సందర్భంలో కుటుంబ సమేతంగా విచ్చేసి ఆశీర్వదించగలరు.",
                StudioLanguage.GUJARATI to "અમારી નવી દુકાનના શુભારંભ પ્રસંગે સહપરિવાર પધારી અમારો ઉત્સાह વધારશો.",
                StudioLanguage.KANNADA to "ನಮ್ಮ ನೂತನ ಮಳಿಗೆಯ ಉದ್ಘಾಟನಾ ಸಮಾರಂಭಕ್ಕೆ ಕುಟುಂಬ ಸಮೇತ ಆಗಮಿಸಿ ಹಾರೈಸಲು ವಿನಂತಿ.",
                StudioLanguage.MALAYALAM to "ഞങ്ങളുടെ പുതിയ സ്ഥാപനത്തിന്റെ ഉദ്ഘാടന ചടങ്ങിൽ കുടുംബസമേതം പങ്കെടുക്കാൻ സ്നേഹപൂർവ്വം ക്ഷണിക്കുന്നു.",
                StudioLanguage.PUNJABI to "ਸਾਡੀ ਨਵੀਂ ਦੁਕਾਨ ਦੇ ਸ਼ੁਭ ਉਦਘਾਟਨ ਮੌਕੇ ਪਰਿਵਾਰ ਸਮੇਤ ਪਧਾਰ ਕੇ ਅਸੀਸਾਂ ਦੇਣ ਦੀ ਕ੍ਰਿਪਾ ਕਰਨੀ ਜੀ।",
                StudioLanguage.ODIA to "ଆମର ନୂତନ ପ୍ରତିଷ୍ଠାନର ଶୁଭ ଉଦ୍‌ଘାଟନରେ ସପରିବାର ଯୋଗଦେଇ ଆଶୀର୍ବାଦ ପ୍ରଦାନ କରନ୍ତୁ।",
                StudioLanguage.ASSAMESE to "আমাৰ নতুন প্ৰতিষ্ঠানৰ শুভ উদ্বোধনী অনুষ্ঠানত সপৰিয়ালে উপস্থিত থাকি আশীৰ্বাদ দিবলৈ অনুৰোধ জনালোঁ।"
            )
        ),
        ScenarioPresetSpec(
            id = "invite_birthday_bash",
            scenario = AiScenario.EVENT_INVITE,
            emoji = "🎂",
            themeId = "gulal_rose",
            backdrop = PosterBackdropStyle.MANDALA_FRAME,
            localizedLabels = mapOf(
                StudioLanguage.HINDI to "जन्मदिन पार्टी निमंत्रण",
                StudioLanguage.ENGLISH to "Birthday Celebration",
                StudioLanguage.MARATHI to "वाढदिवस सोहळा निमंत्रण",
                StudioLanguage.BENGALI to "জন্মদিন উদযাপন আমন্ত্রণ",
                StudioLanguage.TAMIL to "பிறந்தநாள் விழா அழைப்பு",
                StudioLanguage.TELUGU to "పుట్టినరోజు వేడుక ఆహ్వానం",
                StudioLanguage.GUJARATI to "જન્મદિવસ ઉજવણી આમંત્રણ",
                StudioLanguage.KANNADA to "ಹುಟ್ಟುಹಬ್ಬದ ಆಹ್ವಾನ",
                StudioLanguage.MALAYALAM to "പിറന്നാൾ ആഘോഷ ക്ഷണം",
                StudioLanguage.PUNJABI to "ਜਨਮਦਿਨ ਪਾਰਟੀ ਸੱਦਾ",
                StudioLanguage.ODIA to "ଜନ୍ମଦିନ ଉତ୍ସବ ନିମନ୍ତ୍ରଣ",
                StudioLanguage.ASSAMESE to "জন্মদিনৰ পাৰ্টি নিমন্ত্ৰণ"
            ),
            localizedHeadlines = mapOf(
                StudioLanguage.HINDI to "जन्मदिन उत्सव में पधारें!",
                StudioLanguage.ENGLISH to "Let's Celebrate — Birthday Invite!",
                StudioLanguage.MARATHI to "वाढदिवसाच्या आनंदी सोहळ्यास या!",
                StudioLanguage.BENGALI to "জন্মদিনের আনন্দে আমন্ত্রণ!",
                StudioLanguage.TAMIL to "பிறந்தநாள் கொண்டாட்ட அழைப்பு!",
                StudioLanguage.TELUGU to "పుట్టినరోజు సంబరానికి ఆహ్వానం!",
                StudioLanguage.GUJARATI to "જન્મદિવસની ઉજવણીમાં પધારો!",
                StudioLanguage.KANNADA to "ಹುಟ್ಟುಹಬ್ಬದ ಸಂಭ್ರಮಕ್ಕೆ ಸ್ವಾಗತ!",
                StudioLanguage.MALAYALAM to "പിറന്നാൾ ആഘോഷത്തിലേക്ക് സ്വാഗതം!",
                StudioLanguage.PUNJABI to "ਜਨਮਦਿਨ ਦੇ ਜਸ਼ਨ ਵਿੱਚ ਜ਼ਰੂਰ ਆਓ!",
                StudioLanguage.ODIA to "ଜନ୍ମଦିନର ଖୁସିରେ ଯୋଗ ଦିଅନ୍ତୁ!",
                StudioLanguage.ASSAMESE to "জন্মদিনৰ আনন্দত যোগ দিয়ক!"
            ),
            localizedMessages = mapOf(
                StudioLanguage.HINDI to "केक, संगीत और अपनों की हंसी — इस खास शाम को यादगार बनाने के लिए आपका इंतज़ार रहेगा!",
                StudioLanguage.ENGLISH to "Cake, laughter, and cherished memories await — come celebrate this joyful milestone with us!",
                StudioLanguage.MARATHI to "केक, गाणी आणि आनंदाच्या गप्पा — या खास संध्याकाळी तुमची उपस्थिती हवीच!",
                StudioLanguage.BENGALI to "কেক, আনন্দ আর প্রিয়জনদের হাসি — এই সুন্দর সন্ধ্যায় আপনার উপস্থিতি একান্ত কাম্য!",
                StudioLanguage.TAMIL to "இனிப்பு, மகிழ்ச்சி மற்றும் அன்பான நினைவுகளுடன் பிறந்தநாள் விழாவில் கலந்துகொள்ள வாருங்கள்!",
                StudioLanguage.TELUGU to "కేక్, ఆనందం మరియు మధుర జ్ఞాపకాలతో కూడిన ఈ పుట్టినరోజు వేడుకకు తప్పక విచ్చేయండి!",
                StudioLanguage.GUJARATI to "કેક, સંગીત અને પરિવારના સ્નેહ સાથે આ ખાસ સાંજને યાદગાર બનાવવા જરૂર પધારશો!",
                StudioLanguage.KANNADA to "ಕೇಕ್, ನಗು ಮತ್ತು ಪ್ರೀತಿಪಾತ್ರರೊಂದಿಗೆ ಈ ಸಂಜೆಯನ್ನು ಸಂಭ್ರಮಿಸಲು ದಯವಿಟ್ಟು ಬನ್ನಿ!",
                StudioLanguage.MALAYALAM to "കേക്കും ചിരിയും സ്നേഹവും നിറയുന്ന ഈ സായാഹ്നം മനോഹരമാക്കാൻ നിങ്ങൾ തീർച്ചയായും വരണം!",
                StudioLanguage.PUNJABI to "ਕੇਕ, ਖੁਸ਼ੀਆਂ ਅਤੇ ਹਾਸਿਆਂ ਭਰੀ ਇਸ ਸ਼ਾਮ ਨੂੰ ਯਾਦਗਾਰ ਬਣਾਉਣ ਲਈ ਜ਼ਰੂਰ ਪਹੁੰਚੋ!",
                StudioLanguage.ODIA to "କେକ୍, ହସଖୁସି ଓ ଆପଣାର ସ୍ନେହ ସହ ଏହି ସନ୍ଧ୍ୟାକୁ ସ୍ମରଣୀୟ କରିବାକୁ ନିଶ୍ଚୟ ଆସନ୍ତୁ!",
                StudioLanguage.ASSAMESE to "কেক, গান আৰু হাঁহিৰে ভৰা এই বিশেষ সন্ধিয়াটো স্মৰণীয় কৰিবলৈ নিশ্চয় আহিব!"
            )
        ),
        ScenarioPresetSpec(
            id = "invite_griha_pravesh",
            scenario = AiScenario.EVENT_INVITE,
            emoji = "🏡",
            themeId = "ivory_temple",
            backdrop = PosterBackdropStyle.MANDALA_FRAME,
            localizedLabels = mapOf(
                StudioLanguage.HINDI to "गृह प्रवेश व पूजा",
                StudioLanguage.ENGLISH to "Griha Pravesh / Puja",
                StudioLanguage.MARATHI to "गृहप्रवेश व सत्यनारायण पूजा",
                StudioLanguage.BENGALI to "গৃহপ্রবেশ ও পূজা",
                StudioLanguage.TAMIL to "கிரகப்பிரவேசம் / பூஜை",
                StudioLanguage.TELUGU to "గృహప్రవేశం / పూజ",
                StudioLanguage.GUJARATI to "ગૃહપ્રવેશ અને પૂજા",
                StudioLanguage.KANNADA to "ಗೃಹಪ್ರವೇಶ ಮತ್ತು ಪೂಜೆ",
                StudioLanguage.MALAYALAM to "ഗൃഹപ്രവേശം / പൂജ",
                StudioLanguage.PUNJABI to "ਗ੍ਰਹਿ ਪ੍ਰਵੇਸ਼ ਅਤੇ ਪਾਠ",
                StudioLanguage.ODIA to "ଗୃହପ୍ରବେଶ ଓ ପୂଜା",
                StudioLanguage.ASSAMESE to "গৃহপ্ৰৱেশ আৰু পূজা"
            ),
            localizedHeadlines = mapOf(
                StudioLanguage.HINDI to "गृह प्रवेश एवं पूजा — सादर आमंत्रण",
                StudioLanguage.ENGLISH to "Auspicious Griha Pravesh & Puja Invite",
                StudioLanguage.MARATHI to "शुभ गृहप्रवेश व पूजा — सस्नेह निमंत्रण",
                StudioLanguage.BENGALI to "শুভ গৃহপ্রবেশ ও পূজা — সাদর আমন্ত্রণ",
                StudioLanguage.TAMIL to "மங்கள கிரகப்பிரவேசம் அழைப்பிதழ்",
                StudioLanguage.TELUGU to "శుభ గృహప్రవేశ ఆహ్వాన పత్రిక",
                StudioLanguage.GUJARATI to "શુભ ગૃહપ્રવેશ અને પૂજા આમંત્રણ",
                StudioLanguage.KANNADA to "ಶುಭ ಗೃಹಪ್ರವೇಶ ಹಾಗೂ ಪೂಜಾ ಆಹ್ವಾನ",
                StudioLanguage.MALAYALAM to "ശുഭ ഗൃഹപ്രവേശന ക്ഷണക്കത്ത്",
                StudioLanguage.PUNJABI to "ਸ਼ੁਭ ਗ੍ਰਹਿ ਪ੍ਰਵੇਸ਼ — ਸਤਿਕਾਰ ਸਹਿਤ ਸੱਦਾ",
                StudioLanguage.ODIA to "ଶୁଭ ଗୃହପ୍ରବେଶ ଓ ପୂଜା ନିମନ୍ତ୍ରଣ",
                StudioLanguage.ASSAMESE to "শুভ গৃহপ্ৰৱেশ আৰু পূজাৰ নিমন্ত্ৰণ"
            ),
            localizedMessages = mapOf(
                StudioLanguage.HINDI to "नए घर की पावन शुरुआत पर सपरिवार पधारें, प्रसाद ग्रहण करें और हमें शुभ आशीर्वाद दें।",
                StudioLanguage.ENGLISH to "Warmly inviting you and your family for the sacred housewarming puja, prasad, and joyful fellowship.",
                StudioLanguage.MARATHI to "आमच्या नवीन घराच्या मंगल प्रसंगी सपरिवार पधारून महाप्रसादाचा लाभ घ्यावा ही नम्र विनंती.",
                StudioLanguage.BENGALI to "আমাদের নতুন গৃহের পবিত্র অনুষ্ঠানে সপরিবারে উপস্থিত হয়ে আশীর্বাদ ও প্রসাদ গ্রহণ করুন।",
                StudioLanguage.TAMIL to "எங்கள் புதிய இல்லத்தின் புனித விழாவில் குடும்பத்துடன் கலந்துகொண்டு ஆசீர்வதிக்க அன்புடன் அழைக்கிறோம்.",
                StudioLanguage.TELUGU to "మా కొత్త ఇంటి శుభ గృహప్రవేశ పూజలో కుటుంబ సమేతంగా పాల్గొని తీర్థప్రసాదాలు స్వీకరించగలరు.",
                StudioLanguage.GUJARATI to "અમારા નવા નિવાસના પાવન પ્રસંગે સહપરિવાર પધારી પ્રસાદ તથા આશીર્વાદથી અમને કૃતાર્થ કરશો.",
                StudioLanguage.KANNADA to "ನಮ್ಮ ನೂತನ ಗೃಹದ ಶುಭ ಸಮಾರಂಭಕ್ಕೆ ಕುಟುಂಬ ಸಮೇತ ಬಂದು ಪ್ರಸಾದ ಸ್ವೀಕರಿಸಿ ಹಾರೈಸಲು ಕೋರುತ್ತೇವೆ.",
                StudioLanguage.MALAYALAM to "ഞങ്ങളുടെ പുതിയ ഭവനത്തിന്റെ പുണ്യ ചടങ്ങിൽ കുടുംബസമേതം പങ്കെടുത്ത് അനുഗ്രഹിക്കണമെന്ന് അഭ്യർത്ഥിക്കുന്നു.",
                StudioLanguage.PUNJABI to "ਸਾਡੇ ਨਵੇਂ ਘਰ ਦੇ ਪਵਿੱਤਰ ਕਾਰਜ ਵਿੱਚ ਪਰਿਵਾਰ ਸਮੇਤ ਸ਼ਾਮਲ ਹੋ ਕੇ ਅਸੀਸਾਂ ਦੇਣ ਦੀ ਕ੍ਰਿਪਾ ਕਰਨੀ ਜੀ।",
                StudioLanguage.ODIA to "ଆମର ନୂତନ ଗୃହର ପବିତ୍ର ପୂଜାରେ ସପରିବାର ଯୋଗଦେଇ ପ୍ରସାଦ ସେବନ ଓ ଆଶୀର୍ବାଦ କରନ୍ତୁ।",
                StudioLanguage.ASSAMESE to "আমাৰ নতুন ঘৰৰ পৱিত্ৰ পূজাত সপৰিয়ালে উপস্থিত হৈ প্ৰসাদ গ্ৰহণ কৰি আমাক আশীৰ্বাদ দিয়ক।"
            )
        )
    )

    private fun buildFromSpecs(specs: List<ScenarioPresetSpec>): List<IndianQuickPreset> =
        specs.map { spec ->
            IndianQuickPreset(
                id = spec.id,
                scenario = spec.scenario,
                emoji = spec.emoji,
                themeId = spec.themeId,
                backdropStyle = spec.backdrop,
                copies = StudioLanguage.entries.associateWith { lang ->
                    val label = spec.localizedLabels[lang] ?: spec.localizedLabels[StudioLanguage.ENGLISH].orEmpty()
                    QuickPresetCopy(
                        chipLabel = label,
                        badge = "${spec.emoji} $label",
                        headline = spec.localizedHeadlines[lang] ?: spec.localizedHeadlines[StudioLanguage.ENGLISH].orEmpty(),
                        message = spec.localizedMessages[lang] ?: spec.localizedMessages[StudioLanguage.ENGLISH].orEmpty(),
                        topic = label
                    )
                }
            )
        }

    val shopOfferPresets: List<IndianQuickPreset> = buildFromSpecs(shopOfferSpecs)
    val dailyMotivationPresets: List<IndianQuickPreset> = buildFromSpecs(motivationSpecs)
    val eventInvitePresets: List<IndianQuickPreset> = buildFromSpecs(eventInviteSpecs)

    fun presetsFor(scenario: AiScenario): List<IndianQuickPreset> = when (scenario) {
        AiScenario.FESTIVAL_WISH -> FestivalQuickPresets.all
        AiScenario.SHOP_OFFER -> shopOfferPresets
        AiScenario.DAILY_MOTIVATION -> dailyMotivationPresets
        AiScenario.EVENT_INVITE -> eventInvitePresets
    }

    val allPresets: List<IndianQuickPreset> =
        FestivalQuickPresets.all + shopOfferPresets + dailyMotivationPresets + eventInvitePresets
}
