package com.example.data.curriculum

import com.example.data.model.AdventureWorld
import com.example.data.model.CourseUnitLesson
import com.example.data.model.JlptLevel
import com.example.data.model.LessonCategory
import com.example.data.model.ListeningExercise
import com.example.data.model.MissionDefinition
import com.example.data.model.OfflinePackDefinition
import com.example.data.model.QuizQuestion
import com.example.data.model.ReadingPassage
import com.example.data.model.SpeakingDrill

object PracticeCurriculum {

    // Structured lesson catalog with exact Sakura Coin pricing:
    // Hiragana: 10 coins, Katakana: 10 coins, Grammar: 15 coins, Kanji: 15 coins, Special Practice: 5 coins
    // First starter lesson in core tracks is FREE (0 coins) so beginners can start immediately.
    val courseCatalog: List<CourseUnitLesson> = listOf(
        CourseUnitLesson("hira_unit_1", "Hiragana Vowels & K-Row (あ〜こ)", "बिल्कुल शुरुआत — पहले 10 अक्षर", LessonCategory.HIRAGANA, JlptLevel.N5, 0, 30, freeStarter = true),
        CourseUnitLesson("hira_unit_2", "Hiragana S, T, N Rows (さ〜の)", "अगले 15 मूल हीरागाना अक्षर", LessonCategory.HIRAGANA, JlptLevel.N5, 10, 35),
        CourseUnitLesson("hira_unit_3", "Hiragana H, M, Y, R, W, N + Dakuten", "पूरा हीरागाना और संयुक्त अक्षर", LessonCategory.HIRAGANA, JlptLevel.N5, 10, 40),

        CourseUnitLesson("kata_unit_1", "Katakana Core Basics (ア〜コ)", "विदेशी शब्दों के लिए काताकाना", LessonCategory.KATAKANA, JlptLevel.N5, 0, 30, freeStarter = true),
        CourseUnitLesson("kata_unit_2", "Katakana S〜N & Loanwords", "कॉफ़ी, कैमरा, टोक्यो पढ़ना सीखें", LessonCategory.KATAKANA, JlptLevel.N5, 10, 35),
        CourseUnitLesson("kata_unit_3", "Katakana Dakuten & Combinations", "पूरा काताकाना मास्टर क्विज़", LessonCategory.KATAKANA, JlptLevel.N5, 10, 40),

        CourseUnitLesson("grammar_n5_1_desu", "Grammar 1: A は B です", "जापानी वाक्य की नींव", LessonCategory.GRAMMAR, JlptLevel.N5, 0, 40, freeStarter = true),
        CourseUnitLesson("grammar_n5_2_ka_no", "Grammar 2: Questions か & Possession の", "प्रश्न पूछना और 'का/की/के'", LessonCategory.GRAMMAR, JlptLevel.N5, 0, 40, freeStarter = true),
        CourseUnitLesson("grammar_n5_3_particles_core", "Grammar 3: Core Particles が/を/に/で/へ/と/も", "सभी मुख्य पार्टिकल्स एक साथ", LessonCategory.GRAMMAR, JlptLevel.N5, 15, 50),
        CourseUnitLesson("grammar_n5_4_adjectives", "Grammar 4: い & な Adjectives", "विशेषण और उनके नियम", LessonCategory.GRAMMAR, JlptLevel.N5, 15, 45),
        CourseUnitLesson("grammar_n5_5_masu_tenses", "Grammar 5: Masu Verb Tenses", "वर्तमान, भूत और नकारात्मक रूप", LessonCategory.GRAMMAR, JlptLevel.N5, 15, 50),
        CourseUnitLesson("grammar_n5_6_te_form", "Grammar 6: The Magic て-Form", "अनुरोध और जारी क्रिया", LessonCategory.GRAMMAR, JlptLevel.N5, 15, 55),
        CourseUnitLesson("grammar_n5_7_dict_casual", "Grammar 7: Dictionary & Casual Form", "दोस्तों से अनौपचारिक बातचीत", LessonCategory.GRAMMAR, JlptLevel.N5, 15, 50),

        CourseUnitLesson("kanji_pack_n5_nature", "Kanji Unit 1: Nature & Days (日月火水木金土)", "सप्ताह के दिन और प्रकृति की कांजी", LessonCategory.KANJI, JlptLevel.N5, 0, 45, freeStarter = true),
        CourseUnitLesson("kanji_pack_n5_people", "Kanji Unit 2: People, School & Actions", "छात्र, शिक्षक, देखना, खाना, जाना", LessonCategory.KANJI, JlptLevel.N5, 15, 50),
        CourseUnitLesson("kanji_pack_n4", "JLPT N4 Kanji Expansion (駅・電・心)", "यात्रा और भावनाओं की N4 कांजी", LessonCategory.KANJI, JlptLevel.N4, 15, 60),
        CourseUnitLesson("kanji_pack_n3_n1", "JLPT N3–N1 Master Kanji (夢・桜・経・統)", "मध्यम से उन्नत कांजी संग्रह", LessonCategory.KANJI, JlptLevel.N3, 15, 75),

        CourseUnitLesson("grammar_n4_1_potential", "N4 Grammar: Potential Form (〜られる)", "क्षमता बताना — 'कर सकता हूँ'", LessonCategory.GRAMMAR, JlptLevel.N4, 15, 60),
        CourseUnitLesson("grammar_n4_2_conditionals", "N4 Grammar: Conditionals (〜たら)", "'अगर / जब' शर्त वाले वाक्य", LessonCategory.GRAMMAR, JlptLevel.N4, 15, 60),
        CourseUnitLesson("grammar_n4_3_giving_receiving", "N4 Grammar: あげる・もらう・くれる", "देने और लेने के सही नियम", LessonCategory.GRAMMAR, JlptLevel.N4, 15, 65),
        CourseUnitLesson("grammar_n4_4_passive_causative", "N4 Grammar: Passive & Causative", "कर्मवाच्य और प्रेरणार्थक क्रियाएँ", LessonCategory.GRAMMAR, JlptLevel.N4, 15, 65),
        CourseUnitLesson("grammar_n3_1_keigo", "N3 Grammar: Keigo Honorifics (敬語)", "सम्मानजनक और विनम्र जापानी", LessonCategory.GRAMMAR, JlptLevel.N3, 15, 70),
        CourseUnitLesson("grammar_n3_2_younisuru", "N3 Grammar: 〜ようにする", "अच्छी आदतें व प्रयास व्यक्त करना", LessonCategory.GRAMMAR, JlptLevel.N3, 15, 70),
        CourseUnitLesson("grammar_n2_1_nimokakawarazu", "N2 Grammar: 〜にもかかわらず", "औपचारिक 'के बावजूद' अभिव्यक्ति", LessonCategory.GRAMMAR, JlptLevel.N2, 15, 80),
        CourseUnitLesson("grammar_n1_1_zaru_o_enai", "N1 Grammar: 〜ざるを得ない", "उन्नत विवशता व औपचारिक शैली", LessonCategory.GRAMMAR, JlptLevel.N1, 15, 90),

        CourseUnitLesson("special_speaking_1", "Special Practice: Tokyo Cafe Speaking", "बोलने का लाइव अभ्यास", LessonCategory.SPEAKING, JlptLevel.N5, 5, 35),
        CourseUnitLesson("special_listening_1", "Special Practice: Station Announcements", "सुनकर समझने का अभ्यास", LessonCategory.LISTENING, JlptLevel.N5, 5, 35),
        CourseUnitLesson("special_reading_1", "Special Practice: Sakura Diary Reading", "कहानी पढ़कर प्रश्न हल करें", LessonCategory.READING, JlptLevel.N5, 5, 35),
        CourseUnitLesson("special_jlpt_n5_mock", "JLPT N5 Full Mock Exam", "समयबद्ध मॉक टेस्ट और व्याख्या", LessonCategory.JLPT, JlptLevel.N5, 15, 100)
    )

