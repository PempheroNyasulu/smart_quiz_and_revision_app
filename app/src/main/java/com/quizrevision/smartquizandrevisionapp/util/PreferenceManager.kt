package com.quizrevision.smartquizandrevisionapp.util

import android.content.Context
import android.content.SharedPreferences

class PreferenceManager(context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences("quiz_app_preferences", Context.MODE_PRIVATE)

    fun saveAiPreferences(courseId: String, topicId: String, difficulty: String, count: Int) {
        prefs.edit()
            .putString(KEY_AI_COURSE_ID, courseId)
            .putString(KEY_AI_TOPIC_ID, topicId)
            .putString(KEY_AI_DIFFICULTY, difficulty)
            .putInt(KEY_AI_COUNT, count)
            .apply()
    }

    fun getAiCourseId(default: String): String = prefs.getString(KEY_AI_COURSE_ID, default) ?: default
    fun getAiTopicId(default: String): String = prefs.getString(KEY_AI_TOPIC_ID, default) ?: default
    fun getAiDifficulty(default: String): String = prefs.getString(KEY_AI_DIFFICULTY, default) ?: default
    fun getAiCount(default: Int): Int = prefs.getInt(KEY_AI_COUNT, default)

    companion object {
        private const val KEY_AI_COURSE_ID = "ai_course_id"
        private const val KEY_AI_TOPIC_ID = "ai_topic_id"
        private const val KEY_AI_DIFFICULTY = "ai_difficulty"
        private const val KEY_AI_COUNT = "ai_count"
    }
}
