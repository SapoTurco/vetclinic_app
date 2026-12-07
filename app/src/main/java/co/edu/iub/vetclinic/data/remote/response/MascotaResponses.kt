package co.edu.iub.vetclinic.data.remote.response

import java.math.BigDecimal

data class MascotaResponseDto(
    val idMascota: Int,
    val idCliente: Int,
    val nombreCliente: String?,
    val nombre: String,
    val especie: String,
    val raza: String?,
    val sexo: String,
    val fechaNacimiento: String?,
    val peso: BigDecimal?,
    val observaciones: String?,
    val estado: Boolean,
    val createdAt: String?,
    val updatedAt: String?
)
