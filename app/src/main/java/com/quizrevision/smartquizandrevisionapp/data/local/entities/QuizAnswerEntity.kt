package com.quizrevision.smartquizandrevisionapp.data.local.entities

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "quiz_answers",
    indices = [Index(value = ["resultId"])]
)
data class QuizAnswerEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val resultId: String,
    val questionId: String,
    val selectedIndex: Int,
    val isCorrect: Boolean
)
