package co.edu.iub.vetclinic.data.mapper.request

import co.edu.iub.vetclinic.data.remote.request.WompiCheckoutRequestDto
import co.edu.iub.vetclinic.data.remote.request.WompiVerificarRequestDto

fun checkoutRequest(idFactura: Int): WompiCheckoutRequestDto =
    WompiCheckoutRequestDto(idFactura = idFactura)

fun verificarRequest(referencia: String, idTransaccionWompi: String?): WompiVerificarRequestDto =
    WompiVerificarRequestDto(
        referencia = referencia,
        idTransaccionWompi = idTransaccionWompi
    )
