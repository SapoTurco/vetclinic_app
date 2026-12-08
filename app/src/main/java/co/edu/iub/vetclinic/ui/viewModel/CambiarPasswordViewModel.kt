package co.edu.iub.vetclinic.ui.viewModel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import co.edu.iub.vetclinic.domain.usecase.CambiarPasswordUseCase
import co.edu.iub.vetclinic.ui.state.CambiarPasswordUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CambiarPasswordViewModel @Inject constructor(
    private val cambiarPassword: CambiarPasswordUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(CambiarPasswordUiState())
    val uiState: StateFlow<CambiarPasswordUiState> = _uiState.asStateFlow()

    fun onPasswordActualChange(value: String) = _uiState.update {
        it.copy(passwordActual = value, passwordActualError = null, error = null)
    }

    fun onNuevaPasswordChange(value: String) = _uiState.update {
        it.copy(nuevaPassword = value, nuevaPasswordError = null, confirmPasswordError = null, error = null)
    }

    fun onConfirmPasswordChange(value: String) = _uiState.update {
        it.copy(confirmPassword = value, confirmPasswordError = null, error = null)
    }

    fun togglePasswordVisibility() = _uiState.update {
        it.copy(passwordVisible = !it.passwordVisible)
    }

    fun guardar() {
        val state = _uiState.value
        val passwordActualError = if (state.passwordActual.isBlank()) {
            "Ingresa tu contraseña actual."
        } else {
            null
        }
        val nuevaPasswordError = when {
            state.nuevaPassword.isBlank() -> "Ingresa la nueva contraseña."
            state.nuevaPassword.length < 8 -> "La contraseña debe tener mínimo 8 caracteres."
            else -> null
        }
        val confirmPasswordError = when {
            state.confirmPassword.isBlank() -> "Confirma la nueva contraseña."
            state.nuevaPassword != state.confirmPassword -> "Las contraseñas no coinciden."
            else -> null
        }
        if (listOf(passwordActualError, nuevaPasswordError, confirmPasswordError).any { it != null }) {
            _uiState.update {
                it.copy(
                    passwordActualError = passwordActualError,
                    nuevaPasswordError = nuevaPasswordError,
                    confirmPasswordError = confirmPasswordError,
                    error = null
                )
            }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(loading = true, error = null) }
            cambiarPassword(state.passwordActual, state.nuevaPassword)
                .onSuccess {
                    _uiState.update {
                        it.copy(
                            loading = false,
                            guardado = true,
                            passwordActual = "",
                            nuevaPassword = "",
                            confirmPassword = ""
                        )
                    }
                }
                .onFailure { error ->
                    _uiState.update {
                        it.copy(
                            loading = false,
                            error = error.message ?: "No se pudo cambiar la contraseña."
                        )
                    }
                }
        }
    }
}
