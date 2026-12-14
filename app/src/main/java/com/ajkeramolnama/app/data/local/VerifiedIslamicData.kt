package com.ajkeramolnama.app.data.local

import com.ajkeramolnama.app.data.model.AdhkarItem
import com.ajkeramolnama.app.data.model.AsmaulHusnaItem
import com.ajkeramolnama.app.data.model.CityPreset
import com.ajkeramolnama.app.data.model.DuaCategory
import com.ajkeramolnama.app.data.model.DuaItem
import com.ajkeramolnama.app.data.model.HadithItem
import com.ajkeramolnama.app.data.model.IslamicArticle
import com.ajkeramolnama.app.data.model.RuqyahItem
import com.ajkeramolnama.app.data.model.UmrahStep

object VerifiedIslamicData {

    val BENGALI_SURAH_NAMES: Map<Int, String> = mapOf(
        1 to "আল-ফাতিহা", 2 to "আল-বাকারা", 3 to "আলে ইমরান", 4 to "আন-নিসা", 5 to "আল-মায়িদা",
        6 to "আল-আনআম", 7 to "আল-আরাফ", 8 to "আল-আনফাল", 9 to "আত-তাওবা", 10 to "ইউনুস",
        11 to "হুদ", 12 to "ইউসুফ", 13 to "আর-রাদ", 14 to "ইব্রাহিম", 15 to "আল-হিজর",
        16 to "আন-নাহল", 17 to "বনি ইসরাইল", 18 to "আল-কাহফ", 19 to "মারইয়াম", 20 to "ত্বহা",
        21 to "আল-আম্বিয়া", 22 to "আল-হাজ্জ", 23 to "আল-মুমিনুন", 24 to "আন-নূর", 25 to "আল-ফুরকান",
        26 to "আশ-শুয়ারা", 27 to "আন-নামল", 28 to "আল-কাসাস", 29 to "আল-আনকাবুত", 30 to "আর-রূম",
        31 to "লুকমান", 32 to "আস-সাজদা", 33 to "আল-আহযাব", 34 to "সাবা", 35 to "ফাতির",
        36 to "ইয়াসিন", 37 to "আস-সাফফাত", 38 to "সোয়াদ", 39 to "আয-যুমার", 40 to "আল-মুমিন",
        41 to "হা-মীম সাজদা", 42 to "আশ-শূরা", 43 to "আয-যুখরুফ", 44 to "আদ-দুখান", 45 to "আল-জাসিয়া",
        46 to "আল-আহকাফ", 47 to "মুহাম্মাদ", 48 to "আল-ফাতহ", 49 to "আল-হুজুরাত", 50 to "ক্বফ",
        51 to "আয-যারিয়াত", 52 to "আত-তূর", 53 to "আন-নাজম", 54 to "আল-কামার", 55 to "আর-রহমান",
        56 to "আল-ওয়াকিয়া", 57 to "আল-হাদিদ", 58 to "আল-মুজাদিলা", 59 to "আল-হাশর", 60 to "আল-মুমতাহিনা",
        61 to "আস-সাফ", 62 to "আল-জুমুআ", 63 to "আল-মুনাফিকুন", 64 to "আত-তাগাবুন", 65 to "আত-তালাক",
        66 to "আত-তাহরীম", 67 to "আল-মুলক", 68 to "আল-কলম", 69 to "আল-হাক্কা", 70 to "আল-মাআরিজ",
        71 to "নূহ", 72 to "আল-জিন", 73 to "আল-মুযযাম্মিল", 74 to "আল-মুদ্দাসসির", 75 to "আল-কিয়ামাহ",
        76 to "আদ-দাহর", 77 to "আল-মুরসালাত", 78 to "আন-নাবা", 79 to "আন-নাযিআত", 80 to "আবাসা",
        81 to "আত-তাকবীর", 82 to "আল-ইনফিতার", 83 to "আল-মুতাফফিফীন", 84 to "আল-ইনশিকাক", 85 to "আল-বুরূজ",
        86 to "আত-তারিক", 87 to "আল-আলা", 88 to "আল-গাশিয়া", 89 to "আল-ফাজর", 90 to "আল-বালাদ",
        91 to "আশ-শামস", 92 to "আল-লাইল", 93 to "আদ-দুহা", 94 to "আল-ইনশিরাহ", 95 to "আত-তীন",
        96 to "আল-আলাক", 97 to "আল-কদর", 98 to "আল-বাইয়্যিনাহ", 99 to "আয-যিলযাল", 100 to "আল-আদিয়াত",
        101 to "আল-কারিয়া", 102 to "আত-তাকাসুর", 103 to "আল-আসর", 104 to "আল-হুমাযাহ", 105 to "আল-ফীল",
        106 to "কুরাইশ", 107 to "আল-মাউন", 108 to "আল-কাউসার", 109 to "আল-কাফিরুন", 110 to "আন-নাসর",
        111 to "আল-লাহাব", 112 to "আল-ইখলাস", 113 to "আল-ফালাক", 114 to "আন-নাস"
    )

    val MANUAL_CITIES: List<CityPreset> = listOf(
        CityPreset("ঢাকা", "Dhaka", "বাংলাদেশ", 23.8103, 90.4125, 1),
        CityPreset("চট্টগ্রাম", "Chattogram", "বাংলাদেশ", 22.3569, 91.7832, 1),
        CityPreset("সিলেট", "Sylhet", "বাংলাদেশ", 24.8949, 91.8687, 1),
        CityPreset("রাজশাহী", "Rajshahi", "বাংলাদেশ", 24.3745, 88.6042, 1),
        CityPreset("খুলনা", "Khulna", "বাংলাদেশ", 22.8456, 89.5403, 1),
        CityPreset("বরিশাল", "Barishal", "বাংলাদেশ", 22.7010, 90.3535, 1),
        CityPreset("রংপুর", "Rangpur", "বাংলাদেশ", 25.7439, 89.2752, 1),
        CityPreset("ময়মনসিংহ", "Mymensingh", "বাংলাদেশ", 24.7471, 90.4203, 1),
        CityPreset("কুমিল্লা", "Cumilla", "বাংলাদেশ", 23.4607, 91.1809, 1),
        CityPreset("মক্কা", "Makkah", "সৌদি আরব", 21.4225, 39.8262, 4),
        CityPreset("মদিনা", "Madinah", "সৌদি আরব", 24.4672, 39.6111, 4),
        CityPreset("রিয়াদ", "Riyadh", "সৌদি আরব", 24.7136, 46.6753, 4),
        CityPreset("দুবাই", "Dubai", "সংযুক্ত আরব আমিরাত", 25.2048, 55.2708, 4),
        CityPreset("কুয়ালালামপুর", "Kuala Lumpur", "মালয়েশিয়া", 3.1390, 101.6869, 3),
        CityPreset("লন্ডন", "London", "যুক্তরাজ্য", 51.5072, -0.1276, 3),
        CityPreset("নিউ ইয়র্ক", "New York", "যুক্তরাষ্ট্র", 40.7128, -74.0060, 2)
    )

    val DHIKR_OPTIONS: List<Pair<String, String>> = listOf(
        "سُبْحَانَ اللَّهِ" to "সুবহানাল্লাহ",
        "الْحَمْدُ لِلَّهِ" to "আলহামদুলিল্লাহ",
        "اللَّهُ أَكْبَرُ" to "আল্লাহু আকবার",
        "أَسْتَغْفِرُ اللَّهَ" to "আস্তাগফিরুল্লাহ",
        "لَا إِلَٰهَ إِلَّا اللَّهُ" to "লা ইলাহা ইল্লাল্লাহ",
        "سُبْحَانَ اللَّهِ وَبِحَمْدِهِ" to "সুবহানাল্লাহি ওয়া বিহামদিহী"
    )

