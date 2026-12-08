package co.edu.iub.vetclinic.ui.state

import co.edu.iub.vetclinic.domain.model.Historial
import co.edu.iub.vetclinic.domain.model.Mascota

data class HistorialUiState(
    val loading: Boolean = true,
    val error: String? = null,
    val mascota: Mascota? = null,
    val registros: List<Historial> = emptyList()
) {
    val nombreMascota: String
        get() = mascota?.nombre ?: registros.firstOrNull()?.nombreMascota ?: "Mascota"
}

data class HistorialDetalleUiState(
    val loading: Boolean = true,
    val error: String? = null,
    val historial: Historial? = null
)
