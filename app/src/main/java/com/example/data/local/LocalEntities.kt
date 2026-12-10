package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "cached_lesson_progress")
data class CachedLessonProgressEntity(
    @PrimaryKey val compositeKey: String, // "$userId::$lessonId"
    val userId: String,
    val lessonId: String,
    val category: String,
    val jlptLevel: String,
    val unlocked: Boolean,
    val completed: Boolean,
    val bestScore: Int,
    val xpRewarded: Boolean,
    val updatedAtMs: Long
)

@Entity(tableName = "cached_saved_words")
data class CachedSavedWordEntity(
    @PrimaryKey val compositeKey: String, // "$userId::$wordId"
    val userId: String,
    val wordId: String,
    val favorite: Boolean,
    val masteryLevel: Int,
    val mistakeCount: Int,
    val nextReviewAtMs: Long,
    val updatedAtMs: Long
)

@Entity(tableName = "cached_coin_transactions")
data class CachedCoinTransactionEntity(
    @PrimaryKey val compositeKey: String, // "$userId::$txId"
    val userId: String,
    val txId: String,
    val txType: String,
    val amount: Int,
    val balanceAfter: Int,
    val reason: String,
    val source: String,
    val createdAtMs: Long
)

@Entity(tableName = "downloaded_packs")
data class DownloadedPackEntity(
    @PrimaryKey val packId: String,
    val title: String,
    val jlptLevel: String,
    val sizeKb: Int,
    val downloaded: Boolean,
    val downloadedAtMs: Long
)

@Entity(tableName = "pending_sync_actions")
data class PendingSyncActionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val userId: String,
    val actionType: String, // "LESSON_COMPLETE", "WORD_UPDATE"
    val targetId: String,
    val payloadJson: String,
    val createdAtMs: Long
)
