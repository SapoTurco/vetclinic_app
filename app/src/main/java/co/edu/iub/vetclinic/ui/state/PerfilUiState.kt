package co.edu.iub.vetclinic.ui.state

import co.edu.iub.vetclinic.domain.model.Cliente
import co.edu.iub.vetclinic.domain.model.Session

data class PerfilUiState(
    val loading: Boolean = true,
    val error: String? = null,
    val cliente: Cliente? = null,
    val session: Session? = null,
    val cerrando: Boolean = false
)
