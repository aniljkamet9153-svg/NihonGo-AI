package com.example.data.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp
import java.security.SecureRandom
import java.util.Calendar

enum class JapaneseExperienceLevel(
    val title: String,
    val hindiSubtitle: String,
    val mappedJlpt: JlptLevel
) {
    COMPLETE_BEGINNER("Complete Beginner", "बिल्कुल शुरुआत (JLPT N5)", JlptLevel.N5),
    BASIC("Basic Japanese", "हीरागाना और सरल वाक्य (JLPT N4)", JlptLevel.N4),
    INTERMEDIATE("Intermediate", "दैनिक बातचीत और व्याकरण (JLPT N3)", JlptLevel.N3),
    ADVANCED("Advanced", "उन्नत पठन और केइगो (JLPT N2/N1)", JlptLevel.N2);

    companion object {
        fun fromString(raw: String?): JapaneseExperienceLevel =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: COMPLETE_BEGINNER
    }
}

enum class CommunityRole(val label: String) {
    OWNER("Owner"),
    MODERATOR("Moderator"),
    MEMBER("Member");

    companion object {
        fun fromString(raw: String?): CommunityRole =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: MEMBER
    }
}

enum class CommunityVisibility(val label: String) {
    PUBLIC("Public"),
    PRIVATE("Private");

    companion object {
        fun fromString(raw: String?): CommunityVisibility =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: PUBLIC
    }
}

