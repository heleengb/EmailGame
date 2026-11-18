package com.ulpgc.EmailGame.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ulpgc.EmailGame.model.RankingEntry
import com.ulpgc.EmailGame.model.RankingPeriod
import com.ulpgc.EmailGame.model.repository.AuthRepository
import com.ulpgc.EmailGame.model.repository.RankingRepository
import com.ulpgc.EmailGame.model.repository.UserRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** Con quién se compara: con mis amigos o con todos los jugadores. */
enum class RankingScope { FRIENDS, GLOBAL }

/** Una fila de la tabla, ya lista para pintar. */
data class RankingRow(
    val position: Int,
    val name: String,
    val subtitle: String,
    val points: Int,
    val isMe: Boolean,
)

/** Todo lo que la pantalla de amigos necesita pintar. */
data class FriendsUiState(
    val scope: RankingScope = RankingScope.FRIENDS,
    val period: RankingPeriod = RankingPeriod.DAY,
    val isLoading: Boolean = true,
    val rows: List<RankingRow> = emptyList(),
    val friendCount: Int = 0,
    /** Frase de ánimo bajo la tabla (p. ej. "A 210 puntos del top 3"). */
    val motivation: String? = null,
    val error: String? = null,
)

class FriendsViewModel(
    private val authRepository: AuthRepository = AuthRepository(),
    private val userRepository: UserRepository = UserRepository(),
    private val rankingRepository: RankingRepository = RankingRepository(),
) : ViewModel() {

    private val _uiState = MutableStateFlow(FriendsUiState())
    val uiState: StateFlow<FriendsUiState> = _uiState.asStateFlow()

    private var loadJob: Job? = null

    // --- Eventos que llegan desde la View ---

    fun onScopeChange(scope: RankingScope) {
        if (scope == _uiState.value.scope) return
        _uiState.update { it.copy(scope = scope) }
        refresh()
    }

    fun onPeriodChange(period: RankingPeriod) {
        if (period == _uiState.value.period) return
        _uiState.update { it.copy(period = period) }
        refresh()
    }

    /** Vuelve a cargar el ranking. La pantalla lo llama cada vez que se muestra. */
    fun refresh() {
        val myUid = authRepository.currentUserId ?: return
        val (scope, period) = _uiState.value.let { it.scope to it.period }

        loadJob?.cancel() // si se cambia de pestaña rápido, solo cuenta la última petición
        _uiState.update { it.copy(isLoading = true, error = null) }
        loadJob = viewModelScope.launch {
            try {
                val friendIds = userRepository.getFriendIds()
                val entries = when (scope) {
                    RankingScope.FRIENDS -> rankingRepository.getRanking(friendIds + myUid, period)
                    RankingScope.GLOBAL -> rankingRepository.getGlobalRanking(period)
                }
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        rows = entries.toRows(myUid),
                        friendCount = friendIds.size,
                        motivation = motivationFor(entries, myUid, scope),
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(isLoading = false, error = "No se ha podido cargar la clasificación. Revisa tu conexión.")
                }
            }
        }
    }
}

private fun List<RankingEntry>.toRows(myUid: String): List<RankingRow> =
    mapIndexed { index, entry ->
        val isMe = entry.user.uid == myUid
        RankingRow(
            position = index + 1,
            name = entry.user.name.ifBlank { entry.user.email.substringBefore("@") },
            subtitle = if (isMe) "Tu perfil" else entry.user.publicId,
            points = entry.points,
            isMe = isMe,
        )
    }

/** Frase de ánimo según la posición del usuario. */
private fun motivationFor(entries: List<RankingEntry>, myUid: String, scope: RankingScope): String {
    val myIndex = entries.indexOfFirst { it.user.uid == myUid }
    return when {
        scope == RankingScope.FRIENDS && entries.size <= 1 -> "Añade amigos para empezar el pique."
        myIndex == -1 -> "Juega para entrar en la clasificación."
        myIndex == 0 -> "¡Vas primero! Defiende tu puesto."
        myIndex <= 2 -> "¡Estás en el top 3! A por el primer puesto."
        else -> when (val gap = entries[2].points - entries[myIndex].points) {
            0 -> "¡Empatado con el 3.º! Una partida más y entras en el top 3."
            1 -> "A 1 punto del top 3. ¡Tú puedes!"
            else -> "A $gap puntos del top 3. ¡Tú puedes!"
        }
    }
}
