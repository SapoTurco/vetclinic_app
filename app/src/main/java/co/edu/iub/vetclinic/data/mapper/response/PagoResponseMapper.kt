package co.edu.iub.vetclinic.data.mapper.response

import co.edu.iub.vetclinic.data.remote.response.WompiCheckoutResponseDto
import co.edu.iub.vetclinic.data.remote.response.WompiVerificacionResponseDto
import co.edu.iub.vetclinic.domain.model.WompiCheckout
import co.edu.iub.vetclinic.domain.model.WompiVerificacion

fun WompiCheckoutResponseDto.toDomain(): WompiCheckout = WompiCheckout(
    idTransaccion = idTransaccion,
    referencia = referencia,
    montoCentavos = montoCentavos,
    moneda = moneda,
    llavePublica = llavePublica,
    firmaIntegridad = firmaIntegridad,
    correoCliente = correoCliente,
    nombreCliente = nombreCliente
)

fun WompiVerificacionResponseDto.toDomain(): WompiVerificacion = WompiVerificacion(
    referencia = referencia,
    estado = estado,
    estadoFactura = estadoFactura,
    mensaje = mensaje,
    idTransaccionWompi = idTransaccionWompi,
    montoCentavos = montoCentavos
)
