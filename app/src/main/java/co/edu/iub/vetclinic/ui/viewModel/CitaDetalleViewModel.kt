package co.edu.iub.vetclinic.ui.viewModel
import co.edu.iub.vetclinic.ui.state.CitaDetalleUiState

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import co.edu.iub.vetclinic.domain.model.Calificacion
import co.edu.iub.vetclinic.domain.model.Cita
import co.edu.iub.vetclinic.domain.model.EstadoCita
import co.edu.iub.vetclinic.domain.model.Historial
import co.edu.iub.vetclinic.domain.usecase.CancelarCitaUseCase
import co.edu.iub.vetclinic.domain.usecase.GetCalificacionesUseCase
import co.edu.iub.vetclinic.domain.usecase.GetCitaUseCase
import co.edu.iub.vetclinic.domain.usecase.GetHistorialUseCase
import co.edu.iub.vetclinic.domain.usecase.RegistrarCalificacionUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject



@HiltViewModel
class CitaDetalleViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val getCita: GetCitaUseCase,
    private val getHistorial: GetHistorialUseCase,
    private val getCalificaciones: GetCalificacionesUseCase,
    private val registrarCalificacion: RegistrarCalificacionUseCase,
    private val cancelarCita: CancelarCitaUseCase
) : ViewModel() {

    private val idCita: Int = savedStateHandle.get<Int>("id") ?: 0

    private val _uiState = MutableStateFlow(CitaDetalleUiState())
    val uiState: StateFlow<CitaDetalleUiState> = _uiState.asStateFlow()

    init {
        cargar()
    }

    fun cargar() {
        viewModelScope.launch {
            _uiState.update { it.copy(loading = true, error = null) }
            getCita(idCita)
                .onSuccess { cita ->
                    var historial: List<Historial> = emptyList()
                    var calificacion: Calificacion? = null
                    if (cita.estado == EstadoCita.ATENDIDA) {
                        historial = getHistorial(cita.idMascota)
                            .getOrDefault(emptyList())
                            .filter { it.idCita == cita.idCita }
                        calificacion = getCalificaciones(cita.idCliente)
                            .getOrDefault(emptyList())
                            .firstOrNull { it.idCita == cita.idCita }
                    }
                    _uiState.update {
                        it.copy(
                            loading = false,
                            cita = cita,
                            historial = historial,
                            calificacion = calificacion
                        )
                    }
                }
                .onFailure { error ->
                    _uiState.update {
                        it.copy(loading = false, error = error.message ?: "No se pudo cargar la cita.")
                    }
                }
        }
    }

    fun cancelar() {
        val cita = _uiState.value.cita ?: return
        if (!cita.puedeCancelar) return
        viewModelScope.launch {
            _uiState.update { it.copy(cancelando = true, error = null) }
            cancelarCita(cita.idCita)
                .onSuccess {
                    _uiState.update {
                        it.copy(cancelando = false, mensaje = "La cita fue cancelada correctamente.")
                    }
                    cargar()
                }
                .onFailure { error ->
                    _uiState.update {
                        it.copy(cancelando = false, error = error.message ?: "No se pudo cancelar la cita.")
                    }
                }
        }
    }

    fun calificar(puntuacion: Int, comentario: String) {
        val cita = _uiState.value.cita ?: return
        if (puntuacion !in 1..5) {
            _uiState.update { it.copy(error = "Selecciona una puntuación de 1 a 5 estrellas.") }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(guardandoCalificacion = true, error = null) }
            registrarCalificacion(cita.idCita, puntuacion, comentario.trim().takeIf { it.isNotBlank() })
                .onSuccess { calificacion ->
                    _uiState.update {
                        it.copy(
                            guardandoCalificacion = false,
                            calificacion = calificacion,
                            mensaje = "¡Gracias por calificar tu cita!"
                        )
                    }
                }
                .onFailure { error ->
                    _uiState.update {
                        it.copy(
                            guardandoCalificacion = false,
                            error = error.message ?: "No se pudo registrar la calificación."
                        )
                    }
                }
        }
    }

    fun consumirMensaje() {
        _uiState.update { it.copy(mensaje = null) }
    }
}
