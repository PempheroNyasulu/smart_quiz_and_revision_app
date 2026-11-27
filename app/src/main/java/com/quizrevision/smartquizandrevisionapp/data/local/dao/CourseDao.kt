package com.quizrevision.smartquizandrevisionapp.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.quizrevision.smartquizandrevisionapp.data.local.entities.CourseEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface CourseDao {

    @Query("SELECT * FROM courses")
    fun getCoursesFlow(): Flow<List<CourseEntity>>

    @Query("SELECT * FROM courses WHERE id = :courseId")
    suspend fun getCourseById(courseId: String): CourseEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCourses(courses: List<CourseEntity>): List<Long>

    @Query("SELECT COUNT(*) FROM courses")
    suspend fun getCourseCount(): Int

    @Query("UPDATE courses SET questionCount = (SELECT COUNT(*) FROM questions JOIN topics ON questions.topicId = topics.id WHERE topics.courseId = :courseId) WHERE id = :courseId")
    suspend fun updateCourseQuestionCount(courseId: String): Int
}
