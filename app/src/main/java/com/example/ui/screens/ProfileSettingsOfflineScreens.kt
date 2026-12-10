package com.example.ui.screens

import android.Manifest
import android.os.Build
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
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.curriculum.PracticeCurriculum
import com.example.data.firebase.signOutUser
import com.example.data.model.JapaneseExperienceLevel
import com.example.data.model.JlptLevel
import com.example.data.notifications.WorldChatNotificationHelper
import com.example.ui.components.StatPillRow
import com.example.ui.theme.CoinGold
import com.example.ui.theme.MatchaGreen
import com.example.ui.theme.ToriiRed
import com.example.ui.viewmodel.DataState
import com.example.ui.viewmodel.MainViewModel

@Composable
fun ProfileScreen(
    viewModel: MainViewModel,
    onNavigate: (String) -> Unit,
    onSignedOut: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val profileState by viewModel.profileState.collectAsStateWithLifecycle()
    val lessonsState by viewModel.lessonsState.collectAsStateWithLifecycle()
    val savedWordsState by viewModel.savedWordsState.collectAsStateWithLifecycle()
    val isDeleting by viewModel.isDeletingAccount.collectAsStateWithLifecycle()

    val profile = (profileState as? DataState.Success)?.data ?: viewModel.currentProfile()
    val completedLessons = ((lessonsState as? DataState.Success)?.data ?: emptyList()).count { it.completed }
    val savedWordsCount = ((savedWordsState as? DataState.Success)?.data ?: emptyList()).size

    var nameDraft by remember(profile.displayName) { mutableStateOf(profile.displayName) }
    var showDeleteDialog by remember { mutableStateOf(false) }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { if (!isDeleting) showDeleteDialog = false },
            icon = { Icon(Icons.Default.DeleteForever, contentDescription = null, tint = MaterialTheme.colorScheme.error) },
            title = { Text("Delete Account & Cloud Data?") },
            text = {
                Text(
                    "यह आपके अकाउंट, XP, सकुरा कॉइन्स और क्लाउड प्रगति को स्थायी रूप से हटा देगा। क्या आप निश्चित हैं?"
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.deleteAccount {
                            showDeleteDialog = false
                            onSignedOut()
                        }
                    },
                    enabled = !isDeleting,
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                    modifier = Modifier.testTag("confirm_delete_account_button")
                ) {
                    if (isDeleting) {
                        CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                    } else {
                        Text("Delete Permanently")
                    }
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }, enabled = !isDeleting) {
                    Text("Cancel")
                }
            }
        )
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Person, contentDescription = null, tint = ToriiRed, modifier = Modifier.size(36.dp))
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text(profile.displayName, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                            Text(
                                "JLPT Target: ${profile.jlptLevel} • ${profile.sakuraCoins} Sakura Coins",
                                style = MaterialTheme.typography.bodySmall,
                                color = CoinGold,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    StatPillRow(profile = profile)

                    Text(
                        "Lessons Completed: $completedLessons  •  Words Tracked: $savedWordsCount",
                        style = MaterialTheme.typography.labelLarge
                    )
                    Text(
                        "Language: ${profile.learningLanguage}  •  Experience: ${JapaneseExperienceLevel.fromString(profile.experienceLevel).title}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        "Date of Birth: Stored Privately (Never shown publicly)",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (profile.minorAccount) {
                        Surface(
                            color = MaterialTheme.colorScheme.secondaryContainer,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Default.Shield, contentDescription = null, tint = MatchaGreen, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    "Youth Safe Mode Active — Age privacy & non-personalized ads protected.",
                                    style = MaterialTheme.typography.labelSmall
                                )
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
                    Text("Edit Learner Profile", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    OutlinedTextField(
                        value = nameDraft,
                        onValueChange = { nameDraft = it },
                        label = { Text("Display Name") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("profile_name_input")
                    )
                    Button(
                        onClick = { viewModel.updateDisplayName(nameDraft) },
                        enabled = nameDraft.isNotBlank() && nameDraft.trim() != profile.displayName,
                        colors = ButtonDefaults.buttonColors(containerColor = ToriiRed),
                        modifier = Modifier.testTag("save_display_name_button")
                    ) {
                        Text("Save Name")
                    }

                    Text("Select JLPT Target Level:", style = MaterialTheme.typography.labelLarge)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(JlptLevel.entries) { level ->
                            FilterChip(
                                selected = profile.jlptLevel == level.name,
                                onClick = { viewModel.updateJlptLevel(level) },
                                label = { Text(level.label) }
                            )
                        }
                    }
                }
            }
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                OutlinedButton(
                    onClick = { onNavigate("settings") },
                    modifier = Modifier.weight(1f).testTag("open_settings_button")
                ) {
                    Icon(Icons.Default.Settings, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Settings")
                }
                OutlinedButton(
                    onClick = { onNavigate("downloads") },
                    modifier = Modifier.weight(1f).testTag("open_downloads_button")
                ) {
                    Icon(Icons.Default.CloudDownload, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Offline Packs")
                }
            }
        }

        item {
            OutlinedButton(
                onClick = {
                    signOutUser(
                        credentialManager = credentialManager,
                        scope = scope,
                        onSignOutComplete = onSignedOut
                    )
                },
                modifier = Modifier.fillMaxWidth().height(48.dp).testTag("sign_out_button")
            ) {
                Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("Sign Out")
            }
        }

        item {
            TextButton(
                onClick = { showDeleteDialog = true },
                modifier = Modifier.fillMaxWidth().testTag("delete_account_button")
            ) {
                Icon(Icons.Default.DeleteForever, contentDescription = null, tint = MaterialTheme.colorScheme.error)
                Spacer(Modifier.width(6.dp))
                Text("Delete Account & Data", color = MaterialTheme.colorScheme.error)
            }
        }
    }
}

