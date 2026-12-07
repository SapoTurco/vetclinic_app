package co.edu.iub.vetclinic.data.remote.response

import java.math.BigDecimal

data class FacturaDetalleDto(
    val idDetalle: Int,
    val idServicio: Int,
    val nombreServicio: String,
    val cantidad: Int,
    val precio: BigDecimal,
    val subtotal: BigDecimal
)

data class FacturaResponseDto(
    val idFactura: Int,
    val idCliente: Int,
    val nombreCliente: String,
    val fechaFactura: String,
    val subtotal: BigDecimal,
    val descuento: BigDecimal,
    val total: BigDecimal,
    val estadoFactura: String,
    val items: List<FacturaDetalleDto>?,
    val createdAt: String?,
    val updatedAt: String?
)
