package co.edu.iub.vetclinic.ui.viewModel

import co.edu.iub.vetclinic.ui.state.AgendarCitaUiState

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import co.edu.iub.vetclinic.domain.model.EstadoCita
import co.edu.iub.vetclinic.domain.model.HorarioClinica
import co.edu.iub.vetclinic.domain.model.Mascota
import co.edu.iub.vetclinic.domain.model.Servicio
import co.edu.iub.vetclinic.domain.model.TipoServicio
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
import java.time.LocalDate
import java.time.LocalTime
import java.time.YearMonth
import javax.inject.Inject

@HiltViewModel
class AgendarCitaViewModel @Inject constructor(
    private val getMisMascotas: GetMisMascotasUseCase,
    private val getServicios: GetServiciosUseCase,
    private val getDisponibilidad: GetDisponibilidadUseCase,
    private val crearCita: CrearCitaUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(AgendarCitaUiState())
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
            val mascotas = mascotasResult.getOrDefault(emptyList()).filter { it.estado }
            val servicios = serviciosResult.getOrDefault(emptyList()).filter { it.estado }
            val error = mascotasResult.exceptionOrNull()?.message
                ?: serviciosResult.exceptionOrNull()?.message
            _uiState.update {
                val hoy = HorarioClinica.hoy()
                val fechaMinima = hoy
                val fechaMaxima = hoy.plusMonths(2)
                val fecha = it.fecha.coerceIn(fechaMinima, fechaMaxima)
                val jornada = HorarioClinica.jornada(fecha)
                val tipoServicio = it.tipoServicio
                    ?.takeIf { tipo -> servicios.any { servicio -> servicio.tipoServicio == tipo } }
                val idServicio = it.idServicio
                    ?.takeIf { id ->
                        servicios.any { servicio ->
                            servicio.idServicio == id &&
                                (tipoServicio == null || servicio.tipoServicio == tipoServicio)
                        }
                    }
                    ?: tipoServicio?.let { tipo ->
                        servicios.firstOrNull { servicio -> servicio.tipoServicio == tipo }?.idServicio
                    }
                val idMascota = it.idMascota
                    ?.takeIf { id -> mascotas.any { mascota -> mascota.idMascota == id } }
                    ?: mascotas.firstOrNull()?.idMascota
                it.copy(
                    loading = false,
                    mascotas = mascotas,
                    servicios = servicios,
                    idMascota = idMascota,
                    tipoServicio = tipoServicio,
                    idServicio = idServicio,
                    fecha = fecha,
                    fechaMinima = fechaMinima,
                    fechaMaxima = fechaMaxima,
                    mesVisible = YearMonth.from(fecha),
                    horarioApertura = jornada.apertura,
                    horarioCierre = jornada.cierre,
                    diaFestivo = HorarioClinica.esFestivo(fecha),
                    errorTipoServicio = null,
                    error = error
                )
            }
            if (_uiState.value.idServicio != null) {
                cargarDisponibilidad()
            }
        }
    }

    fun onMascotaChange(id: Int) {
        _uiState.update { it.copy(idMascota = id, errorMascota = null, error = null) }
    }

    fun onTipoServicioChange(tipo: TipoServicio) {
        _uiState.update { state ->
            val serviciosDelTipo = state.servicios.filter { it.tipoServicio == tipo }
            state.copy(
                tipoServicio = tipo,
                idServicio = serviciosDelTipo.firstOrNull()?.idServicio,
                errorTipoServicio = null,
                errorServicio = null,
                slots = emptyList(),
                slotSeleccionado = null,
                errorHorario = null,
                error = null
            )
        }
        if (_uiState.value.idServicio != null) {
            cargarDisponibilidad()
        }
    }

    fun onServicioChange(id: Int) {
        _uiState.update { it.copy(idServicio = id, errorServicio = null, error = null) }
        cargarDisponibilidad()
    }

    fun onFechaChange(fecha: LocalDate) {
        val state = _uiState.value
        if (fecha.isBefore(state.fechaMinima) || fecha.isAfter(state.fechaMaxima)) return
        val jornada = HorarioClinica.jornada(fecha)
        _uiState.update {
            it.copy(
                fecha = fecha,
                mesVisible = YearMonth.from(fecha),
                horarioApertura = jornada.apertura,
                horarioCierre = jornada.cierre,
                diaFestivo = HorarioClinica.esFestivo(fecha),
                slotSeleccionado = null,
                errorHorario = null,
                error = null
            )
        }
        cargarDisponibilidad()
    }

    fun onMesAnterior() = cambiarMes(-1)

    fun onMesSiguiente() = cambiarMes(1)

    private fun cambiarMes(meses: Long) {
        _uiState.update { state ->
            val nuevoMes = state.mesVisible.plusMonths(meses)
            val mesMinimo = YearMonth.from(state.fechaMinima)
            val mesMaximo = YearMonth.from(state.fechaMaxima)
            if (nuevoMes.isBefore(mesMinimo) || nuevoMes.isAfter(mesMaximo)) {
                state
            } else {
                state.copy(mesVisible = nuevoMes)
            }
        }
    }

    fun onSlotChange(slot: LocalTime) {
        _uiState.update { it.copy(slotSeleccionado = slot, errorHorario = null, error = null) }
    }

    fun onMotivoChange(value: String) {
        _uiState.update { it.copy(motivo = value, errorMotivo = null, error = null) }
    }

    private fun cargarDisponibilidad() {
        val state = _uiState.value
        val servicio = state.servicios.firstOrNull { it.idServicio == state.idServicio } ?: return
        disponibilidadJob?.cancel()
        disponibilidadJob = viewModelScope.launch {
            _uiState.update { it.copy(cargandoSlots = true, slots = emptyList(), slotSeleccionado = null) }
            val resultado = getDisponibilidad(state.fecha)
            val ocupadas = resultado.getOrDefault(emptyList())
                .filter {
                    it.estado != EstadoCita.CANCELADA &&
                        it.estado != EstadoCita.ATENDIDA &&
                        it.tipoServicio == servicio.tipoServicio
                }
                .mapNotNull { cita ->
                    cita.hora?.let { hora -> hora to cita.duracionMinutos }
                }

            val jornada = HorarioClinica.jornada(state.fecha)
            val duracion = servicio.duracionMinutos.toLong()
            val ahora = HorarioClinica.ahora()
            val esHoy = state.fecha == HorarioClinica.hoy()

            val slots = buildList {
                var slot = jornada.apertura
                while (!slot.plusMinutes(duracion).isAfter(jornada.cierre)) {
                    val slotFin = slot.plusMinutes(duracion)
                    val enHorarioFuturo = !esHoy || slot.isAfter(ahora)
                    val libre = ocupadas.none { (inicioOcupado, duracionOcupada) ->
                        val finOcupado = inicioOcupado.plusMinutes(duracionOcupada.toLong())
                        slot.isBefore(finOcupado) && slotFin.isAfter(inicioOcupado)
                    }
                    if (enHorarioFuturo && libre) add(slot)
                    slot = slot.plusMinutes(duracion)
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
        val errorMascota = if (idMascota == null) "Selecciona una mascota." else null
        val errorTipoServicio = if (state.tipoServicio == null) {
            "Selecciona un tipo de servicio."
        } else {
            null
        }
        val errorServicio = if (idServicio == null) "Selecciona un servicio." else null
        val errorHorario = if (hora == null) "Selecciona un horario disponible." else null
        val errorMotivo = if (state.motivo.isBlank()) "Escribe el motivo de la cita." else null
        if (listOf(errorMascota, errorTipoServicio, errorServicio, errorHorario, errorMotivo).any { it != null }) {
            _uiState.update {
                it.copy(
                    errorMascota = errorMascota,
                    errorTipoServicio = errorTipoServicio,
                    errorServicio = errorServicio,
                    errorHorario = errorHorario,
                    errorMotivo = errorMotivo,
                    error = null
                )
            }
            return
        }
        if (idMascota == null || idServicio == null || hora == null) return
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    creando = true,
                    errorMascota = null,
                    errorTipoServicio = null,
                    errorServicio = null,
                    errorHorario = null,
                    errorMotivo = null,
                    error = null
                )
            }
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
