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
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.curriculum.GrammarCurriculum
import com.example.data.model.GrammarLesson
import com.example.data.model.JlptLevel
import com.example.data.model.LessonCategory
import com.example.ui.components.CompletedChip
import com.example.ui.components.SpeakAudioButton
import com.example.ui.theme.CoinGold
import com.example.ui.theme.MatchaGreen
import com.example.ui.theme.ToriiRed
import com.example.ui.viewmodel.DataState
import com.example.ui.viewmodel.MainViewModel

@Composable
fun GrammarAcademyScreen(viewModel: MainViewModel) {
    val lessonsState by viewModel.lessonsState.collectAsStateWithLifecycle()
    val progressMap = ((lessonsState as? DataState.Success)?.data ?: emptyList()).associateBy { it.lessonId }

    var selectedLevel by remember { mutableStateOf<JlptLevel?>(null) }
    var openLesson by remember { mutableStateOf<GrammarLesson?>(null) }

    val filteredLessons = remember(selectedLevel) {
        if (selectedLevel == null) GrammarCurriculum.allLessons
        else GrammarCurriculum.allLessons.filter { it.jlptLevel == selectedLevel }
    }

    if (openLesson != null) {
        GrammarLessonDetailView(
            lesson = openLesson!!,
            onBackToList = { openLesson = null },
            onSpeak = { viewModel.speechEngine.speakJapanese(it) },
            onCompleteQuiz = { score ->
                viewModel.completeLesson(
                    lessonId = openLesson!!.id,
                    category = LessonCategory.GRAMMAR,
                    jlptLevel = openLesson!!.jlptLevel,
                    scorePercent = score,
                    xpReward = openLesson!!.xpReward
                )
            }
        )
        return
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text("Complete Grammar Academy (व्याकरण)", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
            Text(
                "बिल्कुल शुरुआत (N5) से उन्नत (N1) तक — हर पाठ में हिंदी व्याख्या, संरचना, शब्द-दर-शब्द अर्थ, आम गलतियाँ और अभ्यास प्रश्न।",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    FilterChip(selected = selectedLevel == null, onClick = { selectedLevel = null }, label = { Text("All (15)") })
                }
                items(JlptLevel.entries) { lvl ->
                    FilterChip(selected = selectedLevel == lvl, onClick = { selectedLevel = lvl }, label = { Text(lvl.label) })
                }
            }
        }

        items(filteredLessons, key = { it.id }) { lesson ->
            val prog = progressMap[lesson.id]
            val unlocked = lesson.coinCost == 0 || prog?.unlocked == true
            val completed = prog?.completed == true

            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        if (unlocked) {
                            openLesson = lesson
                        } else {
                            viewModel.requestGenericUnlock(
                                lessonId = lesson.id,
                                title = lesson.topicTitle,
                                category = LessonCategory.GRAMMAR,
                                jlptLevel = lesson.jlptLevel,
                                coinCost = lesson.coinCost
                            ) {
                                openLesson = lesson
                            }
                        }
                    }
                    .testTag("grammar_lesson_${lesson.id}")
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        color = if (completed) MatchaGreen.copy(alpha = 0.16f) else MaterialTheme.colorScheme.primaryContainer,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.size(44.dp)
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text("U${lesson.unitNumber}", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelLarge)
                            Text(lesson.jlptLevel.label, style = MaterialTheme.typography.labelSmall)
                        }
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(lesson.topicTitle, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text(lesson.japaneseStructure, style = MaterialTheme.typography.bodySmall, color = ToriiRed)
                        Spacer(Modifier.height(4.dp))
                        if (completed) {
                            CompletedChip()
                        } else if (!unlocked) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Lock, contentDescription = null, tint = CoinGold, modifier = Modifier.size(14.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("${lesson.coinCost} Sakura Coins • +${lesson.xpReward} XP", style = MaterialTheme.typography.labelSmall, color = CoinGold, fontWeight = FontWeight.Bold)
                            }
                        } else {
                            Text("Free / Unlocked • +${lesson.xpReward} XP", style = MaterialTheme.typography.labelSmall, color = MatchaGreen)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun GrammarLessonDetailView(
    lesson: GrammarLesson,
    onBackToList: () -> Unit,
    onSpeak: (String) -> Unit,
    onCompleteQuiz: (Int) -> Unit
) {
    var selectedAnswers by remember(lesson.id) { mutableStateOf<Map<String, Int>>(emptyMap()) }
    var quizSubmitted by remember(lesson.id) { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            OutlinedButton(onClick = onBackToList) {
                Text("← All Grammar Lessons")
            }
            Spacer(Modifier.height(8.dp))
            Text("${lesson.jlptLevel.label} • Unit ${lesson.unitNumber}", style = MaterialTheme.typography.labelLarge, color = ToriiRed)
            Text(lesson.topicTitle, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        }

        // 1 & 2. Hindi Explanation + Japanese Structure
        item {
            Card(shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("सरल हिंदी व्याख्या (Hindi Explanation)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text(lesson.hindiExplanation, style = MaterialTheme.typography.bodyMedium)
                    Surface(color = MaterialTheme.colorScheme.primaryContainer, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text("Japanese Structure (व्याकरण सूत्र):", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                            Text(lesson.japaneseStructure, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = ToriiRed)
                        }
                    }
                }
            }
        }

        // 3-8. Examples with Japanese, Romaji, Hindi, English, Word-by-Word
        item {
            Text("उदाहरण वाक्य (Examples & Breakdown)", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        }
        items(lesson.examples) { ex ->
            Card(shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(ex.japanese, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text(ex.romaji, style = MaterialTheme.typography.bodySmall, color = ToriiRed)
                        }
                        SpeakAudioButton(ex.japanese, onSpeak)
                    }
                    Text("हिंदी: ${ex.hindi}", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                    Text("English: ${ex.english}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Surface(color = MaterialTheme.colorScheme.surfaceVariant, shape = RoundedCornerShape(10.dp), modifier = Modifier.fillMaxWidth()) {
                        Text(
                            "शब्द-दर-शब्द: ${ex.wordByWordHindi}",
                            style = MaterialTheme.typography.labelMedium,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                }
            }
        }

        // 9. Common Mistakes
        item {
            Card(shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.45f))) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Warning, contentDescription = null, tint = ToriiRed, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("आम गलतियाँ (Common Mistakes)", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    }
                    lesson.commonMistakesHindi.forEach { mistake ->
                        Text("• $mistake", style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }

        // 10-12. Practice Exercises + Correct Answers + Detailed Explanations
        item {
            Text("अभ्यास प्रश्न (Practice Quiz)", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        }
        items(lesson.exercises, key = { it.id }) { q ->
            val picked = selectedAnswers[q.id]
            Card(shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(q.prompt, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    if (q.japanesePrompt.isNotBlank()) {
                        Text(q.japanesePrompt, style = MaterialTheme.typography.titleMedium, color = ToriiRed)
                    }
                    q.options.forEachIndexed { optIdx, optText ->
                        val isPicked = picked == optIdx
                        val isCorrect = optIdx == q.correctIndex
                        val bg = when {
                            quizSubmitted && isCorrect -> MatchaGreen.copy(alpha = 0.22f)
                            quizSubmitted && isPicked && !isCorrect -> MaterialTheme.colorScheme.errorContainer
                            isPicked -> MaterialTheme.colorScheme.primaryContainer
                            else -> MaterialTheme.colorScheme.surface
                        }
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = bg,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable(enabled = !quizSubmitted) {
                                    selectedAnswers = selectedAnswers + (q.id to optIdx)
                                }
                        ) {
                            Text(optText, modifier = Modifier.padding(12.dp), style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                    if (quizSubmitted) {
                        Text(
                            text = "सही उत्तर: ${q.options[q.correctIndex]}\nव्याख्या: ${q.explanationHindi}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MatchaGreen,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }

        item {
            if (!quizSubmitted) {
                Button(
                    onClick = {
                        quizSubmitted = true
                        val correct = lesson.exercises.count { selectedAnswers[it.id] == it.correctIndex }
                        val pct = (correct * 100) / lesson.exercises.size.coerceAtLeast(1)
                        onCompleteQuiz(pct)
                    },
                    enabled = selectedAnswers.size == lesson.exercises.size,
                    colors = ButtonDefaults.buttonColors(containerColor = ToriiRed),
                    modifier = Modifier.fillMaxWidth().height(52.dp).testTag("submit_grammar_quiz_button")
                ) {
                    Text("Check Answers & Earn +${lesson.xpReward} XP")
                }
            } else {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center, modifier = Modifier.fillMaxWidth()) {
                    Icon(Icons.Default.CheckCircle, contentDescription = null, tint = MatchaGreen)
                    Spacer(Modifier.width(8.dp))
                    Text("Lesson Practice Submitted!", fontWeight = FontWeight.Bold, color = MatchaGreen)
                }
            }
        }
    }
}
