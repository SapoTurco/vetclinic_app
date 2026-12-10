package co.edu.iub.vetclinic.ui.screens.pagos

import co.edu.iub.vetclinic.ui.viewModel.FacturaDetalleViewModel

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import co.edu.iub.vetclinic.domain.model.EstadoFactura
import co.edu.iub.vetclinic.domain.model.Factura
import co.edu.iub.vetclinic.ui.components.DividerSoft
import co.edu.iub.vetclinic.ui.components.ErrorBanner
import co.edu.iub.vetclinic.ui.components.EstadoFacturaChip
import co.edu.iub.vetclinic.ui.components.LoadingScreen
import co.edu.iub.vetclinic.ui.components.PrimaryButton
import co.edu.iub.vetclinic.ui.components.SectionHeader
import co.edu.iub.vetclinic.ui.components.VetCard
import co.edu.iub.vetclinic.ui.components.VetTopBar
import co.edu.iub.vetclinic.ui.theme.VetBackground
import co.edu.iub.vetclinic.ui.theme.VetPrimary
import co.edu.iub.vetclinic.ui.theme.VetSuccessSoft
import co.edu.iub.vetclinic.ui.theme.VetText
import co.edu.iub.vetclinic.ui.theme.VetTextMuted
import co.edu.iub.vetclinic.util.buildWompiCheckoutUrl
import co.edu.iub.vetclinic.util.formatCurrency
import co.edu.iub.vetclinic.util.formatShort

@Composable
fun FacturaDetalleScreen(
    onBack: () -> Unit,
    onIrAWompi: (String, String) -> Unit,
    viewModel: FacturaDetalleViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        viewModel.cargar()
    }

    LaunchedEffect(state.checkout) {
        val checkout = state.checkout
        if (checkout != null) {
            onIrAWompi(buildWompiCheckoutUrl(checkout), checkout.referencia)
            viewModel.consumirCheckout()
        }
    }

    Scaffold(
        topBar = { VetTopBar(title = "Factura", onBack = onBack) },
        containerColor = VetBackground
    ) { innerPadding ->
        when {
            state.loading -> LoadingScreen(modifier = Modifier.padding(innerPadding))
            state.factura == null -> Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(16.dp)
            ) {
                ErrorBanner(state.error ?: "No se pudo cargar la factura.")
            }
            else -> state.factura?.let { factura ->
                FacturaContenido(
                    factura = factura,
                    preparandoPago = state.preparandoPago,
                    errorPago = state.errorPago,
                    onPagar = viewModel::pagar,
                    modifier = Modifier.padding(innerPadding)
                )
            }
        }
    }
}

@Composable
private fun FacturaContenido(
    factura: Factura,
    preparandoPago: Boolean,
    errorPago: String?,
    onPagar: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.large,
            color = VetPrimary
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Filled.ReceiptLong,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "Factura #${factura.idFactura}",
                        modifier = Modifier.weight(1f),
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White
                    )
                    EstadoFacturaChip(factura.estado)
                }
                Spacer(Modifier.height(14.dp))
                Text(
                    text = "Total",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White.copy(alpha = 0.8f)
                )
                Text(
                    text = factura.total.formatCurrency(),
                    style = MaterialTheme.typography.headlineMedium,
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = factura.fecha?.formatShort() ?: "Sin fecha",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White.copy(alpha = 0.85f)
                )
            }
        }

        Spacer(Modifier.height(16.dp))

        if (factura.estado == EstadoFactura.PENDIENTE) {
            if (errorPago != null) {
                ErrorBanner(errorPago)
                Spacer(Modifier.height(12.dp))
            }
            PrimaryButton(
                text = "Pagar con Wompi",
                onClick = onPagar,
                loading = preparandoPago
            )
            Spacer(Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Filled.Lock,
                    contentDescription = null,
                    modifier = Modifier.size(14.dp),
                    tint = VetTextMuted
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = "Pago seguro procesado por Wompi. Serás redirigido a su pasarela.",
                    style = MaterialTheme.typography.bodySmall,
                    color = VetTextMuted
                )
            }
        } else if (factura.estado == EstadoFactura.PAGADA) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.medium,
                color = VetSuccessSoft
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Filled.CheckCircle,
                        contentDescription = null,
                        tint = VetPrimary
                    )
                    Spacer(Modifier.width(10.dp))
                    Text(
                        text = "Esta factura ya fue pagada. ¡Gracias!",
                        style = MaterialTheme.typography.bodyMedium,
                        color = VetText
                    )
                }
            }
        }

        Spacer(Modifier.height(20.dp))
        SectionHeader("Detalle de la factura")
        Spacer(Modifier.height(10.dp))
        VetCard(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp)) {
                if (factura.items.isEmpty()) {
                    Text(
                        text = "Esta factura no tiene servicios detallados.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = VetTextMuted
                    )
                } else {
                    factura.items.forEach { item ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = item.nombreServicio,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = VetText
                                )
                                Text(
                                    text = "${item.cantidad} × ${item.precio.formatCurrency()}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = VetTextMuted
                                )
                            }
                            Text(
                                text = item.subtotal.formatCurrency(),
                                style = MaterialTheme.typography.bodyMedium,
                                color = VetText,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }
                DividerSoft(modifier = Modifier.padding(vertical = 10.dp))
                TotalRow("Subtotal", factura.subtotal.formatCurrency())
                if (factura.descuento.signum() > 0) {
                    TotalRow("Descuento", "- ${factura.descuento.formatCurrency()}")
                }
                Spacer(Modifier.height(4.dp))
                Row(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "Total",
                        modifier = Modifier.weight(1f),
                        style = MaterialTheme.typography.titleMedium,
                        color = VetText,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = factura.total.formatCurrency(),
                        style = MaterialTheme.typography.titleMedium,
                        color = VetPrimary,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
        Spacer(Modifier.height(24.dp))
    }
}

@Composable
private fun TotalRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
    ) {
        Text(
            text = label,
            modifier = Modifier.weight(1f),
            style = MaterialTheme.typography.bodyMedium,
            color = VetTextMuted
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            color = VetText
        )
    }
}
