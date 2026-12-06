package co.edu.iub.vetclinic.domain.model

import java.math.BigDecimal
import java.time.LocalDate

enum class SexoMascota { MACHO, HEMBRA }

data class Mascota(
    val idMascota: Int,
    val idCliente: Int,
    val nombre: String,
    val especie: String,
    val raza: String?,
    val sexo: SexoMascota,
    val fechaNacimiento: LocalDate?,
    val peso: BigDecimal?,
    val observaciones: String?,
    val estado: Boolean
) {
    val descripcionCorta: String
        get() = listOfNotNull(especie, raza?.takeIf { it.isNotBlank() }).joinToString(" · ")
}
