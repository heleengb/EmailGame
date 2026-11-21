package com.ulpgc.EmailGame.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ulpgc.EmailGame.R
import com.ulpgc.EmailGame.model.User
import com.ulpgc.EmailGame.model.repository.AuthException
import com.ulpgc.EmailGame.model.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** Longitud mínima de la contraseña al crear una cuenta. */
const val MIN_PASSWORD_LENGTH = 8

private val EMAIL_REGEX = Regex("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")

/** La pantalla de acceso tiene dos modos: iniciar sesión o crear cuenta. */
enum class AuthMode { LOGIN, REGISTER }

/** Todo lo que la pantalla de acceso necesita pintar. */
data class AuthUiState(
    val mode: AuthMode = AuthMode.LOGIN,
    val name: String = "",
    val email: String = "",
    val password: String = "",
    val isLoading: Boolean = false,
    /** Mensaje de error (en rojo). */
    val error: UiText? = null,
    /** Mensaje informativo (p. ej. "te hemos enviado un correo"). */
    val info: UiText? = null,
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

    fun onNameChange(value: String) {
        if (value.length > User.NAME_MAX_LENGTH) return // no deja escribir más del máximo
        _uiState.update { it.copy(name = value, error = null, info = null) }
    }
    fun onEmailChange(value: String) = _uiState.update { it.copy(email = value, error = null, info = null) }
    fun onPasswordChange(value: String) = _uiState.update { it.copy(password = value, error = null, info = null) }

    /** Cambia entre "Iniciar sesión" y "Crear cuenta". */
    fun onToggleMode() = _uiState.update {
        it.copy(
            mode = if (it.mode == AuthMode.LOGIN) AuthMode.REGISTER else AuthMode.LOGIN,
            error = null,
            info = null,
        )
    }

    fun onSubmit() {
        val state = _uiState.value
        if (!state.canSubmit) return

        val email = state.email.trim()
        val name = User.cleanName(state.name)
        val validationError = when {
            state.mode == AuthMode.REGISTER && !User.isValidName(name) ->
                UiText.Res(R.string.error_name_length, listOf(User.NAME_MIN_LENGTH, User.NAME_MAX_LENGTH))
            !EMAIL_REGEX.matches(email) -> UiText.Res(R.string.error_invalid_email)
            state.mode == AuthMode.REGISTER && state.password.length < MIN_PASSWORD_LENGTH ->
                UiText.Res(R.string.error_password_too_short, listOf(MIN_PASSWORD_LENGTH))
            else -> null
        }
        if (validationError != null) {
            _uiState.update { it.copy(error = validationError) }
            return
        }

        _uiState.update { it.copy(isLoading = true, error = null, info = null) }
        viewModelScope.launch {
            val result = when (state.mode) {
                AuthMode.LOGIN -> authRepository.login(email, state.password)
                AuthMode.REGISTER -> authRepository.register(name, email, state.password)
            }
            result
                // Si va bien, isLoggedIn pasa a true y la app cambia de pantalla sola
                .onSuccess { _uiState.value = AuthUiState() }
                .onFailure { e -> _uiState.update { it.copy(isLoading = false, error = e.toUiText()) } }
        }
    }

    /** "He olvidado la contraseña": envía el correo de recuperación al email escrito. */
    fun onForgotPassword() {
        val email = _uiState.value.email.trim()
        if (!EMAIL_REGEX.matches(email)) {
            _uiState.update {
                it.copy(error = UiText.Res(R.string.error_forgot_needs_email), info = null)
            }
            return
        }

        _uiState.update { it.copy(isLoading = true, error = null, info = null) }
        viewModelScope.launch {
            authRepository.sendPasswordReset(email)
                .onSuccess {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            info = UiText.Res(R.string.info_reset_email_sent),
                        )
                    }
                }
                .onFailure { e -> _uiState.update { it.copy(isLoading = false, error = e.toUiText()) } }
        }
    }

    fun logout() {
        authRepository.logout()
        _uiState.value = AuthUiState()
    }
}

/** El mensaje de un error del repositorio, o uno genérico si no lo conocemos. */
private fun Throwable.toUiText(): UiText =
    UiText.Res((this as? AuthException)?.messageRes ?: R.string.error_generic)
