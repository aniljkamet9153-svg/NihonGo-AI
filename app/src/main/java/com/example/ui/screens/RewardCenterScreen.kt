package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.PlayCircleFilled
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.ads.RewardedAdStatus
import com.example.data.curriculum.PracticeCurriculum
import com.example.data.firebase.findActivity
import com.example.data.model.CoinTransactionDoc
import com.example.ui.theme.CoinGold
import com.example.ui.theme.MatchaGreen
import com.example.ui.theme.MidnightBlue
import com.example.ui.theme.SakuraPink
import com.example.ui.theme.ToriiRed
import com.example.ui.viewmodel.DataState
import com.example.ui.viewmodel.MainViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun RewardCenterScreen(viewModel: MainViewModel) {
    val context = LocalContext.current
    val profileState by viewModel.profileState.collectAsStateWithLifecycle()
    val txState by viewModel.transactionsState.collectAsStateWithLifecycle()
    val adStatus by viewModel.adStatus.collectAsStateWithLifecycle()
    val prefs by viewModel.preferences.collectAsStateWithLifecycle()
    val isOnline by viewModel.isOnline.collectAsStateWithLifecycle()
    val celebrationTick by viewModel.coinCelebrationTrigger.collectAsStateWithLifecycle()

    val profile = (profileState as? DataState.Success)?.data ?: viewModel.currentProfile()
    val transactions = (txState as? DataState.Success)?.data ?: emptyList()

    var showConsentDialog by remember { mutableStateOf(false) }

    val coinScale by animateFloatAsState(
        targetValue = if (celebrationTick % 2 == 1) 1.07f else 1f,
        animationSpec = spring(dampingRatio = 0.45f),
        label = "coinScale"
    )

    val todayStr = remember { SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date()) }
    val dailyClaimed = profile.lastDailyRewardDate == todayStr
    val childDirected = profile.childDirectedAds || prefs.childDirectedAds
    val consentGiven = profile.adConsentGiven || prefs.adPrivacyConsentAccepted

    if (showConsentDialog) {
        AlertDialog(
            onDismissRequest = { showConsentDialog = false },
            icon = { Icon(Icons.Default.VerifiedUser, contentDescription = "Ad Privacy", tint = ToriiRed) },
            title = { Text("Rewarded Ad Privacy & Safety") },
            text = {
                Text(
                    "Rewarded ads are 100% optional and NEVER appear automatically. " +
                        "When you tap 'Watch Ad & Earn 10 Sakura Coins', Google AdMob loads a single ad. " +
                        "You earn +10 Sakura Coins only after verified completion. " +
                        "Child-Directed mode disables personalized ads for younger learners."
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.acceptAdPrivacyConsent()
                        showConsentDialog = false
                        viewModel.onExplicitWatchRewardedAdClicked(context.findActivity())
                    },
                    modifier = Modifier.testTag("accept_ad_consent_button")
                ) {
                    Text("Understand & Watch Ad")
                }
            },
            dismissButton = {
                TextButton(onClick = { showConsentDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Sakura Festival Hero Banner + Live Balance
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(190.dp)
                    .clip(RoundedCornerShape(24.dp))
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_reward_sakura_1796868050944),
                    contentDescription = "Sakura Reward Center shrine banner",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(MidnightBlue.copy(alpha = 0.25f), MidnightBlue.copy(alpha = 0.85f))
                            )
                        )
                )
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(18.dp)
                ) {
                    Text(
                        text = "Sakura Reward Center (桜リワード)",
                        style = MaterialTheme.typography.labelLarge,
                        color = Color(0xFFFFD56A)
                    )
                    Spacer(Modifier.height(4.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.scale(coinScale)
                    ) {
                        Icon(
                            Icons.Default.MonetizationOn,
                            contentDescription = "Sakura Coins",
                            tint = Color(0xFFFFD56A),
                            modifier = Modifier.size(34.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "${profile.sakuraCoins} Sakura Coins",
                            style = MaterialTheme.typography.headlineMedium,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Text(
                        text = "पाठ अनलॉक करें: Hiragana/Katakana (10) • Grammar/Kanji (15) • Special Practice (5)",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White.copy(alpha = 0.86f)
                    )
                }
            }
        }

        // User-Controlled Rewarded Ad Card (NEVER automatic)
        item {
            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Default.PlayCircleFilled,
                            contentDescription = "Optional Rewarded Ad",
                            tint = ToriiRed,
                            modifier = Modifier.size(28.dp)
                        )
                        Spacer(Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "Optional Rewarded Ad",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "विज्ञापन कभी अपने आप नहीं चलता — केवल आपके टैप करने पर ही चलेगा।",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Button(
                        onClick = {
                            if (!consentGiven) {
                                showConsentDialog = true
                            } else {
                                viewModel.onExplicitWatchRewardedAdClicked(context.findActivity())
                            }
                        },
                        enabled = adStatus !is RewardedAdStatus.Loading && adStatus !is RewardedAdStatus.Showing,
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = ToriiRed),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                            .testTag("watch_ad_earn_coins_button")
                    ) {
                        if (adStatus is RewardedAdStatus.Loading) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                color = Color.White,
                                strokeWidth = 2.dp
                            )
                            Spacer(Modifier.width(10.dp))
                            Text("Checking Ad Availability...")
                        } else {
                            Icon(Icons.Default.MonetizationOn, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "Watch Ad & Earn 10 Sakura Coins",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    // Transparent status feedback for ad completion / failure / unavailability
                    AnimatedVisibility(visible = adStatus !is RewardedAdStatus.Idle) {
                        val (bg, fg, msg) = when (val s = adStatus) {
                            is RewardedAdStatus.Loading -> Triple(
                                MaterialTheme.colorScheme.secondaryContainer,
                                MaterialTheme.colorScheme.onSecondaryContainer,
                                "Loading Google AdMob rewarded advertisement..."
                            )
                            is RewardedAdStatus.Showing -> Triple(
                                MaterialTheme.colorScheme.secondaryContainer,
                                MaterialTheme.colorScheme.onSecondaryContainer,
                                "Advertisement in progress..."
                            )
                            is RewardedAdStatus.RewardEarned -> Triple(
                                MatchaGreen.copy(alpha = 0.16f),
                                MatchaGreen,
                                "Verified! +${s.coins} Sakura Coins added to your account."
                            )
                            is RewardedAdStatus.Unavailable -> Triple(
                                MaterialTheme.colorScheme.errorContainer,
                                MaterialTheme.colorScheme.onErrorContainer,
                                s.message
                            )
                            is RewardedAdStatus.DismissedWithoutReward -> Triple(
                                MaterialTheme.colorScheme.tertiaryContainer,
                                MaterialTheme.colorScheme.onTertiaryContainer,
                                s.message
                            )
                            RewardedAdStatus.Idle -> Triple(Color.Transparent, Color.Transparent, "")
                        }
                        Surface(
                            color = bg,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Default.Info, contentDescription = null, tint = fg, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(8.dp))
                                Text(msg, style = MaterialTheme.typography.bodySmall, color = fg)
                            }
                        }
                    }

                    if (!isOnline) {
                        Text(
                            text = "You are offline — Rewarded Ads require internet. No coins are deducted.",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.error
                        )
                    }

                    // Child-directed ad safety toggle
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                "Child-Directed Safe Ads (Non-Personalized)",
                                style = MaterialTheme.typography.labelLarge
                            )
                            Text(
                                "Disables personalized ads & restricts content to G-rated family-safe ads.",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = childDirected,
                            onCheckedChange = { viewModel.setChildDirectedAds(it) },
                            modifier = Modifier.testTag("child_directed_ads_switch")
                        )
                    }
                }
            }
        }

        // Daily Free Sakura Reward Card
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Icon(
                            imageVector = if (dailyClaimed) Icons.Default.CheckCircle else Icons.Default.CardGiftcard,
                            contentDescription = "Daily Reward",
                            tint = if (dailyClaimed) MatchaGreen else CoinGold,
                            modifier = Modifier.size(30.dp)
                        )
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text("Daily Login Sakura Bonus", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text(
                                text = if (dailyClaimed) "आज का इनाम मिल चुका है! कल फिर आएँ।" else "हर दिन लॉगिन पर +10 सकुरा कॉइन्स मुफ़्त!",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    OutlinedButton(
                        onClick = { viewModel.claimDailySakuraReward() },
                        enabled = !dailyClaimed,
                        modifier = Modifier.testTag("claim_daily_reward_button")
                    ) {
                        Text(if (dailyClaimed) "Claimed" else "+10 Coins")
                    }
                }
            }
        }

        // Other Reward Opportunities
        item {
            Text(
                text = "Other Ways to Earn Coins",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(6.dp))
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    PracticeCurriculum.missions.take(3).forEach { m ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(m.title, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                                Text(m.hindiDescription, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Text(
                                text = "+${m.coinReward} 🌸",
                                style = MaterialTheme.typography.labelLarge,
                                color = CoinGold,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }

        // Transaction History Ledger
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.History, contentDescription = null, tint = SakuraPink)
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "Sakura Coin Transaction History",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        if (transactions.isEmpty()) {
            item {
                Text(
                    text = "No coin transactions recorded yet.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            items(transactions, key = { it.id }) { tx ->
                TransactionRowCard(tx)
            }
        }
    }
}

@Composable
private fun TransactionRowCard(tx: CoinTransactionDoc) {
    val isEarn = tx.txType == "EARN"
    val formattedDate = remember(tx.createdAt) {
        val date = tx.createdAt?.toDate() ?: Date()
        SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault()).format(date)
    }
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(tx.reason, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                Text(
                    text = "$formattedDate  •  Balance: ${tx.balanceAfter} 🌸",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(Modifier.width(8.dp))
            Text(
                text = if (isEarn) "+${tx.amount} 🌸" else "-${tx.amount} 🌸",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = if (isEarn) MatchaGreen else ToriiRed
            )
        }
    }
}
