package com.example.data.ai

/**
 * Placeholder backend configuration for future Gemini API integration.
 * Never store API keys or secrets in client source files or APK assets.
 */
data class PlaceholderGeminiBackendConfig(
    val endpointUrl: String = "https://placeholder.aira.local/v1/gemini-proxy",
    val targetModelId: String = "gemini-3.8-flash",
    val timeoutMillis: Long = 30_000L,
    val supportsSinhalaAndEnglish: Boolean = true,
    val usesFirebaseAiLogic: Boolean = false
)
