package com.example.data.local

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "japanese_master_prefs")

data class AppPreferences(
    val ttsSpeed: Float = 0.85f,
    val showRomaji: Boolean = true,
    val showHindiHints: Boolean = true,
    val darkMode: Boolean = false,
    val dailyGoalMinutes: Int = 15,
    val childDirectedAds: Boolean = false,
    val adPrivacyConsentAccepted: Boolean = false,
    val notifyCommunityMessages: Boolean = true,
    val notifyCommunityInvites: Boolean = true,
    val notifyJoinApprovals: Boolean = true,
    val notifyAnnouncements: Boolean = true
)

class UserPreferencesStore(private val context: Context) {
    private object Keys {
        val TTS_SPEED = floatPreferencesKey("tts_speed")
        val SHOW_ROMAJI = booleanPreferencesKey("show_romaji")
        val SHOW_HINDI_HINTS = booleanPreferencesKey("show_hindi_hints")
        val DARK_MODE = booleanPreferencesKey("dark_mode")
        val DAILY_GOAL_MINUTES = intPreferencesKey("daily_goal_minutes")
        val CHILD_DIRECTED_ADS = booleanPreferencesKey("child_directed_ads")
        val AD_CONSENT = booleanPreferencesKey("ad_privacy_consent")
        val NOTIFY_MESSAGES = booleanPreferencesKey("notify_community_messages")
        val NOTIFY_INVITES = booleanPreferencesKey("notify_community_invites")
        val NOTIFY_APPROVALS = booleanPreferencesKey("notify_join_approvals")
        val NOTIFY_ANNOUNCEMENTS = booleanPreferencesKey("notify_announcements")
    }

    val preferences: Flow<AppPreferences> = context.dataStore.data.map { prefs ->
        AppPreferences(
            ttsSpeed = prefs[Keys.TTS_SPEED] ?: 0.85f,
            showRomaji = prefs[Keys.SHOW_ROMAJI] ?: true,
            showHindiHints = prefs[Keys.SHOW_HINDI_HINTS] ?: true,
            darkMode = prefs[Keys.DARK_MODE] ?: false,
            dailyGoalMinutes = prefs[Keys.DAILY_GOAL_MINUTES] ?: 15,
            childDirectedAds = prefs[Keys.CHILD_DIRECTED_ADS] ?: false,
            adPrivacyConsentAccepted = prefs[Keys.AD_CONSENT] ?: false,
            notifyCommunityMessages = prefs[Keys.NOTIFY_MESSAGES] ?: true,
            notifyCommunityInvites = prefs[Keys.NOTIFY_INVITES] ?: true,
            notifyJoinApprovals = prefs[Keys.NOTIFY_APPROVALS] ?: true,
            notifyAnnouncements = prefs[Keys.NOTIFY_ANNOUNCEMENTS] ?: true
        )
    }

    suspend fun setTtsSpeed(speed: Float) {
        context.dataStore.edit { it[Keys.TTS_SPEED] = speed.coerceIn(0.5f, 1.3f) }
    }

    suspend fun setShowRomaji(show: Boolean) {
        context.dataStore.edit { it[Keys.SHOW_ROMAJI] = show }
    }

    suspend fun setShowHindiHints(show: Boolean) {
        context.dataStore.edit { it[Keys.SHOW_HINDI_HINTS] = show }
    }

    suspend fun setDarkMode(enabled: Boolean) {
        context.dataStore.edit { it[Keys.DARK_MODE] = enabled }
    }

    suspend fun setDailyGoalMinutes(minutes: Int) {
        context.dataStore.edit { it[Keys.DAILY_GOAL_MINUTES] = minutes.coerceIn(5, 120) }
    }

    suspend fun setChildDirectedAds(enabled: Boolean) {
        context.dataStore.edit { it[Keys.CHILD_DIRECTED_ADS] = enabled }
    }

    suspend fun setAdConsent(accepted: Boolean) {
        context.dataStore.edit { it[Keys.AD_CONSENT] = accepted }
    }

    suspend fun setNotifyCommunityMessages(enabled: Boolean) {
        context.dataStore.edit { it[Keys.NOTIFY_MESSAGES] = enabled }
    }

    suspend fun setNotifyCommunityInvites(enabled: Boolean) {
        context.dataStore.edit { it[Keys.NOTIFY_INVITES] = enabled }
    }

    suspend fun setNotifyJoinApprovals(enabled: Boolean) {
        context.dataStore.edit { it[Keys.NOTIFY_APPROVALS] = enabled }
    }

    suspend fun setNotifyAnnouncements(enabled: Boolean) {
        context.dataStore.edit { it[Keys.NOTIFY_ANNOUNCEMENTS] = enabled }
    }
}
