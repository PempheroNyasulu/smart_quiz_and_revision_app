package com.quizrevision.smartquizandrevisionapp.data.remote.dto

import kotlinx.serialization.Serializable

@Serializable
data class GeminiResponseDto(
    val candidates: List<GeminiCandidateDto>? = null
)

@Serializable
data class GeminiCandidateDto(
    val content: GeminiContentDto? = null
)