    val readingPassages: List<ReadingPassage> = listOf(
        ReadingPassage(
            id = "read_n5_sakura_day",
            title = "さくらさんの いちにち (Sakura's Day)",
            jlptLevel = JlptLevel.N5,
            coinCost = 0,
            japaneseText = "わたしは さくら です。まいあさ ろくじに おきます。あさごはんに パンと おちゃを たべます。はちじに でんしゃで がっこうへ いきます。がっこうで ともだちと にほんごを べんきょう します。よるは いえで ほんを よみます。",
            furiganaText = "私(わたし)は さくら です。毎朝(まいあさ) 六時(ろくじ)に 起(お)きます。朝(あさ)ご飯(はん)に パンと お茶(ちゃ)を 食(た)べます。八時(はちじ)に 電車(でんしゃ)で 学校(がっこう)へ 行(い)きます。学校(がっこう)で 友達(ともだち)と 日本語(にほんご)を 勉強(べんきょう) します。夜(よる)は 家(いえ)で 本(ほん)を 読(よ)みます。",
            romajiText = "Watashi wa Sakura desu. Maiasa rokuji ni okimasu. Asagohan ni pan to ocha o tabemasu. Hachiji ni densha de gakkou e ikimasu. Gakkou de tomodachi to Nihongo o benkyou shimasu. Yoru wa ie de hon o yomimasu.",
            hindiTranslation = "मैं सकुरा हूँ। मैं हर सुबह 6 बजे उठती हूँ। नाश्ते में ब्रेड और चाय लेती हूँ। 8 बजे ट्रेन से स्कूल जाती हूँ। स्कूल में दोस्तों के साथ जापानी पढ़ती हूँ। रात को घर में किताब पढ़ती हूँ।",
            keyWords = listOf("まいあさ" to "हर सुबह", "でんしゃ" to "ट्रेन", "がっこう" to "स्कूल", "よる" to "रात"),
            questions = listOf(
                QuizQuestion(
                    id = "rq_1",
                    prompt = "सकुरा सुबह कितने बजे उठती हैं?",
                    options = listOf("6 बजे (ろくじ)", "7 बजे (しちじ)", "8 बजे (はちじ)", "9 बजे (くじ)"),
                    correctIndex = 0,
                    explanationHindi = "पाठ में लिखा है: まいあさ ろくじに おきます (हर सुबह 6 बजे उठती हैं)।"
                ),
                QuizQuestion(
                    id = "rq_2",
                    prompt = "सकुरा स्कूल किस साधन से जाती हैं?",
                    options = listOf("ट्रेन से (でんしゃで)", "बस से (バスで)", "साइकिल से", "पैदल"),
                    correctIndex = 0,
                    explanationHindi = "'はちじに でんしゃで がっこうへ いきます' — 8 बजे ट्रेन से स्कूल जाती हैं।"
                )
            )
        ),
        ReadingPassage(
            id = "read_n4_kyoto_trip",
            title = "京都への旅行 (Trip to Kyoto)",
            jlptLevel = JlptLevel.N4,
            coinCost = 5,
            japaneseText = "先週の土曜日、友達と新幹線で京都へ行きました。京都の古いお寺を見て、とても感動しました。昼ご飯に抹茶のアイスクリームとお寿司を食べました。京都の人はみんな親切でした。",
            furiganaText = "先週(せんしゅう)の土曜日(どようび)、友達(ともだち)と新幹線(しんかんせん)で京都(きょうと)へ行(い)きました。京都(きょうと)の古(ふる)いお寺(てら)を見(み)て、とても感動(かんどう)しました。昼(ひる)ご飯(はん)に抹茶(まっちゃ)のアイスクリームとお寿司(すし)を食(た)べました。京都(きょうと)の人(ひと)はみんな親切(しんせつ)でした。",
            romajiText = "Senshuu no doyoubi, tomodachi to shinkansen de Kyouto e ikimashita. Kyouto no furui otera o mite, totemo kandou shimashita. Hirugohan ni matcha no aisukuriimu to osushi o tabemashita. Kyouto no hito wa minna shinsetsu deshita.",
            hindiTranslation = "पिछले शनिवार मैं दोस्त के साथ शिंकानसेन (बुलेट ट्रेन) से क्योटो गया। क्योटो के पुराने मंदिर देखकर बहुत भावुक हो गया। दोपहर के भोजन में मच्चा आइसक्रीम और सुशी खाई। क्योटो के सभी लोग बहुत विनम्र और दयालु थे।",
            keyWords = listOf("新幹線" to "बुलेट ट्रेन", "お寺" to "मंदिर", "感動" to "भावुक होना", "親切" to "दयालु"),
            questions = listOf(
                QuizQuestion(
                    id = "rq_n4_1",
                    prompt = "लेखक क्योटो किससे गया?",
                    options = listOf("शिंकानसेन बुलेट ट्रेन (新幹線)", "हवाई जहाज़ (飛行機)", "कार (車)", "जहाज़ (船)"),
                    correctIndex = 0,
                    explanationHindi = "'新幹線で京都へ行きました' का अर्थ है बुलेट ट्रेन से क्योटो गया।"
                )
            )
        ),
        ReadingPassage(
            id = "read_n3_ai_study",
            title = "毎日少しずつ学ぶこと (Learning Little by Little)",
            jlptLevel = JlptLevel.N3,
            coinCost = 5,
            japaneseText = "外国語を上手になるためには、一度に長い時間勉強するより、毎日十五分でも続けることが大切です。間違えることを恐れずに、声に出して練習するようにしましょう。",
            furiganaText = "外国語(がいこくご)を上手(じょうず)になるためには、一度(いちど)に長(なが)い時間(じかん)勉強(べんきょう)するより、毎日(まいにち)十五分(じゅうごふん)でも続(つづ)けることが大切(たいせつ)です。間違(まちが)えることを恐(おそ)れずに、声(こえ)に出(だ)して練習(れんしゅう)するようにしましょう。",
            romajiText = "Gaikokugo o jouzu ni naru tame ni wa, ichido ni nagai jikan benkyou suru yori, mainichi juugofun demo tsuzukeru koto ga taisetsu desu. Machigaeru koto o osorezu ni, koe ni dashite renshuu suru you ni shimashou.",
            hindiTranslation = "किसी विदेशी भाषा में निपुण होने के लिए एक साथ घंटों पढ़ने की बजाय रोज़ाना 15 मिनट भी लगातार अभ्यास करना अधिक महत्वपूर्ण है। गलती करने से डरे बिना ज़ोर से बोलकर अभ्यास करने की कोशिश करें।",
            keyWords = listOf("外国語" to "विदेशी भाषा", "続ける" to "जारी रखना", "恐れる" to "डरना", "声に出す" to "ज़ोर से बोलना"),
            questions = listOf(
                QuizQuestion(
                    id = "rq_n3_1",
                    prompt = "इस अनुच्छेद का मुख्य संदेश क्या है?",
                    options = listOf(
                        "रोज़ थोड़ा-थोड़ा लगातार और बोलकर अभ्यास करना सबसे अच्छा है।",
                        "केवल सप्ताह में एक बार 5 घंटे पढ़ना चाहिए।",
                        "गलती करने से बचना सबसे ज़रूरी है।",
                        "विदेशी भाषा सीखना असंभव है।"
                    ),
                    correctIndex = 0,
                    explanationHindi = "पाठ में '毎日十五分でも続ける' और '声に出して練習する' पर ज़ोर दिया गया है।"
                )
            )
        )
    )

