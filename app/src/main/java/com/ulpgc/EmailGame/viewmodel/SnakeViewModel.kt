package com.ulpgc.EmailGame.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ulpgc.EmailGame.model.snake.Direction
import com.ulpgc.EmailGame.model.snake.SnakeGame
import com.ulpgc.EmailGame.model.snake.SnakeRules
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** Lo que la pantalla del Snake necesita pintar. */
data class SnakeUiState(
    val game: SnakeGame = SnakeGame.new(SnakeRules.COLS, SnakeRules.ROWS),
    /** La serpiente no se mueve hasta que el jugador elige la primera dirección. */
    val isStarted: Boolean = false,
) {
    val score: Int get() = SnakeRules.score(game)
    val isFinished: Boolean get() = game.isOver
}

class SnakeViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(SnakeUiState())
    val uiState: StateFlow<SnakeUiState> = _uiState.asStateFlow()

    private var loopJob: Job? = null

    /** El jugador desliza el dedo o pulsa una flecha. */
    fun onDirection(direction: Direction) {
        _uiState.update { it.copy(game = it.game.turn(direction), isStarted = true) }
        if (loopJob == null) startLoop()
    }

    /** Empieza otra partida: serpiente nueva, quieta hasta que el jugador elija dirección. */
    fun onPlayAgain() {
        loopJob?.cancel()
        loopJob = null
        _uiState.value = SnakeUiState()
    }

    /** Mueve la serpiente cada pocos milisegundos (cada vez más rápido) hasta que choca. */
    private fun startLoop() {
        loopJob = viewModelScope.launch {
            while (!_uiState.value.isFinished) {
                delay(SnakeRules.tickMillis(_uiState.value.game.foodEaten))
                _uiState.update { it.copy(game = it.game.step()) }
            }
        }
    }
}
