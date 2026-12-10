package com.example.data.curriculum

import com.example.data.model.JlptLevel
import com.example.data.model.VocabCategory
import com.example.data.model.VocabWord

object VocabularyCurriculum {

    val allWords: List<VocabWord> = listOf(
        // 1. GREETINGS
        VocabWord("v_greet_1", "おはようございます", "おはようございます", null, "Ohayou gozaimasu", "सुप्रभात (विनम्र)", "Good morning (polite)", VocabCategory.GREETINGS, JlptLevel.N5, "先生、おはようございます！", "Sensei, ohayou gozaimasu!", "सेंसई, सुप्रभात!"),
        VocabWord("v_greet_2", "こんにちは", "こんにちは", null, "Konnichiwa", "नमस्ते (दोपहर)", "Hello / Good afternoon", VocabCategory.GREETINGS, JlptLevel.N5, "こんにちは、お元気ですか。", "Konnichiwa, ogenki desu ka.", "नमस्ते, आप कैसे हैं?"),
        VocabWord("v_greet_3", "こんばんは", "こんばんは", null, "Konbanwa", "शुभ संध्या", "Good evening", VocabCategory.GREETINGS, JlptLevel.N5, "こんばんは、月がきれいですね。", "Konbanwa, tsuki ga kirei desu ne.", "शुभ संध्या, चाँद सुंदर है ना।"),
        VocabWord("v_greet_4", "ありがとうございます", "ありがとうございます", null, "Arigatou gozaimasu", "बहुत-बहुत धन्यवाद", "Thank you very much", VocabCategory.GREETINGS, JlptLevel.N5, "手伝ってくれてありがとうございます。", "Tetsudatte kurete arigatou gozaimasu.", "मदद करने के लिए बहुत धन्यवाद।"),
        VocabWord("v_greet_5", "すみません", "すみません", null, "Sumimasen", "माफ़ कीजिए / सुनिए", "Excuse me / Sorry", VocabCategory.GREETINGS, JlptLevel.N5, "すみません、駅はどこですか。", "Sumimasen, eki wa doko desu ka.", "सुनिए, स्टेशन कहाँ है?"),
        VocabWord("v_greet_6", "よろしくおねがいします", "よろしくおねがいします", "よろしくお願いします", "Yoroshiku onegaishimasu", "आपसे मिलकर खुशी हुई / कृपया सहयोग करें", "Nice to meet you / Please treat me well", VocabCategory.GREETINGS, JlptLevel.N5, "初めまして。よろしくお願いします。", "Hajimemashite. Yoroshiku onegaishimasu.", "पहली बार मिलकर खुशी हुई।"),

        // 2. FAMILY
        VocabWord("v_fam_1", "家族", "かぞく", "家族", "Kazoku", "परिवार", "Family", VocabCategory.FAMILY, JlptLevel.N5, "私の家族は四人です。", "Watashi no kazoku wa yonin desu.", "मेरे परिवार में चार लोग हैं।"),
        VocabWord("v_fam_2", "お母さん", "おかあさん", "お母さん", "Okaasan", "माँ", "Mother", VocabCategory.FAMILY, JlptLevel.N5, "お母さんの料理がおいしいです。", "Okaasan no ryouri ga oishii desu.", "माँ का खाना स्वादिष्ट है।"),
        VocabWord("v_fam_3", "お父さん", "おとうさん", "お父さん", "Otousan", "पिताजी", "Father", VocabCategory.FAMILY, JlptLevel.N5, "お父さんは会社員です。", "Otousan wa kaishain desu.", "पिताजी कंपनी कर्मचारी हैं।"),
        VocabWord("v_fam_4", "兄", "あに", "兄", "Ani", "बड़ा भाई (मेरा)", "Older brother (humble)", VocabCategory.FAMILY, JlptLevel.N5, "兄は東京に住んでいます。", "Ani wa Toukyou ni sunde imasu.", "मेरे बड़े भाई टोक्यो में रहते हैं।"),
        VocabWord("v_fam_5", "妹", "いもうと", "妹", "Imouto", "छोटी बहन", "Younger sister", VocabCategory.FAMILY, JlptLevel.N5, "妹は高校生です。", "Imouto wa koukousei desu.", "मेरी छोटी बहन हाई स्कूल में है।"),

        // 3. FOOD
        VocabWord("v_food_1", "ご飯", "ごはん", "ご飯", "Gohan", "पका चावल / भोजन", "Cooked rice / Meal", VocabCategory.FOOD, JlptLevel.N5, "朝ご飯を食べましたか。", "Asagohan o tabemashita ka.", "क्या आपने नाश्ता किया?"),
        VocabWord("v_food_2", "水", "みず", "水", "Mizu", "पानी", "Water", VocabCategory.FOOD, JlptLevel.N5, "お水をください。", "Omizu o kudasai.", "कृपया पानी दीजिए।"),
        VocabWord("v_food_3", "お茶", "おちゃ", "お茶", "Ocha", "ग्रीन टी / चाय", "Green tea", VocabCategory.FOOD, JlptLevel.N5, "熱いお茶を飲みます。", "Atsui ocha o nomimasu.", "मैं गरम चाय पीता हूँ।"),
        VocabWord("v_food_4", "寿司", "すし", "寿司", "Sushi", "सुशी", "Sushi", VocabCategory.FOOD, JlptLevel.N5, "日本のお寿司はおいしいです。", "Nihon no osushi wa oishii desu.", "जापान की सुशी स्वादिष्ट है।"),
        VocabWord("v_food_5", "果物", "くだもの", "果物", "Kudamono", "फल", "Fruit", VocabCategory.FOOD, JlptLevel.N5, "毎日果物を食べます。", "Mainichi kudamono o tabemasu.", "मैं रोज़ फल खाता हूँ।"),

        // 4. ANIMALS
        VocabWord("v_ani_1", "猫", "ねこ", "猫", "Neko", "बिल्ली", "Cat", VocabCategory.ANIMALS, JlptLevel.N5, "白い猫が寝ています。", "Shiroi neko ga nete imasu.", "सफ़ेद बिल्ली सो रही है।"),
        VocabWord("v_ani_2", "犬", "いぬ", "犬", "Inu", "कुत्ता", "Dog", VocabCategory.ANIMALS, JlptLevel.N5, "公園で犬と散歩します。", "Kouen de inu to sanpo shimasu.", "मैं पार्क में कुत्ते के साथ टहलता हूँ।"),
        VocabWord("v_ani_3", "鳥", "とり", "鳥", "Tori", "पक्षी", "Bird", VocabCategory.ANIMALS, JlptLevel.N5, "空に鳥が飛んでいます。", "Sora ni tori ga tonde imasu.", "आकाश में पक्षी उड़ रहे हैं।"),
        VocabWord("v_ani_4", "魚", "さかな", "魚", "Sakana", "मछली", "Fish", VocabCategory.ANIMALS, JlptLevel.N5, "川にきれいな魚がいます。", "Kawa ni kirei na sakana ga imasu.", "नदी में सुंदर मछलियाँ हैं।"),

        // 5. NUMBERS
        VocabWord("v_num_1", "一", "いち", "一", "Ichi", "एक (1)", "One", VocabCategory.NUMBERS, JlptLevel.N5, "一時半に会いましょう。", "Ichiji-han ni aimashou.", "डेढ़ बजे मिलते हैं।"),
        VocabWord("v_num_2", "五", "ご", "五", "Go", "पाँच (5)", "Five", VocabCategory.NUMBERS, JlptLevel.N5, "五分待ってください。", "Gofun matte kudasai.", "कृपया पाँच मिनट इंतज़ार करें।"),
        VocabWord("v_num_3", "十", "じゅう", "十", "Juu", "दस (10)", "Ten", VocabCategory.NUMBERS, JlptLevel.N5, "りんごを十個買いました。", "Ringo o jukko kaimashita.", "मैंने दस सेब खरीदे।"),
        VocabWord("v_num_4", "百", "ひゃく", "百", "Hyaku", "सौ (100)", "Hundred", VocabCategory.NUMBERS, JlptLevel.N5, "このお茶は百円です。", "Kono ocha wa hyaku-en desu.", "यह चाय सौ येन की है।"),
        VocabWord("v_num_5", "千", "せん", "千", "Sen", "हज़ार (1000)", "Thousand", VocabCategory.NUMBERS, JlptLevel.N5, "ラーメンは千円でした。", "Raamen wa sen-en deshita.", "रामेन एक हज़ार येन का था।"),

        // 6. TIME
        VocabWord("v_time_1", "今", "いま", "今", "Ima", "अभी", "Now", VocabCategory.TIME, JlptLevel.N5, "今、勉強しています。", "Ima, benkyou shite imasu.", "मैं अभी पढ़ाई कर रहा हूँ।"),
        VocabWord("v_time_2", "今日", "きょう", "今日", "Kyou", "आज", "Today", VocabCategory.TIME, JlptLevel.N5, "今日は火曜日です。", "Kyou wa kayoubi desu.", "आज मंगलवार है।"),
        VocabWord("v_time_3", "明日", "あした", "明日", "Ashita", "कल (आने वाला)", "Tomorrow", VocabCategory.TIME, JlptLevel.N5, "明日、京都へ行きます。", "Ashita, Kyouto e ikimasu.", "मैं कल क्योटो जाऊँगा।"),
        VocabWord("v_time_4", "昨日", "きのう", "昨日", "Kinou", "कल (बीता हुआ)", "Yesterday", VocabCategory.TIME, JlptLevel.N5, "昨日、雨が降りました。", "Kinou, ame ga furimashita.", "कल बारिश हुई थी।"),
        VocabWord("v_time_5", "毎日", "まいにち", "毎日", "Mainichi", "रोज़ाना", "Every day", VocabCategory.TIME, JlptLevel.N5, "毎日日本語を練習します。", "Mainichi Nihongo o renshuu shimasu.", "मैं रोज़ जापानी अभ्यास करता हूँ।"),

        // 7. SCHOOL
        VocabWord("v_sch_1", "学校", "がっこう", "学校", "Gakkou", "स्कूल", "School", VocabCategory.SCHOOL, JlptLevel.N5, "学校は八時半に始まります。", "Gakkou wa hachiji-han ni hajimarimasu.", "स्कूल साढ़े आठ बजे शुरू होता है।"),
        VocabWord("v_sch_2", "先生", "せんせい", "先生", "Sensei", "शिक्षक", "Teacher", VocabCategory.SCHOOL, JlptLevel.N5, "さくら先生に質問します。", "Sakura-sensei ni shitsumon shimasu.", "मैं सकुरा सेंसई से सवाल पूछता हूँ।"),
        VocabWord("v_sch_3", "学生", "がくせい", "学生", "Gakusei", "विद्यार्थी", "Student", VocabCategory.SCHOOL, JlptLevel.N5, "大学の学生です。", "Daigaku no gakusei desu.", "मैं विश्वविद्यालय का छात्र हूँ।"),
        VocabWord("v_sch_4", "試験", "しけん", "試験", "Shiken", "परीक्षा", "Exam", VocabCategory.SCHOOL, JlptLevel.N4, "来月、JLPTの試験があります。", "Raigetsu, JLPT no shiken ga arimasu.", "अगले महीने JLPT परीक्षा है।"),

        // 8. TRAVEL
        VocabWord("v_trv_1", "駅", "えき", "駅", "Eki", "रेलवे स्टेशन", "Train station", VocabCategory.TRAVEL, JlptLevel.N5, "次の駅で降ります。", "Tsugi no eki de orimasu.", "मैं अगले स्टेशन पर उतरूँगा।"),
        VocabWord("v_trv_2", "電車", "でんしゃ", "電車", "Densha", "ट्रेन", "Train", VocabCategory.TRAVEL, JlptLevel.N5, "日本の電車は速いです。", "Nihon no densha wa hayai desu.", "जापान की ट्रेनें तेज़ हैं।"),
        VocabWord("v_trv_3", "切符", "きっぷ", "切符", "Kippu", "टिकट", "Ticket", VocabCategory.TRAVEL, JlptLevel.N5, "大阪までの切符を買います。", "Oosaka made no kippu o kaimasu.", "मैं ओसाका तक का टिकट खरीदूँगा।"),
        VocabWord("v_trv_4", "空港", "くうこう", "空港", "Kuukou", "हवाई अड्डा", "Airport", VocabCategory.TRAVEL, JlptLevel.N4, "成田空港に着きました。", "Narita kuukou ni tsukimashita.", "हम नरीता एयरपोर्ट पहुँच गए।"),
        VocabWord("v_trv_5", "旅館", "りょかん", "旅館", "Ryokan", "पारंपरिक जापानी सराय", "Traditional Japanese inn", VocabCategory.TRAVEL, JlptLevel.N4, "京都の旅館に泊まりたいです。", "Kyouto no ryokan ni tomaritai desu.", "मैं क्योटो के रयोकान में ठहरना चाहता हूँ।"),

        // 9. SHOPPING
        VocabWord("v_shp_1", "お金", "おかね", "お金", "Okane", "पैसा", "Money", VocabCategory.SHOPPING, JlptLevel.N5, "お金を払います。", "Okane o haraimasu.", "मैं पैसे चुकाता हूँ।"),
        VocabWord("v_shp_2", "いくら", "いくら", null, "Ikura", "कितने का?", "How much?", VocabCategory.SHOPPING, JlptLevel.N5, "この鞄はいくらですか。", "Kono kaban wa ikura desu ka.", "यह बैग कितने का है?"),
        VocabWord("v_shp_3", "安い", "やすい", "安い", "Yasui", "सस्ता", "Cheap / Inexpensive", VocabCategory.SHOPPING, JlptLevel.N5, "この店は安くておいしいです。", "Kono mise wa yasukute oishii desu.", "यह दुकान सस्ती और स्वादिष्ट है।"),
        VocabWord("v_shp_4", "店", "みせ", "店", "Mise", "दुकान", "Shop / Store", VocabCategory.SHOPPING, JlptLevel.N5, "お土産の店を探しています。", "Omiyage no mise o sagashite imasu.", "मैं स्मृति चिह्न की दुकान ढूँढ रहा हूँ।"),

        // 10. TECHNOLOGY
        VocabWord("v_tech_1", "スマホ", "すまほ", null, "Sumaho", "स्मार्टफ़ोन", "Smartphone", VocabCategory.TECHNOLOGY, JlptLevel.N5, "スマホで日本語を学びます。", "Sumaho de Nihongo o manabimasu.", "मैं स्मार्टफ़ोन से जापानी सीखता हूँ।"),
        VocabWord("v_tech_2", "パソコン", "ぱそこん", null, "Pasokon", "कंप्यूटर / लैपटॉप", "Personal computer", VocabCategory.TECHNOLOGY, JlptLevel.N5, "パソコンでメールを書きます。", "Pasokon de meeru o kakimasu.", "मैं कंप्यूटर पर ईमेल लिखता हूँ।"),
        VocabWord("v_tech_3", "人工知能", "じんこうちのう", "人工知能", "Jinkou chinou", "कृत्रिम बुद्धिमत्ता (AI)", "Artificial Intelligence", VocabCategory.TECHNOLOGY, JlptLevel.N2, "人工知能は学習を助けます。", "Jinkou chinou wa gakushuu o tasukemasu.", "AI सीखने में मदद करता है।"),
        VocabWord("v_tech_4", "技術", "ぎじゅつ", "技術", "Gijutsu", "तकनीक / कौशल", "Technology / Technique", VocabCategory.TECHNOLOGY, JlptLevel.N3, "日本の技術は世界中で有名です。", "Nihon no gijutsu wa sekaijuu de yuumei desu.", "जापान की तकनीक दुनिया भर में प्रसिद्ध है।"),

        // 11. NATURE
        VocabWord("v_nat_1", "桜", "さくら", "桜", "Sakura", "चेरी ब्लॉसम", "Cherry blossom", VocabCategory.NATURE, JlptLevel.N5, "春に桜が咲きます。", "Haru ni sakura ga sakimasu.", "वसंत में सकुरा खिलते हैं।"),
        VocabWord("v_nat_2", "山", "やま", "山", "Yama", "पहाड़", "Mountain", VocabCategory.NATURE, JlptLevel.N5, "週末に山へ登ります。", "Shuumatsu ni yama e noborimasu.", "मैं वीकेंड पर पहाड़ चढ़ूँगा।"),
        VocabWord("v_nat_3", "海", "うみ", "海", "Umi", "समुद्र", "Sea / Ocean", VocabCategory.NATURE, JlptLevel.N5, "青い海が見えます。", "Aoi umi ga miemasu.", "नीला समुद्र दिखाई दे रहा है।"),
        VocabWord("v_nat_4", "天気", "てんき", "天気", "Tenki", "मौसम", "Weather", VocabCategory.NATURE, JlptLevel.N5, "明日の天気は晴れです。", "Ashita no tenki wa hare desu.", "कल मौसम साफ़ रहेगा।"),

        // 12. EMOTIONS
        VocabWord("v_emo_1", "嬉しい", "うれしい", "嬉しい", "Ureshii", "खुश", "Happy / Glad", VocabCategory.EMOTIONS, JlptLevel.N4, "合格してとても嬉しいです。", "Goukaku shite totemo ureshii desu.", "पास होकर मुझे बहुत खुशी हुई।"),
        VocabWord("v_emo_2", "楽しい", "たのしい", "楽しい", "Tanoshii", "मज़ेदार / आनंददायक", "Fun / Enjoyable", VocabCategory.EMOTIONS, JlptLevel.N5, "日本語の勉強は楽しいです。", "Nihongo no benkyou wa tanoshii desu.", "जापानी पढ़ना बहुत मज़ेदार है।"),
        VocabWord("v_emo_3", "優しい", "やさしい", "優しい", "Yasashii", "दयालु / कोमल", "Kind / Gentle", VocabCategory.EMOTIONS, JlptLevel.N4, "日本の人はとても優しいです。", "Nihon no hito wa totemo yasashii desu.", "जापान के लोग बहुत दयालु हैं।"),
        VocabWord("v_emo_4", "感動", "かんどう", "感動", "Kandou", "भावुक / गहरा प्रभाव", "Deeply moved", VocabCategory.EMOTIONS, JlptLevel.N3, "そのアニメに感動しました。", "Sono anime ni kandou shimashita.", "मैं उस एनीमे से बहुत भावुक हो गया।"),

        // 13. DAILY ACTIVITIES
        VocabWord("v_act_1", "起きる", "おきる", "起きる", "Okiru", "जागना / उठना", "To wake up", VocabCategory.DAILY_ACTIVITIES, JlptLevel.N5, "毎朝六時に起きます。", "Maiasa rokuji ni okimasu.", "मैं हर सुबह 6 बजे उठता हूँ।"),
        VocabWord("v_act_2", "勉強する", "べんきょうする", "勉強する", "Benkyou suru", "पढ़ाई करना", "To study", VocabCategory.DAILY_ACTIVITIES, JlptLevel.N5, "図書館で勉強します。", "Toshokan de benkyou shimasu.", "मैं लाइब्रेरी में पढ़ाई करता हूँ।"),
        VocabWord("v_act_3", "働く", "はたらく", "働く", "Hataraku", "काम करना", "To work", VocabCategory.DAILY_ACTIVITIES, JlptLevel.N5, "東京の会社で働いています。", "Toukyou no kaisha de hataraite imasu.", "मैं टोक्यो की कंपनी में काम करता हूँ।"),
        VocabWord("v_act_4", "散歩する", "さんぽする", "散歩する", "Sanpo suru", "टहलना", "To take a walk", VocabCategory.DAILY_ACTIVITIES, JlptLevel.N5, "夕方、川の近くを散歩します。", "Yuugata, kawa no chikaku o sanpo shimasu.", "शाम को मैं नदी के पास टहलता हूँ।"),

        // 14. VERBS
        VocabWord("v_vrb_1", "食べる", "たべる", "食べる", "Taberu", "खाना", "To eat", VocabCategory.VERBS, JlptLevel.N5, "一緒にラーメンを食べましょう。", "Issho ni raamen o tabemashou.", "चलो साथ में रामेन खाते हैं।"),
        VocabWord("v_vrb_2", "飲む", "のむ", "飲む", "Nomu", "पीना", "To drink", VocabCategory.VERBS, JlptLevel.N5, "抹茶を飲んでみたいです。", "Matcha o nonde mitai desu.", "मैं मच्चा चाय पीकर देखना चाहता हूँ।"),
        VocabWord("v_vrb_3", "話す", "はなす", "話す", "Hanasu", "बोलना / बात करना", "To speak / talk", VocabCategory.VERBS, JlptLevel.N5, "少しずつ日本語を話せます。", "Sukoshizutsu Nihongo o hanasemasu.", "मैं धीरे-धीरे जापानी बोल सकता हूँ।"),
        VocabWord("v_vrb_4", "書く", "かく", "書く", "Kaku", "लिखना", "To write", VocabCategory.VERBS, JlptLevel.N5, "ノートに漢字を書きます。", "Nooto ni kanji o kakimasu.", "मैं नोटबुक में कांजी लिखता हूँ।"),
        VocabWord("v_vrb_5", "聞く", "きく", "聞く", "Kiku", "सुनना / पूछना", "To listen / ask", VocabCategory.VERBS, JlptLevel.N5, "日本の音楽を聞きます。", "Nihon no ongaku o kikimasu.", "मैं जापानी संगीत सुनता हूँ।"),

        // 15. ADJECTIVES
        VocabWord("v_adj_1", "おいしい", "おいしい", "美味しい", "Oishii", "स्वादिष्ट", "Delicious", VocabCategory.ADJECTIVES, JlptLevel.N5, "カレーはとてもおいしいです。", "Karee wa totemo oishii desu.", "करी बहुत स्वादिष्ट है।"),
        VocabWord("v_adj_2", "きれい", "きれい", null, "Kirei", "सुंदर / साफ़", "Beautiful / Clean", VocabCategory.ADJECTIVES, JlptLevel.N5, "日本の街はとてもきれいです。", "Nihon no machi wa totemo kirei desu.", "जापान की सड़कें बहुत साफ़ और सुंदर हैं।"),
        VocabWord("v_adj_3", "新しい", "あたらしい", "新しい", "Atarashii", "नया", "New", VocabCategory.ADJECTIVES, JlptLevel.N5, "新しい言葉を覚えました。", "Atarashii kotoba o oboemashita.", "मैंने नए शब्द याद किए।"),
        VocabWord("v_adj_4", "難しい", "むずかしい", "難しい", "Muzukashii", "कठिन", "Difficult", VocabCategory.ADJECTIVES, JlptLevel.N5, "漢字は少し難しいですが、面白いです。", "Kanji wa sukoshi muzukashii desu ga, omoshiroi desu.", "कांजी थोड़ी कठिन है, लेकिन रोचक है।"),

        // 16. COMMON EXPRESSIONS
        VocabWord("v_exp_1", "いただきます", "いただきます", null, "Itadakimasu", "भोजन के लिए धन्यवाद (खाने से पहले)", "Thank you for the meal (before eating)", VocabCategory.COMMON_EXPRESSIONS, JlptLevel.N5, "いただきます！とてもおいしそうですね。", "Itadakimasu! Totemo oishisou desu ne.", "इतादाकिमासु! यह बहुत स्वादिष्ट दिख रहा है।"),
        VocabWord("v_exp_2", "ごちそうさまでした", "ごちそうさまでした", null, "Gochisousama deshita", "स्वादिष्ट भोजन के लिए धन्यवाद (खाने के बाद)", "Thank you for the feast (after eating)", VocabCategory.COMMON_EXPRESSIONS, JlptLevel.N5, "ごちそうさまでした。おいしかったです。", "Gochisousama deshita. Oishikatta desu.", "बहुत स्वादिष्ट भोजन था, धन्यवाद।"),
        VocabWord("v_exp_3", "頑張ってください", "がんばってください", "頑張ってください", "Ganbatte kudasai", "अपना सर्वश्रेष्ठ करें / शुभकामनाएँ", "Do your best / Good luck", VocabCategory.COMMON_EXPRESSIONS, JlptLevel.N5, "JLPTの試験、頑張ってください！", "JLPT no shiken, ganbatte kudasai!", "JLPT परीक्षा के लिए शुभकामनाएँ!"),
        VocabWord("v_exp_4", "大丈夫です", "だいじょうぶです", "大丈夫です", "Daijoubu desu", "सब ठीक है / कोई बात नहीं", "It's okay / I'm fine", VocabCategory.COMMON_EXPRESSIONS, JlptLevel.N5, "心配しないで、大丈夫ですよ。", "Shinpai shinaide, daijoubu desu yo.", "चिंता मत करो, सब ठीक है।"),
        VocabWord("v_exp_5", "一期一会", "いちごいちえ", "一期一会", "Ichigo ichie", "जीवन में एक बार मिलने वाला अनमोल अवसर", "Once-in-a-lifetime encounter", VocabCategory.COMMON_EXPRESSIONS, JlptLevel.N1, "一期一会の出会いを大切にします。", "Ichigo ichie no deai o taisetsu ni shimasu.", "मैं जीवन की हर अनमोल मुलाकात को सँजोता हूँ।")
    )
}
