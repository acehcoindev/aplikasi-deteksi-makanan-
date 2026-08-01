package com.example.foodrecognizer.service

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import retrofit2.http.Body
import retrofit2.http.POST
import retrofit2.http.Query
import java.util.concurrent.TimeUnit

@Serializable
data class InlineDataDto(
    @SerialName("mimeType") val mimeType: String,
    @SerialName("data") val data: String
)

@Serializable
data class PartDto(
    @SerialName("text") val text: String? = null,
    @SerialName("inlineData") val inlineData: InlineDataDto? = null
)

@Serializable
data class ContentDto(
    @SerialName("parts") val parts: List<PartDto>
)

@Serializable
data class GenerationConfigDto(
    @SerialName("responseMimeType") val responseMimeType: String? = null,
    @SerialName("temperature") val temperature: Float? = null
)

@Serializable
data class GenerateContentRequest(
    @SerialName("contents") val contents: List<ContentDto>,
    @SerialName("generationConfig") val generationConfig: GenerationConfigDto? = null
)

@Serializable
data class CandidateDto(
    @SerialName("content") val content: ContentDto? = null
)

@Serializable
data class GenerateContentResponse(
    @SerialName("candidates") val candidates: List<CandidateDto>? = null
)

interface GeminiApiService {
    @POST("v1beta/models/gemini-3.5-flash:generateContent")
    suspend fun generateContent(
        @Query("key") apiKey: String,
        @Body request: GenerateContentRequest
    ): GenerateContentResponse
}

object RetrofitClient {
    private const val BASE_URL = "https://generativelanguage.googleapis.com/"

    private val okHttpClient = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .build()

    val jsonInstance = Json {
        ignoreUnknownKeys = true
        isLenient = true
    }

    val geminiService: GeminiApiService by lazy {
        val contentType = "application/json".toMediaType()
        val retrofit = Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(jsonInstance.asConverterFactory(contentType))
            .build()
        retrofit.create(GeminiApiService::class.java)
    }
}
