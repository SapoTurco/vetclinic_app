package co.edu.iub.vetclinic.ui.state

import co.edu.iub.vetclinic.domain.model.Calificacion
import co.edu.iub.vetclinic.domain.model.Cita

data class CalificacionesUiState(
    val loading: Boolean = true,
    val error: String? = null,
    val calificaciones: List<Calificacion> = emptyList()
) {
    val promedio: Double
        get() = if (calificaciones.isEmpty()) 0.0
        else calificaciones.sumOf { it.puntuacion }.toDouble() / calificaciones.size
}

data class CalificarCitaUiState(
    val loading: Boolean = true,
    val error: String? = null,
    val cita: Cita? = null,
    val calificacion: Calificacion? = null,
    val puntuacion: Int = 0,
    val comentario: String = "",
    val guardando: Boolean = false,
    val guardado: Boolean = false,
    val puntuacionError: String? = null
)
