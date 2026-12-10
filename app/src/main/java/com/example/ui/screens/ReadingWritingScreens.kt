package com.example.ui.screens

import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.filled.Lock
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
import com.example.data.curriculum.KanaCurriculum
import com.example.data.curriculum.KanjiCurriculum
import com.example.data.curriculum.PracticeCurriculum
import com.example.data.model.JlptLevel
import com.example.data.model.LessonCategory
import com.example.data.model.ReadingPassage
import com.example.ui.components.CompletedChip
import com.example.ui.components.SpeakAudioButton
import com.example.ui.theme.CoinGold
import com.example.ui.theme.MatchaGreen
import com.example.ui.theme.ToriiRed
import com.example.ui.viewmodel.DataState
import com.example.ui.viewmodel.MainViewModel

@Composable
fun ReadingPracticeScreen(viewModel: MainViewModel) {
    val lessonsState by viewModel.lessonsState.collectAsStateWithLifecycle()
    val progressMap = ((lessonsState as? DataState.Success)?.data ?: emptyList()).associateBy { it.lessonId }
    val passages = PracticeCurriculum.readingPassages

    var activePassage by remember { mutableStateOf<ReadingPassage>(passages.first()) }
    var showFurigana by remember { mutableStateOf(true) }
    var showRomaji by remember { mutableStateOf(true) }
    var showHindi by remember { mutableStateOf(false) }
    val selectedAnswers = remember(activePassage.id) { mutableStateMapOf<String, Int>() }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text(
                text = "Reading Practice • पढ़ने का अभ्यास",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "फ़ुरीगाना, रोमाजी और हिंदी अनुवाद टॉगल के साथ स्तर-अनुसार जापानी कहानियाँ पढ़ें।",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(passages, key = { it.id }) { passage ->
                    val unlocked = passage.coinCost == 0 || progressMap[passage.id]?.unlocked == true
                    val completed = progressMap[passage.id]?.completed == true
                    FilterChip(
                        selected = activePassage.id == passage.id,
                        onClick = {
                            if (unlocked) {
                                activePassage = passage
                            } else {
                                viewModel.requestGenericUnlock(
                                    lessonId = passage.id,
                                    title = passage.title,
                                    category = LessonCategory.READING,
                                    jlptLevel = passage.jlptLevel,
                                    coinCost = passage.coinCost,
                                    onUnlocked = { activePassage = passage }
                                )
                            }
                        },
                        leadingIcon = if (!unlocked) {
                            { Icon(Icons.Default.Lock, contentDescription = null, modifier = Modifier.size(16.dp), tint = CoinGold) }
                        } else if (completed) {
                            { Icon(Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp), tint = MatchaGreen) }
                        } else null,
                        label = {
                            Text(
                                if (unlocked) "${passage.jlptLevel.label}: ${passage.title.take(18)}"
                                else "${passage.jlptLevel.label} (${passage.coinCost} Coins)"
                            )
                        }
                    )
                }
            }
        }

        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(activePassage.title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                            if (progressMap[activePassage.id]?.completed == true) {
                                Spacer(Modifier.height(4.dp))
                                CompletedChip()
                            }
                        }
                        SpeakAudioButton(
                            textToSpeak = activePassage.japaneseText,
                            onSpeak = { viewModel.speechEngine.speakJapanese(it) }
                        )
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(selected = showFurigana, onClick = { showFurigana = !showFurigana }, label = { Text("Furigana") })
                        FilterChip(selected = showRomaji, onClick = { showRomaji = !showRomaji }, label = { Text("Romaji") })
                        FilterChip(selected = showHindi, onClick = { showHindi = !showHindi }, label = { Text("Hindi") })
                    }

                    Surface(
                        color = MaterialTheme.colorScheme.background,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = if (showFurigana) activePassage.furiganaText else activePassage.japaneseText,
                            style = MaterialTheme.typography.bodyLarge,
                            modifier = Modifier.padding(14.dp)
                        )
                    }

                    if (showRomaji) {
                        Text(
                            text = activePassage.romajiText,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    if (showHindi) {
                        Surface(
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "हिंदी अनुवाद: ${activePassage.hindiTranslation}",
                                style = MaterialTheme.typography.bodyMedium,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }

                    Text("Key Vocabulary:", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(activePassage.keyWords) { (jp, hi) ->
                            Surface(
                                color = MaterialTheme.colorScheme.secondaryContainer,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.clickable { viewModel.speechEngine.speakJapanese(jp) }
                            ) {
                                Text(
                                    text = "$jp = $hi",
                                    style = MaterialTheme.typography.labelMedium,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        item {
            Text(
                text = "Comprehension Quiz • बोध प्रश्न",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
        }

        items(activePassage.questions, key = { it.id }) { q ->
            val picked = selectedAnswers[q.id]
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(q.prompt, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    q.options.forEachIndexed { idx, opt ->
                        val color = when {
                            picked == null -> MaterialTheme.colorScheme.secondary
                            idx == q.correctIndex -> MatchaGreen
                            idx == picked -> MaterialTheme.colorScheme.error
                            else -> MaterialTheme.colorScheme.outline
                        }
                        Button(
                            onClick = {
                                if (picked == null) {
                                    selectedAnswers[q.id] = idx
                                    if (selectedAnswers.size == activePassage.questions.size) {
                                        val correctCount = activePassage.questions.count {
                                            selectedAnswers[it.id] == it.correctIndex
                                        }
                                        val pct = (correctCount * 100) / activePassage.questions.size
                                        viewModel.completeLesson(
                                            lessonId = activePassage.id,
                                            category = LessonCategory.READING,
                                            jlptLevel = activePassage.jlptLevel,
                                            scorePercent = pct,
                                            xpReward = 35,
                                            coinBonus = 5
                                        )
                                    }
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = color),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(opt)
                        }
                    }
                    if (picked != null) {
                        Text(
                            text = q.explanationHindi,
                            style = MaterialTheme.typography.bodySmall,
                            color = MatchaGreen
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun WritingPracticeScreen(viewModel: MainViewModel) {
    var scriptTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("Hiragana", "Katakana", "Kanji")

    val kanaList = remember(scriptTab) {
        when (scriptTab) {
            0 -> KanaCurriculum.allHiragana
            1 -> KanaCurriculum.allKatakana
            else -> emptyList()
        }
    }
    var selectedKanaIndex by remember(scriptTab) { mutableIntStateOf(0) }
    var selectedKanjiIndex by remember { mutableIntStateOf(0) }

    val kanjiList = KanjiCurriculum.allKanji

    Column(modifier = Modifier.fillMaxSize()) {
        TabRow(selectedTabIndex = scriptTab) {
            tabs.forEachIndexed { idx, label ->
                Tab(
                    selected = scriptTab == idx,
                    onClick = { scriptTab = idx },
                    text = { Text(label) }
                )
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            if (scriptTab < 2) {
                val activeChar = kanaList[selectedKanaIndex.coerceIn(0, kanaList.lastIndex)]
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "${activeChar.symbol} (${activeChar.romaji} / ${activeChar.hindiSound})",
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Strokes: ${activeChar.strokeCount}  •  Example: ${activeChar.exampleWord} (${activeChar.exampleHindi})",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        SpeakAudioButton(activeChar.symbol, onSpeak = { viewModel.speechEngine.speakJapanese(it) })
                    }
                }
                item {
                    InteractiveWritingCanvas(
                        guideSymbol = activeChar.symbol,
                        strokeGuideHindi = activeChar.strokeGuideHindi
                    )
                }
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                        OutlinedButton(
                            onClick = {
                                if (selectedKanaIndex > 0) selectedKanaIndex -= 1
                            },
                            modifier = Modifier.weight(1f)
                        ) { Text("← Previous") }
                        Button(
                            onClick = {
                                viewModel.completeLesson(
                                    lessonId = "write_${activeChar.id}",
                                    category = LessonCategory.WRITING,
                                    jlptLevel = JlptLevel.N5,
                                    scorePercent = 100,
                                    xpReward = 15,
                                    coinBonus = 5
                                )
                                if (selectedKanaIndex < kanaList.lastIndex) selectedKanaIndex += 1
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = ToriiRed),
                            modifier = Modifier.weight(1f).testTag("writing_complete_next_button")
                        ) { Text("Save & Next →") }
                    }
                }
                item {
                    Text("Select Character:", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(6.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(kanaList.indices.toList()) { idx ->
                            val c = kanaList[idx]
                            FilterChip(
                                selected = idx == selectedKanaIndex,
                                onClick = { selectedKanaIndex = idx },
                                label = { Text("${c.symbol} ${c.romaji}") }
                            )
                        }
                    }
                }
            } else {
                val activeKanji = kanjiList[selectedKanjiIndex.coerceIn(0, kanjiList.lastIndex)]
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${activeKanji.character} — ${activeKanji.hindiMeaning} (${activeKanji.englishMeaning})",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "${activeKanji.jlptLevel.label} • Strokes: ${activeKanji.strokeCount} • On: ${activeKanji.onYomi} | Kun: ${activeKanji.kunYomi}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        SpeakAudioButton(activeKanji.character, onSpeak = { viewModel.speechEngine.speakJapanese(it) })
                    }
                }
                item {
                    InteractiveWritingCanvas(
                        guideSymbol = activeKanji.character,
                        strokeGuideHindi = activeKanji.strokeOrderHindi
                    )
                }
                item {
                    Button(
                        onClick = {
                            viewModel.completeLesson(
                                lessonId = "write_kanji_${activeKanji.id}",
                                category = LessonCategory.WRITING,
                                jlptLevel = activeKanji.jlptLevel,
                                scorePercent = 100,
                                xpReward = 20,
                                coinBonus = 5
                            )
                            if (selectedKanjiIndex < kanjiList.lastIndex) selectedKanjiIndex += 1
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = ToriiRed),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Complete Kanji Stroke Practice & Next →")
                    }
                }
                item {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(kanjiList.indices.toList()) { idx ->
                            val k = kanjiList[idx]
                            FilterChip(
                                selected = idx == selectedKanjiIndex,
                                onClick = { selectedKanjiIndex = idx },
                                label = { Text("${k.character} (${k.jlptLevel.label})") }
                            )
                        }
                    }
                }
            }
        }
    }
}
