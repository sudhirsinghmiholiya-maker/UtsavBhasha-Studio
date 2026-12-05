package com.example.data

import com.example.model.GalleryFilterCategory
import com.example.model.LocalizedTemplateCopy
import com.example.model.PosterAspectRatio
import com.example.model.PosterBackdropStyle
import com.example.model.PosterTemplate
import com.example.model.StudioLanguage
import com.example.model.TemplateCategory

internal object Phase2ValueTemplatePack {

    private fun build12LangCopies(
        entries: Map<StudioLanguage, LocalizedTemplateCopy>
    ): Map<StudioLanguage, LocalizedTemplateCopy> = entries

    val list: List<PosterTemplate> = listOf(
        // 1. Flash Sale / 24-Hour Offer
        PosterTemplate(
            id = "flash_sale_offer",
            category = TemplateCategory.BUSINESS,
            emoji = "⚡",
            defaultThemeId = "bold_desi",
            defaultBackdrop = PosterBackdropStyle.FESTIVE_BANNER,
            galleryTags = setOf(
                GalleryFilterCategory.BUSINESS,
                GalleryFilterCategory.BANNERS,
                GalleryFilterCategory.SOCIAL_POSTS
            ),
            searchKeywords = "flash sale offer discount deal limited time 50% off dhamaka",
            copies = build12LangCopies(
                mapOf(
                    StudioLanguage.HINDI to LocalizedTemplateCopy("24 घंटे का महा ऑफ़र", "बंपर फ़्लैश सेल — भारी छूट आज ही!", "सीमित समय के लिए सभी पसंदीदा आइटम्स पर विशेष बचत और फ्री गिफ़्ट पाएं।", "महालक्ष्मी स्टोर्स", "+91 98765 43210", "सदर बाज़ार रोड"),
                    StudioLanguage.ENGLISH to LocalizedTemplateCopy("24-Hour Flash Sale", "Limited Time Mega Offer — Flat Savings!", "Grab top-rated stock at special bundle prices today only. Visit or order on WhatsApp!", "Mahalaxmi Stores", "+91 98765 43210", "Main Market Road"),
                    StudioLanguage.MARATHI to LocalizedTemplateCopy("फ्लॅश सेल ऑफर", "आजचा खास महा-ऑफर — जबरदस्त सूट!", "मर्यादित वेळेसाठी सर्व आवडत्या वस्तूंवर विशेष बचत व भेटवस्तू.", "महालक्ष्मी स्टोअर्स", "+91 98765 43210", "मुख्य बाजार रोड"),
                    StudioLanguage.BENGALI to LocalizedTemplateCopy("ফ্ল্যাশ সেল অফার", "সীমিত সময়ের মেগা সেল — দারুণ ছাড়!", "আজকের জন্য সেরা সব পণ্যে বিশেষ ছাড় ও আকর্ষণীয় উপহার।", "মহালক্ষ্মী স্টোরস", "+91 98765 43210", "মেইন মার্কেট রোড"),
                    StudioLanguage.TAMIL to LocalizedTemplateCopy("ஃப்ளாஷ் சேல் சலுகை", "இன்று மட்டும் மெகா தள்ளுபடி!", "குறைந்த நேர சிறப்பு சலுகையில் உங்கள் விருப்பப் பொருட்களை வாங்குங்கள்.", "மகாலட்சுமி ஸ்டோர்ஸ்", "+91 98765 43210", "மெயின் பஜார்"),
                    StudioLanguage.TELUGU to LocalizedTemplateCopy("ఫ్లాష్ సేల్ ఆఫర్", "24 గంటల మెగా సేల్ — భారీ తగ్గింపు!", "పరిమిత సమయం వరకు అన్ని ప్రముఖ వస్తువులపై ప్రత్యేక ఆదా పొందండి.", "మహాలక్ష్మి స్టోర్స్", "+91 98765 43210", "మెయిన్ బజార్"),
                    StudioLanguage.GUJARATI to LocalizedTemplateCopy("ફ્લેશ સેલ ઓફર", "આજનો બમ્પર સેલ — ભારે બચત!", "મર્યાદિત સમય માટે તમામ લોકપ્રિય વસ્તુઓ પર ખાસ ડિસ્કાઉન્ટ.", "મહાલક્ષ્મી સ્ટોર્સ", "+91 98765 43210", "મેઇન બજાર"),
                    StudioLanguage.KANNADA to LocalizedTemplateCopy("ಫ್ಲ್ಯಾಶ್ ಸೇಲ್ ಆಫರ್", "24 ಗಂಟೆಗಳ ಮೆಗಾ ಸೇಲ್ — ಭರ್ಜರಿ ರಿಯಾಯಿತಿ!", "ಸೀಮಿತ ಅವಧಿಗೆ ಎಲ್ಲಾ ಜನಪ್ರಿಯ ವಸ್ತುಗಳ ಮೇಲೆ ವಿಶೇಷ ಉಳಿತಾಯ.", "ಮಹಾಲಕ್ಷ್ಮಿ ಸ್ಟೋರ್ಸ್", "+91 98765 43210", "ಮೇನ್ ಬಜಾರ್"),
                    StudioLanguage.MALAYALAM to LocalizedTemplateCopy("ഫ്ലാഷ് സെയിൽ ഓഫർ", "ഇന്ന് മാത്രം മെഗാ സെയിൽ — വൻ കിഴിവ്!", "പരിമിത സമയത്തേക്ക് മികച്ച ഉൽപ്പന്നങ്ങൾക്ക് പ്രത്യേക വിലക്കിഴിവ്.", "മഹാലക്ഷ്മി സ്റ്റോഴ്സ്", "+91 98765 43210", "മെയിൻ മാർക്കറ്റ്"),
                    StudioLanguage.PUNJABI to LocalizedTemplateCopy("ਫਲੈਸ਼ ਸੇਲ ਆਫਰ", "24 ਘੰਟੇ ਦੀ ਬੰਪਰ ਸੇਲ — ਭਾਰੀ ਛੋਟ!", "ਸੀਮਤ ਸਮੇਂ ਲਈ ਸਾਰੇ ਖਾਸ ਸਮਾਨ 'ਤੇ ਵੱਡੀ ਬਚਤ ਦਾ ਲਾਭ ਉਠਾਓ।", "ਮਹਾਲਕਸ਼ਮੀ ਸਟੋਰਜ਼", "+91 98765 43210", "ਮੇਨ ਬਾਜ਼ਾਰ"),
                    StudioLanguage.ODIA to LocalizedTemplateCopy("ଫ୍ଲାସ୍ ସେଲ୍ ଅଫର୍", "୨୪ ଘଣ୍ଟାର ମେଗା ସେଲ୍ — ବିଶେଷ ରିହାତି!", "ସୀମିତ ସମୟ ପାଇଁ ସମସ୍ତ ଲୋକପ୍ରିୟ ସାମଗ୍ରୀରେ ବିଶେଷ ସଞ୍ଚୟ ପାଆନ୍ତୁ।", "ମହାଲକ୍ଷ୍ମୀ ଷ୍ଟୋର୍ସ୍", "+91 98765 43210", "ମେନ୍ ବଜାର୍"),
                    StudioLanguage.ASSAMESE to LocalizedTemplateCopy("ফ্লেচ চেল অফাৰ", "২৪ ঘণ্টীয়া মেগা চেল — বিশেষ ৰেহাই!", "সীমিত সময়ৰ বাবে আমাৰ শ্ৰেষ্ঠ সামগ্ৰীত আকৰ্ষণীয় ৰেহাই পাওক।", "মহালক্ষ্মী ষ্টোৰ্ছ", "+91 98765 43210", "মেইন বজাৰ")
                )
            )
        ),

        // 2. Digital Business / Visiting Card
        PosterTemplate(
            id = "digital_visiting_card",
            category = TemplateCategory.BUSINESS,
            emoji = "🪪",
            defaultThemeId = "emerald_gold",
            defaultBackdrop = PosterBackdropStyle.MINIMAL_BORDER,
            galleryTags = setOf(GalleryFilterCategory.BUSINESS, GalleryFilterCategory.SOCIAL_POSTS),
            searchKeywords = "visiting card business card digital contact service shop profile",
            defaultAspectRatio = PosterAspectRatio.PORTRAIT,
            copies = build12LangCopies(
                mapOf(
                    StudioLanguage.HINDI to LocalizedTemplateCopy("डिजिटल बिज़नेस कार्ड", "भरोसेमंद सेवाएं व प्रीमियम क्वालिटी — हर ऑर्डर समय पर", "होम डिलीवरी, होलसेल व रिटेल ऑर्डर और तुरंत सहायता के लिए अभी संपर्क करें।", "अग्रवाल ट्रेडर्स & सर्विसेस", "+91 98765 43210", "सुबह 9 से रात 9 • WhatsApp ऑर्डर"),
                    StudioLanguage.ENGLISH to LocalizedTemplateCopy("Digital Visiting Card", "Trusted Quality & Fast Doorstep Service", "Retail, wholesale, custom bookings & quick WhatsApp support available daily.", "Agarwal Traders & Services", "+91 98765 43210", "Open 9 AM – 9 PM • Order on WhatsApp"),
                    StudioLanguage.MARATHI to LocalizedTemplateCopy("डिजिटल बिझनेस कार्ड", "विश्वासू सेवा आणि सर्वोत्तम दर्जा", "रिटेल, होलसेल ऑर्डर्स व तत्काळ सेवेसाठी आजच संपर्क साधा.", "अग्रवाल ट्रेडर्स अँड सर्व्हिसेस", "+91 98765 43210", "सकाळी ९ ते रात्री ९ • WhatsApp सेवा"),
                    StudioLanguage.BENGALI to LocalizedTemplateCopy("ডিজিটাল ভিজিটিং কার্ড", "বিশ্বস্ত পরিষেবা ও সেরা গুণমানের নিশ্চয়তা", "হোম ডেলিভারি, হোলসেল ও রিটেল অর্ডারের জন্য যোগাযোগ করুন।", "আগরওয়াল ট্রেডার্স অ্যান্ড সার্ভিসেস", "+91 98765 43210", "সকাল ৯টা – রাত ৯টা • হোয়াটসঅ্যাপ"),
                    StudioLanguage.TAMIL to LocalizedTemplateCopy("டிஜிட்டல் விசிட்டிங் கார்டு", "நம்பகமான சேவை மற்றும் உயர்தர பொருட்கள்", "சில்லறை, மொத்த விற்பனை மற்றும் உடனடி டெலிவரிக்கு தொடர்பு கொள்ளுங்கள்.", "அகர்வால் டிரேடர்ஸ்", "+91 98765 43210", "காலை 9 – இரவு 9 • WhatsApp"),
                    StudioLanguage.TELUGU to LocalizedTemplateCopy("డిజిటల్ విజిటింగ్ కార్డ్", "నమ్మకమైన సేవ మరియు నాణ్యమైన ఉత్పత్తులు", "రిటైల్, హోల్‌సేల్ మరియు హోమ్ డెలివరీ కోసం సంప్రదించండి.", "అగర్వాల్ ట్రేడర్స్", "+91 98765 43210", "ఉదయం 9 – రాత్రి 9 • WhatsApp"),
                    StudioLanguage.GUJARATI to LocalizedTemplateCopy("ડિજિટલ બિઝનેસ કાર્ડ", "વિશ્વસનીય સેવા અને ઉત્તમ ગુણવત્તા", "રિટેલ, હોલસેલ અને ઝડપી હોમ ડિલિવરી માટે આજે જ સંપર્ક કરો.", "અગ્રવાલ ટ્રેડર્સ & સર્વિસિસ", "+91 98765 43210", "સવારે 9 થી રાત્રે 9 • WhatsApp"),
                    StudioLanguage.KANNADA to LocalizedTemplateCopy("ಡಿಜಿಟಲ್ ವಿಸಿಟಿಂಗ್ ಕಾರ್ಡ್", "ನಂಬಿಕೆಯ ಸೇವೆ ಮತ್ತು ಉತ್ತಮ ಗುಣಮಟ್ಟ", "ರಿಟೇಲ್, ಹೋಲ್‌ಸೇಲ್ ಮತ್ತು ತ್ವರಿತ ಹೋಮ್ ಡೆಲಿವರಿಗಾಗಿ ಸಂಪರ್ಕಿಸಿ.", "ಅಗರ್ವಾಲ್ ಟ್ರೇಡರ್ಸ್", "+91 98765 43210", "ಬೆಳಿಗ್ಗೆ 9 – ರಾತ್ರಿ 9 • WhatsApp"),
                    StudioLanguage.MALAYALAM to LocalizedTemplateCopy("ഡിജിറ്റൽ വിസിറ്റിംഗ് കാർഡ്", "വിശ്വസനീയമായ സേവനവും മികച്ച ഗുണമേന്മയും", "റീട്ടെയിൽ, ഹോൾസെയിൽ ഓർഡറുകൾക്കും ഹോം ഡെലിവറിക്കും വിളിക്കൂ.", "അഗർവാൾ ട്രേഡേഴ്സ്", "+91 98765 43210", "രാവിലെ 9 – രാത്രി 9 • WhatsApp"),
                    StudioLanguage.PUNJABI to LocalizedTemplateCopy("ਡਿਜੀਟਲ ਬਿਜ਼ਨਸ ਕਾਰਡ", "ਭਰੋਸੇਮੰਦ ਸੇਵਾ ਅਤੇ ਵਧੀਆ ਕੁਆਲਿਟੀ", "ਰਿਟੇਲ, ਹੋਲਸੇਲ ਅਤੇ ਤੁਰੰਤ ਹੋਮ ਡਿਲਿਵਰੀ ਲਈ ਅੱਜ ਹੀ ਸੰਪਰਕ ਕਰੋ।", "ਅਗਰਵਾਲ ਟ੍ਰੇਡਰਜ਼", "+91 98765 43210", "ਸਵੇਰੇ 9 ਤੋਂ ਰਾਤ 9 • WhatsApp"),
                    StudioLanguage.ODIA to LocalizedTemplateCopy("ଡିଜିଟାଲ୍ ବିଜନେସ୍ କାର୍ଡ", "ବିଶ୍ୱସ୍ତ ସେବା ଓ ଉତ୍ତମ ଗୁଣମାନର ଗ୍ୟାରେଣ୍ଟି", "ରିଟେଲ୍, ହୋଲସେଲ୍ ଏବଂ ଶୀଘ୍ର ଡେଲିଭରି ପାଇଁ ଯୋଗାଯୋଗ କରନ୍ତୁ।", "ଅଗ୍ରୱାଲ ଟ୍ରେଡର୍ସ୍", "+91 98765 43210", "ସକାଳ ୯ – ରାତି ୯ • WhatsApp"),
                    StudioLanguage.ASSAMESE to LocalizedTemplateCopy("ডিজিটেল বিজনেছ কাৰ্ড", "বিশ্বাসযোগ্য সেৱা আৰু শ্ৰেষ্ঠ মানদণ্ড", "হোম ডেলিভাৰী, পাইকাৰী আৰু খুচুৰা অৰ্ডাৰৰ বাবে যোগাযোগ কৰক।", "আগৰৱালা ট্ৰেডাৰ্ছ", "+91 98765 43210", "পুৱা ৯ – নিশা ৯ • WhatsApp")
                )
            )
        ),

        // 3. Shubh Vivah / Wedding Invitation
        PosterTemplate(
            id = "shubh_vivah_invite",
            category = TemplateCategory.INVITATIONS,
            emoji = "💍",
            defaultThemeId = "velvet_crimson",
            defaultBackdrop = PosterBackdropStyle.MANDALA_FRAME,
            galleryTags = setOf(GalleryFilterCategory.INVITATIONS),
            searchKeywords = "wedding marriage shubh vivah shadi invitation sangeet haldi reception",
            copies = build12LangCopies(
                mapOf(
                    StudioLanguage.HINDI to LocalizedTemplateCopy("शुभ विवाह निमंत्रण", "परिणय सूत्र बंधन — सपरिवार पधारने का स्नेहभरा न्योता", "आपकी पावन उपस्थिति व आशीर्वाद हमारे इस मंगल उत्सव को यादगार बनाएगी।", "शर्मा एवं वर्मा परिवार", "+91 98765 43210", "रविवार, 22 नवम्बर • सायं 7 बजे • उत्सव वाटिका"),
                    StudioLanguage.ENGLISH to LocalizedTemplateCopy("Wedding Invitation", "Cordially Inviting You With Family", "Your warm presence and blessings will make this auspicious union truly unforgettable.", "Sharma & Verma Family", "+91 98765 43210", "Sunday • 7:00 PM • Utsav Vatika"),
                    StudioLanguage.MARATHI to LocalizedTemplateCopy("शुभ विवाह निमंत्रण", "मंगल परिणय सोहळा — सहकुटुंब आग्रहाचे निमंत्रण", "आपली स्नेहपूर्ण उपस्थिती व आशीर्वाद या मंगल सोहळ्याची शोभा वाढवतील.", "शर्मा व वर्मा परिवार", "+91 98765 43210", "रविवार • सायंकाळी ७ वाजता • उत्सव वाटिका"),
                    StudioLanguage.BENGALI to LocalizedTemplateCopy("শুভ বিবাহ নিমন্ত্রণ", "শুভ পরিণয় অনুষ্ঠান — সপরিবারে আমন্ত্রণ", "আপনার সাদর উপস্থিতি ও আশীর্বাদ এই আনন্দঘন মুহূর্তকে চিরস্মরণীয় করে তুলবে।", "শর্মা ও বর্মা পরিবার", "+91 98765 43210", "রবিবার • সন্ধ্যা ৭টা • উৎসব বাটিকা"),
                    StudioLanguage.TAMIL to LocalizedTemplateCopy("திருமண அழைப்பிதழ்", "மங்கள திருமண விழா — குடும்பத்துடன் வருக", "உங்கள் அன்பான வருகையும் ஆசீர்வாதமும் இந்த இனிய நாளை சிறப்பாக்கும்.", "சர்மா & வர்மா குடும்பம்", "+91 98765 43210", "ஞாயிறு • மாலை 7 மணி • உத்சவ் மஹால்"),
                    StudioLanguage.TELUGU to LocalizedTemplateCopy("శుభ వివాహ ఆహ్వానం", "కళ్యాణ మహోత్సవం — సకుటుంబ ఆహ్వానం", "మీ ఆత్మీయ రాక మరియు ఆశీస్సులు ఈ శుభ కార్యాన్ని మరింత మధురంగా మారుస్తాయి.", "శర్మ & వర్మ కుటుంబం", "+91 98765 43210", "ఆదివారం • రాత్రి 7 గంటలకు • ఉత్సవ్ వాటిక"),
                    StudioLanguage.GUJARATI to LocalizedTemplateCopy("શુભ લગ્ન નિમંત્રણ", "માંગલિક વિવાહ પ્રસંગ — સહપરિવાર પધારવા આમંત્રણ", "આપની સ્નેહભરી ઉપસ્થિતિ અને આશીર્વાદ આ શુભ પ્રસંગની શોભા વધારશે.", "શર્મા અને વર્મા પરિવાર", "+91 98765 43210", "રવિવાર • સાંજે 7 વાગ્યે • ઉત્સવ વાટિકા"),
                    StudioLanguage.KANNADA to LocalizedTemplateCopy("ಶುಭ ವಿವಾಹ ಆಮಂತ್ರಣ", "ಮಂಗಳ ಕಲ್ಯಾಣ ಮಹೋತ್ಸವ — ಕುಟುಂಬ ಸಮೇತ ಬನ್ನಿ", "ನಿಮ್ಮ ಪ್ರೀತಿಯ ಉಪಸ್ಥಿತಿ ಮತ್ತು ಆಶೀರ್ವಾದ ಈ ಶುಭ ದಿನವನ್ನು ಅವಿಸ್ಮರಣೀಯಗೊಳಿಸುತ್ತದೆ.", "ಶರ್ಮಾ ಮತ್ತು ವರ್ಮಾ ಕುಟುಂಬ", "+91 98765 43210", "ಭಾನುವಾರ • ಸಂಜೆ 7ಕ್ಕೆ • ಉತ್ಸವ ವಾಟಿಕಾ"),
                    StudioLanguage.MALAYALAM to LocalizedTemplateCopy("വിവാഹ ക്ഷണക്കത്ത്", "ശുഭ വിവാഹ മഹോത്സവം — കുടുംബസമേതം ക്ഷണിക്കുന്നു", "നിങ്ങളുടെ സാന്നിധ്യവും അനുഗ്രഹവും ഈ ശുഭമുഹൂർത്തത്തെ മനോഹരമാക്കും.", "ശർമ്മ & വർമ്മ കുടുംബം", "+91 98765 43210", "ഞായർ • വൈകിട്ട് 7 മണി • ഉത്സവ് ഓഡിറ്റോറിയം"),
                    StudioLanguage.PUNJABI to LocalizedTemplateCopy("ਸ਼ੁਭ ਵਿਆਹ ਸੱਦਾ", "ਸ਼ੁਭ ਅਨੰਦ ਕਾਰਜ ਤੇ ਰਿਸੈਪਸ਼ਨ — ਪਰਿਵਾਰ ਸਮੇਤ ਆਓ", "ਤੁਹਾਡੀ ਨਿੱਘੀ ਹਾਜ਼ਰੀ ਅਤੇ ਅਸੀਸਾਂ ਇਸ ਖੁਸ਼ੀ ਭਰੇ ਸਮਾਗਮ ਦੀ ਰੌਣਕ ਵਧਾਉਣਗੀਆਂ।", "ਸ਼ਰਮਾ ਅਤੇ ਵਰਮਾ ਪਰਿਵਾਰ", "+91 98765 43210", "ਐਤਵਾਰ • ਸ਼ਾਮ 7 ਵਜੇ • ਉਤਸਵ ਵਾਟਿਕਾ"),
                    StudioLanguage.ODIA to LocalizedTemplateCopy("ଶୁଭ ବିବାହ ନିମନ୍ତ୍ରଣ", "ମାଙ୍ଗଳିକ ପରିଣୟ ଉତ୍ସବ — ସପରିବାର ନିମନ୍ତ୍ରଣ", "ଆପଣଙ୍କ ଶୁଭ ଉପସ୍ଥିତି ଓ ଆଶୀର୍ବାଦ ଏହି ମଙ୍ଗଳମୟ ମୁହୂର୍ତ୍ତକୁ ସ୍ମରଣୀୟ କରିବ।", "ଶର୍ମା ଓ ବର୍ମା ପରିବାର", "+91 98765 43210", "ରବିବାର • ସନ୍ଧ୍ୟା ୭ଟା • ଉତ୍ସବ ବାଟିକା"),
                    StudioLanguage.ASSAMESE to LocalizedTemplateCopy("শুভ বিবাহ নিমন্ত্ৰণ", "মাংগলিক বিবাহ অনুষ্ঠান — সপৰিয়ালে সাদৰ আমন্ত্ৰণ", "আপোনাৰ উপস্থিতি আৰু আশীৰ্বাদে আমাৰ এই শুভ অনুষ্ঠান সাৰ্থক কৰি তুলিব।", "শৰ্মা আৰু বৰ্মা পৰিয়াল", "+91 98765 43210", "দেওবাৰ • সন্ধিয়া ৭ বজাত • উৎসৱ বাটিকা")
                )
            )
        ),

        // 4. Griha Pravesh / Puja Muhurat Invite
        PosterTemplate(
            id = "griha_pravesh_muhurat",
            category = TemplateCategory.INVITATIONS,
            emoji = "🏡",
            defaultThemeId = "ivory_temple",
            defaultBackdrop = PosterBackdropStyle.MANDALA_FRAME,
            galleryTags = setOf(GalleryFilterCategory.INVITATIONS, GalleryFilterCategory.BUSINESS),
            searchKeywords = "griha pravesh housewarming puja havan vastu shanti invitation",
            copies = build12LangCopies(
                mapOf(
                    StudioLanguage.HINDI to LocalizedTemplateCopy("गृह प्रवेश आमंत्रण", "शुभ गृह प्रवेश, वास्तु पूजा एवं प्रीतिभोज", "नए आशियाने की खुशियों में शामिल होकर स्नेह व आशीर्वाद प्रदान करें।", "त्रिपाठी निवास", "+91 98765 43210", "सुबह 10:30 बजे पूजा • दोपहर 1 बजे प्रसाद"),
                    StudioLanguage.ENGLISH to LocalizedTemplateCopy("Housewarming Invite", "Shubh Griha Pravesh & Puja Ceremony", "Join us with your family for auspicious morning Puja followed by festive lunch.", "Tripathi Residence", "+91 98765 43210", "Morning Puja 10:30 AM • Lunch 1:00 PM"),
                    StudioLanguage.MARATHI to LocalizedTemplateCopy("गृहप्रवेश आमंत्रण", "शुभ गृहप्रवेश व वास्तुशांती पूजन", "आमच्या नवीन घरात आपल्या स्नेहपूर्ण उपस्थितीची व आशीर्वादाची अपेक्षा आहे.", "त्रिपाठी निवास", "+91 98765 43210", "सकाळी १०:३० वा. पूजा • दुपारी १ वा. महाप्रसाद"),
                    StudioLanguage.BENGALI to LocalizedTemplateCopy("গৃহপ্রবেশ নিমন্ত্রণ", "শুভ গৃহপ্রবেশ ও নারায়ণ পূজা", "আমাদের নতুন গৃহে সপরিবারে উপস্থিত থেকে শুভ আশীর্বাদ প্রদান করুন।", "ত্রিপাঠী নিবাস", "+91 98765 43210", "সকাল ১০:৩০টা পূজা • দুপুর ১টা প্রসাদ"),
                    StudioLanguage.TAMIL to LocalizedTemplateCopy("கிரகப்பிரவேச அழைப்பு", "புதுமனை புகுவிழா மற்றும் பூஜை", "எங்கள் புதிய இல்ல விழாவில் குடும்பத்துடன் கலந்து கொண்டு வாழ்த்துங்கள்.", "திரிபாதி இல்லம்", "+91 98765 43210", "காலை 10:30 பூஜை • மதியம் 1 மணி விருந்து"),
                    StudioLanguage.TELUGU to LocalizedTemplateCopy("గృహ ప్రవేశ ఆహ్వానం", "శుభ గృహప్రవేశం మరియు వాస్తు పూజ", "మా నూతన గృహ వేడుకలో కుటుంబంతో సహా విచ్చేసి ఆశీర్వదించండి.", "త్రిపాఠి నివాసం", "+91 98765 43210", "ఉదయం 10:30 పూజ • మధ్యాహ్నం 1 భోజనం"),
                    StudioLanguage.GUJARATI to LocalizedTemplateCopy("ગૃહ પ્રવેશ નિમંત્રણ", "શુભ ગૃહ પ્રવેશ, વાસ્તુ પૂજન અને પ્રસાદ", "અમારા નવા ઘરના શુભ પ્રસંગે પરિવાર સહિત પધારી આશીર્વાદ આપશો.", "ત્રિપાઠી નિવાસ", "+91 98765 43210", "સવારે 10:30 પૂજા • બપોરે 1:00 પ્રસાદ"),
                    StudioLanguage.KANNADA to LocalizedTemplateCopy("ಗೃಹ ಪ್ರವೇಶ ಆಮಂತ್ರಣ", "ಶುಭ ಗೃಹ ಪ್ರವೇಶ ಮತ್ತು ವಾಸ್ತು ಪೂಜೆ", "ನಮ್ಮ ಹೊಸ ಮನೆಯ ಶುಭ ಸಮಾರಂಭಕ್ಕೆ ಕುಟುಂಬ ಸಮೇತ ಬಂದು ಆಶೀರ್ವದಿಸಿ.", "ತ್ರಿಪಾಠಿ ನಿವಾಸ", "+91 98765 43210", "ಬೆಳಿಗ್ಗೆ 10:30 ಪೂಜೆ • ಮಧ್ಯಾಹ್ನ 1 ಪ್ರಸಾದ"),
                    StudioLanguage.MALAYALAM to LocalizedTemplateCopy("ഗൃഹപ്രവേശന ക്ഷണം", "ശുഭ ഗൃഹപ്രവേശവും വാസ്തു പൂജയും", "ഞങ്ങളുടെ പുതിയ വീട്ടിലെ ചടങ്ങിൽ കുടുംബസമേതം പങ്കെടുക്കണമെന്ന് അഭ്യർത്ഥിക്കുന്നു.", "ത്രിപാഠി ഭവനം", "+91 98765 43210", "രാവിലെ 10:30 പൂജ • ഉച്ചയ്ക്ക് 1 സദ്യ"),
                    StudioLanguage.PUNJABI to LocalizedTemplateCopy("ਗ੍ਰਹਿ ਪ੍ਰਵੇਸ਼ ਸੱਦਾ", "ਸ਼ੁਭ ਗ੍ਰਹਿ ਪ੍ਰਵੇਸ਼ ਅਤੇ ਹਵਨ ਪੂਜਾ", "ਸਾਡੇ ਨਵੇਂ ਘਰ ਦੀ ਖੁਸ਼ੀ ਵਿੱਚ ਪਰਿਵਾਰ ਸਮੇਤ ਸ਼ਾਮਲ ਹੋ ਕੇ ਅਸੀਸਾਂ ਦਿਓ ਜੀ।", "ਤ੍ਰਿਪਾਠੀ ਨਿਵਾਸ", "+91 98765 43210", "ਸਵੇਰੇ 10:30 ਪੂਜਾ • ਦੁਪਹਿਰ 1 ਵਜੇ ਪ੍ਰਸ਼ਾਦ"),
                    StudioLanguage.ODIA to LocalizedTemplateCopy("ଗୃହ ପ୍ରବେଶ ନିମନ୍ତ୍ରଣ", "ଶୁଭ ଗୃହ ପ୍ରବେଶ ଓ ବାସ୍ତୁ ପୂଜା", "ଆମର ନୂତନ ଗୃହର ଶୁଭ କାର୍ଯ୍ୟକ୍ରମରେ ସପରିବାର ଯୋଗଦେଇ ଆଶୀର୍ବାଦ କରନ୍ତୁ।", "ତ୍ରିପାଠୀ ନିବାସ", "+91 98765 43210", "ସକାଳ ୧୦:୩୦ ପୂଜା • ଦିନ ୧ଟା ପ୍ରସାଦ"),
                    StudioLanguage.ASSAMESE to LocalizedTemplateCopy("গৃহ প্ৰৱেশ নিমন্ত্ৰণ", "শুভ গৃহ প্ৰৱেশ আৰু বাস্তু পূজা", "আমাৰ নতুন ঘৰৰ মাংগলিক অনুষ্ঠানত সপৰিয়ালে উপস্থিত থাকি আশীৰ্বাদ দিব।", "ত্ৰিপাঠী নিবাস", "+91 98765 43210", "পুৱা ১০:৩০ পূজা • দিনৰ ১ বজাত প্ৰসাদ")
                )
            )
        ),

        // 5. Staff Wanted / We Are Hiring
        PosterTemplate(
            id = "staff_hiring_poster",
            category = TemplateCategory.BUSINESS,
            emoji = "📢",
            defaultThemeId = "turquoise_festive",
            defaultBackdrop = PosterBackdropStyle.MINIMAL_BORDER,
            galleryTags = setOf(GalleryFilterCategory.BUSINESS, GalleryFilterCategory.SOCIAL_POSTS),
            searchKeywords = "hiring job vacancy staff wanted salesman receptionist delivery helper",
            copies = build12LangCopies(
                mapOf(
                    StudioLanguage.HINDI to LocalizedTemplateCopy("नौकरी का अवसर • भर्ती", "अनुभवी स्टाफ़ की आवश्यकता है — तुरंत जुड़ें!", "सेल्स स्टाफ़, बिलिंग काउंटर व डिलीवरी पार्टनर की जरूरत। आकर्षक वेतन + बोनस।", "बालाजी मार्ट & इलेक्ट्रॉनिक्स", "+91 98765 43210", "इंटरव्यू समय: सुबह 11 से शाम 5 बजे तक"),
                    StudioLanguage.ENGLISH to LocalizedTemplateCopy("We Are Hiring", "Staff & Sales Executives Wanted — Join Today!", "Openings for Sales Counter, Billing Desk & Delivery Support. Good salary + perks.", "Balaji Mart & Electronics", "+91 98765 43210", "Walk-in Interview: 11 AM – 5 PM"),
                    StudioLanguage.MARATHI to LocalizedTemplateCopy("नोकरीची संधी • भरती", "अनुभवी स्टाफची आवश्यकता आहे — त्वरित संपर्क!", "सेल्स, बिलिंग आणि डिलिव्हरीसाठी पदे रिक्त. आकर्षक पगार + भत्ता.", "बालाजी मार्ट अँड इलेक्ट्रॉनिक्स", "+91 98765 43210", "मुलाखत: सकाळी ११ ते सायंकाळी ५"),
                    StudioLanguage.BENGALI to LocalizedTemplateCopy("চাকরির সুযোগ • নিয়োগ", "অভিজ্ঞ স্টাফ প্রয়োজন — আজই যোগ দিন!", "সেলস, বিলিং এবং ডেলিভারি পদে নিয়োগ চলছে। আকর্ষণীয় বেতন ও বোনাস।", "বালাজী মার্ট অ্যান্ড ইলেকট্রনিক্স", "+91 98765 43210", "সাক্ষাৎকার: সকাল ১১টা – বিকেল ৫টা"),
                    StudioLanguage.TAMIL to LocalizedTemplateCopy("வேலை வாய்ப்பு", "திறமையான பணியாளர்கள் தேவை — உடனே இணையுங்கள்!", "சேல்ஸ், பில்லிங் மற்றும் டெலிவரி பிரிவுகளுக்கு ஆட்கள் தேவை. நல்ல சம்பளம்.", "பாலாஜி மார்ட் & எலக்ட்ரானிக்ஸ்", "+91 98765 43210", "நேர்முகத் தேர்வு: காலை 11 – மாலை 5"),
                    StudioLanguage.TELUGU to LocalizedTemplateCopy("ఉద్యోగ అవకాశం • హైరింగ్", "అనుభవజ్ఞులైన స్టాఫ్ కావాలి — వెంటనే చేరండి!", "సేల్స్, బిల్లింగ్ మరియు డెలివరీ విభాగాల్లో ఖాళీలు. మంచి జీతం + బోనస్.", "బాలాజీ మార్ట్ & ఎలక్ట్రానిక్స్", "+91 98765 43210", "ఇంటర్వ్యూ: ఉదయం 11 – సాయంత్రం 5"),
                    StudioLanguage.GUJARATI to LocalizedTemplateCopy("નોકરીની તક • ભરતી", "અનુભવી સ્ટાફની જરૂર છે — આજે જ જોડાઓ!", "સેલ્સ, બિલિંગ અને ડિલિવરી માટે જગ્યા ખાલી છે. આકર્ષક પગાર + બોનસ.", "બાલાજી માર્ટ & ઇલેક્ટ્રોનિક્સ", "+91 98765 43210", "ઇન્ટરવ્યુ: સવારે 11 થી સાંજે 5"),
                    StudioLanguage.KANNADA to LocalizedTemplateCopy("ಉದ್ಯೋಗಾವಕಾಶ • ನೇಮಕಾತಿ", "ಅನುಭವಿ ಸಿಬ್ಬಂದಿ ಬೇಕಾಗಿದ್ದಾರೆ — ಇಂದೇ ಸಂಪರ್ಕಿಸಿ!", "ಸೇಲ್ಸ್, ಬಿಲ್ಲಿಂಗ್ ಮತ್ತು ಡೆಲಿವರಿ ಹುದ್ದೆಗಳಿಗೆ ಅವಕಾಶ. ಉತ್ತಮ ವೇತನ + ಬೋನಸ್.", "ಬಾಲಾಜಿ ಮಾರ್ಟ್ & ಎಲೆಕ್ಟ್ರಾನಿಕ್ಸ್", "+91 98765 43210", "ಸಂದರ್ಶನ: ಬೆಳಿಗ್ಗೆ 11 – ಸಂಜೆ 5"),
                    StudioLanguage.MALAYALAM to LocalizedTemplateCopy("തൊഴിലവസരം • നിയമനം", "പരിചയസമ്പന്നരായ സ്റ്റാഫിനെ ആവശ്യമുണ്ട്!", "സെയിൽസ്, ബില്ലിംഗ്, ഡെലിവറി തസ്തികകളിലേക്ക് ഉടൻ നിയമനം. മികച്ച ശമ്പളം.", "ബാലാജി മാർട്ട് & ഇലക്ട്രോണിക്സ്", "+91 98765 43210", "ഇന്റർവ്യൂ: രാവിലെ 11 – വൈകിട്ട് 5"),
                    StudioLanguage.PUNJABI to LocalizedTemplateCopy("ਨੌਕਰੀ ਦਾ ਮੌਕਾ • ਭਰਤੀ", "ਤਜਰਬੇਕਾਰ ਸਟਾਫ਼ ਦੀ ਲੋੜ ਹੈ — ਅੱਜ ਹੀ ਮਿਲੋ!", "ਸੇਲਜ਼, ਬਿਲਿੰਗ ਅਤੇ ਡਿਲਿਵਰੀ ਲਈ ਅਸਾਮੀਆਂ ਖਾਲੀ। ਵਧੀਆ ਤਨਖਾਹ + ਬੋਨਸ।", "ਬਾਲਾਜੀ ਮਾਰਟ ਐਂਡ ਇਲੈਕਟ੍ਰਾਨਿਕਸ", "+91 98765 43210", "ਇੰਟਰਵਿਊ: ਸਵੇਰੇ 11 ਤੋਂ ਸ਼ਾਮ 5 ਵਜੇ"),
                    StudioLanguage.ODIA to LocalizedTemplateCopy("ନିଯୁକ୍ତି ସୁଯୋଗ • ହାୟରିଂ", "ଅଭିଜ୍ଞ ଷ୍ଟାଫ୍ ଆବଶ୍ୟକ — ଶୀଘ୍ର ଯୋଗାଯୋଗ କରନ୍ତୁ!", "ସେଲ୍ସ, ବିଲିଂ ଓ ଡେଲିଭରି ପାଇଁ ପଦବୀ ଖାଲି ଅଛି। ଆକର୍ଷଣୀୟ ଦରମା।", "ବାଲାଜୀ ମାର୍ଟ & ଇଲେକ୍ଟ୍ରୋନିକ୍ସ", "+91 98765 43210", "ସାକ୍ଷାତକାର: ସକାଳ ୧୧ – ସନ୍ଧ୍ୟା ୫"),
                    StudioLanguage.ASSAMESE to LocalizedTemplateCopy("চাকৰিৰ সুযোগ • নিযুক্তি", "অভিজ্ঞ কৰ্মচাৰীৰ প্ৰয়োজন — আজিই যোগাযোগ কৰক!", "চেলছ, বিলিং আৰু ডেলিভাৰী পদত নিযুক্তি চলি আছে। আকৰ্ষণীয় দৰমহা।", "বালাজী মাৰ্ট এণ্ড ইলেক্ট্ৰনিক্স", "+91 98765 43210", "সাক্ষাৎকাৰ: পুৱা ১১ – বিয়লি ৫")
                )
            )
        ),

        // 6. Customer Appreciation / Thank You Poster
        PosterTemplate(
            id = "customer_thank_you",
            category = TemplateCategory.BUSINESS,
            emoji = "🙏",
            defaultThemeId = "emerald_gold",
            defaultBackdrop = PosterBackdropStyle.FESTIVE_BANNER,
            galleryTags = setOf(
                GalleryFilterCategory.BUSINESS,
                GalleryFilterCategory.GREETINGS,
                GalleryFilterCategory.DAILY_WISHES
            ),
            searchKeywords = "thank you gratitude customer trust appreciation anniversary shop",
            copies = build12LangCopies(
                mapOf(
                    StudioLanguage.HINDI to LocalizedTemplateCopy("हृदय से आभार", "आपके विश्वास व स्नेह के लिए कोटि-कोटि धन्यवाद!", "आपका हर ऑर्डर और मुस्कान हमारी सबसे बड़ी पूंजी है। सेवा का अवसर यूं ही देते रहें!", "श्री राम ज्वेलर्स & गिफ़्ट्स", "+91 98765 43210", "आपका विश्वास • हमारी पहचान"),
                    StudioLanguage.ENGLISH to LocalizedTemplateCopy("Heartfelt Thank You", "Thank You For Your Trust & Support!", "Every visit, order, and recommendation helps our local business grow stronger.", "Shree Ram Jewellers & Gifts", "+91 98765 43210", "Trusted Quality Since Day One"),
                    StudioLanguage.MARATHI to LocalizedTemplateCopy("मनःपूर्वक आभार", "तुमच्या विश्वासासाठी आणि प्रेमासाठी धन्यवाद!", "तुमचा प्रत्येक प्रतिसाद आमच्यासाठी अमूल्य आहे. सदैव तुमच्या सेवेत तत्पर!", "श्रीराम ज्वेलर्स अँड गिफ्ट्स", "+91 98765 43210", "तुमचा विश्वास • आमची ओळख"),
                    StudioLanguage.BENGALI to LocalizedTemplateCopy("আন্তরিক ধন্যবাদ", "আপনার বিশ্বাস ও ভালোবাসার জন্য অসংখ্য ধন্যবাদ!", "আপনাদের পাশে থাকাই আমাদের এগিয়ে চলার সবচেয়ে বড় শক্তি।", "শ্রীরাম জুয়েলার্স ও গিফটস", "+91 98765 43210", "আপনার বিশ্বাস • আমাদের পরিচয়"),
                    StudioLanguage.TAMIL to LocalizedTemplateCopy("மனமார்ந்த நன்றி", "உங்கள் நம்பிக்கைக்கும் ஆதரவிற்கும் மிக்க நன்றி!", "உங்கள் ஒவ்வொரு வருகையும் எங்கள் வளர்ச்சிக்குப் பெரும் பலம்.", "ஸ்ரீ ராம் ஜுவல்லர்ஸ்", "+91 98765 43210", "உங்கள் நம்பிக்கை • எங்கள் அடையாளம்"),
                    StudioLanguage.TELUGU to LocalizedTemplateCopy("హృదయపూర్వక ధన్యవాదాలు", "మీ నమ్మకం మరియు ఆదరణకు ధన్యవాదాలు!", "మీ ప్రతి కొనుగోలు మరియు సహకారం మాకు మరింత స్ఫూర్తినిస్తుంది.", "శ్రీ రామ్ జువెలర్స్ & గిఫ్ట్స్", "+91 98765 43210", "మీ నమ్మకమే మా బలం"),
                    StudioLanguage.GUJARATI to LocalizedTemplateCopy("હૃદયપૂર્વક આભાર", "આપના વિશ્વાસ અને પ્રેમ બદલ ખૂબ ખૂબ આભાર!", "આપનો દરેક ઓર્ડર અને સહકાર અમારી સૌથી મોટી તાકાત છે.", "શ્રી રામ જ્વેલર્સ & ગિફ્ટ્સ", "+91 98765 43210", "આપનો વિશ્વાસ • અમારી ઓળખ"),
                    StudioLanguage.KANNADA to LocalizedTemplateCopy("ಹೃದಯಪೂರ್ವಕ ಧನ್ಯವಾದಗಳು", "ನಿಮ್ಮ ನಂಬಿಕೆ ಮತ್ತು ಪ್ರೀತಿಗೆ ತುಂಬು ಧನ್ಯವಾದಗಳು!", "ನಿಮ್ಮ ಪ್ರತಿಯೊಂದು ಭೇಟಿಯೂ ನಮ್ಮ ಬೆಳವಣಿಗೆಗೆ ದೊಡ್ಡ ಶಕ್ತಿಯಾಗಿದೆ.", "ಶ್ರೀ ರಾಮ್ ಜ್ಯುವೆಲರ್ಸ್", "+91 98765 43210", "ನಿಮ್ಮ ನಂಬಿಕೆ • ನಮ್ಮ ಹೆಮ್ಮೆ"),
                    StudioLanguage.MALAYALAM to LocalizedTemplateCopy("ഹൃദയം നിറഞ്ഞ നന്ദി", "നിങ്ങളുടെ വിശ്വാസത്തിനും സ്നേഹത്തിനും ഒരായിരം നന്ദി!", "നിങ്ങളുടെ ഓരോ സന്ദർശനവും ഞങ്ങളുടെ വളർച്ചയ്ക്ക് കരുത്താകുന്നു.", "ശ്രീറാം ജ്വല്ലേഴ്സ്", "+91 98765 43210", "നിങ്ങളുടെ വിശ്വാസം • ഞങ്ങളുടെ ശക്തി"),
                    StudioLanguage.PUNJABI to LocalizedTemplateCopy("ਦਿਲੋਂ ਧੰਨਵਾਦ", "ਤੁਹਾਡੇ ਭਰੋਸੇ ਅਤੇ ਪਿਆਰ ਲਈ ਬਹੁਤ-ਬਹੁਤ ਧੰਨਵਾਦ!", "ਤੁਹਾਡਾ ਹਰ ਆਰਡਰ ਅਤੇ ਸਾਥ ਸਾਡੀ ਸਭ ਤੋਂ ਵੱਡੀ ਤਾਕਤ ਹੈ।", "ਸ਼੍ਰੀ ਰਾਮ ਜਵੈਲਰਜ਼ ਐਂਡ ਗਿਫਟਸ", "+91 98765 43210", "ਤੁਹਾਡਾ ਭਰੋਸਾ • ਸਾਡੀ ਪਛਾਣ"),
                    StudioLanguage.ODIA to LocalizedTemplateCopy("ହୃଦୟରୁ ଧନ୍ୟବାଦ", "ଆପଣଙ୍କ ବିଶ୍ୱାସ ଓ ସ୍ନେହ ପାଇଁ ଅଶେଷ ଧନ୍ୟବାଦ!", "ଆପଣଙ୍କ ପ୍ରତ୍ୟେକ ଅର୍ଡର ଓ ସହଯୋଗ ଆମର ସବୁଠାରୁ ବଡ଼ ପ୍ରେରଣା।", "ଶ୍ରୀରାମ ଜୁଏଲର୍ସ୍ & ଗିଫ୍ଟସ୍", "+91 98765 43210", "ଆପଣଙ୍କ ବିଶ୍ୱାସ • ଆମର ପରିଚୟ"),
                    StudioLanguage.ASSAMESE to LocalizedTemplateCopy("আন্তৰিক ধন্যবাদ", "আপোনাৰ বিশ্বাস আৰু মৰমৰ বাবে অশেষ ধন্যবাদ!", "আপোনাৰ প্ৰতিটো অৰ্ডাৰ আৰু সহায় আমাৰ বাবে অতি মূল্যৱান।", "শ্ৰী ৰাম জুৱেলাৰ্ছ এণ্ড গিফ্টছ", "+91 98765 43210", "আপোনাৰ বিশ্বাস • আমাৰ পৰিচয়")
                )
            )
        )
    )
}
