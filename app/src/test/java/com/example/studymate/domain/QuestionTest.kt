package com.example.studymate.domain

import com.example.studymate.Question
import com.example.studymate.Statistics
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class QuestionTest {
    @Test fun correctAnswerReturnsTrue() {
        val question = Question("FIFO?", "Queue", listOf("Queue", "Stack"))
        assertTrue(question.isCorrect("Queue"))
    }

    @Test fun wrongAnswerReturnsFalse() {
        val question = Question("FIFO?", "Queue", listOf("Queue", "Stack"))
        assertFalse(question.isCorrect("Stack"))
    }

    @Test fun statisticsAccuracyIsCalculatedCorrectly() {
        val statistics = Statistics(totalQuestions = 10, correctAnswers = 8)
        assertEquals(80, statistics.accuracy)
    }
}
