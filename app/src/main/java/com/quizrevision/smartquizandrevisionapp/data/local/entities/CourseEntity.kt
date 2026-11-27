package com.quizrevision.smartquizandrevisionapp.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "courses")
data class CourseEntity(
    @PrimaryKey
    val id: String,
    val name: String,
    val initials: String,
    val topicCount: Int,
    val questionCount: Int
)
