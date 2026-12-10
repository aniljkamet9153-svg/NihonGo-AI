package com.example.data.curriculum

import com.example.data.model.GrammarExample
import com.example.data.model.GrammarLesson
import com.example.data.model.JlptLevel
import com.example.data.model.QuizQuestion

object GrammarCurriculum {

    val allLessons: List<GrammarLesson> = listOf(
        // ==================== N5 SEQUENTIAL GRAMMAR ====================
        GrammarLesson(
            id = "grammar_n5_1_desu",
            unitNumber = 1,
            topicTitle = "Basic Sentence Structure: A は B です (A is B)",
            jlptLevel = JlptLevel.N5,
            coinCost = 0,
            xpReward = 40,
            hindiExplanation = "जापानी और हिंदी वाक्य संरचना लगभग एक जैसी होती है! दोनों में क्रिया (Verb) वाक्य के अंत में आती है (Subject + Object + Verb)। 'は' (लिखते 'ha' हैं पर पार्टिकल के रूप में 'wa' पढ़ते हैं) विषय (Topic) बताता है और 'です (desu)' विनम्र 'है / हूँ' दर्शाता है।",
            japaneseStructure = "[Topic] は [Noun] です。",
            examples = listOf(
                GrammarExample(
                    japanese = "わたしは がくせい です。",
                    romaji = "Watashi wa gakusei desu.",
                    hindi = "मैं विद्यार्थी हूँ।",
                    english = "I am a student.",
                    wordByWordHindi = "わたし (मैं) + は (विषय चिह्न) + がくせい (विद्यार्थी) + です (हूँ)"
                ),
                GrammarExample(
                    japanese = "これは ほん です。",
                    romaji = "Kore wa hon desu.",
                    hindi = "यह किताब है।",
                    english = "This is a book.",
                    wordByWordHindi = "これ (यह) + は (विषय) + ほん (किताब) + です (है)"
                )
            ),
            commonMistakesHindi = listOf(
                "पार्टिकल 'は' को 'ha' न पढ़ें — वाक्य में विषय के बाद इसे हमेशा 'wa' पढ़ा जाता है।",
                "'です' का प्रयोग केवल विनम्र वाक्यों में करें; नकारात्मक बनाने के लिए 'ではありません (dewa arimasen)' लगाएँ।"
            ),
            exercises = listOf(
                QuizQuestion(
                    id = "gq_n5_1_1",
                    prompt = "'मैं शिक्षक हूँ' को जापानी में सही कैसे लिखेंगे?",
                    japanesePrompt = "わたし ___ せんせい です。",
                    romajiHint = "Watashi ___ sensei desu.",
                    options = listOf("は (wa)", "を (o)", "に (ni)", "で (de)"),
                    correctIndex = 0,
                    explanationHindi = "विषय (Topic) बताने के लिए 'は (wa)' का उपयोग होता है: わたしは せんせい です।"
                ),
                QuizQuestion(
                    id = "gq_n5_1_2",
                    prompt = "'これは ペン です' का सही हिंदी अर्थ क्या है?",
                    options = listOf("यह कलम है।", "यह किताब है।", "वह स्कूल है।", "मैं छात्र हूँ।"),
                    correctIndex = 0,
                    explanationHindi = "これ = यह, ペン = कलम, です = है।"
                )
            )
        ),
        GrammarLesson(
            id = "grammar_n5_2_ka_no",
            unitNumber = 2,
            topicTitle = "Questions (か) & Possession (の)",
            jlptLevel = JlptLevel.N5,
            coinCost = 0,
            xpReward = 40,
            hindiExplanation = "किसी भी विनम्र वाक्य के अंत में 'か (ka)' जोड़ने से वह प्रश्न बन जाता है (जापानी में '?' लगाना अनिवार्य नहीं)। वहीं 'の (no)' हिंदी के 'का / की / के' जैसा संबंध दिखाता है।",
            japaneseStructure = "[Sentence] か。  |  [Noun 1] の [Noun 2]",
            examples = listOf(
                GrammarExample(
                    japanese = "あなたは にほんじん ですか。",
                    romaji = "Anata wa Nihonjin desu ka.",
                    hindi = "क्या आप जापानी हैं?",
                    english = "Are you Japanese?",
                    wordByWordHindi = "あなた (आप) + は (विषय) + にほんじん (जापानी) + です (हैं) + か (क्या?)"
                ),
                GrammarExample(
                    japanese = "わたしの にほんごの ほん です。",
                    romaji = "Watashi no Nihongo no hon desu.",
                    hindi = "यह मेरी जापानी भाषा की किताब है।",
                    english = "It is my Japanese book.",
                    wordByWordHindi = "わたし (मैं) + の (मेरी) + にほんご (जापानी) + の (की) + ほん (किताब) + です (है)"
                )
            ),
            commonMistakesHindi = listOf(
                "जापानी में 'か' पहले से ही प्रश्नवाचक है, इसलिए इसके साथ विनम्र लेखन में '।' (पूर्ण विराम) ही काफी है।",
                "'A の B' में मुख्य वस्तु हमेशा बाद में (B) आती है, बिल्कुल हिंदी 'A की B' की तरह।"
            ),
            exercises = listOf(
                QuizQuestion(
                    id = "gq_n5_2_1",
                    prompt = "'मेरे दोस्त का नाम' के लिए सही पार्टिकल चुनें:",
                    japanesePrompt = "ともだち ___ なまえ",
                    romajiHint = "Tomodachi ___ namae",
                    options = listOf("の (no)", "か (ka)", "を (o)", "へ (e)"),
                    correctIndex = 0,
                    explanationHindi = "'का / के / की' संबंध बताने के लिए 'の' लगता है: ともだち の なまえ।"
                )
            )
        ),
        GrammarLesson(
            id = "grammar_n5_3_particles_core",
            unitNumber = 3,
            topicTitle = "Core Particles: が, を, に, で, へ, と, も",
            jlptLevel = JlptLevel.N5,
            coinCost = 15,
            xpReward = 50,
            hindiExplanation = "पार्टिकल्स जापानी व्याकरण की रीढ़ हैं — ये हिंदी के कारक चिह्नों (ने, को, में, से, पर, और, भी) की तरह काम करते हैं:\n• が (ga): मुख्य कर्ता या पसंद/अस्तित्व दिखाता है।\n• を (o): कर्म (Object) — क्या खाया/पढ़ा।\n• に (ni): समय, लक्ष्य या स्थिर स्थान।\n• で (de): कार्य करने का स्थान या साधन (बस से)।\n• へ (e): दिशा (की ओर)।\n• と (to): और / के साथ।\n• も (mo): भी (Also)।",
            japaneseStructure = "Subject は/が + Place で + Object を + Verb",
            examples = listOf(
                GrammarExample(
                    japanese = "カフェで コーヒーを のみます。",
                    romaji = "Kafe de koohii o nomimasu.",
                    hindi = "मैं कैफ़े में कॉफ़ी पीता हूँ।",
                    english = "I drink coffee at the cafe.",
                    wordByWordHindi = "カフェ (कैफ़े) + で (में-क्रिया स्थान) + コーヒー (कॉफ़ी) + を (कर्म) + のみます (पीता हूँ)"
                ),
                GrammarExample(
                    japanese = "ともだちと とうきょうへ いきます。",
                    romaji = "Tomodachi to Toukyou e ikimasu.",
                    hindi = "मैं दोस्त के साथ टोक्यो जाता हूँ।",
                    english = "I go to Tokyo with my friend.",
                    wordByWordHindi = "ともだち (दोस्त) + と (के साथ) + とうきょう (टोक्यो) + へ (की ओर) + いきます (जाता हूँ)"
                )
            ),
            commonMistakesHindi = listOf(
                "स्थान पर कोई काम (खाना, पढ़ना) हो रहा हो तो 'に' नहीं बल्कि 'で' का प्रयोग करें।",
                "'も (भी)' लगाने पर 'は' या 'を' हट जाता है — 'わたしも' सही है, 'わたしはも' गलत है।"
            ),
            exercises = listOf(
                QuizQuestion(
                    id = "gq_n5_3_1",
                    prompt = "'मैं लाइब्रेरी में पढ़ाई करता हूँ' — सही पार्टिकल चुनें:",
                    japanesePrompt = "としょかん ___ べんきょう します。",
                    romajiHint = "Toshokan ___ benkyou shimasu.",
                    options = listOf("で (de)", "を (o)", "の (no)", "へ (e)"),
                    correctIndex = 0,
                    explanationHindi = "जहाँ कोई सक्रिय कार्य (पढ़ाई) किया जाए, उस स्थान के साथ 'で (de)' लगता है।"
                ),
                QuizQuestion(
                    id = "gq_n5_3_2",
                    prompt = "'मैं सुशी खाता हूँ' में Object पार्टिकल क्या होगा?",
                    japanesePrompt = "すし ___ たべます。",
                    romajiHint = "Sushi ___ tabemasu.",
                    options = listOf("を (o)", "で (de)", "と (to)", "に (ni)"),
                    correctIndex = 0,
                    explanationHindi = "सीधे कर्म (Direct Object) के बाद 'を (o)' का प्रयोग होता है।"
                )
            )
        ),
        GrammarLesson(
            id = "grammar_n5_4_adjectives",
            unitNumber = 4,
            topicTitle = "Adjectives: い-Adjectives & な-Adjectives",
            jlptLevel = JlptLevel.N5,
            coinCost = 15,
            xpReward = 45,
            hindiExplanation = "जापानी में दो प्रकार के विशेषण (Adjectives) होते हैं:\n1. い-विशेषण (जैसे おいしい स्वादिष्ट, たかい ऊँचा): ये 'い' पर समाप्त होते हैं। नकारात्मक में 'い' हटाकर 'くないです' लगाते हैं।\n2. な-विशेषण (जैसे きれい सुंदर, しずか शांत): संज्ञा (Noun) से पहले लगाने पर 'な' जुड़ता है, जैसे 'しずかな まち' (शांत शहर)।",
            japaneseStructure = "い-Adj + Noun  |  な-Adj + な + Noun",
            examples = listOf(
                GrammarExample(
                    japanese = "この ラーメンは おいしい です。",
                    romaji = "Kono raamen wa oishii desu.",
                    hindi = "यह रामेन स्वादिष्ट है।",
                    english = "This ramen is delicious.",
                    wordByWordHindi = "この (यह) + ラーメン (रामेन) + は + おいしい (स्वादिष्ट) + です (है)"
                ),
                GrammarExample(
                    japanese = "きょうとは しずかな まち です。",
                    romaji = "Kyouto wa shizuka na machi desu.",
                    hindi = "क्योटो एक शांत शहर है।",
                    english = "Kyoto is a quiet city.",
                    wordByWordHindi = "きょうと (क्योटो) + は + しずかな (शांत) + まち (शहर) + です (है)"
                )
            ),
            commonMistakesHindi = listOf(
                "'きれい (kirei - सुंदर)' और 'ゆうめい (yuumei - प्रसिद्ध)' के अंत में 'い' है, फिर भी ये な-विशेषण हैं! इसलिए 'きれいな はな' बोलें।",
                "'いい (अच्छा)' का नकारात्मक 'いくない' नहीं बल्कि 'よくないです' होता है।"
            ),
            exercises = listOf(
                QuizQuestion(
                    id = "gq_n5_4_1",
                    prompt = "'सुंदर फूल' को जापानी में सही कैसे लिखेंगे?",
                    options = listOf("きれいな はな", "きれい はな", "きれいの はな", "きれい な はな です"),
                    correctIndex = 0,
                    explanationHindi = "'きれい' एक な-विशेषण है, इसलिए संज्ञा (はな) से पहले 'な' जुड़ता है: きれいな はな।"
                )
            )
        ),
        GrammarLesson(
            id = "grammar_n5_5_masu_tenses",
            unitNumber = 5,
            topicTitle = "Verb Masu-Form: Present, Negative & Past Tenses",
            jlptLevel = JlptLevel.N5,
            coinCost = 15,
            xpReward = 50,
            hindiExplanation = "विनम्र जापानी क्रियाएँ 'ます (masu)' रूप से बनती हैं:\n• वर्तमान/भविष्य (+): 〜ます (खाता हूँ / खाऊँगा)\n• वर्तमान/भविष्य (-): 〜ません (नहीं खाता)\n• भूतकाल (+): 〜ました (खाया)\n• भूतकाल (-): 〜ませんでした (नहीं खाया)",
            japaneseStructure = "Stem + ます / ません / ました / ませんでした",
            examples = listOf(
                GrammarExample(
                    japanese = "きのう すしを たべました。",
                    romaji = "Kinou sushi o tabemashita.",
                    hindi = "कल मैंने सुशी खाई।",
                    english = "I ate sushi yesterday.",
                    wordByWordHindi = "きのう (कल) + すし (सुशी) + を + たべました (खाई - Past)"
                ),
                GrammarExample(
                    japanese = "コーヒーは のみませんでした。",
                    romaji = "Koohii wa nomimasen deshita.",
                    hindi = "मैंने कॉफ़ी नहीं पी।",
                    english = "I did not drink coffee.",
                    wordByWordHindi = "コーヒー (कॉफ़ी) + は + のみませんでした (नहीं पी - Past Negative)"
                )
            ),
            commonMistakesHindi = listOf(
                "जापानी में वर्तमान और भविष्य काल के लिए एक ही '〜ます' रूप प्रयोग होता है; समय शब्द (あした / まいにち) से अंतर समझ आता है।"
            ),
            exercises = listOf(
                QuizQuestion(
                    id = "gq_n5_5_1",
                    prompt = "'いきます (जाता हूँ)' का भूतकाल नकारात्मक (नहीं गया) क्या होगा?",
                    options = listOf("いきませんでした", "いきません", "いきました", "いかないでした"),
                    correctIndex = 0,
                    explanationHindi = "विनम्र भूतकाल नकारात्मक बनाने के लिए '〜ませんでした' जोड़ा जाता है: いきませんでした।"
                )
            )
        ),
        GrammarLesson(
            id = "grammar_n5_6_te_form",
            unitNumber = 6,
            topicTitle = "The Magic て-Form (Requests & Ongoing Action 〜ています)",
            jlptLevel = JlptLevel.N5,
            coinCost = 15,
            xpReward = 55,
            hindiExplanation = "て-फॉर्म जापानी का सबसे उपयोगी रूप है! इससे आप:\n1. विनम्र अनुरोध कर सकते हैं: 〜てください (कृपया करें)\n2. लगातार चलती क्रिया बता सकते हैं: 〜ています (कर रहा हूँ)\n3. दो क्रियाओं को क्रम से जोड़ सकते हैं (खाकर सोया)।",
            japaneseStructure = "Verb (て-form) + ください / います",
            examples = listOf(
                GrammarExample(
                    japanese = "ゆっくり はなして ください。",
                    romaji = "Yukkuri hanashite kudasai.",
                    hindi = "कृपया धीरे बोलिए।",
                    english = "Please speak slowly.",
                    wordByWordHindi = "ゆっくり (धीरे) + はなして (बोलकर/て-form) + ください (कृपया)"
                ),
                GrammarExample(
                    japanese = "いま にほんごを べんきょうして います。",
                    romaji = "Ima Nihongo o benkyou shite imasu.",
                    hindi = "मैं अभी जापानी पढ़ रहा हूँ।",
                    english = "I am studying Japanese now.",
                    wordByWordHindi = "いま (अभी) + にほんご (जापानी) + を + べんきょうして います (पढ़ रहा हूँ)"
                )
            ),
            commonMistakesHindi = listOf(
                "Group 1 (u-verbs) में 'いく (जाना)' का て-form अपवाद है — यह 'いいて' नहीं बल्कि 'いって (itte)' होता है!"
            ),
            exercises = listOf(
                QuizQuestion(
                    id = "gq_n5_6_1",
                    prompt = "'कृपया यहाँ लिखिए' — सही विकल्प चुनें:",
                    japanesePrompt = "ここに ___ ください。(かく = लिखना)",
                    options = listOf("かいて", "かって", "かんで", "かして"),
                    correctIndex = 0,
                    explanationHindi = "'く' पर खत्म होने वाली क्रियाओं का て-form 'いて' बनता है: かく -> かいて।"
                )
            )
        ),
        GrammarLesson(
            id = "grammar_n5_7_dict_casual",
            unitNumber = 7,
            topicTitle = "Dictionary Form (辞書形) & Casual vs Polite Japanese",
            jlptLevel = JlptLevel.N5,
            coinCost = 15,
            xpReward = 50,
            hindiExplanation = "शब्दकोश रूप (Dictionary Form) क्रिया का मूल अनौपचारिक (Casual) रूप है जिसका उपयोग दोस्तों/परिवार से बात करने और '〜ことができます (कर सकता हूँ)' जैसे पैटर्न बनाने में होता है।",
            japaneseStructure = "Polite: たべます -> Dictionary: たべる (खाना)",
            examples = listOf(
                GrammarExample(
                    japanese = "わたしの しゅみは りょりする こと です。",
                    romaji = "Watashi no shumi wa ryouri suru koto desu.",
                    hindi = "मेरा शौक खाना पकाना है।",
                    english = "My hobby is cooking.",
                    wordByWordHindi = "わたしの しゅみ (मेरा शौक) + は + りょりする (खाना पकाना) + こと (कार्य) + です (है)"
                )
            ),
            commonMistakesHindi = listOf(
                "अजनबियों, बड़ों या शिक्षक से हमेशा Polite (ます/です) रूप बोलें; Casual रूप केवल करीबी दोस्तों के लिए रखें।"
            ),
            exercises = listOf(
                QuizQuestion(
                    id = "gq_n5_7_1",
                    prompt = "'のみます (पीना)' का Dictionary Form क्या है?",
                    options = listOf("のむ", "のめる", "のんで", "のまない"),
                    correctIndex = 0,
                    explanationHindi = "のみます (mi -> mu) का शब्दकोश रूप 'のむ (nomu)' होता है।"
                )
            )
        ),

        // ==================== N4 INTERMEDIATE FOUNDATION ====================
        GrammarLesson(
            id = "grammar_n4_1_potential",
            unitNumber = 8,
            topicTitle = "Potential Form (〜られる / 〜える — Can Do)",
            jlptLevel = JlptLevel.N4,
            coinCost = 15,
            xpReward = 60,
            hindiExplanation = "अपनी क्षमता ('मैं ... कर सकता हूँ') बताने के लिए Potential Form लगता है। Ru-verbs में 'る' हटाकर 'られる', U-verbs में अंतिम 'u' स्वर को 'e + る' में बदलते हैं (のむ -> のめる)।",
            japaneseStructure = "[Object] が + Verb (Potential)",
            examples = listOf(
                GrammarExample(
                    japanese = "わたしは かんじが よめます。",
                    romaji = "Watashi wa kanji ga yomemasu.",
                    hindi = "मैं कांजी पढ़ सकता हूँ।",
                    english = "I can read Kanji.",
                    wordByWordHindi = "わたし (मैं) + は + かんじ (कांजी) + が + よめます (पढ़ सकता हूँ)"
                )
            ),
            commonMistakesHindi = listOf(
                "Potential verb के साथ अक्सर 'を' की जगह 'が' पार्टिकल का प्रयोग होता है।"
            ),
            exercises = listOf(
                QuizQuestion(
                    id = "gq_n4_1_1",
                    prompt = "'はなす (बोलना)' का Potential Form (बोल सकता हूँ) क्या है?",
                    options = listOf("はなせる", "はなさる", "はなした", "はなして"),
                    correctIndex = 0,
                    explanationHindi = "U-verb 'はなす' में su -> se + ru = はなせる (बोल सकता हूँ) बनता है।"
                )
            )
        ),
        GrammarLesson(
            id = "grammar_n4_2_conditionals",
            unitNumber = 9,
            topicTitle = "Conditionals (〜たら / 〜ば — If / When)",
            jlptLevel = JlptLevel.N4,
            coinCost = 15,
            xpReward = 60,
            hindiExplanation = "'अगर / जब' शर्त बताने के लिए '〜たら (tara)' सबसे बहुमुखी है। यह भूतकाल के casual रूप (た-form) में 'ら' जोड़कर बनता है।",
            japaneseStructure = "Verb/Adj (た-form) + ら、Result",
            examples = listOf(
                GrammarExample(
                    japanese = "にほんへ いったら、ふじさんを みたいです。",
                    romaji = "Nihon e ittara, Fujisan o mitai desu.",
                    hindi = "अगर मैं जापान जाऊँ, तो माउंट फ़ूजी देखना चाहता हूँ।",
                    english = "If I go to Japan, I want to see Mt. Fuji.",
                    wordByWordHindi = "にほんへ (जापान) + いったら (गया तो/जाने पर) + ふじさんを (माउंट फ़ूजी) + みたいです (देखना चाहता हूँ)"
                )
            ),
            commonMistakesHindi = listOf(
                "'たら' में भूतकाल रूप दिखता है, लेकिन इसका अर्थ भविष्य की शर्त होता है।"
            ),
            exercises = listOf(
                QuizQuestion(
                    id = "gq_n4_2_1",
                    prompt = "'समय मिला तो (अगर समय हो)' को जापानी में कैसे कहेंगे?",
                    options = listOf("じかんが あったら", "じかんが あるたら", "じかんが あってら", "じかんが ないば"),
                    correctIndex = 0,
                    explanationHindi = "'ある' का た-form 'あった' है, उसमें 'ら' जोड़ने पर 'あったら' बनता है।"
                )
            )
        ),
        GrammarLesson(
            id = "grammar_n4_3_giving_receiving",
            unitNumber = 10,
            topicTitle = "Giving & Receiving (あげる, もらう, くれる)",
            jlptLevel = JlptLevel.N4,
            coinCost = 15,
            xpReward = 65,
            hindiExplanation = "जापानी में देने-लेने के लिए दृष्टिकोण महत्वपूर्ण है:\n• あげる: मैं (या कोई) किसी और को देता है।\n• くれる: कोई अन्य व्यक्ति मुझे (या मेरे परिवार को) देता है।\n• もらう: प्राप्तकर्ता (मैं) किसी से पाता है।",
            japaneseStructure = "A は B に Present を あげる / くれる / もらう",
            examples = listOf(
                GrammarExample(
                    japanese = "ともだちが わたしに プレゼントを くれました。",
                    romaji = "Tomodachi ga watashi ni purezento o kuremashita.",
                    hindi = "मेरे दोस्त ने मुझे उपहार दिया।",
                    english = "My friend gave me a present.",
                    wordByWordHindi = "ともだちが (दोस्त ने) + わたしに (मुझे) + プレゼントを (उपहार) + くれました (दिया)"
                )
            ),
            commonMistakesHindi = listOf(
                "जब कोई आपको कुछ दे तो कभी 'あげる' न बोलें — हमेशा 'くれる' का प्रयोग करें!"
            ),
            exercises = listOf(
                QuizQuestion(
                    id = "gq_n4_3_1",
                    prompt = "'सेंसई ने मुझे किताब दी' — सही क्रिया चुनें:",
                    japanesePrompt = "せんせいが わたしに ほんを ___。",
                    options = listOf("くれました", "あげました", "もらいました", "しました"),
                    correctIndex = 0,
                    explanationHindi = "क्योंकि देने वाला 'せんせい' है और प्राप्त करने वाला 'わたし (मैं)' है, इसलिए 'くれました' सही है।"
                )
            )
        ),
        GrammarLesson(
            id = "grammar_n4_4_passive_causative",
            unitNumber = 11,
            topicTitle = "Passive (〜られる) & Causative (〜させる)",
            jlptLevel = JlptLevel.N4,
            coinCost = 15,
            xpReward = 65,
            hindiExplanation = "Passive (कर्मवाच्य) बताता है कि किसी के द्वारा कार्य किया गया (जैसे 'शिक्षक द्वारा तारीफ़ की गई')। Causative (प्रेरणार्थक) बताता है कि किसी से काम करवाया या अनुमति दी गई।",
            japaneseStructure = "Passive: A は B に Verb(られる) | Causative: A は B に Verb(させる)",
            examples = listOf(
                GrammarExample(
                    japanese = "わたしは せんせいに ほめられました。",
                    romaji = "Watashi wa sensei ni homeraremashita.",
                    hindi = "शिक्षक ने मेरी तारीफ़ की (मुझे तारीफ़ मिली)।",
                    english = "I was praised by the teacher.",
                    wordByWordHindi = "わたしは (मुझे) + せんせいに (शिक्षक द्वारा) + ほめられました (प्रशंसा की गई)"
                )
            ),
            commonMistakesHindi = listOf(
                "Passive वाक्य में कर्ता (किसके द्वारा) के साथ हमेशा 'に' पार्टिकल आता है।"
            ),
            exercises = listOf(
                QuizQuestion(
                    id = "gq_n4_4_1",
                    prompt = "'तबेरु (खाना)' का Causative (खिलाना / खाने देना) रूप क्या है?",
                    options = listOf("たべさせる", "たべられる", "たべている", "たべたい"),
                    correctIndex = 0,
                    explanationHindi = "Ru-verb में 'る' हटाकर 'させる' जोड़ने से Causative बनता है: たべさせる।"
                )
            )
        ),

        // ==================== N3, N2, N1 ADVANCED GRAMMAR ====================
        GrammarLesson(
            id = "grammar_n3_1_keigo",
            unitNumber = 12,
            topicTitle = "Honorifics & Keigo (尊敬語 & 謙譲語)",
            jlptLevel = JlptLevel.N3,
            coinCost = 15,
            xpReward = 70,
            hindiExplanation = "जापानी संस्कृति में सम्मानजनक भाषा (Keigo - 敬語) बहुत महत्वपूर्ण है। Sonkeigo (尊敬語) दूसरे व्यक्ति के कार्य को ऊँचा उठाता है (जैसे いきます -> いらっしゃいます), जबकि Kenjougo (謙譲語) अपने कार्य को विनम्र बनाता है (いきます -> まいります)।",
            japaneseStructure = "お + Verb Stem + になる (Honorific) | お + Verb Stem + する (Humble)",
            examples = listOf(
                GrammarExample(
                    japanese = "しゃちょうは もう おかえりに なりました。",
                    romaji = "Shachou wa mou okaeri ni narimashita.",
                    hindi = "कंपनी अध्यक्ष पहले ही लौट चुके हैं।",
                    english = "The company president has already returned.",
                    wordByWordHindi = "しゃちょう (अध्यक्ष) + は + もう (पहले ही) + おかえりに なりました (सम्मानपूर्वक लौट गए)"
                )
            ),
            commonMistakesHindi = listOf(
                "अपने खुद के कार्यों के लिए कभी भी Sonkeigo (जैसे いらっしゃる) का प्रयोग न करें।"
            ),
            exercises = listOf(
                QuizQuestion(
                    id = "gq_n3_1_1",
                    prompt = "'食べる (खाना)' का सम्मानजनक (Honorific) रूप कौन-सा है?",
                    options = listOf("召し上がる (めしあがる)", "いただく", "まいる", "いたす"),
                    correctIndex = 0,
                    explanationHindi = "'召し上がる (meshiagaru)' Honorific (दूसरे के लिए) है, जबकि 'いただく' Humble (अपने लिए) है।"
                )
            )
        ),
        GrammarLesson(
            id = "grammar_n3_2_younisuru",
            unitNumber = 13,
            topicTitle = "Making an Effort (〜ようにする)",
            jlptLevel = JlptLevel.N3,
            coinCost = 15,
            xpReward = 70,
            hindiExplanation = "'〜ようにする' का अर्थ है 'किसी आदत को अपनाने की कोशिश करना / ध्यान रखना कि ऐसा हो'।",
            japaneseStructure = "Verb (Dictionary / ない-form) + ようにする",
            examples = listOf(
                GrammarExample(
                    japanese = "まいにち にほんごを はなす ように して います。",
                    romaji = "Mainichi Nihongo o hanasu you ni shite imasu.",
                    hindi = "मैं रोज़ जापानी बोलने की कोशिश करता हूँ।",
                    english = "I try to speak Japanese every day.",
                    wordByWordHindi = "まいにち (रोज़) + にほんごを (जापानी) + はなす (बोलना) + ように しています (कोशिश करता हूँ)"
                )
            ),
            commonMistakesHindi = listOf(
                "लगातार जारी आदत के लिए 'ように する' के बजाय 'ように して います' का प्रयोग अधिक प्राकृतिक है।"
            ),
            exercises = listOf(
                QuizQuestion(
                    id = "gq_n3_2_1",
                    prompt = "'मैं देर न करने की कोशिश करता हूँ' के लिए सही वाक्य चुनें:",
                    options = listOf("おくれない ように して います。", "おくれた ように して います。", "おくれて ように して います。", "おくれよう に します。"),
                    correctIndex = 0,
                    explanationHindi = "नकारात्मक आदत के लिए ない-form + ようにしています का प्रयोग होता है।"
                )
            )
        ),
        GrammarLesson(
            id = "grammar_n2_1_nimokakawarazu",
            unitNumber = 14,
            topicTitle = "Despite / Regardless of (〜にもかかわらず)",
            jlptLevel = JlptLevel.N2,
            coinCost = 15,
            xpReward = 80,
            hindiExplanation = "औपचारिक लेखन और समाचारों में 'के बावजूद' (Despite) व्यक्त करने के लिए '〜にもかかわらず' का उपयोग होता है।",
            japaneseStructure = "Noun / Plain Form + にもかかわらず",
            examples = listOf(
                GrammarExample(
                    japanese = "おおあめ にもかかわらず、たくさんの ひとが きました。",
                    romaji = "Ooame ni mo kakawarazu, takusan no hito ga kimashita.",
                    hindi = "भारी बारिश के बावजूद बहुत से लोग आए।",
                    english = "Despite the heavy rain, many people came.",
                    wordByWordHindi = "おおあめ (भारी बारिश) + にもかかわらず (के बावजूद) + たくさんの ひと (बहुत लोग) + が きました (आए)"
                )
            ),
            commonMistakesHindi = listOf(
                "संज्ञा (Noun) और な-विशेषण के बाद 'な' या 'だ' नहीं लगता — सीधे 'にもかかわらず' जुड़ता है।"
            ),
            exercises = listOf(
                QuizQuestion(
                    id = "gq_n2_1_1",
                    prompt = "'व्यस्त होने के बावजूद उन्होंने मदद की' — सही जोड़ चुनें:",
                    japanesePrompt = "いそがしい ___、てつだって くれました。",
                    options = listOf("にもかかわらず", "にしたがって", "おかげで", "かわりに"),
                    correctIndex = 0,
                    explanationHindi = "'के बावजूद' के लिए 'にもかかわらず' सही N2 व्याकरण पैटर्न है।"
                )
            )
        ),
        GrammarLesson(
            id = "grammar_n1_1_zaru_o_enai",
            unitNumber = 15,
            topicTitle = "No Choice But To (〜ざるを得ない)",
            jlptLevel = JlptLevel.N1,
            coinCost = 15,
            xpReward = 90,
            hindiExplanation = "उन्नत (N1) औपचारिक अभिव्यक्ति '〜ざるを得ない (zaru o enai)' का अर्थ है 'मजबूरी में करना ही पड़ता है / कोई अन्य विकल्प नहीं है'। यह क्रिया के ない-stem में जुड़ता है ('する' -> 'せざるを得ない')।",
            japaneseStructure = "Verb (ない-stem) + ざるを得ない (する -> せざるを得ない)",
            examples = listOf(
                GrammarExample(
                    japanese = "たいふうなので、りょこうを ちゅうし せざるを えません。",
                    romaji = "Taifuu na node, ryokou o chuushi sezaru o emasen.",
                    hindi = "तूफ़ान के कारण हमें यात्रा रद्द करनी ही पड़ेगी।",
                    english = "Because of the typhoon, we have no choice but to cancel the trip.",
                    wordByWordHindi = "たいふうなので (तूफ़ान के कारण) + りょこうを (यात्रा) + ちゅうし (रद्द) + せざるをえません (करनी ही पड़ेगी)"
                )
            ),
            commonMistakesHindi = listOf(
                "'する' का रूप 'しざるを得ない' नहीं, बल्कि 'せざるを得ない' होता है — यह JLPT N1 का प्रसिद्ध प्रश्न है!"
            ),
            exercises = listOf(
                QuizQuestion(
                    id = "gq_n1_1_1",
                    prompt = "'する' क्रिया के साथ '〜ざるを得ない' का सही रूप क्या है?",
                    options = listOf("せざるを得ない", "しざるを得ない", "すざるを得ない", "さざるを得ない"),
                    correctIndex = 0,
                    explanationHindi = "शास्त्रीय जापानी नियम के अनुसार 'する' का रूप 'せざるを得ない' बनता है।"
                )
            )
        )
    )
}
