package com.ulpgc.EmailGame.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ulpgc.EmailGame.model.DailyChallenge
import com.ulpgc.EmailGame.model.TODAY_CHALLENGE
import com.ulpgc.EmailGame.model.repository.UserRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.Duration
import java.time.LocalDate
import java.time.LocalDateTime

/** Todo lo que la pantalla principal necesita pintar. */
data class HomeUiState(
    val streakDays: Int = 0,
    val challenge: DailyChallenge = TODAY_CHALLENGE,
    val challengeHoursLeft: Int = hoursLeftToday(),
)

class HomeViewModel(
    userRepository: UserRepository = UserRepository(),
) : ViewModel() {

    init {
        // Cuentas antiguas: guardar su ID público para que se las pueda añadir como amigas
        viewModelScope.launch { runCatching { userRepository.ensurePublicIdSaved() } }
    }

    /** Se actualiza solo cuando cambia la racha en Firestore (p. ej. al terminar una partida). */
    val uiState: StateFlow<HomeUiState> = userRepository.observeStreak()
        .map { streak ->
            HomeUiState(
                streakDays = streak.visibleDays(LocalDate.now()),
                challengeHoursLeft = hoursLeftToday(),
            )
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), HomeUiState())
}

/** Horas que faltan para que termine el día (y con él, el reto). Mínimo 1. */
private fun hoursLeftToday(now: LocalDateTime = LocalDateTime.now()): Int {
    val midnight = now.toLocalDate().plusDays(1).atStartOfDay()
    val minutes = Duration.between(now, midnight).toMinutes()
    return ((minutes + 59) / 60).toInt().coerceAtLeast(1)
}