    val DUA_CATEGORIES: List<DuaCategory> = listOf(
        DuaCategory("salat", "সালাত-নামাজ", "Prayer (Salat)", "أدعية الصلاة"),
        DuaCategory("morning_evening", "সকাল-সন্ধ্যা", "Morning & Evening", "أذكار الصباح والمساء"),
        DuaCategory("sleep", "ঘুম", "Sleep & Waking", "أذكار النوم"),
        DuaCategory("food", "খাবার", "Food & Drink", "دعاء الطعام"),
        DuaCategory("ramadan", "রমজান", "Ramadan & Fasting", "أدعية رمضان"),
        DuaCategory("travel", "ভ্রমণ", "Travel", "دعاء السفر"),
        DuaCategory("illness", "অসুস্থতা", "Illness & Shifa", "دعاء المريض"),
        DuaCategory("forgiveness", "ক্ষমা প্রার্থনা", "Forgiveness", "الاستغفار"),
        DuaCategory("quranic", "কুরআনের দোয়া", "Quranic Duas", "أدعية قرآنية"),
        DuaCategory("daily", "দৈনন্দিন জীবন", "Daily Life", "أدعية يومية")
    )

    val DUAS: List<DuaItem> = listOf(
        DuaItem(
            id = "salat_1",
            categoryId = "salat",
            titleBn = "সানা (নামাজ শুরুর দোয়া)",
            titleEn = "Opening Supplication (Thana)",
            arabic = "سُبْحَانَكَ اللَّهُمَّ وَبِحَمْدِكَ، وَتَبَارَكَ اسْمُكَ، وَتَعَالَىٰ جَدُّكَ، وَلَا إِلَٰهَ غَيْرُكَ",
            bengaliPronunciation = "সুবহানাকাল্লাহুম্মা ওয়া বিহামদিকা, ওয়া তাবারাকাসমুকা, ওয়া তাআলা জাদ্দুকা, ওয়া লা ইলাহা গাইরুক।",
            bengaliMeaning = "হে আল্লাহ! আমি তোমার পবিত্রতা ও প্রশংসা ঘোষণা করছি। তোমার নাম বরকতময়, তোমার মর্যাদা সুউচ্চ এবং তুমি ছাড়া কোনো সত্য উপাস্য নেই।",
            englishMeaning = "Glory be to You, O Allah, and praise be to You. Blessed is Your name, exalted is Your majesty, and there is no deity worthy of worship except You.",
            reference = "সুনানে আবু দাউদ: ৭৭৫, তিরমিযী: ২৪৩"
        ),
        DuaItem(
            id = "salat_2",
            categoryId = "salat",
            titleBn = "তাশাহহুদ ও সালাম ফেরানোর আগে দোয়া",
            titleEn = "Dua Before Salam in Prayer",
            arabic = "اللَّهُمَّ أَعِنِّي عَلَىٰ ذِكْرِكَ، وَشُكْرِكَ، وَحُسْنِ عِبَادَتِكَ",
            bengaliPronunciation = "আল্লাহুম্মা আ-ইন্নী আলা যিকরিকা, ওয়া শুকরিকা, ওয়া হুসনি ইবাদাতিক।",
            bengaliMeaning = "হে আল্লাহ! তোমার জিকির করতে, তোমার শুকরিয়া আদায় করতে এবং সুন্দরভাবে তোমার ইবাদত করতে আমাকে সাহায্য কর।",
            englishMeaning = "O Allah, help me to remember You, to thank You, and to worship You in the best of manners.",
            reference = "সুনানে আবু দাউদ: ১৫২২, নাসাঈ: ১৩০৩"
        ),
        DuaItem(
            id = "morning_1",
            categoryId = "morning_evening",
            titleBn = "সকাল-সন্ধ্যার জিকির",
            titleEn = "Morning Remembrance",
            arabic = "أَصْبَحْنَا وَأَصْبَحَ الْمُلْكُ لِلَّهِ، وَالْحَمْدُ لِلَّهِ، لَا إِلَٰهَ إِلَّا اللَّهُ وَحْدَهُ لَا شَرِيكَ لَهُ",
            bengaliPronunciation = "আসবাহনা ওয়া আসবাহাল মুলকু লিল্লাহি, ওয়ালহামদু লিল্লাহি, লা ইলাহা ইল্লাল্লাহু ওয়াহদাহু লা শারীকা লাহু।",
            bengaliMeaning = "আমরা সকালে উপনীত হয়েছি এবং সমস্ত রাজত্ব আল্লাহরই জন্য, সমস্ত প্রশংসা আল্লাহর। আল্লাহ ছাড়া কোনো সত্য উপাস্য নেই, তিনি একক, তাঁর কোনো শরিক নেই।",
            englishMeaning = "We have reached the morning and at this very time all sovereignty belongs to Allah, and all praise is for Allah. None has the right to be worshipped except Allah alone.",
            reference = "সহীহ মুসলিম: ২৭২৩"
        ),
        DuaItem(
            id = "morning_2",
            categoryId = "morning_evening",
            titleBn = "সকাল-সন্ধ্যার সুরক্ষার দোয়া (৩ বার)",
            titleEn = "Morning & Evening Protection",
            arabic = "بِسْمِ اللَّهِ الَّذِي لَا يَضُرُّ مَعَ اسْمِهِ شَيْءٌ فِي الْأَرْضِ وَلَا فِي السَّمَاءِ وَهُوَ السَّمِيعُ الْعَلِيمُ",
            bengaliPronunciation = "বিসমিল্লাহিল্লাযী লা ইয়াদুররু মাআসমিহী শাইউন ফিল আরদি ওয়া লা ফিস-সামা-ই ওয়া হুওয়াস-সামীউল আলীম।",
            bengaliMeaning = "সেই আল্লাহর নামে (আশ্রয় চাই), যাঁর নামের বরকতে আসমান ও জমিনের কোনো কিছুই ক্ষতি করতে পারে না, আর তিনি সর্বশ্রোতা ও সর্বজ্ঞ।",
            englishMeaning = "In the name of Allah with whose name nothing is harmed on earth nor in the heavens, and He is The All-Hearing, The All-Knowing.",
            reference = "সুনানে আবু দাউদ: ৫০৮৮, তিরমিযী: ৩৩৮৮"
        ),
        DuaItem(
            id = "sleep_1",
            categoryId = "sleep",
            titleBn = "ঘুমানোর দোয়া",
            titleEn = "Before Sleeping",
            arabic = "بِاسْمِكَ اللَّهُمَّ أَمُوتُ وَأَحْيَا",
            bengaliPronunciation = "বিসমিকাল্লাহুম্মা আমূতু ওয়া আহ্‌ইয়া।",
            bengaliMeaning = "হে আল্লাহ! তোমারই নামে আমি মৃত্যুবরণ করি (ঘুমাই) এবং তোমারই নামে জীবিত হই (জেগে উঠি)।",
            englishMeaning = "In Your name, O Allah, I die and I live.",
            reference = "সহীহ বুখারী: ৬৩২৪"
        ),
        DuaItem(
            id = "sleep_2",
            categoryId = "sleep",
            titleBn = "ঘুম থেকে ওঠার দোয়া",
            titleEn = "Upon Waking Up",
            arabic = "الْحَمْدُ لِلَّهِ الَّذِي أَحْيَانَا بَعْدَ مَا أَمَاتَنَا وَإِلَيْهِ النُّشُورُ",
            bengaliPronunciation = "আলহামদু লিল্লাহিল্লাযী আহ্‌ইয়ানা বা’দা মা আমাতানা ওয়া ইলাইহিন নুশূর।",
            bengaliMeaning = "সমস্ত প্রশংসা সেই আল্লাহর জন্য, যিনি আমাদের নিদ্রার পর পুনরায় জাগ্রত করেছেন এবং তাঁরই দিকে প্রত্যাবর্তন।",
            englishMeaning = "All praise is for Allah who gave us life after having taken it from us and unto Him is the resurrection.",
            reference = "সহীহ বুখারী: ৬৩১২"
        ),
        DuaItem(
            id = "food_1",
            categoryId = "food",
            titleBn = "খাবার শুরুর দোয়া",
            titleEn = "Before Eating",
            arabic = "بِسْمِ اللَّهِ وَعَلَىٰ بَرَكَةِ اللَّهِ",
            bengaliPronunciation = "বিসমিল্লাহি ওয়া আলা বারাকাতিল্লাহ।",
            bengaliMeaning = "আল্লাহর নামে এবং আল্লাহর বরকতের ওপর আহার শুরু করছি।",
            englishMeaning = "In the name of Allah and with the blessings of Allah.",
            reference = "সহীহ বুখারী: ৫৩৭৬, আবু দাউদ: ৩৭৬৭"
        ),
        DuaItem(
            id = "food_2",
            categoryId = "food",
            titleBn = "খাবার শেষের দোয়া",
            titleEn = "After Eating",
            arabic = "الْحَمْدُ لِلَّهِ الَّذِي أَطْعَمَنِي هَٰذَا وَرَزَقَنِيهِ مِنْ غَيْرِ حَوْلٍ مِنِّي وَلَا قُوَّةٍ",
            bengaliPronunciation = "আলহামদু লিল্লাহিল্লাযী আতআমানী হাযা ওয়া রাযাক্বানীহি মিন গাইরি হাওলিন মিন্নী ওয়া লা ক্বুওয়্যাহ।",
            bengaliMeaning = "সমস্ত প্রশংসা সেই আল্লাহর, যিনি আমার কোনো সামর্থ্য ছাড়াই আমাকে এই খাবার খাইয়েছেন এবং রিজিক দান করেছেন।",
            englishMeaning = "All praise is due to Allah who fed me this and provided it for me without any might or power from myself.",
            reference = "সুনানে তিরমিযী: ৩৪৫৮, আবু দাউদ: ৪০২৩"
        ),
        DuaItem(
            id = "ramadan_1",
            categoryId = "ramadan",
            titleBn = "ইফতারের মাসনুন দোয়া",
            titleEn = "Dua for Breaking Fast (Iftar)",
            arabic = "ذَهَبَ الظَّمَأُ وَابْتَلَّتِ الْعُرُوقُ، وَثَبَتَ الْأَجْرُ إِنْ شَاءَ اللَّهُ",
            bengaliPronunciation = "যাহাবায-যামাউ ওয়াবতাল্লাতিল উরূকু, ওয়া ছাবাতাল আজরু ইনশাআল্লাহ।",
            bengaliMeaning = "পিপাসা দূর হয়েছে, শিরা-উপশিরা সিক্ত হয়েছে এবং ইনশাআল্লাহ সওয়াব নির্ধারিত হয়ে গেছে।",
            englishMeaning = "The thirst is gone, the veins are moistened, and the reward is confirmed, if Allah wills.",
            reference = "সুনানে আবু দাউদ: ২৩৫৭"
        ),
        DuaItem(
            id = "ramadan_2",
            categoryId = "ramadan",
            titleBn = "লাইলাতুল কদরের দোয়া",
            titleEn = "Dua for Laylatul Qadr",
            arabic = "اللَّهُمَّ إِنَّكَ عَفُوٌّ تُحِبُّ الْعَفْوَ فَاعْفُ عَنِّي",
            bengaliPronunciation = "আল্লাহুম্মা ইন্নাকা আফুউন তুহিব্বুল আফওয়া ফা'ফু আন্নী।",
            bengaliMeaning = "হে আল্লাহ! নিশ্চয়ই তুমি পরম ক্ষমাশীল, ক্ষমা করতে ভালোবাসো, অতএব আমাকে ক্ষমা করে দাও।",
            englishMeaning = "O Allah, You are Forgiving and love forgiveness, so forgive me.",
            reference = "সুনানে তিরমিযী: ৩৫১৩, ইবনে মাজাহ: ৩৮৫০"
        ),
        DuaItem(
            id = "travel_1",
            categoryId = "travel",
            titleBn = "সফর ও যানবাহনের দোয়া",
            titleEn = "Travel Supplication",
            arabic = "سُبْحَانَ الَّذِي سَخَّرَ لَنَا هَٰذَا وَمَا كُنَّا لَهُ مُقْرِنِينَ وَإِنَّا إِلَىٰ رَبِّنَا لَمُنْقَلِبُونَ",
            bengaliPronunciation = "সুবহানাল্লাযী সাখখারা লানা হাযা ওয়া মা কুন্না লাহু মুক্বরিনীন, ওয়া ইন্না ইলা রাব্বিনা লামুনক্বালিবূন।",
            bengaliMeaning = "পবিত্র মহান সেই সত্তা, যিনি আমাদের জন্য এটিকে বশীভূত করেছেন, এবং নিশ্চয়ই আমরা আমাদের রবের দিকেই ফিরে যাব।",
            englishMeaning = "Glory to Him who has subjected this to us, and we could never have it by our efforts. And verily, to Our Lord we shall return.",
            reference = "সূরা আয-যুখরুফ: ১৩-১৪, সহীহ মুসলিম: ১৩৪২"
        ),
        DuaItem(
            id = "illness_1",
            categoryId = "illness",
            titleBn = "রোগমুক্তি ও আরোগ্যের দোয়া",
            titleEn = "Dua for Healing (Shifa)",
            arabic = "أَذْهِبِ الْبَاسَ رَبَّ النَّاسِ، اشْفِ وَأَنْتَ الشَّافِي، لَا شِفَاءَ إِلَّا شِفَاؤُكَ، شِفَاءً لَا يُغَادِرُ سَقَمًا",
            bengaliPronunciation = "আযহিবিল বা'সা রাব্বান্নাস, ইশফি ওয়া আনতাশ-শাফী, লা শিফাআ ইল্লা শিফাউকা, শিফাআন লা ইউগাদিরু সাক্বামা।",
            bengaliMeaning = "হে মানুষের রব! কষ্ট দূর করে দিন, আরোগ্য দান করুন; আপনিই আরোগ্যদাতা। আপনার আরোগ্য ছাড়া কোনো আরোগ্য নেই—এমন আরোগ্য দিন যা কোনো রোগ বাকি রাখে না।",
            englishMeaning = "Remove the hardship, O Lord of mankind, and heal, for You are the Healer. There is no healing except Your healing—a healing that leaves behind no illness.",
            reference = "সহীহ বুখারী: ৫৭৪৩"
        ),
        DuaItem(
            id = "forgiveness_1",
            categoryId = "forgiveness",
            titleBn = "সাইয়্যেদুল ইস্তিগফার",
            titleEn = "Sayyidul Istighfar (Master Supplication for Forgiveness)",
            arabic = "اللَّهُمَّ أَنْتَ رَبِّي لَا إِلَٰهَ إِلَّا أَنْتَ، خَلَقْتَنِي وَأَنَا عَبْدُكَ، وَأَنَا عَلَىٰ عَهْدِكَ وَوَعْدِكَ مَا اسْتَطَعْتُ، أَعُوذُ بِكَ مِنْ شَرِّ مَا صَنَعْتُ، أَبُوءُ لَكَ بِنِعْمَتِكَ عَلَيَّ، وَأَبُوءُ بِذَنْبِي فَاغْفِرْ لِي فَإِنَّهُ لَا يَغْفِرُ الذُّنُوبَ إِلَّا أَنْتَ",
            bengaliPronunciation = "আল্লাহুম্মা আনতা রাব্বী লা ইলাহা ইল্লা আনতা, খালাক্বতানী ওয়া আনা আবদুকা, ওয়া আনা আলা আহদিকা ওয়া ওয়া’দিকা মাসতাত্বা’তু...",
            bengaliMeaning = "হে আল্লাহ! তুমিই আমার রব, তুমি ছাড়া কোনো উপাস্য নেই। তুমি আমাকে সৃষ্টি করেছ এবং আমি তোমার বান্দা। আমার গুনাহসমূহ ক্ষমা কর, কেননা তুমি ছাড়া গুনাহ ক্ষমা করার কেউ নেই।",
            englishMeaning = "O Allah, You are my Lord, none has the right to be worshipped except You. You created me and I am Your servant. Forgive me, for none forgives sins except You.",
            reference = "সহীহ বুখারী: ৬৩০৬"
        ),
        DuaItem(
            id = "quranic_1",
            categoryId = "quranic",
            titleBn = "দুনিয়া ও আখিরাতের কল্যাণের দোয়া",
            titleEn = "Good in Both Worlds",
            arabic = "رَبَّنَا آتِنَا فِي الدُّنْيَا حَسَنَةً وَفِي الْآخِرَةِ حَسَنَةً وَقِنَا عَذَابَ النَّارِ",
            bengaliPronunciation = "রাব্বানা আতিনা ফিদ্দুনিয়া হাসানাতান ওয়া ফিল আখিরাতি হাসানাতান ওয়া ক্বিনা আযাবান্নার।",
            bengaliMeaning = "হে আমাদের রব! আমাদের দুনিয়াতে কল্যাণ দান করুন এবং আখিরাতেও কল্যাণ দান করুন, আর আমাদের জাহান্নামের আজাব থেকে রক্ষা করুন।",
            englishMeaning = "Our Lord, give us in this world that which is good and in the Hereafter that which is good, and protect us from the punishment of the Fire.",
            reference = "সূরা আল-বাকারা: ২০১, সহীহ বুখারী: ৬৩৮৯"
        ),
        DuaItem(
            id = "quranic_2",
            categoryId = "quranic",
            titleBn = "পিতা-মাতার জন্য কুরআনিক দোয়া",
            titleEn = "Dua for Parents",
            arabic = "رَبِّ ارْحَمْهُمَا كَمَا رَبَّيَانِي صَغِيرًا",
            bengaliPronunciation = "রাব্বির হামহুমা কামা রাব্বাইয়ানী সাগীরা।",
            bengaliMeaning = "হে আমার রব! তাদের উভয়ের প্রতি দয়া করুন, যেভাবে শৈশবে তারা আমাকে লালন-পালন করেছেন।",
            englishMeaning = "My Lord, have mercy upon them as they brought me up when I was small.",
            reference = "সূরা আল-ইসরা (বনি ইসরাইল): ২৪"
        ),
        DuaItem(
            id = "daily_1",
            categoryId = "daily",
            titleBn = "ঘর থেকে বের হওয়ার দোয়া",
            titleEn = "Leaving Home",
            arabic = "بِسْمِ اللَّهِ، تَوَكَّلْتُ عَلَى اللَّهِ، وَلَا حَوْلَ وَلَا قُوَّةَ إِلَّا بِاللَّهِ",
            bengaliPronunciation = "বিসমিল্লাহি, তাওয়াক্কালতু আলাল্লাহি, ওয়া লা হাওলা ওয়া লা ক্বুওয়াতা ইল্লা বিল্লাহ।",
            bengaliMeaning = "আল্লাহর নামে বের হচ্ছি, আল্লাহর ওপরই ভরসা করলাম। আল্লাহর সাহায্য ছাড়া কোনো ক্ষমতা নেই।",
            englishMeaning = "In the name of Allah, I place my trust in Allah, and there is no might nor power except with Allah.",
            reference = "সুনানে আবু দাউদ: ৫০৯৫, তিরমিযী: ৩৪২৬"
        ),
        DuaItem(
            id = "daily_2",
            categoryId = "daily",
            titleBn = "হালাল রিজিক ও ঋণমুক্তির দোয়া",
            titleEn = "Halal Sustenance & Freedom from Debt",
            arabic = "اللَّهُمَّ اكْفِنِي بِحَلَالِكَ عَنْ حَرَامِكَ، وَأَغْنِنِي بِفَضْلِكَ عَمَّنْ سِوَاكَ",
            bengaliPronunciation = "আল্লাহুম্মাকফিনী বিহালালিকা আন হারামিকা, ওয়া আগনিনী বিফাদলিকা আম্মান সিওয়াক।",
            bengaliMeaning = "হে আল্লাহ! তোমার হালাল রিজিক দ্বারা হারাম থেকে আমাকে যথেষ্ট কর এবং তোমার অনুগ্রহে অন্যের মুখাপেক্ষিতা থেকে মুক্ত রাখ।",
            englishMeaning = "O Allah, suffice me with what You have made lawful against what You have made unlawful, and enrich me by Your bounty from needing anyone other than You.",
            reference = "সুনানে তিরমিযী: ৩৫৬৩"
        )
    )

