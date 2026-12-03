package com.example.data.ai

import com.example.domain.model.AppLanguage

object SinhalaLanguageDetector {
    private val sinhalaRegex = Regex("[\\u0D80-\\u0DFF]")

    fun containsSinhala(text: String): Boolean = sinhalaRegex.containsMatchIn(text)

    fun resolveReplyLanguage(prompt: String, preferred: AppLanguage): String {
        return when {
            containsSinhala(prompt) -> "si"
            preferred == AppLanguage.SINHALA -> "si"
            preferred == AppLanguage.ENGLISH -> "en"
            else -> "en"
        }
    }
}
