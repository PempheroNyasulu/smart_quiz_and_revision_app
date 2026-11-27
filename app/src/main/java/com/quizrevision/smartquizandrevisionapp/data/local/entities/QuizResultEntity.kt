package com.quizrevision.smartquizandrevisionapp.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "quiz_results")
data class QuizResultEntity(
    @PrimaryKey
    val id: String,
    val courseName: String,
    val topicName: String,
    val courseId: String,
    val topicId: String,
    val score: Int,
    val total: Int,
    val timestamp: Long = System.currentTimeMillis(),
    val dateText: String
)