    val listeningExercises: List<ListeningExercise> = listOf(
        ListeningExercise(
            id = "list_1", title = "Morning Greeting", jlptLevel = JlptLevel.N5,
            spokenJapanese = "おはようございます。きょうは いい てんき ですね。",
            romajiTranscript = "Ohayou gozaimasu. Kyou wa ii tenki desu ne.",
            hindiMeaning = "सुप्रभात! आज मौसम बहुत अच्छा है ना।",
            question = QuizQuestion(
                id = "lq_1", prompt = "वक्ता ने क्या कहा?",
                options = listOf("सुप्रभात, आज मौसम अच्छा है।", "शुभ रात्रि, कल बारिश होगी।", "धन्यवाद, खाना स्वादिष्ट था।", "माफ़ कीजिए, स्टेशन कहाँ है?"),
                correctIndex = 0,
                explanationHindi = "'おはようございます' = सुप्रभात, 'いい てんき' = अच्छा मौसम।"
            )
        ),
        ListeningExercise(
            id = "list_2", title = "Ordering at a Cafe", jlptLevel = JlptLevel.N5,
            spokenJapanese = "すみません、つめたい おちゃを ふたつ おねがいします。",
            romajiTranscript = "Sumimasen, tsumetai ocha o futatsu onegaishimasu.",
            hindiMeaning = "सुनिए, कृपया दो ठंडी चाय दीजिए।",
            question = QuizQuestion(
                id = "lq_2", prompt = "ग्राहक ने क्या ऑर्डर किया?",
                options = listOf("दो ठंडी चाय (Cold Green Tea)", "एक गरम कॉफ़ी", "तीन प्लेट सुशी", "दो बोतल पानी"),
                correctIndex = 0,
                explanationHindi = "つめたい = ठंडा, おちゃ = चाय, ふたつ = दो।"
            )
        ),
        ListeningExercise(
            id = "list_3", title = "Asking Directions in Tokyo", jlptLevel = JlptLevel.N4,
            spokenJapanese = "とうきょうえきは まっすぐ いって、みぎに あります。",
            romajiTranscript = "Toukyou-eki wa massugu itte, migi ni arimasu.",
            hindiMeaning = "टोक्यो स्टेशन सीधे जाकर दाईं ओर है।",
            question = QuizQuestion(
                id = "lq_3", prompt = "टोक्यो स्टेशन किस दिशा में है?",
                options = listOf("सीधे जाकर दाईं ओर (Right)", "सीधे जाकर बाईं ओर (Left)", "पीछे की ओर", "दूसरी मंज़िल पर"),
                correctIndex = 0,
                explanationHindi = "まっすぐ = सीधे, みぎ = दाईं ओर।"
            )
        ),
        ListeningExercise(
            id = "list_4", title = "Weekend Plan", jlptLevel = JlptLevel.N4,
            spokenJapanese = "どようびに ともだちと さくらを みに いきます。",
            romajiTranscript = "Doyoubi ni tomodachi to sakura o mi ni ikimasu.",
            hindiMeaning = "मैं शनिवार को दोस्त के साथ सकुरा देखने जाऊँगा।",
            question = QuizQuestion(
                id = "lq_4", prompt = "वक्ता शनिवार को क्या करने वाला है?",
                options = listOf("दोस्त के साथ सकुरा देखने जाएगा", "घर पर पढ़ाई करेगा", "अस्पताल जाएगा", "खरीदारी करेगा"),
                correctIndex = 0,
                explanationHindi = "どようび = शनिवार, ともだちと = दोस्त के साथ, さくらを みに いきます = सकुरा देखने जाएगा।"
            )
        )
    )

