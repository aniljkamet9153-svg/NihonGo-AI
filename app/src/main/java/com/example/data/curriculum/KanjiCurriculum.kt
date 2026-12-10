package com.example.data.curriculum

import com.example.data.model.JlptLevel
import com.example.data.model.KanjiEntry
import com.example.data.model.KanjiExampleWord

object KanjiCurriculum {

    val allKanji: List<KanjiEntry> = listOf(
        // --- JLPT N5 CORE KANJI ---
        KanjiEntry(
            id = "kanji_n5_nichi", character = "日", hindiMeaning = "सूर्य, दिन (Sun, Day)", englishMeaning = "Sun / Day",
            onYomi = "ニチ・ジツ (nichi, jitsu)", kunYomi = "ひ・か (hi, ka)", strokeCount = 4,
            strokeOrderHindi = "1. बाईं खड़ी रेखा  2. ऊपर से दाईं ओर मुड़कर नीचे  3. बीच की क्षैतिज रेखा  4. नीचे बंद करें।",
            jlptLevel = JlptLevel.N5, coinCost = 0,
            exampleWords = listOf(
                KanjiExampleWord("日本", "にほん", "Nihon", "जापान", "Japan"),
                KanjiExampleWord("日曜日", "にちようび", "Nichiyoubi", "रविवार", "Sunday"),
                KanjiExampleWord("今日", "きょう", "Kyou", "आज", "Today")
            ),
            exampleSentenceJp = "今日はいい天気ですね。",
            exampleSentenceRomaji = "Kyou wa ii tenki desu ne.",
            exampleSentenceHindi = "आज मौसम बहुत अच्छा है ना।"
        ),
        KanjiEntry(
            id = "kanji_n5_getsu", character = "月", hindiMeaning = "चंद्रमा, महीना (Moon, Month)", englishMeaning = "Moon / Month",
            onYomi = "ゲツ・ガツ (getsu, gatsu)", kunYomi = "つき (tsuki)", strokeCount = 4,
            strokeOrderHindi = "1. बाईं घुमावदार रेखा  2. ऊपर से दाईं ओर हुक  3-4. अंदर दो क्षैतिज रेखाएँ।",
            jlptLevel = JlptLevel.N5, coinCost = 0,
            exampleWords = listOf(
                KanjiExampleWord("一月", "いちがつ", "Ichigatsu", "जनवरी", "January"),
                KanjiExampleWord("月曜日", "げつようび", "Getsuyoubi", "सोमवार", "Monday"),
                KanjiExampleWord("今月", "こんげつ", "Kongetsu", "यह महीना", "This month")
            ),
            exampleSentenceJp = "今月の月はとてもきれいです。",
            exampleSentenceRomaji = "Kongetsu no tsuki wa totemo kirei desu.",
            exampleSentenceHindi = "इस महीने का चाँद बहुत सुंदर है।"
        ),
        KanjiEntry(
            id = "kanji_n5_hi", character = "火", hindiMeaning = "अग्नि, आग (Fire)", englishMeaning = "Fire",
            onYomi = "カ (ka)", kunYomi = "ひ (hi)", strokeCount = 4,
            strokeOrderHindi = "1. बायाँ टिक  2. दायाँ छोटा टिक  3. बीच से बाईं तिरछी रेखा  4. दाईं तिरछी रेखा।",
            jlptLevel = JlptLevel.N5, coinCost = 0,
            exampleWords = listOf(
                KanjiExampleWord("火曜日", "かようび", "Kayoubi", "मंगलवार", "Tuesday"),
                KanjiExampleWord("花火", "はなび", "Hanabi", "आतिशबाज़ी", "Fireworks"),
                KanjiExampleWord("火山", "かざん", "Kazan", "ज्वालामुखी", "Volcano")
            ),
            exampleSentenceJp = "夏に花火を見ます。",
            exampleSentenceRomaji = "Natsu ni hanabi o mimasu.",
            exampleSentenceHindi = "मैं गर्मियों में आतिशबाज़ी देखता हूँ।"
        ),
        KanjiEntry(
            id = "kanji_n5_mizu", character = "水", hindiMeaning = "जल, पानी (Water)", englishMeaning = "Water",
            onYomi = "スイ (sui)", kunYomi = "みず (mizu)", strokeCount = 4,
            strokeOrderHindi = "1. बीच की सीधी हुक रेखा  2. बायाँ '<' जैसा स्ट्रोक  3. ऊपर दायाँ टिक  4. नीचे दाईं तिरछी रेखा।",
            jlptLevel = JlptLevel.N5, coinCost = 0,
            exampleWords = listOf(
                KanjiExampleWord("水", "みず", "Mizu", "पानी", "Water"),
                KanjiExampleWord("水曜日", "すいようび", "Suiyoubi", "बुधवार", "Wednesday"),
                KanjiExampleWord("水泳", "すいえい", "Suiei", "तैराकी", "Swimming")
            ),
            exampleSentenceJp = "冷たい水をください。",
            exampleSentenceRomaji = "Tsumetai mizu o kudasai.",
            exampleSentenceHindi = "कृपया ठंडा पानी दीजिए।"
        ),
        KanjiEntry(
            id = "kanji_n5_ki", character = "木", hindiMeaning = "पेड़, लकड़ी (Tree, Wood)", englishMeaning = "Tree / Wood",
            onYomi = "モク・ボク (moku, boku)", kunYomi = "き (ki)", strokeCount = 4,
            strokeOrderHindi = "1. क्षैतिज रेखा  2. बीच से सीधी खड़ी रेखा  3. बाईं तिरछी रेखा  4. दाईं तिरछी रेखा।",
            jlptLevel = JlptLevel.N5, coinCost = 15,
            exampleWords = listOf(
                KanjiExampleWord("木曜日", "もくようび", "Mokuyoubi", "गुरुवार", "Thursday"),
                KanjiExampleWord("大きい木", "おおきいき", "Ookii ki", "बड़ा पेड़", "Big tree")
            ),
            exampleSentenceJp = "公園に桜の木があります。",
            exampleSentenceRomaji = "Kouen ni sakura no ki ga arimasu.",
            exampleSentenceHindi = "पार्क में सकुरा (चेरी ब्लॉसम) का पेड़ है।"
        ),
        KanjiEntry(
            id = "kanji_n5_kin", character = "金", hindiMeaning = "सोना, पैसा (Gold, Money)", englishMeaning = "Gold / Money",
            onYomi = "キン・コン (kin, kon)", kunYomi = "かね (kane)", strokeCount = 8,
            strokeOrderHindi = "1-2. ऊपर छत (人)  3-4. दो क्षैतिज रेखाएँ  5. बीच खड़ी रेखा  6-7. दो छोटे टिक  8. नीचे आधार रेखा।",
            jlptLevel = JlptLevel.N5, coinCost = 15,
            exampleWords = listOf(
                KanjiExampleWord("お金", "おかね", "Okane", "पैसा", "Money"),
                KanjiExampleWord("金曜日", "きんようび", "Kinyoubi", "शुक्रवार", "Friday")
            ),
            exampleSentenceJp = "金曜日に映画を見ます。",
            exampleSentenceRomaji = "Kinyoubi ni eiga o mimasu.",
            exampleSentenceHindi = "मैं शुक्रवार को फ़िल्म देखूँगा।"
        ),
        KanjiEntry(
            id = "kanji_n5_tsuchi", character = "土", hindiMeaning = "मिट्टी, धरती (Earth, Soil)", englishMeaning = "Earth / Soil",
            onYomi = "ド・ト (do, to)", kunYomi = "つち (tsuchi)", strokeCount = 3,
            strokeOrderHindi = "1. छोटी क्षैतिज रेखा  2. बीच की खड़ी रेखा  3. नीचे लंबी क्षैतिज रेखा।",
            jlptLevel = JlptLevel.N5, coinCost = 15,
            exampleWords = listOf(
                KanjiExampleWord("土曜日", "どようび", "Doyoubi", "शनिवार", "Saturday"),
                KanjiExampleWord("土地", "とち", "Tochi", "भूमि", "Land")
            ),
            exampleSentenceJp = "土曜日は休みです。",
            exampleSentenceRomaji = "Doyoubi wa yasumi desu.",
            exampleSentenceHindi = "शनिवार को छुट्टी है।"
        ),
        KanjiEntry(
            id = "kanji_n5_hito", character = "人", hindiMeaning = "मनुष्य, व्यक्ति (Person)", englishMeaning = "Person",
            onYomi = "ジン・ニン (jin, nin)", kunYomi = "ひと (hito)", strokeCount = 2,
            strokeOrderHindi = "1. ऊपर से बाईं ओर झुकी रेखा  2. बीच से दाईं ओर सहारा देती रेखा।",
            jlptLevel = JlptLevel.N5, coinCost = 0,
            exampleWords = listOf(
                KanjiExampleWord("日本人", "にほんじん", "Nihonjin", "जापानी व्यक्ति", "Japanese person"),
                KanjiExampleWord("インド人", "インドじん", "Indojin", "भारतीय व्यक्ति", "Indian person"),
                KanjiExampleWord("一人", "ひとり", "Hitori", "अकेला / एक व्यक्ति", "One person")
            ),
            exampleSentenceJp = "私はインド人です。",
            exampleSentenceRomaji = "Watashi wa Indojin desu.",
            exampleSentenceHindi = "मैं भारतीय हूँ।"
        ),
        KanjiEntry(
            id = "kanji_n5_yama", character = "山", hindiMeaning = "पहाड़, पर्वत (Mountain)", englishMeaning = "Mountain",
            onYomi = "サン (san)", kunYomi = "やま (yama)", strokeCount = 3,
            strokeOrderHindi = "1. बीच की लंबी खड़ी चोटी  2. बायाँ L-आकार स्ट्रोक  3. दाईं खड़ी रेखा।",
            jlptLevel = JlptLevel.N5, coinCost = 0,
            exampleWords = listOf(
                KanjiExampleWord("富士山", "ふじさん", "Fujisan", "माउंट फ़ूजी", "Mt. Fuji"),
                KanjiExampleWord("山", "やま", "Yama", "पर्वत", "Mountain")
            ),
            exampleSentenceJp = "富士山は日本で一番高い山です。",
            exampleSentenceRomaji = "Fujisan wa Nihon de ichiban takai yama desu.",
            exampleSentenceHindi = "माउंट फ़ूजी जापान का सबसे ऊँचा पर्वत है।"
        ),
        KanjiEntry(
            id = "kanji_n5_kawa", character = "川", hindiMeaning = "नदी (River)", englishMeaning = "River",
            onYomi = "セン (sen)", kunYomi = "かわ (kawa)", strokeCount = 3,
            strokeOrderHindi = "1. बाईं घुमावदार धारा  2. बीच की छोटी सीधी रेखा  3. दाईं लंबी सीधी रेखा।",
            jlptLevel = JlptLevel.N5, coinCost = 15,
            exampleWords = listOf(
                KanjiExampleWord("川", "かわ", "Kawa", "नदी", "River"),
                KanjiExampleWord("山川", "やまかわ", "Yamakawa", "पहाड़ और नदी", "Mountains & rivers")
            ),
            exampleSentenceJp = "きれいな川が流れています。",
            exampleSentenceRomaji = "Kirei na kawa ga nagarete imasu.",
            exampleSentenceHindi = "एक सुंदर नदी बह रही है।"
        ),
        KanjiEntry(
            id = "kanji_n5_hon", character = "本", hindiMeaning = "किताब, मूल (Book, Origin)", englishMeaning = "Book / Origin",
            onYomi = "ホン (hon)", kunYomi = "もと (moto)", strokeCount = 5,
            strokeOrderHindi = "1-4. पहले '木' लिखें  5. नीचे एक छोटी क्षैतिज रेखा जोड़ें।",
            jlptLevel = JlptLevel.N5, coinCost = 15,
            exampleWords = listOf(
                KanjiExampleWord("日本", "にほん", "Nihon", "जापान (सूर्य का मूल)", "Japan"),
                KanjiExampleWord("本屋", "ほんや", "Honya", "किताबों की दुकान", "Bookstore")
            ),
            exampleSentenceJp = "毎日日本語の本を読みます。",
            exampleSentenceRomaji = "Mainichi Nihongo no hon o yomimasu.",
            exampleSentenceHindi = "मैं रोज़ जापानी किताब पढ़ता हूँ।"
        ),
        KanjiEntry(
            id = "kanji_n5_dai", character = "大", hindiMeaning = "बड़ा (Big, Large)", englishMeaning = "Big / Great",
            onYomi = "ダイ・タイ (dai, tai)", kunYomi = "おお-きい (oo-kii)", strokeCount = 3,
            strokeOrderHindi = "1. क्षैतिज रेखा  2. बीच से बाईं तिरछी रेखा  3. दाईं तिरछी रेखा।",
            jlptLevel = JlptLevel.N5, coinCost = 15,
            exampleWords = listOf(
                KanjiExampleWord("大きい", "おおきい", "Ookii", "बड़ा", "Big"),
                KanjiExampleWord("大学", "だいがく", "Daigaku", "विश्वविद्यालय", "University"),
                KanjiExampleWord("大好き", "だいすき", "Daisuki", "बहुत पसंद", "Love / Favorite")
            ),
            exampleSentenceJp = "日本のアニメが大好きです。",
            exampleSentenceRomaji = "Nihon no anime ga daisuki desu.",
            exampleSentenceHindi = "मुझे जापानी एनीमे बहुत पसंद है।"
        ),
        KanjiEntry(
            id = "kanji_n5_shou", character = "小", hindiMeaning = "छोटा (Small, Little)", englishMeaning = "Small",
            onYomi = "ショウ (shou)", kunYomi = "ちい-さい・こ (chii-sai)", strokeCount = 3,
            strokeOrderHindi = "1. बीच की हुक रेखा  2. बायाँ छोटा टिक  3. दायाँ छोटा टिक।",
            jlptLevel = JlptLevel.N5, coinCost = 15,
            exampleWords = listOf(
                KanjiExampleWord("小さい", "ちいさい", "Chiisai", "छोटा", "Small"),
                KanjiExampleWord("小学校", "しょうがっこう", "Shougakkou", "प्राथमिक विद्यालय", "Elementary school")
            ),
            exampleSentenceJp = "小さい猫がいます。",
            exampleSentenceRomaji = "Chiisai neko ga imasu.",
            exampleSentenceHindi = "वहाँ एक छोटी बिल्ली है।"
        ),
        KanjiEntry(
            id = "kanji_n5_naka", character = "中", hindiMeaning = "बीच में, अंदर (Inside, Middle)", englishMeaning = "Inside / Center",
            onYomi = "チュウ (chuu)", kunYomi = "なか (naka)", strokeCount = 4,
            strokeOrderHindi = "1-3. पहले आयत (口) बनाएँ  4. बीच से सीधी लंबी खड़ी रेखा खींचें।",
            jlptLevel = JlptLevel.N5, coinCost = 15,
            exampleWords = listOf(
                KanjiExampleWord("中", "なか", "Naka", "अंदर / बीच में", "Inside"),
                KanjiExampleWord("一日中", "いちにちじゅう", "Ichinichijuu", "पूरे दिन", "All day long")
            ),
            exampleSentenceJp = "かばんの中に本があります。",
            exampleSentenceRomaji = "Kaban no naka ni hon ga arimasu.",
            exampleSentenceHindi = "बैग के अंदर किताब है।"
        ),
        KanjiEntry(
            id = "kanji_n5_gaku", character = "学", hindiMeaning = "अध्ययन, सीखना (Study, Learning)", englishMeaning = "Study / Science",
            onYomi = "ガク (gaku)", kunYomi = "まな-ぶ (mana-bu)", strokeCount = 8,
            strokeOrderHindi = "1-3. ऊपर तीन छोटे टिक  4-5. छत  6-8. नीचे '子' (बच्चा) लिखें।",
            jlptLevel = JlptLevel.N5, coinCost = 15,
            exampleWords = listOf(
                KanjiExampleWord("学生", "がくせい", "Gakusei", "विद्यार्थी", "Student"),
                KanjiExampleWord("学校", "がっこう", "Gakkou", "स्कूल", "School")
            ),
            exampleSentenceJp = "私は日本語の学生です。",
            exampleSentenceRomaji = "Watashi wa Nihongo no gakusei desu.",
            exampleSentenceHindi = "मैं जापानी भाषा का विद्यार्थी हूँ।"
        ),
        KanjiEntry(
            id = "kanji_n5_sei", character = "生", hindiMeaning = "जीवन, जन्म (Life, Birth)", englishMeaning = "Life / Student",
            onYomi = "セイ・ショウ (sei, shou)", kunYomi = "い-きる・う-まれる", strokeCount = 5,
            strokeOrderHindi = "1. बायाँ तिरछा टिक  2-3. दो क्षैतिज रेखाएँ  4. बीच की खड़ी रेखा  5. नीचे आधार रेखा।",
            jlptLevel = JlptLevel.N5, coinCost = 15,
            exampleWords = listOf(
                KanjiExampleWord("先生", "せんせい", "Sensei", "शिक्षक", "Teacher"),
                KanjiExampleWord("生活", "せいかつ", "Seikatsu", "दैनिक जीवन", "Daily life")
            ),
            exampleSentenceJp = "さくら先生は優しいです。",
            exampleSentenceRomaji = "Sakura-sensei wa yasashii desu.",
            exampleSentenceHindi = "सकुरा सेंसई बहुत दयालु हैं।"
        ),
        KanjiEntry(
            id = "kanji_n5_tabe", character = "食", hindiMeaning = "खाना, भोजन (Eat, Food)", englishMeaning = "Eat / Food",
            onYomi = "ショク (shoku)", kunYomi = "た-べる (ta-beru)", strokeCount = 9,
            strokeOrderHindi = "1-2. ऊपर की छत (人)  3. छोटा टिक  4-7. बीच का डिब्बा  8-9. नीचे के पैर।",
            jlptLevel = JlptLevel.N5, coinCost = 15,
            exampleWords = listOf(
                KanjiExampleWord("食べる", "たべる", "Taberu", "खाना (क्रिया)", "To eat"),
                KanjiExampleWord("食べ物", "たべもの", "Tabemono", "भोजन", "Food")
            ),
            exampleSentenceJp = "朝ごはんを食べました。",
            exampleSentenceRomaji = "Asagohan o tabemashita.",
            exampleSentenceHindi = "मैंने नाश्ता कर लिया।"
        ),
        KanjiEntry(
            id = "kanji_n5_mi", character = "見", hindiMeaning = "देखना (See, Look)", englishMeaning = "See / Look",
            onYomi = "ケン (ken)", kunYomi = "み-る (mi-ru)", strokeCount = 7,
            strokeOrderHindi = "1-5. ऊपर आँख (目) बनाएँ  6-7. नीचे दो मुड़े पैर बनाएँ।",
            jlptLevel = JlptLevel.N5, coinCost = 15,
            exampleWords = listOf(
                KanjiExampleWord("見る", "みる", "Miru", "देखना", "To see"),
                KanjiExampleWord("見学", "けんがく", "Kengaku", "शैक्षिक भ्रमण", "Field trip")
            ),
            exampleSentenceJp = "桜を見に行きましょう。",
            exampleSentenceRomaji = "Sakura o mi ni ikimashou.",
            exampleSentenceHindi = "चलो सकुरा देखने चलते हैं।"
        ),
        KanjiEntry(
            id = "kanji_n5_iku", character = "行", hindiMeaning = "जाना (Go, Conduct)", englishMeaning = "Go",
            onYomi = "コウ・ギョウ (kou, gyou)", kunYomi = "い-く (i-ku)", strokeCount = 6,
            strokeOrderHindi = "1-3. बाएँ '彳'  4-5. दाएँ दो क्षैतिज रेखाएँ  6. दाईं हुक रेखा।",
            jlptLevel = JlptLevel.N5, coinCost = 15,
            exampleWords = listOf(
                KanjiExampleWord("行く", "いく", "Iku", "जाना", "To go"),
                KanjiExampleWord("旅行", "りょこう", "Ryokou", "यात्रा", "Travel")
            ),
            exampleSentenceJp = "来年、日本へ行きたいです。",
            exampleSentenceRomaji = "Rainen, Nihon e ikitai desu.",
            exampleSentenceHindi = "मैं अगले साल जापान जाना चाहता हूँ।"
        ),
        KanjiEntry(
            id = "kanji_n5_toki", character = "時", hindiMeaning = "समय, घंटा (Time, Hour)", englishMeaning = "Time / Hour",
            onYomi = "ジ (ji)", kunYomi = "とき (toki)", strokeCount = 10,
            strokeOrderHindi = "1-4. बाएँ '日'  5-10. दाएँ '寺' (मंदिर) लिखें।",
            jlptLevel = JlptLevel.N5, coinCost = 15,
            exampleWords = listOf(
                KanjiExampleWord("時間", "じかん", "Jikan", "समय", "Time"),
                KanjiExampleWord("三時", "さんじ", "Sanji", "तीन बजे", "3 o'clock")
            ),
            exampleSentenceJp = "今、何時ですか。",
            exampleSentenceRomaji = "Ima, nanji desu ka.",
            exampleSentenceHindi = "अभी कितने बजे हैं?"
        ),
        KanjiEntry(
            id = "kanji_n5_ichi", character = "一", hindiMeaning = "एक (One)", englishMeaning = "One",
            onYomi = "イチ (ichi)", kunYomi = "ひと-つ (hito-tsu)", strokeCount = 1,
            strokeOrderHindi = "1. बाएँ से दाएँ एक सीधी क्षैतिज रेखा।",
            jlptLevel = JlptLevel.N5, coinCost = 0,
            exampleWords = listOf(
                KanjiExampleWord("一つ", "ひとつ", "Hitotsu", "एक वस्तु", "One thing"),
                KanjiExampleWord("一番", "いちばん", "Ichiban", "सबसे पहला / नंबर एक", "Number one")
            ),
            exampleSentenceJp = "コーヒーを一つお願いします。",
            exampleSentenceRomaji = "Koohii o hitotsu onegaishimasu.",
            exampleSentenceHindi = "कृपया एक कॉफ़ी दीजिए।"
        ),
        KanjiEntry(
            id = "kanji_n5_juu", character = "十", hindiMeaning = "दस (Ten)", englishMeaning = "Ten",
            onYomi = "ジュウ (juu)", kunYomi = "とお (too)", strokeCount = 2,
            strokeOrderHindi = "1. क्षैतिज रेखा  2. बीच से खड़ी रेखा (क्रॉस)।",
            jlptLevel = JlptLevel.N5, coinCost = 0,
            exampleWords = listOf(
                KanjiExampleWord("十分", "じゅっぷん", "Juppun", "दस मिनट", "Ten minutes"),
                KanjiExampleWord("十月", "じゅうがつ", "Juugatsu", "अक्टूबर", "October")
            ),
            exampleSentenceJp = "駅まで十分かかります。",
            exampleSentenceRomaji = "Eki made juppun kakarimasu.",
            exampleSentenceHindi = "स्टेशन तक दस मिनट लगते हैं।"
        ),

        // --- JLPT N4 KANJI ---
        KanjiEntry(
            id = "kanji_n4_eki", character = "駅", hindiMeaning = "रेलवे स्टेशन (Station)", englishMeaning = "Station",
            onYomi = "エキ (eki)", kunYomi = "—", strokeCount = 14,
            strokeOrderHindi = "1-10. बाएँ '馬' (घोड़ा)  11-14. दाएँ '尺' लिखें।",
            jlptLevel = JlptLevel.N4, coinCost = 15,
            exampleWords = listOf(
                KanjiExampleWord("東京駅", "とうきょうえき", "Toukyou-eki", "टोक्यो स्टेशन", "Tokyo Station"),
                KanjiExampleWord("駅前", "えきまえ", "Ekimae", "स्टेशन के सामने", "In front of station")
            ),
            exampleSentenceJp = "東京駅はとても広いです。",
            exampleSentenceRomaji = "Toukyou-eki wa totemo hiroi desu.",
            exampleSentenceHindi = "टोक्यो स्टेशन बहुत बड़ा है।"
        ),
        KanjiEntry(
            id = "kanji_n4_den", character = "電", hindiMeaning = "बिजली (Electricity)", englishMeaning = "Electricity",
            onYomi = "デン (den)", kunYomi = "—", strokeCount = 13,
            strokeOrderHindi = "1-8. ऊपर '雨' (बारिश)  9-13. नीचे बिजली का घुमावदार भाग।",
            jlptLevel = JlptLevel.N4, coinCost = 15,
            exampleWords = listOf(
                KanjiExampleWord("電車", "でんしゃ", "Densha", "ट्रेन", "Train"),
                KanjiExampleWord("電話", "でんわ", "Denwa", "फ़ोन", "Telephone")
            ),
            exampleSentenceJp = "毎日電車で通っています。",
            exampleSentenceRomaji = "Mainichi densha de kayotte imasu.",
            exampleSentenceHindi = "मैं रोज़ ट्रेन से आता-जाता हूँ।"
        ),
        KanjiEntry(
            id = "kanji_n4_kokoro", character = "心", hindiMeaning = "दिल, मन (Heart, Mind)", englishMeaning = "Heart / Mind",
            onYomi = "シン (shin)", kunYomi = "こころ (kokoro)", strokeCount = 4,
            strokeOrderHindi = "1. बायाँ टिक  2. नीचे घुमावदार हुक  3. बीच का टिक  4. दायाँ टिक।",
            jlptLevel = JlptLevel.N4, coinCost = 15,
            exampleWords = listOf(
                KanjiExampleWord("安心", "あんしん", "Anshin", "राहत / निश्चिंत", "Relief"),
                KanjiExampleWord("心配", "しんぱい", "Shinpai", "चिंता", "Worry")
            ),
            exampleSentenceJp = "心配しないでください。",
            exampleSentenceRomaji = "Shinpai shinaide kudasai.",
            exampleSentenceHindi = "कृपया चिंता मत कीजिए।"
        ),

        // --- JLPT N3 KANJI ---
        KanjiEntry(
            id = "kanji_n3_yume", character = "夢", hindiMeaning = "सपना (Dream)", englishMeaning = "Dream",
            onYomi = "ム (mu)", kunYomi = "ゆめ (yume)", strokeCount = 13,
            strokeOrderHindi = "1-3. ऊपर घास (艹)  4-8. बीच '罒'  9-10. छत  11-13. नीचे '夕' (शाम)।",
            jlptLevel = JlptLevel.N3, coinCost = 15,
            exampleWords = listOf(
                KanjiExampleWord("夢", "ゆめ", "Yume", "सपना", "Dream"),
                KanjiExampleWord("夢中", "むちゅう", "Muchuu", "पूरी तरह लीन", "Absorbed in")
            ),
            exampleSentenceJp = "私の夢は日本で働くことです。",
            exampleSentenceRomaji = "Watashi no yume wa Nihon de hataraku koto desu.",
            exampleSentenceHindi = "मेरा सपना जापान में काम करना है।"
        ),
        KanjiEntry(
            id = "kanji_n3_kibou", character = "希", hindiMeaning = "आशा, इच्छा (Hope, Rare)", englishMeaning = "Hope / Rare",
            onYomi = "キ (ki)", kunYomi = "まれ (mare)", strokeCount = 7,
            strokeOrderHindi = "1-2. ऊपर क्रॉस (メ)  3-4. क्षैतिज व तिरछा  5-7. नीचे '巾' (कपड़ा)।",
            jlptLevel = JlptLevel.N3, coinCost = 15,
            exampleWords = listOf(
                KanjiExampleWord("希望", "きぼう", "Kibou", "उम्मीद / आशा", "Hope / Wish")
            ),
            exampleSentenceJp = "未来に大きな希望を持っています。",
            exampleSentenceRomaji = "Mirai ni ookina kibou o motte imasu.",
            exampleSentenceHindi = "मुझे भविष्य से बड़ी उम्मीद है।"
        ),

        // --- JLPT N2 KANJI ---
        KanjiEntry(
            id = "kanji_n2_sakura", character = "桜", hindiMeaning = "सकुरा / चेरी ब्लॉसम (Cherry Blossom)", englishMeaning = "Cherry Blossom",
            onYomi = "オウ (ou)", kunYomi = "さくら (sakura)", strokeCount = 10,
            strokeOrderHindi = "1-4. बाएँ '木' (पेड़)  5-7. ऊपर तीन पंखुड़ियाँ  8-10. नीचे '女' लिखें।",
            jlptLevel = JlptLevel.N2, coinCost = 15,
            exampleWords = listOf(
                KanjiExampleWord("桜並木", "さくらなみき", "Sakura namiki", "सकुरा पेड़ों की कतार", "Row of cherry trees"),
                KanjiExampleWord("お花見", "おはなみ", "Ohanami", "फूल देखने का उत्सव", "Flower viewing")
            ),
            exampleSentenceJp = "春になると、京都の桜が満開になります。",
            exampleSentenceRomaji = "Haru ni naru to, Kyouto no sakura ga mankai ni narimasu.",
            exampleSentenceHindi = "वसंत आने पर क्योटो के सकुरा पूरी तरह खिल जाते हैं।"
        ),
        KanjiEntry(
            id = "kanji_n2_keiken", character = "経", hindiMeaning = "अनुभव, गुज़रना, अर्थव्यवस्था", englishMeaning = "Pass through / Experience",
            onYomi = "ケイ・キョウ (kei)", kunYomi = "へ-る (he-ru)", strokeCount = 11,
            strokeOrderHindi = "1-6. बाएँ '糸' (धागा)  7-11. दाएँ ऊपर '又' और नीचे '土' लिखें।",
            jlptLevel = JlptLevel.N2, coinCost = 15,
            exampleWords = listOf(
                KanjiExampleWord("経験", "けいけん", "Keiken", "अनुभव", "Experience"),
                KanjiExampleWord("経済", "けいざい", "Keizai", "अर्थव्यवस्था", "Economy")
            ),
            exampleSentenceJp = "日本での生活は素晴らしい経験でした。",
            exampleSentenceRomaji = "Nihon de no seikatsu wa subarashii keiken deshita.",
            exampleSentenceHindi = "जापान में जीवन एक अद्भुत अनुभव था।"
        ),

        // --- JLPT N1 KANJI ---
        KanjiEntry(
            id = "kanji_n1_dentou", character = "統", hindiMeaning = "परंपरा, एकीकरण, शासन", englishMeaning = "Unite / Tradition",
            onYomi = "トウ (tou)", kunYomi = "す-べる (su-beru)", strokeCount = 12,
            strokeOrderHindi = "1-6. बाएँ '糸'  7-12. दाएँ '充' लिखें।",
            jlptLevel = JlptLevel.N1, coinCost = 15,
            exampleWords = listOf(
                KanjiExampleWord("伝統", "でんとう", "Dentou", "परंपरा", "Tradition"),
                KanjiExampleWord("統一", "とういつ", "Touitsu", "एकीकरण", "Unification")
            ),
            exampleSentenceJp = "日本の伝統文化を深く理解したいです。",
            exampleSentenceRomaji = "Nihon no dentou bunka o fukaku rikai shitai desu.",
            exampleSentenceHindi = "मैं जापान की पारंपरिक संस्कृति को गहराई से समझना चाहता हूँ।"
        ),
        KanjiEntry(
            id = "kanji_n1_chouwa", character = "諧", hindiMeaning = "सामंजस्य, सद्भाव (Harmony)", englishMeaning = "Harmony",
            onYomi = "カイ (kai)", kunYomi = "かな-う", strokeCount = 16,
            strokeOrderHindi = "1-7. बाएँ '言' (शब्द)  8-16. दाएँ '皆' (सब) लिखें।",
            jlptLevel = JlptLevel.N1, coinCost = 15,
            exampleWords = listOf(
                KanjiExampleWord("調和", "ちょうわ", "Chouwa", "सामंजस्य", "Harmony")
            ),
            exampleSentenceJp = "自然と人間の調和が大切です。",
            exampleSentenceRomaji = "Shizen to ningen no chouwa ga taisetsu desu.",
            exampleSentenceHindi = "प्रकृति और मनुष्य के बीच सामंजस्य महत्वपूर्ण है।"
        )
    )
}
