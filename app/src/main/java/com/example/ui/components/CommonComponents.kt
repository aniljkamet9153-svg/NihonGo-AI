package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.UserProfile
import com.example.ui.theme.CoinGold
import com.example.ui.theme.CoinGoldLight
import com.example.ui.theme.MatchaGreen
import com.example.ui.theme.SakuraPink
import com.example.ui.theme.ToriiRed
import com.example.ui.viewmodel.PendingCoinUnlock

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AcademyTopBar(
    title: String,
    profile: UserProfile,
    isOnline: Boolean,
    showBack: Boolean = false,
    onBack: () -> Unit = {},
    onCoinClick: () -> Unit = {}
) {
    TopAppBar(
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (!isOnline) {
                    Spacer(Modifier.width(8.dp))
                    Surface(
                        color = MaterialTheme.colorScheme.secondaryContainer,
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                Icons.Default.CloudOff,
                                contentDescription = "Offline mode active",
                                modifier = Modifier.size(14.dp),
                                tint = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                            Spacer(Modifier.width(4.dp))
                            Text("Offline", style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
            }
        },
        navigationIcon = {
            if (showBack) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("top_bar_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Navigate back"
                    )
                }
            }
        },
        actions = {
            // Prominent Sakura Coin Balance Pill in Header
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = CoinGoldLight,
                modifier = Modifier
                    .padding(end = 8.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .clickable(onClick = onCoinClick)
                    .testTag("header_sakura_coins_badge")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.Default.MonetizationOn,
                        contentDescription = "Sakura Coins balance",
                        tint = CoinGold,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = "${profile.sakuraCoins}",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF543500)
                    )
                }
            }
            // Streak Pill
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.primaryContainer,
                modifier = Modifier.padding(end = 10.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.Default.LocalFireDepartment,
                        contentDescription = "Daily study streak",
                        tint = ToriiRed,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(2.dp))
                    Text(
                        text = "${profile.streakDays}",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.background
        )
    )
}

@Composable
fun OfflineStatusStrip(isOnline: Boolean) {
    AnimatedVisibility(visible = !isOnline, enter = fadeIn(), exit = fadeOut()) {
        Surface(
            color = MaterialTheme.colorScheme.secondaryContainer,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    Icons.Default.CloudOff,
                    contentDescription = "Offline",
                    tint = MaterialTheme.colorScheme.onSecondaryContainer,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "Offline Mode: Kana, Kanji, Grammar, Vocabulary & Downloaded Packs work offline. Gemini AI Sensei & Rewarded Ads require internet.",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSecondaryContainer
                )
            }
        }
    }
}

@Composable
fun SpeakAudioButton(
    textToSpeak: String,
    onSpeak: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = CircleShape,
        color = MaterialTheme.colorScheme.primaryContainer,
        modifier = modifier
            .size(48.dp)
            .clip(CircleShape)
            .clickable { onSpeak(textToSpeak) }
            .testTag("speak_audio_button")
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                contentDescription = "Play Japanese pronunciation",
                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier.size(22.dp)
            )
        }
    }
}

@Composable
fun StatPillRow(profile: UserProfile, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        StatMiniCard(
            icon = Icons.Default.Star,
            iconTint = CoinGold,
            value = "${profile.xp} XP",
            label = "Total XP",
            modifier = Modifier.weight(1f)
        )
        StatMiniCard(
            icon = Icons.Default.LocalFireDepartment,
            iconTint = ToriiRed,
            value = "${profile.streakDays}d",
            label = "Streak",
            modifier = Modifier.weight(1f)
        )
        StatMiniCard(
            icon = Icons.Default.Favorite,
            iconTint = SakuraPink,
            value = "${profile.hearts}/5",
            label = "Hearts",
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun StatMiniCard(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    iconTint: Color,
    value: String,
    label: String,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        shape = RoundedCornerShape(16.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, contentDescription = label, tint = iconTint, modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(6.dp))
            Column {
                Text(value, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
fun CoinUnlockConfirmationDialog(
    pending: PendingCoinUnlock,
    currentBalance: Int,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    onGoToRewardCenter: () -> Unit
) {
    val hasEnough = currentBalance >= pending.coinCost
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            Icon(
                imageVector = if (hasEnough) Icons.Default.Lock else Icons.Default.MonetizationOn,
                contentDescription = "Unlock with Sakura Coins",
                tint = CoinGold,
                modifier = Modifier.size(32.dp)
            )
        },
        title = {
            Text(
                text = if (hasEnough) "Unlock Lesson?" else "Need More Sakura Coins",
                style = MaterialTheme.typography.titleLarge
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = pending.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Cost: ${pending.coinCost} Sakura Coins  •  Your Balance: $currentBalance Coins",
                    style = MaterialTheme.typography.bodyMedium
                )
                if (hasEnough) {
                    Text(
                        text = "यह पाठ एक बार अनलॉक करने पर आपके अकाउंट में हमेशा के लिए उपलब्ध रहेगा। सिक्के केवल एक बार काटे जाएँगे।",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    Text(
                        text = "आपके पास पर्याप्त सकुरा कॉइन्स नहीं हैं। आप Reward Center में डेली रिवॉर्ड ले सकते हैं या अपनी इच्छा से एक Rewarded Ad देखकर +10 कॉइन्स कमा सकते हैं।",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        },
        confirmButton = {
            if (hasEnough) {
                Button(
                    onClick = onConfirm,
                    modifier = Modifier.testTag("confirm_coin_spend_button")
                ) {
                    Text("Spend ${pending.coinCost} Coins")
                }
            } else {
                Button(
                    onClick = {
                        onDismiss()
                        onGoToRewardCenter()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CoinGold),
                    modifier = Modifier.testTag("go_to_reward_center_button")
                ) {
                    Text("Open Reward Center")
                }
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.testTag("cancel_coin_spend_button")
            ) {
                Text("Cancel")
            }
        }
    )
}

@Composable
fun SakuraGradientBadge(
    text: String,
    modifier: Modifier = Modifier,
    colors: List<Color> = listOf(ToriiRed, SakuraPink)
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(Brush.horizontalGradient(colors))
            .padding(horizontal = 10.dp, vertical = 4.dp)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            color = Color.White
        )
    }
}

@Composable
fun CompletedChip() {
    Surface(
        color = MatchaGreen.copy(alpha = 0.16f),
        shape = RoundedCornerShape(10.dp)
    ) {
        Text(
            text = "Completed ✓",
            style = MaterialTheme.typography.labelSmall,
            color = MatchaGreen,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        )
    }
}
