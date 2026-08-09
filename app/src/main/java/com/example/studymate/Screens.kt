package com.example.studymate

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.School
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import java.text.DateFormat
import java.util.Date

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(onStartQuiz: () -> Unit, onStats: () -> Unit) {
    Scaffold(topBar = { TopAppBar(title = { Text("StudyMate") }) }) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding).padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Icon(Icons.Default.School, contentDescription = null, modifier = Modifier.size(54.dp))
                Spacer(Modifier.height(8.dp))
                Text("Learn smarter, one question at a time.", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                Text("A privacy-conscious quiz app for university learners.", style = MaterialTheme.typography.bodyLarge)
            }
            item {
                Card(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Today's learning", style = MaterialTheme.typography.titleLarge)
                        Text("Build recall and problem-solving skills with a short adaptive quiz.")
                        Button(onClick = onStartQuiz, modifier = Modifier.fillMaxWidth()) { Text("Start Quiz") }
                    }
                }
            }
            item {
                OutlinedButton(onClick = onStats, modifier = Modifier.fillMaxWidth()) { Text("View Learning Statistics") }
            }
            item {
                Card(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(16.dp)) {
                        Text("Privacy by design", fontWeight = FontWeight.Bold)
                        Text("StudyMate does not require an account. Quiz history stays on this device and can be deleted at any time.")
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuizScreen(viewModel: QuizViewModel = hiltViewModel()) {
    val state by viewModel.state.collectAsState()
    LaunchedEffect(Unit) { if (state.questions.isEmpty() && !state.loading) viewModel.startQuiz() }

    Scaffold(topBar = { TopAppBar(title = { Text("Learning Activity") }) }) { padding ->
        Box(Modifier.fillMaxSize().padding(padding).padding(20.dp)) {
            when {
                state.loading -> CircularProgressIndicator(Modifier.align(Alignment.Center))
                state.finished -> ResultView(score = state.score, total = state.questions.size, onRestart = viewModel::startQuiz)
                state.current != null -> QuestionView(state = state, onSelect = viewModel::select, onSubmit = viewModel::submit, onNext = viewModel::next)
                else -> Column(Modifier.align(Alignment.Center), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Unable to load questions.")
                    Button(onClick = viewModel::startQuiz) { Text("Try Again") }
                }
            }
        }
    }
}

@Composable
private fun QuestionView(state: QuizUiState, onSelect: (String) -> Unit, onSubmit: () -> Unit, onNext: () -> Unit) {
    val q = state.current ?: return
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        LinearProgressIndicator(progress = { (state.index + 1f) / state.questions.size }, modifier = Modifier.fillMaxWidth())
        Text("Question ${state.index + 1} of ${state.questions.size}", style = MaterialTheme.typography.labelLarge)
        Text(q.text, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        q.answers.forEach { answer ->
            FilterChip(
                selected = state.selectedAnswer == answer,
                onClick = { onSelect(answer) },
                label = { Text(answer, modifier = Modifier.padding(vertical = 8.dp)) },
                modifier = Modifier.fillMaxWidth(),
                enabled = !state.submitted
            )
        }
        if (state.submitted) {
            val correct = state.selectedAnswer == q.correctAnswer
            Text(if (correct) "Correct!" else "Incorrect. Correct answer: ${q.correctAnswer}", fontWeight = FontWeight.Bold)
            Button(onClick = onNext, modifier = Modifier.fillMaxWidth()) { Text(if (state.index == state.questions.lastIndex) "Finish Quiz" else "Next Question") }
        } else {
            Button(onClick = onSubmit, enabled = state.selectedAnswer != null, modifier = Modifier.fillMaxWidth()) { Text("Submit Answer") }
        }
    }
}

@Composable
private fun ResultView(score: Int, total: Int, onRestart: () -> Unit) {
    Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
        Text("Quiz Complete", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(12.dp))
        Text("$score / $total", style = MaterialTheme.typography.displayMedium)
        Text("${if (total == 0) 0 else score * 100 / total}% accuracy")
        Spacer(Modifier.height(24.dp))
        Button(onClick = onRestart) { Text("Try Another Quiz") }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StatisticsScreen(viewModel: StatisticsViewModel = hiltViewModel()) {
    val stats by viewModel.statistics.collectAsState()
    val results by viewModel.results.collectAsState()
    val wrong by viewModel.wrongQuestions.collectAsState()
    Scaffold(topBar = { TopAppBar(title = { Text("Learning Statistics") }) }) { padding ->
        LazyColumn(Modifier.fillMaxSize().padding(padding).padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            item {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    StatCard("Accuracy", "${stats.accuracy}%", Modifier.weight(1f))
                    StatCard("Quizzes", "${stats.quizzesCompleted}", Modifier.weight(1f))
                }
            }
            item {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    StatCard("Questions", "${stats.totalQuestions}", Modifier.weight(1f))
                    StatCard("Best Score", "${stats.bestScore}", Modifier.weight(1f))
                }
            }
            item { Text("Recent activity", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold) }
            if (results.isEmpty()) item { Text("Complete a quiz to create your first learning record.") }
            items(results.take(8)) { result ->
                ListItem(
                    headlineContent = { Text("${result.score}/${result.totalQuestions} correct") },
                    supportingContent = { Text(DateFormat.getDateInstance().format(Date(result.completedAt))) }
                )
            }
            item { Text("Saved mistakes: ${wrong.size}", style = MaterialTheme.typography.titleMedium) }
            item {
                OutlinedButton(onClick = viewModel::clearHistory, modifier = Modifier.fillMaxWidth(), enabled = results.isNotEmpty() || wrong.isNotEmpty()) {
                    Icon(Icons.Default.Delete, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Delete Learning History")
                }
            }
        }
    }
}

@Composable
private fun StatCard(label: String, value: String, modifier: Modifier = Modifier) {
    Card(modifier) { Column(Modifier.padding(16.dp)) { Text(value, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold); Text(label) } }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(viewModel: SettingsViewModel = hiltViewModel()) {
    val settings by viewModel.settings.collectAsState()
    Scaffold(topBar = { TopAppBar(title = { Text("Settings") }) }) { padding ->
        LazyColumn(Modifier.fillMaxSize().padding(padding).padding(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            item {
                Text("Quiz difficulty", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("easy", "medium", "hard").forEach { value ->
                        FilterChip(selected = settings.difficulty == value, onClick = { viewModel.setDifficulty(value) }, label = { Text(value.replaceFirstChar { it.uppercase() }) })
                    }
                }
            }
            item {
                Text("Questions per quiz", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(5, 10).forEach { count ->
                        FilterChip(selected = settings.questionCount == count, onClick = { viewModel.setQuestionCount(count) }, label = { Text(count.toString()) })
                    }
                }
            }
            item { SettingSwitch("Sound effects", "Optional feedback; no audio is required to learn.", settings.soundEnabled, viewModel::setSound) }
            item { SettingSwitch("Dark mode", "Use a darker colour scheme.", settings.darkMode, viewModel::setDarkMode) }
            item {
                Card(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(16.dp)) {
                        Text("Transparency", fontWeight = FontWeight.Bold)
                        Text("Questions may be fetched from Open Trivia DB over HTTPS. No name, email, location or advertising identifier is sent by StudyMate. Progress is stored locally.")
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingSwitch(title: String, subtitle: String, checked: Boolean, onChecked: (Boolean) -> Unit) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) { Text(title, fontWeight = FontWeight.Bold); Text(subtitle, style = MaterialTheme.typography.bodySmall) }
        Switch(checked = checked, onCheckedChange = onChecked)
    }
}
