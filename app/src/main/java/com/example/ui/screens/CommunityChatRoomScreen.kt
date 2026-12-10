package com.example.ui.screens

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
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.data.model.CommunityMessageDoc
import com.example.data.model.CommunityRole
import com.example.data.model.WorldChatConstants
import com.example.ui.theme.MatchaGreen
import com.example.ui.theme.SkyIndigo
import com.example.ui.theme.ToriiRed
import com.example.ui.viewmodel.DataState
import com.example.ui.viewmodel.MainViewModel
import com.example.ui.viewmodel.WorldChatViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val quickTextEmojis = listOf("🌸", "🇯🇵", "🙏", "✨", "👍", "🔥", "📚", "😊")

@Composable
fun CommunityChatRoomScreen(
    communityId: String,
    mainViewModel: MainViewModel,
    worldChatViewModel: WorldChatViewModel,
    onExitRoom: () -> Unit
) {
    LaunchedEffect(communityId) {
        worldChatViewModel.openCommunity(communityId)
    }

    val profileState by mainViewModel.profileState.collectAsStateWithLifecycle()
    val communityState by worldChatViewModel.activeCommunityState.collectAsStateWithLifecycle()
    val membersState by worldChatViewModel.activeMembersState.collectAsStateWithLifecycle()
    val messagesState by worldChatViewModel.activeMessagesState.collectAsStateWithLifecycle()
    val joinRequestsState by worldChatViewModel.activeJoinRequestsState.collectAsStateWithLifecycle()
    val blockedState by worldChatViewModel.blockedUsersState.collectAsStateWithLifecycle()
    val pageLimit by worldChatViewModel.messagePageLimit.collectAsStateWithLifecycle()
    val isBusy by worldChatViewModel.isBusy.collectAsStateWithLifecycle()

    val profile = (profileState as? DataState.Success)?.data ?: mainViewModel.currentProfile()
    val community = (communityState as? DataState.Success)?.data
    val members = (membersState as? DataState.Success)?.data ?: emptyList()
    val rawMessages = (messagesState as? DataState.Success)?.data ?: emptyList()
    val joinRequests = (joinRequestsState as? DataState.Success)?.data ?: emptyList()
    val blockedIds = remember(blockedState) {
        ((blockedState as? DataState.Success)?.data ?: emptyList()).map { it.blockedUserId }.toSet()
    }

    val myMember = remember(members, profile.userId) {
        members.firstOrNull { it.userId == profile.userId }
    }
    val myRole = CommunityRole.fromString(myMember?.role)
    val visibleMessages = remember(rawMessages, blockedIds) {
        rawMessages.filter { it.senderId !in blockedIds }
    }

    var messageDraft by remember { mutableStateOf("") }
    var showInfoDialog by remember { mutableStateOf(false) }
    var reportingMessage by remember { mutableStateOf<CommunityMessageDoc?>(null) }
    var reportingCommunity by remember { mutableStateOf(false) }

    val listState = rememberLazyListState()
    LaunchedEffect(visibleMessages.size) {
        if (visibleMessages.isNotEmpty()) {
            listState.animateScrollToItem(visibleMessages.lastIndex)
        }
    }

    if (showInfoDialog && community != null) {
        CommunityInfoAndModerationDialog(
            community = community,
            myRole = myRole,
            currentUid = profile.userId,
            members = members,
            joinRequests = joinRequests,
            onDismiss = { showInfoDialog = false },
            onCopyInviteCode = { code -> worldChatViewModel.showBanner("Copied invite code: $code") },
            onUpdateSettings = { desc, rules, close ->
                worldChatViewModel.updateCommunitySettings(community.communityId, desc, rules, close)
            },
            onUpdateRole = { m, role -> worldChatViewModel.updateMemberRole(community.communityId, m, role) },
            onWarnMember = { m -> worldChatViewModel.warnMember(community.communityId, m) },
            onMuteMember = { m, mins -> worldChatViewModel.muteMember(community.communityId, m, mins) },
            onRemoveMember = { m -> worldChatViewModel.removeMember(community.communityId, m) },
            onApproveRequest = { req -> worldChatViewModel.approveJoinRequest(community, req) },
            onRejectRequest = { req -> worldChatViewModel.rejectJoinRequest(community.communityId, req) },
            onLeaveCommunity = {
                showInfoDialog = false
                worldChatViewModel.leaveCommunity(community.communityId, onLeft = onExitRoom)
            },
            onDeleteCommunity = {
                showInfoDialog = false
                worldChatViewModel.deleteCommunity(community, onDeleted = onExitRoom)
            }
        )
    }

    reportingMessage?.let { msg ->
        ReportContentDialog(
            title = "Report Message from ${msg.senderName}",
            onDismiss = { reportingMessage = null },
            onSubmit = { reason, details ->
                worldChatViewModel.submitReport(
                    targetType = "MESSAGE",
                    communityId = communityId,
                    targetId = msg.messageId.ifBlank { msg.id },
                    targetUserId = msg.senderId,
                    reason = reason,
                    details = details
                )
                reportingMessage = null
            }
        )
    }

    if (reportingCommunity && community != null) {
        ReportContentDialog(
            title = "Report '${community.name}'",
            onDismiss = { reportingCommunity = false },
            onSubmit = { reason, details ->
                worldChatViewModel.submitReport(
                    targetType = "COMMUNITY",
                    communityId = community.communityId,
                    targetId = community.communityId,
                    targetUserId = community.ownerId,
                    reason = reason,
                    details = details
                )
                reportingCommunity = false
            }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .imePadding()
    ) {
        // 1. Room Info Bar
        Surface(
            color = MaterialTheme.colorScheme.surfaceVariant,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = community?.name ?: "Study Community",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = if (community != null) {
                            "${community.memberCount} members • JLPT ${community.jlptLevel} • Text-Only"
                        } else {
                            "Loading community..."
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Row {
                    IconButton(
                        onClick = { reportingCommunity = true },
                        enabled = community != null,
                        modifier = Modifier.testTag("room_report_button")
                    ) {
                        Icon(Icons.Default.Flag, contentDescription = "Report Community")
                    }
                    IconButton(
                        onClick = { showInfoDialog = true },
                        enabled = community != null,
                        modifier = Modifier.testTag("room_info_button")
                    ) {
                        Icon(Icons.Default.Info, contentDescription = "Community Info and Moderation", tint = ToriiRed)
                    }
                }
            }
        }

        // 2. Access & Membership Guard
        when {
            communityState is DataState.Loading -> {
                Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            }
            community == null -> {
                Box(modifier = Modifier.weight(1f).fillMaxWidth().padding(24.dp), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Icon(Icons.Default.Lock, contentDescription = null, tint = ToriiRed, modifier = Modifier.size(40.dp))
                        Text(
                            text = "This community is private or no longer available.",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Private messages are never exposed to non-members. Use a valid invite code from the World Chat screen to join.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        OutlinedButton(onClick = onExitRoom) { Text("Back to World Chat") }
                    }
                }
            }
            myMember == null -> {
                Box(modifier = Modifier.weight(1f).fillMaxWidth().padding(24.dp), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(community.name, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                        Text(community.description, style = MaterialTheme.typography.bodyMedium)
                        Button(
                            onClick = { worldChatViewModel.joinPublicCommunity(community, profile) },
                            enabled = !isBusy && community.visibility == "PUBLIC",
                            colors = ButtonDefaults.buttonColors(containerColor = ToriiRed)
                        ) {
                            Text("Join to Participate in Chat")
                        }
                    }
                }
            }
            else -> {
                // 3. Real-Time Text-Only Message List
                LazyColumn(
                    state = listState,
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    contentPadding = PaddingValues(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (rawMessages.size >= pageLimit) {
                        item {
                            Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                                TextButton(
                                    onClick = { worldChatViewModel.loadEarlierMessages() },
                                    modifier = Modifier.testTag("load_earlier_messages_button")
                                ) {
                                    Text("Load Earlier Messages")
                                }
                            }
                        }
                    }

                    if (visibleMessages.isEmpty()) {
                        item {
                            Surface(
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = "こんにちは! Start the conversation with a friendly Japanese or Hindi greeting. Text messages only — keep discussions respectful!",
                                    style = MaterialTheme.typography.bodyMedium,
                                    modifier = Modifier.padding(16.dp)
                                )
                            }
                        }
                    } else {
                        items(visibleMessages, key = { it.messageId.ifBlank { it.id } }) { msg ->
                            val isOwn = msg.senderId == profile.userId
                            val canDelete = !msg.deleted && (
                                isOwn || myRole == CommunityRole.OWNER || myRole == CommunityRole.MODERATOR
                                )
                            ChatMessageBubble(
                                message = msg,
                                isOwn = isOwn,
                                canDelete = canDelete,
                                onDelete = {
                                    worldChatViewModel.deleteMessage(
                                        community.communityId,
                                        msg.messageId.ifBlank { msg.id }
                                    )
                                },
                                onReport = { reportingMessage = msg },
                                onBlockSender = {
                                    worldChatViewModel.blockUser(msg.senderId, msg.senderName)
                                }
                            )
                        }
                    }
                }

                // 4. Text-Only Message Composer (Strictly NO media/file/voice/video buttons)
                val isMuted = myMember.mutedUntilMs > System.currentTimeMillis()
                val isClosed = community.status != "ACTIVE"

                Surface(
                    tonalElevation = 3.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        if (isClosed) {
                            Text(
                                "This community is closed for new messages.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.error
                            )
                        } else if (isMuted) {
                            Text(
                                "You are temporarily muted by community moderators.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.error
                            )
                        } else {
                            // Basic text emoji quick-insert row
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                items(quickTextEmojis) { emoji ->
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = MaterialTheme.colorScheme.surfaceVariant,
                                        modifier = Modifier
                                            .clickable {
                                                if (messageDraft.length + emoji.length <= WorldChatConstants.MAX_MESSAGE_LENGTH) {
                                                    messageDraft += emoji
                                                }
                                            }
                                    ) {
                                        Text(emoji, modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp))
                                    }
                                }
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedTextField(
                                    value = messageDraft,
                                    onValueChange = { messageDraft = it.take(WorldChatConstants.MAX_MESSAGE_LENGTH) },
                                    placeholder = { Text("Type a text message (Hindi / 日本語)...") },
                                    supportingText = {
                                        Text("${messageDraft.length}/${WorldChatConstants.MAX_MESSAGE_LENGTH} • Text only")
                                    },
                                    maxLines = 4,
                                    shape = RoundedCornerShape(18.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("world_chat_message_input")
                                )
                                IconButton(
                                    onClick = {
                                        worldChatViewModel.sendTextMessage(
                                            community = community,
                                            myMember = myMember,
                                            profile = profile,
                                            text = messageDraft
                                        ) {
                                            messageDraft = ""
                                        }
                                    },
                                    enabled = !isBusy && messageDraft.isNotBlank(),
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clip(CircleShape)
                                        .background(if (messageDraft.isNotBlank()) ToriiRed else MaterialTheme.colorScheme.surfaceVariant)
                                        .testTag("world_chat_send_button")
                                ) {
                                    Icon(
                                        Icons.AutoMirrored.Filled.Send,
                                        contentDescription = "Send text message",
                                        tint = if (messageDraft.isNotBlank()) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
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
private fun ChatMessageBubble(
    message: CommunityMessageDoc,
    isOwn: Boolean,
    canDelete: Boolean,
    onDelete: () -> Unit,
    onReport: () -> Unit,
    onBlockSender: () -> Unit
) {
    var menuExpanded by remember { mutableStateOf(false) }
    val timeLabel = remember(message.createdAt) {
        val date = message.createdAt?.toDate() ?: Date()
        SimpleDateFormat("HH:mm", Locale.getDefault()).format(date)
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (isOwn) Arrangement.End else Arrangement.Start,
        verticalAlignment = Alignment.Top
    ) {
        if (!isOwn) {
            SenderAvatar(name = message.senderName, photoUrl = message.senderPhotoUrl)
            Spacer(Modifier.width(8.dp))
        }

        Surface(
            shape = RoundedCornerShape(16.dp),
            color = if (isOwn) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
            modifier = Modifier.fillMaxWidth(0.82f)
        ) {
            Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = if (isOwn) "You" else message.senderName,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold
                        )
                        if (message.senderRole == "OWNER" || message.senderRole == "MODERATOR") {
                            Surface(
                                color = if (message.senderRole == "OWNER") ToriiRed else SkyIndigo,
                                shape = RoundedCornerShape(6.dp)
                            ) {
                                Text(
                                    text = if (message.senderRole == "OWNER") "OWNER" else "MOD",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                                )
                            }
                        }
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(timeLabel, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Box {
                            IconButton(
                                onClick = { menuExpanded = true },
                                modifier = Modifier.size(28.dp)
                            ) {
                                Icon(Icons.Default.MoreVert, contentDescription = "Message actions", modifier = Modifier.size(16.dp))
                            }
                            DropdownMenu(expanded = menuExpanded, onDismissRequest = { menuExpanded = false }) {
                                if (canDelete) {
                                    DropdownMenuItem(
                                        text = { Text("Delete Message") },
                                        onClick = {
                                            menuExpanded = false
                                            onDelete()
                                        }
                                    )
                                }
                                if (!isOwn && !message.deleted) {
                                    DropdownMenuItem(
                                        text = { Text("Report Message") },
                                        onClick = {
                                            menuExpanded = false
                                            onReport()
                                        }
                                    )
                                    DropdownMenuItem(
                                        text = { Text("Block ${message.senderName}") },
                                        onClick = {
                                            menuExpanded = false
                                            onBlockSender()
                                        }
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(Modifier.height(2.dp))
                Text(
                    text = if (message.deleted) "[Message removed]" else message.text,
                    style = MaterialTheme.typography.bodyMedium,
                    fontStyle = if (message.deleted) FontStyle.Italic else FontStyle.Normal,
                    color = if (message.deleted) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface
                )
            }
        }
    }
}

@Composable
private fun SenderAvatar(name: String, photoUrl: String?) {
    val initial = name.trim().firstOrNull()?.uppercaseChar()?.toString() ?: "J"
    if (!photoUrl.isNullOrBlank()) {
        AsyncImage(
            model = photoUrl,
            contentDescription = "$name avatar",
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(34.dp)
                .clip(CircleShape)
                .background(MatchaGreen.copy(alpha = 0.25f))
        )
    } else {
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(CircleShape)
                .background(ToriiRed.copy(alpha = 0.85f)),
            contentAlignment = Alignment.Center
        ) {
            Text(initial, color = Color.White, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
        }
    }
}
