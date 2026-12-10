package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.CommunityDoc
import com.example.data.model.CommunityMemberDoc
import com.example.data.model.CommunityRole
import com.example.data.model.JoinRequestDoc
import com.example.data.model.WorldChatConstants
import com.example.ui.theme.MatchaGreen
import com.example.ui.theme.ToriiRed

@Composable
fun CommunityInfoAndModerationDialog(
    community: CommunityDoc,
    myRole: CommunityRole,
    currentUid: String,
    members: List<CommunityMemberDoc>,
    joinRequests: List<JoinRequestDoc>,
    onDismiss: () -> Unit,
    onCopyInviteCode: (String) -> Unit,
    onUpdateSettings: (description: String, rules: String, closeCommunity: Boolean) -> Unit,
    onUpdateRole: (CommunityMemberDoc, CommunityRole) -> Unit,
    onWarnMember: (CommunityMemberDoc) -> Unit,
    onMuteMember: (CommunityMemberDoc, Int) -> Unit,
    onRemoveMember: (CommunityMemberDoc) -> Unit,
    onApproveRequest: (JoinRequestDoc) -> Unit,
    onRejectRequest: (JoinRequestDoc) -> Unit,
    onLeaveCommunity: () -> Unit,
    onDeleteCommunity: () -> Unit
) {
    val clipboard = LocalClipboardManager.current
    val isOwner = myRole == CommunityRole.OWNER
    val isStaff = isOwner || myRole == CommunityRole.MODERATOR

    var selectedTab by remember { mutableIntStateOf(0) } // 0=Info, 1=Members, 2=Requests, 3=Owner Edit
    var descDraft by remember(community.description) { mutableStateOf(community.description) }
    var rulesDraft by remember(community.rulesText) { mutableStateOf(community.rulesText) }
    var confirmDelete by remember { mutableStateOf(false) }

    if (confirmDelete) {
        AlertDialog(
            onDismissRequest = { confirmDelete = false },
            icon = { Icon(Icons.Default.DeleteForever, contentDescription = null, tint = MaterialTheme.colorScheme.error) },
            title = { Text("Delete '${community.name}'?") },
            text = { Text("This closes and permanently removes the community record and invite code.") },
            confirmButton = {
                Button(
                    onClick = {
                        confirmDelete = false
                        onDeleteCommunity()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                    modifier = Modifier.testTag("confirm_delete_community_button")
                ) { Text("Delete") }
            },
            dismissButton = {
                TextButton(onClick = { confirmDelete = false }) { Text("Cancel") }
            }
        )
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Groups, contentDescription = null, tint = ToriiRed)
                Spacer(Modifier.width(8.dp))
                Text(community.name, maxLines = 1)
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 420.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    FilterChip(selected = selectedTab == 0, onClick = { selectedTab = 0 }, label = { Text("Info") })
                    FilterChip(selected = selectedTab == 1, onClick = { selectedTab = 1 }, label = { Text("Members (${members.size})") })
                    if (isStaff && community.visibility == "PRIVATE") {
                        FilterChip(selected = selectedTab == 2, onClick = { selectedTab = 2 }, label = { Text("Req (${joinRequests.size})") })
                    }
                    if (isOwner) {
                        FilterChip(selected = selectedTab == 3, onClick = { selectedTab = 3 }, label = { Text("Manage") })
                    }
                }

                when (selectedTab) {
                    0 -> {
                        LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            item {
                                Text(
                                    "${community.category} • JLPT ${community.jlptLevel} • ${community.language} • ${community.visibility}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = ToriiRed,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(Modifier.height(4.dp))
                                Text(community.description, style = MaterialTheme.typography.bodyMedium)
                            }
                            if (!community.inviteCode.isNullOrBlank()) {
                                item {
                                    Surface(
                                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f),
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(10.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column {
                                                Text("Private Invite Code", style = MaterialTheme.typography.labelSmall)
                                                Text(community.inviteCode, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                            }
                                            IconButton(
                                                onClick = {
                                                    clipboard.setText(AnnotatedString(community.inviteCode))
                                                    onCopyInviteCode(community.inviteCode)
                                                }
                                            ) {
                                                Icon(Icons.Default.ContentCopy, contentDescription = "Copy invite code")
                                            }
                                        }
                                    }
                                }
                            }
                            item {
                                Surface(
                                    color = MaterialTheme.colorScheme.surfaceVariant,
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(Icons.Default.Shield, contentDescription = null, tint = MatchaGreen, modifier = Modifier.size(16.dp))
                                            Spacer(Modifier.width(6.dp))
                                            Text("Community Rules", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                        }
                                        Text(community.rulesText, style = MaterialTheme.typography.bodySmall)
                                    }
                                }
                            }
                            if (!isOwner) {
                                item {
                                    OutlinedButton(
                                        onClick = onLeaveCommunity,
                                        modifier = Modifier.fillMaxWidth().testTag("leave_community_button")
                                    ) {
                                        Text("Leave Community", color = MaterialTheme.colorScheme.error)
                                    }
                                }
                            }
                        }
                    }

                    1 -> {
                        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(members, key = { it.userId }) { member ->
                                val memberRole = CommunityRole.fromString(member.role)
                                val isMuted = member.mutedUntilMs > System.currentTimeMillis()
                                val canModerateThisMember = when {
                                    member.userId == currentUid -> false
                                    isOwner -> memberRole != CommunityRole.OWNER
                                    myRole == CommunityRole.MODERATOR -> memberRole == CommunityRole.MEMBER
                                    else -> false
                                }
                                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = member.displayName + if (member.userId == currentUid) " (You)" else "",
                                                style = MaterialTheme.typography.bodyMedium,
                                                fontWeight = FontWeight.SemiBold
                                            )
                                            Text(
                                                text = "${memberRole.label}" +
                                                    (if (member.warningCount > 0) " • ${member.warningCount} warn" else "") +
                                                    (if (isMuted) " • MUTED" else ""),
                                                style = MaterialTheme.typography.labelSmall,
                                                color = if (isMuted) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                    if (canModerateThisMember) {
                                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                            if (isOwner) {
                                                TextButton(onClick = {
                                                    val next = if (memberRole == CommunityRole.MODERATOR) CommunityRole.MEMBER else CommunityRole.MODERATOR
                                                    onUpdateRole(member, next)
                                                }) {
                                                    Text(if (memberRole == CommunityRole.MODERATOR) "Demote" else "Make Mod", style = MaterialTheme.typography.labelSmall)
                                                }
                                            }
                                            TextButton(onClick = { onWarnMember(member) }) {
                                                Text("Warn", style = MaterialTheme.typography.labelSmall)
                                            }
                                            TextButton(onClick = { onMuteMember(member, if (isMuted) 0 else 15) }) {
                                                Text(if (isMuted) "Unmute" else "Mute 15m", style = MaterialTheme.typography.labelSmall)
                                            }
                                            TextButton(onClick = { onRemoveMember(member) }) {
                                                Text("Remove", color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.labelSmall)
                                            }
                                        }
                                    }
                                    HorizontalDivider()
                                }
                            }
                        }
                    }

                    2 -> {
                        if (joinRequests.isEmpty()) {
                            Text("No pending join requests right now.", style = MaterialTheme.typography.bodyMedium)
                        } else {
                            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(joinRequests, key = { it.userId }) { req ->
                                    Surface(
                                        color = MaterialTheme.colorScheme.surfaceVariant,
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                            Text("${req.displayName} (JLPT ${req.jlptLevel})", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                                            if (!req.note.isNullOrBlank()) {
                                                Text(req.note, style = MaterialTheme.typography.bodySmall)
                                            }
                                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                                Button(
                                                    onClick = { onApproveRequest(req) },
                                                    colors = ButtonDefaults.buttonColors(containerColor = MatchaGreen)
                                                ) { Text("Approve") }
                                                OutlinedButton(onClick = { onRejectRequest(req) }) {
                                                    Text("Decline")
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    3 -> {
                        LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            item {
                                OutlinedTextField(
                                    value = descDraft,
                                    onValueChange = { descDraft = it.take(400) },
                                    label = { Text("Description") },
                                    minLines = 2,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                            item {
                                OutlinedTextField(
                                    value = rulesDraft,
                                    onValueChange = { rulesDraft = it.take(600) },
                                    label = { Text("Community Rules") },
                                    minLines = 3,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                            item {
                                Button(
                                    onClick = { onUpdateSettings(descDraft, rulesDraft, false) },
                                    colors = ButtonDefaults.buttonColors(containerColor = ToriiRed),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text("Save Changes")
                                }
                            }
                            item {
                                OutlinedButton(
                                    onClick = { onUpdateSettings(descDraft, rulesDraft, true) },
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text("Close Room (Read-Only)")
                                }
                            }
                            item {
                                TextButton(
                                    onClick = { confirmDelete = true },
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text("Delete Community Permanently", color = MaterialTheme.colorScheme.error)
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Done") }
        }
    )
}

@Composable
fun ReportContentDialog(
    title: String,
    onDismiss: () -> Unit,
    onSubmit: (reason: String, details: String) -> Unit
) {
    var selectedReason by remember { mutableStateOf(WorldChatConstants.reportReasons.first()) }
    var details by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        icon = { Icon(Icons.Default.Flag, contentDescription = null, tint = ToriiRed) },
        title = { Text(title) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Select a reason for reporting:", style = MaterialTheme.typography.bodySmall)
                WorldChatConstants.reportReasons.forEach { reason ->
                    FilterChip(
                        selected = selectedReason == reason,
                        onClick = { selectedReason = reason },
                        label = { Text(reason) },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                OutlinedTextField(
                    value = details,
                    onValueChange = { details = it.take(300) },
                    label = { Text("Additional details (optional)") },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onSubmit(selectedReason, details) },
                colors = ButtonDefaults.buttonColors(containerColor = ToriiRed),
                modifier = Modifier.testTag("submit_report_button")
            ) {
                Text("Submit Report")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
