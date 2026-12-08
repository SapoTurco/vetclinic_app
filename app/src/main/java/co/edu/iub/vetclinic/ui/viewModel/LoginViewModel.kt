package co.edu.iub.vetclinic.ui.viewModel

import co.edu.iub.vetclinic.ui.state.LoginUiState

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import co.edu.iub.vetclinic.domain.usecase.LoginUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class LoginViewModel @Inject constructor(
    private val loginUseCase: LoginUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    fun onCorreoChange(value: String) {
        _uiState.update { it.copy(correo = value, correoError = null, error = null) }
    }

    fun onPasswordChange(value: String) {
        _uiState.update { it.copy(password = value, passwordError = null, error = null) }
    }

    fun togglePasswordVisibility() {
        _uiState.update { it.copy(passwordVisible = !it.passwordVisible) }
    }

    fun clearError() {
        _uiState.update { it.copy(error = null) }
    }

    fun iniciarSesion() {
        val state = _uiState.value
        val correo = state.correo.trim()
        val correoError = when {
            correo.isBlank() -> "Ingresa tu correo electrónico."
            !correo.contains("@") -> "Ingresa un correo electrónico válido."
            else -> null
        }
        val passwordError = if (state.password.isBlank()) "Ingresa tu contraseña." else null
        if (correoError != null || passwordError != null) {
            _uiState.update {
                it.copy(
                    correoError = correoError,
                    passwordError = passwordError,
                    error = null
                )
            }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(loading = true, error = null) }
            loginUseCase(correo, state.password)
                .onFailure { error ->
                    _uiState.update {
                        it.copy(loading = false, error = error.message ?: "No se pudo iniciar sesión.")
                    }
                }
                .onSuccess {
                    _uiState.update { it.copy(loading = false) }
                }
        }
    }
}
