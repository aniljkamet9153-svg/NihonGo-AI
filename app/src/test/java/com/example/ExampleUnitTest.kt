package com.example

import com.example.data.ads.RewardedAdManager
import com.example.data.ads.RewardedAdStatus
import com.example.data.curriculum.GrammarCurriculum
import com.example.data.curriculum.KanaCurriculum
import com.example.data.curriculum.KanjiCurriculum
import com.example.data.curriculum.PracticeCurriculum
import com.example.data.curriculum.VocabularyCurriculum
import com.example.data.model.AgeVerificationHelper
import com.example.data.model.ContentModerationFilter
import com.example.data.model.JlptLevel
import com.example.data.model.VocabCategory
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Calendar
import java.util.TimeZone

class ExampleUnitTest {

    @Test
    fun kanaCurriculum_containsAll208Characters() {
        assertEquals(104, KanaCurriculum.allHiragana.size)
        assertEquals(104, KanaCurriculum.allKatakana.size)
        assertTrue(KanaCurriculum.allHiragana.all { it.romaji.isNotBlank() && it.hindiSound.isNotBlank() })
        assertTrue(KanaCurriculum.allKatakana.all { it.romaji.isNotBlank() && it.hindiSound.isNotBlank() })
    }

    @Test
    fun vocabularyCurriculum_coversAll16Categories() {
        val covered = VocabularyCurriculum.allWords.map { it.category }.toSet()
        assertEquals(VocabCategory.entries.toSet(), covered)
        assertTrue(VocabularyCurriculum.allWords.size >= 70)
    }

    @Test
    fun grammarAndKanjiCurriculum_coverAllJlptLevelsN5toN1() {
        val grammarLevels = GrammarCurriculum.allLessons.map { it.jlptLevel }.toSet()
        val kanjiLevels = KanjiCurriculum.allKanji.map { it.jlptLevel }.toSet()
        assertEquals(JlptLevel.entries.toSet(), grammarLevels)
        assertEquals(JlptLevel.entries.toSet(), kanjiLevels)
        assertTrue(GrammarCurriculum.allLessons.all {
            it.hindiExplanation.isNotBlank() &&
                it.examples.isNotEmpty() &&
                it.commonMistakesHindi.isNotEmpty() &&
                it.exercises.isNotEmpty()
        })
    }

    @Test
    fun adventureWorldsAndJlptMocks_areComplete() {
        assertEquals(8, PracticeCurriculum.adventureWorlds.size)
        assertTrue(PracticeCurriculum.adventureWorlds.all { it.bossQuestions.isNotEmpty() })
        JlptLevel.entries.forEach { level ->
            assertTrue(
                "Missing JLPT mock questions for $level",
                PracticeCurriculum.jlptMockQuestions[level].orEmpty().isNotEmpty()
            )
        }
    }

    @Test
    fun rewardedAdManager_neverCreditsCoinsWhenOfflineOrWithoutActivity() {
        val manager = RewardedAdManager()
        var earnedCalled = false
        var lastStatus: RewardedAdStatus = RewardedAdStatus.Idle

        manager.watchRewardedAdExplicitly(
            activity = null,
            isOnline = false,
            childDirected = true,
            onStatusChanged = { lastStatus = it },
            onVerifiedRewardEarned = { earnedCalled = true }
        )

        assertFalse(earnedCalled)
        assertTrue(lastStatus is RewardedAdStatus.Unavailable)
    }

    @Test
    fun ageVerification_detectsMinorsAdultsAndInvalidDates() {
        val refCal = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
            set(2026, Calendar.JUNE, 15, 0, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val minorCal = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
            set(2012, Calendar.MARCH, 10, 0, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val adultCal = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
            set(1998, Calendar.AUGUST, 20, 0, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val futureCal = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
            set(2030, Calendar.JANUARY, 1, 0, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }

        val minorResult = AgeVerificationHelper.evaluateDobMillis(minorCal.timeInMillis, refCal.timeInMillis)
        assertTrue(minorResult.valid)
        assertTrue(minorResult.minorAccount)
        assertEquals(14, minorResult.ageYears)
        assertEquals("2012-03-10", minorResult.isoDob)

        val adultResult = AgeVerificationHelper.evaluateDobMillis(adultCal.timeInMillis, refCal.timeInMillis)
        assertTrue(adultResult.valid)
        assertFalse(adultResult.minorAccount)
        assertEquals(27, adultResult.ageYears)

        val futureResult = AgeVerificationHelper.evaluateDobMillis(futureCal.timeInMillis, refCal.timeInMillis)
        assertFalse(futureResult.valid)
    }

    @Test
    fun contentModerationFilter_blocksSpamProfanityAndMinorLinks() {
        assertTrue(ContentModerationFilter.validateCommunityName("JLPT N5 Hindi Study Club").allowed)
        assertFalse(ContentModerationFilter.validateCommunityName("ab").allowed)
        assertFalse(ContentModerationFilter.validateCommunityName("Join https://spam.link").allowed)

        assertTrue(ContentModerationFilter.validateTextMessage("こんにちは！आज हीरागाना पढ़ते हैं 🌸").allowed)
        assertFalse(ContentModerationFilter.validateTextMessage("This is a scam message").allowed)
        assertFalse(ContentModerationFilter.validateTextMessage("aaaaaaaaaaaaaaa").allowed)
        assertFalse(
            ContentModerationFilter.validateTextMessage(
                text = "Hello",
                recentMessages = listOf("Hello", "hello")
            ).allowed
        )
        assertFalse(
            ContentModerationFilter.validateTextMessage(
                text = "Check https://example.com",
                isMinor = true
            ).allowed
        )

        val code = ContentModerationFilter.generateInviteCode()
        assertEquals(8, code.length)
        assertTrue(code.all { it in 'A'..'Z' || it in '2'..'9' })
    }
}
