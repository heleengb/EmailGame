package com.ulpgc.EmailGame.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ulpgc.EmailGame.R
import com.ulpgc.EmailGame.model.RankingEntry
import com.ulpgc.EmailGame.model.RankingPeriod
import com.ulpgc.EmailGame.model.repository.AuthRepository
import com.ulpgc.EmailGame.model.repository.LeaderboardRepository
import com.ulpgc.EmailGame.model.repository.UserRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** Con quién se compara: con mis amigos o con cualquier jugador de la app. */
enum class RankingScope { FRIENDS, GLOBAL }

/** Una fila de la tabla, ya lista para pintar. */
data class RankingRow(
    val position: Int,
    val name: String,
    /** ID público del jugador (en tu fila se muestra "Tu perfil"). */
    val publicId: String,
    val points: Int,
    val isMe: Boolean,
)

/** Lo que la pantalla de amigos necesita pintar. */
data class FriendsUiState(
    /** Juego cuyo ranking se muestra (el seleccionado en Modo Arcade). */
    val gameId: String? = null,
    val scope: RankingScope = RankingScope.FRIENDS,
    val period: RankingPeriod = RankingPeriod.DAY,
    val isLoading: Boolean = true,
    val rows: List<RankingRow> = emptyList(),
    val friendCount: Int = 0,
    /** Frase de ánimo bajo la tabla (p. ej. "A 210 puntos del top 3"). */
    val motivation: UiText? = null,
    val error: UiText? = null,
    /** true mientras está abierto el panel "Gestionar amigos". */
    val isManageFriendsOpen: Boolean = false,
)

class FriendsViewModel(
    private val authRepository: AuthRepository = AuthRepository(),
    private val userRepository: UserRepository = UserRepository(),
    private val leaderboardRepository: LeaderboardRepository = LeaderboardRepository(),
) : ViewModel() {

    private val _uiState = MutableStateFlow(FriendsUiState())
    val uiState: StateFlow<FriendsUiState> = _uiState.asStateFlow()

    private var loadJob: Job? = null

    // --- Eventos que llegan desde la View ---

    /** La pantalla avisa de qué juego está seleccionado (al entrar o si cambia). Recarga el ranking. */
    fun onGameChange(gameId: String) {
        _uiState.update { it.copy(gameId = gameId) }
        refresh()
    }

    fun onScopeChange(scope: RankingScope) {
        if (scope == _uiState.value.scope) return
        _uiState.update { it.copy(scope = scope) }
        refresh()
    }

    fun onOpenManageFriends() = _uiState.update { it.copy(isManageFriendsOpen = true) }

    /** Al cerrar el panel se recarga el ranking: puede haber amigos nuevos (o alguno menos). */
    fun onCloseManageFriends() {
        _uiState.update { it.copy(isManageFriendsOpen = false) }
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
        val gameId = _uiState.value.gameId ?: return
        val (scope, period) = _uiState.value.let { it.scope to it.period }

        loadJob?.cancel() // si se cambia de pestaña rápido, solo cuenta la última petición
        _uiState.update { it.copy(isLoading = true, error = null) }
        loadJob = viewModelScope.launch {
            try {
                val friendIds = userRepository.getFriendIds()
                val entries = when (scope) {
                    RankingScope.FRIENDS -> leaderboardRepository.getRanking(gameId, friendIds + myUid, period)
                    RankingScope.GLOBAL -> leaderboardRepository.getGlobalRanking(gameId, period)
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
                    it.copy(isLoading = false, error = UiText.Res(R.string.friends_load_error))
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
            publicId = entry.user.publicId,
            points = entry.points,
            isMe = isMe,
        )
    }

/** Frase de ánimo según la posición del usuario. */
private fun motivationFor(entries: List<RankingEntry>, myUid: String, scope: RankingScope): UiText {
    val myIndex = entries.indexOfFirst { it.user.uid == myUid }
    return when {
        scope == RankingScope.FRIENDS && entries.size <= 1 -> UiText.Res(R.string.motivation_add_friends)
        myIndex == -1 -> UiText.Res(R.string.motivation_play_to_enter)
        myIndex == 0 -> UiText.Res(R.string.motivation_first)
        myIndex <= 2 -> UiText.Res(R.string.motivation_top3)
        else -> when (val gap = entries[2].points - entries[myIndex].points) {
            0 -> UiText.Res(R.string.motivation_tied_third)
            else -> UiText.Plural(R.plurals.motivation_gap, gap)
        }
    }
}
