package co.edu.iub.vetclinic.ui.viewModel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import co.edu.iub.vetclinic.domain.model.EstadoCita
import co.edu.iub.vetclinic.domain.usecase.GetCalificacionesUseCase
import co.edu.iub.vetclinic.domain.usecase.GetCitaUseCase
import co.edu.iub.vetclinic.domain.usecase.RegistrarCalificacionUseCase
import co.edu.iub.vetclinic.ui.state.CalificarCitaUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CalificarCitaViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val getCita: GetCitaUseCase,
    private val getCalificaciones: GetCalificacionesUseCase,
    private val registrarCalificacion: RegistrarCalificacionUseCase
) : ViewModel() {

    private val idCita: Int = savedStateHandle.get<Int>("idCita") ?: 0

    private val _uiState = MutableStateFlow(CalificarCitaUiState())
    val uiState: StateFlow<CalificarCitaUiState> = _uiState.asStateFlow()

    init {
        cargar()
    }

    fun cargar() {
        viewModelScope.launch {
            _uiState.update { it.copy(loading = true, error = null) }
            getCita(idCita)
                .onSuccess { cita ->
                    if (cita.estado != EstadoCita.ATENDIDA) {
                        _uiState.update {
                            it.copy(
                                loading = false,
                                cita = cita,
                                error = "Solo puedes calificar citas atendidas."
                            )
                        }
                    } else {
                        val calificacion = getCalificaciones(cita.idCliente)
                            .getOrDefault(emptyList())
                            .firstOrNull { it.idCita == cita.idCita }
                        _uiState.update {
                            it.copy(
                                loading = false,
                                cita = cita,
                                calificacion = calificacion,
                                puntuacion = calificacion?.puntuacion ?: 0,
                                comentario = calificacion?.comentario.orEmpty()
                            )
                        }
                    }
                }
                .onFailure { error ->
                    _uiState.update {
                        it.copy(
                            loading = false,
                            error = error.message ?: "No se pudo cargar la cita."
                        )
                    }
                }
        }
    }

    fun onPuntuacionChange(puntuacion: Int) {
        _uiState.update { it.copy(puntuacion = puntuacion, puntuacionError = null, error = null) }
    }

    fun onComentarioChange(comentario: String) {
        _uiState.update { it.copy(comentario = comentario, error = null) }
    }

    fun guardar() {
        val state = _uiState.value
        val cita = state.cita ?: return
        if (cita.estado != EstadoCita.ATENDIDA) {
            _uiState.update { it.copy(error = "Solo puedes calificar citas atendidas.") }
            return
        }
        if (state.calificacion != null || state.guardando) return
        if (state.puntuacion !in 1..5) {
            _uiState.update {
                it.copy(
                    puntuacionError = "Selecciona una puntuación de 1 a 5 estrellas.",
                    error = null
                )
            }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(guardando = true, puntuacionError = null, error = null) }
            registrarCalificacion(
                idCita = cita.idCita,
                puntuacion = state.puntuacion,
                comentario = state.comentario.trim().takeIf { it.isNotBlank() }
            )
                .onSuccess { calificacion ->
                    _uiState.update {
                        it.copy(
                            guardando = false,
                            calificacion = calificacion,
                            guardado = true
                        )
                    }
                }
                .onFailure { error ->
                    _uiState.update {
                        it.copy(
                            guardando = false,
                            error = error.message ?: "No se pudo registrar la calificación."
                        )
                    }
                }
        }
    }
}
