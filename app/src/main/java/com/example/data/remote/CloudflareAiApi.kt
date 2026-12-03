package com.example.data.remote

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.Headers
import retrofit2.http.POST
import retrofit2.http.Url

@JsonClass(generateAdapter = true)
data class CloudflareChatRequest(
    @Json(name = "message") val message: String
)

@JsonClass(generateAdapter = true)
data class CloudflareChatResponse(
    @Json(name = "reply") val reply: String? = null,
    @Json(name = "error") val error: String? = null
)

interface CloudflareAiApi {
    @Headers(
        "Content-Type: application/json; charset=utf-8",
        "Accept: application/json"
    )
    @POST
    suspend fun sendMessage(
        @Url url: String,
        @Body body: CloudflareChatRequest
    ): Response<CloudflareChatResponse>
}
