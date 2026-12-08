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

    fun onTipoDocumentoChange(value: TipoDocumento) = _uiState.update {
        it.copy(tipoDocumento = value, numeroDocumento = "", numeroDocumentoError = null, error = null)
    }
    fun onNumeroDocumentoChange(value: String) = _uiState.update { state ->
        val limpio = if (state.tipoDocumento == TipoDocumento.PASAPORTE) {
            value.filter { it.isLetterOrDigit() }.take(30)
        } else {
            val maximo = if (state.tipoDocumento == TipoDocumento.CC) 10 else 7
            value.filter { it.isDigit() }.take(maximo)
        }
        state.copy(numeroDocumento = limpio, numeroDocumentoError = null, error = null)
    }
    fun onPrimerNombreChange(value: String) = _uiState.update {
        it.copy(primerNombre = value, primerNombreError = null, error = null)
    }
    fun onSegundoNombreChange(value: String) = _uiState.update {
        it.copy(segundoNombre = value, error = null)
    }
    fun onPrimerApellidoChange(value: String) = _uiState.update {
        it.copy(primerApellido = value, primerApellidoError = null, error = null)
    }
    fun onSegundoApellidoChange(value: String) = _uiState.update {
        it.copy(segundoApellido = value, error = null)
    }
    fun onTelefonoChange(value: String) = _uiState.update {
        it.copy(
            telefono = value.filter { c -> c.isDigit() }.take(15),
            telefonoError = null,
            error = null
        )
    }
    fun onDireccionChange(value: String) = _uiState.update {
        it.copy(direccion = value, error = null)
    }
    fun onEmailChange(value: String) = _uiState.update {
        it.copy(email = value, emailError = null, error = null)
    }
    fun onPasswordChange(value: String) = _uiState.update {
        it.copy(
            password = value,
            passwordError = null,
            confirmPasswordError = null,
            error = null
        )
    }
    fun onConfirmPasswordChange(value: String) = _uiState.update {
        it.copy(confirmPassword = value, confirmPasswordError = null, error = null)
    }
    fun togglePasswordVisibility() = _uiState.update { it.copy(passwordVisible = !it.passwordVisible) }
    fun clearError() = _uiState.update { it.copy(error = null) }

    fun registrarse() {
        val state = _uiState.value
        val validado = validar(state)
        val hayErrores = listOf(
            validado.numeroDocumentoError,
            validado.primerNombreError,
            validado.primerApellidoError,
            validado.telefonoError,
            validado.emailError,
            validado.passwordError,
            validado.confirmPasswordError
        ).any { it != null }
        if (hayErrores) {
            _uiState.value = validado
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

    private fun validar(state: RegisterUiState): RegisterUiState {
        val documento = state.numeroDocumento.trim()
        val documentoError = when {
            documento.isBlank() -> "Ingresa el número de documento."
            state.tipoDocumento == TipoDocumento.CC &&
                !documento.matches(Regex("[0-9]{1,10}")) ->
                "La cédula debe tener entre 1 y 10 dígitos."
            state.tipoDocumento == TipoDocumento.CE &&
                !documento.matches(Regex("[0-9]{1,7}")) ->
                "La cédula de extranjería debe tener entre 1 y 7 dígitos."
            state.tipoDocumento == TipoDocumento.PASAPORTE &&
                !documento.matches(Regex("[a-zA-Z0-9]{1,30}")) ->
                "El pasaporte debe tener entre 1 y 30 caracteres alfanuméricos."
            else -> null
        }
        val telefono = state.telefono.trim()
        val telefonoError = when {
            telefono.isBlank() -> "Ingresa tu teléfono."
            !telefono.matches(Regex("[0-9]{7,15}")) ->
                "El teléfono debe tener entre 7 y 15 dígitos."
            else -> null
        }
        val email = state.email.trim()
        val emailError = when {
            email.isBlank() -> "Ingresa tu correo electrónico."
            !email.matches(emailRegex) -> "Ingresa un correo electrónico válido."
            else -> null
        }
        val passwordError = when {
            state.password.isBlank() -> "Ingresa una contraseña."
            state.password.length < 8 -> "La contraseña debe tener mínimo 8 caracteres."
            else -> null
        }
        val confirmPasswordError = when {
            state.confirmPassword.isBlank() -> "Confirma tu contraseña."
            state.password != state.confirmPassword -> "Las contraseñas no coinciden."
            else -> null
        }
        return state.copy(
            numeroDocumentoError = documentoError,
            primerNombreError = if (state.primerNombre.isBlank()) {
                "Ingresa tu primer nombre."
            } else {
                null
            },
            primerApellidoError = if (state.primerApellido.isBlank()) {
                "Ingresa tu primer apellido."
            } else {
                null
            },
            telefonoError = telefonoError,
            emailError = emailError,
            passwordError = passwordError,
            confirmPasswordError = confirmPasswordError,
            error = null
        )
    }
}
