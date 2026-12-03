package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.domain.model.AppLanguage
import com.example.domain.model.UserProfile
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.airaDataStore: DataStore<Preferences> by preferencesDataStore(name = "aira_prefs")

class UserPreferencesRepository(private val context: Context) {

    private object Keys {
        val USER_NAME = stringPreferencesKey("user_name")
        val USER_BIO = stringPreferencesKey("user_bio")
        val LANGUAGE_CODE = stringPreferencesKey("language_code")
        val AUTO_SPEAK = booleanPreferencesKey("auto_speak")
        val FORCE_OFFLINE = booleanPreferencesKey("force_offline")
        val SPEECH_RATE = floatPreferencesKey("speech_rate")
        val ONBOARDING_COMPLETED = booleanPreferencesKey("onboarding_completed")
        val REMINDER_NOTIFICATIONS = booleanPreferencesKey("reminder_notifications")
        val BACKEND_ENDPOINT = stringPreferencesKey("backend_endpoint")
    }

    val userProfile: Flow<UserProfile> = context.airaDataStore.data.map { prefs ->
        UserProfile(
            name = prefs[Keys.USER_NAME] ?: "Friend",
            bio = prefs[Keys.USER_BIO] ?: "Exploring with AIRA",
            preferredLanguage = AppLanguage.fromCode(prefs[Keys.LANGUAGE_CODE]),
            autoSpeakReplies = prefs[Keys.AUTO_SPEAK] ?: true,
            forceOfflineMode = prefs[Keys.FORCE_OFFLINE] ?: false,
            speechRate = prefs[Keys.SPEECH_RATE] ?: 1.0f,
            onboardingCompleted = prefs[Keys.ONBOARDING_COMPLETED] ?: false,
            reminderNotificationsEnabled = prefs[Keys.REMINDER_NOTIFICATIONS] ?: false,
            backendEndpoint = prefs[Keys.BACKEND_ENDPOINT]
                ?.takeIf { it.isNotBlank() && !it.contains("placeholder.aira.local") }
                ?: UserProfile.DEFAULT_CLOUDFLARE_BACKEND_URL
        )
    }

    suspend fun completeOnboarding(name: String, language: AppLanguage) {
        context.airaDataStore.edit { prefs ->
            prefs[Keys.USER_NAME] = name.trim().ifEmpty { "Friend" }
            prefs[Keys.LANGUAGE_CODE] = language.code
            prefs[Keys.ONBOARDING_COMPLETED] = true
        }
    }

    suspend fun updateProfile(name: String, bio: String) {
        context.airaDataStore.edit { prefs ->
            prefs[Keys.USER_NAME] = name.trim().ifEmpty { "Friend" }
            prefs[Keys.USER_BIO] = bio.trim().ifEmpty { "Exploring with AIRA" }
        }
    }

    suspend fun setLanguage(language: AppLanguage) {
        context.airaDataStore.edit { prefs ->
            prefs[Keys.LANGUAGE_CODE] = language.code
        }
    }

    suspend fun setAutoSpeak(enabled: Boolean) {
        context.airaDataStore.edit { prefs ->
            prefs[Keys.AUTO_SPEAK] = enabled
        }
    }

    suspend fun setForceOfflineMode(enabled: Boolean) {
        context.airaDataStore.edit { prefs ->
            prefs[Keys.FORCE_OFFLINE] = enabled
        }
    }

    suspend fun setSpeechRate(rate: Float) {
        context.airaDataStore.edit { prefs ->
            prefs[Keys.SPEECH_RATE] = rate.coerceIn(0.6f, 1.5f)
        }
    }

    suspend fun setReminderNotifications(enabled: Boolean) {
        context.airaDataStore.edit { prefs ->
            prefs[Keys.REMINDER_NOTIFICATIONS] = enabled
        }
    }

    suspend fun setBackendEndpoint(endpoint: String) {
        context.airaDataStore.edit { prefs ->
            prefs[Keys.BACKEND_ENDPOINT] = endpoint.trim().ifEmpty {
                UserProfile.DEFAULT_CLOUDFLARE_BACKEND_URL
            }
        }
    }

    suspend fun resetOnboarding() {
        context.airaDataStore.edit { prefs ->
            prefs[Keys.ONBOARDING_COMPLETED] = false
        }
    }
}