    val MORNING_EVENING_ADHKAR: List<AdhkarItem> = listOf(
        AdhkarItem(
            id = "adhkar_1",
            period = "BOTH",
            titleBn = "আয়াতুল কুরসী",
            arabic = "اللَّهُ لَا إِلَٰهَ إِلَّا هُوَ الْحَيُّ الْقَيُّومُ ۚ لَا تَأْخُذُهُ سِنَةٌ وَلَا نَوْمٌ",
            pronunciationBn = "আল্লাহু লা ইলাহা ইল্লা হুওয়াল হাইয়্যুল ক্বাইয়্যূম...",
            meaningBn = "সকাল-সন্ধ্যায় একবার পাঠ করলে সারাদিন/সারারাত আল্লাহর পক্ষ থেকে সুরক্ষা লাভ হয়।",
            meaningEn = "Recite once in the morning and evening for Allah's continuous protection.",
            repeatTarget = 1,
            reference = "হাকিম: ১/৫৬২, সহীহ তারগীব: ৬৫৫"
        ),
        AdhkarItem(
            id = "adhkar_2",
            period = "BOTH",
            titleBn = "সকাল-সন্ধ্যার ৩ কুল (ইখলাস, ফালাক, নাস)",
            arabic = "قُلْ هُوَ اللَّهُ أَحَدٌ ۝ قُلْ أَعُوذُ بِرَبِّ الْفَلَقِ ۝ قُلْ أَعُوذُ بِرَبِّ النَّاسِ",
            pronunciationBn = "কুল হুওয়াল্লাহু আহাদ... ৩ বার করে প্রতিটি সূরা",
            meaningBn = "সকালে ও সন্ধ্যায় ৩ বার করে পাঠ করলে সকল অনিষ্ট থেকে যথেষ্ট হয়।",
            meaningEn = "Recite each of the three chapters 3 times morning and evening.",
            repeatTarget = 3,
            reference = "সুনানে আবু দাউদ: ৫০৮২, তিরমিযী: ৩৫৭৫"
        ),
        AdhkarItem(
            id = "adhkar_3",
            period = "BOTH",
            titleBn = "তাসবিহ: সুবহানাল্লাহি ওয়া বিহামদিহী",
            arabic = "سُبْحَانَ اللَّهِ وَبِحَمْدِهِ",
            pronunciationBn = "সুবহানাল্লাহি ওয়া বিহামদিহী",
            meaningBn = "সকাল-সন্ধ্যায় ১০০ বার পাঠ করলে গুনাহ মাফ হয় এবং মর্যাদা বৃদ্ধি পায়।",
            meaningEn = "Whoever says this 100 times in the morning and evening has their sins forgiven.",
            repeatTarget = 100,
            reference = "সহীহ মুসলিম: ২৬৯২"
        ),
        AdhkarItem(
            id = "adhkar_4",
            period = "BOTH",
            titleBn = "আল্লাহর প্রতি সন্তুষ্টির জিকির",
            arabic = "رَضِيتُ بِاللَّهِ رَبًّا، وَبِالْإِسْلَامِ دِينًا، وَبِمُحَمَّدٍ صَلَّى اللَّهُ عَلَيْهِ وَسَلَّمَ نَبِيًّا",
            pronunciationBn = "রাদীতু বিল্লাহি রাব্বাও, ওয়া বিল ইসলামী দ্বীনাও, ওয়া বিমুহাম্মাদিন (সা.) নাবিয়্যা।",
            meaningBn = "সকাল-সন্ধ্যায় ৩ বার পাঠ করলে কিয়ামতের দিন আল্লাহ তাকে সন্তুষ্ট করবেন।",
            meaningEn = "Recite 3 times morning and evening; Allah will please the believer on the Day of Judgment.",
            repeatTarget = 3,
            reference = "আবু দাউদ: ৫০৭২, তিরমিযী: ৩৩৮৯"
        )
    )

