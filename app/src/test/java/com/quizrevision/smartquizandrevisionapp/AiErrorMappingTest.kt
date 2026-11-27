package com.quizrevision.smartquizandrevisionapp

import com.jakewharton.retrofit2.converter.kotlinx.serialization.asConverterFactory
import com.quizrevision.smartquizandrevisionapp.data.remote.GeminiApiService
import com.quizrevision.smartquizandrevisionapp.data.remote.RealAiQuestionService
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import retrofit2.Retrofit
import java.util.concurrent.TimeUnit

class AiErrorMappingTest {

    private lateinit var mockWebServer: MockWebServer
    private lateinit var apiService: GeminiApiService

    @Before
    fun setup() {
        mockWebServer = MockWebServer()
        mockWebServer.start()

        val contentType = "application/json".toMediaType()
        val json = Json { ignoreUnknownKeys = true; isLenient = true }
        val okHttpClient = OkHttpClient.Builder()
            .connectTimeout(1, TimeUnit.SECONDS)
            .readTimeout(1, TimeUnit.SECONDS)
            .writeTimeout(1, TimeUnit.SECONDS)
            .build()

        val retrofit = Retrofit.Builder()
            .baseUrl(mockWebServer.url("/"))
            .client(okHttpClient)
            .addConverterFactory(json.asConverterFactory(contentType))
            .build()

        apiService = retrofit.create(GeminiApiService::class.java)
    }

    @After
    fun tearDown() {
        mockWebServer.shutdown()
    }

    @Test
    fun testErrorMapping401Unauthorized() = runBlocking {
        mockWebServer.enqueue(MockResponse().setResponseCode(401).setBody("{}"))

        val service = RealAiQuestionService(apiService, "invalid_key")
        val result = service.generateQuestions("Course", "Topic", "Medium", 1)

        assertTrue(result.isFailure)
        val msg = result.exceptionOrNull()?.message ?: ""
        assertTrue(msg.contains("API key"))
    }

    @Test
    fun testErrorMapping429RateLimit() = runBlocking {
        mockWebServer.enqueue(MockResponse().setResponseCode(429).setBody("{}"))

        val service = RealAiQuestionService(apiService, "fake_key")
        val result = service.generateQuestions("Course", "Topic", "Medium", 1)

        assertTrue(result.isFailure)
        val msg = result.exceptionOrNull()?.message ?: ""
        assertTrue(msg.contains("Rate limit"))
    }

    @Test
    fun testErrorMapping500ServerError() = runBlocking {
        mockWebServer.enqueue(MockResponse().setResponseCode(500).setBody("{}"))

        val service = RealAiQuestionService(apiService, "fake_key")
        val result = service.generateQuestions("Course", "Topic", "Medium", 1)

        assertTrue(result.isFailure)
        val msg = result.exceptionOrNull()?.message ?: ""
        assertTrue(msg.contains("server error"))
    }

    @Test
    fun testMissingApiKeyHandling() = runBlocking {
        val service = RealAiQuestionService(apiService, "")
        val result = service.generateQuestions("Course", "Topic", "Medium", 1)

        assertTrue(result.isFailure)
        val msg = result.exceptionOrNull()?.message ?: ""
        assertTrue(msg.contains("AI is not configured"))
    }
}
