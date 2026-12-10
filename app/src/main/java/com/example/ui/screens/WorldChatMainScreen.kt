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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.Forum
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Shield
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
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.model.CommunityDoc
import com.example.data.model.WorldChatConstants
import com.example.ui.theme.MatchaGreen
import com.example.ui.theme.MidnightBlue
import com.example.ui.theme.SakuraPink
import com.example.ui.theme.ToriiRed
import com.example.ui.viewmodel.DataState
import com.example.ui.viewmodel.MainViewModel
import com.example.ui.viewmodel.WorldChatViewModel

@Composable
fun WorldChatMainScreen(
    mainViewModel: MainViewModel,
    worldChatViewModel: WorldChatViewModel,
    onOpenCreateCommunity: () -> Unit,
    onOpenCommunityRoom: (String) -> Unit
) {
    val profileState by mainViewModel.profileState.collectAsStateWithLifecycle()
    val membershipsState by worldChatViewModel.myMembershipsState.collectAsStateWithLifecycle()
    val discoverState by worldChatViewModel.discoverCommunitiesState.collectAsStateWithLifecycle()
    val blockedState by worldChatViewModel.blockedUsersState.collectAsStateWithLifecycle()
    val searchQuery by worldChatViewModel.searchQuery.collectAsStateWithLifecycle()
    val selectedJlpt by worldChatViewModel.selectedJlpt.collectAsStateWithLifecycle()
    val selectedLanguage by worldChatViewModel.selectedLanguage.collectAsStateWithLifecycle()
    val selectedCategory by worldChatViewModel.selectedCategory.collectAsStateWithLifecycle()
    val isBusy by worldChatViewModel.isBusy.collectAsStateWithLifecycle()
    val isOnline by mainViewModel.isOnline.collectAsStateWithLifecycle()

    val profile = (profileState as? DataState.Success)?.data ?: mainViewModel.currentProfile()
    val memberships = (membershipsState as? DataState.Success)?.data ?: emptyList()
    val discoverCommunities = (discoverState as? DataState.Success)?.data ?: emptyList()
    val blockedUsers = (blockedState as? DataState.Success)?.data ?: emptyList()

    LaunchedEffect(profile.minorAccount) {
        worldChatViewModel.syncProfileSafety(profile.minorAccount)
    }

    val discoverById = remember(discoverCommunities) {
        discoverCommunities.associateBy { it.communityId }
    }
    val joinedIds = remember(memberships) {
        memberships.map { it.communityId }.toSet()
    }

    val filteredDiscover = remember(
        discoverCommunities,
        searchQuery,
        selectedJlpt,
        selectedLanguage,
        selectedCategory
    ) {
        val q = searchQuery.trim().lowercase()
        discoverCommunities.filter { c ->
            val matchesQuery = q.isEmpty() ||
                c.name.lowercase().contains(q) ||
                c.description.lowercase().contains(q) ||
                c.category.lowercase().contains(q) ||
                c.jlptLevel.lowercase().contains(q) ||
                c.language.lowercase().contains(q)
            val matchesJlpt = selectedJlpt == "ALL" || c.jlptLevel.equals(selectedJlpt, ignoreCase = true)
            val matchesLang = selectedLanguage == "ALL" || c.language.equals(selectedLanguage, ignoreCase = true)
            val matchesCat = selectedCategory == "ALL" || c.category.equals(selectedCategory, ignoreCase = true)
            matchesQuery && matchesJlpt && matchesLang && matchesCat
        }
    }

    var showInviteDialog by remember { mutableStateOf(false) }
    var showBlockedDialog by remember { mutableStateOf(false) }
    var inviteCodeInput by remember { mutableStateOf("") }
    var privateCommunityIdInput by remember { mutableStateOf("") }
    var requestNoteInput by remember { mutableStateOf("") }
    var joinByRequestMode by remember { mutableStateOf(false) }

    if (showInviteDialog) {
        AlertDialog(
            onDismissRequest = { if (!isBusy) showInviteDialog = false },
            icon = { Icon(Icons.Default.Key, contentDescription = null, tint = ToriiRed) },
            title = { Text(if (joinByRequestMode) "Request Private Access" else "Join via Invite Code") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = !joinByRequestMode,
                            onClick = { joinByRequestMode = false },
                            label = { Text("Invite Code") }
                        )
                        FilterChip(
                            selected = joinByRequestMode,
                            onClick = { joinByRequestMode = true },
                            label = { Text("Request Approval") }
                        )
                    }
                    if (!joinByRequestMode) {
                        Text(
                            "Enter the 8-character invite code shared by a private community owner.",
                            style = MaterialTheme.typography.bodySmall
                        )
                        OutlinedTextField(
                            value = inviteCodeInput,
                            onValueChange = { inviteCodeInput = it.uppercase().take(12) },
                            label = { Text("Invite Code") },
                            placeholder = { Text("e.g., SAKURA88") },
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("invite_code_input")
                        )
                    } else {
                        Text(
                            "Send a join request to a private community's Owner or Moderator.",
                            style = MaterialTheme.typography.bodySmall
                        )
                        OutlinedTextField(
                            value = privateCommunityIdInput,
                            onValueChange = { privateCommunityIdInput = it.take(64) },
                            label = { Text("Community ID") },
                            placeholder = { Text("comm_...") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = requestNoteInput,
                            onValueChange = { requestNoteInput = it.take(180) },
                            label = { Text("Short note (optional)") },
                            placeholder = { Text("Studying for JLPT N5!") },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (!joinByRequestMode) {
                            worldChatViewModel.joinPrivateByInviteCode(inviteCodeInput, profile) { cid ->
                                showInviteDialog = false
                                inviteCodeInput = ""
                                onOpenCommunityRoom(cid)
                            }
                        } else {
                            worldChatViewModel.requestJoinPrivateCommunity(
                                communityId = privateCommunityIdInput.trim(),
                                profile = profile,
                                note = requestNoteInput
                            )
                            showInviteDialog = false
                            privateCommunityIdInput = ""
                            requestNoteInput = ""
                        }
                    },
                    enabled = !isBusy && (
                        (!joinByRequestMode && inviteCodeInput.trim().length >= 6) ||
                            (joinByRequestMode && privateCommunityIdInput.trim().length >= 5)
                        ),
                    colors = ButtonDefaults.buttonColors(containerColor = ToriiRed),
                    modifier = Modifier.testTag("confirm_join_invite_button")
                ) {
                    Text(if (joinByRequestMode) "Send Request" else "Join")
                }
            },
            dismissButton = {
                TextButton(onClick = { showInviteDialog = false }, enabled = !isBusy) {
                    Text("Cancel")
                }
            }
        )
    }

    if (showBlockedDialog) {
        AlertDialog(
            onDismissRequest = { showBlockedDialog = false },
            icon = { Icon(Icons.Default.Block, contentDescription = null, tint = ToriiRed) },
            title = { Text("Blocked Users (${blockedUsers.size})") },
            text = {
                if (blockedUsers.isEmpty()) {
                    Text("You haven't blocked anyone. Messages from blocked users are hidden immediately.")
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        blockedUsers.forEach { b ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(b.blockedDisplayName, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                                TextButton(onClick = { worldChatViewModel.unblockUser(b.blockedUserId, b.blockedDisplayName) }) {
                                    Text("Unblock")
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showBlockedDialog = false }) { Text("Close") }
            }
        )
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // 1. Sakura Anime World Chat Header
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(156.dp)
                    .clip(RoundedCornerShape(22.dp))
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_hero_fuji_1796868049388),
                    contentDescription = "World Chat Sakura Banner",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(MidnightBlue.copy(alpha = 0.25f), MidnightBlue.copy(alpha = 0.88f))
                            )
                        )
                )
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Surface(
                        color = SakuraPink.copy(alpha = 0.25f),
                        shape = RoundedCornerShape(99.dp)
                    ) {
                        Text(
                            text = "TEXT-ONLY COMMUNITY • सुरक्षित अध्ययन मंच",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                    Text(
                        text = "World Chat Communities",
                        style = MaterialTheme.typography.headlineSmall,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "दुनिया भर के जापानी शिक्षार्थियों के साथ टेक्स्ट द्वारा अभ्यास करें।",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.9f)
                    )
                }
            }
        }

        // 2. Youth Safe Mode Banner for Minors
        if (profile.minorAccount) {
            item {
                Surface(
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Shield, contentDescription = null, tint = MatchaGreen)
                        Spacer(Modifier.width(10.dp))
                        Text(
                            text = "Youth Safe Mode Active: You can join moderated, minor-safe public study communities. Private stranger chats & external links are disabled.",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }
        }

        // 3. Action Buttons Row: Create Community, Join via Code, Blocked Users
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                Button(
                    onClick = {
                        if (profile.minorAccount) {
                            worldChatViewModel.showBanner("Community creation is limited to adult accounts (18+).")
                        } else if (!isOnline) {
                            worldChatViewModel.showBanner("Connect to the internet to create a community.")
                        } else {
                            onOpenCreateCommunity()
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ToriiRed),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("world_chat_create_button")
                ) {
                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Create")
                }
                OutlinedButton(
                    onClick = {
                        if (profile.minorAccount) {
                            worldChatViewModel.showBanner("Private invite-only communities are restricted in Youth Safe Mode.")
                        } else if (!isOnline) {
                            worldChatViewModel.showBanner("Connect to the internet to join via invite code.")
                        } else {
                            showInviteDialog = true
                        }
                    },
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("world_chat_invite_code_button")
                ) {
                    Icon(Icons.Default.Key, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Invite Code")
                }
                OutlinedButton(
                    onClick = { showBlockedDialog = true },
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("world_chat_blocked_button")
                ) {
                    Icon(Icons.Default.Block, contentDescription = "Blocked Users", modifier = Modifier.size(18.dp))
                }
            }
        }

        // 4. Search & Filters
        item {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { worldChatViewModel.setSearchQuery(it) },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                placeholder = { Text("Search communities by name, JLPT, topic...") },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("world_chat_search_input")
            )
            Spacer(Modifier.height(8.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(WorldChatConstants.supportedJlptFilters) { level ->
                    FilterChip(
                        selected = selectedJlpt == level,
                        onClick = { worldChatViewModel.setSelectedJlpt(level) },
                        label = { Text(if (level == "ALL") "All JLPT" else "JLPT $level") }
                    )
                }
            }
            Spacer(Modifier.height(4.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(listOf("ALL") + WorldChatConstants.supportedLanguages) { lang ->
                    FilterChip(
                        selected = selectedLanguage == lang,
                        onClick = { worldChatViewModel.setSelectedLanguage(lang) },
                        label = { Text(if (lang == "ALL") "All Languages" else lang) }
                    )
                }
            }
        }

        // 5. My Communities Section
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("My Communities (${memberships.size})", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Icon(Icons.Default.Forum, contentDescription = null, tint = ToriiRed)
            }
        }
        if (membershipsState is DataState.Loading) {
            item { CircularProgressIndicator(modifier = Modifier.size(28.dp)) }
        } else if (memberships.isEmpty()) {
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "You haven't joined any study communities yet. Join a public room below or create your own!",
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }
        } else {
            items(memberships, key = { "my_${it.communityId}" }) { mem ->
                val liveComm = discoverById[mem.communityId]
                val hasUnread = liveComm != null && liveComm.lastMessageAtMs > mem.lastReadAtMs
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onOpenCommunityRoom(mem.communityId) }
                        .testTag("my_community_card_${mem.communityId}")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Icon(
                                    if (mem.visibility == "PRIVATE") Icons.Default.Lock else Icons.Default.Public,
                                    contentDescription = mem.visibility,
                                    tint = ToriiRed,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = liveComm?.name ?: mem.communityName,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Text(
                                text = liveComm?.lastMessageText?.let { "${liveComm.lastMessageSender ?: ""}: $it" }
                                    ?: "Tap to open real-time text chat",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(mem.role, style = MaterialTheme.typography.labelSmall, color = ToriiRed, fontWeight = FontWeight.Bold)
                                if (liveComm != null) {
                                    Text("${liveComm.memberCount} members • JLPT ${liveComm.jlptLevel}", style = MaterialTheme.typography.labelSmall)
                                }
                            }
                        }
                        if (hasUnread) {
                            Box(
                                modifier = Modifier
                                    .size(12.dp)
                                    .clip(CircleShape)
                                    .background(ToriiRed)
                            )
                        }
                    }
                }
            }
        }

        // 6. Discover Public Communities Section
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Discover Public Communities", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Icon(Icons.Default.Groups, contentDescription = null, tint = MatchaGreen)
            }
        }
        when (discoverState) {
            is DataState.Loading -> {
                item { CircularProgressIndicator(modifier = Modifier.size(28.dp)) }
            }
            is DataState.Error -> {
                item {
                    Text(
                        text = (discoverState as DataState.Error).message,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
            is DataState.Success -> {
                if (filteredDiscover.isEmpty()) {
                    item {
                        Card(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "No matching public communities found yet. Try adjusting filters or create the first study group!",
                                style = MaterialTheme.typography.bodyMedium,
                                modifier = Modifier.padding(16.dp)
                            )
                        }
                    }
                } else {
                    items(filteredDiscover, key = { "disc_${it.communityId}" }) { comm ->
                        DiscoverCommunityCard(
                            community = comm,
                            isMember = comm.communityId in joinedIds,
                            isBusy = isBusy,
                            onOpen = { onOpenCommunityRoom(comm.communityId) },
                            onJoin = {
                                worldChatViewModel.joinPublicCommunity(comm, profile) {
                                    onOpenCommunityRoom(comm.communityId)
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DiscoverCommunityCard(
    community: CommunityDoc,
    isMember: Boolean,
    isBusy: Boolean,
    onOpen: () -> Unit,
    onJoin: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { if (isMember) onOpen() }
            .testTag("discover_community_${community.communityId}")
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(community.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text(
                        text = "${community.category} • JLPT ${community.jlptLevel} • ${community.language}",
                        style = MaterialTheme.typography.labelSmall,
                        color = ToriiRed,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                Surface(
                    color = MaterialTheme.colorScheme.background,
                    shape = RoundedCornerShape(99.dp)
                ) {
                    Text(
                        text = "${community.memberCount} 👥",
                        style = MaterialTheme.typography.labelMedium,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }
            Text(
                text = community.description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            if (!community.lastMessageText.isNullOrBlank()) {
                Text(
                    text = "Latest • ${community.lastMessageSender ?: "Learner"}: ${community.lastMessageText}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (community.minorSafe) "✓ Minor-Safe Public" else "18+ Public",
                    style = MaterialTheme.typography.labelSmall,
                    color = MatchaGreen
                )
                if (isMember) {
                    OutlinedButton(onClick = onOpen, modifier = Modifier.height(40.dp)) {
                        Text("Open Chat")
                    }
                } else {
                    Button(
                        onClick = onJoin,
                        enabled = !isBusy,
                        colors = ButtonDefaults.buttonColors(containerColor = ToriiRed),
                        modifier = Modifier.height(40.dp).testTag("join_comm_${community.communityId}")
                    ) {
                        Text("Join")
                    }
                }
            }
        }
    }
}
