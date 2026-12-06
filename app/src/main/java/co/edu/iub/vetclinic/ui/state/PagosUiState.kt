package co.edu.iub.vetclinic.ui.state

import co.edu.iub.vetclinic.domain.model.EstadoFactura
import co.edu.iub.vetclinic.domain.model.Factura
import co.edu.iub.vetclinic.domain.model.WompiCheckout
import co.edu.iub.vetclinic.domain.model.WompiVerificacion
import java.math.BigDecimal
import java.time.LocalDate

data class PagosUiState(
    val loading: Boolean = true,
    val error: String? = null,
    val facturas: List<Factura> = emptyList()
) {
    val pendientes: List<Factura>
        get() = facturas.filter { it.estado == EstadoFactura.PENDIENTE }

    val saldoPendiente: BigDecimal
        get() = pendientes.fold(BigDecimal.ZERO) { acc, factura -> acc + factura.total }

    val ordenadas: List<Factura>
        get() = facturas.sortedWith(
            compareBy<Factura> { if (it.estado == EstadoFactura.PENDIENTE) 0 else 1 }
                .thenByDescending { it.fecha ?: LocalDate.MIN }
        )
}

data class FacturaDetalleUiState(
    val loading: Boolean = true,
    val error: String? = null,
    val factura: Factura? = null,
    val preparandoPago: Boolean = false,
    val checkout: WompiCheckout? = null,
    val errorPago: String? = null
)

data class WompiUiState(
    val verificando: Boolean = false,
    val resultado: WompiVerificacion? = null,
    val error: String? = null
)
