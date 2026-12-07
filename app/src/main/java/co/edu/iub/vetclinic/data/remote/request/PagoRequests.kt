package co.edu.iub.vetclinic.data.remote.request

data class WompiCheckoutRequestDto(val idFactura: Int)

data class WompiVerificarRequestDto(
    val referencia: String,
    val idTransaccionWompi: String?
)
