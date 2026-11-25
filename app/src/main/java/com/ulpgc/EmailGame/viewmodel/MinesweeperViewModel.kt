package com.ulpgc.EmailGame.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ulpgc.EmailGame.model.minesweeper.MinesweeperBoard
import com.ulpgc.EmailGame.model.minesweeper.MinesweeperRules
import com.ulpgc.EmailGame.model.minesweeper.MinesweeperStatus
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** Lo que la pantalla del Buscaminas necesita pintar. */
data class MinesweeperUiState(
    val board: MinesweeperBoard = MinesweeperRules.newBoard(),
    val seconds: Int = 0,
    /** true: tocar una casilla pone/quita bandera en vez de descubrirla. */
    val flagMode: Boolean = false,
) {
    val isFinished: Boolean get() = board.status != MinesweeperStatus.PLAYING
    val minesLeft: Int get() = board.mineCount - board.flagsPlaced
    val score: Int get() = MinesweeperRules.score(board, seconds)
}

class MinesweeperViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(MinesweeperUiState())
    val uiState: StateFlow<MinesweeperUiState> = _uiState.asStateFlow()

    private var timerJob: Job? = null

    /** Toque normal: descubre (o pone bandera si está activado el modo bandera). */
    fun onCellTap(row: Int, col: Int) {
        if (_uiState.value.flagMode) onCellLongPress(row, col) else reveal(row, col)
    }

    /** Pulsación larga: siempre pone o quita bandera. */
    fun onCellLongPress(row: Int, col: Int) {
        _uiState.update { it.copy(board = it.board.toggleFlag(row, col)) }
    }

    /** Empieza otra partida desde cero (tablero nuevo y reloj a 0). */
    fun onPlayAgain() {
        timerJob?.cancel()
        timerJob = null
        _uiState.value = MinesweeperUiState()
    }

    fun onToggleFlagMode() {
        _uiState.update { it.copy(flagMode = !it.flagMode) }
    }

    private fun reveal(row: Int, col: Int) {
        _uiState.update { it.copy(board = it.board.reveal(row, col)) }
        val state = _uiState.value
        when {
            state.isFinished -> timerJob?.cancel()
            timerJob == null -> startTimer() // el reloj empieza con el primer toque
        }
    }

    private fun startTimer() {
        timerJob = viewModelScope.launch {
            while (true) {
                delay(1_000)
                _uiState.update { it.copy(seconds = it.seconds + 1) }
            }
        }
    }
}
