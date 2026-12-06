package co.edu.iub.vetclinic.ui.state

import co.edu.iub.vetclinic.domain.model.Cita
import co.edu.iub.vetclinic.domain.model.Cliente
import java.math.BigDecimal

data class HomeUiState(
    val loading: Boolean = true,
    val error: String? = null,
    val cliente: Cliente? = null,
    val proximaCita: Cita? = null,
    val totalMascotas: Int = 0,
    val citasActivas: Int = 0,
    val facturasPendientes: Int = 0,
    val saldoPendiente: BigDecimal = BigDecimal.ZERO
)