    val ASMAUL_HUSNA: List<AsmaulHusnaItem> = listOf(
        AsmaulHusnaItem(1, "الرَّحْمَنُ", "আর-রহমান", "পরম দয়ালু", "The Most Compassionate"),
        AsmaulHusnaItem(2, "الرَّحِيمُ", "আর-রহীম", "অতিশয় মেহেরবান", "The Most Merciful"),
        AsmaulHusnaItem(3, "الْمَلِكُ", "আল-মালিক", "সর্বময় অধিপতি", "The Absolute Sovereign"),
        AsmaulHusnaItem(4, "الْقُدُّوسُ", "আল-ক্বুদ্দুস", "মহাপবিত্র", "The Pure One"),
        AsmaulHusnaItem(5, "السَّلَامُ", "আস-সালাম", "শান্তি ও নিরাপত্তাদাতা", "The Source of Peace"),
        AsmaulHusnaItem(6, "الْمُؤْمِنُ", "আল-মুমিন", "নিরাপত্তা বিধানকারী", "The Granter of Security"),
        AsmaulHusnaItem(7, "الْمُهَيْمِنُ", "আল-মুহাইমিন", "রক্ষণাবেক্ষণকারী", "The Guardian"),
        AsmaulHusnaItem(8, "الْعَزِيزُ", "আল-আযীয", "মহা পরাক্রমশালী", "The Almighty"),
        AsmaulHusnaItem(9, "الْجَبَّارُ", "আল-জাব্বার", "মহাপ্রতাপশালী", "The Compeller"),
        AsmaulHusnaItem(10, "الْمُتَكَبِّرُ", "আল-মুতাকাব্বির", "সর্বশ্রেষ্ঠ ও গৌরবান্বিত", "The Supreme"),
        AsmaulHusnaItem(11, "الْخَالِقُ", "আল-খালিক্ব", "সৃষ্টিকর্তা", "The Creator"),
        AsmaulHusnaItem(12, "الْبَارِئُ", "আল-বারী", "উদ্ভাবনকারী", "The Evolver"),
        AsmaulHusnaItem(13, "الْمُصَوِّرُ", "আল-মুসাওয়্যির", "আকৃতি দানকারী", "The Fashioner"),
        AsmaulHusnaItem(14, "الْغَفَّارُ", "আল-গাফফার", "পরম ক্ষমাশীল", "The All-Forgiving"),
        AsmaulHusnaItem(15, "الْقَهَّارُ", "আল-ক্বাহহার", "সর্ববিজয়ী মহাশক্তিধর", "The Subduer"),
        AsmaulHusnaItem(16, "الْوَهَّابُ", "আল-ওয়াহহাব", "মহাদানশীল", "The Supreme Bestower"),
        AsmaulHusnaItem(17, "الرَّزَّاقُ", "আর-রাযযাক্ব", "রিজিকদাতা", "The Provider"),
        AsmaulHusnaItem(18, "الْفَتَّاحُ", "আল-ফাত্তাহ", "কল্যাণের দ্বার উন্মোচনকারী", "The Opener"),
        AsmaulHusnaItem(19, "الْعَلِيمُ", "আল-আলীম", "সর্বজ্ঞ", "The All-Knowing"),
        AsmaulHusnaItem(20, "الْقَابِضُ", "আল-ক্বাবিদ", "সংকোচনকারী", "The Withholder"),
        AsmaulHusnaItem(21, "الْبَاسِطُ", "আল-বাসিত", "সম্প্রসারণকারী", "The Extender"),
        AsmaulHusnaItem(22, "الْخَافِضُ", "আল-খাফিদ", "অবনতকারী", "The Reducer"),
        AsmaulHusnaItem(23, "الرَّافِعُ", "আর-রাফি", "উন্নতকারী", "The Exalter"),
        AsmaulHusnaItem(24, "الْمُعِزُّ", "আল-মুইযযু", "সম্মানদানকারী", "The Honourer"),
        AsmaulHusnaItem(25, "الْمُذِلُّ", "আল-মুযিল্লু", "লাঞ্ছনাকারী", "The Dishonourer"),
        AsmaulHusnaItem(26, "السَّمِيعُ", "আস-সামী", "সর্বশ্রোতা", "The All-Hearing"),
        AsmaulHusnaItem(27, "الْبَصِيرُ", "আল-বাসীর", "সর্বদ্রষ্টা", "The All-Seeing"),
        AsmaulHusnaItem(28, "الْحَكَمُ", "আল-হাকাম", "চূড়ান্ত বিচারক", "The Impartial Judge"),
        AsmaulHusnaItem(29, "الْعَدْلُ", "আল-আদল", "পরম ন্যায়পরায়ণ", "The Utterly Just"),
        AsmaulHusnaItem(30, "اللَّطِيفُ", "আল-লাতীফ", "সূক্ষ্মদর্শী ও পরম স্নেহশীল", "The Subtle One"),
        AsmaulHusnaItem(31, "الْخَبِيرُ", "আল-খাবীর", "সর্ববিষয়ে অবহিত", "The All-Aware"),
        AsmaulHusnaItem(32, "الْحَلِيمُ", "আল-হালীম", "পরম সহনশীল", "The Most Forbearing"),
        AsmaulHusnaItem(33, "الْعَظِيمُ", "আল-আযীম", "মহান ও সুমহান", "The Magnificent"),
        AsmaulHusnaItem(34, "الْغَفُورُ", "আল-গাফূর", "অতিশয় ক্ষমাশীল", "The Great Forgiver"),
        AsmaulHusnaItem(35, "الشَّكُورُ", "আশ-শাকূর", "গুণগ্রাহী ও প্রতিদানদাতা", "The Most Appreciative"),
        AsmaulHusnaItem(36, "الْعَلِيُّ", "আল-আলী", "সর্বোচ্চ ও সুউচ্চ", "The Most High"),
        AsmaulHusnaItem(37, "الْكَبِيرُ", "আল-কাবীর", "সুমহান ও সর্ববৃহৎ", "The Most Great"),
        AsmaulHusnaItem(38, "الْحَفِيظُ", "আল-হাফীয", "মহা রক্ষাকারী", "The Preserver"),
        AsmaulHusnaItem(39, "المُقيِت", "আল-মুক্বীত", "রিজিক ও শক্তিদাতা", "The Sustainer"),
        AsmaulHusnaItem(40, "الْحَسِيبُ", "আল-হাসীব", "হিসাব গ্রহণকারী", "The Reckoner"),
        AsmaulHusnaItem(41, "الْجَلِيلُ", "আল-জালীল", "মহিমান্বিত", "The Majestic"),
        AsmaulHusnaItem(42, "الْكَرِيمُ", "আল-কারীম", "পরম দাতা ও সম্মানিত", "The Most Generous"),
        AsmaulHusnaItem(43, "الرَّقِيبُ", "আর-রাক্বীব", "সতত পর্যবেক্ষক", "The Watchful"),
        AsmaulHusnaItem(44, "الْمُجِيبُ", "আল-মুজীব", "দোয়া কবুলকারী", "The Responsive One"),
        AsmaulHusnaItem(45, "الْوَاسِعُ", "আল-ওয়াসি", "সর্বব্যাপী ও প্রাচুর্যময়", "The All-Encompassing"),
        AsmaulHusnaItem(46, "الْحَكِيمُ", "আল-হাকীম", "পরম প্রজ্ঞাময়", "The All-Wise"),
        AsmaulHusnaItem(47, "الْوَدُودُ", "আল-ওয়াদূদ", "পরম প্রেমময়", "The Most Loving"),
        AsmaulHusnaItem(48, "الْمَجِيدُ", "আল-মাজীদ", "সর্বশ্রেষ্ঠ গৌরবময়", "The Glorious"),
        AsmaulHusnaItem(49, "الْبَاعِثُ", "আল-বাঈছ", "পুনরুত্থানকারী", "The Resurrector"),
        AsmaulHusnaItem(50, "الشَّهِيدُ", "আশ-শাহীদ", "সর্বদর্শী সাক্ষী", "The All-Witnessing"),
        AsmaulHusnaItem(51, "الْحَقُّ", "আল-হাক্ব", "চিরসত্য", "The Absolute Truth"),
        AsmaulHusnaItem(52, "الْوَكِيلُ", "আল-ওয়াকীল", "পরম কর্মবিধায়ক", "The Trustee"),
        AsmaulHusnaItem(53, "الْقَوِيُّ", "আল-ক্বাওয়ী", "সর্বশক্তিমান", "The All-Strong"),
        AsmaulHusnaItem(54, "الْمَتِينُ", "আল-মাতীন", "সুদৃঢ় ও অটল", "The Firm One"),
        AsmaulHusnaItem(55, "الْوَلِيُّ", "আল-ওয়ালী", "অভিভাবক ও সাহায্যকারী", "The Protecting Associate"),
        AsmaulHusnaItem(56, "الْحَمِيدُ", "আল-হামীদ", "সর্বপ্রশংসিত", "The Praiseworthy"),
        AsmaulHusnaItem(57, "الْمُحْصِي", "আল-মুহসী", "সকল কিছুর হিসাবকারী", "The All-Enumerating"),
        AsmaulHusnaItem(58, "الْمُبْدِئُ", "আল-মুবদী", "আদি সৃষ্টিকর্তা", "The Originator"),
        AsmaulHusnaItem(59, "الْمُعِيدُ", "আল-মুঈদ", "পুনরায় সৃষ্টিকর্তা", "The Restorer"),
        AsmaulHusnaItem(60, "الْمُحْيِي", "আল-মুহয়ী", "জীবনদানকারী", "The Giver of Life"),
        AsmaulHusnaItem(61, "اَلْمُمِيتُ", "আল-মুমীত", "মৃত্যুদানকারী", "The Bringer of Death"),
        AsmaulHusnaItem(62, "الْحَيُّ", "আল-হাইয়্যু", "চিরঞ্জীব", "The Ever-Living"),
        AsmaulHusnaItem(63, "الْقَيُّومُ", "আল-ক্বাইয়্যূম", "চিরস্থায়ী ও ধারক", "The Sustainer of All"),
        AsmaulHusnaItem(64, "الْوَاجِدُ", "আল-ওয়াজিদ", "অভাবমুক্ত ও সর্বপ্রাপ্ত", "The Perceiver"),
        AsmaulHusnaItem(65, "الْمَاجِدُ", "আল-মাজিদ", "মহান মর্যাদাবান", "The Illustrious"),
        AsmaulHusnaItem(66, "الْواحِدُ", "আল-ওয়াহিদ", "একক", "The One"),
        AsmaulHusnaItem(67, "اَلاَحَدُ", "আল-আহাদ", "অদ্বিতীয় এক", "The Unique"),
        AsmaulHusnaItem(68, "الصَّمَدُ", "আস-সামাদ", "অমুখাপেক্ষী", "The Eternal Refuge"),
        AsmaulHusnaItem(69, "الْقَادِرُ", "আল-ক্বাদির", "সর্বশক্তিমান", "The Omnipotent"),
        AsmaulHusnaItem(70, "الْمُقْتَدِرُ", "আল-মুক্বতাদির", "নিরঙ্কুশ ক্ষমতাবান", "The Creator of All Power"),
        AsmaulHusnaItem(71, "الْمُقَدِّمُ", "আল-মুক্বাদ্দিম", "অগ্রগামীকারী", "The Expediter"),
        AsmaulHusnaItem(72, "الْمُؤَخِّرُ", "আল-মুআখখির", "পশ্চাৎগামীকারী", "The Delayer"),
        AsmaulHusnaItem(73, "الأوَّلُ", "আল-আউয়াল", "সর্বপ্রথম ও অনাদি", "The First"),
        AsmaulHusnaItem(74, "الآخِرُ", "আল-আখির", "সর্বশেষ ও অনন্ত", "The Last"),
        AsmaulHusnaItem(75, "الظَّاهِرُ", "আয-যাহির", "সুস্পষ্ট ও প্রকাশমান", "The Manifest"),
        AsmaulHusnaItem(76, "الْبَاطِنُ", "আল-বাতিন", "অদৃশ্য ও গুপ্ত", "The Hidden One"),
        AsmaulHusnaItem(77, "الْوَالِي", "আল-ওয়ালী", "সর্বময় শাসক", "The Governor"),
        AsmaulHusnaItem(78, "الْمُتَعَالِي", "আল-মুতাআলী", "সর্বোচ্চ মর্যাদাসম্পন্ন", "The Self Exalted"),
        AsmaulHusnaItem(79, "الْبَرُّ", "আল-বাররু", "পরম কল্যাণময়", "The Source of Goodness"),
        AsmaulHusnaItem(80, "التَّوَابُ", "আত-তাওয়াব", "তাওবা কবুলকারী", "The Ever-Pardoning"),
        AsmaulHusnaItem(81, "الْمُنْتَقِمُ", "আল-মুনতাক্বিম", "প্রতিশোধ গ্রহণকারী", "The Avenger"),
        AsmaulHusnaItem(82, "العَفُوُّ", "আল-আফুউ", "ক্ষমাকারী ও মার্জনাকারী", "The Pardoner"),
        AsmaulHusnaItem(83, "الرَّؤُوفُ", "আর-রাঊফ", "অতিশয় স্নেহশীল", "The Most Kind"),
        AsmaulHusnaItem(84, "مَالِكُ الْمُلْكِ", "মালিকুল মুলক", "সকল রাজত্বের মালিক", "Master of the Kingdom"),
        AsmaulHusnaItem(85, "ذُو الْجَلَالِ وَالإكْرَامِ", "যুল-জালালি ওয়াল-ইকরাম", "মহিমা ও সম্মানের অধিকারী", "Possessor of Glory and Honour"),
        AsmaulHusnaItem(86, "الْمُقْسِطُ", "আল-মুক্বসিত", "ন্যায়বিচার প্রতিষ্ঠাকারী", "The Equitable"),
        AsmaulHusnaItem(87, "الْجَامِعُ", "আল-জামি", "একত্রকারী", "The Gatherer"),
        AsmaulHusnaItem(88, "الْغَنِيُّ", "আল-গানীয়্যু", "সর্বসম্পদের অধিকারী ও অমুখাপেক্ষী", "The Self-Sufficient"),
        AsmaulHusnaItem(89, "الْمُغْنِي", "আল-মুগনী", "অভাব মোচনকারী", "The Enricher"),
        AsmaulHusnaItem(90, "اَلْمَانِعُ", "আল-মানি", "অকল্যাণ প্রতিরোধকারী", "The Withholder"),
        AsmaulHusnaItem(91, "الضَّارَّ", "আদ-দাররু", "ক্ষতিসাধনকারী", "The Distresser"),
        AsmaulHusnaItem(92, "النَّافِعُ", "আন-নাফি", "কল্যাণদানকারী", "The Propitious"),
        AsmaulHusnaItem(93, "النُّورُ", "আন-নূর", "পরম জ্যোতির্ময়", "The Light"),
        AsmaulHusnaItem(94, "الْهَادِي", "আল-হাদী", "পথপ্রদর্শক", "The Guide"),
        AsmaulHusnaItem(95, "الْبَدِيعُ", "আল-বাদী", "অনুপম স্রষ্টা", "The Incomparable Originator"),
        AsmaulHusnaItem(96, "الْبَاقِي", "আল-বাক্বী", "চিরস্থায়ী", "The Everlasting"),
        AsmaulHusnaItem(97, "الْوَارِثُ", "আল-ওয়ারিছ", "চূড়ান্ত উত্তরাধিকারী", "The Inheritor"),
        AsmaulHusnaItem(98, "الرَّشِيدُ", "আর-রাশীদ", "সঠিক পথনির্দেশক", "The Guide to the Right Path"),
        AsmaulHusnaItem(99, "الصَّبُورُ", "আস-সাবূর", "পরম ধৈর্যশীল", "The Patient")
    )

