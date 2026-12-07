package co.edu.iub.vetclinic.data.remote.response

data class WompiCheckoutResponseDto(
    val idTransaccion: Int,
    val referencia: String,
    val montoCentavos: Long,
    val moneda: String,
    val llavePublica: String,
    val firmaIntegridad: String,
    val correoCliente: String,
    val nombreCliente: String
)

data class WompiVerificacionResponseDto(
    val referencia: String,
    val estado: String,
    val estadoFactura: String,
    val mensaje: String,
    val idTransaccionWompi: String?,
    val montoCentavos: Long
)