@Composable
fun SettingsScreen(viewModel: MainViewModel) {
    val context = LocalContext.current
    val prefs by viewModel.preferences.collectAsStateWithLifecycle()
    val profileState by viewModel.profileState.collectAsStateWithLifecycle()
    val profile = (profileState as? DataState.Success)?.data ?: viewModel.currentProfile()
    val notificationHelper = remember(context) { WorldChatNotificationHelper(context) }
    var hasNotifPermission by remember { mutableStateOf(notificationHelper.hasNotificationPermission()) }

    val notifPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasNotifPermission = granted
        viewModel.showMessage(
            if (granted) "World Chat notifications enabled!" else "Notification permission denied. You can enable it in Android Settings."
        )
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text("Settings • सेटिंग्स", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        }

        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Study & Audio Preferences", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)

                    Column {
                        Text("Japanese Audio Speed: ${"%.2f".format(prefs.ttsSpeed)}x", style = MaterialTheme.typography.bodyMedium)
                        Slider(
                            value = prefs.ttsSpeed,
                            onValueChange = { viewModel.setTtsSpeed(it) },
                            valueRange = 0.6f..1.25f
                        )
                        OutlinedButton(onClick = { viewModel.speechEngine.speakJapanese("こんにちは、にほんごを べんきょう しましょう。") }) {
                            Text("Test Japanese Voice")
                        }
                    }

                    SettingsToggleRow(
                        title = "Show Romaji Hints",
                        subtitle = "जापानी शब्दों के साथ अंग्रेज़ी रोमाजी दिखाएँ",
                        checked = prefs.showRomaji,
                        onCheckedChange = { viewModel.setShowRomaji(it) }
                    )
                    SettingsToggleRow(
                        title = "Show Hindi Explanations",
                        subtitle = "व्याकरण और शब्दकोश में हिंदी संकेत दिखाएँ",
                        checked = prefs.showHindiHints,
                        onCheckedChange = { viewModel.setShowHindiHints(it) }
                    )
                    SettingsToggleRow(
                        title = "Midnight Dark Theme",
                        subtitle = "रात्रि पढ़ाई के लिए डार्क मोड",
                        checked = prefs.darkMode,
                        onCheckedChange = { viewModel.setDarkMode(it) }
                    )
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
                    Text("Daily Study Goal (Minutes)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(listOf(5, 10, 15, 30, 45)) { mins ->
                            FilterChip(
                                selected = prefs.dailyGoalMinutes == mins,
                                onClick = { viewModel.updateDailyGoal(mins) },
                                label = { Text("$mins min") }
                            )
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
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Security, contentDescription = null, tint = MatchaGreen)
                        Spacer(Modifier.width(8.dp))
                        Text("Ad Safety & Privacy Controls", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    }
                    SettingsToggleRow(
                        title = "Child-Directed Non-Personalized Ads",
                        subtitle = if (profile.minorAccount) {
                            "Youth Safe Mode: locked ON automatically for learners under 18"
                        } else {
                            "कम उम्र के छात्रों के लिए सुरक्षित, गैर-व्यक्तिगत विज्ञापन मोड"
                        },
                        checked = profile.minorAccount || prefs.childDirectedAds,
                        enabled = !profile.minorAccount,
                        onCheckedChange = { viewModel.setChildDirectedAds(it) }
                    )
                    Text(
                        text = "Japanese Master AI में कभी भी अपने-आप कोई विज्ञापन नहीं चलता। विज्ञापन केवल Reward Center में आपके स्पष्ट टैप करने पर ही खुलते हैं।",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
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
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Notifications, contentDescription = null, tint = ToriiRed)
                        Spacer(Modifier.width(8.dp))
                        Text("World Chat Notifications", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    }
                    if (!hasNotifPermission && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        OutlinedButton(
                            onClick = { notifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS) },
                            modifier = Modifier.fillMaxWidth().testTag("grant_notifications_button")
                        ) {
                            Text("Allow Notification Permission (Optional)")
                        }
                    }
                    SettingsToggleRow(
                        title = "New Community Messages",
                        subtitle = "Alert when new text messages arrive in your active study room",
                        checked = prefs.notifyCommunityMessages,
                        onCheckedChange = { viewModel.setNotifyCommunityMessages(it) }
                    )
                    SettingsToggleRow(
                        title = "Community Invitations",
                        subtitle = "Alert when joining private communities via invite code",
                        checked = prefs.notifyCommunityInvites,
                        onCheckedChange = { viewModel.setNotifyCommunityInvites(it) }
                    )
                    SettingsToggleRow(
                        title = "Join Request Approvals",
                        subtitle = "Alert when community join requests are approved",
                        checked = prefs.notifyJoinApprovals,
                        onCheckedChange = { viewModel.setNotifyJoinApprovals(it) }
                    )
                    SettingsToggleRow(
                        title = "Community Announcements",
                        subtitle = "Receive important study club updates",
                        checked = prefs.notifyAnnouncements,
                        onCheckedChange = { viewModel.setNotifyAnnouncements(it) }
                    )
                }
            }
        }
    }
}

