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
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.curriculum.PracticeCurriculum
import com.example.data.model.JlptLevel
import com.example.data.model.LessonCategory
import com.example.ui.components.CompletedChip
import com.example.ui.theme.CoinGold
import com.example.ui.theme.MatchaGreen
import com.example.ui.theme.ToriiRed
import com.example.ui.viewmodel.DataState
import com.example.ui.viewmodel.MainViewModel

@Composable
fun LearnHubScreen(
    viewModel: MainViewModel,
    onNavigate: (String) -> Unit
) {
    val lessonsState by viewModel.lessonsState.collectAsStateWithLifecycle()
    val progressMap = ((lessonsState as? DataState.Success)?.data ?: emptyList()).associateBy { it.lessonId }
    var selectedLevel by remember { mutableStateOf<JlptLevel?>(JlptLevel.N5) }

    val filteredUnits = remember(selectedLevel) {
        if (selectedLevel == null) PracticeCurriculum.courseCatalog
        else PracticeCurriculum.courseCatalog.filter { it.jlptLevel == selectedLevel }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text(
                text = "Japanese Academy (N5 → N1)",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "संपूर्ण जापानी पाठ्यक्रम — शुरुआत से उन्नत स्तर तक चरणबद्ध सीखें।",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        // Academy directory cards (All learning academies)
        item {
            val academies = listOf(
                Triple("Hiragana Academy", "सभी 104 अक्षर, लेखन व क्विज़", "hiragana"),
                Triple("Katakana Academy", "सभी 104 काताकाना व विदेशी शब्द", "katakana"),
                Triple("Kanji Academy", "N5–N1 कांजी, On/Kun-yomi व स्ट्रोक", "kanji"),
                Triple("Grammar Academy", "12-चरण हिंदी व्याकरण पाठ", "grammar"),
                Triple("Vocabulary Dictionary", "16 श्रेणियाँ + Spaced Repetition", "vocabulary"),
                Triple("Speaking Practice", "माइक + उच्चारण अभ्यास", "speaking"),
                Triple("Listening Practice", "जापानी ऑडियो समझ अभ्यास", "listening"),
                Triple("Reading Practice", "कहानियाँ + Furigana/Hindi", "reading"),
                Triple("Writing Practice", "इंटरैक्टिव स्ट्रोक पैड", "writing"),
                Triple("JLPT Preparation", "समयबद्ध N5–N1 मॉक टेस्ट", "jlpt"),
                Triple("Revision Center", "कमज़ोर शब्द व स्मार्ट रिवीज़न", "revision"),
                Triple("Offline Manager", "ऑफ़लाइन कोर्स डाउनलोड", "downloads")
            )
            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                items(academies) { (title, sub, route) ->
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                        modifier = Modifier
                            .width(176.dp)
                            .clickable { onNavigate(route) }
                            .testTag("academy_card_$route")
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = ToriiRed)
                            Spacer(Modifier.height(4.dp))
                            Text(sub, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
        }

        // JLPT Level Filter Chips
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    FilterChip(
                        selected = selectedLevel == null,
                        onClick = { selectedLevel = null },
                        label = { Text("All Levels") }
                    )
                }
                items(JlptLevel.entries) { lvl ->
                    FilterChip(
                        selected = selectedLevel == lvl,
                        onClick = { selectedLevel = lvl },
                        label = { Text(lvl.label) },
                        modifier = Modifier.testTag("jlpt_filter_${lvl.name}")
                    )
                }
            }
        }

        // Structured Units with Coin Unlock Confirmation
        items(filteredUnits, key = { it.id }) { unit ->
            val progress = progressMap[unit.id]
            val unlocked = unit.coinCost == 0 || progress?.unlocked == true
            val completed = progress?.completed == true

            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        val dest = when (unit.category) {
                            LessonCategory.HIRAGANA -> "hiragana"
                            LessonCategory.KATAKANA -> "katakana"
                            LessonCategory.KANJI -> "kanji"
                            LessonCategory.GRAMMAR -> "grammar"
                            LessonCategory.VOCABULARY -> "vocabulary"
                            LessonCategory.SPEAKING -> "speaking"
                            LessonCategory.LISTENING -> "listening"
                            LessonCategory.READING -> "reading"
                            LessonCategory.WRITING -> "writing"
                            LessonCategory.JLPT -> "jlpt"
                        }
                        if (unlocked) {
                            onNavigate(dest)
                        } else {
                            viewModel.requestUnlockWithConfirmation(unit) {
                                onNavigate(dest)
                            }
                        }
                    }
                    .testTag("course_unit_${unit.id}")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = when {
                            completed -> Icons.Default.CheckCircle
                            unlocked -> Icons.Default.LockOpen
                            else -> Icons.Default.Lock
                        },
                        contentDescription = null,
                        tint = when {
                            completed -> MatchaGreen
                            unlocked -> ToriiRed
                            else -> CoinGold
                        },
                        modifier = Modifier.size(28.dp)
                    )
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(unit.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text(unit.hindiSubtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(Modifier.height(4.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                            Surface(
                                color = MaterialTheme.colorScheme.primaryContainer,
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(
                                    "${unit.jlptLevel.label} • +${unit.xpReward} XP",
                                    style = MaterialTheme.typography.labelSmall,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                            if (completed) {
                                CompletedChip()
                            } else if (!unlocked) {
                                Surface(
                                    color = CoinGold.copy(alpha = 0.2f),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Text(
                                        "${unit.coinCost} Sakura Coins",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = CoinGold,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            } else {
                                Text("Unlocked", style = MaterialTheme.typography.labelSmall, color = MatchaGreen)
                            }
                        }
                    }
                }
            }
        }
    }
}
