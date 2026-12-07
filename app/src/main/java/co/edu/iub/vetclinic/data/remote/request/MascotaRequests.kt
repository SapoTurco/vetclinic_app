package co.edu.iub.vetclinic.data.remote.request

import java.math.BigDecimal

data class MascotaRequestDto(
    val idCliente: Int,
    val nombre: String,
    val especie: String,
    val raza: String?,
    val sexo: String,
    val fechaNacimiento: String?,
    val peso: BigDecimal?,
    val observaciones: String?
)
