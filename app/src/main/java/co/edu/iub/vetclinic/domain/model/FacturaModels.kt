package co.edu.iub.vetclinic.domain.model

import java.math.BigDecimal
import java.time.LocalDate

enum class EstadoFactura { PENDIENTE, PAGADA, ANULADA }

data class Factura(
    val idFactura: Int,
    val idCliente: Int,
    val nombreCliente: String,
    val fecha: LocalDate?,
    val subtotal: BigDecimal,
    val descuento: BigDecimal,
    val total: BigDecimal,
    val estado: EstadoFactura,
    val items: List<FacturaItem>
) {
    val puedePagar: Boolean
        get() = estado == EstadoFactura.PENDIENTE && total > BigDecimal.ZERO
}

data class FacturaItem(
    val idDetalle: Int,
    val idServicio: Int,
    val nombreServicio: String,
    val cantidad: Int,
    val precio: BigDecimal,
    val subtotal: BigDecimal
)
