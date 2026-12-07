package co.edu.iub.vetclinic.data.remote.response

import java.math.BigDecimal

data class ServicioResponseDto(
    val idServicio: Int,
    val nombre: String,
    val descripcion: String?,
    val tipoServicio: String,
    val precio: BigDecimal,
    val estado: Boolean,
    val createdAt: String?,
    val updatedAt: String?
)
