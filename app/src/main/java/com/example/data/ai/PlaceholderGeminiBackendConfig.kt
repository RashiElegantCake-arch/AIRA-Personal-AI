package com.example.data.ai

import com.example.domain.model.UserProfile

/**
 * Backend configuration for AIRA's Cloudflare Workers AI proxy.
 * Never store API keys or secrets in client source files or APK assets.
 */
data class PlaceholderGeminiBackendConfig(
    val endpointUrl: String = UserProfile.DEFAULT_CLOUDFLARE_BACKEND_URL,
    val targetModelId: String = "Cloudflare Worker AI",
    val timeoutMillis: Long = 35_000L,
    val supportsSinhalaAndEnglish: Boolean = true,
    val usesFirebaseAiLogic: Boolean = false
)
