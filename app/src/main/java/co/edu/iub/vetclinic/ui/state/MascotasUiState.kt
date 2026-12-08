package co.edu.iub.vetclinic.ui.state

import co.edu.iub.vetclinic.domain.model.Mascota
import co.edu.iub.vetclinic.domain.model.SexoMascota

data class MascotasUiState(
    val loading: Boolean = true,
    val error: String? = null,
    val mascotas: List<Mascota> = emptyList()
)

data class MascotaFormUiState(
    val loading: Boolean = true,
    val saving: Boolean = false,
    val error: String? = null,
    val esEdicion: Boolean = false,
    val idCliente: Int? = null,
    val idMascota: Int = 0,
    val nombre: String = "",
    val especie: String = "",
    val raza: String = "",
    val sexo: SexoMascota = SexoMascota.MACHO,
    val fechaNacimiento: String = "",
    val peso: String = "",
    val observaciones: String = "",
    val nombreError: String? = null,
    val especieError: String? = null,
    val fechaNacimientoError: String? = null,
    val pesoError: String? = null,
    val guardado: Boolean = false
)
