package com.quizrevision.smartquizandrevisionapp.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.quizrevision.smartquizandrevisionapp.data.local.dao.CourseDao
import com.quizrevision.smartquizandrevisionapp.data.local.dao.QuestionDao
import com.quizrevision.smartquizandrevisionapp.data.local.dao.QuizResultDao
import com.quizrevision.smartquizandrevisionapp.data.local.dao.TopicDao
import com.quizrevision.smartquizandrevisionapp.data.local.entities.CourseEntity
import com.quizrevision.smartquizandrevisionapp.data.local.entities.QuestionEntity
import com.quizrevision.smartquizandrevisionapp.data.local.entities.QuizAnswerEntity
import com.quizrevision.smartquizandrevisionapp.data.local.entities.QuizResultEntity
import com.quizrevision.smartquizandrevisionapp.data.local.entities.TopicEntity

@Database(
    entities = [
        CourseEntity::class,
        TopicEntity::class,
        QuestionEntity::class,
        QuizResultEntity::class,
        QuizAnswerEntity::class
    ],
    version = 1,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {

    abstract fun courseDao(): CourseDao
    abstract fun topicDao(): TopicDao
    abstract fun questionDao(): QuestionDao
    abstract fun quizResultDao(): QuizResultDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "quiz_revision_database"
                )
                    // Version 1 migration strategy:
                    // .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
