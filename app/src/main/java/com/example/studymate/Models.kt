package com.example.studymate

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.google.gson.annotations.SerializedName

@Entity(tableName = "quiz_results")
data class QuizResult(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val category: String,
    val score: Int,
    val totalQuestions: Int,
    val completedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "wrong_questions")
data class WrongQuestion(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val question: String,
    val correctAnswer: String,
    val userAnswer: String,
    val savedAt: Long = System.currentTimeMillis()
)

data class Question(
    val text: String,
    val correctAnswer: String,
    val answers: List<String>
) {
    fun isCorrect(answer: String): Boolean = answer == correctAnswer
}

data class TriviaResponse(val response_code: Int, val results: List<TriviaQuestionDto>)

data class TriviaQuestionDto(
    val category: String,
    val difficulty: String,
    val question: String,
    @SerializedName("correct_answer") val correctAnswer: String,
    @SerializedName("incorrect_answers") val incorrectAnswers: List<String>
)

data class UserSettings(
    val difficulty: String = "medium",
    val questionCount: Int = 10,
    val soundEnabled: Boolean = true,
    val darkMode: Boolean = false
)

data class Statistics(
    val quizzesCompleted: Int = 0,
    val totalQuestions: Int = 0,
    val correctAnswers: Int = 0,
    val bestScore: Int = 0
) {
    val accuracy: Int
        get() = if (totalQuestions == 0) 0 else (correctAnswers * 100) / totalQuestions
}
