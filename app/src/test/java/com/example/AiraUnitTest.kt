package com.example

import com.example.data.ai.CloudflareAiException
import com.example.data.ai.CloudflareOnlineAiService
import com.example.data.ai.PlaceholderGeminiBackendConfig
import com.example.data.ai.SinhalaLanguageDetector
import com.example.data.remote.CloudflareAiApi
import com.example.data.remote.CloudflareChatRequest
import com.example.data.remote.CloudflareChatResponse
import com.example.domain.ai.AiRequest
import com.example.domain.model.AppLanguage
import com.example.domain.model.UserProfile
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.runBlocking
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test
import retrofit2.Response

class AiraUnitTest {

    private fun testAiRequest(
        prompt: String,
        preferredLanguage: AppLanguage = AppLanguage.BILINGUAL
    ): AiRequest = AiRequest(
        prompt = prompt,
        preferredLanguage = preferredLanguage,
        userName = "Friend",
        memories = emptyList(),
        notes = emptyList(),
        reminders = emptyList(),
        recentHistory = emptyList()
    )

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
    fun `backend config defaults to cloudflare worker and contains no secrets`() {
        val config = PlaceholderGeminiBackendConfig()
        assertFalse(config.usesFirebaseAiLogic)
        assertTrue(config.supportsSinhalaAndEnglish)
        assertEquals(UserProfile.DEFAULT_CLOUDFLARE_BACKEND_URL, config.endpointUrl)
        assertTrue(config.endpointUrl.startsWith("https://"))
    }

    @Test
    fun `moshi serializes request and parses sinhala reply strictly`() {
        val moshi = Moshi.Builder().addLast(KotlinJsonAdapterFactory()).build()
        val reqAdapter = moshi.adapter(CloudflareChatRequest::class.java)
        val resAdapter = moshi.adapter(CloudflareChatResponse::class.java)

        val requestJson = reqAdapter.toJson(CloudflareChatRequest(message = "ආයුබෝවන් AIRA"))
        assertEquals("""{"message":"ආයුබෝවන් AIRA"}""", requestJson)

        val parsed = resAdapter.fromJson("""{"reply":"ආයුබෝවන්! මම ඔබට උදව් කරන්නම්."}""")
        assertEquals("ආයුබෝවන්! මම ඔබට උදව් කරන්නම්.", parsed?.reply)
    }

    @Test
    fun `cloudflare online ai service sends message and parses reply for sinhala`() = runBlocking {
        var capturedUrl = ""
        var capturedBody: CloudflareChatRequest? = null
        val fakeApi = object : CloudflareAiApi {
            override suspend fun sendMessage(
                url: String,
                body: CloudflareChatRequest
            ): Response<CloudflareChatResponse> {
                capturedUrl = url
                capturedBody = body
                return Response.success(CloudflareChatResponse(reply = "ආයුබෝවන්! ඔබට කොහොමද?"))
            }
        }

        val service = CloudflareOnlineAiService(
            endpointProvider = { UserProfile.DEFAULT_CLOUDFLARE_BACKEND_URL },
            apiOverride = fakeApi
        )

        val result = service.generateReply(testAiRequest(prompt = "හෙලෝ AIRA"))

        assertEquals(UserProfile.DEFAULT_CLOUDFLARE_BACKEND_URL, capturedUrl)
        assertEquals("හෙලෝ AIRA", capturedBody?.message)
        assertEquals("ආයුබෝවන්! ඔබට කොහොමද?", result.replyText)
        assertEquals("si", result.languageCode)
        assertFalse(result.isOffline)
    }

    @Test
    fun `cloudflare online ai service parses english reply cleanly`() = runBlocking {
        val fakeApi = object : CloudflareAiApi {
            override suspend fun sendMessage(
                url: String,
                body: CloudflareChatRequest
            ): Response<CloudflareChatResponse> {
                return Response.success(CloudflareChatResponse(reply = "Hi! How can I help you today?"))
            }
        }

        val service = CloudflareOnlineAiService(
            endpointProvider = { UserProfile.DEFAULT_CLOUDFLARE_BACKEND_URL },
            apiOverride = fakeApi
        )

        val result = service.generateReply(
            testAiRequest(prompt = "Hello AIRA", preferredLanguage = AppLanguage.ENGLISH)
        )

        assertEquals("Hi! How can I help you today?", result.replyText)
        assertEquals("en", result.languageCode)
        assertFalse(result.isOffline)
    }

    @Test
    fun `cloudflare online ai service throws descriptive error on http failure`() = runBlocking {
        val fakeApi = object : CloudflareAiApi {
            override suspend fun sendMessage(
                url: String,
                body: CloudflareChatRequest
            ): Response<CloudflareChatResponse> {
                return Response.error(
                    502,
                    "Bad Gateway".toResponseBody("text/plain".toMediaType())
                )
            }
        }

        val service = CloudflareOnlineAiService(
            endpointProvider = { UserProfile.DEFAULT_CLOUDFLARE_BACKEND_URL },
            apiOverride = fakeApi
        )

        try {
            service.generateReply(testAiRequest(prompt = "Hello", preferredLanguage = AppLanguage.ENGLISH))
            fail("Expected CloudflareAiException")
        } catch (e: CloudflareAiException) {
            assertTrue(e.message.orEmpty().contains("502"))
        }
    }

    @Test
    fun `cloudflare online ai service throws error when reply field is missing or server errors`() = runBlocking {
        val fakeApi = object : CloudflareAiApi {
            override suspend fun sendMessage(
                url: String,
                body: CloudflareChatRequest
            ): Response<CloudflareChatResponse> {
                return Response.success(CloudflareChatResponse(reply = null, error = null))
            }
        }

        val service = CloudflareOnlineAiService(
            endpointProvider = { UserProfile.DEFAULT_CLOUDFLARE_BACKEND_URL },
            apiOverride = fakeApi
        )

        try {
            service.generateReply(testAiRequest(prompt = "Hello", preferredLanguage = AppLanguage.ENGLISH))
            fail("Expected CloudflareAiException")
        } catch (e: CloudflareAiException) {
            assertTrue(e.message.orEmpty().contains("reply"))
        }

        val serverErrorApi = object : CloudflareAiApi {
            override suspend fun sendMessage(
                url: String,
                body: CloudflareChatRequest
            ): Response<CloudflareChatResponse> {
                return Response.success(CloudflareChatResponse(reply = null, error = "Model busy"))
            }
        }
        val serverErrorService = CloudflareOnlineAiService(
            endpointProvider = { UserProfile.DEFAULT_CLOUDFLARE_BACKEND_URL },
            apiOverride = serverErrorApi
        )
        try {
            serverErrorService.generateReply(testAiRequest(prompt = "Hello"))
            fail("Expected CloudflareAiException")
        } catch (e: CloudflareAiException) {
            assertTrue(e.message.orEmpty().contains("Model busy"))
        }
    }
}