@Composable
private fun SettingsToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    enabled: Boolean = true,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
            Text(title, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Switch(checked = checked, onCheckedChange = onCheckedChange, enabled = enabled)
    }
}

@Composable
fun OfflineDownloadManagerScreen(viewModel: MainViewModel) {
    val isOnline by viewModel.isOnline.collectAsStateWithLifecycle()
    val packs by viewModel.downloadedPacks.collectAsStateWithLifecycle()
    val pendingSync by viewModel.pendingSyncCount.collectAsStateWithLifecycle()
    val packStatusMap = packs.associateBy { it.packId }
    val totalDownloadedKb = packs.filter { it.downloaded }.sumOf { it.sizeKb }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text("Offline Download Manager", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            Text(
                "बिना इंटरनेट पढ़ने के लिए कोर्स पैक डाउनलोड व प्रबंधित करें।",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (isOnline) MaterialTheme.colorScheme.primaryContainer
                    else MaterialTheme.colorScheme.secondaryContainer
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            if (isOnline) Icons.Default.CloudDone else Icons.Default.CloudOff,
                            contentDescription = null,
                            tint = if (isOnline) MatchaGreen else ToriiRed
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = if (isOnline) "Online — Cloud Sync Active" else "Offline — Local Room Cache Active",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Text(
                        text = "Downloaded Storage: ${totalDownloadedKb} KB  •  Pending Cloud Sync Items: $pendingSync",
                        style = MaterialTheme.typography.bodySmall
                    )
                    Button(
                        onClick = { viewModel.triggerManualSync() },
                        colors = ButtonDefaults.buttonColors(containerColor = ToriiRed),
                        modifier = Modifier.testTag("manual_sync_button")
                    ) {
                        Icon(Icons.Default.Sync, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Sync Now")
                    }
                }
            }
        }

        items(PracticeCurriculum.offlinePacks, key = { it.id }) { pack ->
            val entity = packStatusMap[pack.id]
            val isDownloaded = entity?.downloaded == true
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
                            Text(pack.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text(pack.hindiDescription, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(
                                "${pack.jlptLevel.label} • ${pack.itemCount} items • ${pack.estimatedSizeKb} KB",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                    Row(horizontalArrangement = Arrangement.End, modifier = Modifier.fillMaxWidth()) {
                        if (isDownloaded) {
                            OutlinedButton(
                                onClick = { viewModel.setPackDownloaded(pack.id, download = false) },
                                modifier = Modifier.testTag("remove_pack_${pack.id}")
                            ) {
                                Text("Downloaded ✓ (Remove)")
                            }
                        } else {
                            Button(
                                onClick = { viewModel.setPackDownloaded(pack.id, download = true) },
                                colors = ButtonDefaults.buttonColors(containerColor = MatchaGreen),
                                modifier = Modifier.testTag("download_pack_${pack.id}")
                            ) {
                                Icon(Icons.Default.CloudDownload, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Download Offline")
                            }
                        }
                    }
                }
            }
        }

        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("Offline vs Online Features", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    Text("✓ Offline: Hiragana, Katakana, Kanji, Grammar, Dictionary, Reading, Writing Canvas, JLPT Mocks, Local Progress Queue", style = MaterialTheme.typography.bodySmall)
                    Text("• Online Only: Live Gemini AI Sensei Chat, Cloud Sync & Leaderboard, AdMob Rewarded Ads", style = MaterialTheme.typography.bodySmall)
                }
            }
        }
    }
}
