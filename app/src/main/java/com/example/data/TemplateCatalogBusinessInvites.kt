package com.example.data

import com.example.model.LocalizedTemplateCopy
import com.example.model.PosterBackdropStyle
import com.example.model.PosterTemplate
import com.example.model.StudioLanguage
import com.example.model.TemplateCategory

internal object BusinessAndInviteTemplates {
    val list: List<PosterTemplate> = listOf(
        PosterTemplate(
            id = "discount_sale",
            category = TemplateCategory.BUSINESS,
            emoji = "🏷️",
            defaultThemeId = "kumkum_gold",
            defaultBackdrop = PosterBackdropStyle.FESTIVE_BANNER,
            copies = mapOf(
                StudioLanguage.HINDI to LocalizedTemplateCopy(
                    badge = "महा बचत ऑफ़र",
                    title = "विशेष छूट — 25% तक ऑफ़!",
                    message = "त्योहारों के शुभ अवसर पर साड़ियों, कपड़ों और गिफ्ट आइटम्स पर शानदार छूट। सीमित समय के लिए!",
                    defaultName = "लक्ष्मी वस्त्र भंडार",
                    defaultPhone = "+91 98765 43210",
                    defaultAddress = "गांधी चौक, मुख्य बाज़ार"
                ),
                StudioLanguage.ENGLISH to LocalizedTemplateCopy(
                    badge = "Special Offer",
                    title = "Flat 25% OFF Festive Sale!",
                    message = "Upgrade your celebration shopping with fresh collections and unbeatable family prices today.",
                    defaultName = "Lakshmi Vastra Bhandar",
                    defaultPhone = "+91 98765 43210",
                    defaultAddress = "Gandhi Chowk, Main Market"
                ),
                StudioLanguage.MARATHI to LocalizedTemplateCopy(
                    badge = "महाबचत ऑफर",
                    title = "खास सवलत — २५% पर्यंत सूट!",
                    message = "सणासुदीच्या निमित्ताने सर्व नवीन कपड्यांवर आकर्षक सूट. आजच भेट द्या!",
                    defaultName = "महालक्ष्मी साडी सेंटर",
                    defaultPhone = "+91 98765 43210",
                    defaultAddress = "टिळक रोड, मुख्य बाजारपेठ"
                ),
                StudioLanguage.BENGALI to LocalizedTemplateCopy(
                    badge = "বিশেষ ছাড়",
                    title = "উৎসব স্পেশাল — ২৫% পর্যন্ত ছাড়!",
                    message = "শাড়ি, পাঞ্জাবি ও গিফট আইটেমের নতুন সম্ভারে দারুণ সাশ্রয়ী অফার। আজই আসুন!",
                    defaultName = "অনন্যা ফ্যাশন হাউস",
                    defaultPhone = "+91 98765 43210",
                    defaultAddress = "গড়িয়াহাট, কলকাতা"
                ),
                StudioLanguage.TAMIL to LocalizedTemplateCopy(
                    badge = "சிறப்புத் தள்ளுபடி",
                    title = "பண்டிகை விற்பனை — 25% தள்ளுபடி!",
                    message = "புதிய பட்டுப் புடவைகள் மற்றும் ஆடைகளுக்கு அசத்தலான தள்ளுபடி. இன்றே வாருங்கள்!",
                    defaultName = "காவேரி சில்க்ஸ்",
                    defaultPhone = "+91 98765 43210",
                    defaultAddress = "டவுன் ஹால் ரோடு"
                ),
                StudioLanguage.TELUGU to LocalizedTemplateCopy(
                    badge = "ప్రత్యేక ఆఫర్",
                    title = "మెగా సేల్ — 25% వరకు తగ్గింపు!",
                    message = "పండుగ షాపింగ్ పై సరికొత్త వస్త్రాలు మరియు గిఫ్ట్ ఐటమ్స్ పై అద్భుతమైన డిస్కౌంట్.",
                    defaultName = "వెంకటేశ్వర వస్త్రాలయం",
                    defaultPhone = "+91 98765 43210",
                    defaultAddress = "మెయిన్ బజార్ రోడ్"
                ),
                StudioLanguage.GUJARATI to LocalizedTemplateCopy(
                    badge = "મેગા ડિસ્કાઉન્ટ",
                    title = "તહેવાર ઓફર — ૨૫% સુધીની છૂટ!",
                    message = "નવી ડિઝાઇનના કપડાં અને સાડીઓ પર ધમાકેદાર બચત. મર્યાદિત સમય માટે!",
                    defaultName = "ઉમિયા ફેશન શોરૂમ",
                    defaultPhone = "+91 98765 43210",
                    defaultAddress = "સી.જી. રોડ, મુખ્ય બજાર"
                ),
                StudioLanguage.KANNADA to LocalizedTemplateCopy(
                    badge = "ವಿಶೇಷ ಆಫರ್",
                    title = "ಹಬ್ಬದ ಸೇಲ್ — 25% ವರೆಗೆ ರಿಯಾಯಿತಿ!",
                    message = "ಹೊಸ ರೇಷ್ಮೆ ಸೀರೆಗಳು ಮತ್ತು ಉಡುಪುಗಳ ಮೇಲೆ ಆಕರ್ಷಕ ಬೆಲೆ ಕಡಿತ. ಇಂದೇ ಭೇಟಿ ನೀಡಿ!",
                    defaultName = "ಮೈಸೂರು ಸಿಲ್ಕ್ ಪ್ಯಾಲೇಸ್",
                    defaultPhone = "+91 98765 43210",
                    defaultAddress = "ಚಿಕ್ಕಪೇಟೆ ಮುಖ್ಯ ರಸ್ತೆ"
                ),
                StudioLanguage.MALAYALAM to LocalizedTemplateCopy(
                    badge = "പ്രത്യേക ഓഫർ",
                    title = "ഫെസ്റ്റിവൽ സെയിൽ — 25% വരെ കിഴിവ്!",
                    message = "പുതിയ വസ്ത്ര ശേഖരത്തിൽ മികച്ച വിലക്കിഴിവ്. പരിമിത കാലത്തേക്ക് മാത്രം!",
                    defaultName = "കല്യാൺ ടെക്സ്റ്റൈൽസ്",
                    defaultPhone = "+91 98765 43210",
                    defaultAddress = "എം.ജി. റോഡ്, ടൗൺ സെൻ്റർ"
                ),
                StudioLanguage.PUNJABI to LocalizedTemplateCopy(
                    badge = "ਖਾਸ ਆਫ਼ਰ",
                    title = "ਵੱਡੀ ਸੇਲ — 25% ਤੱਕ ਛੋਟ!",
                    message = "ਨਵੇਂ ਸੂਟ, ਸਾੜੀਆਂ ਅਤੇ ਗਿਫ਼ਟ ਆਈਟਮਾਂ 'ਤੇ ਸ਼ਾਨਦਾਰ ਬਚਤ। ਅੱਜ ਹੀ ਪਧਾਰੋ!",
                    defaultName = "ਪਟਿਆਲਾ ਕਲਾਥ ਹਾਊਸ",
                    defaultPhone = "+91 98765 43210",
                    defaultAddress = "ਮਾਡਲ ਟਾਊਨ ਮਾਰਕੀਟ"
                ),
                StudioLanguage.ODIA to LocalizedTemplateCopy(
                    badge = "ବିଶେଷ ଅଫର୍",
                    title = "ମହା ବଚତ୍ — ୨୫% ପର୍ଯ୍ୟନ୍ତ ରିହାତି!",
                    message = "ନୂଆ ଶାଢ଼ୀ ଓ ପୋଷାକ ଉପରେ ଆକର୍ଷଣୀୟ ପାର୍ବଣ ରିହାତି। ଆଜି ହିଁ ଆସନ୍ତୁ!",
                    defaultName = "ଜଗନ୍ନାଥ ବସ୍ତ୍ରାଳୟ",
                    defaultPhone = "+91 98765 43210",
                    defaultAddress = "ଷ୍ଟେସନ ରୋଡ୍ ବଜାର"
                ),
                StudioLanguage.ASSAMESE to LocalizedTemplateCopy(
                    badge = "বিশেষ ৰেহাই",
                    title = "উৎসৱ অফাৰ — ২৫% পৰ্যন্ত ৰেহাই!",
                    message = "নতুন পাট-মুগা কাপোৰ আৰু উপহাৰ সামগ্ৰীত আকৰ্ষণীয় মূল্য হ্ৰাস।",
                    defaultName = "অসমীয়া বস্ত্ৰালয়",
                    defaultPhone = "+91 98765 43210",
                    defaultAddress = "ফাঁচী বজাৰ, গুৱাহাটী"
                )
            )
        ),
        PosterTemplate(
            id = "new_arrival",
            category = TemplateCategory.BUSINESS,
            emoji = "✨",
            defaultThemeId = "peacock_teal",
            defaultBackdrop = PosterBackdropStyle.MINIMAL_BORDER,
            copies = mapOf(
                StudioLanguage.HINDI to LocalizedTemplateCopy(
                    badge = "नया कलेक्शन",
                    title = "ताज़ा स्टॉक अब उपलब्ध है!",
                    message = "लेटेस्ट डिज़ाइन, प्रीमियम क्वालिटी और किफ़ायती दाम — आज ही पधारें और पसंद करें।",
                    defaultName = "मॉडर्न मोबाइल & इलेक्ट्रॉनिक्स",
                    defaultPhone = "+91 98765 43210",
                    defaultAddress = "स्टेशन रोड, शॉप नं. 12"
                ),
                StudioLanguage.ENGLISH to LocalizedTemplateCopy(
                    badge = "New Arrival",
                    title = "Fresh Stock Just Arrived!",
                    message = "Explore the latest models, authentic warranty, and friendly local service at our store.",
                    defaultName = "Modern Electronics & Mobiles",
                    defaultPhone = "+91 98765 43210",
                    defaultAddress = "Station Road, Shop No. 12"
                ),
                StudioLanguage.MARATHI to LocalizedTemplateCopy(
                    badge = "नवीन स्टॉक",
                    title = "ताजे कलेक्शन आता उपलब्ध!",
                    message = "नवीन डिझाईन, उत्कृष्ट दर्जा आणि योग्य किंमत — आजच दुकानाला भेट द्या.",
                    defaultName = "समर्थ मोबाईल्स",
                    defaultPhone = "+91 98765 43210",
                    defaultAddress = "स्टेशन रोड, दुकान क्र. १२"
                ),
                StudioLanguage.BENGALI to LocalizedTemplateCopy(
                    badge = "নতুন কালেকশন",
                    title = "নতুন স্টক চলে এসেছে!",
                    message = "সর্বশেষ মডেল, দারুণ গুণমান ও সাধ্যের মধ্যে দাম — আজই ভিজিট করুন।",
                    defaultName = "মডার্ন ইলেকট্রনিক্স",
                    defaultPhone = "+91 98765 43210",
                    defaultAddress = "স্টেশন রোড মার্কেট"
                ),
                StudioLanguage.TAMIL to LocalizedTemplateCopy(
                    badge = "புதிய வரவு",
                    title = "புதிய ஸ்டாக் வந்துவிட்டது!",
                    message = "சிறந்த தரம், நவீன வடிவமைப்பு மற்றும் நியாயமான விலையில் இன்று வாங்குங்கள்.",
                    defaultName = "மாடர்ன் மொபைல்ஸ்",
                    defaultPhone = "+91 98765 43210",
                    defaultAddress = "ஸ்டேஷன் ரோடு, கடை எண் 12"
                ),
                StudioLanguage.TELUGU to LocalizedTemplateCopy(
                    badge = "కొత్త స్టాక్",
                    title = "సరికొత్త కలెక్షన్ వచ్చేసింది!",
                    message = "అద్భుతమైన నాణ్యత మరియు సరసమైన ధరలతో ఈ రోజే మా షాప్‌ను సందర్శించండి.",
                    defaultName = "మోడర్న్ ఎలక్ట్రానిక్స్",
                    defaultPhone = "+91 98765 43210",
                    defaultAddress = "స్టేషన్ రోడ్, షాప్ నం. 12"
                ),
                StudioLanguage.GUJARATI to LocalizedTemplateCopy(
                    badge = "નવું કલેક્શન",
                    title = "નવો સ્ટોક આવી ગયો છે!",
                    message = "લેટેસ્ટ ડિઝાઇન, ઉત્તમ ગુણવત્તા અને વ્યાજબી ભાવ માટે આજે જ પધારો.",
                    defaultName = "મોડર્ન મોબાઈલ્સ",
                    defaultPhone = "+91 98765 43210",
                    defaultAddress = "સ્ટેશન રોડ, શોપ નં. ૧૨"
                ),
                StudioLanguage.KANNADA to LocalizedTemplateCopy(
                    badge = "ಹೊಸ ಸಂಗ್ರಹ",
                    title = "ಹೊಸ ಸ್ಟಾಕ್ ಈಗ ಲಭ್ಯವಿದೆ!",
                    message = "ಉತ್ತಮ ಗುಣಮಟ್ಟ, ಹೊಸ ವಿನ್ಯಾಸ ಮತ್ತು ಕೈಗೆಟುಕುವ ದರದಲ್ಲಿ ಇಂದೇ ಖರೀದಿಸಿ.",
                    defaultName = "ಮಾಡರ್ನ್ ಎಲೆಕ್ಟ್ರಾನಿಕ್ಸ್",
                    defaultPhone = "+91 98765 43210",
                    defaultAddress = "ಸ್ಟೇಷನ್ ರೋಡ್, ಶಾಪ್ 12"
                ),
                StudioLanguage.MALAYALAM to LocalizedTemplateCopy(
                    badge = "പുതിയ ശേഖരം",
                    title = "പുതിയ സ്റ്റോക്ക് എത്തിയിരിക്കുന്നു!",
                    message = "മികച്ച ഗുണമേന്മയും ആകർഷകമായ വിലയും — ഇന്നുതന്നെ സന്ദർശിക്കൂ.",
                    defaultName = "മോഡേൺ മൊബൈൽസ്",
                    defaultPhone = "+91 98765 43210",
                    defaultAddress = "സ്റ്റേഷൻ റോഡ്, ഷോപ്പ് 12"
                ),
                StudioLanguage.PUNJABI to LocalizedTemplateCopy(
                    badge = "ਨਵਾਂ ਸਟਾਕ",
                    title = "ਨਵੀਂ ਕਲੈਕਸ਼ਨ ਹੁਣ ਉਪਲਬਧ ਹੈ!",
                    message = "ਵਧੀਆ ਕੁਆਲਿਟੀ, ਨਵੇਂ ਡਿਜ਼ਾਈਨ ਅਤੇ ਸਹੀ ਕੀਮਤਾਂ ਲਈ ਅੱਜ ਹੀ ਆਓ।",
                    defaultName = "ਮਾਡਰਨ ਮੋਬਾਈਲ ਹੱਬ",
                    defaultPhone = "+91 98765 43210",
                    defaultAddress = "ਰੇਲਵੇ ਰੋਡ ਮਾਰਕੀਟ"
                ),
                StudioLanguage.ODIA to LocalizedTemplateCopy(
                    badge = "ନୂଆ କଲେକ୍ସନ୍",
                    title = "ନୂଆ ଷ୍ଟକ୍ ଏବେ ଉପଲବ୍ଧ!",
                    message = "ଉତ୍ତମ ଗୁଣବତ୍ତା ଓ ସୁଲଭ ମୂଲ୍ୟରେ ଆଜି ହିଁ ଆମ ଦୋକାନରୁ କିଣନ୍ତୁ।",
                    defaultName = "ମଡର୍ଣ୍ଣ ଇଲେକ୍ଟ୍ରୋନିକ୍ସ",
                    defaultPhone = "+91 98765 43210",
                    defaultAddress = "ଷ୍ଟେସନ ରୋଡ୍, ଦୋକାନ ୧୨"
                ),
                StudioLanguage.ASSAMESE to LocalizedTemplateCopy(
                    badge = "নতুন সংগ্ৰহ",
                    title = "নতুন ষ্টক এতিয়া উপলব্ধ!",
                    message = "উন্নত মানদণ্ড আৰু সুলভ মূল্যত আজিৰ দিনতে আমাৰ দোকানলৈ আহক।",
                    defaultName = "মডাৰ্ণ ম’বাইল ষ্ট’ৰ",
                    defaultPhone = "+91 98765 43210",
                    defaultAddress = "ষ্টেচন ৰোড, দোকান নং ১২"
                )
            )
        ),
        PosterTemplate(
            id = "service_promo",
            category = TemplateCategory.BUSINESS,
            emoji = "🛠️",
            defaultThemeId = "midnight_diya",
            defaultBackdrop = PosterBackdropStyle.MINIMAL_BORDER,
            copies = mapOf(
                StudioLanguage.HINDI to LocalizedTemplateCopy(
                    badge = "विश्वसनीय सेवा",
                    title = "AC, फ्रिज एवं RO होम सर्विस",
                    message = "तेज़, भरोसेमंद और किफ़ायती रिपेयरिंग सीधे आपके घर पर। कॉल करें और उसी दिन सर्विस पाएं।",
                    defaultName = "विश्वकर्मा होम सर्विसेज",
                    defaultPhone = "+91 98765 43210",
                    defaultAddress = "सुबह 8 से रात 9 बजे तक"
                ),
                StudioLanguage.ENGLISH to LocalizedTemplateCopy(
                    badge = "Trusted Service",
                    title = "Fast Doorstep Home Repair",
                    message = "Expert AC, RO, Electrical & Plumbing service at transparent local rates. Same-day visit!",
                    defaultName = "Vishwakarma Home Services",
                    defaultPhone = "+91 98765 43210",
                    defaultAddress = "Open 8 AM – 9 PM Daily"
                ),
                StudioLanguage.MARATHI to LocalizedTemplateCopy(
                    badge = "विश्वासार्ह सेवा",
                    title = "AC, फ्रिज व RO घरपोच सर्व्हिस",
                    message = "तज्ज्ञ तंत्रज्ञांमार्फत जलद आणि योग्य दरात रिपेअरिंग सेवा. आजच कॉल करा!",
                    defaultName = "विश्वकर्मा सर्व्हिसेस",
                    defaultPhone = "+91 98765 43210",
                    defaultAddress = "सकाळी ८ ते रात्री ९"
                ),
                StudioLanguage.BENGALI to LocalizedTemplateCopy(
                    badge = "বিশ্বস্ত পরিষেবা",
                    title = "হোম অ্যাপ্লায়েন্স রিপেয়ার সার্ভিস",
                    message = "AC, ফ্রিজ ও RO ফিল্টারের দ্রুত এবং সাশ্রয়ী মেরামতি। একই দিনে হোম ভিজিট!",
                    defaultName = "বিশ্বকর্মা হোম কেয়ার",
                    defaultPhone = "+91 98765 43210",
                    defaultAddress = "সকাল ৮টা – রাত ৯টা"
                ),
                StudioLanguage.TAMIL to LocalizedTemplateCopy(
                    badge = "நம்பகமான சேவை",
                    title = "வீட்டு உபயோகப் பொருட்கள் பழுது",
                    message = "AC, பிரிட்ஜ் மற்றும் RO பழுதுபார்ப்பு உங்கள் இல்லத்திற்கே வந்து விரைவாகச் செய்யப்படும்.",
                    defaultName = "ஸ்ரீ ஹோம் சர்வீசஸ்",
                    defaultPhone = "+91 98765 43210",
                    defaultAddress = "காலை 8 – இரவு 9 மணி"
                ),
                StudioLanguage.TELUGU to LocalizedTemplateCopy(
                    badge = "నమ్మకమైన సేవ",
                    title = "AC, ఫ్రిడ్జ్ & RO హోమ్ సర్వీస్",
                    message = "అనుభవజ్ఞులైన టెక్నీషియన్లతో మీ ఇంటి వద్దే వేగవంతమైన రిపేరింగ్ సేవలు.",
                    defaultName = "సాయి హోమ్ సర్వీసెస్",
                    defaultPhone = "+91 98765 43210",
                    defaultAddress = "ఉదయం 8 – రాత్రి 9"
                ),
                StudioLanguage.GUJARATI to LocalizedTemplateCopy(
                    badge = "વિશ્વસનીય સેવા",
                    title = "AC, ફ્રિજ અને RO હોમ સર્વિસ",
                    message = "ઝડપી અને વ્યાજબી દરે ઘરે બેઠા રિપેરિંગ સેવા. સેમ-ડે વિઝિટ ઉપલબ્ધ!",
                    defaultName = "વિશ્વકર્મા હોમ કેર",
                    defaultPhone = "+91 98765 43210",
                    defaultAddress = "સવારે ૮ થી રાત્રે ૯"
                ),
                StudioLanguage.KANNADA to LocalizedTemplateCopy(
                    badge = "ನಂಬಿಗಸ್ತ ಸೇವೆ",
                    title = "AC, ಫ್ರಿಡ್ಜ್ & RO ಹೋಮ್ ಸರ್ವಿಸ್",
                    message = "ನಿಮ್ಮ ಮನೆ ಬಾಗಿಲಿಗೆ ತ್ವರಿತ ಮತ್ತು ನುರಿತ ರಿಪೇರಿ ಸೇವೆ. ಇಂದೇ ಕರೆ ಮಾಡಿ!",
                    defaultName = "ವಿಶ್ವಕರ್ಮ ಹೋಮ್ ಕೇರ್",
                    defaultPhone = "+91 98765 43210",
                    defaultAddress = "ಬೆಳಿಗ್ಗೆ 8 – ರಾತ್ರಿ 9"
                ),
                StudioLanguage.MALAYALAM to LocalizedTemplateCopy(
                    badge = "വിശ്വസ്ത സേവനം",
                    title = "AC, ഫ്രിഡ്ജ് & RO ഹോം സർവീസ്",
                    message = "വിദഗ്ദ്ധരായ ടെക്നീഷ്യന്മാരുടെ വേഗത്തിലുള്ള ഹോം റിപ്പയറിംഗ് സേവനം.",
                    defaultName = "ശ്രീ ഹോം കെയർ",
                    defaultPhone = "+91 98765 43210",
                    defaultAddress = "രാവിലെ 8 – രാത്രി 9"
                ),
                StudioLanguage.PUNJABI to LocalizedTemplateCopy(
                    badge = "ਭਰੋਸੇਮੰਦ ਸੇਵਾ",
                    title = "AC, ਫਰਿੱਜ ਅਤੇ RO ਹੋਮ ਸਰਵਿਸ",
                    message = "ਤੁਰੰਤ, ਵਧੀਆ ਅਤੇ ਸਸਤੀ ਰਿਪੇਅਰਿੰਗ ਸਿੱਧੇ ਤੁਹਾਡੇ ਘਰ। ਅੱਜ ਹੀ ਕਾਲ ਕਰੋ!",
                    defaultName = "ਵਿਸ਼ਵਕਰਮਾ ਹੋਮ ਸਰਵਿਸ",
                    defaultPhone = "+91 98765 43210",
                    defaultAddress = "ਸਵੇਰੇ 8 – ਰਾਤ 9 ਵਜੇ"
                ),
                StudioLanguage.ODIA to LocalizedTemplateCopy(
                    badge = "ବିଶ୍ୱସ୍ତ ସେବା",
                    title = "AC, ଫ୍ରିଜ୍ ଓ RO ହୋମ୍ ସର୍ଭିସ୍",
                    message = "ଦକ୍ଷ ଟେକ୍ନିସିଆନଙ୍କ ଦ୍ୱାରା ଆପଣଙ୍କ ଘରେ ଶୀଘ୍ର ଓ ସୁଲଭ ମରାମତି ସେବା।",
                    defaultName = "ବିଶ୍ୱକର୍ମା ହୋମ୍ କେୟାର",
                    defaultPhone = "+91 98765 43210",
                    defaultAddress = "ସକାଳ ୮ – ରାତି ୯"
                ),
                StudioLanguage.ASSAMESE to LocalizedTemplateCopy(
                    badge = "বিশ্বাসযোগ্য সেৱা",
                    title = "AC, ফ্ৰিজ আৰু RO হোম ছাৰ্ভিচ",
                    message = "অভিজ্ঞ টেকনিচিয়ানৰ দ্বাৰা আপোনাৰ ঘৰতে দ্ৰুত আৰু সুলভ মেৰামতি সেৱা।",
                    defaultName = "বিশ্বকৰ্মা হোম কেয়াৰ",
                    defaultPhone = "+91 98765 43210",
                    defaultAddress = "পুৱা ৮ – নিশা ৯ বজালৈ"
                )
            )
        ),
        PosterTemplate(
            id = "contact_card",
            category = TemplateCategory.BUSINESS,
            emoji = "💼",
            defaultThemeId = "ivory_temple",
            defaultBackdrop = PosterBackdropStyle.MINIMAL_BORDER,
            copies = mapOf(
                StudioLanguage.HINDI to LocalizedTemplateCopy(
                    badge = "डिजिटल बिज़नेस कार्ड",
                    title = "अग्रवाल किराना एवं जनरल स्टोर",
                    message = "शुद्ध मसाले, ताज़ा राशन, डेयरी उत्पाद और मुफ़्त होम डिलीवरी — गुणवत्ता ही हमारी पहचान।",
                    defaultName = "रमेश अग्रवाल",
                    defaultPhone = "+91 98765 43210",
                    defaultAddress = "शांति नगर, सेक्टर 4"
                ),
                StudioLanguage.ENGLISH to LocalizedTemplateCopy(
                    badge = "Business Card",
                    title = "Agrawal Kirana & General Store",
                    message = "Fresh groceries, pure spices, daily essentials & free neighborhood delivery within 30 mins.",
                    defaultName = "Ramesh Agrawal",
                    defaultPhone = "+91 98765 43210",
                    defaultAddress = "Shanti Nagar, Sector 4"
                ),
                StudioLanguage.MARATHI to LocalizedTemplateCopy(
                    badge = "बिझनेस कार्ड",
                    title = "सुपर किराणा व जनरल स्टोअर्स",
                    message = "दर्जेदार धान्य, शुद्ध मसाले व घरपोच डिलिव्हरी सुविधा उपलब्ध.",
                    defaultName = "रमेश जोशी",
                    defaultPhone = "+91 98765 43210",
                    defaultAddress = "शांती नगर, मुख्य रस्ता"
                ),
                StudioLanguage.BENGALI to LocalizedTemplateCopy(
                    badge = "ডিজিটাল কার্ড",
                    title = "মা তারা গ্রোসারি ও জেনারেল স্টোর",
                    message = "খাঁটি মশলা, তাজা খাদ্যসামগ্রী এবং দ্রুত হোম ডেলিভারি পরিষেবা।",
                    defaultName = "তাপস দাস",
                    defaultPhone = "+91 98765 43210",
                    defaultAddress = "শান্তিনগর, সেক্টর ৪"
                ),
                StudioLanguage.TAMIL to LocalizedTemplateCopy(
                    badge = "வணிக அட்டை",
                    title = "ஸ்ரீ பாலாஜி சூப்பர் மார்க்கெட்",
                    message = "தரமான மளிகைப் பொருட்கள், மசாலா வகைகள் மற்றும் இலவச ஹோம் டெலிவரி.",
                    defaultName = "ரமேஷ் குமார்",
                    defaultPhone = "+91 98765 43210",
                    defaultAddress = "சாந்தி நகர், மெயின் ரோடு"
                ),
                StudioLanguage.TELUGU to LocalizedTemplateCopy(
                    badge = "బిజినెస్ కార్డ్",
                    title = "శ్రీ సాయి కిరాణా & జనరల్ స్టోర్",
                    message = "నాణ్యమైన నిత్యావసరాలు, స్వచ్ఛమైన దినుసులు మరియు ఉచిత హోమ్ డెలివరీ.",
                    defaultName = "రమేష్ రెడ్డి",
                    defaultPhone = "+91 98765 43210",
                    defaultAddress = "శాంతి నగర్, సెక్టార్ 4"
                ),
                StudioLanguage.GUJARATI to LocalizedTemplateCopy(
                    badge = "બિઝનેસ કાર્ડ",
                    title = "પટેલ કિરાણા એન્ડ જનરલ સ્ટોર",
                    message = "શુદ્ધ મસાલા, તાજું કરિયાણું અને ઝડપી હોમ ડિલિવરી સુવિધા.",
                    defaultName = "રમેશભાઈ પટેਲ",
                    defaultPhone = "+91 98765 43210",
                    defaultAddress = "શાંતિ નગર, સેક્ટર ૪"
                ),
                StudioLanguage.KANNADA to LocalizedTemplateCopy(
                    badge = "ಬಿಸಿನೆಸ್ ಕಾರ್ಡ್",
                    title = "ಶ್ರೀ ಗಣೇಶ್ ಕಿರಾಣಿ ಮತ್ತು ಜನರಲ್ ಸ್ಟೋರ್",
                    message = "ಉತ್ತಮ ದರ್ಜೆಯ ದಿನಸಿ, ಶುದ್ಧ ಮಸಾಲೆಗಳು ಮತ್ತು ಉಚಿತ ಹೋಮ್ ಡೆಲಿವರಿ.",
                    defaultName = "ರಮೇಶ್ ಶೆಟ್ಟಿ",
                    defaultPhone = "+91 98765 43210",
                    defaultAddress = "ಶಾಂತಿ ನಗರ, ಮುಖ್ಯ ರಸ್ತೆ"
                ),
                StudioLanguage.MALAYALAM to LocalizedTemplateCopy(
                    badge = "ബിസിനസ് കാർഡ്",
                    title = "ശ്രീ അയ്യപ്പ സൂപ്പർ മാർക്കറ്റ്",
                    message = "ശുദ്ധമായ പലചരക്ക് സാധനങ്ങളും സൗജന്യ ഹോം ഡെലിവറി സൗകര്യവും.",
                    defaultName = "രമേശ് മേനോൻ",
                    defaultPhone = "+91 98765 43210",
                    defaultAddress = "ശാന്തി നഗർ, മെയിൻ റോഡ്"
                ),
                StudioLanguage.PUNJABI to LocalizedTemplateCopy(
                    badge = "ਬਿਜ਼ਨਸ ਕਾਰਡ",
                    title = "ਸ਼ਰਮਾ ਕਰਿਆਨਾ ਅਤੇ ਜਨਰਲ ਸਟੋਰ",
                    message = "ਸ਼ੁੱਧ ਮਸਾਲੇ, ਤਾਜ਼ਾ ਰਾਸ਼ਨ ਅਤੇ ਮੁਫ਼ਤ ਹੋਮ ਡਿਲੀਵਰੀ ਸੇਵਾ।",
                    defaultName = "ਰਮੇਸ਼ ਸ਼ਰਮਾ",
                    defaultPhone = "+91 98765 43210",
                    defaultAddress = "ਸ਼ਾਂਤੀ ਨਗਰ, ਸੈਕਟਰ 4"
                ),
                StudioLanguage.ODIA to LocalizedTemplateCopy(
                    badge = "ବିଜନେସ୍ କାର୍ଡ",
                    title = "ମା ମଙ୍ଗଳା ଗ୍ରୋସରୀ ଓ ଜେନେରାଲ୍ ଷ୍ଟୋର୍",
                    message = "ବିଶୁଦ୍ଧ ମସଲା, ତାଜା ରାସନ ସାମଗ୍ରୀ ଏବଂ ମାଗଣା ହୋମ୍ ଡେଲିଭରି।",
                    defaultName = "ରମେଶ ସାହୁ",
                    defaultPhone = "+91 98765 43210",
                    defaultAddress = "ଶାନ୍ତି ନଗର, ସେକ୍ଟର ୪"
                ),
                StudioLanguage.ASSAMESE to LocalizedTemplateCopy(
                    badge = "ব্যৱসায়িক কাৰ্ড",
                    title = "লক্ষ্মী গেলামাল আৰু জেনেৰেল ষ্ট’ৰ",
                    message = "শুদ্ধ মছলা, সতেজ সামগ্ৰী আৰু বিনামূলীয়া হোম ডেলিভাৰী সেৱা।",
                    defaultName = "ৰমেশ কলিতা",
                    defaultPhone = "+91 98765 43210",
                    defaultAddress = "শান্তি নগৰ, চেক্টৰ ৪"
                )
            )
        ),
        PosterTemplate(
            id = "celebration_invite",
            category = TemplateCategory.INVITATIONS,
            emoji = "💌",
            defaultThemeId = "kumkum_gold",
            defaultBackdrop = PosterBackdropStyle.MANDALA_FRAME,
            copies = mapOf(
                StudioLanguage.HINDI to LocalizedTemplateCopy(
                    badge = "सस्नेह निमंत्रण",
                    title = "गृह प्रवेश एवं सत्यनारायण पूजा",
                    message = "दिनांक: रविवार, 14 दिसंबर • समय: प्रातः 10:30 बजे से। सपरिवार पधारकर हमें अनुग्रहीत करें।",
                    defaultName = "श्री एवं श्रीमती शर्मा",
                    defaultPhone = "+91 98765 43210",
                    defaultAddress = "बी-42, आनंद विहार कॉलोनी"
                ),
                StudioLanguage.ENGLISH to LocalizedTemplateCopy(
                    badge = "Invitation",
                    title = "Housewarming & Puja Ceremony",
                    message = "Date: Sunday, 14 December • Time: 10:30 AM onwards. Your gracious presence will double our joy!",
                    defaultName = "Mr. & Mrs. Sharma",
                    defaultPhone = "+91 98765 43210",
                    defaultAddress = "B-42, Anand Vihar Colony"
                ),
                StudioLanguage.MARATHI to LocalizedTemplateCopy(
                    badge = "सस्नेह निमंत्रण",
                    title = "गृहप्रवेश व सत्यनारायण महापूजा",
                    message = "रविवार, दि. १४ डिसेंबर • सकाळी १०:३० वाजता. आपली स्नेहपूर्ण उपस्थिती प्रार्थनीय आहे.",
                    defaultName = "देशपांडे परिवार",
                    defaultPhone = "+91 98765 43210",
                    defaultAddress = "बी-४२, आनंद विहार"
                ),
                StudioLanguage.BENGALI to LocalizedTemplateCopy(
                    badge = "সাদর আমন্ত্রণ",
                    title = "গৃহপ্রবেশ ও শুভ অনুষ্ঠান",
                    message = "রবিবার, ১৪ ডিসেম্বর • সকাল ১০:৩০ মিনিট। সপরিবারে উপস্থিত হয়ে আমাদের আনন্দিত করুন।",
                    defaultName = "ভট্টাচার্য পরিবার",
                    defaultPhone = "+91 98765 43210",
                    defaultAddress = "বি-৪২, আনন্দ বিহার"
                ),
                StudioLanguage.TAMIL to LocalizedTemplateCopy(
                    badge = "அன்பான அழைப்பு",
                    title = "புதுமனை புகுவிழா அழைப்பிதழ்",
                    message = "நாள்: ஞாயிறு, டிசம்பர் 14 • நேரம்: காலை 10:30 மணி. குடும்பத்துடன் வருகை தந்து வாழ்த்துங்கள்.",
                    defaultName = "சுந்தர் & குடும்பத்தினர்",
                    defaultPhone = "+91 98765 43210",
                    defaultAddress = "B-42, ஆனந்த் விஹார்"
                ),
                StudioLanguage.TELUGU to LocalizedTemplateCopy(
                    badge = "ఆత్మీయ ఆహ్వానం",
                    title = "గృహప్రవేశం & సత్యనారాయణ వ్రతం",
                    message = "ఆదివారం, డిసెంబర్ 14 • ఉదయం 10:30 గం.లకు. కుటుంబ సమేతంగా విచ్చేసి ఆశీర్వదించగలరు.",
                    defaultName = "శ్రీమతి & శ్రీ శర్మ",
                    defaultPhone = "+91 98765 43210",
                    defaultAddress = "B-42, ఆనంద్ విహార్ కాలనీ"
                ),
                StudioLanguage.GUJARATI to LocalizedTemplateCopy(
                    badge = "સ્નેહભર્યું આમંત્રણ",
                    title = "ગૃહ પ્રવેશ તથા સત્યનારાયણ પૂજા",
                    message = "રવિવાર, ૧૪ ડિસેમ્બર • સવારે ૧૦:૩૦ કલાકે. સહપરિવાર પધારવા ભાવભર્યું આમંત્રણ.",
                    defaultName = "શ્રી અને શ્રીમતી પટેલ",
                    defaultPhone = "+91 98765 43210",
                    defaultAddress = "બી-૪૨, આનંદ વિહાર"
                ),
                StudioLanguage.KANNADA to LocalizedTemplateCopy(
                    badge = "ಪ್ರೀತಿಯ ಆಹ್ವಾನ",
                    title = "ಗೃಹಪ್ರವೇಶ ಹಾಗೂ ಸತ್ಯನಾರಾಯಣ ಪೂಜೆ",
                    message = "ಭಾನುವಾರ, ಡಿಸೆಂಬರ್ 14 • ಬೆಳಿಗ್ಗೆ 10:30 ಕ್ಕೆ. ಕುಟುಂಬ ಸಮೇತ ಆಗಮಿಸಿ ಹರಸಬೇಕಾಗಿ ವಿನಂತಿ.",
                    defaultName = "ಶರ್ಮಾ ಕುಟುಂಬ",
                    defaultPhone = "+91 98765 43210",
                    defaultAddress = "ಬಿ-42, ಆನಂದ್ ವಿಹಾರ್"
                ),
                StudioLanguage.MALAYALAM to LocalizedTemplateCopy(
                    badge = "സ്നേഹപൂർവ്വം ക്ഷണം",
                    title = "ഗൃഹപ്രവേശന ചടങ്ങ്",
                    message = "ഡിസംബർ 14 ഞായർ • രാവിലെ 10:30-ന്. ഏവരെയും സ്നേഹപൂർവ്വം ക്ഷണിക്കുന്നു.",
                    defaultName = "മേനോൻ കുടുംബം",
                    defaultPhone = "+91 98765 43210",
                    defaultAddress = "ബി-42, ആനന്ദ് വിഹാർ"
                ),
                StudioLanguage.PUNJABI to LocalizedTemplateCopy(
                    badge = "ਪਿਆਰ ਭਰਿਆ ਸੱਦਾ",
                    title = "ਗ੍ਰਹਿ ਪ੍ਰਵੇਸ਼ ਅਤੇ ਸ਼ੁਭ ਸਮਾਗਮ",
                    message = "ਐਤਵਾਰ, 14 ਦਸੰਬਰ • ਸਵੇਰੇ 10:30 ਵਜੇ। ਪਰਿਵਾਰ ਸਮੇਤ ਪਧਾਰਨ ਦੀ ਕਿਰਪਾਲਤਾ ਕਰਨੀ ਜੀ।",
                    defaultName = "ਗਿੱਲ ਪਰਿਵਾਰ",
                    defaultPhone = "+91 98765 43210",
                    defaultAddress = "ਬੀ-42, ਆਨੰਦ ਵਿਹਾਰ"
                ),
                StudioLanguage.ODIA to LocalizedTemplateCopy(
                    badge = "ସାଦର ନିମନ୍ତ୍ରଣ",
                    title = "ଗୃହପ୍ରବେଶ ଓ ସତ୍ୟନାରାୟଣ ପୂଜା",
                    message = "ରବିବାର, ୧୪ ଡିସେମ୍ବର • ସକାଳ ୧୦:୩୦। ସପରିବାର ଯୋଗଦେଇ ଆମକୁ କୃତାର୍ଥ କରନ୍ତୁ।",
                    defaultName = "ଶର୍ମା ପରିବାର",
                    defaultPhone = "+91 98765 43210",
                    defaultAddress = "ବି-୪୨, ଆନନ୍ଦ ବିହାର"
                ),
                StudioLanguage.ASSAMESE to LocalizedTemplateCopy(
                    badge = "সাদৰ নিমন্ত্ৰণ",
                    title = "গৃহপ্ৰৱেশ আৰু মাংগলিক অনুষ্ঠান",
                    message = "দেওবাৰ, ১৪ ডিচেম্বৰ • পুৱা ১০:৩০ বজাত। সপৰিয়ালে উপস্থিত থাকি আশীৰ্বাদ দিব।",
                    defaultName = "শৰ্মা পৰিয়াল",
                    defaultPhone = "+91 98765 43210",
                    defaultAddress = "বি-৪২, আনন্দ বিহাৰ"
                )
            )
        ),
        PosterTemplate(
            id = "grand_opening",
            category = TemplateCategory.INVITATIONS,
            emoji = "🎀",
            defaultThemeId = "marigold_saffron",
            defaultBackdrop = PosterBackdropStyle.FESTIVE_BANNER,
            copies = mapOf(
                StudioLanguage.HINDI to LocalizedTemplateCopy(
                    badge = "भव्य शुभारंभ",
                    title = "नए शोरूम का उद्घाटन समारोह",
                    message = "शनिवार, प्रातः 11 बजे। आपके शुभ आगमन एवं आशीर्वाद के हम आकांक्षी हैं। विशेष उपहार भी!",
                    defaultName = "शुभम कलेक्शन",
                    defaultPhone = "+91 98765 43210",
                    defaultAddress = "सिटी सेंटर मॉल के सामने"
                ),
                StudioLanguage.ENGLISH to LocalizedTemplateCopy(
                    badge = "Grand Opening",
                    title = "You Are Cordially Invited!",
                    message = "Join us for the Ribbon Cutting this Saturday at 11 AM. Enjoy special launch gifts and refreshments.",
                    defaultName = "Shubham Collection",
                    defaultPhone = "+91 98765 43210",
                    defaultAddress = "Opp. City Center Mall"
                ),
                StudioLanguage.MARATHI to LocalizedTemplateCopy(
                    badge = "भव्य शुभारंभ",
                    title = "नवीन दालनाचे उद्घाटन सोहळा",
                    message = "शनिवार, सकाळी ११ वाजता. आपल्या स्नेहपूर्ण उपस्थितीची आम्ही आतुरतेने वाट पाहत आहोत.",
                    defaultName = "शुभम कलेक्शन",
                    defaultPhone = "+91 98765 43210",
                    defaultAddress = "सिटी सेंटर समोर"
                ),
                StudioLanguage.BENGALI to LocalizedTemplateCopy(
                    badge = "শুভ উদ্বোধন",
                    title = "নতুন শোরুমের উদ্বোধনী অনুষ্ঠান",
                    message = "শনিবার, সকাল ১১টায়। আপনার সাদর উপস্থিতি আমাদের অনুপ্রাণিত করবে।",
                    defaultName = "শুভম কালেকশন",
                    defaultPhone = "+91 98765 43210",
                    defaultAddress = "সিটি সেন্টারের বিপরীতে"
                ),
                StudioLanguage.TAMIL to LocalizedTemplateCopy(
                    badge = "மகத்தான திறப்பு விழா",
                    title = "புதிய ஷோரூம் திறப்பு விழா",
                    message = "சனிக்கிழமை காலை 11 மணிக்கு. அனைவரும் வருகை தந்து சிறப்பிக்க வேண்டுகிறோம்.",
                    defaultName = "சுபம் கலெக்ஷன்",
                    defaultPhone = "+91 98765 43210",
                    defaultAddress = "சிட்டி சென்டர் எதிரில்"
                ),
                StudioLanguage.TELUGU to LocalizedTemplateCopy(
                    badge = "ఘన ప్రారంభోత్సవం",
                    title = "నూతన షోరూమ్ ప్రారంభోత్సవ ఆహ్వానం",
                    message = "శనివారం ఉదయం 11 గంటలకు. మీ శుభ రాకతో మా ఆనందాన్ని రెట్టింపు చేయండి.",
                    defaultName = "శుభం కలెక్షన్",
                    defaultPhone = "+91 98765 43210",
                    defaultAddress = "సిటీ సెంటర్ ఎదురుగా"
                ),
                StudioLanguage.GUJARATI to LocalizedTemplateCopy(
                    badge = "ભવ્ય શુભારંભ",
                    title = "નવા શોરૂમનો ઉદ્ઘાટન સમારોહ",
                    message = "શનિવાર, સવારે ૧૧ કલાકે. આપની શુભ હાજરીની અમને અપેક્ષા છે.",
                    defaultName = "શુભમ કલેક્શન",
                    defaultPhone = "+91 98765 43210",
                    defaultAddress = "સિટી સેન્ટર સામે"
                ),
                StudioLanguage.KANNADA to LocalizedTemplateCopy(
                    badge = "ಭವ್ಯ ಉದ್ಘಾಟನೆ",
                    title = "ಹೊಸ ಶೋರೂಂ ಉದ್ಘಾಟನಾ ಸಮಾರಂಭ",
                    message = "ಶನಿವಾರ ಬೆಳಿಗ್ಗೆ 11 ಗಂಟೆಗೆ. ತಾವೆಲ್ಲರೂ ಆಗಮಿಸಿ ಶುಭ ಹಾರೈಸಲು ವಿನಂತಿ.",
                    defaultName = "ಶುಭಂ ಕಲೆಕ್ಷನ್",
                    defaultPhone = "+91 98765 43210",
                    defaultAddress = "ಸಿಟಿ ಸೆಂಟರ್ ಎದುರು"
                ),
                StudioLanguage.MALAYALAM to LocalizedTemplateCopy(
                    badge = "മഹത്തായ ഉദ്ഘാടനം",
                    title = "പുതിയ ഷോറൂം ഉദ്ഘാടന ചടങ്ങ്",
                    message = "ശനിയാഴ്ച രാവിലെ 11 മണിക്ക്. ഏവരെയും ഹാർദ്ദവമായി സ്വാഗതം ചെയ്യുന്നു.",
                    defaultName = "ശുഭം കളക്ഷൻ",
                    defaultPhone = "+91 98765 43210",
                    defaultAddress = "സിറ്റി സെന്ററിന് എതിർവശം"
                ),
                StudioLanguage.PUNJABI to LocalizedTemplateCopy(
                    badge = "ਸ਼ਾਨਦਾਰ ਉਦਘਾਟਨ",
                    title = "ਨਵੇਂ ਸ਼ੋਅਰੂਮ ਦਾ ਉਦਘਾਟਨ ਸਮਾਰੋਹ",
                    message = "ਸ਼ਨੀਵਾਰ, ਸਵੇਰੇ 11 ਵਜੇ। ਤੁਹਾਡੀ ਮੌਜੂਦਗੀ ਸਾਡੇ ਲਈ ਮਾਣ ਵਾਲੀ ਗੱਲ ਹੋਵੇਗੀ।",
                    defaultName = "ਸ਼ੁਭਮ ਕਲੈਕਸ਼ਨ",
                    defaultPhone = "+91 98765 43210",
                    defaultAddress = "ਸਿਟੀ ਸੈਂਟਰ ਦੇ ਸਾਹਮਣੇ"
                ),
                StudioLanguage.ODIA to LocalizedTemplateCopy(
                    badge = "ଭବ୍ୟ ଶୁଭାରମ୍ଭ",
                    title = "ନୂଆ ଶୋ’ରୁମ୍‌ର ଉଦ୍‌ଘାଟନୀ ଉତ୍ସବ",
                    message = "ଶନିବାର ସକାଳ ୧୧ଟାରେ। ଆପଣଙ୍କ ଶୁଭ ଉପସ୍ଥିତି ଏକାନ୍ତ କାମ୍ୟ।",
                    defaultName = "ଶୁଭମ୍ କଲେକ୍ସନ୍",
                    defaultPhone = "+91 98765 43210",
                    defaultAddress = "ସିଟି ସେଣ୍ଟର ସମ୍ମୁଖ"
                ),
                StudioLanguage.ASSAMESE to LocalizedTemplateCopy(
                    badge = "শুভ উদ্বোধন",
                    title = "নতুন শ্ব’ৰুমৰ উদ্বোধনী অনুষ্ঠান",
                    message = "শনিবাৰ, পুৱা ১১ বজাত। আপোনাৰ উপস্থিতিয়ে আমাক অনুপ্ৰাণিত কৰিব।",
                    defaultName = "শুভম কালেকচন",
                    defaultPhone = "+91 98765 43210",
                    defaultAddress = "চিটি চেন্টাৰৰ সন্মুখত"
                )
            )
        ),
        PosterTemplate(
            id = "formal_notice",
            category = TemplateCategory.INVITATIONS,
            emoji = "📢",
            defaultThemeId = "ivory_temple",
            defaultBackdrop = PosterBackdropStyle.MINIMAL_BORDER,
            copies = mapOf(
                StudioLanguage.HINDI to LocalizedTemplateCopy(
                    badge = "आवश्यक सूचना",
                    title = "सोसाइटी वार्षिक बैठक सूचना",
                    message = "सभी सम्मानित सदस्यों को सूचित किया जाता है कि इस रविवार प्रातः 10 बजे सामुदायिक भवन में आवश्यक बैठक होगी।",
                    defaultName = "अध्यक्ष, रेज़िडेंट वेलफेयर एसोसिएशन",
                    defaultPhone = "+91 98765 43210",
                    defaultAddress = "कृपया समय पर उपस्थित हों"
                ),
                StudioLanguage.ENGLISH to LocalizedTemplateCopy(
                    badge = "Formal Notice",
                    title = "Community Meeting Announcement",
                    message = "All respected residents are kindly informed that the quarterly society meeting will be held this Sunday at 10 AM.",
                    defaultName = "President, Resident Welfare Assoc.",
                    defaultPhone = "+91 98765 43210",
                    defaultAddress = "Community Hall • Kindly Attend"
                ),
                StudioLanguage.MARATHI to LocalizedTemplateCopy(
                    badge = "महत्त्वाची सूचना",
                    title = "सोसायटी वार्षिक सभा सूचना",
                    message = "सर्व सन्माननीय सभासदांना कळविण्यात येते की येत्या रविवारी सकाळी १० वाजता महत्त्वाची सभा आयोजित केली आहे.",
                    defaultName = "अध्यक्ष, गृहनिर्माण संस्था",
                    defaultPhone = "+91 98765 43210",
                    defaultAddress = "वेळेवर उपस्थित राहावे ही विनंती"
                ),
                StudioLanguage.BENGALI to LocalizedTemplateCopy(
                    badge = "জরুরি বিজ্ঞপ্তি",
                    title = "আবাসন কমিটির সাধারণ সভা",
                    message = "সম্মানীয় সকল সদস্যকে জানানো যাচ্ছে যে আগামী রবিবার সকাল ১০টায় কমিউনিটি হলে জরুরি সভা অনুষ্ঠিত হবে।",
                    defaultName = "সম্পাদক, আবাসন সমিতি",
                    defaultPhone = "+91 98765 43210",
                    defaultAddress = "সকলের উপস্থিতি একান্ত কাম্য"
                ),
                StudioLanguage.TAMIL to LocalizedTemplateCopy(
                    badge = "முக்கிய அறிவிப்பு",
                    title = "குடியிருப்போர் நலச் சங்கக் கூட்டம்",
                    message = "வரும் ஞாயிறு காலை 10 மணிக்கு சமுதாயக் கூடத்தில் பொதுக்குழுக் கூட்டம் நடைபெறும் எனத் தெரிவிக்கப்படுகிறது.",
                    defaultName = "தலைவர், நலச் சங்கம்",
                    defaultPhone = "+91 98765 43210",
                    defaultAddress = "அனைவரும் தவறாது கலந்துகொள்ளவும்"
                ),
                StudioLanguage.TELUGU to LocalizedTemplateCopy(
                    badge = "ముఖ్య ప్రకటన",
                    title = "సంఘం సాధారణ సమావేశం",
                    message = "గౌరవనీయులైన సభ్యులందరికీ తెలియజేయునది ఏమనగా, ఈ ఆదివారం ఉదయం 10 గం.లకు సమావేశం జరుగును.",
                    defaultName = "అధ్యక్షులు, వెల్ఫేర్ అసోసియేషన్",
                    defaultPhone = "+91 98765 43210",
                    defaultAddress = "సకాలంలో హాజరుకాగలరు"
                ),
                StudioLanguage.GUJARATI to LocalizedTemplateCopy(
                    badge = "અગત્યની સૂચના",
                    title = "સોસાયટી વાર્ષિક સભા નોટિસ",
                    message = "તમામ સન્માનનીય સભ્યોને જણાવવાનું કે આ રવિવારે સવારે ૧૦ કલાકે કોમ્યુનિટી હોલમાં અગત્યની સભા રાખવામાં આવી છે.",
                    defaultName = "પ્રમુખ, સોસાયટી કમિટી",
                    defaultPhone = "+91 98765 43210",
                    defaultAddress = "સમયસર હાજર રહેવા વિનંતી"
                ),
                StudioLanguage.KANNADA to LocalizedTemplateCopy(
                    badge = "ಪ್ರಮುಖ ಪ್ರಕಟಣೆ",
                    title = "ಸಮಾಜದ ಸಾಮಾನ್ಯ ಸಭೆ ಪ್ರಕಟಣೆ",
                    message = "ಎಲ್ಲಾ ಗೌರವಾನ್ವಿತ ಸದಸ್ಯರಿಗೆ ಈ ಭಾನುವಾರ ಬೆಳಿಗ್ಗೆ 10 ಗಂಟೆಗೆ ಸಮುದಾಯ ಭವನದಲ್ಲಿ ಸಭೆ ಇದೆ ಎಂದು ತಿಳಿಸಲಾಗಿದೆ.",
                    defaultName = "ಅಧ್ಯಕ್ಷರು, ನಿವಾಸಿಗಳ ಸಂಘ",
                    defaultPhone = "+91 98765 43210",
                    defaultAddress = "ದಯವಿಟ್ಟು ಸಮಯಕ್ಕೆ ಸರಿಯಾಗಿ ಬನ್ನಿ"
                ),
                StudioLanguage.MALAYALAM to LocalizedTemplateCopy(
                    badge = "അറിയിപ്പ്",
                    title = "റെസിഡന്റ്‌സ് അസോസിയേഷൻ യോഗം",
                    message = "എല്ലാ ബഹുമാന്യ അംഗങ്ങളും ഈ ഞായറാഴ്ച രാവിലെ 10 മണിക്ക് കമ്മ്യൂണിറ്റി ഹാളിൽ യോഗത്തിന് എത്തിച്ചേരുക.",
                    defaultName = "പ്രസിഡന്റ്, റെസിഡന്റ്‌സ് അസോസിയേഷൻ",
                    defaultPhone = "+91 98765 43210",
                    defaultAddress = "കൃത്യസമയത്ത് പങ്കെടുക്കുക"
                ),
                StudioLanguage.PUNJABI to LocalizedTemplateCopy(
                    badge = "ਜ਼ਰੂਰੀ ਸੂਚਨਾ",
                    title = "ਸੋਸਾਇਟੀ ਸਾਲਾਨਾ ਮੀਟਿੰਗ ਸੂਚਨਾ",
                    message = "ਸਾਰੇ ਸਤਿਕਾਰਯੋਗ ਮੈਂਬਰਾਂ ਨੂੰ ਸੂਚਿਤ ਕੀਤਾ ਜਾਂਦਾ ਹੈ ਕਿ ਐਤਵਾਰ ਸਵੇਰੇ 10 ਵਜੇ ਕਮਿਊਨਿਟੀ ਹਾਲ ਵਿੱਚ ਮੀਟਿੰਗ ਹੋਵੇਗੀ।",
                    defaultName = "ਪ੍ਰਧਾਨ, ਵੈਲਫੇਅਰ ਐਸੋਸੀਏਸ਼ਨ",
                    defaultPhone = "+91 98765 43210",
                    defaultAddress = "ਸਮੇਂ ਸਿਰ ਪਹੁੰਚਣ ਦੀ ਕਿਰਪਾਲਤਾ ਕਰਨੀ"
                ),
                StudioLanguage.ODIA to LocalizedTemplateCopy(
                    badge = "ଆବଶ୍ୟକ ସୂଚନା",
                    title = "ସୋସାଇଟି ବାର୍ଷିକ ବୈଠକ ସୂଚନା",
                    message = "ସମସ୍ତ ସମ୍ମାନିତ ସଦସ୍ୟଙ୍କୁ ଜଣାଯାଉଛି ଯେ ଆସନ୍ତା ରବିବାର ସକାଳ ୧୦ଟାରେ କମ୍ୟୁନିଟି ହଲ୍‌ରେ ବୈଠକ ଅନୁଷ୍ଠିତ ହେବ।",
                    defaultName = "ସଭାପତି, କଲ୍ୟାଣ ସମିତି",
                    defaultPhone = "+91 98765 43210",
                    defaultAddress = "ସମୟାନୁଯାୟୀ ଉପସ୍ଥିତ ରୁହନ୍ତୁ"
                ),
                StudioLanguage.ASSAMESE to LocalizedTemplateCopy(
                    badge = "গুৰুত্বপূৰ্ণ জাননী",
                    title = "সমিতিৰ বাৰ্ষিক সাধাৰণ সভা",
                    message = "সন্মানীয় সকলো সদস্যকে জনোৱা যায় যে অহা দেওবাৰে পুৱা ১০ বজাত সমূহীয়া ভৱনত জৰুৰী সভা অনুষ্ঠিত হ’ব।",
                    defaultName = "সভাপতি, কল্যাণ সমিতি",
                    defaultPhone = "+91 98765 43210",
                    defaultAddress = "সময়মতে উপস্থিত থাকিব"
                )
            )
        )
    )
}
