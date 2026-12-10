package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.curriculum.GrammarCurriculum
import com.example.data.curriculum.PracticeCurriculum
import com.example.data.curriculum.VocabularyCurriculum
import com.example.data.model.JlptLevel
import com.example.data.model.LessonCategory
import com.example.ui.components.SpeakAudioButton
import com.example.ui.theme.CoinGold
import com.example.ui.theme.MatchaGreen
import com.example.ui.theme.ToriiRed
import com.example.ui.viewmodel.DataState
import com.example.ui.viewmodel.MainViewModel
import kotlinx.coroutines.delay

@Composable
fun JlptPrepScreen(viewModel: MainViewModel) {
    var selectedLevel by remember { mutableStateOf(JlptLevel.N5) }
    var examRunning by remember { mutableStateOf(false) }
    var examFinished by remember { mutableStateOf(false) }
    var secondsLeft by remember { mutableIntStateOf(180) }
    val answers = remember(selectedLevel, examRunning) { mutableStateMapOf<String, Int>() }

    val questions = remember(selectedLevel) {
        PracticeCurriculum.jlptMockQuestions[selectedLevel].orEmpty()
    }

    LaunchedEffect(examRunning, examFinished) {
        while (examRunning && !examFinished && secondsLeft > 0) {
            delay(1000L)
            secondsLeft -= 1
            if (secondsLeft == 0) {
                examFinished = true
            }
        }
    }

    if (examRunning) {
        BackHandler {
            examRunning = false
            examFinished = false
        }
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "JLPT ${selectedLevel.label} Mock Exam",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Surface(
                        color = if (secondsLeft < 30) MaterialTheme.colorScheme.errorContainer else MaterialTheme.colorScheme.primaryContainer,
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.Timer, contentDescription = "Remaining time", modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            val mins = secondsLeft / 60
                            val secs = secondsLeft % 60
                            Text("%02d:%02d".format(mins, secs), fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            if (examFinished) {
                val correct = questions.count { answers[it.id] == it.correctIndex }
                val pct = if (questions.isNotEmpty()) (correct * 100) / questions.size else 0
                item {
                    Card(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = if (pct >= 60) "PASS (合格)! • $pct%" else "Keep Studying • $pct%",
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Text("Correct Answers: $correct / ${questions.size}", style = MaterialTheme.typography.titleMedium)
                            Text("नीचे हर प्रश्न की विस्तृत हिंदी व्याख्या दी गई है।", style = MaterialTheme.typography.bodySmall)
                            Button(
                                onClick = {
                                    examRunning = false
                                    examFinished = false
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = ToriiRed),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("Back to JLPT Overview")
                            }
                        }
                    }
                }
            }

            items(questions, key = { it.id }) { q ->
                val picked = answers[q.id]
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(q.prompt, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        q.options.forEachIndexed { idx, opt ->
                            val container = when {
                                !examFinished && picked == idx -> ToriiRed
                                examFinished && idx == q.correctIndex -> MatchaGreen
                                examFinished && idx == picked -> MaterialTheme.colorScheme.error
                                else -> MaterialTheme.colorScheme.secondary
                            }
                            Button(
                                onClick = { if (!examFinished) answers[q.id] = idx },
                                colors = ButtonDefaults.buttonColors(containerColor = container),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(opt)
                            }
                        }
                        if (examFinished) {
                            Text(
                                text = "व्याख्या: ${q.explanationHindi}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MatchaGreen
                            )
                        }
                    }
                }
            }

            if (!examFinished) {
                item {
                    Button(
                        onClick = {
                            examFinished = true
                            val correct = questions.count { answers[it.id] == it.correctIndex }
                            val pct = if (questions.isNotEmpty()) (correct * 100) / questions.size else 0
                            viewModel.completeLesson(
                                lessonId = "jlpt_mock_${selectedLevel.name.lowercase()}",
                                category = LessonCategory.JLPT,
                                jlptLevel = selectedLevel,
                                scorePercent = pct,
                                xpReward = 80,
                                coinBonus = 15
                            )
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = MatchaGreen),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("submit_jlpt_exam_button")
                    ) {
                        Text("Submit JLPT ${selectedLevel.label} Mock Exam")
                    }
                }
            }
        }
        return
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text("JLPT Exam Preparation (N5 → N1)", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            Text(
                "जापानी भाषा प्रवीणता परीक्षा (JLPT) का संपूर्ण सिलेबस और समयबद्ध मॉक टेस्ट।",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(JlptLevel.entries) { level ->
                    FilterChip(
                        selected = selectedLevel == level,
                        onClick = { selectedLevel = level },
                        label = { Text("JLPT ${level.label}") }
                    )
                }
            }
        }

        item {
            val syllabusSummary = when (selectedLevel) {
                JlptLevel.N5 -> "हीरागाना, काताकाना, ~100 बुनियादी कांजी, ~800 शब्द, मुख्य पार्टिकल्स (は/が/を/に/で/へ), ます और て-फॉर्म।"
                JlptLevel.N4 -> "~300 कांजी, ~1,500 शब्द, Potential, Conditional (たら/ば), Passive, Causative और Giving/Receiving क्रियाएँ।"
                JlptLevel.N3 -> "~650 कांजी, ~3,750 शब्द, Keigo सम्मानजनक भाषा, दैनिक लेख व समाचार समझना और मध्यम व्याकरण।"
                JlptLevel.N2 -> "~1,000 कांजी, ~6,000 शब्द, व्यवसायिक व औपचारिक जापानी, जटिल अनुच्छेद और उन्नत संयोजन।"
                JlptLevel.N1 -> "~2,000+ कांजी, ~10,000 शब्द, साहित्यिक, अकादमिक व उच्च-औपचारिक जापानी में पूर्ण दक्षता।"
            }
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Quiz, contentDescription = null, tint = ToriiRed, modifier = Modifier.size(28.dp))
                        Spacer(Modifier.width(10.dp))
                        Column {
                            Text("JLPT ${selectedLevel.label} • ${selectedLevel.hindiTitle}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text("${questions.size} Verified Practice Questions • 3 Min Timed Mock", style = MaterialTheme.typography.labelMedium, color = CoinGold)
                        }
                    }
                    Text(syllabusSummary, style = MaterialTheme.typography.bodyMedium)
                    Button(
                        onClick = {
                            secondsLeft = 180
                            examFinished = false
                            examRunning = true
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = ToriiRed),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("start_jlpt_mock_button")
                    ) {
                        Text("Start JLPT ${selectedLevel.label} Timed Mock Test")
                    }
                }
            }
        }
    }
}

