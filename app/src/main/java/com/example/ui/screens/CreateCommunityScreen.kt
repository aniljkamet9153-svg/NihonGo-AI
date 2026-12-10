package com.example.ui.screens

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
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.CommunityVisibility
import com.example.data.model.ContentModerationFilter
import com.example.data.model.WorldChatConstants
import com.example.ui.theme.MatchaGreen
import com.example.ui.theme.ToriiRed
import com.example.ui.viewmodel.DataState
import com.example.ui.viewmodel.MainViewModel
import com.example.ui.viewmodel.WorldChatViewModel

@Composable
fun CreateCommunityScreen(
    mainViewModel: MainViewModel,
    worldChatViewModel: WorldChatViewModel,
    onCommunityCreated: (String) -> Unit
) {
    val profileState by mainViewModel.profileState.collectAsStateWithLifecycle()
    val isBusy by worldChatViewModel.isBusy.collectAsStateWithLifecycle()
    val profile = (profileState as? DataState.Success)?.data ?: mainViewModel.currentProfile()

    var name by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var language by remember { mutableStateOf(WorldChatConstants.supportedLanguages.first()) }
    var category by remember { mutableStateOf(WorldChatConstants.supportedCategories.first()) }
    var jlptLevel by remember { mutableStateOf("N5") }
    var visibility by remember { mutableStateOf(CommunityVisibility.PUBLIC) }
    var minorSafe by remember { mutableStateOf(true) }
    var rulesText by remember {
        mutableStateOf(
            "1. Be respectful to all Japanese learners.\n2. Text-only discussions focused on Japanese language & culture.\n3. No spam, abuse, or sharing private contact details."
        )
    }
    var validationError by remember { mutableStateOf<String?>(null) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text("Create Study Community", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            Text(
                "जापानी सीखने के लिए अपना सुरक्षित, टेक्स्ट-आधारित समुदाय बनाएँ। आप इसके Owner होंगे।",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        if (profile.minorAccount) {
            item {
                Surface(
                    color = MaterialTheme.colorScheme.errorContainer,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Community creation is restricted to adult learner accounts (18+). You can still join minor-safe public study communities.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        modifier = Modifier.padding(14.dp)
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
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(
                        value = name,
                        onValueChange = {
                            name = it.take(60)
                            validationError = null
                        },
                        label = { Text("Community Name (3–60 chars)") },
                        placeholder = { Text("e.g., JLPT N5 Hindi Study Club") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("create_comm_name_input")
                    )

                    OutlinedTextField(
                        value = description,
                        onValueChange = {
                            description = it.take(400)
                            validationError = null
                        },
                        label = { Text("Description (10–400 chars)") },
                        placeholder = { Text("Describe study topics, schedule, or goals...") },
                        minLines = 3,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("create_comm_desc_input")
                    )

                    Text("Community Language", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(WorldChatConstants.supportedLanguages) { lang ->
                            FilterChip(
                                selected = language == lang,
                                onClick = { language = lang },
                                label = { Text(lang) }
                            )
                        }
                    }

                    Text("Category", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(WorldChatConstants.supportedCategories) { cat ->
                            FilterChip(
                                selected = category == cat,
                                onClick = { category = cat },
                                label = { Text(cat) }
                            )
                        }
                    }

                    Text("Target JLPT Level", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(WorldChatConstants.supportedJlptFilters) { level ->
                            FilterChip(
                                selected = jlptLevel == level,
                                onClick = { jlptLevel = level },
                                label = { Text(if (level == "ALL") "All Levels" else level) }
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
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Visibility & Safety", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        FilterChip(
                            selected = visibility == CommunityVisibility.PUBLIC,
                            onClick = { visibility = CommunityVisibility.PUBLIC },
                            leadingIcon = { Icon(Icons.Default.Public, contentDescription = null, modifier = Modifier.size(16.dp)) },
                            label = { Text("Public") },
                            modifier = Modifier.testTag("visibility_public_chip")
                        )
                        FilterChip(
                            selected = visibility == CommunityVisibility.PRIVATE,
                            onClick = { visibility = CommunityVisibility.PRIVATE },
                            leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null, modifier = Modifier.size(16.dp)) },
                            label = { Text("Private (Invite Code)") },
                            modifier = Modifier.testTag("visibility_private_chip")
                        )
                    }

                    Text(
                        text = if (visibility == CommunityVisibility.PUBLIC) {
                            "Public communities appear in World Chat Discover and can be joined directly."
                        } else {
                            "Private communities are hidden from Discover and generate an 8-character Invite Code. Only members can read messages."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    if (visibility == CommunityVisibility.PUBLIC) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                modifier = Modifier.weight(1f).padding(end = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Default.Shield, contentDescription = null, tint = MatchaGreen)
                                Spacer(Modifier.width(8.dp))
                                Column {
                                    Text("Minor-Safe Study Room", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                                    Text(
                                        "Allow supervised youth learners (under 18) to discover and join.",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            Switch(checked = minorSafe, onCheckedChange = { minorSafe = it })
                        }
                    }

                    OutlinedTextField(
                        value = rulesText,
                        onValueChange = {
                            rulesText = it.take(600)
                            validationError = null
                        },
                        label = { Text("Community Rules (10–600 chars)") },
                        minLines = 3,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("create_comm_rules_input")
                    )
                }
            }
        }

        if (!validationError.isNullOrBlank()) {
            item {
                Surface(
                    color = MaterialTheme.colorScheme.errorContainer,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = validationError.orEmpty(),
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }
        }

        item {
            Button(
                onClick = {
                    val nameCheck = ContentModerationFilter.validateCommunityName(name)
                    if (!nameCheck.allowed) {
                        validationError = nameCheck.reason
                        return@Button
                    }
                    if (description.trim().length < 10) {
                        validationError = "Description must be at least 10 characters."
                        return@Button
                    }
                    if (rulesText.trim().length < 10) {
                        validationError = "Please enter community rules (at least 10 characters)."
                        return@Button
                    }
                    worldChatViewModel.createCommunity(
                        profile = profile,
                        name = name,
                        description = description,
                        language = language,
                        category = category,
                        jlptLevel = jlptLevel,
                        visibility = visibility,
                        rulesText = rulesText,
                        minorSafe = if (visibility == CommunityVisibility.PRIVATE) false else minorSafe
                    ) { created ->
                        onCommunityCreated(created.communityId)
                    }
                },
                enabled = !isBusy && !profile.minorAccount,
                colors = ButtonDefaults.buttonColors(containerColor = ToriiRed),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("submit_create_community_button")
            ) {
                if (isBusy) {
                    CircularProgressIndicator(modifier = Modifier.size(20.dp), color = Color.White, strokeWidth = 2.dp)
                    Spacer(Modifier.width(10.dp))
                    Text("Creating Community...")
                } else {
                    Text("Create Community", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
