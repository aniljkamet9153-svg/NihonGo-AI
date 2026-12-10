package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.model.ChatMessageDoc
import com.example.data.model.JlptLevel
import com.example.data.model.SenseiChatMode
import com.example.ui.theme.SakuraPink
import com.example.ui.theme.ToriiRed
import com.example.ui.viewmodel.DataState
import com.example.ui.viewmodel.MainViewModel
import com.example.ui.viewmodel.SenseiStreamState
import com.example.ui.viewmodel.SenseiViewModel

private val everydayScenarios = listOf(
    "Meeting someone" to "Let's roleplay meeting a new Japanese friend for the first time. Explain in Hindi.",
    "Introducing yourself" to "Teach me how to introduce myself in Japanese (name, India, hobby) with Hindi explanation.",
    "Ordering food" to "Roleplay ordering ramen and green tea at a Tokyo restaurant with Romaji and Hindi.",
    "Shopping" to "Practice shopping at a Japanese store: asking price and paying politely.",
    "Asking directions" to "Roleplay asking for directions to Tokyo Station in polite Japanese.",
    "Talking about hobbies" to "Help me talk about my hobbies (anime, travel, music) in Japanese.",
    "Visiting Japan" to "Give me essential travel Japanese phrases for visiting Kyoto and Mount Fuji."
)

@Composable
fun SenseiChatScreen(
    mainViewModel: MainViewModel,
    senseiViewModel: SenseiViewModel
) {
    val context = LocalContext.current
    val isOnline by mainViewModel.isOnline.collectAsStateWithLifecycle()
    val profileState by mainViewModel.profileState.collectAsStateWithLifecycle()
    val historyState by senseiViewModel.chatHistoryState.collectAsStateWithLifecycle()
    val selectedMode by senseiViewModel.selectedMode.collectAsStateWithLifecycle()
    val streamState by senseiViewModel.streamState.collectAsStateWithLifecycle()

    val profile = (profileState as? DataState.Success)?.data ?: mainViewModel.currentProfile()
    val jlptLevel = JlptLevel.fromString(profile.jlptLevel)
    val messages = (historyState as? DataState.Success)?.data.orEmpty()

    var inputText by remember { mutableStateOf("") }
    val listState = rememberLazyListState()

    val micLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            mainViewModel.speechEngine.startJapaneseListening(
                onResult = { spoken -> inputText = spoken },
                onError = { err -> mainViewModel.showMessage(err) }
            )
        } else {
            mainViewModel.showMessage("Microphone permission needed for voice input.")
        }
    }

    LaunchedEffect(messages.size, streamState) {
        val total = messages.size + if (streamState is SenseiStreamState.Streaming || streamState is SenseiStreamState.Loading) 1 else 0
        if (total > 0) {
            listState.animateScrollToItem(total)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .imePadding()
    ) {
        // Sakura Sensei Header
        Surface(
            color = MaterialTheme.colorScheme.surfaceVariant,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Image(
                        painter = painterResource(id = R.drawable.img_sakura_sensei_1796868050863),
                        contentDescription = "Sakura Sensei AI Teacher",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(46.dp)
                            .clip(CircleShape)
                    )
                    Spacer(Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Sakura Sensei • एआई जापानी शिक्षक", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text(
                            text = "${selectedMode.hindiLabel} • JLPT ${jlptLevel.label}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                // 7 AI Teaching Modes
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(SenseiChatMode.entries) { mode ->
                        FilterChip(
                            selected = selectedMode == mode,
                            onClick = { senseiViewModel.selectMode(mode) },
                            label = { Text(mode.title) }
                        )
                    }
                }

                // 7 Everyday Conversation Scenarios
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(everydayScenarios) { (label, prompt) ->
                        AssistChip(
                            onClick = {
                                senseiViewModel.sendMessage(
                                    prompt = prompt,
                                    jlptLevel = jlptLevel,
                                    isOnline = isOnline
                                )
                            },
                            label = { Text(label) }
                        )
                    }
                }
            }
        }

        if (!isOnline) {
            Surface(
                color = MaterialTheme.colorScheme.errorContainer,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.CloudOff, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "ऑफ़लाइन मोड: लाइव Gemini AI Sensei के लिए इंटरनेट आवश्यक है। हीरागाना, काताकाना, कांजी और व्याकरण ऑफ़लाइन चलते हैं।",
                        style = MaterialTheme.typography.labelSmall
                    )
                }
            }
        }

        // Chat Message List
        LazyColumn(
            state = listState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (messages.isEmpty() && streamState is SenseiStreamState.Idle) {
                item {
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text("こんにちは! मैं सकुरा सेंसेई हूँ 🌸", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text(
                                "आप मुझसे हिंदी, अंग्रेज़ी या जापानी में कुछ भी पूछ सकते हैं — व्याकरण, कांजी, बातचीत अभ्यास या JLPT प्रश्न। ऊपर दिए किसी भी सिचुएशन चिप पर टैप करके तुरंत शुरू करें!",
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }
                }
            }

            items(messages, key = { it.id.ifBlank { "${it.role}_${it.text.hashCode()}" } }) { msg ->
                ChatBubble(
                    message = msg,
                    onSpeak = { mainViewModel.speechEngine.speakJapanese(it) }
                )
            }

            when (val st = streamState) {
                is SenseiStreamState.Loading -> {
                    item {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(8.dp)) {
                            CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                            Spacer(Modifier.width(10.dp))
                            Text("Sakura Sensei सोच रही हैं...", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
                is SenseiStreamState.Streaming -> {
                    item {
                        ChatBubble(
                            message = ChatMessageDoc(role = "model", text = st.partialText),
                            onSpeak = {}
                        )
                    }
                }
                is SenseiStreamState.Error -> {
                    item {
                        Card(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(st.message, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onErrorContainer)
                                Button(
                                    onClick = {
                                        senseiViewModel.sendMessage(
                                            prompt = st.lastPrompt,
                                            jlptLevel = jlptLevel,
                                            isOnline = isOnline
                                        )
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = ToriiRed),
                                    modifier = Modifier.testTag("sensei_retry_button")
                                ) {
                                    Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("Retry")
                                }
                            }
                        }
                    }
                }
                SenseiStreamState.Idle -> Unit
            }
        }

        // Input Composer
        Surface(
            color = MaterialTheme.colorScheme.surfaceVariant,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = {
                        val hasPerm = ContextCompat.checkSelfPermission(
                            context,
                            Manifest.permission.RECORD_AUDIO
                        ) == PackageManager.PERMISSION_GRANTED
                        if (hasPerm) {
                            mainViewModel.speechEngine.startJapaneseListening(
                                onResult = { spoken -> inputText = spoken },
                                onError = { err -> mainViewModel.showMessage(err) }
                            )
                        } else {
                            micLauncher.launch(Manifest.permission.RECORD_AUDIO)
                        }
                    },
                    modifier = Modifier.testTag("sensei_mic_button")
                ) {
                    Icon(Icons.Default.Mic, contentDescription = "Voice input", tint = SakuraPink)
                }

                OutlinedTextField(
                    value = inputText,
                    onValueChange = { inputText = it },
                    placeholder = { Text("Ask Sakura Sensei in Hindi or Japanese...") },
                    maxLines = 3,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("sensei_chat_input")
                )

                Spacer(Modifier.width(6.dp))

                val isBusy = streamState is SenseiStreamState.Loading || streamState is SenseiStreamState.Streaming
                IconButton(
                    onClick = {
                        val toSend = inputText.trim()
                        if (toSend.isNotEmpty() && !isBusy) {
                            inputText = ""
                            senseiViewModel.sendMessage(
                                prompt = toSend,
                                jlptLevel = jlptLevel,
                                isOnline = isOnline
                            )
                        }
                    },
                    enabled = inputText.isNotBlank() && !isBusy,
                    modifier = Modifier.testTag("sensei_send_button")
                ) {
                    Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Send message", tint = ToriiRed)
                }
            }
        }
    }
}

