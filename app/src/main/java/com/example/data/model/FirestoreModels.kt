package com.example.data.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val googleDisplayName: String? = null,
    val email: String? = null,
    val displayName: String = "Learner",
    val photoUrl: String? = null,
    val dateOfBirth: String? = null,
    val birthYear: Int? = null,
    val minorAccount: Boolean = false,
    val learningLanguage: String = "Hindi",
    val experienceLevel: String = "COMPLETE_BEGINNER",
    val profileCompleted: Boolean = false,
    val accountStatus: String = "ACTIVE",
    val jlptLevel: String = "N5",
    val xp: Int = 0,
    val sakuraCoins: Int = 30,
    val hearts: Int = 5,
    val streakDays: Int = 1,
    val dailyGoalMinutes: Int = 15,
    val dailyXpEarned: Int = 0,
    val unlockedWorlds: Int = 1,
    val lessonsCompletedCount: Int = 0,
    val wordsLearnedCount: Int = 0,
    val lastStudyDate: String? = null,
    val lastDailyRewardDate: String? = null,
    val childDirectedAds: Boolean = false,
    val adConsentGiven: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class LessonProgressDoc(
    @DocumentId val id: String = "",
    val userId: String = "",
    val lessonId: String = "",
    val category: String = "HIRAGANA",
    val jlptLevel: String = "N5",
    val unlocked: Boolean = false,
    val completed: Boolean = false,
    val bestScore: Int = 0,
    val xpRewarded: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CoinTransactionDoc(
    @DocumentId val id: String = "",
    val userId: String = "",
    val txType: String = "EARN", // "EARN" or "SPEND"
    val amount: Int = 0,
    val balanceAfter: Int = 0,
    val reason: String = "",
    val source: String = "WELCOME_BONUS",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class SavedWordDoc(
    @DocumentId val id: String = "",
    val userId: String = "",
    val wordId: String = "",
    val favorite: Boolean = false,
    val masteryLevel: Int = 0,
    val mistakeCount: Int = 0,
    val nextReviewAtMs: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ChatMessageDoc(
    @DocumentId val id: String = "",
    val userId: String = "",
    val role: String = "user", // "user" or "model"
    val mode: String = "FRIENDLY_CONVERSATION",
    val text: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class MissionProgressDoc(
    @DocumentId val id: String = "",
    val userId: String = "",
    val missionId: String = "",
    val period: String = "DAILY",
    val progress: Int = 0,
    val target: Int = 1,
    val claimed: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class LeaderboardEntryDoc(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "Learner",
    val jlptLevel: String = "N5",
    val xp: Int = 0,
    val streakDays: Int = 0,
    val visibleOnLeaderboard: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)
