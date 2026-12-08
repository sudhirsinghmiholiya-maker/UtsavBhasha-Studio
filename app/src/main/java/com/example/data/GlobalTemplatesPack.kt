package com.example.data

import com.example.model.GalleryFilterCategory
import com.example.model.LocalizedTemplateCopy
import com.example.model.PosterAspectRatio
import com.example.model.PosterBackdropStyle
import com.example.model.PosterTemplate
import com.example.model.StudioLanguage
import com.example.model.TemplateCategory

object GlobalTemplatesPack {

    val list: List<PosterTemplate> = listOf(
        PosterTemplate(
            id = "global_black_friday_sale",
            category = TemplateCategory.BUSINESS,
            emoji = "🖤",
            defaultThemeId = "neon_pop",
            defaultBackdrop = PosterBackdropStyle.MINIMAL_BORDER,
            defaultAspectRatio = PosterAspectRatio.SQUARE,
            galleryTags = setOf(
                GalleryFilterCategory.GLOBAL,
                GalleryFilterCategory.BUSINESS,
                GalleryFilterCategory.SOCIAL_POSTS
            ),
            searchKeywords = "black friday sale mega deal discount global ecommerce shop offer",
            copies = mapOf(
                StudioLanguage.ENGLISH to LocalizedTemplateCopy(
                    badge = "BLACK FRIDAY • UP TO 60% OFF",
                    title = "Biggest Global Sale of the Year!",
                    message = "Limited-time Mega Deals on bestselling items. Shop in-store or scan QR for instant order!",
                    defaultName = "Urban Luxe Store",
                    defaultPhone = "+1 555 234 5678",
                    defaultAddress = "www.yourbrand.com • Worldwide Shipping"
                ),
                StudioLanguage.HINDI to LocalizedTemplateCopy(
                    badge = "BLACK FRIDAY • 60% तक छूट",
                    title = "साल की सबसे बड़ी ग्लोबल महा-सेल!",
                    message = "सीमित समय के लिए टॉप प्रोडक्ट्स पर भारी बचत — अभी शॉप करें या QR स्कैन करें!",
                    defaultName = "अर्बन लक्स स्टोर",
                    defaultPhone = "+91 9876543210",
                    defaultAddress = "मेन मार्केट व ऑनलाइन डिलीवरी"
                ),
                StudioLanguage.SPANISH to LocalizedTemplateCopy(
                    badge = "BLACK FRIDAY • HASTA 60% DTO",
                    title = "¡La Gran Oferta del Año!",
                    message = "Descuentos exclusivos por tiempo limitado. Compra en tienda o escanea el código QR.",
                    defaultName = "Tienda Urban Luxe",
                    defaultPhone = "+34 612 345 678",
                    defaultAddress = "Envíos rápidos • Tienda Online"
                ),
                StudioLanguage.ARABIC to LocalizedTemplateCopy(
                    badge = "الجمعة البيضاء • خصم حتى 60%",
                    title = "أضخم تخفيضات الموسم العالمية!",
                    message = "عروض حصرية لفترة محدودة على أحدث المنتجات — تسوّق الآن أو امسح رمز QR.",
                    defaultName = "متجر أوربان لوكس",
                    defaultPhone = "+971 50 123 4567",
                    defaultAddress = "توصيل سريع لجميع المناطق"
                ),
                StudioLanguage.FRENCH to LocalizedTemplateCopy(
                    badge = "BLACK FRIDAY • JUSQU'À -60%",
                    title = "Les Plus Grandes Promos de l'Année !",
                    message = "Offres limitées sur nos meilleures sélections. Commandez vite ou scannez le QR code.",
                    defaultName = "Boutique Urban Luxe",
                    defaultPhone = "+33 6 12 34 56 78",
                    defaultAddress = "Livraison Express • En Ligne"
                ),
                StudioLanguage.PORTUGUESE to LocalizedTemplateCopy(
                    badge = "BLACK FRIDAY • ATÉ 60% OFF",
                    title = "A Maior Promoção do Ano Chegou!",
                    message = "Descontos imperdíveis por tempo limitado. Compre na loja ou escaneie o QR Code.",
                    defaultName = "Loja Urban Luxe",
                    defaultPhone = "+55 11 99876 5432",
                    defaultAddress = "Entrega Rápida • Site Oficial"
                ),
                StudioLanguage.INDONESIAN to LocalizedTemplateCopy(
                    badge = "BLACK FRIDAY • DISKON 60%",
                    title = "Promo Terbesar Tahun Ini!",
                    message = "Diskon spesial terbatas untuk produk pilihan. Belanja sekarang atau scan QR!",
                    defaultName = "Urban Luxe Store",
                    defaultPhone = "+62 812 3456 7890",
                    defaultAddress = "Pesan Online & Kirim Cepat"
                )
            )
        ),
        PosterTemplate(
            id = "global_cyber_monday_deal",
            category = TemplateCategory.BUSINESS,
            emoji = "⚡",
            defaultThemeId = "midnight_diya",
            defaultBackdrop = PosterBackdropStyle.MINIMAL_BORDER,
            defaultAspectRatio = PosterAspectRatio.STORY,
            galleryTags = setOf(
                GalleryFilterCategory.GLOBAL,
                GalleryFilterCategory.BUSINESS,
                GalleryFilterCategory.SOCIAL_POSTS
            ),
            searchKeywords = "cyber monday flash sale online tech gadgets reel story global",
            copies = mapOf(
                StudioLanguage.ENGLISH to LocalizedTemplateCopy(
                    badge = "CYBER MONDAY • 24 HOURS ONLY",
                    title = "Flash Tech & Online Deals Live!",
                    message = "Extra 25% checkout savings + free express delivery today only. Tap link or scan QR!",
                    defaultName = "Nova Digital Hub",
                    defaultPhone = "+1 555 890 1234",
                    defaultAddress = "24/7 Online Store • Instant Dispatch"
                ),
                StudioLanguage.HINDI to LocalizedTemplateCopy(
                    badge = "CYBER MONDAY • केवल 24 घंटे",
                    title = "ऑनलाइन फ्लैश टेक और शॉपिंग डील!",
                    message = "आज के ऑर्डर पर एक्स्ट्रा 25% बचत और फ़्री एक्सप्रेस डिलीवरी — अभी बुक करें!",
                    defaultName = "नोवा डिजिटल हब",
                    defaultPhone = "+91 9811122233",
                    defaultAddress = "ऑनलाइन ऑर्डर • तुरंत डिलीवरी"
                ),
                StudioLanguage.SPANISH to LocalizedTemplateCopy(
                    badge = "CYBER MONDAY • SOLO 24 HORAS",
                    title = "¡Ofertas Relámpago Online!",
                    message = "25% extra de ahorro y envío gratis hoy. Aprovecha antes de que termine el reloj.",
                    defaultName = "Nova Digital Hub",
                    defaultPhone = "+34 611 223 344",
                    defaultAddress = "Compra 100% Online"
                ),
                StudioLanguage.ARABIC to LocalizedTemplateCopy(
                    badge = "سايبر ماندي • 24 ساعة فقط",
                    title = "عروض أونلاين سريعة وخصم إضافي!",
                    message = "خصم إضافي 25% مع توصيل مجاني لليوم فقط — اطلب الآن بلمسة واحدة.",
                    defaultName = "نوفا ديجيتال هب",
                    defaultPhone = "+971 55 987 6543",
                    defaultAddress = "تسوق إلكتروني فوري"
                ),
                StudioLanguage.FRENCH to LocalizedTemplateCopy(
                    badge = "CYBER MONDAY • 24H SEULEMENT",
                    title = "Vente Flash Tech & Boutique !",
                    message = "-25% supplémentaires et livraison offerte aujourd'hui uniquement.",
                    defaultName = "Nova Digital Hub",
                    defaultPhone = "+33 6 98 76 54 32",
                    defaultAddress = "Commande en ligne 24/7"
                ),
                StudioLanguage.PORTUGUESE to LocalizedTemplateCopy(
                    badge = "CYBER MONDAY • SÓ 24 HORAS",
                    title = "Oferta Relâmpago Exclusiva Online!",
                    message = "25% OFF extras + frete grátis somente hoje. Garanta já o seu pedido!",
                    defaultName = "Nova Digital Hub",
                    defaultPhone = "+55 21 98888 7777",
                    defaultAddress = "Compre Online Agora"
                ),
                StudioLanguage.INDONESIAN to LocalizedTemplateCopy(
                    badge = "CYBER MONDAY • 24 JAM SAJA",
                    title = "Flash Sale Online Spesial Hari Ini!",
                    message = "Tambahan diskon 25% + gratis ongkir khusus hari ini. Buruan checkout!",
                    defaultName = "Nova Digital Hub",
                    defaultPhone = "+62 813 9988 7766",
                    defaultAddress = "Order Instan 24 Jam"
                )
            )
        ),
        PosterTemplate(
            id = "global_valentines_special",
            category = TemplateCategory.GREETINGS,
            emoji = "💖",
            defaultThemeId = "velvet_crimson",
            defaultBackdrop = PosterBackdropStyle.MANDALA_FRAME,
            defaultAspectRatio = PosterAspectRatio.PORTRAIT,
            galleryTags = setOf(
                GalleryFilterCategory.GLOBAL,
                GalleryFilterCategory.DAILY_WISHES,
                GalleryFilterCategory.BUSINESS
            ),
            searchKeywords = "valentine day love gift couple dinner cafe romantic global",
            copies = mapOf(
                StudioLanguage.ENGLISH to LocalizedTemplateCopy(
                    badge = "VALENTINE'S SPECIAL • WITH LOVE",
                    title = "Celebrate Love & Sweet Moments",
                    message = "Curated gift hampers, roses & candlelit treats for the one who means everything.",
                    defaultName = "Amour Gifts & Cafe",
                    defaultPhone = "+1 555 432 9876",
                    defaultAddress = "Custom Gift Wrapping Available"
                ),
                StudioLanguage.HINDI to LocalizedTemplateCopy(
                    badge = "वैलेंटाइन स्पेशल • प्यार भरा उपहार",
                    title = "प्यार और मीठी यादों का जश्न!",
                    message = "स्पेशल गिफ्ट हैम्पर, गुलाब और कैंडललाइट ट्रीट्स अपने खास के नाम करें।",
                    defaultName = "अमूर गिफ्ट्स व कैफे",
                    defaultPhone = "+91 9822334455",
                    defaultAddress = "फ़्री गिफ्ट रैपिंग उपलब्ध"
                ),
                StudioLanguage.SPANISH to LocalizedTemplateCopy(
                    badge = "ESPECIAL SAN VALENTÍN 💖",
                    title = "Celebra el Amor y los Buenos Momentos",
                    message = "Cajas de regalo, flores y cenas románticas para sorprender a tu persona favorita.",
                    defaultName = "Amour Regalos y Café",
                    defaultPhone = "+34 622 112 233",
                    defaultAddress = "Reservas abiertas"
                ),
                StudioLanguage.ARABIC to LocalizedTemplateCopy(
                    badge = "أجمل الهدايا والمفاجآت 💖",
                    title = "احتفلوا بالمحبة واللحظات السعيدة",
                    message = "تشكيلة هدايا فاخرة وزهور مميزة لإسعاد من تحبون بأرقى أسلوب.",
                    defaultName = "بوتيك أمور للهدايا",
                    defaultPhone = "+971 52 334 5566",
                    defaultAddress = "تغليف هدايا مجاني"
                ),
                StudioLanguage.FRENCH to LocalizedTemplateCopy(
                    badge = "SPÉCIAL SAINT-VALENTIN 💖",
                    title = "Célébrez l'Amour avec Élégance",
                    message = "Coffrets cadeaux, fleurs et dîners aux chandelles pour un moment inoubliable.",
                    defaultName = "Amour Cadeaux & Café",
                    defaultPhone = "+33 6 44 55 66 77",
                    defaultAddress = "Réservez votre table ou coffret"
                ),
                StudioLanguage.PORTUGUESE to LocalizedTemplateCopy(
                    badge = "ESPECIAL ROMÂNTICO 💖",
                    title = "Celebre o Amor e Momentos Doces",
                    message = "Cestas exclusivas, flores e mimos perfeitos para surpreender quem você ama.",
                    defaultName = "Amour Presentes & Café",
                    defaultPhone = "+55 11 97777 6666",
                    defaultAddress = "Encomendas pelo WhatsApp"
                ),
                StudioLanguage.INDONESIAN to LocalizedTemplateCopy(
                    badge = "SPESIAL HARI KASIH SAYANG 💖",
                    title = "Rayakan Cinta & Momen Manis",
                    message = "Paket kado spesial, bunga cantik, dan hidangan romantis untuk orang tersayang.",
                    defaultName = "Amour Gifts & Cafe",
                    defaultPhone = "+62 811 2233 4455",
                    defaultAddress = "Pesan Hampers & Meja Sekarang"
                )
            )
        ),
        PosterTemplate(
            id = "global_restaurant_menu",
            category = TemplateCategory.BUSINESS,
            emoji = "🍽️",
            defaultThemeId = "marigold_saffron",
            defaultBackdrop = PosterBackdropStyle.MINIMAL_BORDER,
            defaultAspectRatio = PosterAspectRatio.PORTRAIT,
            galleryTags = setOf(
                GalleryFilterCategory.GLOBAL,
                GalleryFilterCategory.BUSINESS,
                GalleryFilterCategory.SOCIAL_POSTS
            ),
            searchKeywords = "restaurant cafe menu chef special food dining delivery qr global",
            copies = mapOf(
                StudioLanguage.ENGLISH to LocalizedTemplateCopy(
                    badge = "CHEF'S DAILY SPECIAL 🍽️",
                    title = "Fresh Flavors, Crafted with Passion",
                    message = "Wood-fired dishes, artisan coffee & weekend combo meals. Scan QR for full digital menu!",
                    defaultName = "Saffron Table Bistro",
                    defaultPhone = "+1 555 765 4321",
                    defaultAddress = "Dine-In • Takeaway • Fast Delivery"
                ),
                StudioLanguage.HINDI to LocalizedTemplateCopy(
                    badge = "शेफ स्पेशल मेन्यू 🍽️",
                    title = "लाजवाब स्वाद और गरमागरम व्यंजन!",
                    message = "फैमिली कॉम्बो, फ्रेश कॉफी व स्वादिष्ट थाली — फुल डिजिटल मेन्यू के लिए QR स्कैन करें।",
                    defaultName = "सैफ्रॉन टेबल बिस्ट्रो",
                    defaultPhone = "+91 9899887766",
                    defaultAddress = "डाइन-इन • टेकअवे • होम डिलीवरी"
                ),
                StudioLanguage.SPANISH to LocalizedTemplateCopy(
                    badge = "ESPECIAL DEL CHEF 🍽️",
                    title = "Sabores Frescos Recién Hechos",
                    message = "Menú del día, platos artesanales y café de especialidad. ¡Escanea el QR para ver la carta!",
                    defaultName = "Bistró Mesa Dorada",
                    defaultPhone = "+34 655 443 322",
                    defaultAddress = "Mesa • Para llevar • Domicilio"
                ),
                StudioLanguage.ARABIC to LocalizedTemplateCopy(
                    badge = "أطباق الشيف اليومية 🍽️",
                    title = "نكهات طازجة تُحضّر بشغف",
                    message = "وجبات عائلية شهية ومشروبات مختصة — امسح رمز QR لتصفح القائمة الرقمية كاملة!",
                    defaultName = "مطعم وكافيه المائدة",
                    defaultPhone = "+971 50 778 8990",
                    defaultAddress = "طلبات صالة وتوصيل سريع"
                ),
                StudioLanguage.FRENCH to LocalizedTemplateCopy(
                    badge = "MENU DU CHEF 🍽️",
                    title = "Cuisine Fraîche & Saveurs Maison",
                    message = "Plats du jour, desserts gourmands et café torréfié. Scannez le QR pour voir la carte !",
                    defaultName = "Bistro La Table",
                    defaultPhone = "+33 6 22 33 44 55",
                    defaultAddress = "Sur place • À emporter • Livraison"
                ),
                StudioLanguage.PORTUGUESE to LocalizedTemplateCopy(
                    badge = "ESPECIAL DO CHEF 🍽️",
                    title = "Sabores Frescos Feitos na Hora",
                    message = "Pratos artesanais, combos de família e sobremesas. Escaneie o QR para o cardápio!",
                    defaultName = "Bistrô Sabor Real",
                    defaultPhone = "+55 11 96655 4433",
                    defaultAddress = "Salão • Retirada • Delivery"
                ),
                StudioLanguage.INDONESIAN to LocalizedTemplateCopy(
                    badge = "MENU SPESIAL CHEF 🍽️",
                    title = "Cita Rasa Segar & Sajian Hangat",
                    message = "Paket hemat keluarga, kopi pilihan & menu favorit. Scan QR untuk lihat menu lengkap!",
                    defaultName = "Bistro Meja Hangat",
                    defaultPhone = "+62 817 6543 2109",
                    defaultAddress = "Makan di Tempat • Pesan Antar"
                )
            )
        ),
        PosterTemplate(
            id = "global_real_estate_listing",
            category = TemplateCategory.BUSINESS,
            emoji = "🏡",
            defaultThemeId = "ivory_temple",
            defaultBackdrop = PosterBackdropStyle.MINIMAL_BORDER,
            defaultAspectRatio = PosterAspectRatio.PORTRAIT,
            galleryTags = setOf(
                GalleryFilterCategory.GLOBAL,
                GalleryFilterCategory.BUSINESS,
                GalleryFilterCategory.BANNERS
            ),
            searchKeywords = "real estate property home apartment villa open house rent sale global",
            copies = mapOf(
                StudioLanguage.ENGLISH to LocalizedTemplateCopy(
                    badge = "JUST LISTED • DREAM HOME",
                    title = "Luxury 3BR Modern Villa & Residences",
                    message = "Prime neighborhood, sunlit rooms, green park view & easy financing. Book your private tour today!",
                    defaultName = "Skyline Realty Group",
                    defaultPhone = "+1 555 321 6789",
                    defaultAddress = "Open House This Weekend • Scan QR"
                ),
                StudioLanguage.HINDI to LocalizedTemplateCopy(
                    badge = "प्राइम प्रॉपर्टी • रेडी टू मूव",
                    title = "आधुनिक 3BHK विला व लग्ज़री फ्लैट्स",
                    message = "प्रमुख लोकेशन, पार्क व्यू और आसान लोन सुविधा — आज ही साइट विज़िट बुक करें!",
                    defaultName = "स्काईलाइन रियल एस्टेट",
                    defaultPhone = "+91 9810020030",
                    defaultAddress = "रविवार ओपन हाउस • QR स्कैन करें"
                ),
                StudioLanguage.SPANISH to LocalizedTemplateCopy(
                    badge = "EN VENTA • HOGAR IDEAL",
                    title = "Residencia Moderna en Zona Exclusiva",
                    message = "Amplios espacios luminosos, terraza privada y financiación flexible. ¡Agenda tu visita hoy!",
                    defaultName = "Grupo Inmobiliario Skyline",
                    defaultPhone = "+34 633 998 877",
                    defaultAddress = "Visita guiada este fin de semana"
                ),
                StudioLanguage.ARABIC to LocalizedTemplateCopy(
                    badge = "فرصة عقارية • جاهز للسكن",
                    title = "فيلا وشقق عصرية بموقع متميز",
                    message = "إطلالة خلابة وتصميم حديث مع خطط سداد ميسرة — احجز معاينة خاصة الآن!",
                    defaultName = "سكاي لاين العقارية",
                    defaultPhone = "+971 50 445 6677",
                    defaultAddress = "جولات معاينة يومية • امسح QR"
                ),
                StudioLanguage.FRENCH to LocalizedTemplateCopy(
                    badge = "NOUVEAUTÉ IMMOBILIÈRE 🏡",
                    title = "Villa Moderne & Résidence de Standing",
                    message = "Quartier recherché, jardin arboré et financement souple. Réservez votre visite privée !",
                    defaultName = "Skyline Immobilier",
                    defaultPhone = "+33 6 77 88 99 00",
                    defaultAddress = "Portes ouvertes ce week-end"
                ),
                StudioLanguage.PORTUGUESE to LocalizedTemplateCopy(
                    badge = "LANÇAMENTO • CASA DOS SONHOS",
                    title = "Apartamentos & Casas de Alto Padrão",
                    message = "Localização nobre, lazer completo e entrada facilitada. Agende sua visita hoje!",
                    defaultName = "Skyline Imobiliária",
                    defaultPhone = "+55 11 95544 3322",
                    defaultAddress = "Plantão de Vendas • Visite Hoje"
                ),
                StudioLanguage.INDONESIAN to LocalizedTemplateCopy(
                    badge = "HUNIAN IDAMAN • SIAP HUNI",
                    title = "Rumah Modern Strategis & Nyaman",
                    message = "Lingkungan asri, akses mudah & KPR ringan. Jadwalkan survei lokasi minggu ini!",
                    defaultName = "Skyline Properti",
                    defaultPhone = "+62 819 1122 3344",
                    defaultAddress = "Open House Akhir Pekan"
                )
            )
        ),
        PosterTemplate(
            id = "global_gym_fitness_join",
            category = TemplateCategory.BUSINESS,
            emoji = "💪",
            defaultThemeId = "bold_desi",
            defaultBackdrop = PosterBackdropStyle.MINIMAL_BORDER,
            defaultAspectRatio = PosterAspectRatio.STORY,
            galleryTags = setOf(
                GalleryFilterCategory.GLOBAL,
                GalleryFilterCategory.BUSINESS,
                GalleryFilterCategory.SOCIAL_POSTS
            ),
            searchKeywords = "gym fitness workout yoga trainer membership transformation global",
            copies = mapOf(
                StudioLanguage.ENGLISH to LocalizedTemplateCopy(
                    badge = "FREE 7-DAY TRIAL PASS 💪",
                    title = "Stronger Every Single Day!",
                    message = "Pro equipment, personal coaching & group HIIT classes. Join this week & get 30% off annual plans!",
                    defaultName = "Apex Fitness Club",
                    defaultPhone = "+1 555 654 0987",
                    defaultAddress = "Open 5 AM – 11 PM • Scan QR to Join"
                ),
                StudioLanguage.HINDI to LocalizedTemplateCopy(
                    badge = "7-DAY फ़्री ट्रायल पास 💪",
                    title = "हर दिन बनें और भी फिट व मजबूत!",
                    message = "मॉडर्न मशीनें, पर्सनल ट्रेनर व योग क्लास — इस हफ्ते जॉइन करने पर 30% छूट!",
                    defaultName = "एपेक्स फिटनेस क्लब",
                    defaultPhone = "+91 9833445566",
                    defaultAddress = "सुबह 5 से रात 11 • QR से रजिस्टर करें"
                ),
                StudioLanguage.SPANISH to LocalizedTemplateCopy(
                    badge = "7 DÍAS DE PRUEBA GRATIS 💪",
                    title = "¡Supera Tus Límites Hoy!",
                    message = "Entrenamiento funcional, pesas y coach certificado. ¡30% dto en tu membresía anual!",
                    defaultName = "Apex Fitness Club",
                    defaultPhone = "+34 677 889 900",
                    defaultAddress = "Abierto de 6:00 a 23:00"
                ),
                StudioLanguage.ARABIC to LocalizedTemplateCopy(
                    badge = "تجربة مجانية 7 أيام 💪",
                    title = "ابدأ رحلة القوة واللياقة اليوم!",
                    message = "أحدث الأجهزة الرياضية مع مدربين محترفين وخصم 30% على الاشتراك السنوي.",
                    defaultName = "نادي أبيكس للياقة",
                    defaultPhone = "+971 54 112 2334",
                    defaultAddress = "مفتوح يومياً • سجّل الآن"
                ),
                StudioLanguage.FRENCH to LocalizedTemplateCopy(
                    badge = "PASS ESSAI 7 JOURS OFFERT 💪",
                    title = "Dépassez Vos Objectifs Forme !",
                    message = "Coaching personnalisé, musculation et cours collectifs. -30% sur l'abonnement annuel !",
                    defaultName = "Apex Fitness Club",
                    defaultPhone = "+33 6 11 22 33 44",
                    defaultAddress = "Ouvert 7j/7 • Inscription rapide"
                ),
                StudioLanguage.PORTUGUESE to LocalizedTemplateCopy(
                    badge = "7 DIAS GRÁTIS PARA TREINAR 💪",
                    title = "Mais Saúde, Força e Energia!",
                    message = "Equipamentos modernos e acompanhamento profissional. 30% OFF no plano anual!",
                    defaultName = "Apex Academia & Cross",
                    defaultPhone = "+55 11 94433 2211",
                    defaultAddress = "Matricule-se pelo WhatsApp"
                ),
                StudioLanguage.INDONESIAN to LocalizedTemplateCopy(
                    badge = "GRATIS COBA 7 HARI 💪",
                    title = "Wujudkan Tubuh Sehat & Kuat!",
                    message = "Alat lengkap, personal trainer & kelas grup seru. Diskon 30% member tahunan!",
                    defaultName = "Apex Fitness Club",
                    defaultPhone = "+62 818 7766 5544",
                    defaultAddress = "Buka Setiap Hari 06.00 – 22.00"
                )
            )
        ),
        PosterTemplate(
            id = "global_salon_spa_luxury",
            category = TemplateCategory.BUSINESS,
            emoji = "✨",
            defaultThemeId = "gulal_rose",
            defaultBackdrop = PosterBackdropStyle.MANDALA_FRAME,
            defaultAspectRatio = PosterAspectRatio.SQUARE,
            galleryTags = setOf(
                GalleryFilterCategory.GLOBAL,
                GalleryFilterCategory.BUSINESS
            ),
            searchKeywords = "beauty salon spa facial hair nails glow package global",
            copies = mapOf(
                StudioLanguage.ENGLISH to LocalizedTemplateCopy(
                    badge = "GLOW & RELAX • 25% OFF",
                    title = "Luxury Hair, Spa & Beauty Studio",
                    message = "Pamper yourself with organic facials, styling & bridal packages. Book your appointment via WhatsApp!",
                    defaultName = "Aura Beauty & Spa",
                    defaultPhone = "+1 555 246 8102",
                    defaultAddress = "Walk-ins Welcome • VIP Packages"
                ),
                StudioLanguage.HINDI to LocalizedTemplateCopy(
                    badge = "लग्ज़री ब्यूटी व स्पा • 25% छूट",
                    title = "दमकती त्वचा व प्रीमियम हेयर केयर",
                    message = "ब्राइडल मेकअप, ग्लो फेशियल व स्पा पैकेज — अपॉइंटमेंट के लिए WhatsApp या QR स्कैन करें।",
                    defaultName = "औरा ब्यूटी व स्पा",
                    defaultPhone = "+91 9844556677",
                    defaultAddress = "महिला एवं फ़ैमिली सैलून"
                ),
                StudioLanguage.SPANISH to LocalizedTemplateCopy(
                    badge = "BELLEZA Y SPA • -25% HOY",
                    title = "Renueva Tu Brillo y Estilo",
                    message = "Tratamientos faciales, peluquería y spa relajante. Reserva tu cita por WhatsApp.",
                    defaultName = "Aura Salón & Spa",
                    defaultPhone = "+34 644 556 677",
                    defaultAddress = "Reserva rápida con código QR"
                ),
                StudioLanguage.ARABIC to LocalizedTemplateCopy(
                    badge = "عناية وجمال • خصم 25%",
                    title = "تألّقي بإطلالة فاخرة وراحة متكاملة",
                    message = "خدمات الشعر والبشرة والسبا بأيدي خبيرات التجميل — احجزي موعدك الآن.",
                    defaultName = "صالون وسبا أورا",
                    defaultPhone = "+971 56 889 9001",
                    defaultAddress = "حجز سريع عبر واتساب"
                ),
                StudioLanguage.FRENCH to LocalizedTemplateCopy(
                    badge = "BEAUTÉ & SPA • -25% OFFRE",
                    title = "Éclat Naturel & Détente Absolue",
                    message = "Soins du visage, coiffure et rituels bien-être. Prenez rendez-vous en un clic !",
                    defaultName = "Aura Institut & Spa",
                    defaultPhone = "+33 6 33 44 55 66",
                    defaultAddress = "Sur rendez-vous • Carte cadeau"
                ),
                StudioLanguage.PORTUGUESE to LocalizedTemplateCopy(
                    badge = "BELEZA & SPA • 25% OFF",
                    title = "Realce Sua Beleza Natural",
                    message = "Cabelos, estética facial e dia de spa completo. Agende seu horário pelo WhatsApp!",
                    defaultName = "Aura Studio & Spa",
                    defaultPhone = "+55 11 93322 1100",
                    defaultAddress = "Atendimento Personalizado"
                ),
                StudioLanguage.INDONESIAN to LocalizedTemplateCopy(
                    badge = "PERAWATAN & SPA • DISKON 25%",
                    title = "Cantik Berseri & Relaksasi Mewah",
                    message = "Facial glowing, hair styling & paket spa relaksasi. Booking cepat via WhatsApp!",
                    defaultName = "Aura Salon & Spa",
                    defaultPhone = "+62 815 3344 5566",
                    defaultAddress = "Buka Setiap Hari • Booking Mudah"
                )
            )
        ),
        PosterTemplate(
            id = "global_new_year_gala",
            category = TemplateCategory.INVITATIONS,
            emoji = "🥂",
            defaultThemeId = "emerald_gold",
            defaultBackdrop = PosterBackdropStyle.FESTIVE_BANNER,
            defaultAspectRatio = PosterAspectRatio.BANNER,
            galleryTags = setOf(
                GalleryFilterCategory.GLOBAL,
                GalleryFilterCategory.FESTIVALS,
                GalleryFilterCategory.INVITATIONS,
                GalleryFilterCategory.BANNERS
            ),
            searchKeywords = "new year gala celebration party countdown rsvp event banner global",
            copies = mapOf(
                StudioLanguage.ENGLISH to LocalizedTemplateCopy(
                    badge = "SEASON'S CELEBRATION & GALA ✨",
                    title = "Cheers to Bright New Beginnings!",
                    message = "Join us for an unforgettable evening of music, dining & celebration. Scan QR to RSVP!",
                    defaultName = "Grand Horizon Events",
                    defaultPhone = "+1 555 909 2027",
                    defaultAddress = "Doors Open 7:30 PM • Formal Festive"
                ),
                StudioLanguage.HINDI to LocalizedTemplateCopy(
                    badge = "भव्य गाला व जश्न-ए-शाम ✨",
                    title = "नई शुरुआत और खुशियों का भव्य उत्सव!",
                    message = "संगीत, डिनर व परिवार संग यादगार शाम के लिए सादर आमंत्रण — RSVP के लिए QR स्कैन करें!",
                    defaultName = "ग्रैंड होराइज़न इवेंट्स",
                    defaultPhone = "+91 9811223344",
                    defaultAddress = "शाम 7:30 बजे से • सपरिवार पधारें"
                ),
                StudioLanguage.SPANISH to LocalizedTemplateCopy(
                    badge = "GALA DE CELEBRACIÓN ✨",
                    title = "¡Brindemos por un Nuevo Comienzo!",
                    message = "Música en vivo, cena especial y alegría compartida. Escanea el QR para confirmar asistencia.",
                    defaultName = "Eventos Gran Horizonte",
                    defaultPhone = "+34 699 887 766",
                    defaultAddress = "Inicio 20:00 h • Invitación VIP"
                ),
                StudioLanguage.ARABIC to LocalizedTemplateCopy(
                    badge = "حفل احتفالي خاص ✨",
                    title = "أجمل التهاني ببداية جديدة مشرقة!",
                    message = "يسعدنا حضوركم في أمسية مميزة مليئة بالبهجة والضيافة — امسح QR لتأكيد الحضور.",
                    defaultName = "غراند هورايزن للفعاليات",
                    defaultPhone = "+971 50 990 1122",
                    defaultAddress = "الساعة 7:30 مساءً • دعوة عامة وخاصة"
                ),
                StudioLanguage.FRENCH to LocalizedTemplateCopy(
                    badge = "SOIRÉE GALA & CÉLÉBRATION ✨",
                    title = "Célébrons Demain avec Éclat !",
                    message = "Musique, dîner festif et moments mémorables ensemble. Scannez le QR pour confirmer.",
                    defaultName = "Grand Horizon Événements",
                    defaultPhone = "+33 6 55 66 77 88",
                    defaultAddress = "Ouverture des portes à 19h30"
                ),
                StudioLanguage.PORTUGUESE to LocalizedTemplateCopy(
                    badge = "FESTA DE GALA & CELEBRAÇÃO ✨",
                    title = "Um Brinde a Novas Conquistas!",
                    message = "Música ao vivo, jantar especial e muita alegria. Escaneie o QR Code para confirmar!",
                    defaultName = "Grand Horizon Eventos",
                    defaultPhone = "+55 11 98899 0011",
                    defaultAddress = "A partir das 19h30 • Confirme RSVP"
                ),
                StudioLanguage.INDONESIAN to LocalizedTemplateCopy(
                    badge = "GALA PERAYAAN SPESIAL ✨",
                    title = "Rayakan Awal Baru yang Gemilang!",
                    message = "Nikmati malam penuh musik, hidangan istimewa & kebersamaan. Scan QR untuk konfirmasi hadir!",
                    defaultName = "Grand Horizon Events",
                    defaultPhone = "+62 812 8899 0011",
                    defaultAddress = "Mulai Pukul 19.30 WIB • RSVP Sekarang"
                )
            )
        )
    )
}
