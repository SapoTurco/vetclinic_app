package co.edu.iub.vetclinic.ui.viewModel
import co.edu.iub.vetclinic.ui.state.AgendarCitaUiState

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import co.edu.iub.vetclinic.domain.model.EstadoCita
import co.edu.iub.vetclinic.domain.model.Mascota
import co.edu.iub.vetclinic.domain.model.Servicio
import co.edu.iub.vetclinic.domain.repository.CitaData
import co.edu.iub.vetclinic.domain.usecase.CrearCitaUseCase
import co.edu.iub.vetclinic.domain.usecase.GetDisponibilidadUseCase
import co.edu.iub.vetclinic.domain.usecase.GetMisMascotasUseCase
import co.edu.iub.vetclinic.domain.usecase.GetServiciosUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalTime
import javax.inject.Inject



@HiltViewModel
class AgendarCitaViewModel @Inject constructor(
    private val getMisMascotas: GetMisMascotasUseCase,
    private val getServicios: GetServiciosUseCase,
    private val getDisponibilidad: GetDisponibilidadUseCase,
    private val crearCita: CrearCitaUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        AgendarCitaUiState(dias = (0..13).map { LocalDate.now().plusDays(it.toLong()) })
    )
    val uiState: StateFlow<AgendarCitaUiState> = _uiState.asStateFlow()

    private var disponibilidadJob: Job? = null

    init {
        cargarCatalogos()
    }

    fun refrescar() {
        cargarCatalogos(silencioso = true)
    }

    private fun cargarCatalogos(silencioso: Boolean = false) {
        viewModelScope.launch {
            if (!silencioso) {
                _uiState.update { it.copy(loading = true, error = null) }
            }
            val mascotasResult = getMisMascotas()
            val serviciosResult = getServicios()
            val mascotas = mascotasResult.getOrDefault(emptyList())
            val servicios = serviciosResult.getOrDefault(emptyList())
            val error = mascotasResult.exceptionOrNull()?.message
                ?: serviciosResult.exceptionOrNull()?.message
            _uiState.update {
                val idMascota = it.idMascota
                    ?.takeIf { id -> mascotas.any { mascota -> mascota.idMascota == id } }
                    ?: mascotas.firstOrNull()?.idMascota
                val idServicio = it.idServicio
                    ?.takeIf { id -> servicios.any { servicio -> servicio.idServicio == id } }
                    ?: servicios.firstOrNull()?.idServicio
                it.copy(
                    loading = false,
                    mascotas = mascotas,
                    servicios = servicios,
                    idMascota = idMascota,
                    idServicio = idServicio,
                    error = error
                )
            }
            if (_uiState.value.idServicio != null) {
                cargarDisponibilidad()
            }
        }
    }

    fun onMascotaChange(id: Int) {
        _uiState.update { it.copy(idMascota = id, error = null) }
    }

    fun onServicioChange(id: Int) {
        _uiState.update { it.copy(idServicio = id, error = null) }
        cargarDisponibilidad()
    }

    fun onFechaChange(fecha: LocalDate) {
        _uiState.update { it.copy(fecha = fecha, slotSeleccionado = null, error = null) }
        cargarDisponibilidad()
    }

    fun onSlotChange(slot: LocalTime) {
        _uiState.update { it.copy(slotSeleccionado = slot, error = null) }
    }

    fun onMotivoChange(value: String) {
        _uiState.update { it.copy(motivo = value, error = null) }
    }

    private fun cargarDisponibilidad() {
        val state = _uiState.value
        val servicio = state.servicios.firstOrNull { it.idServicio == state.idServicio } ?: return
        disponibilidadJob?.cancel()
        disponibilidadJob = viewModelScope.launch {
            _uiState.update { it.copy(cargandoSlots = true, slots = emptyList(), slotSeleccionado = null) }
            val resultado = getDisponibilidad(state.fecha)
            val ocupadas = resultado.getOrDefault(emptyList())
                .filter { it.estado != EstadoCita.CANCELADA && it.hora != null }
                .map { it.hora!! to it.duracionMinutos }

            val inicio = LocalTime.of(7, 0)
            val fin = if (state.fecha.dayOfWeek == DayOfWeek.SUNDAY) {
                LocalTime.of(13, 0)
            } else {
                LocalTime.of(18, 0)
            }
            val duracion = servicio.duracionMinutos.toLong()
            val ahora = LocalTime.now()
            val esHoy = state.fecha == LocalDate.now()

            val slots = buildList {
                var slot = inicio
                while (!slot.plusMinutes(duracion).isAfter(fin)) {
                    val slotFin = slot.plusMinutes(duracion)
                    val enHorarioFuturo = !esHoy || slot.isAfter(ahora.plusMinutes(30))
                    val libre = ocupadas.none { (inicioOcupado, duracionOcupada) ->
                        val finOcupado = inicioOcupado.plusMinutes(duracionOcupada.toLong())
                        slot.isBefore(finOcupado) && slotFin.isAfter(inicioOcupado)
                    }
                    if (enHorarioFuturo && libre) add(slot)
                    slot = slot.plusMinutes(30)
                }
            }

            _uiState.update {
                it.copy(
                    cargandoSlots = false,
                    slots = slots,
                    error = resultado.exceptionOrNull()?.message
                )
            }
        }
    }

    fun crear() {
        val state = _uiState.value
        val idMascota = state.idMascota
        val idServicio = state.idServicio
        val hora = state.slotSeleccionado
        when {
            idMascota == null -> {
                _uiState.update { it.copy(error = "Selecciona una mascota.") }
                return
            }
            idServicio == null -> {
                _uiState.update { it.copy(error = "Selecciona un servicio.") }
                return
            }
            hora == null -> {
                _uiState.update { it.copy(error = "Selecciona un horario disponible.") }
                return
            }
        }
        viewModelScope.launch {
            _uiState.update { it.copy(creando = true, error = null) }
            crearCita(
                CitaData(
                    idMascota = idMascota,
                    idServicio = idServicio,
                    fecha = state.fecha,
                    hora = hora,
                    motivo = state.motivo.trim().takeIf { it.isNotBlank() },
                    observaciones = null
                )
            )
                .onSuccess {
                    _uiState.update { it.copy(creando = false, creada = true) }
                }
                .onFailure { error ->
                    _uiState.update {
                        it.copy(creando = false, error = error.message ?: "No se pudo agendar la cita.")
                    }
                }
        }
    }
}