    val HADITHS: List<HadithItem> = listOf(
        HadithItem(
            id = "h1",
            titleBn = "নিয়তের বিশুদ্ধতা",
            arabic = "إِنَّمَا الأَعْمَالُ بِالنِّيَّاتِ، وَإِنَّمَا لِكُلِّ امْرِئٍ مَا نَوَى",
            bengaliText = "সকল আমল নিয়তের ওপর নির্ভরশীল, এবং প্রত্যেক ব্যক্তি তা-ই পাবে যা সে নিয়ত করবে।",
            englishText = "Actions are judged by intentions, and every person will get what they intended.",
            source = "সহীহ বুখারী: ১, সহীহ মুসলিম: ১৯০৭"
        ),
        HadithItem(
            id = "h2",
            titleBn = "দুটি সহজ কিন্তু ভারী জিকির",
            arabic = "كَلِمَتَانِ خَفِيفَتَانِ عَلَى اللِّسَانِ، ثَقِيلَتَانِ فِي الْمِيزَانِ، حَبِيبَتَانِ إِلَى الرَّحْمَنِ: سُبْحَانَ اللَّهِ وَبِحَمْدِهِ، سُبْحَانَ اللَّهِ الْعَظِيمِ",
            bengaliText = "দুটি বাক্য যা উচ্চারণে খুব সহজ, কিন্তু মীযানের পাল্লায় অত্যন্ত ভারী এবং রহমানের নিকট অতি প্রিয়: সুবহানাল্লাহি ওয়া বিহামদিহী, সুবহানাল্লাহিল আযীম।",
            englishText = "Two words are light on the tongue, heavy on the Scale, and beloved to the Most Merciful: SubhanAllahi wa bihamdihi, SubhanAllahil-Azim.",
            source = "সহীহ বুখারী: ৬৪০৬, সহীহ মুসলিম: ২৬৯৪"
        ),
        HadithItem(
            id = "h3",
            titleBn = "সর্বোত্তম ব্যক্তি",
            arabic = "خَيْرُكُمْ مَنْ تَعَلَّمَ الْقُرْآنَ وَعَلَّمَهُ",
            bengaliText = "তোমাদের মধ্যে সর্বোত্তম সেই ব্যক্তি, যে নিজে কুরআন শেখে এবং অন্যকে তা শিক্ষা দেয়।",
            englishText = "The best among you are those who learn the Quran and teach it.",
            source = "সহীহ বুখারী: ৫০২৭"
        ),
        HadithItem(
            id = "h4",
            titleBn = "ধারাবাহিক আমলের মর্যাদা",
            arabic = "أَحَبُّ الأَعْمَالِ إِلَى اللَّهِ أَدْوَمُهَا وَإِنْ قَلَّ",
            bengaliText = "আল্লাহর নিকট সর্বাধিক প্রিয় আমল হলো যা নিয়মিত করা হয়, যদিও তা পরিমাণে কম হয়।",
            englishText = "The most beloved deeds to Allah are those done consistently, even if they are small.",
            source = "সহীহ বুখারী: ৬৪৬৪, সহীহ মুসলিম: ৭৮২"
        ),
        HadithItem(
            id = "h5",
            titleBn = "রোজাদারের দুটি আনন্দ",
            arabic = "لِلصَّائِمِ فَرْحَتَانِ: فَرْحَةٌ عِنْدَ فِطْرِهِ، وَفَرْحَةٌ عِنْدَ لِقَاءِ رَبِّهِ",
            bengaliText = "রোজাদারের জন্য দুটি আনন্দ রয়েছে: একটি ইফতারের সময়, আর অপরটি তার রবের সাথে সাক্ষাতের সময়।",
            englishText = "There are two pleasures for the fasting person: one when breaking the fast, and one when meeting their Lord.",
            source = "সহীহ বুখারী: ১৯০৪, সহীহ মুসলিম: ১১৫১"
        )
    )

