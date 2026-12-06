package co.edu.iub.vetclinic.domain.model

import java.math.BigDecimal

enum class TipoServicio { CONSULTA, ESTETICA, OTRO }

data class Servicio(
    val idServicio: Int,
    val nombre: String,
    val descripcion: String?,
    val tipoServicio: TipoServicio,
    val precio: BigDecimal,
    val estado: Boolean
) {
    val duracionMinutos: Int
        get() = when (tipoServicio) {
            TipoServicio.CONSULTA -> 30
            TipoServicio.ESTETICA -> 60
            TipoServicio.OTRO -> 120
        }
}
