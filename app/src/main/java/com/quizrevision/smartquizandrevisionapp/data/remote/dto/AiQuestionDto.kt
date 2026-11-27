package com.quizrevision.smartquizandrevisionapp.data.remote.dto

import kotlinx.serialization.Serializable

@Serializable
data class AiQuestionDto(
    val text: String = "",
    val options: List<String> = emptyList(),
    val correctIndex: Int = 0,
    val explanation: String = ""
)