    val RUQYAH_ITEMS: List<RuqyahItem> = listOf(
        RuqyahItem(
            id = "r1",
            titleBn = "সূরা ফাতিহা (শিফা ও রুকইয়াহ)",
            arabic = "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ ۝ الْحَمْدُ لِلَّهِ رَبِّ الْعَالَمِينَ ۝ الرَّحْمَٰنِ الرَّحِيمِ ۝ مَالِكِ يَوْمِ الدِّينِ",
            instructionBn = "পূর্ণ সূরা ফাতিহা পাঠ করে রোগীর ওপর বা পানিতে ফুঁ দেওয়া সুন্নাহসম্মত রুকইয়াহ।",
            source = "সহীহ বুখারী: ৫৭৩৬"
        ),
        RuqyahItem(
            id = "r2",
            titleBn = "আয়াতুল কুরসী (নিরাপত্তা ও সুরক্ষা)",
            arabic = "اللَّهُ لَا إِلَٰهَ إِلَّا هُوَ الْحَيُّ الْقَيُّومُ ۚ لَا تَأْخُذُهُ سِنَةٌ وَلَا نَوْمٌ",
            instructionBn = "ঘুমানোর আগে ও প্রতি ফরজ নামাজের পর আয়াতুল কুরসী পাঠ করলে আল্লাহর পক্ষ থেকে রক্ষক নিযুক্ত থাকে।",
            source = "সহীহ বুখারী: ২৩১১"
        ),
        RuqyahItem(
            id = "r3",
            titleBn = "তিন কুল (ইখলাস, ফালাক, নাস)",
            arabic = "قُلْ هُوَ اللَّهُ أَحَدٌ ۝ قُلْ أَعُوذُ بِرَبِّ الْفَلَقِ ۝ قُلْ أَعُوذُ بِرَبِّ النَّاسِ",
            instructionBn = "সকাল-সন্ধ্যা ও ঘুমানোর আগে তিনবার করে পড়ে হাতে ফুঁ দিয়ে সারা শরীরে বুলিয়ে দেওয়া সুন্নাত।",
            source = "সহীহ বুখারী: ৫০১৭, আবু দাউদ: ৫০৮২"
        ),
        RuqyahItem(
            id = "r4",
            titleBn = "রোগমুক্তির মাসনুন দোয়া",
            arabic = "أَذْهِبِ الْبَاسَ رَبَّ النَّاسِ، اشْفِ وَأَنْتَ الشَّافِي، لَا شِفَاءَ إِلَّا شِفَاؤُكَ",
            instructionBn = "অসুস্থ স্থানে ডান হাত বুলিয়ে এই দোয়া পাঠ করা সুন্নাত।",
            source = "সহীহ বুখারী: ৫৭৪৩"
        )
    )