    val speakingDrills: List<SpeakingDrill> = listOf(
        SpeakingDrill("spk_1", "Self Introduction", JlptLevel.N5, "はじめまして、よろしくお願いします", "はじめましてよろしくおねがいします", "Hajimemashite, yoroshiku onegaishimasu", "पहली बार मिलकर खुशी हुई।", "हर अक्षर साफ़ और समान गति से बोलें: हा-जि-मे-मा-शि-ते।"),
        SpeakingDrill("spk_2", "Thank You Politely", JlptLevel.N5, "ありがとうございます", "ありがとうございます", "Arigatou gozaimasu", "बहुत-बहुत धन्यवाद।", "आ-रि-गा-तो-उ गो-ज़ा-इ-मा-सु — अंत का 'सु' हल्का रखें।"),
        SpeakingDrill("spk_3", "Ordering Water", JlptLevel.N5, "お水をください", "おみずをください", "Omizu o kudasai", "कृपया पानी दीजिए।", "'を' को हल्के 'ओ' की तरह बोलें: ओ-मि-ज़ु ओ कु-दा-सा-इ।"),
        SpeakingDrill("spk_4", "Asking Location", JlptLevel.N5, "駅はどこですか", "えきはどこですか", "Eki wa doko desu ka", "स्टेशन कहाँ है?", "अंत में प्रश्न के लिए आवाज़ हल्की ऊपर उठाएँ।"),
        SpeakingDrill("spk_5", "Expressing Love for Japan", JlptLevel.N4, "日本の文化が大好きです", "にほんのぶんかがだいすきです", "Nihon no bunka ga daisuki desu", "मुझे जापानी संस्कृति बहुत पसंद है।", "दा-इ-सु-कि (Daisuki) में 'सु' को छोटा बोलें।")
    )

