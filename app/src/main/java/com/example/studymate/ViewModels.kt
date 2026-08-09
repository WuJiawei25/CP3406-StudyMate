package com.example.studymate

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class QuizUiState(
    val loading: Boolean = false,
    val questions: List<Question> = emptyList(),
    val index: Int = 0,
    val selectedAnswer: String? = null,
    val submitted: Boolean = false,
    val score: Int = 0,
    val finished: Boolean = false,
    val wrongAnswers: List<WrongQuestion> = emptyList()
) {
    val current: Question? get() = questions.getOrNull(index)
}

@HiltViewModel
class QuizViewModel @Inject constructor(
    private val repository: QuizRepository,
    private val settingsRepository: SettingsRepository
) : ViewModel() {
    val settings = settingsRepository.settings.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), UserSettings())
    private val _state = kotlinx.coroutines.flow.MutableStateFlow(QuizUiState())
    val state: StateFlow<QuizUiState> = _state

    fun startQuiz() {
        viewModelScope.launch {
            _state.value = QuizUiState(loading = true)
            val s = settings.value
            val questions = repository.fetchQuestions(s.questionCount, s.difficulty)
            _state.value = QuizUiState(questions = questions)
        }
    }

    fun select(answer: String) {
        if (!_state.value.submitted) _state.value = _state.value.copy(selectedAnswer = answer)
    }

    fun submit() {
        val currentState = _state.value
        val question = currentState.current ?: return
        val answer = currentState.selectedAnswer ?: return
        if (currentState.submitted) return
        val correct = question.isCorrect(answer)
        val wrong = if (correct) currentState.wrongAnswers else currentState.wrongAnswers + WrongQuestion(
            question = question.text,
            correctAnswer = question.correctAnswer,
            userAnswer = answer
        )
        _state.value = currentState.copy(
            submitted = true,
            score = currentState.score + if (correct) 1 else 0,
            wrongAnswers = wrong
        )
    }

    fun next() {
        val s = _state.value
        if (!s.submitted) return
        if (s.index >= s.questions.lastIndex) {
            _state.value = s.copy(finished = true)
            viewModelScope.launch { repository.saveQuiz(s.score, s.questions.size, s.wrongAnswers) }
        } else {
            _state.value = s.copy(index = s.index + 1, selectedAnswer = null, submitted = false)
        }
    }
}

@HiltViewModel
class StatisticsViewModel @Inject constructor(private val repository: QuizRepository) : ViewModel() {
    val results = repository.observeResults().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
    val wrongQuestions = repository.observeWrongQuestions().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
    val statistics = results.combine(wrongQuestions) { resultList, _ ->
        val total = resultList.sumOf { it.totalQuestions }
        val correct = resultList.sumOf { it.score }
        Statistics(
            quizzesCompleted = resultList.size,
            totalQuestions = total,
            correctAnswers = correct,
            bestScore = resultList.maxOfOrNull { it.score } ?: 0
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), Statistics())

    fun clearHistory() = viewModelScope.launch { repository.clearHistory() }
}

@HiltViewModel
class SettingsViewModel @Inject constructor(private val repository: SettingsRepository) : ViewModel() {
    val settings = repository.settings.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), UserSettings())
    fun setDifficulty(value: String) = viewModelScope.launch { repository.setDifficulty(value) }
    fun setQuestionCount(value: Int) = viewModelScope.launch { repository.setQuestionCount(value) }
    fun setSound(value: Boolean) = viewModelScope.launch { repository.setSound(value) }
    fun setDarkMode(value: Boolean) = viewModelScope.launch { repository.setDarkMode(value) }
}
