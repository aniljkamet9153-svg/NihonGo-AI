package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.curriculum.PracticeCurriculum
import com.example.data.model.LessonCategory
import com.example.ui.components.SpeakAudioButton
import com.example.ui.theme.MatchaGreen
import com.example.ui.theme.SakuraPink
import com.example.ui.theme.ToriiRed
import com.example.ui.viewmodel.MainViewModel
import kotlin.math.roundToInt

@Composable
fun SpeakingPracticeScreen(viewModel: MainViewModel) {
    val context = LocalContext.current
    val prefs by viewModel.preferences.collectAsStateWithLifecycle()
    val speechStatus by viewModel.speechStatus.collectAsStateWithLifecycle()

    val drills = PracticeCurriculum.speakingDrills
    var activeIndex by remember { mutableIntStateOf(0) }
    val activeDrill = drills[activeIndex]
    var recognizedPhrase by remember(activeDrill.id) { mutableStateOf("") }
    var feedbackMessage by remember(activeDrill.id) { mutableStateOf<String?>(null) }
    var permissionDeniedMsg by remember { mutableStateOf<String?>(null) }

    fun evaluateSpokenText(spoken: String) {
        recognizedPhrase = spoken
        val cleanSpoken = spoken.replace(" ", "").replace("　", "").replace("、", "").replace("。", "")
        val targetJp = activeDrill.targetJapanese.replace(" ", "").replace("、", "").replace("。", "")
        val targetHira = activeDrill.expectedHiragana.replace(" ", "")
        val overlap = cleanSpoken.count { it in targetJp || it in targetHira }
        val denominator = maxOf(targetJp.length, 1)
        val scorePercent = ((overlap.toFloat() / denominator) * 100f).roundToInt().coerceIn(0, 100)
        feedbackMessage = when {
            cleanSpoken.isBlank() -> "आवाज़ सुनाई नहीं दी। कृपया शांत जगह पर माइक दबाकर दोबारा बोलें।"
            scorePercent >= 70 -> "बहुत बढ़िया! (~$scorePercent% मिलान) — स्पष्ट और स्वाभाविक प्रयास।"
            scorePercent >= 40 -> "अच्छा प्रयास (~$scorePercent% मिलान) — पहले ऑडियो सुनें और धीरे-धीरे दोहराएँ।"
            else -> "दोबारा प्रयास करें (~$scorePercent% मिलान) — ऊपर दिए उच्चारण टिप को पढ़ें।"
        }
        if (scorePercent >= 60) {
            viewModel.completeLesson(
                lessonId = "speaking_${activeDrill.id}",
                category = LessonCategory.SPEAKING,
                jlptLevel = activeDrill.jlptLevel,
                scorePercent = scorePercent,
                xpReward = 25,
                coinBonus = 5
            )
        }
    }

    fun startMicCapture() {
        permissionDeniedMsg = null
        viewModel.speechEngine.startJapaneseListening(
            onResult = { spoken -> evaluateSpokenText(spoken) },
            onError = { err -> feedbackMessage = err }
        )
    }

    val micPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            startMicCapture()
        } else {
            permissionDeniedMsg = "माइक्रोफ़ोन अनुमति अस्वीकृत हुई। आप अभी भी जापानी ऑडियो सुनकर स्वयं बोलने का अभ्यास कर सकते हैं।"
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text(
                text = "Speaking Practice • बोलने का अभ्यास",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "जापानी उच्चारण सुनें, गति चुनें और माइक से बोलकर अभ्यास करें।",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        if (!speechStatus.japaneseTtsSupported && speechStatus.ttsReady) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Info, contentDescription = null, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "इस डिवाइस में Japanese TTS वॉइस पैक इंस्टॉल नहीं है। कृपया Android Settings → Text-to-Speech से Japanese वॉइस जोड़ें।",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }
        }

        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(drills.indices.toList()) { idx ->
                    val d = drills[idx]
                    FilterChip(
                        selected = idx == activeIndex,
                        onClick = { activeIndex = idx },
                        label = { Text("${idx + 1}. ${d.title}") }
                    )
                }
            }
        }

        item {
            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            color = MaterialTheme.colorScheme.primaryContainer,
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text(
                                text = "${activeDrill.jlptLevel.label} • ${activeDrill.title}",
                                style = MaterialTheme.typography.labelMedium,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                        SpeakAudioButton(
                            textToSpeak = activeDrill.targetJapanese,
                            onSpeak = { viewModel.speechEngine.speakJapanese(it) }
                        )
                    }

                    Text(
                        text = activeDrill.targetJapanese,
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = activeDrill.expectedHiragana,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    if (prefs.showRomaji) {
                        Text(
                            text = activeDrill.romaji,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Text(
                        text = "हिंदी अर्थ: ${activeDrill.hindiMeaning}",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Surface(
                        color = MaterialTheme.colorScheme.background,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "उच्चारण टिप: ${activeDrill.tipHindi}",
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(10.dp)
                        )
                    }

                    // Audio speed slider
                    Column {
                        Text(
                            text = "Audio Speed: ${"%.2f".format(prefs.ttsSpeed)}x",
                            style = MaterialTheme.typography.labelMedium
                        )
                        Slider(
                            value = prefs.ttsSpeed,
                            onValueChange = { viewModel.setTtsSpeed(it) },
                            valueRange = 0.6f..1.25f
                        )
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                        Button(
                            onClick = {
                                if (speechStatus.isListening) {
                                    viewModel.speechEngine.stopListening()
                                } else {
                                    val hasPerm = ContextCompat.checkSelfPermission(
                                        context,
                                        Manifest.permission.RECORD_AUDIO
                                    ) == PackageManager.PERMISSION_GRANTED
                                    if (hasPerm) {
                                        startMicCapture()
                                    } else {
                                        micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                                    }
                                }
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (speechStatus.isListening) SakuraPink else ToriiRed
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .height(50.dp)
                                .testTag("speaking_mic_button")
                        ) {
                            Icon(
                                imageVector = if (speechStatus.isListening) Icons.Default.Stop else Icons.Default.Mic,
                                contentDescription = "Speak Japanese"
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(if (speechStatus.isListening) "Listening... Stop" else "Speak Japanese")
                        }
                    }

                    permissionDeniedMsg?.let { msg ->
                        Text(msg, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
                    }

                    if (recognizedPhrase.isNotBlank()) {
                        Surface(
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text("Recognized Speech:", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                                Text(recognizedPhrase, style = MaterialTheme.typography.titleMedium)
                            }
                        }
                    }

                    feedbackMessage?.let { fb ->
                        Text(
                            text = fb,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MatchaGreen,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }

        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f)),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text(
                    text = "नोट: Android Speech Recognition (ja-JP) अनुमानित शब्द-मिलान देता है — यह pitch accent का पूर्ण ध्वनि-विश्लेषण नहीं करता। सर्वोत्तम परिणाम के लिए शांत वातावरण में स्पष्ट बोलें।",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(12.dp)
                )
            }
        }
    }
}

@Composable
fun ListeningPracticeScreen(viewModel: MainViewModel) {
    val prefs by viewModel.preferences.collectAsStateWithLifecycle()
    val exercises = PracticeCurriculum.listeningExercises
    var currentIndex by remember { mutableIntStateOf(0) }
    var selectedOption by remember(currentIndex) { mutableStateOf<Int?>(null) }
    var showTranscript by remember(currentIndex) { mutableStateOf(false) }

    val exercise = exercises[currentIndex]

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text(
                text = "Listening Practice • सुनने का अभ्यास",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "जापानी संवाद ध्यान से सुनें और सही उत्तर चुनें।",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(exercises.indices.toList()) { idx ->
                    val item = exercises[idx]
                    FilterChip(
                        selected = idx == currentIndex,
                        onClick = { currentIndex = idx },
                        label = { Text("${idx + 1}. ${item.title}") }
                    )
                }
            }
        }

        item {
            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Default.Headphones,
                            contentDescription = null,
                            tint = ToriiRed,
                            modifier = Modifier.size(28.dp)
                        )
                        Spacer(Modifier.width(10.dp))
                        Column {
                            Text(exercise.title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                            Text("JLPT ${exercise.jlptLevel.label} Audio Clip", style = MaterialTheme.typography.labelMedium)
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(0.65f to "0.65x Slow", 0.85f to "0.85x Natural", 1.0f to "1.0x Normal").forEach { (speed, label) ->
                            FilterChip(
                                selected = kotlin.math.abs(prefs.ttsSpeed - speed) < 0.08f,
                                onClick = { viewModel.setTtsSpeed(speed) },
                                label = { Text(label) }
                            )
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                        Button(
                            onClick = { viewModel.speechEngine.speakJapanese(exercise.spokenJapanese) },
                            colors = ButtonDefaults.buttonColors(containerColor = ToriiRed),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("listening_play_button")
                        ) {
                            Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text("Play Audio")
                        }
                        OutlinedButton(
                            onClick = { showTranscript = !showTranscript },
                            modifier = Modifier.height(48.dp)
                        ) {
                            Icon(
                                if (showTranscript) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                contentDescription = "Toggle transcript"
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(if (showTranscript) "Hide" else "Script")
                        }
                    }

                    if (showTranscript) {
                        Surface(
                            color = MaterialTheme.colorScheme.background,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(exercise.spokenJapanese, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                if (prefs.showRomaji) {
                                    Text(exercise.romajiTranscript, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                Text("हिंदी: ${exercise.hindiMeaning}", style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                    }
                }
            }
        }

        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = exercise.question.prompt,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    exercise.question.options.forEachIndexed { idx, opt ->
                        val answered = selectedOption != null
                        val isCorrect = idx == exercise.question.correctIndex
                        val isPicked = idx == selectedOption
                        val container = when {
                            answered && isCorrect -> MatchaGreen
                            answered && isPicked && !isCorrect -> MaterialTheme.colorScheme.error
                            else -> MaterialTheme.colorScheme.secondary
                        }
                        Button(
                            onClick = {
                                if (!answered) {
                                    selectedOption = idx
                                    val score = if (isCorrect) 100 else 30
                                    viewModel.completeLesson(
                                        lessonId = "listening_${exercise.id}",
                                        category = LessonCategory.LISTENING,
                                        jlptLevel = exercise.jlptLevel,
                                        scorePercent = score,
                                        xpReward = 25,
                                        coinBonus = 5
                                    )
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = container),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("listening_option_$idx")
                        ) {
                            Text(opt)
                        }
                    }

                    if (selectedOption != null) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.CheckCircle, contentDescription = null, tint = MatchaGreen, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = exercise.question.explanationHindi,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MatchaGreen
                            )
                        }
                        if (currentIndex < exercises.lastIndex) {
                            OutlinedButton(
                                onClick = { currentIndex += 1 },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("Next Listening Exercise →")
                            }
                        }
                    }
                }
            }
        }
    }
}