    val adventureWorlds: List<AdventureWorld> = listOf(
        AdventureWorld(
            worldIndex = 1, id = "world_1_sakura_village", name = "Sakura Village", japaneseName = "桜の村",
            hindiSubtitle = "अभिवादन और पहला कदम (Greetings & Intro)", requiredLessonsToUnlock = 0, jlptFocus = JlptLevel.N5,
            linkedLessonIds = listOf("hira_unit_1", "grammar_n5_1_desu"),
            bossQuizTitle = "Sakura Village Guardian Quiz",
            bossQuestions = listOf(
                QuizQuestion("b1_1", "'सुप्रभात (विनम्र)' को जापानी में क्या कहते हैं?", options = listOf("おはようございます", "こんばんは", "さようなら", "すみません"), correctIndex = 0, explanationHindi = "सुबह का विनम्र अभिवादन 'おはようございます' है।"),
                QuizQuestion("b1_2", "'わたしは がくせい です' का अर्थ है:", options = listOf("मैं छात्र हूँ", "मैं शिक्षक हूँ", "यह किताब है", "वह जापान है"), correctIndex = 0, explanationHindi = "わたし = मैं, がくせい = छात्र।"),
                QuizQuestion("b1_3", "'あ' अक्षर का सही उच्चारण क्या है?", options = listOf("अ (a)", "इ (i)", "उ (u)", "ओ (o)"), correctIndex = 0, explanationHindi = "あ पहला हीरागाना स्वर है जिसका उच्चारण 'अ (a)' है।")
            ),
            xpBonus = 60, coinBonus = 15
        ),
        AdventureWorld(
            worldIndex = 2, id = "world_2_hiragana_forest", name = "Hiragana Forest", japaneseName = "ひらがなの森",
            hindiSubtitle = "46 हीरागाना अक्षर और ध्वनियाँ", requiredLessonsToUnlock = 1, jlptFocus = JlptLevel.N5,
            linkedLessonIds = listOf("hira_unit_2", "hira_unit_3"),
            bossQuizTitle = "Hiragana Forest Boss Battle",
            bossQuestions = listOf(
                QuizQuestion("b2_1", "'さくら' को कैसे पढ़ा जाता है?", options = listOf("Sakura", "Satara", "Kikura", "Makura"), correctIndex = 0, explanationHindi = "さ (sa) + く (ku) + ら (ra) = Sakura।"),
                QuizQuestion("b2_2", "'か' में दाकुतेन (゛) जोड़ने पर क्या बनता है?", options = listOf("が (ga)", "ざ (za)", "だ (da)", "ば (ba)"), correctIndex = 0, explanationHindi = "क-वर्ग में दाकुतेन लगाने से ग-वर्ग (が) बनता है।"),
                QuizQuestion("b2_3", "'ねこ' का हिंदी अर्थ क्या है?", options = listOf("बिल्ली", "कुत्ता", "पहाड़", "चाँद"), correctIndex = 0, explanationHindi = "ね (ne) + こ (ko) = नेको (बिल्ली)।")
            ),
            xpBonus = 70, coinBonus = 15
        ),
        AdventureWorld(
            worldIndex = 3, id = "world_3_katakana_town", name = "Katakana Town", japaneseName = "カタカナの町",
            hindiSubtitle = "विदेशी शब्द, साइनबोर्ड और काताकाना", requiredLessonsToUnlock = 2, jlptFocus = JlptLevel.N5,
            linkedLessonIds = listOf("kata_unit_1", "kata_unit_2", "kata_unit_3"),
            bossQuizTitle = "Katakana Town Boss Battle",
            bossQuestions = listOf(
                QuizQuestion("b3_1", "'コーヒー' का सही उच्चारण क्या है?", options = listOf("Koohii (कॉफ़ी)", "Kaamera (कैमरा)", "Terebi (टीवी)", "Hoeru (होटल)"), correctIndex = 0, explanationHindi = "コ (ko) ー (लंबा) ヒ (hi) ー = कॉफ़ी।"),
                QuizQuestion("b3_2", "'ア' का हीरागाना समकक्ष क्या है?", options = listOf("あ", "い", "う", "え"), correctIndex = 0, explanationHindi = "ア और あ दोनों 'a (अ)' स्वर हैं।")
            ),
            xpBonus = 75, coinBonus = 15
        ),
        AdventureWorld(
            worldIndex = 4, id = "world_4_kanji_mountain", name = "Kanji Mountain", japaneseName = "漢字の山",
            hindiSubtitle = "पवित्र कांजी शिखर (On-yomi & Kun-yomi)", requiredLessonsToUnlock = 3, jlptFocus = JlptLevel.N5,
            linkedLessonIds = listOf("kanji_pack_n5_nature", "kanji_pack_n5_people"),
            bossQuizTitle = "Kanji Mountain Summit Trial",
            bossQuestions = listOf(
                QuizQuestion("b4_1", "'日本' का अर्थ क्या है?", options = listOf("जापान", "किताब", "पहाड़", "नदी"), correctIndex = 0, explanationHindi = "日 (सूर्य) + 本 (मूल) = 日本 (निहोन — जापान)।"),
                QuizQuestion("b4_2", "'水' कांजी का अर्थ क्या है?", options = listOf("पानी", "आग", "पेड़", "मिट्टी"), correctIndex = 0, explanationHindi = "水 (mizu / sui) का अर्थ जल/पानी होता है।")
            ),
            xpBonus = 85, coinBonus = 20
        ),
        AdventureWorld(
            worldIndex = 5, id = "world_5_grammar_academy", name = "Grammar Academy", japaneseName = "文法学院",
            hindiSubtitle = "पार्टिकल्स, काल और て-फॉर्म महारत", requiredLessonsToUnlock = 4, jlptFocus = JlptLevel.N5,
            linkedLessonIds = listOf("grammar_n5_3_particles_core", "grammar_n5_5_masu_tenses", "grammar_n5_6_te_form"),
            bossQuizTitle = "Grand Grammar Exam",
            bossQuestions = listOf(
                QuizQuestion("b5_1", "'कैफ़े में कॉफ़ी पीता हूँ' में स्थान पार्टिकल कौन-सा है?", options = listOf("で (de)", "を (o)", "の (no)", "か (ka)"), correctIndex = 0, explanationHindi = "क्रिया होने के स्थान के साथ 'で' लगता है।"),
                QuizQuestion("b5_2", "'たべて ください' का अर्थ क्या है?", options = listOf("कृपया खाइए", "मैंने खाया", "मत खाइए", "खा सकता हूँ"), correctIndex = 0, explanationHindi = "て-form + ください = कृपया करें।")
            ),
            xpBonus = 95, coinBonus = 20
        ),
        AdventureWorld(
            worldIndex = 6, id = "world_6_tokyo_city", name = "Tokyo City", japaneseName = "東京シティ",
            hindiSubtitle = "टोक्यो यात्रा, ट्रेन और रोज़मर्रा बातचीत (N4)", requiredLessonsToUnlock = 5, jlptFocus = JlptLevel.N4,
            linkedLessonIds = listOf("grammar_n4_1_potential", "grammar_n4_2_conditionals"),
            bossQuizTitle = "Shibuya Crossing Challenge",
            bossQuestions = listOf(
                QuizQuestion("b6_1", "'電車 (でんしゃ)' का अर्थ क्या है?", options = listOf("ट्रेन", "हवाई जहाज़", "साइकिल", "नाव"), correctIndex = 0, explanationHindi = "電 (बिजली) + 車 (गाड़ी) = ट्रेन।"),
                QuizQuestion("b6_2", "'かんじが よめます' का अर्थ है:", options = listOf("मैं कांजी पढ़ सकता हूँ", "मैं कांजी लिख रहा हूँ", "मैं कांजी नहीं जानता", "कांजी सुंदर है"), correctIndex = 0, explanationHindi = "よめます Potential Form है — 'पढ़ सकता हूँ'।")
            ),
            xpBonus = 100, coinBonus = 25
        ),
        AdventureWorld(
            worldIndex = 7, id = "world_7_kyoto_temple", name = "Kyoto Temple", japaneseName = "京都の寺",
            hindiSubtitle = "केइगो (सम्मानजनक भाषा) और संस्कृति (N3)", requiredLessonsToUnlock = 6, jlptFocus = JlptLevel.N3,
            linkedLessonIds = listOf("grammar_n3_1_keigo", "grammar_n3_2_younisuru"),
            bossQuizTitle = "Golden Pavilion Keigo Test",
            bossQuestions = listOf(
                QuizQuestion("b7_1", "दूसरे व्यक्ति के सम्मान के लिए 'खाना' की Keigo क्रिया है:", options = listOf("召し上がる (めしあがる)", "たべる", "くう", "のむ"), correctIndex = 0, explanationHindi = "'召し上がる' उच्च सम्मानजनक (Sonkeigo) क्रिया है।")
            ),
            xpBonus = 110, coinBonus = 25
        ),
        AdventureWorld(
            worldIndex = 8, id = "world_8_osaka_district", name = "Osaka District", japaneseName = "大阪地区",
            hindiSubtitle = "उन्नत धाराप्रवाह जापानी (N2–N1 Master)", requiredLessonsToUnlock = 7, jlptFocus = JlptLevel.N2,
            linkedLessonIds = listOf("grammar_n2_1_nimokakawarazu", "grammar_n1_1_zaru_o_enai"),
            bossQuizTitle = "Osaka Grandmaster Finale",
            bossQuestions = listOf(
                QuizQuestion("b8_1", "'おおあめ にもかかわらず' का सही हिंदी अर्थ क्या है?", options = listOf("भारी बारिश के बावजूद", "भारी बारिश के कारण", "बारिश से पहले", "बारिश के बाद"), correctIndex = 0, explanationHindi = "'にもかかわらず' का अर्थ 'के बावजूद' होता है।"),
                QuizQuestion("b8_2", "'せざるを得ない' का भाव क्या है?", options = listOf("मजबूरी में करना ही पड़ता है", "करना मना है", "करना आसान है", "करने की ज़रूरत नहीं"), correctIndex = 0, explanationHindi = "JLPT N1 पैटर्न '〜ざるを得ない' विवशता दर्शाता है।")
            ),
            xpBonus = 150, coinBonus = 30
        )
    )

