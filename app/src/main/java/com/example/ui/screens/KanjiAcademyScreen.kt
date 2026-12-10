package com.example.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.curriculum.KanjiCurriculum
import com.example.data.model.JlptLevel
import com.example.data.model.KanjiEntry
import com.example.data.model.LessonCategory
import com.example.ui.components.SpeakAudioButton
import com.example.ui.theme.CoinGold
import com.example.ui.theme.MatchaGreen
import com.example.ui.theme.ToriiRed
import com.example.ui.viewmodel.DataState
import com.example.ui.viewmodel.MainViewModel

@Composable
fun KanjiAcademyScreen(viewModel: MainViewModel) {
    val lessonsState by viewModel.lessonsState.collectAsStateWithLifecycle()
    val progressMap = ((lessonsState as? DataState.Success)?.data ?: emptyList()).associateBy { it.lessonId }

    var selectedTab by remember { mutableIntStateOf(0) }
    var selectedLevel by remember { mutableStateOf<JlptLevel?>(JlptLevel.N5) }
    val filteredKanji = remember(selectedLevel) {
        if (selectedLevel == null) KanjiCurriculum.allKanji
        else KanjiCurriculum.allKanji.filter { it.jlptLevel == selectedLevel }
    }
    var selectedKanji by remember(filteredKanji) {
        mutableStateOf(filteredKanji.first())
    }

    Column(modifier = Modifier.fillMaxSize()) {
        TabRow(selectedTabIndex = selectedTab) {
            listOf("Study Kanji", "Reading Quiz", "Write Kanji").forEachIndexed { idx, title ->
                Tab(selected = selectedTab == idx, onClick = { selectedTab = idx }, text = { Text(title) })
            }
        }

        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item {
                FilterChip(selected = selectedLevel == null, onClick = { selectedLevel = null }, label = { Text("All") })
            }
            items(JlptLevel.entries) { lvl ->
                FilterChip(
                    selected = selectedLevel == lvl,
                    onClick = { selectedLevel = lvl },
                    label = { Text(lvl.label) }
                )
            }
        }

        when (selectedTab) {
            0 -> LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(filteredKanji, key = { it.id }) { kanji ->
                    val unlocked = kanji.coinCost == 0 || progressMap[kanji.id]?.unlocked == true
                    KanjiStudyCard(
                        kanji = kanji,
                        unlocked = unlocked,
                        onUnlock = {
                            viewModel.requestGenericUnlock(
                                lessonId = kanji.id,
                                title = "Kanji: ${kanji.character} (${kanji.englishMeaning})",
                                category = LessonCategory.KANJI,
                                jlptLevel = kanji.jlptLevel,
                                coinCost = kanji.coinCost
                            ) {
                                selectedKanji = kanji
                            }
                        },
                        onSpeak = { viewModel.speechEngine.speakJapanese(it) },
                        onPracticeWrite = {
                            selectedKanji = kanji
                            selectedTab = 2
                        }
                    )
                }
            }
            1 -> KanjiQuizTab(
                kanjiList = filteredKanji,
                onComplete = { score ->
                    val lvl = selectedLevel ?: JlptLevel.N5
                    viewModel.completeLesson(
                        lessonId = "kanji_quiz_${lvl.name.lowercase()}",
                        category = LessonCategory.KANJI,
                        jlptLevel = lvl,
                        scorePercent = score,
                        xpReward = 45
                    )
                }
            )
            else -> LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                "Write Kanji: ${selectedKanji.character} (${selectedKanji.hindiMeaning})",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                "Strokes: ${selectedKanji.strokeCount} • On: ${selectedKanji.onYomi}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        SpeakAudioButton(selectedKanji.character, onSpeak = { viewModel.speechEngine.speakJapanese(it) })
                    }
                }
                item {
                    InteractiveWritingCanvas(
                        guideSymbol = selectedKanji.character,
                        strokeGuideHindi = selectedKanji.strokeOrderHindi
                    )
                }
                item {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(filteredKanji, key = { it.id }) { k ->
                            FilterChip(
                                selected = k.id == selectedKanji.id,
                                onClick = { selectedKanji = k },
                                label = { Text("${k.character} ${k.englishMeaning}") }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun KanjiStudyCard(
    kanji: KanjiEntry,
    unlocked: Boolean,
    onUnlock: () -> Unit,
    onSpeak: (String) -> Unit,
    onPracticeWrite: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(enabled = !unlocked, onClick = onUnlock)
            .testTag("kanji_card_${kanji.id}")
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.primaryContainer,
                        modifier = Modifier.size(64.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(kanji.character, fontSize = 34.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onPrimaryContainer)
                        }
                    }
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text(kanji.hindiMeaning, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text(
                            "${kanji.jlptLevel.label}  •  Strokes: ${kanji.strokeCount}",
                            style = MaterialTheme.typography.labelMedium,
                            color = ToriiRed
                        )
                    }
                }
                if (unlocked) {
                    SpeakAudioButton(kanji.exampleSentenceJp, onSpeak)
                } else {
                    Surface(color = CoinGold.copy(alpha = 0.2f), shape = RoundedCornerShape(12.dp)) {
                        Row(modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Lock, contentDescription = "Locked", tint = CoinGold, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("${kanji.coinCost} 🌸", color = CoinGold, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelMedium)
                        }
                    }
                }
            }

            if (unlocked) {
                Text("On-yomi (音読み): ${kanji.onYomi}", style = MaterialTheme.typography.bodySmall)
                Text("Kun-yomi (訓読み): ${kanji.kunYomi}", style = MaterialTheme.typography.bodySmall)
                Text("स्ट्रोक क्रम: ${kanji.strokeOrderHindi}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)

                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("उदाहरण शब्द (Example Words):", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                        kanji.exampleWords.forEach { w ->
                            Text("• ${w.word} (${w.reading} / ${w.romaji}) — ${w.hindiMeaning}", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }

                Text("वाक्य: ${kanji.exampleSentenceJp}", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                Text("${kanji.exampleSentenceRomaji} — ${kanji.exampleSentenceHindi}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)

                OutlinedButton(onClick = onPracticeWrite, modifier = Modifier.fillMaxWidth()) {
                    Text("Practice Writing ${kanji.character}")
                }
            } else {
                Text(
                    "Tap to unlock this Kanji lesson for ${kanji.coinCost} Sakura Coins.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun KanjiQuizTab(
    kanjiList: List<KanjiEntry>,
    onComplete: (Int) -> Unit
) {
    val questions = remember(kanjiList) { kanjiList.shuffled().take(5) }
    var idx by remember(questions) { mutableIntStateOf(0) }
    var score by remember(questions) { mutableIntStateOf(0) }
    var feedback by remember(questions) { mutableStateOf<String?>(null) }
    var done by remember(questions) { mutableStateOf(false) }

    val current = questions.getOrNull(idx) ?: return
    val options = remember(current, kanjiList) {
        (listOf(current) + kanjiList.filter { it.id != current.id }.shuffled().take(3)).shuffled()
    }

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (done) {
            val pct = (score * 100) / questions.size.coerceAtLeast(1)
            Text("Kanji Quiz Complete!", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            Text("Score: $score/${questions.size} ($pct%)", style = MaterialTheme.typography.titleLarge, color = MatchaGreen)
        } else {
            Text("Question ${idx + 1}/${questions.size}: इस कांजी का अर्थ पहचानें", style = MaterialTheme.typography.titleMedium)
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.primaryContainer,
                modifier = Modifier.size(120.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(current.character, fontSize = 62.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onPrimaryContainer)
                }
            }
            Text("On: ${current.onYomi} • Kun: ${current.kunYomi}", style = MaterialTheme.typography.bodySmall)
            options.forEach { opt ->
                Button(
                    onClick = {
                        if (opt.id == current.id) {
                            score++
                            feedback = "सही! ${current.character} = ${current.hindiMeaning}"
                        } else {
                            feedback = "सही उत्तर: ${current.hindiMeaning}"
                        }
                        if (idx + 1 < questions.size) idx++ else {
                            done = true
                            onComplete((score * 100) / questions.size.coerceAtLeast(1))
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.surfaceVariant, contentColor = MaterialTheme.colorScheme.onSurface),
                    modifier = Modifier.fillMaxWidth().height(50.dp)
                ) {
                    Text(opt.hindiMeaning)
                }
            }
            if (feedback != null) {
                Text(feedback!!, color = ToriiRed, style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}
