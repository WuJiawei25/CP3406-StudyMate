package com.example.studymate

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class DatabaseTest {
    @Test fun insertedQuizResultCanBeRead() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<android.content.Context>()
        val db = Room.inMemoryDatabaseBuilder(context, StudyMateDatabase::class.java).allowMainThreadQueries().build()
        val dao = db.quizDao()
        dao.insertResult(QuizResult(category = "Test", score = 8, totalQuestions = 10))
        val results = dao.observeResults().first()
        assertEquals(8, results.first().score)
        db.close()
    }
}
