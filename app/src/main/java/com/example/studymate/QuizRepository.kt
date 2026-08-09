package com.example.studymate

import android.text.Html
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class QuizRepository @Inject constructor(
    private val api: TriviaApi,
    private val dao: QuizDao
) {
    fun observeResults(): Flow<List<QuizResult>> = dao.observeResults()
    fun observeWrongQuestions(): Flow<List<WrongQuestion>> = dao.observeWrongQuestions()

    suspend fun fetchQuestions(amount: Int, difficulty: String): List<Question> {
        return try {
            val response = api.getQuestions(amount, difficulty)
            if (response.response_code != 0 || response.results.isEmpty()) fallbackQuestions(amount)
            else response.results.map { dto ->
                val correct = decode(dto.correctAnswer)
                val options = (dto.incorrectAnswers.map(::decode) + correct).shuffled()
                Question(decode(dto.question), correct, options)
            }
        } catch (_: Exception) {
            fallbackQuestions(amount)
        }
    }

    suspend fun saveQuiz(score: Int, total: Int, wrong: List<WrongQuestion>) {
        dao.insertResult(QuizResult(category = "General Knowledge", score = score, totalQuestions = total))
        wrong.forEach { dao.insertWrongQuestion(it) }
    }

    suspend fun clearHistory() {
        dao.clearResults()
        dao.clearWrongQuestions()
    }

    private fun decode(value: String): String = Html.fromHtml(value, Html.FROM_HTML_MODE_LEGACY).toString()

    private fun fallbackQuestions(amount: Int): List<Question> {
        val bank = listOf(
            Question("Which data structure follows FIFO?", "Queue", listOf("Stack", "Queue", "Tree", "Graph")),
            Question("What does CPU stand for?", "Central Processing Unit", listOf("Central Processing Unit", "Computer Personal Unit", "Central Program Utility", "Core Processing User")),
            Question("Which protocol is used for secure web browsing?", "HTTPS", listOf("HTTP", "FTP", "HTTPS", "SMTP")),
            Question("What is 12 × 8?", "96", listOf("86", "92", "96", "108")),
            Question("Which SQL command retrieves data?", "SELECT", listOf("SELECT", "DELETE", "UPDATE", "DROP")),
            Question("Which number is prime?", "29", listOf("21", "27", "29", "33")),
            Question("RAM is primarily used for what?", "Temporary working memory", listOf("Permanent archival storage", "Temporary working memory", "Network routing", "Power supply")),
            Question("Which layer commonly contains business logic in MVVM?", "ViewModel", listOf("Manifest", "ViewModel", "Drawable", "Gradle Wrapper")),
            Question("What is the binary representation of decimal 5?", "101", listOf("100", "101", "110", "111")),
            Question("Which keyword declares an immutable variable in Kotlin?", "val", listOf("var", "val", "let", "constvar")),
            Question("Which database is used underneath Android Room?", "SQLite", listOf("MongoDB", "SQLite", "PostgreSQL", "Redis")),
            Question("What does API stand for?", "Application Programming Interface", listOf("Application Programming Interface", "Advanced Program Input", "Applied Process Integration", "Automated Programming Internet"))
        )
        return bank.shuffled().take(amount.coerceAtMost(bank.size))
    }
}
