package com.primaryschool.nbgps.ui.screens.quiz

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.primaryschool.nbgps.R

@Composable
fun QuizScreen(viewModel: QuizViewModel = hiltViewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = stringResource(R.string.title_quiz),
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold
        )
        Spacer(Modifier.height(12.dp))

        when {
            state.isLoading -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(stringResource(R.string.loading))
                }
            }
            state.errorMessage != null -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(state.errorMessage ?: stringResource(R.string.error_generic))
                }
            }
            state.finished -> ScoreSummary(
                correct = state.correctCount,
                total = state.totalQuestions,
                onRestart = { viewModel.restart() }
            )
            state.currentQuestion != null -> QuestionView(
                state = state,
                onSelect = viewModel::selectOption,
                onNext = viewModel::next
            )
        }
    }
}

@Composable
private fun QuestionView(
    state: QuizUiState,
    onSelect: (Int) -> Unit,
    onNext: () -> Unit
) {
    val q = state.currentQuestion ?: return
    val progress = (state.currentIndex + 1f) / state.totalQuestions

    LinearProgressIndicator(
        progress = { progress },
        modifier = Modifier.fillMaxWidth()
    )
    Spacer(Modifier.height(8.dp))
    Text(
        "Question ${state.currentIndex + 1} / ${state.totalQuestions}",
        style = MaterialTheme.typography.bodySmall
    )
    Spacer(Modifier.height(12.dp))

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Text(
            q.question,
            modifier = Modifier.padding(16.dp),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold
        )
    }
    Spacer(Modifier.height(16.dp))

    q.options.forEachIndexed { index, option ->
        val selected = state.selectedOption == index
        OutlinedButton(
            onClick = { onSelect(index) },
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp),
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(
                width = if (selected) 2.dp else 1.dp,
                color = if (selected) MaterialTheme.colorScheme.primary
                else MaterialTheme.colorScheme.outline
            )
        ) {
            Text(
                option,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 6.dp),
                color = if (selected) MaterialTheme.colorScheme.primary
                else MaterialTheme.colorScheme.onSurface
            )
        }
    }

    Spacer(Modifier.height(20.dp))
    Button(
        onClick = onNext,
        enabled = state.selectedOption != null,
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(
            text = if (state.currentIndex == state.totalQuestions - 1)
                stringResource(R.string.quiz_finish)
            else stringResource(R.string.quiz_next)
        )
    }
}

@Composable
private fun ScoreSummary(correct: Int, total: Int, onRestart: () -> Unit) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                stringResource(R.string.quiz_score),
                style = MaterialTheme.typography.titleLarge
            )
            Text(
                "$correct / $total",
                style = MaterialTheme.typography.displayLarge,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold
            )
            Button(onClick = onRestart) {
                Text(stringResource(R.string.quiz_start))
            }
        }
    }
}
