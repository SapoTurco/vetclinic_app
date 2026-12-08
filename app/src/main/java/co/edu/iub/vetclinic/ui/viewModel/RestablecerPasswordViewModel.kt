package co.edu.iub.vetclinic.ui.viewModel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import co.edu.iub.vetclinic.domain.usecase.RestablecerPasswordUseCase
import co.edu.iub.vetclinic.ui.state.RestablecerPasswordUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class RestablecerPasswordViewModel @Inject constructor(
    private val restablecerPassword: RestablecerPasswordUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(RestablecerPasswordUiState())
    val uiState: StateFlow<RestablecerPasswordUiState> = _uiState.asStateFlow()

    fun onTokenChange(value: String) = _uiState.update {
        // Permite pegar el enlace completo; solo se guarda el valor del token.
        val limpio = if (value.contains("token=")) {
            value.substringAfter("token=").substringBefore("&").trim()
        } else {
            value.trim()
        }
        it.copy(token = limpio, error = null)
    }

    fun onPasswordChange(value: String) = _uiState.update {
        it.copy(password = value, passwordError = null, confirmPasswordError = null, error = null)
    }

    fun onConfirmPasswordChange(value: String) = _uiState.update {
        it.copy(confirmPassword = value, confirmPasswordError = null, error = null)
    }

    fun togglePasswordVisibility() = _uiState.update {
        it.copy(passwordVisible = !it.passwordVisible)
    }

    fun restablecer() {
        val state = _uiState.value
        if (state.token.isBlank()) {
            _uiState.update {
                it.copy(
                    error = "El enlace no contiene un código válido. Solicita un nuevo correo de recuperación."
                )
            }
            return
        }
        val passwordError = when {
            state.password.isBlank() -> "Ingresa una nueva contraseña."
            state.password.length < 8 -> "La contraseña debe tener mínimo 8 caracteres."
            else -> null
        }
        val confirmPasswordError = when {
            state.confirmPassword.isBlank() -> "Confirma la nueva contraseña."
            state.password != state.confirmPassword -> "Las contraseñas no coinciden."
            else -> null
        }
        if (listOf(passwordError, confirmPasswordError).any { it != null }) {
            _uiState.update {
                it.copy(
                    passwordError = passwordError,
                    confirmPasswordError = confirmPasswordError,
                    error = null
                )
            }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(loading = true, error = null) }
            restablecerPassword(state.token, state.password)
                .onSuccess {
                    _uiState.update {
                        it.copy(
                            loading = false,
                            restablecida = true,
                            password = "",
                            confirmPassword = ""
                        )
                    }
                }
                .onFailure { error ->
                    _uiState.update {
                        it.copy(
                            loading = false,
                            error = error.message
                                ?: "No pudimos actualizar la contraseña. Inténtalo de nuevo."
                        )
                    }
                }
        }
    }
}
