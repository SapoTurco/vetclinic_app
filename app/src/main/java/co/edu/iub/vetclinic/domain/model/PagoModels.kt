package co.edu.iub.vetclinic.domain.model

data class WompiCheckout(
    val idTransaccion: Int,
    val referencia: String,
    val montoCentavos: Long,
    val moneda: String,
    val llavePublica: String,
    val firmaIntegridad: String,
    val correoCliente: String,
    val nombreCliente: String
)

data class WompiVerificacion(
    val referencia: String,
    val estado: String,
    val estadoFactura: String,
    val mensaje: String,
    val idTransaccionWompi: String?,
    val montoCentavos: Long
) {
    val aprobado: Boolean
        get() = estado.equals("APROBADA", ignoreCase = true)
}
