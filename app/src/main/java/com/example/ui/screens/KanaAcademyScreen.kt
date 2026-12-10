package com.example.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Brush
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Headphones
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
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.curriculum.KanaCurriculum
import com.example.data.model.JlptLevel
import com.example.data.model.KanaChar
import com.example.data.model.KanaGroup
import com.example.data.model.LessonCategory
import com.example.ui.components.SpeakAudioButton
import com.example.ui.theme.MatchaGreen
import com.example.ui.theme.ToriiRed
import com.example.ui.viewmodel.MainViewModel

@Composable
fun KanaAcademyScreen(
    isHiragana: Boolean,
    viewModel: MainViewModel
) {
    val allChars = remember(isHiragana) {
        if (isHiragana) KanaCurriculum.allHiragana else KanaCurriculum.allKatakana
    }
    var selectedTab by remember { mutableIntStateOf(0) }
    var selectedGroup by remember { mutableStateOf(KanaGroup.BASIC) }
    val groupChars = remember(allChars, selectedGroup) {
        allChars.filter { it.group == selectedGroup }
    }
    var activeChar by remember(selectedGroup, isHiragana) {
        mutableStateOf(groupChars.first())
    }

    val tabs = listOf("Chart", "Write", "Match", "Audio Quiz")

    Column(modifier = Modifier.fillMaxSize()) {
        TabRow(selectedTabIndex = selectedTab) {
            tabs.forEachIndexed { idx, title ->
                Tab(
                    selected = selectedTab == idx,
                    onClick = { selectedTab = idx },
                    text = { Text(title, maxLines = 1) },
                    modifier = Modifier.testTag("kana_tab_$idx")
                )
            }
        }

        // Group selector (Basic 46, Dakuten/Handakuten 25, Yōon 33)
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(KanaGroup.entries) { group ->
                FilterChip(
                    selected = selectedGroup == group,
                    onClick = { selectedGroup = group },
                    label = { Text(group.hindiLabel) }
                )
            }
        }

        when (selectedTab) {
            0 -> KanaChartTab(
                chars = groupChars,
                activeChar = activeChar,
                onSelect = {
                    activeChar = it
                    viewModel.speechEngine.speakJapanese(it.symbol)
                },
                onSpeak = { viewModel.speechEngine.speakJapanese(it) }
            )
            1 -> KanaWritingTab(
                chars = groupChars,
                activeChar = activeChar,
                onSelect = { activeChar = it },
                onSpeak = { viewModel.speechEngine.speakJapanese(it) }
            )
            2 -> KanaMatchingGameTab(
                chars = groupChars,
                isHiragana = isHiragana,
                onCompleted = { score ->
                    val lessonId = if (isHiragana) "hira_unit_1" else "kata_unit_1"
                    val cat = if (isHiragana) LessonCategory.HIRAGANA else LessonCategory.KATAKANA
                    viewModel.completeLesson(lessonId, cat, JlptLevel.N5, score, 35)
                }
            )
            else -> KanaListeningQuizTab(
                chars = groupChars,
                isHiragana = isHiragana,
                onSpeak = { viewModel.speechEngine.speakJapanese(it) },
                onCompleted = { score ->
                    val lessonId = if (isHiragana) "hira_unit_2" else "kata_unit_2"
                    val cat = if (isHiragana) LessonCategory.HIRAGANA else LessonCategory.KATAKANA
                    viewModel.completeLesson(lessonId, cat, JlptLevel.N5, score, 40)
                }
            )
        }
    }
}

