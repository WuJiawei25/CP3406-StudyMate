package com.example.studymate

import androidx.room.Database
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.RoomDatabase
import kotlinx.coroutines.flow.Flow

@Dao
interface QuizDao {
    @Insert suspend fun insertResult(result: QuizResult)
    @Insert suspend fun insertWrongQuestion(question: WrongQuestion)

    @Query("SELECT * FROM quiz_results ORDER BY completedAt DESC")
    fun observeResults(): Flow<List<QuizResult>>

    @Query("SELECT * FROM wrong_questions ORDER BY savedAt DESC")
    fun observeWrongQuestions(): Flow<List<WrongQuestion>>

    @Query("DELETE FROM quiz_results") suspend fun clearResults()
    @Query("DELETE FROM wrong_questions") suspend fun clearWrongQuestions()
}

@Database(entities = [QuizResult::class, WrongQuestion::class], version = 1, exportSchema = true)
abstract class StudyMateDatabase : RoomDatabase() {
    abstract fun quizDao(): QuizDao
}