    val jlptMockQuestions: Map<JlptLevel, List<QuizQuestion>> = mapOf(
        JlptLevel.N5 to listOf(
            QuizQuestion("jm_n5_1", "सही रीडिंग चुनें: 毎日『学校』へ行きます。", options = listOf("がっこう", "だいがく", "ぎんこう", "びょういん"), correctIndex = 0, explanationHindi = "学校 = がっこう (स्कूल)।"),
            QuizQuestion("jm_n5_2", "रिक्त स्थान भरें: わたしは えき ___ ともだちに あいました。", options = listOf("で", "を", "へ", "が"), correctIndex = 0, explanationHindi = "मिलने की क्रिया का स्थान 'で' से दिखाया जाता है।"),
            QuizQuestion("jm_n5_3", "सही विशेषण रूप चुनें: きょうとは ___ まち です。", options = listOf("きれいな", "きれい", "きれいの", "きれいだ"), correctIndex = 0, explanationHindi = "きれい एक な-adjective है, संज्ञा से पहले 'な' लगता है।"),
            QuizQuestion("jm_n5_4", "'昨日 (きのう)' का सही अर्थ क्या है?", options = listOf("बीता हुआ कल", "आने वाला कल", "आज", "अगला सप्ताह"), correctIndex = 0, explanationHindi = "昨日 = बीता हुआ कल (Yesterday)।"),
            QuizQuestion("jm_n5_5", "'कृपया धीरे बोलिए' — सही वाक्य चुनें:", options = listOf("ゆっくり はなして ください。", "ゆっくり はなします ください。", "ゆっくり はなす ください。", "ゆっくり はなした ください。"), correctIndex = 0, explanationHindi = "विनम्र अनुरोध के लिए て-form + ください प्रयोग होता है।"),
            QuizQuestion("jm_n5_6", "सही कांजी अर्थ चुनें: 『三時』", options = listOf("3 बजे", "3 दिन", "3 महीने", "3 लोग"), correctIndex = 0, explanationHindi = "三 (तीन) + 時 (बजे) = 3 बजे (さんじ)।")
        ),
        JlptLevel.N4 to listOf(
            QuizQuestion("jm_n4_1", "सही रीडिंग चुनें: 『電車』で東京へ行きます。", options = listOf("でんしゃ", "でんわ", "じどうしゃ", "じてんしゃ"), correctIndex = 0, explanationHindi = "電車 = でんしゃ (ट्रेन)।"),
            QuizQuestion("jm_n4_2", "'अगर बारिश हुई तो मैं घर रहूँगा': あめが ___、いえに います。", options = listOf("ふったら", "ふるたら", "ふってら", "ふりたら"), correctIndex = 0, explanationHindi = "ふる का た-form 'ふった' + ら = ふったら।"),
            QuizQuestion("jm_n4_3", "दोस्त ने मुझे तोहफा दिया: ともだちが わたしに プレゼントを ___。", options = listOf("くれました", "あげました", "やりました", "しました"), correctIndex = 0, explanationHindi = "जब कोई मुझे दे तो 'くれる' लगता है।")
        ),
        JlptLevel.N3 to listOf(
            QuizQuestion("jm_n3_1", "सही अर्थ चुनें: 『夢』をかなえたいです。", options = listOf("सपना (Dream)", "सड़क (Road)", "मौसम (Weather)", "दुकान (Shop)"), correctIndex = 0, explanationHindi = "夢 (ゆめ) = सपना।"),
            QuizQuestion("jm_n3_2", "रोज़ाना व्यायाम करने की कोशिश करता हूँ: まいにち うんどう する ___ しています。", options = listOf("ように", "ために", "ことに", "わけに"), correctIndex = 0, explanationHindi = "'〜ようにしています' आदत बनाने के प्रयास को दर्शाता है।")
        ),
        JlptLevel.N2 to listOf(
            QuizQuestion("jm_n2_1", "सही व्याकरण चुनें: いそがしい ___、きて くれて ありがとう。", options = listOf("にもかかわらず", "にしたがって", "にかぎらず", "にそって"), correctIndex = 0, explanationHindi = "'にもかかわらず' = के बावजूद।"),
            QuizQuestion("jm_n2_2", "『経験』 का सही उच्चारण क्या है?", options = listOf("けいけん", "けいざい", "けんきゅう", "けいさつ"), correctIndex = 0, explanationHindi = "経験 (けいけん) = अनुभव।")
        ),
        JlptLevel.N1 to listOf(
            QuizQuestion("jm_n1_1", "सही रूप चुनें: じょうきょうが わるいので、けいかくを へんこう ___。", options = listOf("せざるを得ない", "しざるを得ない", "すざるを得ない", "するざるを得ない"), correctIndex = 0, explanationHindi = "'する' के साथ N1 पैटर्न हमेशा 'せざるを得ない' बनता है।"),
            QuizQuestion("jm_n1_2", "『伝統』 का सही अर्थ क्या है?", options = listOf("परंपरा (Tradition)", "बिजली (Electricity)", "संदेश (Message)", "नियम (Rule)"), correctIndex = 0, explanationHindi = "伝統 (でんとう) = परंपरा।")
        )
    )

