package com.example.ui.viewmodel

import android.app.Activity
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.ads.RewardedAdManager
import com.example.data.ads.RewardedAdStatus
import com.example.data.local.AppPreferences
import com.example.data.local.DownloadedPackEntity
import com.example.data.local.NetworkMonitor
import com.example.data.local.UserPreferencesStore
import com.example.data.model.CoinTransactionDoc
import com.example.data.model.CourseUnitLesson
import com.example.data.model.JapaneseExperienceLevel
import com.example.data.model.JlptLevel
import com.example.data.model.LeaderboardEntryDoc
import com.example.data.model.LessonCategory
import com.example.data.model.LessonProgressDoc
import com.example.data.model.MissionDefinition
import com.example.data.model.MissionProgressDoc
import com.example.data.model.SavedWordDoc
import com.example.data.model.UserProfile
import com.example.data.repository.LearningRepository
import com.example.data.speech.JapaneseSpeechEngine
import com.example.data.speech.SpeechStatus
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface DataState<out T> {
    data object Loading : DataState<Nothing>
    data class Success<T>(val data: T) : DataState<T>
    data class Error(val message: String) : DataState<Nothing>
}

data class PendingCoinUnlock(
    val lessonId: String,
    val title: String,
    val category: LessonCategory,
    val jlptLevel: JlptLevel,
    val coinCost: Int,
    val onUnlocked: () -> Unit
)

