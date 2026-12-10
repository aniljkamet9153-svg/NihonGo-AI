package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.AppDatabase
import com.example.data.local.DownloadedPackEntity
import com.example.data.local.PendingSyncActionEntity
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    private lateinit var context: Context
    private lateinit var inMemoryDb: AppDatabase

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
        inMemoryDb = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
    }

    @After
    fun tearDown() {
        inMemoryDb.close()
    }

    @Test
    fun appNameMatchesPlayPolicyCompliantTitle() {
        val appName = context.getString(R.string.app_name)
        assertEquals("Japanese Master AI", appName)
        assertTrue(appName.length <= 30)
    }

    @Test
    fun roomOfflinePacks_insertIgnoreDoesNotOverwriteUserSelection() = runBlocking {
        val dao = inMemoryDb.downloadedPackDao()
        val initial = DownloadedPackEntity(
            packId = "pack_kana_core",
            title = "Hiragana & Katakana",
            jlptLevel = "N5",
            sizeKb = 420,
            downloaded = true,
            downloadedAtMs = 1000L
        )
        dao.insertIgnoreAll(listOf(initial))
        // User removes pack
        dao.upsert(initial.copy(downloaded = false, downloadedAtMs = 0L))
        // Re-seeding defaults on restart must NOT overwrite user's choice
        dao.insertIgnoreAll(listOf(initial.copy(downloaded = true, downloadedAtMs = 2000L)))

        val stored = dao.observeAll().first()
        assertEquals(1, stored.size)
        assertEquals(false, stored.first().downloaded)
    }

    @Test
    fun roomPendingSyncQueue_persistsAndRemovesActions() = runBlocking {
        val syncDao = inMemoryDb.pendingSyncDao()
        syncDao.insert(
            PendingSyncActionEntity(
                userId = "user_1",
                actionType = "LESSON_COMPLETE",
                targetId = "grammar_n5_1_desu",
                payloadJson = "GRAMMAR|N5|100|40|5",
                createdAtMs = 1234L
            )
        )
        val pending = syncDao.getAllForUser("user_1")
        assertEquals(1, pending.size)
        assertEquals("grammar_n5_1_desu", pending.first().targetId)

        syncDao.deleteById(pending.first().id)
        assertTrue(syncDao.getAllForUser("user_1").isEmpty())
    }
}
