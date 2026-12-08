package co.edu.iub.vetclinic.ui.viewModel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import co.edu.iub.vetclinic.domain.usecase.SolicitarRecuperacionUseCase
import co.edu.iub.vetclinic.ui.state.RecuperarPasswordUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class RecuperarPasswordViewModel @Inject constructor(
    private val solicitarRecuperacion: SolicitarRecuperacionUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(RecuperarPasswordUiState())
    val uiState: StateFlow<RecuperarPasswordUiState> = _uiState.asStateFlow()

    private val emailRegex = Regex("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")

    fun onCorreoChange(value: String) = _uiState.update {
        it.copy(correo = value, correoError = null, error = null, mensaje = null, enviado = false)
    }

    fun enviar() {
        val state = _uiState.value
        val correo = state.correo.trim()
        val correoError = when {
            correo.isBlank() -> "Ingresa tu correo electrónico."
            !correo.matches(emailRegex) -> "Ingresa un correo electrónico válido."
            else -> null
        }
        if (correoError != null) {
            _uiState.update { it.copy(correoError = correoError, error = null) }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(loading = true, correoError = null, error = null) }
            solicitarRecuperacion(correo)
                .onSuccess { mensaje ->
                    _uiState.update {
                        it.copy(loading = false, enviado = true, mensaje = mensaje)
                    }
                }
                .onFailure { error ->
                    _uiState.update {
                        it.copy(
                            loading = false,
                            error = error.message ?: "No pudimos enviar el enlace en este momento."
                        )
                    }
                }
        }
    }
}