class MainViewModel(
    val userId: String,
    private val repository: LearningRepository,
    private val preferencesStore: UserPreferencesStore,
    private val networkMonitor: NetworkMonitor,
    val speechEngine: JapaneseSpeechEngine,
    private val rewardedAdManager: RewardedAdManager
) : ViewModel() {

    val isOnline: StateFlow<Boolean> = networkMonitor.isOnlineFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000L),
        initialValue = networkMonitor.isCurrentlyOnline()
    )

    val preferences: StateFlow<AppPreferences> = preferencesStore.preferences.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000L),
        initialValue = AppPreferences()
    )

    val speechStatus: StateFlow<SpeechStatus> = speechEngine.status

    val downloadedPacks: StateFlow<List<DownloadedPackEntity>> =
        repository.observeDownloadedPacks().stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = emptyList()
        )

    val pendingSyncCount: StateFlow<Int> =
        repository.observePendingSyncCount(userId).stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = 0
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
            val root = firestoreError ?: error
            emit(DataState.Error(root.message ?: fallbackError))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = initial
        )

    val profileState: StateFlow<DataState<UserProfile?>> =
        repository.observeUserProfile(userId)
            .toSafeStateFlow(fallbackError = "Failed to load learner profile")

    val lessonsState: StateFlow<DataState<List<LessonProgressDoc>>> =
        repository.observeLessonProgress(userId)
            .toSafeStateFlow(fallbackError = "Failed to load lesson progress")

    val transactionsState: StateFlow<DataState<List<CoinTransactionDoc>>> =
        repository.observeCoinTransactions(userId)
            .toSafeStateFlow(fallbackError = "Failed to load coin history")

    val savedWordsState: StateFlow<DataState<List<SavedWordDoc>>> =
        repository.observeSavedWords(userId)
            .toSafeStateFlow(fallbackError = "Failed to load saved words")

    val missionsState: StateFlow<DataState<List<MissionProgressDoc>>> =
        repository.observeMissions(userId)
            .toSafeStateFlow(fallbackError = "Failed to load missions")

    val leaderboardState: StateFlow<DataState<List<LeaderboardEntryDoc>>> =
        repository.observeLeaderboard()
            .toSafeStateFlow(fallbackError = "Failed to load leaderboard")

    private val _adStatus = MutableStateFlow<RewardedAdStatus>(RewardedAdStatus.Idle)
    val adStatus: StateFlow<RewardedAdStatus> = _adStatus.asStateFlow()

    private val _pendingUnlock = MutableStateFlow<PendingCoinUnlock?>(null)
    val pendingUnlock: StateFlow<PendingCoinUnlock?> = _pendingUnlock.asStateFlow()

    private val _statusBanner = MutableStateFlow<String?>(null)
    val statusBanner: StateFlow<String?> = _statusBanner.asStateFlow()

    private val _coinCelebrationTrigger = MutableStateFlow(0)
    val coinCelebrationTrigger: StateFlow<Int> = _coinCelebrationTrigger.asStateFlow()

    private val _isDeletingAccount = MutableStateFlow(false)
    val isDeletingAccount: StateFlow<Boolean> = _isDeletingAccount.asStateFlow()

    private val _isSavingOnboarding = MutableStateFlow(false)
    val isSavingOnboarding: StateFlow<Boolean> = _isSavingOnboarding.asStateFlow()

    private val _onboardingError = MutableStateFlow<String?>(null)
    val onboardingError: StateFlow<String?> = _onboardingError.asStateFlow()

    init {
        viewModelScope.launch {
            repository.ensureDefaultOfflinePacksSeeded()
        }
        viewModelScope.launch {
            profileState.collect { state ->
                val profile = (state as? DataState.Success)?.data ?: return@collect
                if (profile.minorAccount) {
                    preferencesStore.setChildDirectedAds(true)
                    rewardedAdManager.applySafetyConfiguration(true)
                }
            }
        }
        viewModelScope.launch {
            preferencesStore.preferences.collect { prefs ->
                speechEngine.setPlaybackSpeed(prefs.ttsSpeed)
            }
        }
        viewModelScope.launch {
            networkMonitor.isOnlineFlow.collect { online ->
                if (online) {
                    val flushed = repository.flushPendingSyncActions()
                    if (flushed > 0) {
                        _statusBanner.value = "Synced $flushed offline study records to cloud."
                    }
                }
            }
        }
    }

    fun completeProfileOnboarding(
        displayName: String,
        dobIso: String,
        birthYear: Int,
        minorAccount: Boolean,
        learningLanguage: String,
        experienceLevel: JapaneseExperienceLevel,
        dailyGoalMinutes: Int
    ) {
        viewModelScope.launch {
            _isSavingOnboarding.value = true
            _onboardingError.value = null
            val res = repository.completeProfileOnboarding(
                displayName = displayName,
                dobIso = dobIso,
                birthYear = birthYear,
                minorAccount = minorAccount,
                learningLanguage = learningLanguage,
                experienceLevel = experienceLevel,
                dailyGoalMinutes = dailyGoalMinutes
            )
            _isSavingOnboarding.value = false
            res.onSuccess {
                preferencesStore.setDailyGoalMinutes(dailyGoalMinutes)
                if (minorAccount) {
                    preferencesStore.setChildDirectedAds(true)
                    rewardedAdManager.applySafetyConfiguration(true)
                }
                _statusBanner.value = "Welcome to Japanese Master AI, ${it.displayName}!"
            }.onFailure { err ->
                _onboardingError.value = err.message ?: "Could not save profile. Please check your connection and try again."
            }
        }
    }

    fun clearStatusBanner() {
        _statusBanner.value = null
    }

    fun resetAdStatus() {
        _adStatus.value = RewardedAdStatus.Idle
    }

    fun showMessage(message: String) {
        _statusBanner.value = message
    }

    fun currentProfile(): UserProfile =
        (profileState.value as? DataState.Success)?.data ?: UserProfile(userId = userId)

    fun currentLessonsMap(): Map<String, LessonProgressDoc> =
        ((lessonsState.value as? DataState.Success)?.data ?: emptyList()).associateBy { it.lessonId }

    fun isLessonUnlocked(lessonId: String, coinCost: Int): Boolean {
        if (coinCost <= 0) return true
        return currentLessonsMap()[lessonId]?.unlocked == true
    }

    fun requestUnlockWithConfirmation(
        lesson: CourseUnitLesson,
        onUnlocked: () -> Unit
    ) {
        if (isLessonUnlocked(lesson.id, lesson.coinCost)) {
            onUnlocked()
            return
        }
        _pendingUnlock.value = PendingCoinUnlock(
            lessonId = lesson.id,
            title = lesson.title,
            category = lesson.category,
            jlptLevel = lesson.jlptLevel,
            coinCost = lesson.coinCost,
            onUnlocked = onUnlocked
        )
    }

    fun requestGenericUnlock(
        lessonId: String,
        title: String,
        category: LessonCategory,
        jlptLevel: JlptLevel,
        coinCost: Int,
        onUnlocked: () -> Unit
    ) {
        if (isLessonUnlocked(lessonId, coinCost)) {
            onUnlocked()
            return
        }
        _pendingUnlock.value = PendingCoinUnlock(
            lessonId = lessonId,
            title = title,
            category = category,
            jlptLevel = jlptLevel,
            coinCost = coinCost,
            onUnlocked = onUnlocked
        )
    }

    fun dismissUnlockDialog() {
        _pendingUnlock.value = null
    }

    fun confirmUnlockPendingLesson() {
        val pending = _pendingUnlock.value ?: return
        _pendingUnlock.value = null
        viewModelScope.launch {
            val result = repository.unlockLessonWithCoins(
                lessonId = pending.lessonId,
                category = pending.category,
                jlptLevel = pending.jlptLevel,
                coinCost = pending.coinCost,
                lessonTitle = pending.title
            )
            result.onSuccess { remaining ->
                _statusBanner.value = "Unlocked ${pending.title}! Remaining balance: $remaining Sakura Coins."
                pending.onUnlocked()
            }.onFailure { err ->
                _statusBanner.value = err.message ?: "Could not unlock lesson. Check Sakura Coin balance."
            }
        }
    }

    fun completeLesson(
        lessonId: String,
        category: LessonCategory,
        jlptLevel: JlptLevel,
        scorePercent: Int,
        xpReward: Int,
        coinBonus: Int = 5
    ) {
        viewModelScope.launch {
            val res = repository.completeLessonWithRewards(
                lessonId = lessonId,
                category = category,
                jlptLevel = jlptLevel,
                scorePercent = scorePercent,
                xpReward = xpReward,
                coinBonus = coinBonus
            )
            res.onSuccess { newlyRewarded ->
                if (newlyRewarded) {
                    _coinCelebrationTrigger.value += 1
                    _statusBanner.value = "シャバシ! Lesson complete: +$xpReward XP & +$coinBonus Sakura Coins!"
                } else if (scorePercent >= 60) {
                    _statusBanner.value = "Practice complete ($scorePercent%)! (XP already claimed earlier for this lesson.)"
                } else {
                    _statusBanner.value = "Score: $scorePercent%. Score 60%+ to earn XP & Sakura Coins!"
                }
            }.onFailure {
                _statusBanner.value = "Saved locally offline ($scorePercent%). Will sync automatically when online."
            }
        }
    }

    /**
     * Strictly user-initiated Rewarded Ad trigger.
     * ONLY called from the Reward Center's "Watch Ad & Earn 10 Sakura Coins" button.
     */
    fun onExplicitWatchRewardedAdClicked(activity: Activity?) {
        val profile = currentProfile()
        val childDirected = profile.childDirectedAds || preferences.value.childDirectedAds
        rewardedAdManager.watchRewardedAdExplicitly(
            activity = activity,
            isOnline = isOnline.value,
            childDirected = childDirected,
            onStatusChanged = { status -> _adStatus.value = status },
            onVerifiedRewardEarned = { nonce ->
                viewModelScope.launch {
                    repository.creditVerifiedAdReward(nonce)
                        .onSuccess { balance ->
                            _coinCelebrationTrigger.value += 1
                            _statusBanner.value = "+10 Sakura Coins credited! Balance: $balance"
                        }
                        .onFailure { err ->
                            _statusBanner.value = err.message ?: "Could not sync ad reward to server."
                        }
                }
            }
        )
    }

    fun claimDailySakuraReward() {
        viewModelScope.launch {
            repository.claimDailyReward()
                .onSuccess { balance ->
                    _coinCelebrationTrigger.value += 1
                    _statusBanner.value = "Daily Reward claimed! +10 Sakura Coins (Balance: $balance)"
                }
                .onFailure { err ->
                    _statusBanner.value = err.message ?: "Already claimed today's reward."
                }
        }
    }

    fun claimMission(mission: MissionDefinition) {
        viewModelScope.launch {
            repository.claimMissionReward(
                missionId = mission.id,
                period = mission.period,
                target = mission.target,
                xpReward = mission.xpReward,
                coinReward = mission.coinReward
            ).onSuccess {
                _coinCelebrationTrigger.value += 1
                _statusBanner.value = "Mission claimed: +${mission.xpReward} XP & +${mission.coinReward} Sakura Coins!"
            }.onFailure { err ->
                _statusBanner.value = err.message ?: "Mission could not be claimed."
            }
        }
    }

    fun toggleFavoriteWord(wordId: String, currentFav: Boolean) {
        viewModelScope.launch {
            repository.toggleFavoriteWord(wordId, currentFav)
                .onFailure { _statusBanner.value = "Could not update favorite right now." }
        }
    }

    fun recordWordReview(wordId: String, remembered: Boolean) {
        viewModelScope.launch {
            repository.recordWordReview(wordId, remembered)
        }
    }

    fun setPackDownloaded(packId: String, download: Boolean) {
        viewModelScope.launch {
            if (download && !isOnline.value) {
                _statusBanner.value = "Connect to the internet to download additional course packs."
                return@launch
            }
            repository.setPackDownloaded(packId, download)
            _statusBanner.value = if (download) {
                "Course pack downloaded for offline study!"
            } else {
                "Removed pack from offline storage."
            }
        }
    }

    fun triggerManualSync() {
        viewModelScope.launch {
            if (!isOnline.value) {
                _statusBanner.value = "You are offline. Changes are saved locally and will sync when internet returns."
                return@launch
            }
            val synced = repository.flushPendingSyncActions()
            _statusBanner.value = if (synced > 0) {
                "Synchronized $synced pending items to cloud."
            } else {
                "All progress is up to date with cloud."
            }
        }
    }

    fun updateJlptLevel(level: JlptLevel) {
        viewModelScope.launch {
            repository.updateProfileSettings(jlptLevel = level)
                .onSuccess { _statusBanner.value = "JLPT target updated to ${level.label}" }
        }
    }

    fun updateDisplayName(name: String) {
        viewModelScope.launch {
            repository.updateProfileSettings(displayName = name)
                .onSuccess { _statusBanner.value = "Profile name updated!" }
        }
    }

    fun updateDailyGoal(minutes: Int) {
        viewModelScope.launch {
            preferencesStore.setDailyGoalMinutes(minutes)
            repository.updateProfileSettings(dailyGoalMinutes = minutes)
        }
    }

    fun setTtsSpeed(speed: Float) {
        viewModelScope.launch { preferencesStore.setTtsSpeed(speed) }
    }

    fun setShowRomaji(show: Boolean) {
        viewModelScope.launch { preferencesStore.setShowRomaji(show) }
    }

    fun setShowHindiHints(show: Boolean) {
        viewModelScope.launch { preferencesStore.setShowHindiHints(show) }
    }

    fun setDarkMode(enabled: Boolean) {
        viewModelScope.launch { preferencesStore.setDarkMode(enabled) }
    }

    fun setChildDirectedAds(enabled: Boolean) {
        viewModelScope.launch {
            if (currentProfile().minorAccount && !enabled) {
                preferencesStore.setChildDirectedAds(true)
                rewardedAdManager.applySafetyConfiguration(true)
                _statusBanner.value = "Youth Safe Mode keeps child-directed non-personalized ads enabled."
                return@launch
            }
            preferencesStore.setChildDirectedAds(enabled)
            rewardedAdManager.applySafetyConfiguration(enabled)
            repository.updateProfileSettings(childDirectedAds = enabled)
            _statusBanner.value = if (enabled) {
                "Child-directed non-personalized ad safety enabled."
            } else {
                "Standard age-appropriate ad settings active."
            }
        }
    }

    fun setNotifyCommunityMessages(enabled: Boolean) {
        viewModelScope.launch { preferencesStore.setNotifyCommunityMessages(enabled) }
    }

    fun setNotifyCommunityInvites(enabled: Boolean) {
        viewModelScope.launch { preferencesStore.setNotifyCommunityInvites(enabled) }
    }

    fun setNotifyJoinApprovals(enabled: Boolean) {
        viewModelScope.launch { preferencesStore.setNotifyJoinApprovals(enabled) }
    }

    fun setNotifyAnnouncements(enabled: Boolean) {
        viewModelScope.launch { preferencesStore.setNotifyAnnouncements(enabled) }
    }

    fun acceptAdPrivacyConsent() {
        viewModelScope.launch {
            preferencesStore.setAdConsent(true)
            repository.updateProfileSettings(adConsentGiven = true)
        }
    }

    fun deleteAccount(onDeleted: () -> Unit) {
        viewModelScope.launch {
            _isDeletingAccount.value = true
            val res = repository.deleteAccountAndData()
            _isDeletingAccount.value = false
            res.onSuccess {
                onDeleted()
            }.onFailure { err ->
                _statusBanner.value = err.message
                    ?: "Re-sign in recently with Google before deleting your account."
            }
        }
    }

    override fun onCleared() {
        speechEngine.release()
        super.onCleared()
    }
}
