package com.ulpgc.EmailGame.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ulpgc.EmailGame.R
import com.ulpgc.EmailGame.model.FriendRequest
import com.ulpgc.EmailGame.model.SendRequestResult
import com.ulpgc.EmailGame.model.User
import com.ulpgc.EmailGame.model.repository.FriendRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** Mensaje bajo el buscador (en lila si va bien, en rojo si no). */
data class SearchMessage(val text: UiText, val isError: Boolean)

/** Todo lo que el panel "Gestionar amigos" necesita pintar. */
data class ManageFriendsUiState(
    val searchInput: String = "",
    val isSearching: Boolean = false,
    val searchMessage: SearchMessage? = null,
    val friends: List<User> = emptyList(),
    val incoming: List<FriendRequest> = emptyList(),
    val outgoing: List<FriendRequest> = emptyList(),
    /** IDs (de amigo o de solicitud) con una acción en curso: sus botones se desactivan. */
    val busyIds: Set<String> = emptySet(),
    /** Amigo pendiente de confirmar su eliminación (se muestra el diálogo), o null. */
    val friendToRemove: User? = null,
    /** Error de la última acción (aceptar, rechazar, eliminar...). */
    val actionError: UiText? = null,
)

class ManageFriendsViewModel(
    private val friendRepository: FriendRepository = FriendRepository(),
) : ViewModel() {

    private val _uiState = MutableStateFlow(ManageFriendsUiState())
    val uiState: StateFlow<ManageFriendsUiState> = _uiState.asStateFlow()

    init {
        // Las tres listas se actualizan solas en cuanto cambian en Firestore
        viewModelScope.launch {
            friendRepository.observeFriends().collect { list -> _uiState.update { it.copy(friends = list) } }
        }
        viewModelScope.launch {
            friendRepository.observeIncomingRequests().collect { list -> _uiState.update { it.copy(incoming = list) } }
        }
        viewModelScope.launch {
            friendRepository.observeOutgoingRequests().collect { list -> _uiState.update { it.copy(outgoing = list) } }
        }
    }

    // --- Buscar y enviar solicitud ---

    fun onSearchInputChange(value: String) =
        _uiState.update { it.copy(searchInput = value, searchMessage = null) }

    fun onSearch() {
        val input = _uiState.value.searchInput
        if (input.isBlank() || _uiState.value.isSearching) return

        _uiState.update { it.copy(isSearching = true, searchMessage = null) }
        viewModelScope.launch {
            val message = try {
                when (friendRepository.sendRequest(input)) {
                    SendRequestResult.SENT -> SearchMessage(UiText.Res(R.string.send_sent), isError = false)
                    SendRequestResult.ACCEPTED -> SearchMessage(UiText.Res(R.string.send_accepted), isError = false)
                    SendRequestResult.INVALID_ID -> SearchMessage(UiText.Res(R.string.send_invalid_id), isError = true)
                    SendRequestResult.NOT_FOUND -> SearchMessage(UiText.Res(R.string.send_not_found), isError = true)
                    SendRequestResult.IS_YOURSELF -> SearchMessage(UiText.Res(R.string.send_yourself), isError = true)
                    SendRequestResult.ALREADY_FRIENDS -> SearchMessage(UiText.Res(R.string.send_already_friends), isError = true)
                    SendRequestResult.ALREADY_SENT -> SearchMessage(UiText.Res(R.string.send_already_sent), isError = true)
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                SearchMessage(UiText.Res(R.string.friends_action_error), isError = true)
            }
            _uiState.update {
                it.copy(
                    isSearching = false,
                    searchMessage = message,
                    // Si ha ido bien, se vacía el buscador para añadir a otro
                    searchInput = if (message.isError) it.searchInput else "",
                )
            }
        }
    }

    // --- Solicitudes ---

    fun onAccept(request: FriendRequest) = runAction(request.id) { friendRepository.accept(request) }

    /** Rechazar una recibida o cancelar una enviada: en los dos casos se borra. */
    fun onDeleteRequest(request: FriendRequest) = runAction(request.id) { friendRepository.deleteRequest(request) }

    // --- Eliminar amigo (con confirmación) ---

    fun onRemoveClick(friend: User) = _uiState.update { it.copy(friendToRemove = friend) }

    fun onRemoveDismiss() = _uiState.update { it.copy(friendToRemove = null) }

    fun onRemoveConfirm() {
        val friend = _uiState.value.friendToRemove ?: return
        _uiState.update { it.copy(friendToRemove = null) }
        runAction(friend.uid) { friendRepository.removeFriend(friend.uid) }
    }

    /**
     * Ejecuta una acción sobre un amigo o solicitud: desactiva sus botones mientras tanto
     * y muestra un error si falla. Las listas se actualizan solas al cambiar en Firestore.
     */
    private fun runAction(id: String, action: suspend () -> Unit) {
        if (id in _uiState.value.busyIds) return
        _uiState.update { it.copy(busyIds = it.busyIds + id, actionError = null) }
        viewModelScope.launch {
            try {
                action()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update { it.copy(actionError = UiText.Res(R.string.friends_action_error)) }
            } finally {
                _uiState.update { it.copy(busyIds = it.busyIds - id) }
            }
        }
    }
}
