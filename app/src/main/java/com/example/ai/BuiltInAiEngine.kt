package com.example.ai

import com.example.model.StudioLanguage
import com.example.model.TemplateCategory

enum class AiTone(val id: String, val label: String) {
    FRIENDLY("friendly", "Friendly"),
    FESTIVE("festive", "Festive"),
    PROMOTIONAL("promotional", "Promotional"),
    FORMAL("formal", "Respectful"),
    FUN_SHAYARI("fun_shayari", "Fun & Shayari")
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
            StudioLanguage.SPANISH -> "Saludos de Festivales y Navidad"
            StudioLanguage.ARABIC -> "تهنئة العيد والمناسبات السعيدة"
            StudioLanguage.FRENCH -> "Vœux de Fête & Célébrations"
            StudioLanguage.PORTUGUESE -> "Saudações de Festivais e Ano Novo"
            StudioLanguage.GERMAN -> "Festtags- & Feiertagsgrüße"
            StudioLanguage.ITALIAN -> "Auguri di Feste e Celebrazioni"
            StudioLanguage.RUSSIAN -> "Праздничные поздравления"
            StudioLanguage.TURKISH -> "Bayram ve Kutlama Tebrikleri"
            StudioLanguage.CHINESE -> "节日庆典与新年祝福"
            StudioLanguage.JAPANESE -> "お祝い・季節のご挨拶"
            StudioLanguage.KOREAN -> "명절 및 기념일 축하 인사"
            StudioLanguage.INDONESIAN -> "Ucapan Hari Raya & Festival"
            StudioLanguage.MALAY -> "Ucapan Hari Raya & Perayaan"
            StudioLanguage.THAI -> "คำอวยพรเทศกาลและวันพิเศษ"
            StudioLanguage.VIETNAMESE -> "Lời Chúc Lễ Hội & Năm Mới"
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
            StudioLanguage.SPANISH -> "Gran Oferta Black Friday 50% Descuento"
            StudioLanguage.ARABIC -> "عروض خاصة وخصم 50% لفترة محدودة"
            StudioLanguage.FRENCH -> "Méga Promo -50% Boutique"
            StudioLanguage.PORTUGUESE -> "Mega Oferta Black Friday 50% OFF"
            StudioLanguage.GERMAN -> "Großer Saison-Sale bis 50% Rabatt"
            StudioLanguage.ITALIAN -> "Super Offerta Sconti fino al 50%"
            StudioLanguage.RUSSIAN -> "Мега-распродажа: скидки до 50%"
            StudioLanguage.TURKISH -> "Büyük İndirim Kampanyası %50'ye Varan"
            StudioLanguage.CHINESE -> "限时狂欢大促全场五折起"
            StudioLanguage.JAPANESE -> "期間限定スペシャルセール50%OFF"
            StudioLanguage.KOREAN -> "시즌 특별 할인 최대 50% 세일"
            StudioLanguage.INDONESIAN -> "Promo Spesial Diskon hingga 50%"
            StudioLanguage.MALAY -> "Promosi Hebat Diskaun Sehingga 50%"
            StudioLanguage.THAI -> "โปรโมชั่นพิเศษ ลดสูงสุด 50%"
            StudioLanguage.VIETNAMESE -> "Siêu Khuyến Mãi Giảm Đến 50%"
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
            StudioLanguage.SPANISH -> "Buenos Días y Energía Positiva"
            StudioLanguage.ARABIC -> "صباح الخير والتفاؤل والنجاح"
            StudioLanguage.FRENCH -> "Bonjour & Énergie Positive"
            StudioLanguage.PORTUGUESE -> "Bom Dia e Motivação Diária"
            StudioLanguage.GERMAN -> "Guten Morgen & Neue Motivation"
            StudioLanguage.ITALIAN -> "Buongiorno ed Energia Positiva"
            StudioLanguage.RUSSIAN -> "Доброе утро и успех"
            StudioLanguage.TURKISH -> "Günaydın ve Pozitif Enerji"
            StudioLanguage.CHINESE -> "早安正能量与每日成长"
            StudioLanguage.JAPANESE -> "おはようございます・前向きな一日"
            StudioLanguage.KOREAN -> "좋은 아침과 긍정 에너지"
            StudioLanguage.INDONESIAN -> "Selamat Pagi & Semangat Baru"
            StudioLanguage.MALAY -> "Selamat Pagi & Semangat Positif"
            StudioLanguage.THAI -> "สวัสดีตอนเช้าและพลังบวก"
            StudioLanguage.VIETNAMESE -> "Chào Buổi Sáng & Năng Lượng Tích Cực"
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
            StudioLanguage.SPANISH -> "Gran Inauguración y Evento Especial"
            StudioLanguage.ARABIC -> "دعوة افتتاح مميز واحتفال خاص"
            StudioLanguage.FRENCH -> "Grande Ouverture & Invitation VIP"
            StudioLanguage.PORTUGUESE -> "Grande Inauguração e Evento Especial"
            StudioLanguage.GERMAN -> "Große Neueröffnung & Einladung"
            StudioLanguage.ITALIAN -> "Grande Inaugurazione & Evento VIP"
            StudioLanguage.RUSSIAN -> "Торжественное открытие и приглашение"
            StudioLanguage.TURKISH -> "Büyük Açılış ve Özel Davet"
            StudioLanguage.CHINESE -> "盛大开业与尊贵邀请"
            StudioLanguage.JAPANESE -> "グランドオープン特別ご招待"
            StudioLanguage.KOREAN -> "그랜드 오픈 특별 초대"
            StudioLanguage.INDONESIAN -> "Undangan Grand Opening & Acara Spesial"
            StudioLanguage.MALAY -> "Jemputan Pembukaan Rasmi"
            StudioLanguage.THAI -> "ขอเชิญร่วมงานเปิดตัวสุดพิเศษ"
            StudioLanguage.VIETNAMESE -> "Thư Mời Khai Trương & Sự Kiện Đặc Biệt"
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
            StudioLanguage.SPANISH -> spanishVariants(topic, hasTopic, tone)
            StudioLanguage.ARABIC -> arabicVariants(topic, hasTopic, tone)
            StudioLanguage.FRENCH -> frenchVariants(topic, hasTopic, tone)
            StudioLanguage.PORTUGUESE -> portugueseVariants(topic, hasTopic, tone)
            StudioLanguage.INDONESIAN -> indonesianVariants(topic, hasTopic, tone)
            StudioLanguage.GERMAN -> globalTemplateVariants(topic, hasTopic, tone, "Besonderer Anlass", "Schöne Grüße zu", "Wir wünschen Glück, Erfolg & Freude.", "✨ Jetzt teilen!", "#Feier #UtsavBhasha", "Top-Angebot:", "Exklusive Qualität & starke Rabatte heute!", "📲 Direkt per WhatsApp bestellen.", "#Angebot #Sale", "Guten Tag:", "Ein Lächeln und positive Energie für heute!", "🌼 Schönen Tag noch!", "#Motivation", "Einladung:", "Wir laden Sie herzlich zu diesem Ereignis ein.", "📌 Alle Details unten.", "#Einladung", "Mit Humor:", "Weniger Stress, mehr Lächeln — genieße den Tag!", "😄 Im Status teilen!", "#Lebensfreude")
            StudioLanguage.ITALIAN -> globalTemplateVariants(topic, hasTopic, tone, "Festa Speciale", "Tanti auguri per", "Gioia, serenità e momenti indimenticabili per te.", "✨ Condividi gli auguri!", "#Festa #UtsavBhasha", "Offerta Speciale:", "Qualità top e sconti esclusivi solo per pochi giorni!", "📲 Scrivici su WhatsApp.", "#Offerta #Sconti", "Buongiorno:", "Un sorriso sincero trasforma ogni giornata.", "🌼 Buona giornata!", "#Buongiorno", "Invito Speciale:", "Saremo felici di averti con noi per questo evento.", "📌 Info e orari qui sotto.", "#Invito", "Sorriso:", "Meno stress, più caffè e allegria — vivi al massimo!", "😄 Condividi ora!", "#Allegria")
            StudioLanguage.RUSSIAN -> globalTemplateVariants(topic, hasTopic, tone, "Особый праздник", "Поздравляем с", "Желаем тепла, уюта, здоровья и ярких моментов!", "✨ Поделитесь с близкими!", "#Праздник #UtsavBhasha", "Супер-акция:", "Лучшее качество и выгодные скидки только сегодня!", "📲 Пишите в WhatsApp для заказа.", "#Скидки #Акция", "Доброе утро:", "Улыбка и добрые мысли делают день прекрасным!", "🌼 Отличного дня!", "#Мотивация", "Приглашение:", "Приглашаем вас разделить с нами это событие!", "📌 Дата и место ниже.", "#Приглашение", "Настроение:", "Меньше забот, больше тепла и ярких улыбок каждый день!", "😄 Поделиться в статусе!", "#Позитив")
            StudioLanguage.TURKISH -> globalTemplateVariants(topic, hasTopic, tone, "Özel Kutlama", "Kutlu olsun:", "Sağlık, huzur, mutluluk ve bereket hep sizinle olsun.", "✨ Sevdiklerinle paylaş!", "#Kutlama #UtsavBhasha", "Fırsat Kampanyası:", "Üstün kalite ve kaçırılmayacak özel indirimler şimdi mağazamızda!", "📲 Hemen WhatsApp'tan ulaşın.", "#İndirim #Kampanya", "Günaydın:", "Güzel sözler ve pozitif enerji gününü aydınlatsın.", "🌼 İyi günler dileriz!", "#Motivasyon", "Özel Davet:", "Bu anlamlı günde sizleri de aramızda görmekten mutluluk duyarız.", "📌 Detaylar aşağıdadır.", "#Davetiye", "Tebessüm:", "Stresi bırak, gülümse ve anın tadını çıkar!", "😄 Durumunda paylaş!", "#Mutluluk")
            StudioLanguage.CHINESE -> globalTemplateVariants(topic, hasTopic, tone, "盛大佳节", "诚挚祝福：", "祝您阖家欢乐、万事如意、事业兴旺！", "✨ 分享美好祝福！", "#节日快乐 #UtsavBhasha", "超值特惠：", "精选品质好物，限时超值折扣，欢迎立即抢购！", "📲 添加 WhatsApp 立即咨询下单。", "#促销 #特惠", "每日早安：", "保持微笑与热爱，每天都是闪耀的新开始！", "🌼 祝您今天愉快！", "#早安 #正能量", "诚挚邀请：", "诚邀您与家人朋友莅临本次盛会，共度美好时光。", "📌 时间地点详见下方。", "#邀请函", "轻松一刻：", "放下烦恼，一杯热茶配好心情，快乐每一天！", "😄 分享到朋友圈！", "#好心情")
            StudioLanguage.JAPANESE -> globalTemplateVariants(topic, hasTopic, tone, "特別なお祝い", "心からお祝い申し上げます：", "笑顔と幸せあふれる素敵な一日になりますように。", "✨ 大切な方へシェアしよう！", "#お祝い #UtsavBhasha", "期間限定セール：", "高品質な人気商品をお得な特別価格でご提供中！", "📲 WhatsApp でお気軽にお問い合わせください。", "#セール #お得情報", "おはようございます：", "優しい言葉と笑顔が毎日をもっと輝かせます。", "🌼 素敵な一日を！", "#ポジティブ", "特別ご招待：", "ぜひ皆様お誘い合わせの上、お気軽にお越しください。", "📌 日時・場所は下記をご確認ください。", "#ご招待", "今日のひとこと：", "深呼吸して笑顔でスタート！楽しい毎日を過ごしましょう。", "😄 ステータスでシェア！", "#笑顔")
            StudioLanguage.KOREAN -> globalTemplateVariants(topic, hasTopic, tone, "특별한 기념일", "진심으로 축하합니다:", "행복과 평안, 기쁜 순간이 가득하길 바랍니다.", "✨ 소중한 분들과 나누세요!", "#축하 #UtsavBhasha", "특별 할인 이벤트:", "프리미엄 품질과 놓칠 수 없는 특가 혜택을 지금 만나보세요!", "📲 WhatsApp으로 간편하게 문의하세요.", "#할인 #프로모션", "좋은 아침:", "따뜻한 미소와 긍정적인 에너지로 멋진 하루를 시작하세요.", "🌼 행복한 하루 되세요!", "#응원", "특별 초대장:", "소중한 자리에 귀하를 정중히 초대합니다.", "📌 자세한 일정은 아래를 확인하세요.", "#초대장", "오늘의 한마디:", "잠시 쉬어가며 웃어보세요 — 오늘도 최고로 빛나는 하루!", "😄 상태 메시지에 공유!", "#행복")
            StudioLanguage.MALAY -> globalTemplateVariants(topic, hasTopic, tone, "Sambutan Istimewa", "Selamat Menyambut", "Semoga kegembiraan, kedamaian dan kejayaan sentiasa bersama anda.", "✨ Kongsikan ucapan ini!", "#Perayaan #UtsavBhasha", "Promosi Hebat:", "Kualiti terbaik dan tawaran harga istimewa untuk masa terhad!", "📲 Hubungi WhatsApp kami untuk tempahan.", "#Promosi #Diskaun", "Selamat Pagi:", "Fikiran tenang dan senyuman ikhlas menceriakan hari anda.", "🌼 Semoga hari anda indah!", "#Motivasi", "Jemputan Rasmi:", "Kami dengan berbesar hati menjemput anda ke majlis istimewa ini.", "📌 Maklumat lanjut di bawah.", "#Jemputan", "Santai & Ceria:", "Kurangkan stres, nikmati kopi dan terus tersenyum sepanjang hari!", "😄 Kongsi di WhatsApp!", "#Ceria")
            StudioLanguage.THAI -> globalTemplateVariants(topic, hasTopic, tone, "เทศกาลพิเศษ", "สุขสันต์วันสำคัญ:", "ขอให้คุณและครอบครัวมีความสุข สุขภาพแข็งแรง และสมปรารถนา", "✨ แชร์คำอวยพรดีๆ นี้เลย!", "#คำอวยพร #UtsavBhasha", "โปรโมชั่นสุดคุ้ม:", "สินค้าคุณภาพเยี่ยม พร้อมส่วนลดพิเศษเฉพาะช่วงนี้เท่านั้น!", "📲 ทัก WhatsApp สั่งซื้อได้เลย", "#โปรโมชั่น #ลดราคา", "สวัสดีตอนเช้า:", "เริ่มต้นวันใหม่ด้วยรอยยิ้มและความคิดดีๆ", "🌼 ขอให้เป็นวันที่ยอดเยี่ยม!", "#กำลังใจ", "บัตรเชิญพิเศษ:", "ขอเรียนเชิญคุณมาร่วมเป็นเกียรติในงานสำคัญของเรา", "📌 ดูรายละเอียดด้านล่าง", "#บัตรเชิญ", "อารมณ์ดีทุกวัน:", "ยิ้มรับวันใหม่ เติมพลังความสุขให้เต็มที่ในทุกวัน!", "😄 แชร์ลงสตอรี่ได้เลย!", "#ความสุข")
            StudioLanguage.VIETNAMESE -> globalTemplateVariants(topic, hasTopic, tone, "Lễ Hội Đặc Biệt", "Chúc Mừng", "Chúc bạn và gia đình luôn dồi dào sức khỏe, bình an và thành công.", "✨ Chia sẻ lời chúc ý nghĩa này!", "#ChúcMừng #UtsavBhasha", "Siêu Ưu Đãi:", "Chất lượng hàng đầu cùng mức giá giảm sốc trong thời gian có hạn!", "📲 Nhắn WhatsApp để đặt hàng ngay.", "#KhuyếnMãi #GiảmGiá", "Chào Buổi Sáng:", "Nụ cười rạng rỡ và suy nghĩ tích cực sẽ làm ngày mới tuyệt vời hơn.", "🌼 Chúc bạn một ngày tốt lành!", "#ĐộngLực", "Thư Mời Trân Trọng:", "Trân trọng kính mời bạn cùng gia đình đến tham dự sự kiện đặc biệt này.", "📌 Chi tiết thời gian ở bên dưới.", "#ThưMời", "Vui Vẻ Mỗi Ngày:", "Thư giãn, thưởng thức cà phê và luôn mỉm cười thật tươi nhé!", "😄 Chia sẻ ngay lên trạng thái!", "#TíchCực")
        }
    }

    private fun globalTemplateVariants(
        topic: String,
        hasTopic: Boolean,
        tone: AiTone,
        defaultTopic: String,
        festivePrefix: String,
        festiveSub: String,
        festiveCta: String,
        festiveTag: String,
        promoPrefix: String,
        promoSub: String,
        promoCta: String,
        promoTag: String,
        friendlyPrefix: String,
        friendlySub: String,
        friendlyCta: String,
        friendlyTag: String,
        formalPrefix: String,
        formalSub: String,
        formalCta: String,
        formalTag: String,
        funPrefix: String,
        funSub: String,
        funCta: String,
        funTag: String
    ): List<CopyVariant> {
        val t = if (hasTopic) topic else defaultTopic
        return when (tone) {
            AiTone.FESTIVE -> listOf(
                CopyVariant("🎉 $festivePrefix $t!", festiveSub, festiveCta, festiveTag),
                CopyVariant("✨ $t — $festivePrefix", "$t • $festiveSub", festiveCta, festiveTag),
                CopyVariant("🌟 $t ✨", "$festiveSub $festiveCta", festiveCta, festiveTag)
            )
            AiTone.PROMOTIONAL -> listOf(
                CopyVariant("🔥 $promoPrefix $t", promoSub, promoCta, promoTag),
                CopyVariant("🏷️ $t — $promoPrefix", "$t • $promoSub", promoCta, promoTag),
                CopyVariant("⭐ $t!", "$promoSub $promoCta", promoCta, promoTag)
            )
            AiTone.FRIENDLY -> listOf(
                CopyVariant("☀️ $friendlyPrefix $t", friendlySub, friendlyCta, friendlyTag),
                CopyVariant("💛 $t — $friendlyPrefix", "$t • $friendlySub", friendlyCta, friendlyTag),
                CopyVariant("🌿 $t ✨", "$friendlySub $friendlyCta", friendlyCta, friendlyTag)
            )
            AiTone.FORMAL -> listOf(
                CopyVariant("💌 $formalPrefix $t", formalSub, formalCta, formalTag),
                CopyVariant("📜 $t — $formalPrefix", "$t • $formalSub", formalCta, formalTag),
                CopyVariant("🏛️ $t", "$formalSub $formalCta", formalCta, formalTag)
            )
            AiTone.FUN_SHAYARI -> listOf(
                CopyVariant("✍️ $funPrefix $t", funSub, funCta, funTag),
                CopyVariant("☕ $t — $funPrefix", "$t • $funSub", funCta, funTag),
                CopyVariant("🎭 $t!", "$funSub $funCta", funCta, funTag)
            )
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

            AiTone.FUN_SHAYARI -> listOf(
                CopyVariant(
                    headline = "✍️ वाह-वाह! $t पर दो प्यारी लाइनें",
                    subline = "मुस्कान की खुशबू रहे, अपनों का साथ रहे — $t के रंग में हर दिन खास रहे!",
                    captionBody = "😄 चाय की चुस्की और यह प्यारी शायरी अपनों को जरूर भेजें!",
                    hashtags = "#शायरी #मस्ती #हिन्दीशायरी"
                ),
                CopyVariant(
                    headline = "🎭 दिल की बात शायरी में: $t",
                    subline = "न ग़म की परछाई हो, न हो किसी बात की देरी — खुशियों से महके सदा आपकी दुनिया मेरी!",
                    captionBody = "✨ अच्छा लगे तो दिल खोलकर शेयर करें!",
                    hashtags = "#दिलकीबात #शायरी #खुशियां"
                ),
                CopyVariant(
                    headline = "☕ चाय के संग $t का मज़ेदार अंदाज़",
                    subline = "ज़िंदगी की किताब का हर पन्ना लाजवाब हो, चेहरे पर हँसी और दिल में हर ख़्वाब आबाद हो!",
                    captionBody = "💛 आज थोड़ा मुस्कुराइए और सबको हँसाइए!",
                    hashtags = "#मुस्कान #चायशायरी #उत्सवभाषा"
                ),
                CopyVariant(
                    headline = "🌟 अंदाज़-ए-बयां: $t स्पेशल",
                    subline = "सितारे भी चमक उठें आपकी मुस्कान देखकर, हर मोड़ पर मिले खुशी अपनों के सम्मान देखकर!",
                    captionBody = "🎉 दोस्तों के ग्रुप में अभी भेजें!",
                    hashtags = "#जश्न #दोस्ती #अंदाज़"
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

            AiTone.FUN_SHAYARI -> listOf(
                CopyVariant(
                    headline = "✍️ Rhyme Time: $t Vibes!",
                    subline = "Less worry, more chai, and big smiles on high — wishing you joy that touches the sky!",
                    captionBody = "😄 Send this cheerful rhyme to brighten someone's feed!",
                    hashtags = "#FunVibes #DesiRhyme #SmileMore"
                ),
                CopyVariant(
                    headline = "🎭 Poetic Spark for $t",
                    subline = "Moments fade, memories stay — sprinkle some laughter and own the day!",
                    captionBody = "✨ Share a smile with your favorite people!",
                    hashtags = "#ShayariVibes #GoodMood #Celebrate"
                ),
                CopyVariant(
                    headline = "☕ Chai & Cheer: $t Edition",
                    subline = "A cup full of hope, a heart full of song — with friends like you, nothing goes wrong!",
                    captionBody = "💛 Tag your squad and keep the good energy rolling!",
                    hashtags = "#ChaiTime #FunNotes #UtsavBhasha"
                ),
                CopyVariant(
                    headline = "🌟 Witty Twist on $t!",
                    subline = "Good vibes don't wait for a reason—shine loud, laugh proud, every single season!",
                    captionBody = "🎉 Drop this on WhatsApp Status right now!",
                    hashtags = "#StatusGoals #JoyfulLines"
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
            AiTone.FUN_SHAYARI -> listOf(
                CopyVariant("✍️ मस्त चारोळी: $t स्पेशल!", "हसऱ्या चेहऱ्याने जगावं, मनमोकळं हसावं — $t च्या आनंदात हरवून जावं!", "😄 आवडली तर मित्रांना नक्की पाठवा!", "#चारोळी #मराठीशायरी #मजा"),
                CopyVariant("🎭 गोड शब्दांत $t चा बहर", "साखरपेरणी शब्दांची, साथ गोड माणसांची — हीच खरी श्रीमंती आपल्या आयुष्याची!", "💛 सस्नेह आणि हसऱ्या शुभेच्छा!", "#गोडशब्द #मराठीचारोळी"),
                CopyVariant("☕ चहाचा घोट आणि $t चा तोरा", "ताण बाजूला ठेवा आणि मस्त हसा, आनंदाच्या गाडीला कधीच नाही बसा!", "✨ आजचा दिवस धमाल जावो!", "#चहाप्रेम #मराठीमस्ती #उत्सवभाषा"),
                CopyVariant("🌟 झक्कास अंदाज: $t!", "रंग नवे, छंद नवे, हास्य फुलू दे ओठी — आनंदाची भरती येऊ दे तुमच्या जीवनाच्या काठी!", "🎉 ग्रुपवर शेअर करा!", "#झक्कास #आनंद")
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
            AiTone.FUN_SHAYARI -> listOf(
                CopyVariant("✍️ মিষ্টি ছড়ায় $t-এর আমেজ!", "চায়ের কাপে ধোঁয়া আর মন ভরা হাসি — $t-এর আনন্দে মেতে উঠুক সবার বাঁশি!", "😄 বন্ধুদের সাথে শেয়ার করতে ভুলবেন না!", "#ছড়া #বাংলাশায়রি #আড্ডা"),
                CopyVariant("🎭 মনের ছন্দ: $t স্পেশাল", "দুঃখ থাকুক দূরে, খুশি থাকুক কাছে — ভালোবাসা আর হাসিতেই জীবন বেঁচে আছে!", "💛 মন ভালো করা শুভেচ্ছা!", "#ভালোবাসা #বাংলাকবিতা"),
                CopyVariant("☕ আড্ডা ও খুনসুটি: $t", "কাজের ফাঁকে একটু হাসি, একটু মধুর গান — আপনাকেই ঘিরে থাকুক আনন্দের তুফান!", "✨ দিনটা কাটুক দারুণ আনন্দে!", "#আড্ডা #উৎসবভাষা"),
                CopyVariant("🌟 দারুণ মেজাজ: $t!", "সুরের তালে, ছন্দের জালে মনটা হোক ফুরফুরে — সব চিন্তা উড়ে যাক বহুদূরে!", "🎉 স্ট্যাটাসে দিন এখনি!", "#ফুরফুরেমন #বাংলা")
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
            AiTone.FUN_SHAYARI -> listOf(
                CopyVariant("✍️ கவிதைத் துளி: $t சிறப்பு!", "சிரிப்பு என்றொரு மந்திரம் போதும் — $t நாளில் கவலைகள் யாவும் பறந்தே போகும்!", "😄 நண்பர்களுடன் பகிர்ந்து மகிழுங்கள்!", "#தமிழ்கவிதை #மகிழ்ச்சி #நகைச்சுவை"),
                CopyVariant("🎭 மனம் கவரும் $t வரிகள்", "தேநீர் சுவையும் இனிய நண்பர்கள் துணையும் இருந்தால் ஒவ்வொரு நாளும் திருவிழாவே!", "💛 இனிய புன்னகையுடன்!", "#தேநீர் #தமிழ்ஷாயரி"),
                CopyVariant("☕ ஜாலி மூட்: $t!", "கவலையை மறந்து கைகோர்த்து சிரிப்போம் — அன்பான இதயங்களால் உலகை வெல்வோம்!", "✨ இன்று உற்சாகமான நாள்!", "#உற்சாகம் #உத்சவ்பாஷா"),
                CopyVariant("🌟 அழகிய கவி: $t வாழ்த்து", "நிலவைப் போல அமைதியும் சூரியன் போல ஒளியும் உங்கள் புன்னகையில் என்றும் மின்னட்டும்!", "🎉 ஸ்டேட்டஸில் சேருங்கள்!", "#கவிதை #தமிழ்")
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
            AiTone.FUN_SHAYARI -> listOf(
                CopyVariant("✍️ చిరు కవిత: $t స్పెషల్!", "నవ్వులతో నిండిన ప్రతి క్షణం మధురం — $t వేళలో ఆనందం అవధులు దాటనివ్వండి!", "😄 స్నేహితులతో తప్పక షేర్ చేయండి!", "#తెలుగుకవిత #సరదా #ఆనందం"),
                CopyVariant("🎭 మదిలో మాట: $t శైలి", "చిక్కని చాయ్‌లా స్నేహం, వెన్నెలలా ప్రశాంతత — మీ జీవితం ఎప్పుడూ రంగులమయం కావాలి!", "💛 నవ్వుతూ ఉండండి!", "#చాయ్ #తెలుగుషాయరీ"),
                CopyVariant("☕ సరదా సందేశం: $t!", "చింతలన్నీ పక్కన పెట్టి చిరునవ్వు చిందించండి — ప్రతి ఉదయం ఒక కొత్త వేడుకే!", "✨ మీ రోజు జోష్‌గా సాగాలి!", "#సరదా #ఉత్సవభాషా"),
                CopyVariant("🌟 మధుర పద్యం: $t!", "తారల్లా మెరిసే కలలు, పూలలా విరిసే ఆశలు — మీ ఇంట ఎప్పుడూ కొలువై ఉండాలి!", "🎉 వాట్సాప్ స్టేటస్‌లో పెట్టండి!", "#కవిత #తెలుగు")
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
            AiTone.FUN_SHAYARI -> listOf(
                CopyVariant("✍️ મજેદાર શાયરી: $t સ્પેશિયલ!", "ચહેરા પર સ્મિત અને દિલમાં ઉમંગ રાખો — $t ના આ અવસરે ખુશીઓના રંગ રાખો!", "😄 મિત્રો સાથે શેર કરવાનું ભૂલશો નહીં!", "#ગુજરાતીશાયરી #મજા #સ્મિત"),
                CopyVariant("🎭 દિલની વાતો શાયરીમાં: $t", "ચા ની ચુસ્કી અને અપનોનો સાથ હોય તો દરેક દિવસ દિવાળી જેવો ખાસ હોય!", "💛 હંમેશા હસતા રહો!", "#ચાપ્રેમ #ગુજરાતીકવિતા"),
                CopyVariant("☕ મોજ-મસ્તી અને $t!", "ચિંતાને કરો ટાટા અને ખુશીને કરો વેલકમ — જિંદગીની દરેક ક્ષણને બનાવો શાનદાર!", "✨ મોજમાં રહો!", "#મોજ #ઉત્સવભાષા"),
                CopyVariant("🌟 અંદાજ-એ-ગુજરાતી: $t", "સપનાઓને પાંખો મળે ને હાસ્યની હેલી વરસે — તમારો દરેક દિવસ ઉત્સવ બની રહે!", "🎉 સ્ટેટસ પર મૂકો!", "#શાયરી #ગુજરાતી")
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
            AiTone.FUN_SHAYARI -> listOf(
                CopyVariant("✍️ ಪುಟ್ಟ ಕವಿತೆ: $t ವಿಶೇಷ!", "ನಗುವಿನ ಹೂವು ಅರಳಿರಲಿ, ಸ್ನೇಹದ ಸವಿ ತುಂಬಿರಲಿ — $t ಸಂಭ್ರಮ ಸದಾ ಹಸಿರಾಗಿರಲಿ!", "😄 ಗೆಳೆಯರೊಂದಿಗೆ ಹಂಚಿಕೊಳ್ಳಿ!", "#ಕನ್ನಡಕವಿತೆ #ನಗು #ಶಾಯರಿ"),
                CopyVariant("🎭 ಮನದ ಮಾತು: $t ಶೈಲಿ", "ಒಂದು ಕಪ್ ಕಾಫಿ, ಆತ್ಮೀಯರ ನಗು — ಇದಕ್ಕಿಂತ ದೊಡ್ಡ ಹಬ್ಬ ಇನ್ನೇನು ಬೇಕು!", "💛 ಖುಷಿಯಾಗಿರಿ!", "#ಕಾಫಿ #ಕನ್ನಡ"),
                CopyVariant("☕ ಮಸ್ತ್ ಮೂಡ್: $t!", "ಚಿಂತೆ ಬಿಡಿ, ನಗು ಹಂಚಿ — ಬದುಕಿನ ಪ್ರತಿ ಕ್ಷಣವನ್ನು ಹಬ್ಬದಂತೆ ಆಚರಿಸಿ!", "✨ ಜಾಲಿ ದಿನವಾಗಲಿ!", "#ಜಾಲಿ #ಉತ್ಸವಭಾಷಾ"),
                CopyVariant("🌟 ಸುಂದರ ಸಾಲುಗಳು: $t", "ಬೆಳದಿಂಗಳ ತಂಪು ಮತ್ತು ಸೂರ್ಯನ ತೇಜಸ್ಸು ನಿಮ್ಮ ಜೀವನದಲ್ಲಿ ಸದಾ ಬೆಳಗಲಿ!", "🎉 ಸ್ಟೇಟಸ್‌ಗೆ ಹಾಕಿ!", "#ಕವಿತೆ #ಕನ್ನಡ")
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
            AiTone.FUN_SHAYARI -> listOf(
                CopyVariant("✍️ കൊച്ചു കവിത: $t സ്പെഷ്യൽ!", "ചിരിയുടെ പൂക്കൾ വിരിയട്ടെ, സ്നേഹത്തിന്റെ തിരി തെളിയട്ടെ — $t ആഘോഷം കളറാകട്ടെ!", "😄 കൂട്ടുകാർക്ക് ഷെയർ ചെയ്യൂ!", "#മലയാളംകവിത #ചിരി #ഷായരി"),
                CopyVariant("🎭 മനസ്സിലെ വരികൾ: $t", "ചൂടുള്ള ചായയും നല്ല സുഹൃത്തുക്കളുമുണ്ടെങ്കിൽ എല്ലാ ദിവസവും ഉത്സവമാണ്!", "💛 എന്നും പുഞ്ചിരിക്കൂ!", "#ചായ #സൗഹൃദം"),
                CopyVariant("☕ ഫൺ മൂഡ്: $t!", "ടെൻഷൻ മാറ്റിവെച്ച് ഹൃദയം തുറന്ന് ചിരിക്കൂ — സന്തോഷം തന്നെയാണ് വലിയ സമ്പത്ത്!", "✨ അടിപൊളി ദിനം നേരുന്നു!", "#സന്തോഷം #ഉത്സവഭാഷ"),
                CopyVariant("🌟 പ്രിയ വരികൾ: $t", "നിലാവിന്റെ കുളിരും പ്രഭാതത്തിന്റെ ഉണർവും നിങ്ങളുടെ ജീവിതത്തിൽ എന്നും നിറയട്ടെ!", "🎉 സ്റ്റാറ്റസ് ഇടൂ!", "#കവിത #മലയാളം")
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
            AiTone.FUN_SHAYARI -> listOf(
                CopyVariant("✍️ ਮਜ਼ੇਦਾਰ ਸ਼ਾਇਰੀ: $t ਸਪੈਸ਼ਲ!", "ਚਿਹਰੇ 'ਤੇ ਮੁਸਕਾਨ ਤੇ ਦਿਲ ਵਿੱਚ ਮੌਜ ਰਹੇ — $t ਦੀਆਂ ਖੁਸ਼ੀਆਂ ਦੀ ਸਦਾ ਫ਼ੌਜ ਰਹੇ!", "😄 ਦੋਸਤਾਂ ਨਾਲ ਸ਼ੇਅਰ ਜ਼ਰੂਰ ਕਰੋ!", "#ਪੰਜਾਬੀਸ਼ਾਇਰੀ #ਮੌਜ #ਹੱਸਦੇਰਹੋ"),
                CopyVariant("🎭 ਦਿਲ ਦੀ ਗੱਲ: $t ਅੰਦਾਜ਼", "ਗਰਮ ਚਾਹ ਦਾ ਕੱਪ ਤੇ ਯਾਰਾਂ ਦੀ ਯਾਰੀ — ਫੇਰ ਹਰ ਦਿਨ ਲੱਗਦਾ ਤਿਉਹਾਰ ਤੋਂ ਵੀ ਪਿਆਰੀ!", "💛 ਚੜ੍ਹਦੀ ਕਲਾ ਵਿੱਚ ਰਹੋ!", "#ਚਾਹ #ਯਾਰੀ"),
                CopyVariant("☕ ਰੌਣਕ ਤੇ ਮਸਤੀ: $t!", "ਫ਼ਿਕਰਾਂ ਨੂੰ ਛੱਡੋ ਪਰ੍ਹੇ, ਖੁੱਲ੍ਹ ਕੇ ਹੱਸੋ ਜੀ — ਖੁਸ਼ੀਆਂ ਦੇ ਰੰਗ ਆਪਣੇ ਦਿਲ ਵਿੱਚ ਵੱਸੋ ਜੀ!", "✨ ਦਿਨ ਸ਼ਾਨਦਾਰ ਬੀਤੇ!", "#ਰੌਣਕ #ਉਤਸਵਭਾਸ਼ਾ"),
                CopyVariant("🌟 ਸੋਹਣੇ ਬੋਲ: $t!", "ਸਿਤਾਰਿਆਂ ਵਾਂਗ ਚਮਕਦੀ ਰਹੇ ਕਿਸਮਤ ਤੁਹਾਡੀ, ਮੁਬਾਰਕ ਹੋਵੇ ਇਹ ਖੁਸ਼ੀਆਂ ਦੀ ਵਾਰੀ!", "🎉 ਸਟੇਟਸ 'ਤੇ ਲਗਾਓ!", "#ਸ਼ਾਇਰੀ #ਪੰਜਾਬੀ")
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
            AiTone.FUN_SHAYARI -> listOf(
                CopyVariant("✍️ ମଜାଦାର କବିତା: $t ସ୍ପେଶାଲ୍!", "ଓଠରେ ହସ ଓ ମନରେ ଆନନ୍ଦ ରହୁ — $t-ର ପ୍ରତିଟି ମୁହୂର୍ତ୍ତ ସବୁଠୁ ସୁନ୍ଦର ହେଉ!", "😄 ସାଙ୍ଗମାନଙ୍କ ସହ ଶେୟାର୍ କରନ୍ତୁ!", "#ଓଡ଼ିଆକବିତା #ହସ #ଶାୟରୀ"),
                CopyVariant("🎭 ମନର କଥା: $t ଅନ୍ଦାଜ୍", "କପେ ଗରମ ଚା’ ଆଉ ପ୍ରିୟଜନଙ୍କ ସାଥ୍ — ଜୀବନକୁ କରିଦିଏ ପ୍ରତିଦିନ ଖାସ୍!", "💛 ସଦା ହସୁଥାନ୍ତୁ!", "#ଚା #ଓଡ଼ିଆ"),
                CopyVariant("☕ ଖୁସିର ମାହୋଲ: $t!", "ଚିନ୍ତା ଛାଡ଼ି ହସିଦିଅନ୍ତୁ ମନ ଖୋଲି — ଆନନ୍ଦରେ କଟିଯାଉ ଜୀବନର ପ୍ରତିଟି ପାଳି!", "✨ ଶୁଭ ଓ ମଜାଦାର ଦିନ!", "#ଆନନ୍ଦ #ଉତ୍ସବଭାଷା"),
                CopyVariant("🌟 ସୁନ୍ଦର ପଂକ୍ତି: $t!", "ଜହ୍ନ ପରି ଶୀତଳତା ଓ ସୂର୍ଯ୍ୟ ପରି ତେଜ ଆପଣଙ୍କ ହସରେ ସଦା ଝଲସୁଥାଉ!", "🎉 ଷ୍ଟାଟସ୍‌ରେ ରଖନ୍ତୁ!", "#କବିତା #ଓଡ଼ିଆ")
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
            AiTone.FUN_SHAYARI -> listOf(
                CopyVariant("✍️ মিঠা কবিতা: $t স্পেচিয়েল!", "মুখত হাঁহি আৰু মনত আনন্দ থাকক — $t-ৰ এই ক্ষণ সদায় মনত থাকক!", "😄 বন্ধুসকলৰ সৈতে শ্বেয়াৰ কৰক!", "#অসমীয়াকবিতা #হাঁহি #শায়ৰী"),
                CopyVariant("🎭 মনৰ কথা: $t ছন্দত", "একাপ গৰম চাহ আৰু আপোনজনৰ মৰম — ইয়াতেই লুকাই আছে জীৱনৰ সকলো ধৰ্ম!", "💛 সদায় হাঁহি থাকক!", "#চাহ #অসমীয়া"),
                CopyVariant("☕ আনন্দৰ সুৰ: $t!", "চিন্তা পাহৰি মন খুলি হাঁহক — সুখৰ পোহৰেৰে জীৱনটো সজাই ৰাখক!", "✨ দিনটো ফূৰ্তিৰে কটাওক!", "#ফূৰ্তি #উৎসৱভাষা"),
                CopyVariant("🌟 সুন্দৰ পংক্তি: $t!", "জোনাকৰ কোমলতা আৰু প্ৰভাতৰ পোহৰ আপোনাৰ জীৱনত সদায় বিয়পি থাকক!", "🎉 ষ্টেটাছত দিয়ক!", "#কবিতা #অসমীয়া")
            )
        }
    }

    private fun spanishVariants(topic: String, hasTopic: Boolean, tone: AiTone): List<CopyVariant> {
        val t = if (hasTopic) topic else "Celebración Especial"
        return when (tone) {
            AiTone.FESTIVE -> listOf(
                CopyVariant("🎉 ¡Felices Fiestas: $t!", "Que la luz, la alegría y los mejores momentos llenen tu hogar de armonía.", "✨ ¡Comparte estos buenos deseos!", "#Celebración #Fiestas #UtsavBhasha"),
                CopyVariant("✨ Bendiciones de $t", "Celebrando tradiciones, familia y un futuro lleno de esperanza.", "💛 ¡Abrazos para todos!", "#Familia #Alegría"),
                CopyVariant("🌟 Brilla en este $t", "Te deseamos salud, paz y infinitos motivos para sonreír hoy.", "🙏 ¡Felicidades!", "#BuenosDeseos #Fiesta")
            )
            AiTone.PROMOTIONAL -> listOf(
                CopyVariant("🔥 ¡$t — Oferta Relámpago!", "Calidad premium, nueva colección y precios increíbles por tiempo limitado. ¡Visítanos hoy!", "📲 Escríbenos por WhatsApp para reservar.", "#Oferta #Descuento #Compras"),
                CopyVariant("🏷️ No te pierdas: $t", "Ahorra en grande con nuestras promociones exclusivas para ti y tu familia.", "🛍️ ¡Stock limitado!", "#MegaPromo #TiendaLocal"),
                CopyVariant("⭐ Especial Clientes: $t", "Servicio confiable y los mejores precios de la temporada te esperan hoy.", "📍 Mira nuestros datos abajo.", "#Calidad #OfertaEspecial")
            )
            AiTone.FRIENDLY -> listOf(
                CopyVariant("☀️ $t — Nota Positiva", "Una mente tranquila y palabras amables transforman cualquier día en un gran recuerdo.", "🌼 ¡Feliz día!", "#BuenosDías #Positividad"),
                CopyVariant("💛 Con Cariño: $t", "Que hoy te traiga alegrías sencillas y grandes avances en tus metas.", "😊 ¡Sigue brillando!", "#Motivación #Gratitud"),
                CopyVariant("🌿 Nuevo Comienzo: $t", "Cada pequeño paso con esfuerzo te acerca a tus sueños.", "✨ ¡Mucho éxito!", "#Inspiración #UtsavBhasha")
            )
            AiTone.FORMAL -> listOf(
                CopyVariant("💌 Cordial Invitación: $t", "Tenemos el honor de invitarle junto a su familia a esta ocasión tan especial.", "📌 Detalles de hora y lugar abajo.", "#Invitación #Evento"),
                CopyVariant("📜 Aviso Importante: $t", "Se ruega a todos los invitados confirmar su amable asistencia con puntualidad.", "🤝 Agradecemos su presencia.", "#Comunicado #Comunidad"),
                CopyVariant("🏛️ Evento Oficial: $t", "Su participación hará de este encuentro un momento verdaderamente inolvidable.", "🙏 Le esperamos.", "#EventoEspecial #SaveTheDate")
            )
            AiTone.FUN_SHAYARI -> listOf(
                CopyVariant("✍️ Rima Alegre: $t", "Menos estrés, más café y mil sonrisas hoy — ¡a disfrutar el día con toda la ilusión!", "😄 ¡Compártelo en tu estado!", "#Frases #BuenHumor #Sonríe"),
                CopyVariant("🎭 Toque Poético: $t", "Los instantes pasan, los recuerdos quedan: ponle alegría y conquista el día.", "✨ ¡Mándalo a tus amigos!", "#Poesía #BuenaVibra"),
                CopyVariant("☕ Café y Alegría: $t", "Con un buen café y amigos de verdad, cualquier día sabe a fiesta.", "💛 ¡Que siga la buena energía!", "#Café #UtsavBhasha")
            )
        }
    }

    private fun arabicVariants(topic: String, hasTopic: Boolean, tone: AiTone): List<CopyVariant> {
        val t = if (hasTopic) topic else "مناسبة سعيدة"
        return when (tone) {
            AiTone.FESTIVE -> listOf(
                CopyVariant("🌙 $t — كل عام وأنتم بخير!", "أدام الله عليكم الأفراح والبركات وملأ بيوتكم بالسعادة والسكينة.", "✨ شاركوا التهنئة مع أحبائكم!", "#تهنئة #أفراح #مناسبات"),
                CopyVariant("✨ أطيب الأمنيات في $t", "نسأل الله أن يرزقكم الصحة والسلام والتوفيق في كل خطوة.", "💛 عيدكم ومناسبتكم مباركة!", "#بركة #عائلة"),
                CopyVariant("🎊 فرحة $t تجمعنا", "أجمل اللحظات مع الأهل والأصدقاء — كل عام والجميع بخير وسرور.", "🙏 أطيب التحيات!", "#سعادة #سلام")
            )
            AiTone.PROMOTIONAL -> listOf(
                CopyVariant("🔥 $t — عرض لا يُفوّت!", "أفضل جودة وتشكيلة حديثة بأسعار منافسة لفترة محدودة. تفضلوا بزيارتنا اليوم!", "📲 تواصل معنا عبر واتساب للحجز الفوري.", "#عروض #خصومات #تسوق"),
                CopyVariant("🏷️ تخفيضات الموسم: $t", "استفد من أقوى الخصومات والعروض الحصرية لك ولعائلتك الآن.", "🛍️ الكمية محدودة!", "#عرض_خاص #متجر"),
                CopyVariant("⭐ هدية لعملائنا: $t", "خدمة موثوقة وأسعار تناسب الجميع — اطلب الآن قبل نفاد العرض.", "📍 التفاصيل بالأسفل.", "#جودة #توفير")
            )
            AiTone.FRIENDLY -> listOf(
                CopyVariant("☀️ $t — كلمة جميلة", "ابتسامة صادقة وكلمة طيبة كفيلة بأن تجعل يومك مليئاً بالخير والأمل.", "🌼 يومكم سعيد ومبارك!", "#صباح_الخير #تفاؤل"),
                CopyVariant("💛 رسالة محبة: $t", "مع الصبر والتفاؤل والعمل الصالح تتحقق أجمل الأمنيات بإذن الله.", "😊 دمتم بخير وسعادة!", "#إيجابية #أمل"),
                CopyVariant("🌿 بداية متجددة: $t", "كل خطوة صغيرة نحو هدفك اليوم تصنع نجاحاً كبيراً غداً.", "✨ بالتوفيق دائماً!", "#تحفيز #نجاح")
            )
            AiTone.FORMAL -> listOf(
                CopyVariant("💌 دعوة كريمة: $t", "نتشرف بدعوتكم وعائلتكم الكريمة لحضور هذه المناسبة السعيدة.", "📌 الوقت والمكان موضحان أدناه.", "#دعوة #مناسبة"),
                CopyVariant("📜 إعلان هام: $t", "نرجو من جميع الضيوف والأعضاء الكرام الحضور في الموعد المحدد.", "🤝 نشكر لكم تعاونكم وحضوركم.", "#إعلان #تنظيم"),
                CopyVariant("🏛️ تشريفكم يسعدنا: $t", "حضوركم الكريم يضفي على لقائنا البهجة والسرور.", "🙏 أهلاً وسهلاً بكم.", "#افتتاح #تشريف")
            )
            AiTone.FUN_SHAYARI -> listOf(
                CopyVariant("✍️ أبيات جميلة: $t!", "ابتسم للصباح وانسَ الهموم — فرحة اليوم أجمل مع فنجان قهوة وقلوب صافية!", "😄 شاركها في حالتك الآن!", "#شعر #ابتسامة #أجواء_جميلة"),
                CopyVariant("🎭 همسة لطيفة: $t", "تبقى الذكريات الجميلة والأصدقاء الأوفياء هم سر السعادة الحقيقية.", "✨ أرسلها لصديق عزيز!", "#خواطر #محبة"),
                CopyVariant("☕ قهوة ومزاج رائق: $t", "فنجان قهوة دافئ وصحبة طيبة تجعل كل يوم كأنه عيد!", "💛 أتمنى لكم يوماً رائعاً!", "#قهوة #تفاؤل")
            )
        }
    }

    private fun frenchVariants(topic: String, hasTopic: Boolean, tone: AiTone): List<CopyVariant> {
        val t = if (hasTopic) topic else "Belle Célébration"
        return when (tone) {
            AiTone.FESTIVE -> listOf(
                CopyVariant("🎉 Joyeux $t à tous !", "Que la lumière, le bonheur et la sérénité illuminent votre foyer aujourd'hui.", "✨ Partagez ces vœux chaleureux !", "#Fête #Vœux #UtsavBhasha"),
                CopyVariant("✨ Doux vœux de $t", "Célébrons l'amitié, la famille et de merveilleux nouveaux départs.", "💛 Plein de bonheur à vous !", "#Famille #Partage"),
                CopyVariant("🌟 Rayonnant $t !", "Nous vous souhaitons santé, paix et mille raisons de sourire.", "🙏 Chaleureuses pensées !", "#Bonheur #Célébration")
            )
            AiTone.PROMOTIONAL -> listOf(
                CopyVariant("🔥 $t — Offre Flash !", "Qualité premium, nouveautés exclusives et prix doux. Passez nous voir dès aujourd'hui !", "📲 Contactez-nous sur WhatsApp pour réserver.", "#Promo #Soldes #Boutique"),
                CopyVariant("🏷️ À ne pas manquer : $t", "Profitez de remises exceptionnelles pour toute la famille avant la fin de l'offre.", "🛍️ Quantités limitées !", "#BonPlan #OffreSpéciale"),
                CopyVariant("⭐ Privilège Client : $t", "Service attentif et meilleurs tarifs de la saison rien que pour vous.", "📍 Coordonnées ci-dessous.", "#Qualité #Shopping")
            )
            AiTone.FRIENDLY -> listOf(
                CopyVariant("☀️ $t — Pensée du Jour", "Un esprit serein et un mot gentil transforment chaque matin en beau souvenir.", "🌼 Passez une belle journée !", "#Bonjour #Positif"),
                CopyVariant("💛 Petit Mot Doux : $t", "Que cette journée vous apporte de simples joies et de beaux progrès.", "😊 Gardez le sourire !", "#Motivation #Gratitude"),
                CopyVariant("🌿 Nouvel Élan : $t", "Chaque petit effort d'aujourd'hui construit les réussites de demain.", "✨ Belle continuation !", "#Inspiration #UtsavBhasha")
            )
            AiTone.FORMAL -> listOf(
                CopyVariant("💌 Aimable Invitation : $t", "Nous avons l'honneur de vous convier avec vos proches à cet événement spécial.", "📌 Lieu et horaire indiqués ci-dessous.", "#Invitation #Événement"),
                CopyVariant("📜 Annonce Importante : $t", "Nous remercions l'ensemble des invités de bien vouloir arriver à l'heure prévue.", "🤝 Au plaisir de vous accueillir.", "#Annonce #Communauté"),
                CopyVariant("🏛️ Invitation Officielle : $t", "Votre présence contribuera pleinement au succès de cette rencontre.", "🙏 Bienvenue à tous.", "#Réception #SaveTheDate")
            )
            AiTone.FUN_SHAYARI -> listOf(
                CopyVariant("✍️ Rime Joyeuse : $t !", "Moins de soucis, plus de café et un grand sourire : croquez la journée avec plaisir !", "😄 Partagez cette rime en statut !", "#Humour #Sourire #BonneHumeur"),
                CopyVariant("🎭 Touche Poétique : $t", "Les jours passent, les beaux moments restent — mettez de la joie dans chaque geste !", "✨ Envoyez à vos amis !", "#Poésie #Joie"),
                CopyVariant("☕ Pause Café & $t", "Un bon café chaud et de vrais amis transforment chaque jour en fête.", "💛 Belle énergie à vous !", "#Café #UtsavBhasha")
            )
        }
    }

    private fun portugueseVariants(topic: String, hasTopic: Boolean, tone: AiTone): List<CopyVariant> {
        val t = if (hasTopic) topic else "Celebração Especial"
        return when (tone) {
            AiTone.FESTIVE -> listOf(
                CopyVariant("🎉 Feliz $t a todos!", "Que a luz, a alegria e a paz preencham o seu lar com momentos inesquecíveis.", "✨ Compartilhe esses votos!", "#Festa #Celebração #UtsavBhasha"),
                CopyVariant("✨ Carinhosos votos de $t", "Celebrando a união, a família e novos recomeços cheios de esperança.", "💛 Muita alegria para vocês!", "#Família #Gratidão"),
                CopyVariant("🌟 Brilhe neste $t", "Desejamos saúde, prosperidade e muitos motivos para sorrir hoje.", "🙏 Felicidades!", "#BoasFestas #Alegria")
            )
            AiTone.PROMOTIONAL -> listOf(
                CopyVariant("🔥 $t — Oferta Relâmpago!", "Qualidade premium, novidades e descontos imperdíveis por tempo limitado. Visite-nos hoje!", "📲 Chame no WhatsApp para garantir.", "#Oferta #Promoção #Desconto"),
                CopyVariant("🏷️ Não perca: $t", "Economize muito com preços especiais preparados para você e sua família.", "🛍️ Aproveite enquanto durar!", "#MegaSaldão #LojaLocal"),
                CopyVariant("⭐ Especial Clientes: $t", "Atendimento de confiança e os melhores preços da temporada esperando por você.", "📍 Confira nosso contato abaixo.", "#Qualidade #Compras")
            )
            AiTone.FRIENDLY -> listOf(
                CopyVariant("☀️ $t — Pensamento Positivo", "Mente calma e palavras gentis transformam manhãs comuns em lindas memórias.", "🌼 Tenha um ótimo dia!", "#BomDia #Positividade"),
                CopyVariant("💛 Recado Especial: $t", "Que o dia de hoje traga alegrias simples e grandes conquistas.", "😊 Continue sorrindo!", "#Motivação #Gratidão"),
                CopyVariant("🌿 Novo Começo: $t", "Cada pequeno passo dado com dedicação aproxima você dos seus sonhos.", "✨ Muito sucesso!", "#Inspiração #UtsavBhasha")
            )
            AiTone.FORMAL -> listOf(
                CopyVariant("💌 Convite Especial: $t", "Temos a honra de convidar você e sua família para celebrar esta ocasião especial.", "📌 Local e horário abaixo.", "#Convite #Evento"),
                CopyVariant("📜 Comunicado Importante: $t", "Pedimos a todos os convidados a gentileza de comparecer no horário marcado.", "🤝 Agradecemos sua presença.", "#Aviso #Comunidade"),
                CopyVariant("🏛️ Evento Oficial: $t", "Sua presença tornará este encontro verdadeiramente memorável.", "🙏 Esperamos por você.", "#Inauguração #SaveTheDate")
            )
            AiTone.FUN_SHAYARI -> listOf(
                CopyVariant("✍️ Rima Alegre: $t!", "Menos estresse, mais cafezinho e sorriso largo — aproveite a vida com energia ao máximo!", "😄 Poste no seu status agora!", "#BomHumor #Sorria #Cafezinho"),
                CopyVariant("🎭 Verso Leve: $t", "Os momentos passam, as lembranças ficam — espalhe alegria por onde passar!", "✨ Mande para seus amigos!", "#Poesia #BoasEnergias"),
                CopyVariant("☕ Café & Alegria: $t", "Com um bom café e amigos queridos, todo dia vira festa!", "💛 Excelente astral para você!", "#Café #UtsavBhasha")
            )
        }
    }

    private fun indonesianVariants(topic: String, hasTopic: Boolean, tone: AiTone): List<CopyVariant> {
        val t = if (hasTopic) topic else "Perayaan Spesial"
        return when (tone) {
            AiTone.FESTIVE -> listOf(
                CopyVariant("🎉 Selamat $t!", "Semoga kebahagiaan, kedamaian, dan keberkahan selalu memenuhi rumah Anda.", "✨ Bagikan ucapan hangat ini!", "#Perayaan #Ucapan #UtsavBhasha"),
                CopyVariant("✨ Salam Hangat $t", "Merayakan kebersamaan keluarga, persahabatan, dan awal baru yang penuh harapan.", "💛 Semoga selalu berbahagia!", "#Keluarga #Berkah"),
                CopyVariant("🌟 Sukacita $t untuk Semua", "Kami doakan kesehatan, kesuksesan, dan senyum indah sepanjang hari.", "🙏 Salam hangat!", "#Kebersamaan #Kebahagiaan")
            )
            AiTone.PROMOTIONAL -> listOf(
                CopyVariant("🔥 $t — Promo Kilat!", "Kualitas terbaik, koleksi terbaru, dan harga spesial terbatas. Kunjungi toko kami hari ini!", "📲 Hubungi WhatsApp kami untuk pesan cepat.", "#Promo #Diskon #Belanja"),
                CopyVariant("🏷️ Jangan Lewatkan: $t", "Nikmati hemat besar dengan penawaran eksklusif untuk Anda dan keluarga.", "🛍️ Stok terbatas!", "#MegaSale #TokoLokal"),
                CopyVariant("⭐ Spesial Pelanggan: $t", "Pelayanan ramah dan harga jujur siap menyambut Anda hari ini.", "📍 Lihat info kontak di bawah.", "#Kualitas #PromoHariIni")
            )
            AiTone.FRIENDLY -> listOf(
                CopyVariant("☀️ $t — Pesan Positif", "Pikiran tenang dan kata-kata baik menjadikan hari biasa terasa begitu indah.", "🌼 Selamat beraktivitas!", "#SelamatPagi #Positif"),
                CopyVariant("💛 Salam Hangat: $t", "Semoga hari ini membawa kebahagiaan sederhana dan kemajuan besar bagi Anda.", "😊 Tetap tersenyum!", "#Motivasi #Syukur"),
                CopyVariant("🌿 Semangat Baru: $t", "Setiap langkah kecil dengan ketekunan akan membawa Anda lebih dekat ke impian.", "✨ Sukses selalu!", "#Inspirasi #UtsavBhasha")
            )
            AiTone.FORMAL -> listOf(
                CopyVariant("💌 Undangan Resmi: $t", "Dengan hormat kami mengundang Bapak/Ibu beserta keluarga untuk menghadiri acara spesial ini.", "📌 Detail waktu dan tempat tertera di bawah.", "#Undangan #Acara"),
                CopyVariant("📜 Pengumuman Penting: $t", "Mohon kehadiran seluruh tamu dan anggota tepat pada waktunya.", "🤝 Terima kasih atas perhatiannya.", "#Pengumuman #Komunitas"),
                CopyVariant("🏛️ Acara Khusus: $t", "Kehadiran dan doa restu Anda akan membuat acara ini semakin berkesan.", "🙏 Kami tunggu kehadirannya.", "#GrandOpening #SaveTheDate")
            )
            AiTone.FUN_SHAYARI -> listOf(
                CopyVariant("✍️ Pantun Ceria: $t!", "Kurangi stres, seduh kopi hangat, dan tebar senyum manis — jalani hari dengan hati gembira!", "😄 Bagikan ke status WhatsApp sekarang!", "#Pantun #Senyum #Semangat"),
                CopyVariant("🎭 Kata Puitis: $t", "Waktu berlalu, kenangan indah tinggal — warnai harimu dengan tawa bersama sahabat!", "✨ Kirim ke teman terdekat!", "#Puisi #VibesPositif"),
                CopyVariant("☕ Kopi & Canda: $t", "Secangkir kopi nikmat dan sahabat sejati membuat setiap hari serasa pesta!", "💛 Semoga harimu menyenangkan!", "#Ngopi #UtsavBhasha")
            )
        }
    }
}