@Composable
private fun KanaChartTab(
    chars: List<KanaChar>,
    activeChar: KanaChar,
    onSelect: (KanaChar) -> Unit,
    onSpeak: (String) -> Unit
) {
    Column(modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
        // Detail spotlight card
        Card(
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.primaryContainer,
                            modifier = Modifier.size(66.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = activeChar.symbol,
                                    fontSize = 34.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            }
                        }
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text(
                                "${activeChar.romaji.uppercase()}  •  हिंदी: ${activeChar.hindiSound}",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                "Strokes: ${activeChar.strokeCount}  •  Example: ${activeChar.exampleWord} (${activeChar.exampleReading})",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                "अर्थ: ${activeChar.exampleHindi}",
                                style = MaterialTheme.typography.bodySmall,
                                color = ToriiRed,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                    SpeakAudioButton(textToSpeak = activeChar.symbol, onSpeak = onSpeak)
                }
                Text(
                    "स्ट्रोक क्रम: ${activeChar.strokeGuideHindi}",
                    style = MaterialTheme.typography.bodySmall
                )
                Text(
                    "याद रखने की ट्रिक: ${activeChar.mnemonicHindi}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Spacer(Modifier.height(12.dp))

        // Interactive Kana Grid
        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = 62.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(bottom = 20.dp),
            modifier = Modifier.weight(1f)
        ) {
            items(chars, key = { it.id }) { item ->
                val isSelected = item.id == activeChar.id
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = if (isSelected) ToriiRed else MaterialTheme.colorScheme.surfaceContainerLow,
                    modifier = Modifier
                        .height(68.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .clickable { onSelect(item) }
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                        modifier = Modifier.padding(4.dp)
                    ) {
                        Text(
                            text = item.symbol,
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "${item.romaji} (${item.hindiSound})",
                            style = MaterialTheme.typography.labelSmall,
                            maxLines = 1,
                            color = if (isSelected) Color.White.copy(alpha = 0.9f) else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun InteractiveWritingCanvas(
    guideSymbol: String,
    strokeGuideHindi: String,
    modifier: Modifier = Modifier
) {
    val strokes = remember(guideSymbol) { mutableStateListOf<List<Offset>>() }
    var currentStroke by remember(guideSymbol) { mutableStateOf<List<Offset>>(emptyList()) }
    var showGuide by remember { mutableStateOf(true) }

    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(250.dp)
                .clip(RoundedCornerShape(20.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant)
                .border(2.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(20.dp))
                .pointerInput(guideSymbol) {
                    detectDragGestures(
                        onDragStart = { offset -> currentStroke = listOf(offset) },
                        onDrag = { change, _ ->
                            change.consume()
                            currentStroke = currentStroke + change.position
                        },
                        onDragEnd = {
                            if (currentStroke.isNotEmpty()) {
                                strokes.add(currentStroke)
                                currentStroke = emptyList()
                            }
                        }
                    )
                }
                .testTag("writing_practice_canvas"),
            contentAlignment = Alignment.Center
        ) {
            if (showGuide) {
                Text(
                    text = guideSymbol,
                    fontSize = 156.sp,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.13f),
                    fontWeight = FontWeight.Bold
                )
            }
            val strokeColor = ToriiRed
            val gridColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
            Canvas(modifier = Modifier.fillMaxSize()) {
                // Crosshair guides
                drawLine(gridColor, Offset(size.width / 2f, 0f), Offset(size.width / 2f, size.height), strokeWidth = 2f)
                drawLine(gridColor, Offset(0f, size.height / 2f), Offset(size.width, size.height / 2f), strokeWidth = 2f)

                fun drawPoints(points: List<Offset>) {
                    if (points.size < 2) return
                    val path = Path().apply {
                        moveTo(points.first().x, points.first().y)
                        for (i in 1 until points.size) {
                            lineTo(points[i].x, points[i].y)
                        }
                    }
                    drawPath(
                        path = path,
                        color = strokeColor,
                        style = Stroke(width = 14f, cap = StrokeCap.Round, join = StrokeJoin.Round)
                    )
                }
                strokes.forEach { drawPoints(it) }
                drawPoints(currentStroke)
            }
        }

        Text(
            text = strokeGuideHindi,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
            OutlinedButton(
                onClick = {
                    strokes.clear()
                    currentStroke = emptyList()
                },
                modifier = Modifier.weight(1f).testTag("clear_canvas_button")
            ) {
                Icon(Icons.Default.Clear, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text("Clear")
            }
            OutlinedButton(
                onClick = { showGuide = !showGuide },
                modifier = Modifier.weight(1f)
            ) {
                Icon(Icons.Default.Brush, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text(if (showGuide) "Hide Guide" else "Show Guide")
            }
        }
    }
}

@Composable
private fun KanaWritingTab(
    chars: List<KanaChar>,
    activeChar: KanaChar,
    onSelect: (KanaChar) -> Unit,
    onSpeak: (String) -> Unit
) {
    LazyColumn(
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
                        "Write: ${activeChar.symbol} (${activeChar.romaji} / ${activeChar.hindiSound})",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        "Strokes: ${activeChar.strokeCount}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                SpeakAudioButton(activeChar.symbol, onSpeak)
            }
        }
        item {
            InteractiveWritingCanvas(
                guideSymbol = activeChar.symbol,
                strokeGuideHindi = activeChar.strokeGuideHindi
            )
        }
        item {
            Text("Choose Character to Practice:", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(6.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(chars, key = { it.id }) { ch ->
                    FilterChip(
                        selected = ch.id == activeChar.id,
                        onClick = { onSelect(ch) },
                        label = { Text("${ch.symbol} ${ch.romaji}") }
                    )
                }
            }
        }
    }
}

@Composable
private fun KanaMatchingGameTab(
    chars: List<KanaChar>,
    isHiragana: Boolean,
    onCompleted: (Int) -> Unit
) {
    val roundChars = remember(chars) { chars.shuffled().take(6) }
    val shuffledSounds = remember(roundChars) { roundChars.shuffled() }
    var selectedSymbolId by remember(roundChars) { mutableStateOf<String?>(null) }
    val matchedIds = remember(roundChars) { mutableStateListOf<String>() }
    var mistakes by remember(roundChars) { mutableIntStateOf(0) }
    var finished by remember(roundChars) { mutableStateOf(false) }

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text(
            text = "Match Japanese Symbol with Hindi / Romaji Sound",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = "Matched: ${matchedIds.size}/${roundChars.size}  •  Mistakes: $mistakes",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        if (finished) {
            val score = ((roundChars.size * 100) / (roundChars.size + mistakes).coerceAtLeast(1)).coerceIn(0, 100)
            Card(
                colors = CardDefaults.cardColors(containerColor = MatchaGreen.copy(alpha = 0.14f)),
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Default.CheckCircle, contentDescription = null, tint = MatchaGreen, modifier = Modifier.size(44.dp))
                    Text("Matching Complete! Score: $score%", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    Text(
                        if (isHiragana) "बढ़िया! हीरागाना मिलान पूरा हुआ।" else "बढ़िया! काताकाना मिलान पूरा हुआ।",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        } else {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    roundChars.forEach { ch ->
                        val isMatched = ch.id in matchedIds
                        val isSelected = selectedSymbolId == ch.id
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = when {
                                isMatched -> MatchaGreen.copy(alpha = 0.2f)
                                isSelected -> ToriiRed
                                else -> MaterialTheme.colorScheme.surfaceVariant
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(54.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .clickable(enabled = !isMatched) { selectedSymbolId = ch.id }
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = ch.symbol,
                                    fontSize = 24.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    shuffledSounds.forEach { ch ->
                        val isMatched = ch.id in matchedIds
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = if (isMatched) MatchaGreen.copy(alpha = 0.2f) else MaterialTheme.colorScheme.surfaceContainerLow,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(54.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .clickable(enabled = !isMatched && selectedSymbolId != null) {
                                    if (selectedSymbolId == ch.id) {
                                        matchedIds.add(ch.id)
                                        selectedSymbolId = null
                                        if (matchedIds.size == roundChars.size) {
                                            finished = true
                                            val score = ((roundChars.size * 100) / (roundChars.size + mistakes).coerceAtLeast(1))
                                            onCompleted(score)
                                        }
                                    } else {
                                        mistakes++
                                    }
                                }
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = "${ch.romaji} (${ch.hindiSound})",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun KanaListeningQuizTab(
    chars: List<KanaChar>,
    isHiragana: Boolean,
    onSpeak: (String) -> Unit,
    onCompleted: (Int) -> Unit
) {
    val quizPool = remember(chars) { chars.shuffled().take(5) }
    var index by remember(quizPool) { mutableIntStateOf(0) }
    var correctCount by remember(quizPool) { mutableIntStateOf(0) }
    var feedback by remember(quizPool) { mutableStateOf<String?>(null) }
    var finished by remember(quizPool) { mutableStateOf(false) }

    val current = quizPool.getOrNull(index) ?: return
    val options = remember(current, chars) {
        (listOf(current) + chars.filter { it.id != current.id }.shuffled().take(3)).shuffled()
    }

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        if (finished) {
            val pct = (correctCount * 100) / quizPool.size
            Text("Audio Revision Quiz Complete!", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            Text("Score: $correctCount / ${quizPool.size} ($pct%)", style = MaterialTheme.typography.titleMedium, color = MatchaGreen)
        } else {
            Text(
                text = "Listening & Recognition Quiz (${index + 1}/${quizPool.size})",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Button(
                onClick = { onSpeak(current.symbol) },
                colors = ButtonDefaults.buttonColors(containerColor = ToriiRed),
                modifier = Modifier.height(54.dp)
            ) {
                Icon(Icons.Default.Headphones, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("Play Sound (${current.hindiSound} / ${current.romaji})")
            }

            options.forEach { opt ->
                OutlinedButton(
                    onClick = {
                        if (opt.id == current.id) {
                            correctCount++
                            feedback = "सही! ${current.symbol} = ${current.romaji} (${current.hindiSound})"
                        } else {
                            feedback = "सही उत्तर: ${current.symbol} (${current.romaji} / ${current.hindiSound})"
                        }
                        if (index + 1 < quizPool.size) {
                            index++
                        } else {
                            finished = true
                            onCompleted((correctCount * 100) / quizPool.size)
                        }
                    },
                    modifier = Modifier.fillMaxWidth().height(54.dp)
                ) {
                    Text(opt.symbol, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                }
            }

            if (feedback != null) {
                Text(feedback!!, style = MaterialTheme.typography.bodyMedium, color = ToriiRed)
            }
        }
    }
}
