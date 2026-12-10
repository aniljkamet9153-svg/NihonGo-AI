package com.example.data.repository

import android.content.Context
import com.example.R
import com.example.data.curriculum.PracticeCurriculum
import com.example.data.firebase.OperationType
import com.example.data.firebase.handleFirestoreError
import com.example.data.local.AppDatabase
import com.example.data.local.CachedCoinTransactionEntity
import com.example.data.local.CachedLessonProgressEntity
import com.example.data.local.CachedSavedWordEntity
import com.example.data.local.DownloadedPackEntity
import com.example.data.local.PendingSyncActionEntity
import com.example.data.model.ChatMessageDoc
import com.example.data.model.CoinTransactionDoc
import com.example.data.model.JlptLevel
import com.example.data.model.LeaderboardEntryDoc
import com.example.data.model.LessonCategory
import com.example.data.model.LessonProgressDoc
import com.example.data.model.MissionProgressDoc
import com.example.data.model.SavedWordDoc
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
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class LearningRepository(
    private val db: FirebaseFirestore,
    private val localDb: AppDatabase
) {
    constructor(context: Context) : this(
        db = FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        ),
        localDb = AppDatabase.getInstance(context.applicationContext)
    )

    private val auth = Firebase.auth

    private fun requireUserId(): String =
        auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")

    private fun todayDateString(): String =
        SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

    private fun sanitizeDocId(raw: String): String =
        raw.replace(Regex("[^a-zA-Z0-9_\\-]"), "_").take(120).ifBlank { "id_${System.currentTimeMillis()}" }

    // --- OFFLINE PACKS (ROOM) ---
    fun observeDownloadedPacks(): Flow<List<DownloadedPackEntity>> =
        localDb.downloadedPackDao().observeAll()

    suspend fun ensureDefaultOfflinePacksSeeded() {
        val defaults = PracticeCurriculum.offlinePacks.mapIndexed { idx, pack ->
            DownloadedPackEntity(
                packId = pack.id,
                title = pack.title,
                jlptLevel = pack.jlptLevel.name,
                sizeKb = pack.estimatedSizeKb,
                // Starter Kana & N5 packs bundled offline by default for airplane-mode study
                downloaded = idx <= 1,
                downloadedAtMs = if (idx <= 1) System.currentTimeMillis() else 0L
            )
        }
        localDb.downloadedPackDao().insertIgnoreAll(defaults)
    }

    suspend fun setPackDownloaded(packId: String, downloaded: Boolean) {
        val pack = PracticeCurriculum.offlinePacks.firstOrNull { it.id == packId } ?: return
        localDb.downloadedPackDao().upsert(
            DownloadedPackEntity(
                packId = pack.id,
                title = pack.title,
                jlptLevel = pack.jlptLevel.name,
                sizeKb = pack.estimatedSizeKb,
                downloaded = downloaded,
                downloadedAtMs = if (downloaded) System.currentTimeMillis() else 0L
            )
        )
    }

    fun observePendingSyncCount(userId: String): Flow<Int> =
        localDb.pendingSyncDao().observeCountForUser(userId).map { it.size }

    fun observeCachedLessons(userId: String): Flow<List<CachedLessonProgressEntity>> =
        localDb.lessonProgressDao().observeForUser(userId)

    fun observeCachedWords(userId: String): Flow<List<CachedSavedWordEntity>> =
        localDb.savedWordDao().observeForUser(userId)

    fun observeCachedTransactions(userId: String): Flow<List<CachedCoinTransactionEntity>> =
        localDb.coinTransactionDao().observeForUser(userId)

    // --- CLOUD FIRESTORE REAL-TIME OBSERVERS ---
    fun observeUserProfile(userId: String): Flow<UserProfile?> = flow {
        if (userId.isBlank() || auth.currentUser?.uid != userId) {
            emit(null)
            return@flow
        }
        val path = "users/$userId"
        emitAll(
            db.collection("users").document(userId)
                .snapshots()
                .map { snap ->
                    if (snap.exists()) {
                        snap.toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    } else null
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    if (auth.currentUser?.uid == userId) {
                        handleFirestoreError(firestoreError ?: error, OperationType.GET, path)
                    }
                    throw error
                }
        )
    }

    fun observeLessonProgress(userId: String): Flow<List<LessonProgressDoc>> = flow {
        if (userId.isBlank() || auth.currentUser?.uid != userId) {
            emit(emptyList())
            return@flow
        }
        val path = "users/$userId/lessonProgress"
        emitAll(
            db.collection("users").document(userId).collection("lessonProgress")
                .snapshots()
                .map { snap ->
                    val docs = snap.toObjects(LessonProgressDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    localDb.lessonProgressDao().upsertAll(
                        docs.map { d ->
                            CachedLessonProgressEntity(
                                compositeKey = "$userId::${d.lessonId}",
                                userId = userId,
                                lessonId = d.lessonId,
                                category = d.category,
                                jlptLevel = d.jlptLevel,
                                unlocked = d.unlocked,
                                completed = d.completed,
                                bestScore = d.bestScore,
                                xpRewarded = d.xpRewarded,
                                updatedAtMs = d.updatedAt?.toDate()?.time ?: System.currentTimeMillis()
                            )
                        }
                    )
                    docs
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

    fun observeCoinTransactions(userId: String): Flow<List<CoinTransactionDoc>> = flow {
        if (userId.isBlank() || auth.currentUser?.uid != userId) {
            emit(emptyList())
            return@flow
        }
        val path = "users/$userId/coinTransactions"
        emitAll(
            db.collection("users").document(userId).collection("coinTransactions")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .limit(60)
                .snapshots()
                .map { snap ->
                    val docs = snap.toObjects(CoinTransactionDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    localDb.coinTransactionDao().upsertAll(
                        docs.map { tx ->
                            CachedCoinTransactionEntity(
                                compositeKey = "$userId::${tx.id}",
                                userId = userId,
                                txId = tx.id,
                                txType = tx.txType,
                                amount = tx.amount,
                                balanceAfter = tx.balanceAfter,
                                reason = tx.reason,
                                source = tx.source,
                                createdAtMs = tx.createdAt?.toDate()?.time ?: System.currentTimeMillis()
                            )
                        }
                    )
                    docs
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

    fun observeSavedWords(userId: String): Flow<List<SavedWordDoc>> = flow {
        if (userId.isBlank() || auth.currentUser?.uid != userId) {
            emit(emptyList())
            return@flow
        }
        val path = "users/$userId/savedWords"
        emitAll(
            db.collection("users").document(userId).collection("savedWords")
                .snapshots()
                .map { snap ->
                    val docs = snap.toObjects(SavedWordDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    localDb.savedWordDao().upsertAll(
                        docs.map { w ->
                            CachedSavedWordEntity(
                                compositeKey = "$userId::${w.wordId}",
                                userId = userId,
                                wordId = w.wordId,
                                favorite = w.favorite,
                                masteryLevel = w.masteryLevel,
                                mistakeCount = w.mistakeCount,
                                nextReviewAtMs = w.nextReviewAtMs,
                                updatedAtMs = w.updatedAt?.toDate()?.time ?: System.currentTimeMillis()
                            )
                        }
                    )
                    docs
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

    fun observeChatMessages(userId: String): Flow<List<ChatMessageDoc>> = flow {
        if (userId.isBlank() || auth.currentUser?.uid != userId) {
            emit(emptyList())
            return@flow
        }
        val path = "users/$userId/chatMessages"
        emitAll(
            db.collection("users").document(userId).collection("chatMessages")
                .orderBy("createdAt", Query.Direction.ASCENDING)
                .limit(80)
                .snapshots()
                .map { snap ->
                    snap.toObjects(ChatMessageDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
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

    fun observeMissions(userId: String): Flow<List<MissionProgressDoc>> = flow {
        if (userId.isBlank() || auth.currentUser?.uid != userId) {
            emit(emptyList())
            return@flow
        }
        val path = "users/$userId/missions"
        emitAll(
            db.collection("users").document(userId).collection("missions")
                .snapshots()
                .map { snap ->
                    snap.toObjects(MissionProgressDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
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

    fun observeLeaderboard(): Flow<List<LeaderboardEntryDoc>> = flow {
        val uid = auth.currentUser?.uid
        if (uid.isNullOrBlank()) {
            emit(emptyList())
            return@flow
        }
        val path = "leaderboard"
        emitAll(
            db.collection("leaderboard")
                .whereEqualTo("visibleOnLeaderboard", true)
                .limit(25)
                .snapshots()
                .map { snap ->
                    snap.toObjects(LeaderboardEntryDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.xp }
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

    // --- PROFILE INITIALIZATION & ACCOUNT RESTORE ---
    suspend fun ensureUserProfileInitialized(): Result<UserProfile> {
        val uid = try {
            requireUserId()
        } catch (e: Exception) {
            return Result.failure(e)
        }
        val user = auth.currentUser
        val safeDisplayName = user?.displayName?.trim()?.take(60)?.ifBlank { "Japanese Learner" } ?: "Japanese Learner"
        val safePhotoUrl = user?.photoUrl?.toString()?.take(500)
        val userRef = db.collection("users").document(uid)
        val welcomeTxRef = userRef.collection("coinTransactions").document("welcome_bonus")
        val leaderboardRef = db.collection("leaderboard").document(uid)

        return try {
            val existing = userRef.get().await()
            if (!existing.exists()) {
                val now = FieldValue.serverTimestamp()
                val profilePayload = mutableMapOf<String, Any>(
                    "userId" to uid,
                    "displayName" to safeDisplayName,
                    "jlptLevel" to "N5",
                    "xp" to 0,
                    "sakuraCoins" to 30,
                    "hearts" to 5,
                    "streakDays" to 1,
                    "dailyGoalMinutes" to 15,
                    "dailyXpEarned" to 0,
                    "unlockedWorlds" to 1,
                    "lessonsCompletedCount" to 0,
                    "wordsLearnedCount" to 0,
                    "lastStudyDate" to todayDateString(),
                    "childDirectedAds" to false,
                    "adConsentGiven" to false,
                    "createdAt" to now,
                    "updatedAt" to now
                )
                if (!safePhotoUrl.isNullOrBlank()) {
                    profilePayload["photoUrl"] = safePhotoUrl
                }

                val txPayload = mapOf(
                    "userId" to uid,
                    "txType" to "EARN",
                    "amount" to 30,
                    "balanceAfter" to 30,
                    "reason" to "Welcome Bonus — Japanese Master AI",
                    "source" to "WELCOME_BONUS",
                    "createdAt" to now
                )

                val lbPayload = mapOf(
                    "userId" to uid,
                    "displayName" to safeDisplayName,
                    "jlptLevel" to "N5",
                    "xp" to 0,
                    "streakDays" to 1,
                    "visibleOnLeaderboard" to true,
                    "createdAt" to now,
                    "updatedAt" to now
                )

                db.runBatch { batch ->
                    batch.set(userRef, profilePayload)
                    batch.set(welcomeTxRef, txPayload)
                    batch.set(leaderboardRef, lbPayload)
                }.await()
            }
            val latest = userRef.get().await()
                .toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                ?: UserProfile(userId = uid, displayName = safeDisplayName, sakuraCoins = 30)
            Result.success(latest)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, userRef.path)
            Result.failure(e)
        }
    }

    /**
     * Completes first-time profile onboarding for a newly signed-in user or a returning legacy user
     * without resetting existing XP, Sakura Coins, lessons, or achievements.
     */
    suspend fun completeProfileOnboarding(
        displayName: String,
        dobIso: String,
        birthYear: Int,
        minorAccount: Boolean,
        learningLanguage: String,
        experienceLevel: com.example.data.model.JapaneseExperienceLevel,
        dailyGoalMinutes: Int
    ): Result<UserProfile> {
        val uid = try {
            requireUserId()
        } catch (e: Exception) {
            return Result.failure(e)
        }
        val user = auth.currentUser
        val safeName = displayName.trim().take(60).ifBlank { "Japanese Learner" }
        val safeGoogleName = user?.displayName?.trim()?.take(80)
        val safeEmail = user?.email?.trim()?.take(160)
        val safePhotoUrl = user?.photoUrl?.toString()?.take(500)
        val safeGoal = dailyGoalMinutes.coerceIn(5, 120)
        val mappedJlpt = experienceLevel.mappedJlpt.name

        val userRef = db.collection("users").document(uid)
        val welcomeTxRef = userRef.collection("coinTransactions").document("welcome_bonus")
        val leaderboardRef = db.collection("leaderboard").document(uid)

        return try {
            val existing = userRef.get().await()
            val now = FieldValue.serverTimestamp()
            if (!existing.exists()) {
                val profilePayload = mutableMapOf<String, Any>(
                    "userId" to uid,
                    "displayName" to safeName,
                    "dateOfBirth" to dobIso,
                    "birthYear" to birthYear,
                    "minorAccount" to minorAccount,
                    "learningLanguage" to learningLanguage,
                    "experienceLevel" to experienceLevel.name,
                    "profileCompleted" to true,
                    "accountStatus" to "ACTIVE",
                    "jlptLevel" to mappedJlpt,
                    "xp" to 0,
                    "sakuraCoins" to 30,
                    "hearts" to 5,
                    "streakDays" to 1,
                    "dailyGoalMinutes" to safeGoal,
                    "dailyXpEarned" to 0,
                    "unlockedWorlds" to 1,
                    "lessonsCompletedCount" to 0,
                    "wordsLearnedCount" to 0,
                    "lastStudyDate" to todayDateString(),
                    "childDirectedAds" to minorAccount,
                    "adConsentGiven" to false,
                    "createdAt" to now,
                    "updatedAt" to now
                )
                if (!safeGoogleName.isNullOrBlank()) profilePayload["googleDisplayName"] = safeGoogleName
                if (!safeEmail.isNullOrBlank()) profilePayload["email"] = safeEmail
                if (!safePhotoUrl.isNullOrBlank()) profilePayload["photoUrl"] = safePhotoUrl

                val txPayload = mapOf(
                    "userId" to uid,
                    "txType" to "EARN",
                    "amount" to 30,
                    "balanceAfter" to 30,
                    "reason" to "Welcome Bonus — Japanese Master AI",
                    "source" to "WELCOME_BONUS",
                    "createdAt" to now
                )

                val lbPayload = mapOf(
                    "userId" to uid,
                    "displayName" to safeName,
                    "jlptLevel" to mappedJlpt,
                    "xp" to 0,
                    "streakDays" to 1,
                    "visibleOnLeaderboard" to !minorAccount,
                    "createdAt" to now,
                    "updatedAt" to now
                )

                db.runBatch { batch ->
                    batch.set(userRef, profilePayload)
                    batch.set(welcomeTxRef, txPayload)
                    batch.set(leaderboardRef, lbPayload)
                }.await()
            } else {
                // Preserve ALL existing XP, Sakura Coins, lessons, and achievements!
                val updates = mutableMapOf<String, Any>(
                    "displayName" to safeName,
                    "dateOfBirth" to dobIso,
                    "birthYear" to birthYear,
                    "minorAccount" to minorAccount,
                    "learningLanguage" to learningLanguage,
                    "experienceLevel" to experienceLevel.name,
                    "jlptLevel" to mappedJlpt,
                    "dailyGoalMinutes" to safeGoal,
                    "profileCompleted" to true,
                    "accountStatus" to (existing.getString("accountStatus") ?: "ACTIVE"),
                    "childDirectedAds" to (minorAccount || (existing.getBoolean("childDirectedAds") == true)),
                    "updatedAt" to now
                )
                if (!safeGoogleName.isNullOrBlank()) updates["googleDisplayName"] = safeGoogleName
                if (!safeEmail.isNullOrBlank()) updates["email"] = safeEmail
                if (!safePhotoUrl.isNullOrBlank()) updates["photoUrl"] = safePhotoUrl
                userRef.update(updates).await()

                val lbSnap = leaderboardRef.get().await()
                if (lbSnap.exists()) {
                    leaderboardRef.update(
                        mapOf(
                            "displayName" to safeName,
                            "jlptLevel" to mappedJlpt,
                            "visibleOnLeaderboard" to !minorAccount,
                            "updatedAt" to now
                        )
                    ).await()
                }
            }

            val latest = userRef.get().await()
                .toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                ?: UserProfile(
                    userId = uid,
                    displayName = safeName,
                    dateOfBirth = dobIso,
                    birthYear = birthYear,
                    minorAccount = minorAccount,
                    learningLanguage = learningLanguage,
                    experienceLevel = experienceLevel.name,
                    profileCompleted = true,
                    jlptLevel = mappedJlpt,
                    dailyGoalMinutes = safeGoal,
                    childDirectedAds = minorAccount
                )
            Result.success(latest)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, userRef.path)
            Result.failure(e)
        }
    }

    // --- ATOMIC SERVER-VALIDATED SAKURA COIN ECONOMY ---
    suspend fun unlockLessonWithCoins(
        lessonId: String,
        category: LessonCategory,
        jlptLevel: JlptLevel,
        coinCost: Int,
        lessonTitle: String
    ): Result<Int> {
        val uid = try {
            requireUserId()
        } catch (e: Exception) {
            return Result.failure(e)
        }
        val cleanLessonId = sanitizeDocId(lessonId)
        val userRef = db.collection("users").document(uid)
        val lessonRef = userRef.collection("lessonProgress").document(cleanLessonId)
        val txRef = userRef.collection("coinTransactions").document("unlock_$cleanLessonId")

        return try {
            val newBalance = db.runTransaction { txn ->
                val userSnap = txn.get(userRef)
                val lessonSnap = txn.get(lessonRef)
                val txSnap = txn.get(txRef)

                val currentCoins = (userSnap.get("sakuraCoins") as? Number)?.toInt() ?: 0
                // Strictly prevent double deduction if already unlocked or transaction already exists
                if (txSnap.exists() || (lessonSnap.exists() && lessonSnap.getBoolean("unlocked") == true)) {
                    return@runTransaction currentCoins
                }
                if (coinCost > 0 && currentCoins < coinCost) {
                    throw IllegalStateException("Not enough Sakura Coins. Need $coinCost coins, you have $currentCoins.")
                }

                val updatedCoins = currentCoins - coinCost
                val now = FieldValue.serverTimestamp()

                if (coinCost > 0) {
                    txn.update(
                        userRef,
                        mapOf(
                            "sakuraCoins" to updatedCoins,
                            "updatedAt" to now
                        )
                    )
                    txn.set(
                        txRef,
                        mapOf(
                            "userId" to uid,
                            "txType" to "SPEND",
                            "amount" to coinCost,
                            "balanceAfter" to updatedCoins,
                            "reason" to "Unlocked: ${lessonTitle.take(100)}",
                            "source" to "LESSON_UNLOCK",
                            "createdAt" to now
                        )
                    )
                }

                if (!lessonSnap.exists()) {
                    txn.set(
                        lessonRef,
                        mapOf(
                            "userId" to uid,
                            "lessonId" to cleanLessonId,
                            "category" to category.name,
                            "jlptLevel" to jlptLevel.name,
                            "unlocked" to true,
                            "completed" to false,
                            "bestScore" to 0,
                            "xpRewarded" to false,
                            "createdAt" to now,
                            "updatedAt" to now
                        )
                    )
                } else {
                    txn.update(
                        lessonRef,
                        mapOf(
                            "unlocked" to true,
                            "updatedAt" to now
                        )
                    )
                }

                updatedCoins
            }.await()
            Result.success(newBalance)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, txRef.path)
            Result.failure(e)
        }
    }

    /**
     * Credits +10 Sakura Coins ONLY after a verified AdMob OnUserEarnedRewardListener callback.
     * Uses deterministic txId ("ad_reward_<nonce>") inside an atomic transaction to block duplicate callbacks.
     */
    suspend fun creditVerifiedAdReward(rewardNonce: String): Result<Int> {
        val uid = try {
            requireUserId()
        } catch (e: Exception) {
            return Result.failure(e)
        }
        val txId = sanitizeDocId("ad_reward_$rewardNonce")
        val userRef = db.collection("users").document(uid)
        val txRef = userRef.collection("coinTransactions").document(txId)

        return try {
            val newBalance = db.runTransaction { txn ->
                val userSnap = txn.get(userRef)
                val txSnap = txn.get(txRef)
                val currentCoins = (userSnap.get("sakuraCoins") as? Number)?.toInt() ?: 0
                if (txSnap.exists()) {
                    // Duplicate callback guard: return balance without double-crediting
                    return@runTransaction currentCoins
                }
                val updatedCoins = currentCoins + 10
                val now = FieldValue.serverTimestamp()
                txn.update(
                    userRef,
                    mapOf(
                        "sakuraCoins" to updatedCoins,
                        "updatedAt" to now
                    )
                )
                txn.set(
                    txRef,
                    mapOf(
                        "userId" to uid,
                        "txType" to "EARN",
                        "amount" to 10,
                        "balanceAfter" to updatedCoins,
                        "reason" to "Rewarded Ad completed in Reward Center",
                        "source" to "REWARDED_AD",
                        "createdAt" to now
                    )
                )
                updatedCoins
            }.await()
            Result.success(newBalance)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, txRef.path)
            Result.failure(e)
        }
    }

    suspend fun claimDailyReward(): Result<Int> {
        val uid = try {
            requireUserId()
        } catch (e: Exception) {
            return Result.failure(e)
        }
        val today = todayDateString()
        val txId = sanitizeDocId("daily_reward_$today")
        val userRef = db.collection("users").document(uid)
        val txRef = userRef.collection("coinTransactions").document(txId)

        return try {
            val newBalance = db.runTransaction { txn ->
                val userSnap = txn.get(userRef)
                val txSnap = txn.get(txRef)
                val currentCoins = (userSnap.get("sakuraCoins") as? Number)?.toInt() ?: 0
                val lastClaim = userSnap.getString("lastDailyRewardDate")
                if (txSnap.exists() || lastClaim == today) {
                    throw IllegalStateException("Daily Sakura Reward already claimed today!")
                }
                val updatedCoins = currentCoins + 10
                val now = FieldValue.serverTimestamp()
                txn.update(
                    userRef,
                    mapOf(
                        "sakuraCoins" to updatedCoins,
                        "lastDailyRewardDate" to today,
                        "updatedAt" to now
                    )
                )
                txn.set(
                    txRef,
                    mapOf(
                        "userId" to uid,
                        "txType" to "EARN",
                        "amount" to 10,
                        "balanceAfter" to updatedCoins,
                        "reason" to "Daily Login Sakura Reward ($today)",
                        "source" to "DAILY_REWARD",
                        "createdAt" to now
                    )
                )
                updatedCoins
            }.await()
            Result.success(newBalance)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, txRef.path)
            Result.failure(e)
        }
    }

    /**
     * Records lesson completion and awards XP & Coins ONCE (strictly prevents duplicate XP farming).
     */
    suspend fun completeLessonWithRewards(
        lessonId: String,
        category: LessonCategory,
        jlptLevel: JlptLevel,
        scorePercent: Int,
        xpReward: Int,
        coinBonus: Int = 5
    ): Result<Boolean> {
        val uid = try {
            requireUserId()
        } catch (e: Exception) {
            return Result.failure(e)
        }
        val cleanLessonId = sanitizeDocId(lessonId)
        val clampedScore = scorePercent.coerceIn(0, 100)
        val passed = clampedScore >= 60
        val today = todayDateString()

        // Cache locally immediately so offline study preserves progress
        localDb.lessonProgressDao().upsert(
            CachedLessonProgressEntity(
                compositeKey = "$uid::$cleanLessonId",
                userId = uid,
                lessonId = cleanLessonId,
                category = category.name,
                jlptLevel = jlptLevel.name,
                unlocked = true,
                completed = passed,
                bestScore = clampedScore,
                xpRewarded = passed,
                updatedAtMs = System.currentTimeMillis()
            )
        )

        val userRef = db.collection("users").document(uid)
        val lessonRef = userRef.collection("lessonProgress").document(cleanLessonId)
        val txRef = userRef.collection("coinTransactions").document("quiz_reward_$cleanLessonId")
        val leaderboardRef = db.collection("leaderboard").document(uid)

        return try {
            val newlyRewarded = db.runTransaction { txn ->
                val userSnap = txn.get(userRef)
                val lessonSnap = txn.get(lessonRef)
                val lbSnap = txn.get(leaderboardRef)

                val alreadyRewarded = lessonSnap.exists() && lessonSnap.getBoolean("xpRewarded") == true
                val prevBest = (lessonSnap.get("bestScore") as? Number)?.toInt() ?: 0
                val newBest = maxOf(prevBest, clampedScore)
                val now = FieldValue.serverTimestamp()

                if (!lessonSnap.exists()) {
                    txn.set(
                        lessonRef,
                        mapOf(
                            "userId" to uid,
                            "lessonId" to cleanLessonId,
                            "category" to category.name,
                            "jlptLevel" to jlptLevel.name,
                            "unlocked" to true,
                            "completed" to passed,
                            "bestScore" to newBest,
                            "xpRewarded" to passed,
                            "createdAt" to now,
                            "updatedAt" to now
                        )
                    )
                } else {
                    txn.update(
                        lessonRef,
                        mapOf(
                            "unlocked" to true,
                            "completed" to (passed || (lessonSnap.getBoolean("completed") == true)),
                            "bestScore" to newBest,
                            "xpRewarded" to (alreadyRewarded || passed),
                            "updatedAt" to now
                        )
                    )
                }

                if (passed && !alreadyRewarded) {
                    val currentXp = (userSnap.get("xp") as? Number)?.toInt() ?: 0
                    val currentCoins = (userSnap.get("sakuraCoins") as? Number)?.toInt() ?: 0
                    val currentLessons = (userSnap.get("lessonsCompletedCount") as? Number)?.toInt() ?: 0
                    val currentDailyXp = (userSnap.get("dailyXpEarned") as? Number)?.toInt() ?: 0
                    val lastDate = userSnap.getString("lastStudyDate")
                    val currentStreak = (userSnap.get("streakDays") as? Number)?.toInt() ?: 1
                    val nextStreak = if (lastDate == today) currentStreak else currentStreak + 1
                    val nextDailyXp = if (lastDate == today) currentDailyXp + xpReward else xpReward
                    val nextLessons = currentLessons + 1
                    val nextWorlds = (1 + nextLessons).coerceIn(1, 8)
                    val nextXp = currentXp + xpReward
                    val nextCoins = currentCoins + coinBonus
                    val displayName = userSnap.getString("displayName") ?: "Learner"
                    val level = userSnap.getString("jlptLevel") ?: "N5"

                    txn.update(
                        userRef,
                        mapOf(
                            "xp" to nextXp,
                            "sakuraCoins" to nextCoins,
                            "streakDays" to nextStreak,
                            "dailyXpEarned" to nextDailyXp,
                            "lessonsCompletedCount" to nextLessons,
                            "unlockedWorlds" to nextWorlds,
                            "lastStudyDate" to today,
                            "updatedAt" to now
                        )
                    )

                    if (coinBonus > 0) {
                        txn.set(
                            txRef,
                            mapOf(
                                "userId" to uid,
                                "txType" to "EARN",
                                "amount" to coinBonus,
                                "balanceAfter" to nextCoins,
                                "reason" to "Lesson completed ($cleanLessonId)",
                                "source" to "QUIZ_REWARD",
                                "createdAt" to now
                            )
                        )
                    }

                    if (lbSnap.exists()) {
                        txn.update(
                            leaderboardRef,
                            mapOf(
                                "displayName" to displayName,
                                "jlptLevel" to level,
                                "xp" to nextXp,
                                "streakDays" to nextStreak,
                                "visibleOnLeaderboard" to true,
                                "updatedAt" to now
                            )
                        )
                    }
                    true
                } else {
                    false
                }
            }.await()
            Result.success(newlyRewarded)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            // Queue for offline retry
            localDb.pendingSyncDao().insert(
                PendingSyncActionEntity(
                    userId = uid,
                    actionType = "LESSON_COMPLETE",
                    targetId = cleanLessonId,
                    payloadJson = "${category.name}|${jlptLevel.name}|$clampedScore|$xpReward|$coinBonus",
                    createdAtMs = System.currentTimeMillis()
                )
            )
            handleFirestoreError(e, OperationType.WRITE, lessonRef.path)
            Result.failure(e)
        }
    }

    suspend fun claimMissionReward(
        missionId: String,
        period: String,
        target: Int,
        xpReward: Int,
        coinReward: Int
    ): Result<Unit> {
        val uid = try {
            requireUserId()
        } catch (e: Exception) {
            return Result.failure(e)
        }
        val cleanId = sanitizeDocId(missionId)
        val userRef = db.collection("users").document(uid)
        val missionRef = userRef.collection("missions").document(cleanId)
        val txRef = userRef.collection("coinTransactions").document("mission_$cleanId")

        return try {
            db.runTransaction { txn ->
                val userSnap = txn.get(userRef)
                val mSnap = txn.get(missionRef)
                if (mSnap.exists() && mSnap.getBoolean("claimed") == true) {
                    throw IllegalStateException("Mission reward already claimed.")
                }
                val currentXp = (userSnap.get("xp") as? Number)?.toInt() ?: 0
                val currentCoins = (userSnap.get("sakuraCoins") as? Number)?.toInt() ?: 0
                val nextCoins = currentCoins + coinReward
                val now = FieldValue.serverTimestamp()

                txn.update(
                    userRef,
                    mapOf(
                        "xp" to (currentXp + xpReward),
                        "sakuraCoins" to nextCoins,
                        "updatedAt" to now
                    )
                )
                if (!mSnap.exists()) {
                    txn.set(
                        missionRef,
                        mapOf(
                            "userId" to uid,
                            "missionId" to cleanId,
                            "period" to period,
                            "progress" to target,
                            "target" to target,
                            "claimed" to true,
                            "createdAt" to now,
                            "updatedAt" to now
                        )
                    )
                } else {
                    txn.update(
                        missionRef,
                        mapOf(
                            "progress" to target,
                            "claimed" to true,
                            "updatedAt" to now
                        )
                    )
                }
                txn.set(
                    txRef,
                    mapOf(
                        "userId" to uid,
                        "txType" to "EARN",
                        "amount" to coinReward,
                        "balanceAfter" to nextCoins,
                        "reason" to "Mission reward ($cleanId)",
                        "source" to "MISSION_BONUS",
                        "createdAt" to now
                    )
                )
            }.await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, missionRef.path)
            Result.failure(e)
        }
    }

    suspend fun toggleFavoriteWord(wordId: String, currentFavorite: Boolean): Result<Unit> {
        val uid = try {
            requireUserId()
        } catch (e: Exception) {
            return Result.failure(e)
        }
        val cleanWordId = sanitizeDocId(wordId)
        val wordRef = db.collection("users").document(uid).collection("savedWords").document(cleanWordId)

        return try {
            val snap = wordRef.get().await()
            val now = FieldValue.serverTimestamp()
            if (!snap.exists()) {
                wordRef.set(
                    mapOf(
                        "userId" to uid,
                        "wordId" to cleanWordId,
                        "favorite" to !currentFavorite,
                        "masteryLevel" to 1,
                        "mistakeCount" to 0,
                        "nextReviewAtMs" to (System.currentTimeMillis() + 86_400_000L),
                        "createdAt" to now,
                        "updatedAt" to now
                    )
                ).await()
            } else {
                wordRef.update(
                    mapOf(
                        "favorite" to !currentFavorite,
                        "updatedAt" to now
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, wordRef.path)
            Result.failure(e)
        }
    }

    suspend fun recordWordReview(wordId: String, remembered: Boolean): Result<Unit> {
        val uid = try {
            requireUserId()
        } catch (e: Exception) {
            return Result.failure(e)
        }
        val cleanWordId = sanitizeDocId(wordId)
        val wordRef = db.collection("users").document(uid).collection("savedWords").document(cleanWordId)
        val userRef = db.collection("users").document(uid)

        return try {
            val snap = wordRef.get().await()
            val prevMastery = (snap.get("masteryLevel") as? Number)?.toInt() ?: 0
            val prevMistakes = (snap.get("mistakeCount") as? Number)?.toInt() ?: 0
            val nextMastery = if (remembered) (prevMastery + 1).coerceAtMost(5) else (prevMastery - 1).coerceAtLeast(0)
            val nextMistakes = if (remembered) prevMistakes else prevMistakes + 1
            val intervalDays = when (nextMastery) {
                0 -> 0L
                1 -> 1L
                2 -> 3L
                3 -> 7L
                4 -> 14L
                else -> 30L
            }
            val nextReviewMs = System.currentTimeMillis() + intervalDays * 86_400_000L
            val now = FieldValue.serverTimestamp()

            if (!snap.exists()) {
                wordRef.set(
                    mapOf(
                        "userId" to uid,
                        "wordId" to cleanWordId,
                        "favorite" to false,
                        "masteryLevel" to nextMastery,
                        "mistakeCount" to nextMistakes,
                        "nextReviewAtMs" to nextReviewMs,
                        "createdAt" to now,
                        "updatedAt" to now
                    )
                ).await()
                userRef.update(
                    mapOf(
                        "wordsLearnedCount" to FieldValue.increment(1),
                        "updatedAt" to now
                    )
                ).await()
            } else {
                wordRef.update(
                    mapOf(
                        "masteryLevel" to nextMastery,
                        "mistakeCount" to nextMistakes,
                        "nextReviewAtMs" to nextReviewMs,
                        "updatedAt" to now
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, wordRef.path)
            Result.failure(e)
        }
    }

    suspend fun saveChatMessage(role: String, mode: String, text: String): Result<Unit> {
        val uid = try {
            requireUserId()
        } catch (e: Exception) {
            return Result.failure(e)
        }
        val cleanText = text.trim().take(4000)
        if (cleanText.isEmpty()) return Result.success(Unit)
        val docRef = db.collection("users").document(uid).collection("chatMessages").document()
        return try {
            docRef.set(
                mapOf(
                    "userId" to uid,
                    "role" to role,
                    "mode" to mode.take(40),
                    "text" to cleanText,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun updateProfileSettings(
        displayName: String? = null,
        jlptLevel: JlptLevel? = null,
        dailyGoalMinutes: Int? = null,
        childDirectedAds: Boolean? = null,
        adConsentGiven: Boolean? = null
    ): Result<Unit> {
        val uid = try {
            requireUserId()
        } catch (e: Exception) {
            return Result.failure(e)
        }
        val userRef = db.collection("users").document(uid)
        val updates = mutableMapOf<String, Any>("updatedAt" to FieldValue.serverTimestamp())
        displayName?.trim()?.take(60)?.takeIf { it.isNotEmpty() }?.let { updates["displayName"] = it }
        jlptLevel?.let { updates["jlptLevel"] = it.name }
        dailyGoalMinutes?.let { updates["dailyGoalMinutes"] = it.coerceIn(5, 120) }
        childDirectedAds?.let { updates["childDirectedAds"] = it }
        adConsentGiven?.let { updates["adConsentGiven"] = it }

        return try {
            userRef.update(updates).await()
            if (displayName != null || jlptLevel != null) {
                val lbUpdates = mutableMapOf<String, Any>("updatedAt" to FieldValue.serverTimestamp())
                displayName?.trim()?.take(60)?.takeIf { it.isNotEmpty() }?.let { lbUpdates["displayName"] = it }
                jlptLevel?.let { lbUpdates["jlptLevel"] = it.name }
                db.collection("leaderboard").document(uid).update(lbUpdates).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, userRef.path)
            Result.failure(e)
        }
    }

    suspend fun flushPendingSyncActions(): Int {
        val uid = auth.currentUser?.uid ?: return 0
        val pending = localDb.pendingSyncDao().getAllForUser(uid)
        var synced = 0
        for (item in pending) {
            if (item.actionType == "LESSON_COMPLETE") {
                val parts = item.payloadJson.split("|")
                if (parts.size == 5) {
                    val res = completeLessonWithRewards(
                        lessonId = item.targetId,
                        category = LessonCategory.fromString(parts[0]),
                        jlptLevel = JlptLevel.fromString(parts[1]),
                        scorePercent = parts[2].toIntOrNull() ?: 80,
                        xpReward = parts[3].toIntOrNull() ?: 30,
                        coinBonus = parts[4].toIntOrNull() ?: 5
                    )
                    if (res.isSuccess) {
                        localDb.pendingSyncDao().deleteById(item.id)
                        synced++
                    }
                }
            }
        }
        return synced
    }

    suspend fun deleteAccountAndData(): Result<Unit> {
        val user = auth.currentUser ?: return Result.failure(IllegalStateException("Not signed in."))
        val uid = user.uid
        return try {
            val userDoc = db.collection("users").document(uid)
            val subCollections = listOf(
                "lessonProgress", "coinTransactions", "savedWords",
                "chatMessages", "missions", "memberships"
            )
            for (sub in subCollections) {
                val docs = userDoc.collection(sub).get().await()
                for (doc in docs.documents) {
                    doc.reference.delete().await()
                }
            }
            val blockedDocs = db.collection("blockedUsers").document(uid).collection("users").get().await()
            for (doc in blockedDocs.documents) {
                doc.reference.delete().await()
            }
            userDoc.delete().await()
            db.collection("leaderboard").document(uid).delete().await()
            localDb.lessonProgressDao().clearForUser(uid)
            localDb.savedWordDao().clearForUser(uid)
            localDb.coinTransactionDao().clearForUser(uid)
            localDb.pendingSyncDao().clearForUser(uid)
            user.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, "users/$uid")
            Result.failure(e)
        }
    }
}
