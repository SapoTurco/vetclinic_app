package co.edu.iub.vetclinic.data.mapper.response

import co.edu.iub.vetclinic.data.mapper.toLocalDate
import co.edu.iub.vetclinic.data.remote.response.FacturaDetalleDto
import co.edu.iub.vetclinic.data.remote.response.FacturaResponseDto
import co.edu.iub.vetclinic.domain.model.EstadoFactura
import co.edu.iub.vetclinic.domain.model.Factura
import co.edu.iub.vetclinic.domain.model.FacturaItem

fun FacturaResponseDto.toDomain(): Factura = Factura(
    idFactura = idFactura,
    idCliente = idCliente,
    nombreCliente = nombreCliente,
    fecha = fechaFactura.toLocalDate(),
    subtotal = subtotal,
    descuento = descuento,
    total = total,
    estado = runCatching { EstadoFactura.valueOf(estadoFactura) }.getOrDefault(EstadoFactura.PENDIENTE),
    items = items.orEmpty().map { it.toDomain() }
)

private fun FacturaDetalleDto.toDomain(): FacturaItem = FacturaItem(
    idDetalle = idDetalle,
    idServicio = idServicio,
    nombreServicio = nombreServicio,
    cantidad = cantidad,
    precio = precio,
    subtotal = subtotal
)