@Keep
@IgnoreExtraProperties
data class UserMembershipDoc(
    @DocumentId val id: String = "",
    val userId: String = "",
    val communityId: String = "",
    val communityName: String = "",
    val visibility: String = "PUBLIC",
    val role: String = "MEMBER",
    val lastReadAtMs: Long = 0L,
    @ServerTimestamp val joinedAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CommunityDoc(
    @DocumentId val id: String = "",
    val communityId: String = "",
    val name: String = "",
    val nameNormalized: String = "",
    val description: String = "",
    val language: String = "Hindi",
    val category: String = "Beginners (N5)",
    val jlptLevel: String = "N5",
    val visibility: String = "PUBLIC",
    val rulesText: String = "",
    val ownerId: String = "",
    val ownerName: String = "",
    val inviteCode: String? = null,
    val memberCount: Int = 1,
    val lastMessageText: String? = null,
    val lastMessageSender: String? = null,
    val lastMessageAtMs: Long = 0L,
    val minorSafe: Boolean = true,
    val status: String = "ACTIVE",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CommunityMemberDoc(
    @DocumentId val id: String = "",
    val userId: String = "",
    val communityId: String = "",
    val displayName: String = "Learner",
    val photoUrl: String? = null,
    val role: String = "MEMBER",
    val mutedUntilMs: Long = 0L,
    val warningCount: Int = 0,
    val joinedViaCode: String? = null,
    @ServerTimestamp val lastMessageAt: Timestamp? = null,
    @ServerTimestamp val joinedAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CommunityMessageDoc(
    @DocumentId val id: String = "",
    val messageId: String = "",
    val communityId: String = "",
    val senderId: String = "",
    val senderName: String = "Learner",
    val senderPhotoUrl: String? = null,
    val senderRole: String = "MEMBER",
    val text: String = "",
    val deleted: Boolean = false,
    val deletedBy: String? = null,
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class JoinRequestDoc(
    @DocumentId val id: String = "",
    val userId: String = "",
    val communityId: String = "",
    val displayName: String = "Learner",
    val jlptLevel: String = "N5",
    val note: String? = null,
    val status: String = "PENDING",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class BlockedUserDoc(
    @DocumentId val id: String = "",
    val userId: String = "",
    val blockedUserId: String = "",
    val blockedDisplayName: String = "User",
    @ServerTimestamp val createdAt: Timestamp? = null
)

object WorldChatConstants {
    val supportedLanguages = listOf("Hindi", "Japanese", "English", "Hindi + Japanese")
    val supportedCategories = listOf(
        "JLPT Study",
        "Beginners (N5)",
        "Grammar & Kanji",
        "Daily Conversation",
        "Anime & Culture",
        "Travel in Japan"
    )
    val supportedJlptFilters = listOf("ALL", "N5", "N4", "N3", "N2", "N1")
    val reportReasons = listOf(
        "Spam or flooding",
        "Harassment or bullying",
        "Inappropriate or adult content",
        "Sharing personal contact details",
        "Off-topic or scam links"
    )
    const val MAX_MESSAGE_LENGTH = 500
    const val CLIENT_RATE_LIMIT_MS = 2500L
}

object AgeVerificationHelper {
    data class AgeCheckResult(
        val valid: Boolean,
        val ageYears: Int = 0,
        val minorAccount: Boolean = true,
        val isoDob: String = "",
        val birthYear: Int = 2000,
        val errorMessage: String? = null
    )

    fun evaluateDobMillis(
        dobUtcMillis: Long,
        referenceNowMillis: Long = System.currentTimeMillis()
    ): AgeCheckResult {
        if (dobUtcMillis >= referenceNowMillis) {
            return AgeCheckResult(valid = false, errorMessage = "Date of birth must be in the past.")
        }
        val dobCal = Calendar.getInstance(java.util.TimeZone.getTimeZone("UTC")).apply {
            timeInMillis = dobUtcMillis
        }
        val nowCal = Calendar.getInstance(java.util.TimeZone.getTimeZone("UTC")).apply {
            timeInMillis = referenceNowMillis
        }

        val birthYear = dobCal.get(Calendar.YEAR)
        val birthMonth = dobCal.get(Calendar.MONTH)
        val birthDay = dobCal.get(Calendar.DAY_OF_MONTH)

        var age = nowCal.get(Calendar.YEAR) - birthYear
        val currentMonth = nowCal.get(Calendar.MONTH)
        val currentDay = nowCal.get(Calendar.DAY_OF_MONTH)
        if (currentMonth < birthMonth || (currentMonth == birthMonth && currentDay < birthDay)) {
            age -= 1
        }

        if (age < 5 || age > 120 || birthYear < 1900) {
            return AgeCheckResult(
                valid = false,
                errorMessage = "Please enter a valid date of birth (age 5–120)."
            )
        }

        val isoDob = "%04d-%02d-%02d".format(birthYear, birthMonth + 1, birthDay)
        return AgeCheckResult(
            valid = true,
            ageYears = age,
            minorAccount = age < 18,
            isoDob = isoDob,
            birthYear = birthYear
        )
    }
}

object ContentModerationFilter {
    private val blockedTerms = setOf(
        "fuck", "shit", "bitch", "asshole", "bastard", "porn", "xxx", "nude",
        "scam", "kill yourself", "suicide", "drugs", "cocaine", "meth",
        "madarchod", "behenchod", "chutiya", "gandu", "harami"
    )

    private val suspiciousUrlRegex = Regex("(https?://|www\\.|t\\.me/|wa\\.me/|bit\\.ly/)", RegexOption.IGNORE_CASE)
    private val repeatedCharsRegex = Regex("(.)\\1{9,}")

    data class ModerationResult(
        val allowed: Boolean,
        val reason: String? = null
    )

    fun validateCommunityName(name: String): ModerationResult {
        val clean = name.trim()
        if (clean.length < 3 || clean.length > 60) {
            return ModerationResult(false, "Community name must be between 3 and 60 characters.")
        }
        if (containsBlockedLanguage(clean)) {
            return ModerationResult(false, "Community name contains inappropriate language.")
        }
        if (suspiciousUrlRegex.containsMatchIn(clean)) {
            return ModerationResult(false, "Community name cannot include links.")
        }
        return ModerationResult(true)
    }

    fun validateTextMessage(
        text: String,
        recentMessages: List<String> = emptyList(),
        isMinor: Boolean = false
    ): ModerationResult {
        val clean = text.trim()
        if (clean.isEmpty()) {
            return ModerationResult(false, "Message cannot be empty.")
        }
        if (clean.length > WorldChatConstants.MAX_MESSAGE_LENGTH) {
            return ModerationResult(false, "Message is too long (max ${WorldChatConstants.MAX_MESSAGE_LENGTH} characters).")
        }
        if (containsBlockedLanguage(clean)) {
            return ModerationResult(false, "Message blocked by safety filter. Keep discussions respectful.")
        }
        if (repeatedCharsRegex.containsMatchIn(clean)) {
            return ModerationResult(false, "Repeated character spam detected. Please write a normal message.")
        }
        if (isMinor && suspiciousUrlRegex.containsMatchIn(clean)) {
            return ModerationResult(false, "External links are restricted in minor-safe mode.")
        }
        if (recentMessages.takeLast(3).count { it.equals(clean, ignoreCase = true) } >= 2) {
            return ModerationResult(false, "Duplicate spam message detected. Please avoid repeating the same text.")
        }
        return ModerationResult(true)
    }

    fun containsBlockedLanguage(input: String): Boolean {
        val lower = input.lowercase()
        return blockedTerms.any { term ->
            Regex("\\b${Regex.escape(term)}\\b").containsMatchIn(lower)
        }
    }

    fun generateInviteCode(): String {
        val chars = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"
        val random = SecureRandom()
        return (1..8).map { chars[random.nextInt(chars.length)] }.joinToString("")
    }
}
