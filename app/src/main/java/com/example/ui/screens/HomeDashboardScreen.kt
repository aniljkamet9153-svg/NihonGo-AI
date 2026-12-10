package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Brush
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Forum
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material.icons.filled.HistoryEdu
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.curriculum.GrammarCurriculum
import com.example.data.curriculum.PracticeCurriculum
import com.example.data.curriculum.VocabularyCurriculum
import com.example.data.model.JlptLevel
import com.example.ui.components.SakuraGradientBadge
import com.example.ui.components.StatPillRow
import com.example.ui.theme.CoinGold
import com.example.ui.theme.MatchaGreen
import com.example.ui.theme.MidnightBlue
import com.example.ui.theme.SakuraPink
import com.example.ui.theme.SkyIndigo
import com.example.ui.theme.ToriiRed
import com.example.ui.viewmodel.DataState
import com.example.ui.viewmodel.MainViewModel

@Composable
fun HomeDashboardScreen(
    viewModel: MainViewModel,
    onNavigate: (String) -> Unit
) {
    val profileState by viewModel.profileState.collectAsStateWithLifecycle()
    val lessonsState by viewModel.lessonsState.collectAsStateWithLifecycle()
    val savedWordsState by viewModel.savedWordsState.collectAsStateWithLifecycle()
    val missionsState by viewModel.missionsState.collectAsStateWithLifecycle()
    val packs by viewModel.downloadedPacks.collectAsStateWithLifecycle()

    val profile = (profileState as? DataState.Success)?.data ?: viewModel.currentProfile()
    val lessonProgressList = (lessonsState as? DataState.Success)?.data ?: emptyList()
    val savedWords = (savedWordsState as? DataState.Success)?.data ?: emptyList()
    val missionDocs = ((missionsState as? DataState.Success)?.data ?: emptyList()).associateBy { it.missionId }

    val completedIds = lessonProgressList.filter { it.completed }.map { it.lessonId }.toSet()
    val grammarDone = GrammarCurriculum.allLessons.count { it.id in completedIds }
    val grammarTotal = GrammarCurriculum.allLessons.size
    val weakWordCount = savedWords.count { it.mistakeCount > 0 || it.masteryLevel <= 1 }
    val downloadedCount = packs.count { it.downloaded }
    val dailyXpGoal = (profile.dailyGoalMinutes * 4).coerceAtLeast(40)
    val dailyProgress = (profile.dailyXpEarned.toFloat() / dailyXpGoal).coerceIn(0f, 1f)

    val recommendedLesson = PracticeCurriculum.courseCatalog.firstOrNull { it.id !in completedIds }
        ?: PracticeCurriculum.courseCatalog.first()

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 1. Anime Hero Mount Fuji + Sakura Sensei Greeting Card
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(210.dp)
                    .clip(RoundedCornerShape(24.dp))
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_hero_fuji_1796868049388),
                    contentDescription = "Mount Fuji and Sakura blossoms",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(MidnightBlue.copy(alpha = 0.2f), MidnightBlue.copy(alpha = 0.88f))
                            )
                        )
                )
                Row(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_sakura_sensei_1796868050863),
                        contentDescription = "Sakura Sensei",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(68.dp)
                            .clip(CircleShape)
                    )
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        SakuraGradientBadge("JLPT ${profile.jlptLevel} • ${JlptLevel.fromString(profile.jlptLevel).hindiTitle.substringBefore(" (")}")
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = "नमस्ते ${profile.displayName}!",
                            style = MaterialTheme.typography.titleLarge,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Sakura Sensei: आज फिर जापानी का एक नया कदम बढ़ाते हैं!",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.9f)
                        )
                    }
                }
            }
        }

        // 2. XP, Streak, Hearts Row
        item {
            StatPillRow(profile = profile)
        }

        // 3. Daily Goal & Academy Progress Card
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Daily Goal (${profile.dailyGoalMinutes} min)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text(
                            "${profile.dailyXpEarned} / $dailyXpGoal XP",
                            style = MaterialTheme.typography.labelLarge,
                            color = ToriiRed,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    LinearProgressIndicator(
                        progress = { dailyProgress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp)
                            .clip(RoundedCornerShape(8.dp)),
                        color = ToriiRed,
                        trackColor = MaterialTheme.colorScheme.outlineVariant
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Lessons: ${completedIds.size}/${PracticeCurriculum.courseCatalog.size}", style = MaterialTheme.typography.labelMedium)
                        Text("Grammar: $grammarDone/$grammarTotal", style = MaterialTheme.typography.labelMedium)
                        Text("Words: ${savedWords.size}/${VocabularyCurriculum.allWords.size}", style = MaterialTheme.typography.labelMedium)
                    }
                }
            }
        }

        // 4. Continue Learning / Recommended Lesson Card
        item {
            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Continue Learning • अनुशंसित पाठ",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    Text(
                        text = recommendedLesson.title,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    Text(
                        text = "${recommendedLesson.hindiSubtitle}  •  +${recommendedLesson.xpReward} XP",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f)
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(
                            onClick = {
                                val target = when (recommendedLesson.category.name) {
                                    "HIRAGANA" -> "hiragana"
                                    "KATAKANA" -> "katakana"
                                    "KANJI" -> "kanji"
                                    "GRAMMAR" -> "grammar"
                                    else -> "learn"
                                }
                                onNavigate(target)
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = ToriiRed),
                            modifier = Modifier.testTag("continue_learning_button")
                        ) {
                            Text("Start Now")
                        }
                        OutlinedButton(
                            onClick = { onNavigate("sensei") },
                            modifier = Modifier.testTag("ask_sensei_quick_button")
                        ) {
                            Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Ask Sensei")
                        }
                    }
                }
            }
        }

        // 4b. World Chat Community Entry Card
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onNavigate("world_chat") }
                    .testTag("home_world_chat_card")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            color = ToriiRed,
                            shape = CircleShape,
                            modifier = Modifier.size(44.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(Icons.Default.Forum, contentDescription = null, tint = Color.White)
                            }
                        }
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "World Chat Community • समुदाय चैट",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Text-only Japanese study rooms • सुरक्षित टेक्स्ट चैट",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.85f)
                            )
                        }
                    }
                    Button(
                        onClick = { onNavigate("world_chat") },
                        colors = ButtonDefaults.buttonColors(containerColor = ToriiRed),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                        modifier = Modifier.testTag("home_open_world_chat_button")
                    ) {
                        Text("Open")
                    }
                }
            }
        }

        // 5. Quick Access to All Academies & Practice Tools
        item {
            Text(
                text = "Japanese Academies & Practice",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(8.dp))
            val quickModules = listOf(
                Triple("World Chat", "समुदाय चैट", "world_chat" to Icons.Default.Forum),
                Triple("Hiragana", "ひらがな", "hiragana" to Icons.Default.Translate),
                Triple("Katakana", "カタカナ", "katakana" to Icons.Default.Translate),
                Triple("Kanji", "漢字 (N5-N1)", "kanji" to Icons.Default.HistoryEdu),
                Triple("Grammar", "व्याकरण", "grammar" to Icons.AutoMirrored.Filled.MenuBook),
                Triple("Dictionary", "शब्दकोश", "vocabulary" to Icons.Default.AutoAwesome),
                Triple("Speaking", "बोलना", "speaking" to Icons.Default.Mic),
                Triple("Listening", "सुनना", "listening" to Icons.Default.Headphones),
                Triple("Reading", "पढ़ना", "reading" to Icons.AutoMirrored.Filled.MenuBook),
                Triple("Writing", "लिखना", "writing" to Icons.Default.Brush),
                Triple("JLPT Prep", "N5-N1 टेस्ट", "jlpt" to Icons.Default.Quiz),
                Triple("Revision", "रिवीज़न", "revision" to Icons.Default.Refresh),
                Triple("Downloads", "$downloadedCount/${packs.size} Offline", "downloads" to Icons.Default.CloudDownload)
            )
            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                items(quickModules) { (title, sub, routeIcon) ->
                    QuickModuleTile(
                        title = title,
                        subtitle = sub,
                        icon = routeIcon.second,
                        onClick = { onNavigate(routeIcon.first) }
                    )
                }
            }
        }

        // 6. Daily Missions
        item {
            Text(
                text = "Daily Missions & Rewards",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
        }
        items(PracticeCurriculum.missions.take(3), key = { it.id }) { mission ->
            val doc = missionDocs[mission.id]
            val claimed = doc?.claimed == true
            val currentVal = when (mission.id) {
                "daily_xp_50" -> profile.dailyXpEarned
                "daily_lesson_1" -> completedIds.size
                "daily_vocab_3" -> savedWords.size
                else -> doc?.progress ?: 0
            }.coerceAtMost(mission.target)
            val readyToClaim = currentVal >= mission.target && !claimed

            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(mission.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Text(
                            "${mission.hindiDescription} ($currentVal/${mission.target})",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.height(6.dp))
                        LinearProgressIndicator(
                            progress = { (currentVal.toFloat() / mission.target).coerceIn(0f, 1f) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(4.dp)),
                            color = if (claimed) MatchaGreen else CoinGold
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    if (claimed) {
                        Icon(Icons.Default.CheckCircle, contentDescription = "Claimed", tint = MatchaGreen)
                    } else {
                        Button(
                            onClick = { viewModel.claimMission(mission) },
                            enabled = readyToClaim,
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                            modifier = Modifier.testTag("claim_mission_${mission.id}")
                        ) {
                            Text("+${mission.coinReward} 🌸")
                        }
                    }
                }
            }
        }

        // 7. Weak Topics + Offline + Profile/Settings shortcuts
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                Card(
                    modifier = Modifier
                        .weight(1f)
                        .clickable { onNavigate("revision") }
                        .testTag("home_weak_topics_card"),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Icon(Icons.Default.Refresh, contentDescription = null, tint = SakuraPink)
                        Spacer(Modifier.height(6.dp))
                        Text("Weak Topics", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Text(
                            text = if (weakWordCount > 0) "$weakWordCount words to revise" else "SRS ready!",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Card(
                    modifier = Modifier
                        .weight(1f)
                        .clickable { onNavigate("downloads") }
                        .testTag("home_offline_card"),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Icon(Icons.Default.CloudDownload, contentDescription = null, tint = SkyIndigo)
                        Spacer(Modifier.height(6.dp))
                        Text("Offline Study", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Text(
                            text = "$downloadedCount/${packs.size} packs saved",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                OutlinedButton(
                    onClick = { onNavigate("profile") },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("home_profile_button")
                ) {
                    Icon(Icons.Default.Person, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Profile")
                }
                OutlinedButton(
                    onClick = { onNavigate("settings") },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("home_settings_button")
                ) {
                    Icon(Icons.Default.Settings, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Settings")
                }
                OutlinedButton(
                    onClick = { onNavigate("adventure") },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("home_adventure_button")
                ) {
                    Icon(Icons.Default.Explore, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Map")
                }
            }
        }
    }
}

@Composable
private fun QuickModuleTile(
    title: String,
    subtitle: String,
    icon: ImageVector,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
        modifier = Modifier
            .width(126.dp)
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .testTag("quick_module_${title.lowercase()}")
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Icon(icon, contentDescription = title, tint = ToriiRed, modifier = Modifier.size(24.dp))
            Spacer(Modifier.height(8.dp))
            Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
            Text(subtitle, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