    val missions: List<MissionDefinition> = listOf(
        MissionDefinition("daily_xp_50", "Earn 50 XP Today", "आज 50 XP कमाएँ", "DAILY", 50, 20, 5),
        MissionDefinition("daily_lesson_1", "Complete 1 Lesson", "आज कम से कम 1 पाठ पूरा करें", "DAILY", 1, 25, 5),
        MissionDefinition("daily_vocab_3", "Practice 3 Words", "शब्दकोश में 3 शब्द सहेजें या दोहराएँ", "DAILY", 3, 15, 5),
        MissionDefinition("weekly_lessons_5", "Weekly Scholar: 5 Lessons", "इस सप्ताह 5 पाठ पूरे करें", "WEEKLY", 5, 100, 20),
        MissionDefinition("ach_first_world", "Sakura Pioneer", "पहला एडवेंचर वर्ल्ड अनलॉक व पूरा करें", "ACHIEVEMENT", 1, 50, 15)
    )

    val offlinePacks: List<OfflinePackDefinition> = listOf(
        OfflinePackDefinition("pack_kana_core", "Hiragana & Katakana Complete Pack", "सभी 208 हीरागाना और काताकाना अक्षर + स्ट्रोक गाइड", JlptLevel.N5, 208, 420),
        OfflinePackDefinition("pack_n5_foundation", "JLPT N5 Complete Hindi Academy", "N5 व्याकरण, कांजी, शब्दावली, रीडिंग व मॉक टेस्ट", JlptLevel.N5, 120, 860),
        OfflinePackDefinition("pack_n4_elementary", "JLPT N4 Elementary Course Pack", "N4 व्याकरण, कांजी, यात्रा संवाद और सुनने के पाठ", JlptLevel.N4, 65, 640),
        OfflinePackDefinition("pack_n3_intermediate", "JLPT N3 Intermediate & Keigo Pack", "केइगो सम्मानजनक भाषा, रीडिंग और N3 अभ्यास", JlptLevel.N3, 45, 520),
        OfflinePackDefinition("pack_n2_n1_advanced", "JLPT N2–N1 Advanced Master Pack", "उन्नत व्याकरण, कांजी और परीक्षा रणनीतियाँ", JlptLevel.N1, 40, 480)
    )
}
