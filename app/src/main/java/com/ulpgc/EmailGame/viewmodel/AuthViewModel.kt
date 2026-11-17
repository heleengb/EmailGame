package com.ulpgc.EmailGame.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ulpgc.EmailGame.model.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** La pantalla de acceso tiene dos modos: iniciar sesión o crear cuenta. */
enum class AuthMode { LOGIN, REGISTER }

/** Todo lo que la pantalla de acceso necesita pintar. */
data class AuthUiState(
    val mode: AuthMode = AuthMode.LOGIN,
    val name: String = "",
    val email: String = "",
    val password: String = "",
    val isLoading: Boolean = false,
    val error: String? = null,
) {
    /** El botón solo se activa si los campos necesarios están rellenos. */
    val canSubmit: Boolean
        get() = !isLoading &&
            email.isNotBlank() &&
            password.isNotBlank() &&
            (mode == AuthMode.LOGIN || name.isNotBlank())
}

class AuthViewModel(
    private val authRepository: AuthRepository = AuthRepository(),
) : ViewModel() {

    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    /** true si hay sesión iniciada. La app lo usa para decidir si muestra el login o el menú. */
    val isLoggedIn: StateFlow<Boolean> = authRepository.isLoggedIn.stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = authRepository.currentUserId != null,
    )

    // --- Eventos que llegan desde la View ---

    fun onNameChange(value: String) = _uiState.update { it.copy(name = value, error = null) }
    fun onEmailChange(value: String) = _uiState.update { it.copy(email = value, error = null) }
    fun onPasswordChange(value: String) = _uiState.update { it.copy(password = value, error = null) }

    /** Cambia entre "Iniciar sesión" y "Crear cuenta". */
    fun onToggleMode() = _uiState.update {
        it.copy(
            mode = if (it.mode == AuthMode.LOGIN) AuthMode.REGISTER else AuthMode.LOGIN,
            error = null,
        )
    }

    fun onSubmit() {
        val state = _uiState.value
        if (!state.canSubmit) return

        _uiState.update { it.copy(isLoading = true, error = null) }
        viewModelScope.launch {
            val email = state.email.trim()
            val result = when (state.mode) {
                AuthMode.LOGIN -> authRepository.login(email, state.password)
                AuthMode.REGISTER -> authRepository.register(state.name.trim(), email, state.password)
            }
            result
                // Si va bien, isLoggedIn pasa a true y la app cambia de pantalla sola
                .onSuccess { _uiState.value = AuthUiState() }
                .onFailure { e -> _uiState.update { it.copy(isLoading = false, error = e.message) } }
        }
    }

    fun logout() {
        authRepository.logout()
        _uiState.value = AuthUiState()
    }
}