    val UMRAH_STEPS: List<UmrahStep> = listOf(
        UmrahStep("u1", "১. ইহরাম ও নিয়ত", "1. Ihram & Niyyah", "মীকাত অতিক্রমের আগে গোসল করে ইহরামের কাপড় পরিধান করে তালবিয়া পাঠ।"),
        UmrahStep("u2", "২. তাওয়াফ (৭ চক্কর)", "2. Tawaf (7 Circuits)", "হাজরে আসওয়াদ থেকে শুরু করে কাবা শরীফ বাম দিকে রেখে ৭ বার তাওয়াফ সম্পন্ন করা।"),
        UmrahStep("u3", "৩. মাকামে ইব্রাহিমে ২ রাকাত সালাত", "3. Prayer at Maqam Ibrahim", "তাওয়াফ শেষে মাকামে ইব্রাহিমের পেছনে ২ রাকাত নামাজ আদায় ও জমজম পানি পান।"),
        UmrahStep("u4", "৪. সাফা ও মারওয়া সাঈ (৭ চক্কর)", "4. Sa'i between Safa & Marwah", "সাফা থেকে শুরু করে মারওয়া পর্যন্ত ৭ বার চলাচল সম্পন্ন করা।"),
        UmrahStep("u5", "৫. হলক বা কসর", "5. Halq or Taqsir", "মাথা মুণ্ডন বা চুল ছোট করার মাধ্যমে উমরাহ সম্পন্ন করে হালাল হওয়া।")
    )

