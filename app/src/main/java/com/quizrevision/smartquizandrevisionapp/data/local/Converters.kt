package com.quizrevision.smartquizandrevisionapp.data.local

import androidx.room.TypeConverter
import com.quizrevision.smartquizandrevisionapp.data.model.QuestionSource
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

/**
 * Type converters for Room to handle lists of options and QuestionSource enum serialization.
 */
class Converters {

    @TypeConverter
    fun fromStringList(value: List<String>): String {
        return Json.encodeToString(value)
    }

    @TypeConverter
    fun toStringList(value: String): List<String> {
        return try {
            Json.decodeFromString(value)
        } catch (e: Exception) {
            emptyList()
        }
    }

    @TypeConverter
    fun fromQuestionSource(value: QuestionSource): String {
        return value.name
    }

    @TypeConverter
    fun toQuestionSource(value: String): QuestionSource {
        return try {
            QuestionSource.valueOf(value)
        } catch (e: Exception) {
            QuestionSource.LOCAL
        }
    }
}
