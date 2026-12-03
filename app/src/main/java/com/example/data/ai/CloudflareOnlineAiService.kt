package com.example.data.ai

import com.example.BuildConfig
import com.example.data.remote.CloudflareAiApi
import com.example.data.remote.CloudflareChatRequest
import com.example.domain.ai.AiRequest
import com.example.domain.ai.AiResult
import com.example.domain.ai.OnlineAiService
import com.example.domain.model.UserProfile
import com.squareup.moshi.JsonDataException
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import java.io.IOException
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import java.util.concurrent.TimeUnit

class CloudflareAiException(message: String, cause: Throwable? = null) : Exception(message, cause)

/**
 * Online AI service backed by AIRA's Cloudflare Workers endpoint using Retrofit + Moshi.
 * Sends POST {"message":"..."} and parses {"reply":"..."} with Sinhala and English UTF-8 support.
 */
class CloudflareOnlineAiService(
    private val endpointProvider: () -> String,
    private val apiOverride: CloudflareAiApi? = null
) : OnlineAiService {

    override val providerLabel: String = "Cloudflare AI"
    override val isLiveBackendConnected: Boolean = true

    private val api: CloudflareAiApi by lazy {
        apiOverride ?: createDefaultApi()
    }

    override suspend fun generateReply(request: AiRequest): AiResult {
        val rawUrl = endpointProvider().trim().ifEmpty {
            UserProfile.DEFAULT_CLOUDFLARE_BACKEND_URL
        }
        if (!rawUrl.startsWith("https://", ignoreCase = true) &&
            !rawUrl.startsWith("http://", ignoreCase = true)
        ) {
            throw CloudflareAiException("Invalid backend URL: $rawUrl")
        }

        return withContext(Dispatchers.IO) {
            try {
                val response = api.sendMessage(
                    url = rawUrl,
                    body = CloudflareChatRequest(message = request.prompt)
                )

                if (!response.isSuccessful) {
                    val errorBodyText = runCatching { response.errorBody()?.string() }
                        .getOrNull()
                        ?.trim()
                        .orEmpty()
                    val serverDetail = if (errorBodyText.isNotEmpty()) {
                        ": ${errorBodyText.take(140)}"
                    } else {
                        ""
                    }
                    throw CloudflareAiException(
                        "Cloudflare backend returned HTTP ${response.code()}$serverDetail"
                    )
                }

                val payload = response.body()
                    ?: throw CloudflareAiException("Cloudflare backend returned an empty response.")

                if (!payload.error.isNullOrBlank()) {
                    throw CloudflareAiException(payload.error.trim())
                }

                val replyText = payload.reply?.trim().orEmpty()
                if (replyText.isEmpty()) {
                    throw CloudflareAiException("Cloudflare backend response is missing the 'reply' field.")
                }

                val replyLang = SinhalaLanguageDetector.resolveReplyLanguage(
                    prompt = replyText,
                    preferred = request.preferredLanguage
                )

                AiResult(
                    replyText = replyText,
                    languageCode = replyLang,
                    isOffline = false,
                    noticeBanner = "Online • Cloudflare AI"
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: CloudflareAiException) {
                throw e
            } catch (e: SocketTimeoutException) {
                throw CloudflareAiException(
                    "Request timed out while waiting for Cloudflare AI. Please try again.",
                    e
                )
            } catch (e: UnknownHostException) {
                throw CloudflareAiException(
                    "Cannot reach Cloudflare AI server. Check your internet connection.",
                    e
                )
            } catch (e: JsonDataException) {
                throw CloudflareAiException(
                    "Unexpected response format from Cloudflare AI backend.",
                    e
                )
            } catch (e: IOException) {
                throw CloudflareAiException(
                    "Network error connecting to Cloudflare AI: ${e.localizedMessage ?: "connection failed"}",
                    e
                )
            } catch (e: Exception) {
                throw CloudflareAiException(
                    e.localizedMessage ?: "Unexpected error talking to Cloudflare AI.",
                    e
                )
            }
        }
    }

    companion object {
        fun createDefaultApi(): CloudflareAiApi {
            val logging = HttpLoggingInterceptor().apply {
                level = if (BuildConfig.DEBUG) {
                    HttpLoggingInterceptor.Level.BASIC
                } else {
                    HttpLoggingInterceptor.Level.NONE
                }
            }

            val okHttpClient = OkHttpClient.Builder()
                .connectTimeout(20, TimeUnit.SECONDS)
                .readTimeout(35, TimeUnit.SECONDS)
                .writeTimeout(20, TimeUnit.SECONDS)
                .addInterceptor(logging)
                .build()

            val moshi = Moshi.Builder()
                .addLast(KotlinJsonAdapterFactory())
                .build()

            return Retrofit.Builder()
                .baseUrl("https://aira-ai-backend.virajchathuranga851.workers.dev/")
                .client(okHttpClient)
                .addConverterFactory(MoshiConverterFactory.create(moshi))
                .build()
                .create(CloudflareAiApi::class.java)
        }
    }
}
