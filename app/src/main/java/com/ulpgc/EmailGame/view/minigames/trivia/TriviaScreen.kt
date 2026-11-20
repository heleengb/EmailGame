package com.ulpgc.EmailGame.view.minigames.trivia

import androidx.compose.ui.res.stringResource
import com.ulpgc.EmailGame.R
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.ulpgc.EmailGame.viewmodel.TriviaViewModel

/** Pantalla de la trivia. Solo pinta el estado del ViewModel y le avisa de los clics. */
@Composable
fun TriviaScreen(
    onFinish: (score: Int) -> Unit,
    viewModel: TriviaViewModel = viewModel(),
) {
    val state by viewModel.uiState.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        val question = state.currentQuestion
        if (question != null) {
            // --- Pregunta actual ---
            Text(
                stringResource(R.string.trivia_question_count, state.questionIndex + 1, state.totalQuestions),
                style = MaterialTheme.typography.labelLarge
            )
            Text(stringResource(question.text), style = MaterialTheme.typography.titleLarge)

            question.options.forEachIndexed { index, option ->
                OutlinedButton(
                    onClick = { viewModel.onAnswer(index) },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(stringResource(option))
                }
            }
        } else {
            // --- Resultado final ---
            Text(stringResource(R.string.trivia_finished), style = MaterialTheme.typography.headlineMedium)
            Text(stringResource(R.string.trivia_result, state.score, state.totalQuestions))
            Button(
                onClick = { onFinish(state.score) },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(stringResource(R.string.trivia_back_to_menu))
            }
        }
    }
}
