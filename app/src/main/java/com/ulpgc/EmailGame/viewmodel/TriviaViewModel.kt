package com.ulpgc.EmailGame.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ulpgc.EmailGame.model.trivia.Question
import com.ulpgc.EmailGame.model.trivia.TRIVIA_QUESTIONS
import com.ulpgc.EmailGame.model.trivia.TriviaRules
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** Lo que la pantalla de trivia necesita pintar. */
data class TriviaUiState(
    /** Las preguntas de esta partida (elegidas al azar). */
    val questions: List<Question> = emptyList(),
    val questionIndex: Int = 0,
    val secondsLeft: Int = TriviaRules.SECONDS_PER_QUESTION,
    /** Opción que ha pulsado el jugador en la pregunta actual, o null si aún no ha respondido. */
    val selectedOption: Int? = null,
    /** true si se acabó el tiempo de la pregunta actual sin responder. */
    val timedOut: Boolean = false,
    /** Puntos ganados con la última respuesta (para mostrar "+80"). */
    val lastPoints: Int = 0,
    val correctCount: Int = 0,
    val score: Int = 0,
) {
    val totalQuestions: Int get() = questions.size

    /** La pregunta actual, o null si ya se respondieron todas. */
    val currentQuestion: Question? get() = questions.getOrNull(questionIndex)
    val isFinished: Boolean get() = questions.isNotEmpty() && currentQuestion == null

    /** Ya se ha respondido (o se acabó el tiempo): se muestran los colores y el botón "Siguiente". */
    val isAnswered: Boolean get() = selectedOption != null || timedOut
    val isLastQuestion: Boolean get() = questionIndex == questions.lastIndex
}

class TriviaViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(
        TriviaUiState(questions = TriviaRules.pickQuestions(TRIVIA_QUESTIONS))
    )
    val uiState: StateFlow<TriviaUiState> = _uiState.asStateFlow()

    private var timerJob: Job? = null

    init {
        startTimer()
    }

    /** El jugador ha pulsado la opción [optionIndex]. Solo cuenta la primera respuesta. */
    fun onAnswer(optionIndex: Int) {
        val state = _uiState.value
        val question = state.currentQuestion ?: return
        if (state.isAnswered) return

        timerJob?.cancel() // el tiempo se para mientras se ve si ha acertado
        val isCorrect = optionIndex == question.correctIndex
        val points = TriviaRules.pointsFor(isCorrect, state.secondsLeft)
        _uiState.update {
            it.copy(
                selectedOption = optionIndex,
                lastPoints = points,
                correctCount = it.correctCount + if (isCorrect) 1 else 0,
                score = it.score + points,
            )
        }
    }

    /** "Siguiente": pasa a la próxima pregunta (o a los resultados si era la última). */
    fun onNext() {
        if (!_uiState.value.isAnswered) return
        _uiState.update {
            it.copy(
                questionIndex = it.questionIndex + 1,
                secondsLeft = TriviaRules.SECONDS_PER_QUESTION,
                selectedOption = null,
                timedOut = false,
                lastPoints = 0,
            )
        }
        if (!_uiState.value.isFinished) startTimer()
    }

    /** Cuenta atrás de la pregunta actual, segundo a segundo. Al llegar a 0, cuenta como fallo. */
    private fun startTimer() {
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            while (_uiState.value.secondsLeft > 0) {
                delay(1_000)
                _uiState.update { it.copy(secondsLeft = it.secondsLeft - 1) }
            }
            _uiState.update { it.copy(timedOut = true, lastPoints = 0) }
        }
    }
}
