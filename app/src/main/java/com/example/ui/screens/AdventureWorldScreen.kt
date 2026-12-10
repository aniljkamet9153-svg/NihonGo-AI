package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.curriculum.PracticeCurriculum
import com.example.data.model.AdventureWorld
import com.example.data.model.LessonCategory
import com.example.ui.components.CompletedChip
import com.example.ui.components.SakuraGradientBadge
import com.example.ui.theme.CoinGold
import com.example.ui.theme.MatchaGreen
import com.example.ui.theme.MidnightBlue
import com.example.ui.theme.SakuraPink
import com.example.ui.theme.ToriiRed
import com.example.ui.viewmodel.DataState
import com.example.ui.viewmodel.MainViewModel

@Composable
fun AdventureWorldScreen(
    viewModel: MainViewModel,
    onNavigate: (String) -> Unit
) {
    val profileState by viewModel.profileState.collectAsStateWithLifecycle()
    val lessonsState by viewModel.lessonsState.collectAsStateWithLifecycle()
    val missionsState by viewModel.missionsState.collectAsStateWithLifecycle()
    val leaderboardState by viewModel.leaderboardState.collectAsStateWithLifecycle()
    val savedWordsState by viewModel.savedWordsState.collectAsStateWithLifecycle()

    val profile = (profileState as? DataState.Success)?.data ?: viewModel.currentProfile()
    val lessonProgress = (lessonsState as? DataState.Success)?.data ?: emptyList()
    val completedLessonIds = lessonProgress.filter { it.completed }.map { it.lessonId }.toSet()
    val completedCount = completedLessonIds.size
    val missionDocs = ((missionsState as? DataState.Success)?.data ?: emptyList()).associateBy { it.missionId }
    val savedWordsCount = ((savedWordsState as? DataState.Success)?.data ?: emptyList()).size

    var activeTab by remember { mutableIntStateOf(0) }
    var activeBossWorld by remember { mutableStateOf<AdventureWorld?>(null) }

    if (activeBossWorld != null) {
        BackHandler { activeBossWorld = null }
        AdventureBossQuizView(
            world = activeBossWorld!!,
            onComplete = { scorePercent ->
                val w = activeBossWorld!!
                viewModel.completeLesson(
                    lessonId = "boss_${w.id}",
                    category = LessonCategory.JLPT,
                    jlptLevel = w.jlptFocus,
                    scorePercent = scorePercent,
                    xpReward = w.xpBonus,
                    coinBonus = w.coinBonus
                )
            },
            onClose = { activeBossWorld = null }
        )
        return
    }

    Column(modifier = Modifier.fillMaxSize()) {
        TabRow(selectedTabIndex = activeTab) {
            listOf("Adventure Map", "Missions", "Leaderboard").forEachIndexed { idx, label ->
                Tab(selected = activeTab == idx, onClick = { activeTab = idx }, text = { Text(label) })
            }
        }

        when (activeTab) {
            0 -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(190.dp)
                                .clip(RoundedCornerShape(24.dp))
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.img_adventure_world_1796868051369),
                                contentDescription = "Japanese Anime Adventure World",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        Brush.verticalGradient(
                                            listOf(Color.Transparent, MidnightBlue.copy(alpha = 0.88f))
                                        )
                                    )
                            )
                            Column(
                                modifier = Modifier
                                    .align(Alignment.BottomStart)
                                    .padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                SakuraGradientBadge(text = "JAPAN ADVENTURE • 8 WORLDS")
                                Text(
                                    text = "Sakura Village → Osaka District",
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                                Text(
                                    text = "पाठ पूरे करें, नए शहर अनलॉक करें और बॉस क्विज़ जीतें! (Completed lessons: $completedCount)",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.White.copy(alpha = 0.9f)
                                )
                            }
                        }
                    }

                    items(PracticeCurriculum.adventureWorlds, key = { it.id }) { world ->
                        val isUnlocked = completedCount >= world.requiredLessonsToUnlock
                        val isBossCleared = "boss_${world.id}" in completedLessonIds
                        Card(
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = if (isUnlocked) MaterialTheme.colorScheme.surfaceVariant
                                else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("adventure_world_${world.worldIndex}")
                        ) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                        Surface(
                                            shape = CircleShape,
                                            color = if (isBossCleared) MatchaGreen else if (isUnlocked) ToriiRed else MaterialTheme.colorScheme.outline,
                                            modifier = Modifier.size(40.dp)
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                if (isBossCleared) {
                                                    Icon(Icons.Default.CheckCircle, contentDescription = null, tint = Color.White)
                                                } else if (isUnlocked) {
                                                    Text("${world.worldIndex}", color = Color.White, fontWeight = FontWeight.Bold)
                                                } else {
                                                    Icon(Icons.Default.Lock, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                                                }
                                            }
                                        }
                                        Spacer(Modifier.width(12.dp))
                                        Column {
                                            Text(
                                                text = "${world.name} (${world.japaneseName})",
                                                style = MaterialTheme.typography.titleMedium,
                                                fontWeight = FontWeight.Bold
                                            )
                                            Text(
                                                text = world.hindiSubtitle,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                    if (isBossCleared) {
                                        CompletedChip()
                                    }
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "${world.jlptFocus.label} • +${world.xpBonus} XP • +${world.coinBonus} Coins",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = CoinGold,
                                        fontWeight = FontWeight.Bold
                                    )
                                    if (isUnlocked) {
                                        Button(
                                            onClick = { activeBossWorld = world },
                                            colors = ButtonDefaults.buttonColors(containerColor = ToriiRed),
                                            modifier = Modifier.testTag("boss_quiz_${world.worldIndex}")
                                        ) {
                                            Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                                            Spacer(Modifier.width(4.dp))
                                            Text(if (isBossCleared) "Replay Boss" else "Boss Quiz")
                                        }
                                    } else {
                                        OutlinedButton(onClick = { onNavigate("learn") }) {
                                            Text("Need ${world.requiredLessonsToUnlock} lessons")
                                        }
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
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        Text("Missions & Achievements", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                        Text(
                            "दैनिक और साप्ताहिक लक्ष्य पूरे करके बोनस XP और सकुरा कॉइन्स जीतें।",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    items(PracticeCurriculum.missions, key = { it.id }) { mission ->
                        val doc = missionDocs[mission.id]
                        val progress = when (mission.id) {
                            "daily_xp_50" -> profile.dailyXpEarned
                            "daily_lesson_1", "weekly_lessons_5" -> completedCount
                            "daily_vocab_3" -> savedWordsCount
                            "ach_first_world" -> if ("boss_world_1_sakura_village" in completedLessonIds) 1 else 0
                            else -> doc?.progress ?: 0
                        }.coerceAtMost(mission.target)
                        val claimed = doc?.claimed == true
                        val ready = progress >= mission.target && !claimed

                        Card(
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("${mission.period} • ${mission.title}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                        Text(mission.hindiDescription, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                    Text(
                                        "+${mission.xpReward} XP / +${mission.coinReward} 🪙",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = CoinGold,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                LinearProgressIndicator(
                                    progress = { (progress.toFloat() / mission.target.coerceAtLeast(1)).coerceIn(0f, 1f) },
                                    modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp)),
                                    color = MatchaGreen
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("$progress / ${mission.target}", style = MaterialTheme.typography.labelMedium)
                                    Button(
                                        onClick = { viewModel.claimMission(mission) },
                                        enabled = ready,
                                        colors = ButtonDefaults.buttonColors(containerColor = MatchaGreen),
                                        modifier = Modifier.testTag("claim_mission_${mission.id}")
                                    ) {
                                        Text(if (claimed) "Claimed ✓" else if (ready) "Claim Reward" else "In Progress")
                                    }
                                }
                            }
                        }
                    }
                }
            }

            else -> {
                when (val state = leaderboardState) {
                    is DataState.Loading -> {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator()
                        }
                    }
                    is DataState.Error -> {
                        Box(modifier = Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
                            Text(
                                text = "Leaderboard unavailable offline (${state.message}). Connect to internet to view live rankings.",
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }
                    is DataState.Success -> {
                        val entries = state.data
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            item {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.EmojiEvents, contentDescription = null, tint = CoinGold, modifier = Modifier.size(28.dp))
                                    Spacer(Modifier.width(8.dp))
                                    Column {
                                        Text("Global Academy Leaderboard", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                                        Text("केवल सार्वजनिक नाम, JLPT स्तर और XP दिखाया जाता है।", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                }
                            }
                            if (entries.isEmpty()) {
                                item {
                                    Text("Complete a lesson to appear on the leaderboard!", style = MaterialTheme.typography.bodyMedium)
                                }
                            }
                            itemsIndexed(entries, key = { _, item -> item.userId }) { index, entry ->
                                val isMe = entry.userId == viewModel.userId
                                Card(
                                    shape = RoundedCornerShape(16.dp),
                                    colors = CardDefaults.cardColors(
                                        containerColor = if (isMe) MaterialTheme.colorScheme.primaryContainer
                                        else MaterialTheme.colorScheme.surfaceVariant
                                    ),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth().padding(14.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "#${index + 1}",
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = if (index < 3) CoinGold else MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.width(36.dp)
                                        )
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = if (isMe) "${entry.displayName} (You)" else entry.displayName,
                                                style = MaterialTheme.typography.titleMedium,
                                                fontWeight = FontWeight.Bold
                                            )
                                            Text("JLPT ${entry.jlptLevel}", style = MaterialTheme.typography.labelSmall)
                                        }
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(Icons.Default.LocalFireDepartment, contentDescription = null, tint = ToriiRed, modifier = Modifier.size(16.dp))
                                            Text("${entry.streakDays}d", style = MaterialTheme.typography.labelMedium)
                                            Spacer(Modifier.width(12.dp))
                                            Text("${entry.xp} XP", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = SakuraPink)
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
}

@Composable
private fun AdventureBossQuizView(
    world: AdventureWorld,
    onComplete: (Int) -> Unit,
    onClose: () -> Unit
) {
    var qIndex by remember(world.id) { mutableIntStateOf(0) }
    var correctCount by remember(world.id) { mutableIntStateOf(0) }
    var selectedOpt by remember(world.id, qIndex) { mutableStateOf<Int?>(null) }
    var finished by remember(world.id) { mutableStateOf(false) }

    val questions = world.bossQuestions
    val currentQ = questions[qIndex.coerceIn(0, questions.lastIndex)]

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
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Explore, contentDescription = null, tint = ToriiRed)
                    Spacer(Modifier.width(8.dp))
                    Text(world.bossQuizTitle, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                }
                OutlinedButton(onClick = onClose) { Text("Exit") }
            }
        }

        if (finished) {
            val pct = if (questions.isNotEmpty()) (correctCount * 100) / questions.size else 100
            item {
                Card(
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(22.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(Icons.Default.EmojiEvents, contentDescription = null, tint = CoinGold, modifier = Modifier.size(48.dp))
                        Text(
                            text = if (pct >= 60) "World Cleared! • शानदार विजय!" else "Keep Practicing!",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Text("Score: $correctCount / ${questions.size} ($pct%)", style = MaterialTheme.typography.titleMedium)
                        Text(
                            text = if (pct >= 60) "Reward: +${world.xpBonus} XP & +${world.coinBonus} Sakura Coins"
                            else "बॉस क्विज़ जीतने के लिए कम से कम 60% स्कोर आवश्यक है।",
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Button(
                            onClick = onClose,
                            colors = ButtonDefaults.buttonColors(containerColor = ToriiRed),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Back to Adventure Map")
                        }
                    }
                }
            }
        } else {
            item {
                Text("Question ${qIndex + 1} of ${questions.size}", style = MaterialTheme.typography.labelLarge)
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(currentQ.prompt, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        currentQ.options.forEachIndexed { idx, opt ->
                            val color = when {
                                selectedOpt == null -> MaterialTheme.colorScheme.secondary
                                idx == currentQ.correctIndex -> MatchaGreen
                                idx == selectedOpt -> MaterialTheme.colorScheme.error
                                else -> MaterialTheme.colorScheme.outline
                            }
                            Button(
                                onClick = {
                                    if (selectedOpt == null) {
                                        selectedOpt = idx
                                        if (idx == currentQ.correctIndex) correctCount += 1
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = color),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(opt)
                            }
                        }

                        if (selectedOpt != null) {
                            Text(
                                text = currentQ.explanationHindi,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MatchaGreen
                            )
                            Button(
                                onClick = {
                                    if (qIndex < questions.lastIndex) {
                                        qIndex += 1
                                    } else {
                                        finished = true
                                        val pct = (correctCount * 100) / questions.size.coerceAtLeast(1)
                                        onComplete(pct)
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = ToriiRed),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(if (qIndex < questions.lastIndex) "Next Question →" else "Finish Boss Battle")
                            }
                        }
                    }
                }
            }
        }
    }
}
