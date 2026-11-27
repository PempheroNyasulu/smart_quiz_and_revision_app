package com.quizrevision.smartquizandrevisionapp.data.local.entities

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "topics",
    indices = [Index(value = ["courseId"])]
)
data class TopicEntity(
    @PrimaryKey
    val id: String,
    val courseId: String,
    val name: String,
    val questionCount: Int,
    val attempted: Int
)