@Composable
private fun ChatBubble(
    message: ChatMessageDoc,
    onSpeak: (String) -> Unit
) {
    val isUser = message.role == "user"
    Box(
        modifier = Modifier.fillMaxWidth(),
        contentAlignment = if (isUser) Alignment.CenterEnd else Alignment.CenterStart
    ) {
        Card(
            shape = RoundedCornerShape(
                topStart = 18.dp,
                topEnd = 18.dp,
                bottomStart = if (isUser) 18.dp else 4.dp,
                bottomEnd = if (isUser) 4.dp else 18.dp
            ),
            colors = CardDefaults.cardColors(
                containerColor = if (isUser) ToriiRed else MaterialTheme.colorScheme.surfaceVariant
            ),
            modifier = Modifier.fillMaxWidth(0.88f)
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = message.text,
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (isUser) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                )
                if (!isUser && message.text.isNotBlank()) {
                    Row(horizontalArrangement = Arrangement.End, modifier = Modifier.fillMaxWidth()) {
                        IconButton(
                            onClick = { onSpeak(message.text.take(180)) },
                            modifier = Modifier.size(36.dp)
                        ) {
                            Icon(
                                Icons.AutoMirrored.Filled.VolumeUp,
                                contentDescription = "Read Sensei reply aloud",
                                modifier = Modifier.size(18.dp),
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }
        }
    }
}
