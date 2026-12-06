package co.edu.iub.vetclinic.ui.state

import co.edu.iub.vetclinic.domain.model.Calificacion
import co.edu.iub.vetclinic.domain.model.Cita
import co.edu.iub.vetclinic.domain.model.EstadoCita
import co.edu.iub.vetclinic.domain.model.Historial
import co.edu.iub.vetclinic.domain.model.Mascota
import co.edu.iub.vetclinic.domain.model.Servicio
import java.time.LocalDate
import java.time.LocalTime

data class CitasUiState(
    val loading: Boolean = true,
    val error: String? = null,
    val citas: List<Cita> = emptyList(),
    val filtro: EstadoCita? = null
) {
    val visibles: List<Cita>
        get() {
            val base = if (filtro == null) citas else citas.filter { it.estado == filtro }
            val hoy = LocalDate.now()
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
    val idServicio: Int? = null,
    val fecha: LocalDate = LocalDate.now(),
    val dias: List<LocalDate> = emptyList(),
    val slots: List<LocalTime> = emptyList(),
    val slotSeleccionado: LocalTime? = null,
    val cargandoSlots: Boolean = false,
    val motivo: String = "",
    val creando: Boolean = false,
    val creada: Boolean = false
)

data class CitaDetalleUiState(
    val loading: Boolean = true,
    val error: String? = null,
    val cita: Cita? = null,
    val historial: List<Historial> = emptyList(),
    val calificacion: Calificacion? = null,
    val cancelando: Boolean = false,
    val guardandoCalificacion: Boolean = false,
    val mensaje: String? = null
)
