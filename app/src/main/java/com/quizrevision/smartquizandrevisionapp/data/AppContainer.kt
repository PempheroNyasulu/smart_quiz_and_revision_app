package com.quizrevision.smartquizandrevisionapp.data

import android.content.Context
import com.jakewharton.retrofit2.converter.kotlinx.serialization.asConverterFactory
import com.quizrevision.smartquizandrevisionapp.BuildConfig
import com.quizrevision.smartquizandrevisionapp.data.local.AppDatabase
import com.quizrevision.smartquizandrevisionapp.data.remote.AiQuestionService
import com.quizrevision.smartquizandrevisionapp.data.remote.GeminiApiService
import com.quizrevision.smartquizandrevisionapp.data.remote.RealAiQuestionService
import com.quizrevision.smartquizandrevisionapp.data.repository.QuizRepository
import com.quizrevision.smartquizandrevisionapp.data.repository.QuizRepositoryImpl
import com.quizrevision.smartquizandrevisionapp.util.ConnectivityObserver
import com.quizrevision.smartquizandrevisionapp.util.NetworkConnectivityObserver
import com.quizrevision.smartquizandrevisionapp.util.PreferenceManager
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import java.util.concurrent.TimeUnit

interface AppContainer {
    val database: AppDatabase
    val repository: QuizRepository
    val aiQuestionService: AiQuestionService
    val connectivityObserver: ConnectivityObserver
    val preferenceManager: PreferenceManager
}

class DefaultAppContainer(private val context: Context) : AppContainer {

    override val database: AppDatabase by lazy {
        AppDatabase.getInstance(context)
    }

    private val json = Json { ignoreUnknownKeys = true; isLenient = true }

    private val okHttpClient: OkHttpClient by lazy {
        val builder = OkHttpClient.Builder()
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)

        if (BuildConfig.DEBUG) {
            val logging = HttpLoggingInterceptor { message ->
                // Truncate response body if long and never log API keys
                val safeMessage = if (message.length > 500) message.substring(0, 500) + "... [truncated]" else message
                android.util.Log.d("OkHttp", safeMessage)
            }.apply {
                level = HttpLoggingInterceptor.Level.BODY
            }
            builder.addInterceptor(logging)
        }

        builder.build()
    }

    private val retrofit: Retrofit by lazy {
        val contentType = "application/json".toMediaType()
        Retrofit.Builder()
            .baseUrl("https://generativelanguage.googleapis.com/")
            .client(okHttpClient)
            .addConverterFactory(json.asConverterFactory(contentType))
            .build()
    }

    private val geminiApiService: GeminiApiService by lazy {
        retrofit.create(GeminiApiService::class.java)
    }

    override val aiQuestionService: AiQuestionService by lazy {
        RealAiQuestionService(geminiApiService, BuildConfig.AI_API_KEY)
    }

    override val repository: QuizRepository by lazy {
        QuizRepositoryImpl(database, aiQuestionService)
    }

    override val connectivityObserver: ConnectivityObserver by lazy {
        NetworkConnectivityObserver(context)
    }

    override val preferenceManager: PreferenceManager by lazy {
        PreferenceManager(context)
    }
}
