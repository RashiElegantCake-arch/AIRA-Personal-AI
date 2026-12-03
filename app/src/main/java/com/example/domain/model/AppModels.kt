package com.example.domain.model

enum class AppLanguage(
    val code: String,
    val speechLocaleTag: String,
    val displayName: String,
    val nativeLabel: String
) {
    ENGLISH(
        code = "en",
        speechLocaleTag = "en-US",
        displayName = "English",
        nativeLabel = "English"
    ),
    SINHALA(
        code = "si",
        speechLocaleTag = "si-LK",
        displayName = "Sinhala",
        nativeLabel = "සිංහල"
    ),
    BILINGUAL(
        code = "bilingual",
        speechLocaleTag = "si-LK",
        displayName = "Sinhala + English",
        nativeLabel = "සිංහල / EN"
    );

    companion object {
        fun fromCode(code: String?): AppLanguage =
            entries.firstOrNull { it.code == code } ?: BILINGUAL
    }
}

enum class ConnectionMode {
    ONLINE_READY,
    OFFLINE_NO_NETWORK,
    OFFLINE_MANUAL
}

data class UserProfile(
    val name: String = "Friend",
    val bio: String = "Personal Companion User",
    val preferredLanguage: AppLanguage = AppLanguage.BILINGUAL,
    val autoSpeakReplies: Boolean = true,
    val forceOfflineMode: Boolean = false,
    val speechRate: Float = 1.0f,
    val onboardingCompleted: Boolean = false,
    val reminderNotificationsEnabled: Boolean = false,
    val backendEndpoint: String = DEFAULT_CLOUDFLARE_BACKEND_URL
) {
    companion object {
        const val DEFAULT_CLOUDFLARE_BACKEND_URL = "https://aira-ai-backend.virajchathuranga851.workers.dev"
    }
}
