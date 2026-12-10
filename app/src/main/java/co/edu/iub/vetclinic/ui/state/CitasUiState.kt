package co.edu.iub.vetclinic.ui.state

import co.edu.iub.vetclinic.domain.model.Calificacion
import co.edu.iub.vetclinic.domain.model.Cita
import co.edu.iub.vetclinic.domain.model.EstadoCita
import co.edu.iub.vetclinic.domain.model.Historial
import co.edu.iub.vetclinic.domain.model.HorarioClinica
import co.edu.iub.vetclinic.domain.model.Mascota
import co.edu.iub.vetclinic.domain.model.Servicio
import co.edu.iub.vetclinic.domain.model.TipoServicio
import co.edu.iub.vetclinic.util.formatTime
import java.time.LocalDate
import java.time.LocalTime
import java.time.YearMonth

data class CitasUiState(
    val loading: Boolean = true,
    val error: String? = null,
    val citas: List<Cita> = emptyList(),
    val filtro: EstadoCita? = null,
    val hoy: LocalDate = HorarioClinica.hoy()
) {
    val visibles: List<Cita>
        get() {
            val base = if (filtro == null) citas else citas.filter { it.estado == filtro }
            val futuras = base.filter { (it.fecha ?: LocalDate.MIN) >= hoy }
                .sortedWith(compareBy<Cita> { it.fecha ?: LocalDate.MAX }.thenBy { it.hora })
            val pasadas = base.filter { (it.fecha ?: LocalDate.MIN) < hoy }
                .sortedWith(compareByDescending<Cita> { it.fecha }.thenByDescending { it.hora })
            return futuras + pasadas
        }
}

data class AgendarCitaUiState(
    val loading: Boolean = true,
    val error: String? = null,
    val mascotas: List<Mascota> = emptyList(),
    val servicios: List<Servicio> = emptyList(),
    val idMascota: Int? = null,
    val tipoServicio: TipoServicio? = null,
    val idServicio: Int? = null,
    val fecha: LocalDate = HorarioClinica.hoy(),
    val fechaMinima: LocalDate = HorarioClinica.hoy(),
    val fechaMaxima: LocalDate = HorarioClinica.hoy().plusMonths(2),
    val mesVisible: YearMonth = YearMonth.from(fecha),
    val horarioApertura: LocalTime = HorarioClinica.jornada(fecha).apertura,
    val horarioCierre: LocalTime = HorarioClinica.jornada(fecha).cierre,
    val diaFestivo: Boolean = HorarioClinica.esFestivo(fecha),
    val slots: List<LocalTime> = emptyList(),
    val slotSeleccionado: LocalTime? = null,
    val cargandoSlots: Boolean = false,
    val motivo: String = "",
    val creando: Boolean = false,
    val creada: Boolean = false,
    val errorMascota: String? = null,
    val errorTipoServicio: String? = null,
    val errorServicio: String? = null,
    val errorHorario: String? = null,
    val errorMotivo: String? = null
) {
    val serviciosDelTipo: List<Servicio>
        get() = servicios.filter { it.tipoServicio == tipoServicio }

    val servicioSeleccionado: Servicio?
        get() = servicios.firstOrNull { it.idServicio == idServicio }

    val duracionServicio: Int
        get() = servicioSeleccionado?.duracionMinutos ?: 0

    val horaFinUltimoHorario: LocalTime?
        get() = slots.lastOrNull()?.plusMinutes(duracionServicio.toLong())

    val horaFinSeleccionada: LocalTime?
        get() = slotSeleccionado?.plusMinutes(duracionServicio.toLong())

    val textoJornada: String
        get() = buildString {
            if (diaFestivo) append("Festivo · ")
            append("Atención de ")
            append(horarioApertura.formatTime())
            append(" a ")
            append(horarioCierre.formatTime())
        }

    val puedeConfirmar: Boolean
        get() = idMascota != null && idServicio != null && slotSeleccionado != null
}

data class CitaDetalleUiState(
    val loading: Boolean = true,
    val error: String? = null,
    val cita: Cita? = null,
    val historial: List<Historial> = emptyList(),
    val calificacion: Calificacion? = null,
    val cancelando: Boolean = false,
    val mensaje: String? = null
)
