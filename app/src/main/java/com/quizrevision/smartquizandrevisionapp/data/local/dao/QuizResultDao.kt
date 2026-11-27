package com.quizrevision.smartquizandrevisionapp.data.local.dao

import androidx.room.*
import com.quizrevision.smartquizandrevisionapp.data.local.entities.QuizAnswerEntity
import com.quizrevision.smartquizandrevisionapp.data.local.entities.QuizResultEntity
import kotlinx.coroutines.flow.Flow

@Dao
abstract class QuizResultDao {

    @Query("SELECT * FROM quiz_results ORDER BY timestamp DESC")
    abstract fun getAllResultsFlow(): Flow<List<QuizResultEntity>>

    @Query("SELECT * FROM quiz_results ORDER BY timestamp DESC LIMIT 6")
    abstract fun getRecentResultsFlow(): Flow<List<QuizResultEntity>>

    @Query("SELECT * FROM quiz_results WHERE id = :resultId")
    abstract suspend fun getResultById(resultId: String): QuizResultEntity?

    @Query("SELECT * FROM quiz_answers WHERE resultId = :resultId")
    abstract suspend fun getAnswersForResult(resultId: String): List<QuizAnswerEntity>

    @Query("SELECT DISTINCT questionId FROM quiz_answers WHERE isCorrect = 1")
    abstract suspend fun getDistinctCorrectQuestionIds(): List<String>

    @Query("SELECT DISTINCT questionId FROM quiz_answers JOIN quiz_results ON quiz_answers.resultId = quiz_results.id WHERE quiz_results.topicId = :topicId")
    abstract suspend fun getDistinctAttemptedQuestionIdsForTopic(topicId: String): List<String>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    abstract suspend fun insertResult(result: QuizResultEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    abstract suspend fun insertAnswers(answers: List<QuizAnswerEntity>): List<Long>

    @Transaction
    open suspend fun insertResultWithAnswers(result: QuizResultEntity, answers: List<QuizAnswerEntity>) {
        insertResult(result)
        insertAnswers(answers)
    }
}