    val ARTICLES: List<IslamicArticle> = listOf(
        IslamicArticle(
            id = "quran_learning",
            categoryBn = "কুরআন শিক্ষা",
            titleBn = "সহজে তাজবিদসহ কুরআন তিলাওয়াত চর্চার ৫টি কৌশল",
            summaryBn = "প্রতিদিন মাত্র ১৫ মিনিট সময় দিয়ে শুদ্ধ মাখরাজ ও তাজবিদ আয়ত্ত করার কার্যকর গাইডলাইন।",
            bodyBn = "১. প্রতিদিন নির্দিষ্ট একটি সময় (যেমন ফজরের পর) কুরআনের জন্য নির্ধারণ করুন।\n২. মাখরাজ ও সিফাত অনুযায়ী উচ্চারণ শিখতে একজন অভিজ্ঞ কারির তিলাওয়াত মনোযোগ দিয়ে শুনুন।\n৩. ছোট সূরা ও আমপারা দিয়ে অনুশীলন শুরু করে ধীরে ধীরে বড় সূরায় যান।\n৪. অর্থসহ পড়লে কুরআনের সাথে হৃদয়ের সম্পর্ক গভীর হয়।\n৫. ধারাবাহিকতা বজায় রাখুন—অল্প হলেও প্রতিদিন পড়ুন।",
            readMinutes = 4
        ),
        IslamicArticle(
            id = "ramadan_diet",
            categoryBn = "রমজানের খাদ্যাভ্যাস",
            titleBn = "সাহরি ও ইফতারে সুস্থ ও ইবাদতমুখর থাকার সুন্নাহসম্মত খাদ্যাভ্যাস",
            summaryBn = "অতিরিক্ত ভাজাপোড়া এড়িয়ে খেজুর, পানি এবং সুষম পুষ্টিকর খাবারের মাধ্যমে সুস্থতা বজায় রাখুন।",
            bodyBn = "১. খেজুর ও বিশুদ্ধ পানি দিয়ে ইফতার শুরু করা সুন্নাহ এবং তাৎক্ষণিক শক্তি দেয়।\n২. সাহরিতে জটিল শর্করা (লাল চাল, ওটস, রুটি) ও প্রোটিন রাখুন যাতে সারাদিন শক্তি থাকে।\n৩. ইফতার থেকে সাহরি পর্যন্ত পর্যাপ্ত পানি পান করুন।\n৪. অতিরিক্ত তেল-চর্বি ও চিনিযুক্ত খাবার তারাবিহ ও তাহাজ্জুদে অলসতা সৃষ্টি করে—তাই পরিমিত আহার করুন।",
            readMinutes = 3
        ),
        IslamicArticle(
            id = "islamic_article",
            categoryBn = "ইসলামিক আর্টিকেল",
            titleBn = "সময়ের বরকত ও দৈনন্দিন রুটিনে আমলের ভারসাম্য",
            summaryBn = "পাঁচ ওয়াক্ত সালাতের চারপাশে আপনার দৈনন্দিন কাজ সাজালে কীভাবে জীবনে শৃঙ্খলা ও বরকত আসে।",
            bodyBn = "ইসলামের প্রতিটি ইবাদত সময়ের সাথে সুনির্দিষ্টভাবে বাঁধা। ফজর দিয়ে দিন শুরু করলে মানুষ মানসিক প্রশান্তি ও কর্মউদ্দীপনা পায়। ঘড়ি ও নামাজের ওয়াক্তকে কেন্দ্র করে কাজ, পড়াশোনা ও বিশ্রাম সাজিয়ে নিন।",
            readMinutes = 5
        ),
        IslamicArticle(
            id = "masnun_amol",
            categoryBn = "মাসনুন আমল",
            titleBn = "প্রতিদিনের ১০টি সহজ মাসনুন আমল যা সওয়াব বহুগুণ বাড়িয়ে দেয়",
            summaryBn = "অযু, সালাম, মিসওয়াক, সকাল-সন্ধ্যার জিকির এবং পিতা-মাতার খেদমতের ফজিলত।",
            bodyBn = "১. সালামের প্রসার করা।\n২. প্রতিটি ভালো কাজ বিসমিল্লাহ বলে শুরু করা।\n৩. প্রতি নামাজের পর তাসবিহে ফাতেমী (৩৩+৩৩+৩৪) পাঠ করা।\n৪. ঘুমানোর আগে অযু করে আয়াতুল কুরসী ও তিন কুল পড়া।\n৫. দৈনিক অন্তত ১০০ বার ইস্তিগফার ও দরুদ শরীফ পাঠ করা।",
            readMinutes = 4
        ),
        IslamicArticle(
            id = "masala",
            categoryBn = "মাসআলা",
            titleBn = "নামাজ ও যাকাতের জরুরি কিছু দৈনন্দিন মাসআলা",
            summaryBn = "কাজা নামাজ আদায়ের নিয়ম, মুসাফিরের কসর এবং যাকাত ফরজ হওয়ার নিসাব সম্পর্কে মৌলিক জ্ঞান।",
            bodyBn = "১. ছুটে যাওয়া ফরজ ও বিতর নামাজের কাজা আদায় করা ওয়াজিব।\n২. ৭.৫ ভরি স্বর্ণ অথবা ৫২.৫ ভরি রৌপ্য বা এর সমপরিমাণ নগদ অর্থের ওপর এক বছর অতিক্রম করলে ২.৫% যাকাত ফরজ হয়।\n৩. শরঈ সফরে ৪ রাকাত ফরজ নামাজ ২ রাকাত কসর পড়তে হয়।",
            readMinutes = 5
        ),
        IslamicArticle(
            id = "common_mistakes",
            categoryBn = "প্রচলিত ভুল",
            titleBn = "ইবাদত ও দৈনন্দিন জীবনে আমাদের প্রচলিত কিছু ভুল ও তার সংশোধন",
            summaryBn = "তাড়াহুড়ো করে নামাজ পড়া, মুখে নিয়ত বলার বাধ্যবাধকতা ভাবা এবং জুমার দিনের আদব ভুলে যাওয়া।",
            bodyBn = "১. রুকু ও সিজদায় স্থিরতা (তুম'আনীনা) বজায় না রাখা—এটি নামাজের ওয়াজিব নষ্ট করে।\n২. নিয়ত হলো অন্তরের সংকল্প; মুখে নির্দিষ্ট আরবি বাক্য উচ্চারণ করা জরুরি নয়।\n৩. খুতবা চলাকালীন কথা বলা বা ফোন ব্যবহার করা জুমার সওয়াব নষ্ট করে দেয়।",
            readMinutes = 4
        )
    )
}
