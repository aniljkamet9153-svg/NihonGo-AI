package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface LessonProgressDao {
    @Query("SELECT * FROM cached_lesson_progress WHERE userId = :userId")
    fun observeForUser(userId: String): Flow<List<CachedLessonProgressEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(items: List<CachedLessonProgressEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(item: CachedLessonProgressEntity)

    @Query("DELETE FROM cached_lesson_progress WHERE userId = :userId")
    suspend fun clearForUser(userId: String)
}

@Dao
interface SavedWordDao {
    @Query("SELECT * FROM cached_saved_words WHERE userId = :userId")
    fun observeForUser(userId: String): Flow<List<CachedSavedWordEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(items: List<CachedSavedWordEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(item: CachedSavedWordEntity)

    @Query("DELETE FROM cached_saved_words WHERE userId = :userId")
    suspend fun clearForUser(userId: String)
}

@Dao
interface CoinTransactionDao {
    @Query("SELECT * FROM cached_coin_transactions WHERE userId = :userId ORDER BY createdAtMs DESC")
    fun observeForUser(userId: String): Flow<List<CachedCoinTransactionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(items: List<CachedCoinTransactionEntity>)

    @Query("DELETE FROM cached_coin_transactions WHERE userId = :userId")
    suspend fun clearForUser(userId: String)
}

@Dao
interface DownloadedPackDao {
    @Query("SELECT * FROM downloaded_packs ORDER BY packId ASC")
    fun observeAll(): Flow<List<DownloadedPackEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(item: DownloadedPackEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(items: List<DownloadedPackEntity>)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertIgnoreAll(items: List<DownloadedPackEntity>)

    @Query("DELETE FROM downloaded_packs WHERE packId = :packId")
    suspend fun deletePack(packId: String)
}

@Dao
interface PendingSyncDao {
    @Query("SELECT * FROM pending_sync_actions WHERE userId = :userId ORDER BY createdAtMs ASC")
    fun observeCountForUser(userId: String): Flow<List<PendingSyncActionEntity>>

    @Query("SELECT * FROM pending_sync_actions WHERE userId = :userId ORDER BY createdAtMs ASC")
    suspend fun getAllForUser(userId: String): List<PendingSyncActionEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(action: PendingSyncActionEntity)

    @Query("DELETE FROM pending_sync_actions WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM pending_sync_actions WHERE userId = :userId")
    suspend fun clearForUser(userId: String)
}
