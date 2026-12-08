package co.edu.iub.vetclinic.ui.viewModel

import co.edu.iub.vetclinic.ui.state.PerfilUiState

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import co.edu.iub.vetclinic.domain.usecase.ActualizarContactoUseCase
import co.edu.iub.vetclinic.domain.usecase.GetMiPerfilUseCase
import co.edu.iub.vetclinic.domain.usecase.LogoutUseCase
import co.edu.iub.vetclinic.domain.usecase.ObserveSessionUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class PerfilViewModel @Inject constructor(
    private val getMiPerfil: GetMiPerfilUseCase,
    private val actualizarContacto: ActualizarContactoUseCase,
    private val logout: LogoutUseCase,
    observeSession: ObserveSessionUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(PerfilUiState())
    val uiState: StateFlow<PerfilUiState> = _uiState.asStateFlow()

    private val emailRegex = Regex("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")

    init {
        viewModelScope.launch {
            observeSession().collect { session ->
                _uiState.update { it.copy(session = session) }
            }
        }
        cargar()
    }

    fun cargar() {
        viewModelScope.launch {
            _uiState.update { it.copy(loading = true, error = null) }
            getMiPerfil()
                .onSuccess { cliente ->
                    _uiState.update { it.copy(loading = false, cliente = cliente) }
                }
                .onFailure { error ->
                    _uiState.update {
                        it.copy(loading = false, error = error.message ?: "No se pudo cargar el perfil.")
                    }
                }
        }
    }

    fun cerrarSesion() {
        viewModelScope.launch {
            _uiState.update { it.copy(cerrando = true) }
            logout()
        }
    }

    fun abrirEdicion() {
        val cliente = _uiState.value.cliente ?: return
        _uiState.update {
            it.copy(
                editando = true,
                telefono = cliente.telefono.orEmpty(),
                correoContacto = cliente.correo.orEmpty(),
                telefonoError = null,
                correoError = null,
                mensaje = null,
                error = null
            )
        }
    }

    fun cerrarEdicion() = _uiState.update {
        it.copy(
            editando = false,
            telefonoError = null,
            correoError = null,
            error = null
        )
    }

    fun onTelefonoChange(value: String) = _uiState.update {
        it.copy(
            telefono = value.filter { c -> c.isDigit() }.take(15),
            telefonoError = null,
            error = null
        )
    }

    fun onCorreoContactoChange(value: String) = _uiState.update {
        it.copy(correoContacto = value, correoError = null, error = null)
    }

    fun guardarContacto() {
        val state = _uiState.value
        val telefono = state.telefono.trim()
        val telefonoError = when {
            telefono.isBlank() -> "Ingresa tu número de celular."
            !telefono.matches(Regex("[0-9]{7,15}")) ->
                "El teléfono debe tener entre 7 y 15 dígitos."
            else -> null
        }
        val correo = state.correoContacto.trim()
        val correoError = if (correo.isNotBlank() && !correo.matches(emailRegex)) {
            "Ingresa un correo electrónico válido."
        } else {
            null
        }
        if (telefonoError != null || correoError != null) {
            _uiState.update {
                it.copy(telefonoError = telefonoError, correoError = correoError, error = null)
            }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(guardando = true, error = null, mensaje = null) }
            actualizarContacto(telefono, correo)
                .onSuccess { cliente ->
                    _uiState.update {
                        it.copy(
                            guardando = false,
                            editando = false,
                            cliente = cliente,
                            telefono = cliente.telefono.orEmpty(),
                            correoContacto = cliente.correo.orEmpty(),
                            mensaje = "Datos de contacto actualizados."
                        )
                    }
                }
                .onFailure { error ->
                    _uiState.update {
                        it.copy(
                            guardando = false,
                            error = error.message ?: "No se pudieron guardar los datos de contacto."
                        )
                    }
                }
        }
    }
}
