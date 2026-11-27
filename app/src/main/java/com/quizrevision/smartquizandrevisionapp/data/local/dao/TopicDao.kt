package com.quizrevision.smartquizandrevisionapp.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.quizrevision.smartquizandrevisionapp.data.local.entities.TopicEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface TopicDao {

    @Query("SELECT * FROM topics WHERE courseId = :courseId")
    fun getTopicsForCourseFlow(courseId: String): Flow<List<TopicEntity>>

    @Query("SELECT * FROM topics")
    fun getAllTopicsFlow(): Flow<List<TopicEntity>>

    @Query("SELECT * FROM topics WHERE id = :topicId")
    suspend fun getTopicById(topicId: String): TopicEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTopics(topics: List<TopicEntity>): List<Long>

    @Query("UPDATE topics SET questionCount = :count WHERE id = :topicId")
    suspend fun updateTopicQuestionCount(topicId: String, count: Int): Int

    @Query("UPDATE topics SET attempted = :attempted WHERE id = :topicId")
    suspend fun updateTopicAttempted(topicId: String, attempted: Int): Int
}
