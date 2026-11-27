package com.quizrevision.smartquizandrevisionapp.data.remote

import com.quizrevision.smartquizandrevisionapp.data.remote.dto.GeminiRequestDto
import com.quizrevision.smartquizandrevisionapp.data.remote.dto.GeminiResponseDto
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST
import retrofit2.http.Query

/**
 * Official Google Gemini REST API Interface over Retrofit.
 * Endpoint: POST https://generativelanguage.googleapis.com/v1beta/models/{model}:generateContent?key={apiKey}
 * Documentation: https://ai.google.dev/api/rest/v1beta/models/generateContent
 */
interface GeminiApiService {

    @POST("v1beta/models/gemini-1.5-flash:generateContent")
    suspend fun generateContent(
        @Query("key") apiKey: String,
        @Body request: GeminiRequestDto
    ): Response<GeminiResponseDto>
}
