package com.ulpgc.EmailGame.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ulpgc.EmailGame.model.repository.LeaderboardRepository
import com.ulpgc.EmailGame.model.repository.UserRepository
import kotlinx.coroutines.launch

/**
 * Qué pasa al terminar una partida de cualquier minijuego:
 *  - se apunta la puntuación en el ranking de ESE juego (si mejora alguna marca),
 *  - se actualiza la racha de días seguidos (que es de la app, no de un juego).
 * Se hace en segundo plano: el jugador vuelve al menú sin esperar.
 */
class GameResultViewModel(
    private val leaderboardRepository: LeaderboardRepository = LeaderboardRepository(),
    private val userRepository: UserRepository = UserRepository(),
) : ViewModel() {

    fun onGameFinished(gameId: String, score: Int) {
        viewModelScope.launch {
            runCatching { leaderboardRepository.recordScore(gameId, score) }
                .onFailure { Log.w("EmailGame", "No se pudo guardar la puntuación", it) }
            runCatching { userRepository.recordPlayToday() }
                .onFailure { Log.w("EmailGame", "No se pudo actualizar la racha", it) }
        }
    }
}
