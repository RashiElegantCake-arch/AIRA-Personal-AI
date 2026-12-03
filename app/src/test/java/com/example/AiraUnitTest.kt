package com.example

import com.example.data.ai.PlaceholderGeminiBackendConfig
import com.example.data.ai.SinhalaLanguageDetector
import com.example.domain.model.AppLanguage
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AiraUnitTest {

    @Test
    fun `sinhala detector identifies sinhala script and english text`() {
        assertTrue(SinhalaLanguageDetector.containsSinhala("ආයුබෝවන් AIRA"))
        assertTrue(SinhalaLanguageDetector.containsSinhala("මතක තියාගන්න"))
        assertFalse(SinhalaLanguageDetector.containsSinhala("Hello AIRA"))
    }

    @Test
    fun `language resolver prioritizes sinhala input regardless of default preference`() {
        assertEquals(
            "si",
            SinhalaLanguageDetector.resolveReplyLanguage("කොහොමද AIRA", AppLanguage.ENGLISH)
        )
        assertEquals(
            "si",
            SinhalaLanguageDetector.resolveReplyLanguage("Hello", AppLanguage.SINHALA)
        )
        assertEquals(
            "en",
            SinhalaLanguageDetector.resolveReplyLanguage("Hello", AppLanguage.BILINGUAL)
        )
    }

    @Test
    fun `app language mapping resolves all modes`() {
        assertEquals(AppLanguage.ENGLISH, AppLanguage.fromCode("en"))
        assertEquals(AppLanguage.SINHALA, AppLanguage.fromCode("si"))
        assertEquals(AppLanguage.BILINGUAL, AppLanguage.fromCode("bilingual"))
        assertEquals(AppLanguage.BILINGUAL, AppLanguage.fromCode(null))
    }

    @Test
    fun `placeholder backend config contains no secrets`() {
        val config = PlaceholderGeminiBackendConfig()
        assertFalse(config.usesFirebaseAiLogic)
        assertTrue(config.supportsSinhalaAndEnglish)
        assertTrue(config.endpointUrl.startsWith("https://"))
    }
}