@Composable
fun RevisionCenterScreen(viewModel: MainViewModel) {
    val savedWordsState by viewModel.savedWordsState.collectAsStateWithLifecycle()
    val savedDocs = (savedWordsState as? DataState.Success)?.data ?: emptyList()
    val savedMap = savedDocs.associateBy { it.wordId }

    var activeTab by remember { mutableIntStateOf(0) }
    val now = remember(savedDocs) { System.currentTimeMillis() }

    val dueWords = remember(savedDocs) {
        val dueIds = savedDocs.filter { it.nextReviewAtMs <= now }.map { it.wordId }.toSet()
        val matched = VocabularyCurriculum.allWords.filter { it.id in dueIds }
        if (matched.isNotEmpty()) matched else VocabularyCurriculum.allWords.take(10)
    }

    val weakWords = remember(savedDocs) {
        val weakIds = savedDocs.filter { it.mistakeCount > 0 || it.masteryLevel <= 1 }.map { it.wordId }.toSet()
        VocabularyCurriculum.allWords.filter { it.id in weakIds }
    }

    var flashIndex by remember { mutableIntStateOf(0) }
    var showAnswer by remember(flashIndex) { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxSize()) {
        TabRow(selectedTabIndex = activeTab) {
            listOf("SRS Flashcards", "Weak Words (${weakWords.size})", "Mixed Quiz").forEachIndexed { idx, label ->
                Tab(selected = activeTab == idx, onClick = { activeTab = idx }, text = { Text(label) })
            }
        }

        when (activeTab) {
            0 -> {
                val word = dueWords[flashIndex.coerceIn(0, dueWords.lastIndex)]
                val doc = savedMap[word.id]
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    item {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Refresh, contentDescription = null, tint = ToriiRed)
                            Spacer(Modifier.width(8.dp))
                            Text(
                                "Spaced Repetition Review (${flashIndex + 1}/${dueWords.size})",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                    item {
                        Card(
                            shape = RoundedCornerShape(22.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(22.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text(
                                    text = word.japanese,
                                    style = MaterialTheme.typography.displaySmall,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(word.hiragana, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                                SpeakAudioButton(word.japanese, onSpeak = { viewModel.speechEngine.speakJapanese(it) })
                                if (doc != null) {
                                    Text(
                                        "Mastery Level: ${doc.masteryLevel}/5 • Mistakes: ${doc.mistakeCount}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                if (showAnswer) {
                                    Surface(
                                        color = MaterialTheme.colorScheme.background,
                                        shape = RoundedCornerShape(14.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                            Text("Romaji: ${word.romaji}", style = MaterialTheme.typography.bodyMedium)
                                            Text("हिंदी: ${word.hindiMeaning}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                            Text("English: ${word.englishMeaning}", style = MaterialTheme.typography.bodyMedium)
                                            Text("Example: ${word.exampleJp} — ${word.exampleHindi}", style = MaterialTheme.typography.bodySmall)
                                        }
                                    }
                                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                                        OutlinedButton(
                                            onClick = {
                                                viewModel.recordWordReview(word.id, remembered = false)
                                                flashIndex = (flashIndex + 1) % dueWords.size
                                            },
                                            modifier = Modifier.weight(1f).testTag("srs_forgot_button")
                                        ) { Text("Need Practice") }
                                        Button(
                                            onClick = {
                                                viewModel.recordWordReview(word.id, remembered = true)
                                                flashIndex = (flashIndex + 1) % dueWords.size
                                            },
                                            colors = ButtonDefaults.buttonColors(containerColor = MatchaGreen),
                                            modifier = Modifier.weight(1f).testTag("srs_remembered_button")
                                        ) { Text("Remembered ✓") }
                                    }
                                } else {
                                    Button(
                                        onClick = { showAnswer = true },
                                        colors = ButtonDefaults.buttonColors(containerColor = ToriiRed),
                                        modifier = Modifier.fillMaxWidth().testTag("srs_reveal_button")
                                    ) {
                                        Text("Reveal Hindi & English Meaning")
                                    }
                                }
                            }
                        }
                    }
                }
            }

            1 -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (weakWords.isEmpty()) {
                        item {
                            Card(
                                shape = RoundedCornerShape(18.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Icon(Icons.Default.CheckCircle, contentDescription = null, tint = MatchaGreen, modifier = Modifier.size(32.dp))
                                    Text("No Weak Words Detected Yet!", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                    Text(
                                        "शब्दकोश में शब्दों का अभ्यास करें या SRS कार्ड में 'Need Practice' चुनें — कठिन शब्द यहाँ स्वतः दिखाई देंगे।",
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                }
                            }
                        }
                    } else {
                        items(weakWords, key = { it.id }) { w ->
                            val meta = savedMap[w.id]
                            Card(
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Default.Warning, contentDescription = null, tint = CoinGold)
                                    Spacer(Modifier.width(10.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("${w.japanese} (${w.romaji})", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                        Text("${w.hindiMeaning} • ${w.englishMeaning}", style = MaterialTheme.typography.bodySmall)
                                        Text("Mistakes: ${meta?.mistakeCount ?: 0}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.error)
                                    }
                                    SpeakAudioButton(w.japanese, onSpeak = { viewModel.speechEngine.speakJapanese(it) })
                                }
                            }
                        }
                    }
                }
            }

            else -> {
                val mixedQuestions = remember {
                    (GrammarCurriculum.allLessons.flatMap { it.exercises }.take(4) +
                        PracticeCurriculum.jlptMockQuestions[JlptLevel.N5].orEmpty().take(3))
                }
                var qIdx by remember { mutableIntStateOf(0) }
                var picked by remember(qIdx) { mutableStateOf<Int?>(null) }
                var score by remember { mutableIntStateOf(0) }
                val q = mixedQuestions[qIdx.coerceIn(0, mixedQuestions.lastIndex)]

                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        Text(
                            "Mixed Revision Quiz (${qIdx + 1}/${mixedQuestions.size}) • Score: $score",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(Modifier.height(8.dp))
                        Card(
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(q.prompt, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                q.options.forEachIndexed { idx, opt ->
                                    val c = when {
                                        picked == null -> MaterialTheme.colorScheme.secondary
                                        idx == q.correctIndex -> MatchaGreen
                                        idx == picked -> MaterialTheme.colorScheme.error
                                        else -> MaterialTheme.colorScheme.outline
                                    }
                                    Button(
                                        onClick = {
                                            if (picked == null) {
                                                picked = idx
                                                if (idx == q.correctIndex) score += 1
                                            }
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = c),
                                        modifier = Modifier.fillMaxWidth()
                                    ) { Text(opt) }
                                }
                                if (picked != null) {
                                    Text(q.explanationHindi, style = MaterialTheme.typography.bodySmall, color = MatchaGreen)
                                    Button(
                                        onClick = {
                                            if (qIdx < mixedQuestions.lastIndex) {
                                                qIdx += 1
                                            } else {
                                                val pct = (score * 100) / mixedQuestions.size
                                                viewModel.completeLesson(
                                                    lessonId = "revision_mixed_quiz",
                                                    category = LessonCategory.VOCABULARY,
                                                    jlptLevel = JlptLevel.N5,
                                                    scorePercent = pct,
                                                    xpReward = 40,
                                                    coinBonus = 5
                                                )
                                                qIdx = 0
                                                score = 0
                                            }
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = ToriiRed),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text(if (qIdx < mixedQuestions.lastIndex) "Next Question →" else "Finish & Claim XP")
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
