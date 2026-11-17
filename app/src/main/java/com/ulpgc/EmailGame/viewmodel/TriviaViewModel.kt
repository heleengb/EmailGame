package com.ulpgc.EmailGame.viewmodel

import androidx.lifecycle.ViewModel
import com.ulpgc.EmailGame.model.trivia.Question
import com.ulpgc.EmailGame.model.trivia.TRIVIA_QUESTIONS
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/** Todo lo que la pantalla de trivia necesita pintar. */
data class TriviaUiState(
    val questionIndex: Int = 0,
    val score: Int = 0,
    val totalQuestions: Int = TRIVIA_QUESTIONS.size,
) {
    /** La pregunta actual, o null si ya se respondieron todas. */
    val currentQuestion: Question? get() = TRIVIA_QUESTIONS.getOrNull(questionIndex)
    val isFinished: Boolean get() = currentQuestion == null
}

class TriviaViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(TriviaUiState())
    val uiState: StateFlow<TriviaUiState> = _uiState.asStateFlow()

    /** El jugador ha pulsado la opción [optionIndex] de la pregunta actual. */
    fun onAnswer(optionIndex: Int) {
        _uiState.update { state ->
            val question = state.currentQuestion ?: return@update state
            state.copy(
                questionIndex = state.questionIndex + 1,
                score = if (optionIndex == question.correctIndex) state.score + 1 else state.score,
            )
        }
    }

    /** Vuelve a empezar (para la próxima vez que se juegue). */
    fun restart() {
        _uiState.value = TriviaUiState()
    }
}
