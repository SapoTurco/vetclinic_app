package co.edu.iub.vetclinic.ui.viewModel
import co.edu.iub.vetclinic.ui.state.RegisterUiState

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import co.edu.iub.vetclinic.domain.model.RegisterData
import co.edu.iub.vetclinic.domain.model.TipoDocumento
import co.edu.iub.vetclinic.domain.usecase.RegisterUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject



@HiltViewModel
class RegisterViewModel @Inject constructor(
    private val registerUseCase: RegisterUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(RegisterUiState())
    val uiState: StateFlow<RegisterUiState> = _uiState.asStateFlow()

    private val emailRegex = Regex("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")

    fun onTipoDocumentoChange(value: TipoDocumento) = _uiState.update { it.copy(tipoDocumento = value, error = null) }
    fun onNumeroDocumentoChange(value: String) = _uiState.update { it.copy(numeroDocumento = value, error = null) }
    fun onPrimerNombreChange(value: String) = _uiState.update { it.copy(primerNombre = value, error = null) }
    fun onSegundoNombreChange(value: String) = _uiState.update { it.copy(segundoNombre = value, error = null) }
    fun onPrimerApellidoChange(value: String) = _uiState.update { it.copy(primerApellido = value, error = null) }
    fun onSegundoApellidoChange(value: String) = _uiState.update { it.copy(segundoApellido = value, error = null) }
    fun onTelefonoChange(value: String) = _uiState.update { it.copy(telefono = value.filter { c -> c.isDigit() }, error = null) }
    fun onDireccionChange(value: String) = _uiState.update { it.copy(direccion = value, error = null) }
    fun onEmailChange(value: String) = _uiState.update { it.copy(email = value, error = null) }
    fun onPasswordChange(value: String) = _uiState.update { it.copy(password = value, error = null) }
    fun onConfirmPasswordChange(value: String) = _uiState.update { it.copy(confirmPassword = value, error = null) }
    fun togglePasswordVisibility() = _uiState.update { it.copy(passwordVisible = !it.passwordVisible) }
    fun clearError() = _uiState.update { it.copy(error = null) }

    fun registrarse() {
        val state = _uiState.value
        val error = validar(state)
        if (error != null) {
            _uiState.update { it.copy(error = error) }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(loading = true, error = null) }
            registerUseCase(
                RegisterData(
                    tipoDocumento = state.tipoDocumento,
                    numeroDocumento = state.numeroDocumento.trim(),
                    primerNombre = state.primerNombre.trim(),
                    segundoNombre = state.segundoNombre.trim().takeIf { it.isNotBlank() },
                    primerApellido = state.primerApellido.trim(),
                    segundoApellido = state.segundoApellido.trim().takeIf { it.isNotBlank() },
                    telefono = state.telefono.trim(),
                    direccion = state.direccion.trim().takeIf { it.isNotBlank() },
                    email = state.email.trim(),
                    password = state.password
                )
            )
                .onFailure { error ->
                    _uiState.update {
                        it.copy(loading = false, error = error.message ?: "No se pudo crear la cuenta.")
                    }
                }
                .onSuccess {
                    _uiState.update { it.copy(loading = false) }
                }
        }
    }

    private fun validar(state: RegisterUiState): String? {
        if (state.numeroDocumento.isBlank()) return "Ingresa el número de documento."
        val documentoValido = when (state.tipoDocumento) {
            TipoDocumento.CC -> state.numeroDocumento.matches(Regex("[0-9]{1,10}"))
            TipoDocumento.CE -> state.numeroDocumento.matches(Regex("[0-9]{1,7}"))
            TipoDocumento.PASAPORTE -> state.numeroDocumento.matches(Regex("[a-zA-Z0-9]{1,30}"))
        }
        if (!documentoValido) return "El número de documento no corresponde al tipo seleccionado."
        if (state.primerNombre.isBlank()) return "Ingresa tu primer nombre."
        if (state.primerApellido.isBlank()) return "Ingresa tu primer apellido."
        if (!state.telefono.matches(Regex("[0-9]{7,15}"))) {
            return "El teléfono debe tener entre 7 y 15 dígitos."
        }
        if (!state.email.trim().matches(emailRegex)) return "Ingresa un correo electrónico válido."
        if (state.password.length < 8) return "La contraseña debe tener mínimo 8 caracteres."
        if (state.password != state.confirmPassword) return "Las contraseñas no coinciden."
        return null
    }
}
