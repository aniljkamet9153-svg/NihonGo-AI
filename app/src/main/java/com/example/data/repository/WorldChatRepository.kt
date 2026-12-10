package com.example.data.repository

import android.content.Context
import com.example.R
import com.example.data.firebase.OperationType
import com.example.data.firebase.handleFirestoreError
import com.example.data.model.BlockedUserDoc
import com.example.data.model.CommunityDoc
import com.example.data.model.CommunityMemberDoc
import com.example.data.model.CommunityMessageDoc
import com.example.data.model.CommunityRole
import com.example.data.model.CommunityVisibility
import com.example.data.model.ContentModerationFilter
import com.example.data.model.JoinRequestDoc
import com.example.data.model.UserMembershipDoc
import com.example.data.model.UserProfile
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.util.UUID

class WorldChatRepository(
    private val db: FirebaseFirestore
) {
    constructor(context: Context) : this(
        db = FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private val auth = Firebase.auth

    private fun requireUserId(): String =
        auth.currentUser?.uid
            ?: throw IllegalStateException("Please sign in with Google to access World Chat.")

    private fun sanitizeId(raw: String): String =
        raw.replace(Regex("[^a-zA-Z0-9_\\-]"), "_").take(120).ifBlank { "id_${System.currentTimeMillis()}" }

    // --- REAL-TIME OBSERVERS ---
    fun observeMyMemberships(userId: String): Flow<List<UserMembershipDoc>> = flow {
        if (userId.isBlank() || auth.currentUser?.uid != userId) {
            emit(emptyList())
            return@flow
        }
        val path = "users/$userId/memberships"
        emitAll(
            db.collection("users").document(userId).collection("memberships")
                .snapshots()
                .map { snap ->
                    snap.toObjects(UserMembershipDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.updatedAt?.toDate()?.time ?: 0L }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    if (auth.currentUser?.uid == userId) {
                        handleFirestoreError(firestoreError ?: error, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeDiscoverCommunities(isMinor: Boolean): Flow<List<CommunityDoc>> = flow {
        val uid = auth.currentUser?.uid
        if (uid.isNullOrBlank()) {
            emit(emptyList())
            return@flow
        }
        val path = "communities"
        var query: Query = db.collection("communities")
            .whereEqualTo("visibility", "PUBLIC")
        // Minors MUST include minorSafe == true filter to align with server-side Firestore rules
        if (isMinor) {
            query = query.whereEqualTo("minorSafe", true)
        }
        emitAll(
            query.limit(50)
                .snapshots()
                .map { snap ->
                    snap.toObjects(CommunityDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .filter { it.status == "ACTIVE" }
                        .sortedByDescending { it.lastMessageAtMs.coerceAtLeast(it.memberCount.toLong()) }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    if (auth.currentUser?.uid == uid) {
                        handleFirestoreError(firestoreError ?: error, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeCommunity(communityId: String): Flow<CommunityDoc?> = flow {
        val uid = auth.currentUser?.uid
        if (uid.isNullOrBlank() || communityId.isBlank()) {
            emit(null)
            return@flow
        }
        val path = "communities/$communityId"
        emitAll(
            db.collection("communities").document(communityId)
                .snapshots()
                .map { snap ->
                    if (snap.exists()) {
                        snap.toObject(CommunityDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    } else null
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    if (auth.currentUser?.uid == uid) {
                        handleFirestoreError(firestoreError ?: error, OperationType.GET, path)
                    }
                    throw error
                }
        )
    }

    fun observeCommunityMembers(communityId: String): Flow<List<CommunityMemberDoc>> = flow {
        val uid = auth.currentUser?.uid
        if (uid.isNullOrBlank() || communityId.isBlank()) {
            emit(emptyList())
            return@flow
        }
        val path = "communities/$communityId/members"
        emitAll(
            db.collection("communities").document(communityId).collection("members")
                .limit(100)
                .snapshots()
                .map { snap ->
                    snap.toObjects(CommunityMemberDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedWith(
                            compareBy<CommunityMemberDoc> {
                                when (it.role) {
                                    "OWNER" -> 0
                                    "MODERATOR" -> 1
                                    else -> 2
                                }
                            }.thenBy { it.displayName.lowercase() }
                        )
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    if (auth.currentUser?.uid == uid) {
                        handleFirestoreError(firestoreError ?: error, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeCommunityMessages(communityId: String, pageLimit: Long): Flow<List<CommunityMessageDoc>> = flow {
        val uid = auth.currentUser?.uid
        if (uid.isNullOrBlank() || communityId.isBlank()) {
            emit(emptyList())
            return@flow
        }
        val path = "communities/$communityId/messages"
        emitAll(
            db.collection("communities").document(communityId).collection("messages")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .limit(pageLimit.coerceIn(20L, 200L))
                .snapshots()
                .map { snap ->
                    snap.toObjects(CommunityMessageDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .reversed()
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    if (auth.currentUser?.uid == uid) {
                        handleFirestoreError(firestoreError ?: error, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeJoinRequests(communityId: String): Flow<List<JoinRequestDoc>> = flow {
        val uid = auth.currentUser?.uid
        if (uid.isNullOrBlank() || communityId.isBlank()) {
            emit(emptyList())
            return@flow
        }
        val path = "communities/$communityId/joinRequests"
        emitAll(
            db.collection("communities").document(communityId).collection("joinRequests")
                .snapshots()
                .map { snap ->
                    snap.toObjects(JoinRequestDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .filter { it.status == "PENDING" }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    // Non-staff members aren't allowed to list joinRequests; emit empty cleanly
                    emit(emptyList())
                }
        )
    }

    fun observeBlockedUsers(userId: String): Flow<List<BlockedUserDoc>> = flow {
        if (userId.isBlank() || auth.currentUser?.uid != userId) {
            emit(emptyList())
            return@flow
        }
        val path = "blockedUsers/$userId/users"
        emitAll(
            db.collection("blockedUsers").document(userId).collection("users")
                .snapshots()
                .map { snap ->
                    snap.toObjects(BlockedUserDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    if (auth.currentUser?.uid == userId) {
                        handleFirestoreError(firestoreError ?: error, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    // --- COMMUNITY CREATION ---
    suspend fun createCommunity(
        profile: UserProfile,
        name: String,
        description: String,
        language: String,
        category: String,
        jlptLevel: String,
        visibility: CommunityVisibility,
        rulesText: String,
        minorSafe: Boolean
    ): Result<CommunityDoc> {
        val uid = try {
            requireUserId()
        } catch (e: Exception) {
            return Result.failure(e)
        }
        if (profile.minorAccount) {
            return Result.failure(IllegalStateException("Community creation is restricted to adult learner accounts (18+)."))
        }
        if (profile.accountStatus != "ACTIVE") {
            return Result.failure(IllegalStateException("Your account is currently suspended from World Chat."))
        }

        val nameCheck = ContentModerationFilter.validateCommunityName(name)
        if (!nameCheck.allowed) {
            return Result.failure(IllegalArgumentException(nameCheck.reason))
        }
        val cleanName = name.trim()
        val normalized = cleanName.lowercase().replace(Regex("\\s+"), " ")
        val cleanDesc = description.trim()
        val cleanRules = rulesText.trim()
        if (cleanDesc.length < 10 || cleanDesc.length > 400) {
            return Result.failure(IllegalArgumentException("Description must be 10–400 characters."))
        }
        if (cleanRules.length < 10 || cleanRules.length > 600) {
            return Result.failure(IllegalArgumentException("Community rules must be 10–600 characters."))
        }
        if (ContentModerationFilter.containsBlockedLanguage(cleanDesc) ||
            ContentModerationFilter.containsBlockedLanguage(cleanRules)
        ) {
            return Result.failure(IllegalArgumentException("Description or rules contain inappropriate terms."))
        }

        return try {
            // Prevent duplicate public community names
            val dupCheck = db.collection("communities")
                .whereEqualTo("visibility", "PUBLIC")
                .whereEqualTo("nameNormalized", normalized)
                .limit(1)
                .get()
                .await()
            if (!dupCheck.isEmpty) {
                return Result.failure(IllegalStateException("A public community with this name already exists. Choose a unique name."))
            }

            val communityId = "comm_${UUID.randomUUID().toString().replace("-", "").take(12)}"
            val inviteCode = if (visibility == CommunityVisibility.PRIVATE) {
                ContentModerationFilter.generateInviteCode()
            } else null

            val now = FieldValue.serverTimestamp()
            val effectiveMinorSafe = if (visibility == CommunityVisibility.PRIVATE) false else minorSafe

            val communityPayload = mutableMapOf<String, Any>(
                "communityId" to communityId,
                "name" to cleanName,
                "nameNormalized" to normalized,
                "description" to cleanDesc,
                "language" to language,
                "category" to category,
                "jlptLevel" to jlptLevel,
                "visibility" to visibility.name,
                "rulesText" to cleanRules,
                "ownerId" to uid,
                "ownerName" to profile.displayName.take(60),
                "memberCount" to 1,
                "lastMessageAtMs" to System.currentTimeMillis(),
                "minorSafe" to effectiveMinorSafe,
                "status" to "ACTIVE",
                "createdAt" to now,
                "updatedAt" to now
            )
            if (inviteCode != null) {
                communityPayload["inviteCode"] = inviteCode
            }

            val ownerMemberPayload = mutableMapOf<String, Any>(
                "userId" to uid,
                "communityId" to communityId,
                "displayName" to profile.displayName.take(60),
                "role" to CommunityRole.OWNER.name,
                "mutedUntilMs" to 0L,
                "warningCount" to 0,
                "joinedAt" to now,
                "updatedAt" to now
            )
            profile.photoUrl?.takeIf { it.isNotBlank() }?.let { ownerMemberPayload["photoUrl"] = it.take(500) }

            val membershipPayload = mapOf(
                "userId" to uid,
                "communityId" to communityId,
                "communityName" to cleanName,
                "visibility" to visibility.name,
                "role" to CommunityRole.OWNER.name,
                "lastReadAtMs" to System.currentTimeMillis(),
                "joinedAt" to now,
                "updatedAt" to now
            )

            val commRef = db.collection("communities").document(communityId)
            val memberRef = commRef.collection("members").document(uid)
            val userMemRef = db.collection("users").document(uid).collection("memberships").document(communityId)

            db.runBatch { batch ->
                batch.set(commRef, communityPayload)
                batch.set(memberRef, ownerMemberPayload)
                batch.set(userMemRef, membershipPayload)
                if (inviteCode != null) {
                    val inviteRef = db.collection("communityInvites").document(inviteCode)
                    batch.set(
                        inviteRef,
                        mapOf(
                            "inviteCode" to inviteCode,
                            "communityId" to communityId,
                            "communityName" to cleanName,
                            "ownerId" to uid,
                            "active" to true,
                            "createdAt" to now
                        )
                    )
                }
            }.await()

            Result.success(
                CommunityDoc(
                    id = communityId,
                    communityId = communityId,
                    name = cleanName,
                    nameNormalized = normalized,
                    description = cleanDesc,
                    language = language,
                    category = category,
                    jlptLevel = jlptLevel,
                    visibility = visibility.name,
                    rulesText = cleanRules,
                    ownerId = uid,
                    ownerName = profile.displayName,
                    inviteCode = inviteCode,
                    memberCount = 1,
                    minorSafe = effectiveMinorSafe,
                    status = "ACTIVE"
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, "communities")
            Result.failure(e)
        }
    }

    // --- JOINING & LEAVING COMMUNITIES ---
    suspend fun joinPublicCommunity(community: CommunityDoc, profile: UserProfile): Result<Unit> {
        val uid = try {
            requireUserId()
        } catch (e: Exception) {
            return Result.failure(e)
        }
        if (profile.minorAccount && !community.minorSafe) {
            return Result.failure(IllegalStateException("This community is not enabled for Youth Safe Mode."))
        }
        val commRef = db.collection("communities").document(community.communityId)
        val memberRef = commRef.collection("members").document(uid)
        val userMemRef = db.collection("users").document(uid).collection("memberships").document(community.communityId)

        return try {
            val existingMember = memberRef.get().await()
            if (existingMember.exists()) {
                return Result.success(Unit)
            }
            val now = FieldValue.serverTimestamp()
            val memberPayload = mutableMapOf<String, Any>(
                "userId" to uid,
                "communityId" to community.communityId,
                "displayName" to profile.displayName.take(60),
                "role" to CommunityRole.MEMBER.name,
                "mutedUntilMs" to 0L,
                "warningCount" to 0,
                "joinedAt" to now,
                "updatedAt" to now
            )
            profile.photoUrl?.takeIf { it.isNotBlank() }?.let { memberPayload["photoUrl"] = it.take(500) }

            val userMemPayload = mapOf(
                "userId" to uid,
                "communityId" to community.communityId,
                "communityName" to community.name.take(80),
                "visibility" to community.visibility,
                "role" to CommunityRole.MEMBER.name,
                "lastReadAtMs" to System.currentTimeMillis(),
                "joinedAt" to now,
                "updatedAt" to now
            )

            db.runBatch { batch ->
                batch.set(memberRef, memberPayload)
                batch.update(
                    commRef,
                    mapOf(
                        "memberCount" to FieldValue.increment(1),
                        "updatedAt" to now
                    )
                )
                batch.set(userMemRef, userMemPayload)
            }.await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, memberRef.path)
            Result.failure(e)
        }
    }

    suspend fun joinPrivateCommunityByInviteCode(rawCode: String, profile: UserProfile): Result<String> {
        val uid = try {
            requireUserId()
        } catch (e: Exception) {
            return Result.failure(e)
        }
        if (profile.minorAccount) {
            return Result.failure(IllegalStateException("Private invite-only communities are restricted on youth accounts."))
        }
        val cleanCode = rawCode.trim().uppercase().replace(Regex("[^A-Z0-9]"), "")
        if (cleanCode.length < 6 || cleanCode.length > 16) {
            return Result.failure(IllegalArgumentException("Please enter a valid 8-character invite code."))
        }

        return try {
            val inviteSnap = db.collection("communityInvites").document(cleanCode).get().await()
            if (!inviteSnap.exists() || inviteSnap.getBoolean("active") != true) {
                return Result.failure(IllegalArgumentException("Invite code not found or no longer active."))
            }
            val communityId = inviteSnap.getString("communityId")
                ?: return Result.failure(IllegalStateException("Invalid invite target."))
            val communityName = inviteSnap.getString("communityName") ?: "Private Community"

            val commRef = db.collection("communities").document(communityId)
            val memberRef = commRef.collection("members").document(uid)
            val userMemRef = db.collection("users").document(uid).collection("memberships").document(communityId)

            val existing = memberRef.get().await()
            if (existing.exists()) {
                return Result.success(communityId)
            }

            val now = FieldValue.serverTimestamp()
            val memberPayload = mutableMapOf<String, Any>(
                "userId" to uid,
                "communityId" to communityId,
                "displayName" to profile.displayName.take(60),
                "role" to CommunityRole.MEMBER.name,
                "mutedUntilMs" to 0L,
                "warningCount" to 0,
                "joinedViaCode" to cleanCode,
                "joinedAt" to now,
                "updatedAt" to now
            )
            profile.photoUrl?.takeIf { it.isNotBlank() }?.let { memberPayload["photoUrl"] = it.take(500) }

            val userMemPayload = mapOf(
                "userId" to uid,
                "communityId" to communityId,
                "communityName" to communityName.take(80),
                "visibility" to CommunityVisibility.PRIVATE.name,
                "role" to CommunityRole.MEMBER.name,
                "lastReadAtMs" to System.currentTimeMillis(),
                "joinedAt" to now,
                "updatedAt" to now
            )

            db.runBatch { batch ->
                batch.set(memberRef, memberPayload)
                batch.update(
                    commRef,
                    mapOf(
                        "memberCount" to FieldValue.increment(1),
                        "updatedAt" to now
                    )
                )
                batch.set(userMemRef, userMemPayload)
            }.await()

            Result.success(communityId)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "communityInvites/$cleanCode")
            Result.failure(e)
        }
    }

    suspend fun requestJoinPrivateCommunity(
        communityId: String,
        profile: UserProfile,
        note: String
    ): Result<Unit> {
        val uid = try {
            requireUserId()
        } catch (e: Exception) {
            return Result.failure(e)
        }
        if (profile.minorAccount) {
            return Result.failure(IllegalStateException("Private community requests are restricted on youth accounts."))
        }
        val cleanCommId = sanitizeId(communityId)
        val reqRef = db.collection("communities").document(cleanCommId).collection("joinRequests").document(uid)
        return try {
            val now = FieldValue.serverTimestamp()
            val payload = mutableMapOf<String, Any>(
                "userId" to uid,
                "communityId" to cleanCommId,
                "displayName" to profile.displayName.take(60),
                "jlptLevel" to profile.jlptLevel,
                "status" to "PENDING",
                "createdAt" to now,
                "updatedAt" to now
            )
            note.trim().take(200).takeIf { it.isNotEmpty() }?.let { payload["note"] = it }
            reqRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, reqRef.path)
            Result.failure(e)
        }
    }

    suspend fun approveJoinRequest(community: CommunityDoc, request: JoinRequestDoc): Result<Unit> {
        try {
            requireUserId()
        } catch (e: Exception) {
            return Result.failure(e)
        }
        val commRef = db.collection("communities").document(community.communityId)
        val memberRef = commRef.collection("members").document(request.userId)
        val reqRef = commRef.collection("joinRequests").document(request.userId)
        return try {
            val now = FieldValue.serverTimestamp()
            db.runBatch { batch ->
                batch.set(
                    memberRef,
                    mapOf(
                        "userId" to request.userId,
                        "communityId" to community.communityId,
                        "displayName" to request.displayName.take(60),
                        "role" to CommunityRole.MEMBER.name,
                        "mutedUntilMs" to 0L,
                        "warningCount" to 0,
                        "joinedAt" to now,
                        "updatedAt" to now
                    )
                )
                batch.update(
                    reqRef,
                    mapOf("status" to "APPROVED", "updatedAt" to now)
                )
                batch.update(
                    commRef,
                    mapOf("memberCount" to FieldValue.increment(1), "updatedAt" to now)
                )
            }.await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, reqRef.path)
            Result.failure(e)
        }
    }

    suspend fun rejectJoinRequest(communityId: String, requestUid: String): Result<Unit> {
        try {
            requireUserId()
        } catch (e: Exception) {
            return Result.failure(e)
        }
        val reqRef = db.collection("communities").document(communityId)
            .collection("joinRequests").document(requestUid)
        return try {
            reqRef.update(mapOf("status" to "REJECTED", "updatedAt" to FieldValue.serverTimestamp())).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, reqRef.path)
            Result.failure(e)
        }
    }

    suspend fun leaveCommunity(communityId: String): Result<Unit> {
        val uid = try {
            requireUserId()
        } catch (e: Exception) {
            return Result.failure(e)
        }
        val commRef = db.collection("communities").document(communityId)
        val memberRef = commRef.collection("members").document(uid)
        val userMemRef = db.collection("users").document(uid).collection("memberships").document(communityId)
        return try {
            val now = FieldValue.serverTimestamp()
            db.runBatch { batch ->
                batch.delete(memberRef)
                batch.update(
                    commRef,
                    mapOf("memberCount" to FieldValue.increment(-1), "updatedAt" to now)
                )
                batch.delete(userMemRef)
            }.await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, memberRef.path)
            Result.failure(e)
        }
    }

    // --- TEXT-ONLY REAL-TIME MESSAGING ---
    suspend fun sendTextMessage(
        community: CommunityDoc,
        myMember: CommunityMemberDoc,
        profile: UserProfile,
        text: String,
        recentUserMessages: List<String>
    ): Result<Unit> {
        val uid = try {
            requireUserId()
        } catch (e: Exception) {
            return Result.failure(e)
        }
        if (community.status != "ACTIVE") {
            return Result.failure(IllegalStateException("This community is closed for new messages."))
        }
        if (profile.accountStatus != "ACTIVE") {
            return Result.failure(IllegalStateException("Account suspended from World Chat."))
        }
        val nowMs = System.currentTimeMillis()
        if (myMember.mutedUntilMs > nowMs) {
            val minsLeft = ((myMember.mutedUntilMs - nowMs) / 60_000L).coerceAtLeast(1L)
            return Result.failure(IllegalStateException("You are temporarily muted for ~$minsLeft more minute(s)."))
        }

        val check = ContentModerationFilter.validateTextMessage(
            text = text,
            recentMessages = recentUserMessages,
            isMinor = profile.minorAccount
        )
        if (!check.allowed) {
            return Result.failure(IllegalArgumentException(check.reason))
        }
        val cleanText = text.trim()

        val commRef = db.collection("communities").document(community.communityId)
        val msgRef = commRef.collection("messages").document()
        val memberRef = commRef.collection("members").document(uid)
        val userMemRef = db.collection("users").document(uid).collection("memberships").document(community.communityId)

        return try {
            val now = FieldValue.serverTimestamp()
            val msgPayload = mutableMapOf<String, Any>(
                "messageId" to msgRef.id,
                "communityId" to community.communityId,
                "senderId" to uid,
                "senderName" to profile.displayName.take(60),
                "senderRole" to myMember.role,
                "text" to cleanText,
                "deleted" to false,
                "createdAt" to now
            )
            profile.photoUrl?.takeIf { it.isNotBlank() }?.let { msgPayload["senderPhotoUrl"] = it.take(500) }

            db.runBatch { batch ->
                batch.set(msgRef, msgPayload)
                batch.update(
                    memberRef,
                    mapOf(
                        "displayName" to profile.displayName.take(60),
                        "lastMessageAt" to now,
                        "updatedAt" to now
                    )
                )
                batch.update(
                    commRef,
                    mapOf(
                        "lastMessageText" to cleanText.take(150),
                        "lastMessageSender" to profile.displayName.take(60),
                        "lastMessageAtMs" to nowMs,
                        "updatedAt" to now
                    )
                )
                batch.update(
                    userMemRef,
                    mapOf(
                        "lastReadAtMs" to nowMs,
                        "updatedAt" to now
                    )
                )
            }.await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, msgRef.path)
            Result.failure(e)
        }
    }

    suspend fun markCommunityRead(communityId: String) {
        val uid = auth.currentUser?.uid ?: return
        try {
            db.collection("users").document(uid)
                .collection("memberships").document(communityId)
                .update(
                    mapOf(
                        "lastReadAtMs" to System.currentTimeMillis(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
        } catch (_: Exception) {
            // Best-effort read marker
        }
    }

    // --- MODERATION & ROLE MANAGEMENT ---
    suspend fun deleteMessage(communityId: String, messageId: String): Result<Unit> {
        val uid = try {
            requireUserId()
        } catch (e: Exception) {
            return Result.failure(e)
        }
        val msgRef = db.collection("communities").document(communityId)
            .collection("messages").document(messageId)
        return try {
            msgRef.update(
                mapOf(
                    "deleted" to true,
                    "deletedBy" to uid,
                    "text" to "[Message removed]"
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, msgRef.path)
            Result.failure(e)
        }
    }

    suspend fun updateMemberRole(communityId: String, targetUid: String, newRole: CommunityRole): Result<Unit> {
        try {
            requireUserId()
        } catch (e: Exception) {
            return Result.failure(e)
        }
        if (newRole == CommunityRole.OWNER) {
            return Result.failure(IllegalArgumentException("Cannot assign OWNER role."))
        }
        val memberRef = db.collection("communities").document(communityId)
            .collection("members").document(targetUid)
        return try {
            memberRef.update(
                mapOf(
                    "role" to newRole.name,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, memberRef.path)
            Result.failure(e)
        }
    }

    suspend fun warnMember(communityId: String, targetUid: String, currentWarnings: Int): Result<Unit> {
        try {
            requireUserId()
        } catch (e: Exception) {
            return Result.failure(e)
        }
        val memberRef = db.collection("communities").document(communityId)
            .collection("members").document(targetUid)
        return try {
            memberRef.update(
                mapOf(
                    "warningCount" to (currentWarnings + 1).coerceAtMost(100),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, memberRef.path)
            Result.failure(e)
        }
    }

    suspend fun muteMember(communityId: String, targetUid: String, durationMinutes: Int): Result<Unit> {
        try {
            requireUserId()
        } catch (e: Exception) {
            return Result.failure(e)
        }
        val muteUntil = if (durationMinutes <= 0) 0L else System.currentTimeMillis() + durationMinutes * 60_000L
        val memberRef = db.collection("communities").document(communityId)
            .collection("members").document(targetUid)
        return try {
            memberRef.update(
                mapOf(
                    "mutedUntilMs" to muteUntil,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, memberRef.path)
            Result.failure(e)
        }
    }

    suspend fun removeMember(communityId: String, targetUid: String): Result<Unit> {
        try {
            requireUserId()
        } catch (e: Exception) {
            return Result.failure(e)
        }
        val commRef = db.collection("communities").document(communityId)
        val memberRef = commRef.collection("members").document(targetUid)
        return try {
            val now = FieldValue.serverTimestamp()
            db.runBatch { batch ->
                batch.delete(memberRef)
                batch.update(
                    commRef,
                    mapOf("memberCount" to FieldValue.increment(-1), "updatedAt" to now)
                )
            }.await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, memberRef.path)
            Result.failure(e)
        }
    }

    suspend fun updateCommunitySettings(
        communityId: String,
        description: String,
        rulesText: String,
        closeCommunity: Boolean = false
    ): Result<Unit> {
        try {
            requireUserId()
        } catch (e: Exception) {
            return Result.failure(e)
        }
        val cleanDesc = description.trim()
        val cleanRules = rulesText.trim()
        if (cleanDesc.length < 10 || cleanDesc.length > 400) {
            return Result.failure(IllegalArgumentException("Description must be 10–400 characters."))
        }
        if (cleanRules.length < 10 || cleanRules.length > 600) {
            return Result.failure(IllegalArgumentException("Rules must be 10–600 characters."))
        }
        val commRef = db.collection("communities").document(communityId)
        return try {
            val updates = mutableMapOf<String, Any>(
                "description" to cleanDesc,
                "rulesText" to cleanRules,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (closeCommunity) updates["status"] = "CLOSED"
            commRef.update(updates).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, commRef.path)
            Result.failure(e)
        }
    }

    suspend fun deleteCommunity(community: CommunityDoc): Result<Unit> {
        val uid = try {
            requireUserId()
        } catch (e: Exception) {
            return Result.failure(e)
        }
        val commRef = db.collection("communities").document(community.communityId)
        val userMemRef = db.collection("users").document(uid).collection("memberships").document(community.communityId)
        return try {
            commRef.update(mapOf("status" to "CLOSED", "updatedAt" to FieldValue.serverTimestamp())).await()
            community.inviteCode?.takeIf { it.isNotBlank() }?.let { code ->
                db.collection("communityInvites").document(code).delete().await()
            }
            userMemRef.delete().await()
            commRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, commRef.path)
            Result.failure(e)
        }
    }

    // --- REPORTING & BLOCKING ---
    suspend fun submitReport(
        targetType: String,
        communityId: String,
        targetId: String,
        targetUserId: String?,
        reason: String,
        details: String
    ): Result<Unit> {
        val uid = try {
            requireUserId()
        } catch (e: Exception) {
            return Result.failure(e)
        }
        val reportRef = db.collection("reports").document()
        return try {
            val payload = mutableMapOf<String, Any>(
                "reportId" to reportRef.id,
                "reporterId" to uid,
                "targetType" to targetType,
                "communityId" to communityId,
                "targetId" to targetId.take(128),
                "reason" to reason.trim().take(100),
                "status" to "OPEN",
                "createdAt" to FieldValue.serverTimestamp()
            )
            targetUserId?.takeIf { it.isNotBlank() }?.let { payload["targetUserId"] = it.take(128) }
            details.trim().take(400).takeIf { it.isNotEmpty() }?.let { payload["details"] = it }
            reportRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, reportRef.path)
            Result.failure(e)
        }
    }

    suspend fun blockUser(blockedUserId: String, blockedDisplayName: String): Result<Unit> {
        val uid = try {
            requireUserId()
        } catch (e: Exception) {
            return Result.failure(e)
        }
        if (blockedUserId == uid) {
            return Result.failure(IllegalArgumentException("You cannot block yourself."))
        }
        val cleanTarget = sanitizeId(blockedUserId)
        val blockRef = db.collection("blockedUsers").document(uid).collection("users").document(cleanTarget)
        return try {
            blockRef.set(
                mapOf(
                    "userId" to uid,
                    "blockedUserId" to cleanTarget,
                    "blockedDisplayName" to blockedDisplayName.take(60).ifBlank { "User" },
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, blockRef.path)
            Result.failure(e)
        }
    }

    suspend fun unblockUser(blockedUserId: String): Result<Unit> {
        val uid = try {
            requireUserId()
        } catch (e: Exception) {
            return Result.failure(e)
        }
        val blockRef = db.collection("blockedUsers").document(uid).collection("users").document(sanitizeId(blockedUserId))
        return try {
            blockRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, blockRef.path)
            Result.failure(e)
        }
    }
}
