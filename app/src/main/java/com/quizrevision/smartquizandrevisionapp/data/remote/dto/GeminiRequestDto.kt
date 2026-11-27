package com.quizrevision.smartquizandrevisionapp.data.remote.dto

import kotlinx.serialization.Serializable

@Serializable
data class GeminiRequestDto(
    val contents: List<GeminiContentDto>,
    val generationConfig: GeminiGenerationConfigDto? = null
)

@Serializable
data class GeminiContentDto(
    val parts: List<GeminiPartDto>
)

@Serializable
data class GeminiPartDto(
    val text: String
)

@Serializable
data class GeminiGenerationConfigDto(
    val temperature: Double = 0.2,
    val responseMimeType: String = "application/json"
)
