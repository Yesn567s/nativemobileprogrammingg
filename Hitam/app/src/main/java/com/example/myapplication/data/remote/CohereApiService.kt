package com.example.myapplication.data.remote

import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.Body
import retrofit2.http.Header
import retrofit2.http.POST
import java.util.concurrent.TimeUnit

data class CohereMessageDto(
    val role: String, // "system", "user", "assistant"
    val content: String
)

data class CohereChatRequest(
    val model: String = "command-a-03-2025",
    val messages: List<CohereMessageDto>,
    val temperature: Double = 0.4
)

data class CohereContentBlock(
    val type: String? = null,
    val text: String? = null
)

data class CohereAssistantMessage(
    val role: String? = null,
    val content: List<CohereContentBlock>? = null
)

data class CohereChatResponse(
    val id: String? = null,
    val message: CohereAssistantMessage? = null,
    val finish_reason: String? = null
)

interface CohereApiService {
    @POST("v2/chat")
    suspend fun chat(
        @Header("Authorization") bearerToken: String,
        @Header("Accept") accept: String = "application/json",
        @Body request: CohereChatRequest
    ): Response<CohereChatResponse>

    companion object {
        private const val BASE_URL = "https://api.cohere.com/"

        fun create(): CohereApiService {
            val logger = HttpLoggingInterceptor().apply {
                level = HttpLoggingInterceptor.Level.BASIC
            }
            val okHttp = OkHttpClient.Builder()
                .addInterceptor(logger)
                .connectTimeout(25, TimeUnit.SECONDS)
                .readTimeout(40, TimeUnit.SECONDS)
                .writeTimeout(25, TimeUnit.SECONDS)
                .build()

            return Retrofit.Builder()
                .baseUrl(BASE_URL)
                .client(okHttp)
                .addConverterFactory(GsonConverterFactory.create())
                .build()
                .create(CohereApiService::class.java)
        }
    }
}
