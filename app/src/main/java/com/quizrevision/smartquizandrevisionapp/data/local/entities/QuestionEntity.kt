package com.quizrevision.smartquizandrevisionapp.data.local.entities

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.quizrevision.smartquizandrevisionapp.data.model.QuestionSource

@Entity(
    tableName = "questions",
    indices = [Index(value = ["topicId"])]
)
data class QuestionEntity(
    @PrimaryKey
    val id: String,
    val topicId: String,
    val text: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String,
    val source: QuestionSource = QuestionSource.LOCAL,
    val createdAt: Long = System.currentTimeMillis()
)
