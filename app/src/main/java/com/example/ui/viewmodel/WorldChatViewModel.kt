package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.AppPreferences
import com.example.data.local.UserPreferencesStore
import com.example.data.model.BlockedUserDoc
import com.example.data.model.CommunityDoc
import com.example.data.model.CommunityMemberDoc
import com.example.data.model.CommunityMessageDoc
import com.example.data.model.CommunityRole
import com.example.data.model.CommunityVisibility
import com.example.data.model.JoinRequestDoc
import com.example.data.model.UserMembershipDoc
import com.example.data.model.UserProfile
import com.example.data.model.WorldChatConstants
import com.example.data.notifications.WorldChatNotificationHelper
import com.example.data.repository.WorldChatRepository
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class WorldChatViewModel(
    val userId: String,
    private val repository: WorldChatRepository,
    private val preferencesStore: UserPreferencesStore,
    private val notificationHelper: WorldChatNotificationHelper
) : ViewModel() {

    private val isMinorFlow = MutableStateFlow(false)
    private val _activeCommunityId = MutableStateFlow<String?>(null)
    val activeCommunityId: StateFlow<String?> = _activeCommunityId.asStateFlow()

    private val _messagePageLimit = MutableStateFlow(30L)
    val messagePageLimit: StateFlow<Long> = _messagePageLimit.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedJlpt = MutableStateFlow("ALL")
    val selectedJlpt: StateFlow<String> = _selectedJlpt.asStateFlow()

    private val _selectedLanguage = MutableStateFlow("ALL")
    val selectedLanguage: StateFlow<String> = _selectedLanguage.asStateFlow()

    private val _selectedCategory = MutableStateFlow("ALL")
    val selectedCategory: StateFlow<String> = _selectedCategory.asStateFlow()

    private val _isBusy = MutableStateFlow(false)
    val isBusy: StateFlow<Boolean> = _isBusy.asStateFlow()

    private val _chatBanner = MutableStateFlow<String?>(null)
    val chatBanner: StateFlow<String?> = _chatBanner.asStateFlow()

    private val _cooldownUntilMs = MutableStateFlow(0L)
    val cooldownUntilMs: StateFlow<Long> = _cooldownUntilMs.asStateFlow()

    private val recentSentTexts = ArrayDeque<String>(6)
    private var lastNotifiedMessageId: String? = null

    val preferences: StateFlow<AppPreferences> = preferencesStore.preferences.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000L),
        initialValue = AppPreferences()
    )

    private fun <T> kotlinx.coroutines.flow.Flow<T>.toSafeStateFlow(
        initial: DataState<T> = DataState.Loading,
        fallbackError: String
    ): StateFlow<DataState<T>> = this
        .map<T, DataState<T>> { DataState.Success(it) }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            emit(DataState.Error((firestoreError ?: error).message ?: fallbackError))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = initial
        )

    val myMembershipsState: StateFlow<DataState<List<UserMembershipDoc>>> =
        repository.observeMyMemberships(userId)
            .toSafeStateFlow(fallbackError = "Failed to load your communities")

    val discoverCommunitiesState: StateFlow<DataState<List<CommunityDoc>>> =
        isMinorFlow
            .flatMapLatest { minor -> repository.observeDiscoverCommunities(minor) }
            .toSafeStateFlow(fallbackError = "Failed to load public communities")

    val blockedUsersState: StateFlow<DataState<List<BlockedUserDoc>>> =
        repository.observeBlockedUsers(userId)
            .toSafeStateFlow(fallbackError = "Failed to load blocked users")

    val activeCommunityState: StateFlow<DataState<CommunityDoc?>> =
        _activeCommunityId
            .flatMapLatest { id ->
                if (id.isNullOrBlank()) flowOf(null) else repository.observeCommunity(id)
            }
            .toSafeStateFlow(initial = DataState.Success(null), fallbackError = "Could not load community details")

    val activeMembersState: StateFlow<DataState<List<CommunityMemberDoc>>> =
        _activeCommunityId
            .flatMapLatest { id ->
                if (id.isNullOrBlank()) flowOf(emptyList()) else repository.observeCommunityMembers(id)
            }
            .toSafeStateFlow(initial = DataState.Success(emptyList()), fallbackError = "Could not load members")

    val activeMessagesState: StateFlow<DataState<List<CommunityMessageDoc>>> =
        combine(_activeCommunityId, _messagePageLimit) { id, limit -> id to limit }
            .flatMapLatest { (id, limit) ->
                if (id.isNullOrBlank()) flowOf(emptyList()) else repository.observeCommunityMessages(id, limit)
            }
            .toSafeStateFlow(initial = DataState.Success(emptyList()), fallbackError = "Could not load messages")

    val activeJoinRequestsState: StateFlow<DataState<List<JoinRequestDoc>>> =
        _activeCommunityId
            .flatMapLatest { id ->
                if (id.isNullOrBlank()) flowOf(emptyList()) else repository.observeJoinRequests(id)
            }
            .toSafeStateFlow(initial = DataState.Success(emptyList()), fallbackError = "Could not load join requests")

    init {
        viewModelScope.launch {
            combine(
                activeCommunityState,
                activeMessagesState,
                blockedUsersState,
                preferences
            ) { commState, msgState, blockedState, prefs ->
                Quad(commState, msgState, blockedState, prefs)
            }.collect { (commState, msgState, blockedState, prefs) ->
                val comm = (commState as? DataState.Success)?.data ?: return@collect
                val msgs = (msgState as? DataState.Success)?.data ?: return@collect
                val blockedIds = ((blockedState as? DataState.Success)?.data ?: emptyList())
                    .map { it.blockedUserId }.toSet()
                val latest = msgs.lastOrNull() ?: return@collect
                val msgKey = latest.messageId.ifBlank { latest.id }
                if (lastNotifiedMessageId == null) {
                    lastNotifiedMessageId = msgKey
                    return@collect
                }
                if (msgKey != lastNotifiedMessageId) {
                    lastNotifiedMessageId = msgKey
                    if (prefs.notifyCommunityMessages &&
                        latest.senderId != userId &&
                        latest.senderId !in blockedIds &&
                        !latest.deleted
                    ) {
                        notificationHelper.showCommunityAlert(
                            title = "${comm.name} • ${latest.senderName}",
                            body = latest.text
                        )
                    }
                }
            }
        }
    }

    private data class Quad<A, B, C, D>(val a: A, val b: B, val c: C, val d: D)

    fun syncProfileSafety(minorAccount: Boolean) {
        if (isMinorFlow.value != minorAccount) {
            isMinorFlow.value = minorAccount
        }
    }

    fun clearBanner() {
        _chatBanner.value = null
    }

    fun showBanner(message: String) {
        _chatBanner.value = message
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query.take(60)
    }

    fun setSelectedJlpt(jlpt: String) {
        _selectedJlpt.value = jlpt
    }

    fun setSelectedLanguage(language: String) {
        _selectedLanguage.value = language
    }

    fun setSelectedCategory(category: String) {
        _selectedCategory.value = category
    }

    fun openCommunity(communityId: String) {
        if (_activeCommunityId.value != communityId) {
            _activeCommunityId.value = communityId
            _messagePageLimit.value = 30L
            lastNotifiedMessageId = null
        }
        viewModelScope.launch {
            repository.markCommunityRead(communityId)
        }
    }

    fun loadEarlierMessages() {
        _messagePageLimit.value = (_messagePageLimit.value + 30L).coerceAtMost(200L)
    }

    fun createCommunity(
        profile: UserProfile,
        name: String,
        description: String,
        language: String,
        category: String,
        jlptLevel: String,
        visibility: CommunityVisibility,
        rulesText: String,
        minorSafe: Boolean,
        onCreated: (CommunityDoc) -> Unit
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.createCommunity(
                profile = profile,
                name = name,
                description = description,
                language = language,
                category = category,
                jlptLevel = jlptLevel,
                visibility = visibility,
                rulesText = rulesText,
                minorSafe = minorSafe
            )
            _isBusy.value = false
            res.onSuccess { created ->
                _chatBanner.value = if (created.inviteCode != null) {
                    "Created '${created.name}'! Invite code: ${created.inviteCode}"
                } else {
                    "Created public community '${created.name}'!"
                }
                openCommunity(created.communityId)
                onCreated(created)
            }.onFailure { err ->
                _chatBanner.value = err.message ?: "Could not create community."
            }
        }
    }

    fun joinPublicCommunity(
        community: CommunityDoc,
        profile: UserProfile,
        onJoined: () -> Unit = {}
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.joinPublicCommunity(community, profile)
            _isBusy.value = false
            res.onSuccess {
                _chatBanner.value = "Joined ${community.name}!"
                openCommunity(community.communityId)
                onJoined()
            }.onFailure { err ->
                _chatBanner.value = err.message ?: "Could not join community."
            }
        }
    }

    fun joinPrivateByInviteCode(
        code: String,
        profile: UserProfile,
        onJoined: (String) -> Unit
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.joinPrivateCommunityByInviteCode(code, profile)
            _isBusy.value = false
            res.onSuccess { communityId ->
                if (preferences.value.notifyCommunityInvites) {
                    notificationHelper.showCommunityAlert(
                        title = "Private Community Joined",
                        body = "You joined a private Japanese study community using an invite code."
                    )
                }
                _chatBanner.value = "Joined private community!"
                openCommunity(communityId)
                onJoined(communityId)
            }.onFailure { err ->
                _chatBanner.value = err.message ?: "Invalid or inactive invite code."
            }
        }
    }

    fun requestJoinPrivateCommunity(
        communityId: String,
        profile: UserProfile,
        note: String
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.requestJoinPrivateCommunity(communityId, profile, note)
            _isBusy.value = false
            res.onSuccess {
                _chatBanner.value = "Join request sent to community staff for approval."
            }.onFailure { err ->
                _chatBanner.value = err.message ?: "Could not submit join request."
            }
        }
    }

    fun approveJoinRequest(community: CommunityDoc, request: JoinRequestDoc) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.approveJoinRequest(community, request)
            _isBusy.value = false
            res.onSuccess {
                if (preferences.value.notifyJoinApprovals) {
                    notificationHelper.showCommunityAlert(
                        title = "${community.name} • Request Approved",
                        body = "${request.displayName} is now a member."
                    )
                }
                _chatBanner.value = "Approved ${request.displayName}."
            }.onFailure { err ->
                _chatBanner.value = err.message ?: "Could not approve join request."
            }
        }
    }

    fun rejectJoinRequest(communityId: String, request: JoinRequestDoc) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.rejectJoinRequest(communityId, request.userId)
            _isBusy.value = false
            res.onSuccess {
                _chatBanner.value = "Declined join request from ${request.displayName}."
            }.onFailure { err ->
                _chatBanner.value = err.message ?: "Could not decline join request."
            }
        }
    }

    fun leaveCommunity(communityId: String, onLeft: () -> Unit) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.leaveCommunity(communityId)
            _isBusy.value = false
            res.onSuccess {
                _activeCommunityId.value = null
                _chatBanner.value = "Left community."
                onLeft()
            }.onFailure { err ->
                _chatBanner.value = err.message ?: "Could not leave community."
            }
        }
    }

    fun sendTextMessage(
        community: CommunityDoc,
        myMember: CommunityMemberDoc,
        profile: UserProfile,
        text: String,
        onSent: () -> Unit
    ) {
        val now = System.currentTimeMillis()
        if (now < _cooldownUntilMs.value) {
            val waitSec = ((_cooldownUntilMs.value - now) / 1000L + 1L).coerceAtLeast(1L)
            _chatBanner.value = "Slow down! Please wait ${waitSec}s between messages."
            return
        }
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.sendTextMessage(
                community = community,
                myMember = myMember,
                profile = profile,
                text = text,
                recentUserMessages = recentSentTexts.toList()
            )
            _isBusy.value = false
            res.onSuccess {
                _cooldownUntilMs.value = System.currentTimeMillis() + WorldChatConstants.CLIENT_RATE_LIMIT_MS
                if (recentSentTexts.size >= 5) recentSentTexts.removeFirst()
                recentSentTexts.addLast(text.trim())
                onSent()
            }.onFailure { err ->
                _chatBanner.value = err.message ?: "Could not send message."
            }
        }
    }

    fun deleteMessage(communityId: String, messageId: String) {
        viewModelScope.launch {
            repository.deleteMessage(communityId, messageId)
                .onSuccess { _chatBanner.value = "Message removed." }
                .onFailure { _chatBanner.value = it.message ?: "Could not remove message." }
        }
    }

    fun updateMemberRole(communityId: String, member: CommunityMemberDoc, newRole: CommunityRole) {
        viewModelScope.launch {
            repository.updateMemberRole(communityId, member.userId, newRole)
                .onSuccess { _chatBanner.value = "${member.displayName} is now ${newRole.label}." }
                .onFailure { _chatBanner.value = it.message ?: "Could not update member role." }
        }
    }

    fun warnMember(communityId: String, member: CommunityMemberDoc) {
        viewModelScope.launch {
            repository.warnMember(communityId, member.userId, member.warningCount)
                .onSuccess { _chatBanner.value = "Warning issued to ${member.displayName}." }
                .onFailure { _chatBanner.value = it.message ?: "Could not warn member." }
        }
    }

    fun muteMember(communityId: String, member: CommunityMemberDoc, durationMinutes: Int) {
        viewModelScope.launch {
            repository.muteMember(communityId, member.userId, durationMinutes)
                .onSuccess {
                    _chatBanner.value = if (durationMinutes > 0) {
                        "Muted ${member.displayName} for $durationMinutes minutes."
                    } else {
                        "Unmuted ${member.displayName}."
                    }
                }
                .onFailure { _chatBanner.value = it.message ?: "Could not update mute status." }
        }
    }

    fun removeMember(communityId: String, member: CommunityMemberDoc) {
        viewModelScope.launch {
            repository.removeMember(communityId, member.userId)
                .onSuccess { _chatBanner.value = "Removed ${member.displayName} from community." }
                .onFailure { _chatBanner.value = it.message ?: "Could not remove member." }
        }
    }

    fun updateCommunitySettings(
        communityId: String,
        description: String,
        rulesText: String,
        closeCommunity: Boolean = false
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.updateCommunitySettings(communityId, description, rulesText, closeCommunity)
            _isBusy.value = false
            res.onSuccess {
                _chatBanner.value = if (closeCommunity) {
                    "Community closed for new messages."
                } else {
                    "Community details & rules updated."
                }
            }.onFailure { _chatBanner.value = it.message ?: "Could not update community settings." }
        }
    }

    fun deleteCommunity(community: CommunityDoc, onDeleted: () -> Unit) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.deleteCommunity(community)
            _isBusy.value = false
            res.onSuccess {
                _activeCommunityId.value = null
                _chatBanner.value = "Community '${community.name}' deleted."
                onDeleted()
            }.onFailure { _chatBanner.value = it.message ?: "Could not delete community." }
        }
    }

    fun submitReport(
        targetType: String,
        communityId: String,
        targetId: String,
        targetUserId: String?,
        reason: String,
        details: String
    ) {
        viewModelScope.launch {
            repository.submitReport(targetType, communityId, targetId, targetUserId, reason, details)
                .onSuccess { _chatBanner.value = "Report submitted. Thank you for keeping World Chat safe." }
                .onFailure { _chatBanner.value = it.message ?: "Could not submit report." }
        }
    }

    fun blockUser(targetUid: String, displayName: String) {
        viewModelScope.launch {
            repository.blockUser(targetUid, displayName)
                .onSuccess { _chatBanner.value = "Blocked $displayName. Their messages are now hidden." }
                .onFailure { _chatBanner.value = it.message ?: "Could not block user." }
        }
    }

    fun unblockUser(targetUid: String, displayName: String) {
        viewModelScope.launch {
            repository.unblockUser(targetUid)
                .onSuccess { _chatBanner.value = "Unblocked $displayName." }
                .onFailure { _chatBanner.value = it.message ?: "Could not unblock user." }
        }
    }
}
