package co.edu.iub.vetclinic.ui.screens.pagos

import co.edu.iub.vetclinic.ui.viewModel.PagosViewModel

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import co.edu.iub.vetclinic.ui.components.EmptyState
import co.edu.iub.vetclinic.ui.components.ErrorBanner
import co.edu.iub.vetclinic.ui.components.EstadoFacturaChip
import co.edu.iub.vetclinic.ui.components.LoadingScreen
import co.edu.iub.vetclinic.ui.components.VetCard
import co.edu.iub.vetclinic.ui.components.VetTopBar
import co.edu.iub.vetclinic.ui.theme.VetBackground
import co.edu.iub.vetclinic.ui.theme.VetPrimary
import co.edu.iub.vetclinic.ui.theme.VetPrimarySoft
import co.edu.iub.vetclinic.ui.theme.VetText
import co.edu.iub.vetclinic.ui.theme.VetTextMuted
import co.edu.iub.vetclinic.ui.theme.VetWarningSoft
import co.edu.iub.vetclinic.util.formatCurrency
import co.edu.iub.vetclinic.util.formatShort

@Composable
fun PagosScreen(
    onVerFactura: (Int) -> Unit,
    viewModel: PagosViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        viewModel.cargar()
    }

    Scaffold(
        topBar = { VetTopBar(title = "Pagos", subtitle = "Facturas y pagos en línea") },
        containerColor = VetBackground,
        contentWindowInsets = WindowInsets(0, 0, 0, 0)
    ) { innerPadding ->
        when {
            state.loading -> LoadingScreen(modifier = Modifier.padding(innerPadding))
            state.error != null && state.facturas.isEmpty() -> Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(16.dp)
            ) {
                state.error?.let { ErrorBanner(it) }
            }
            state.facturas.isEmpty() -> Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                EmptyState(
                    icon = Icons.Filled.ReceiptLong,
                    title = "Sin facturas por ahora",
                    message = "Cuando se genere una factura por los servicios de tu mascota aparecerá aquí."
                )
            }
            else -> LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    SaldoCard(
                        saldo = state.saldoPendiente.formatCurrency(),
                        cantidad = state.pendientes.size
                    )
                    Spacer(Modifier.height(6.dp))
                }
                items(state.ordenadas, key = { it.idFactura }) { factura ->
                    FacturaCard(factura = factura, onClick = { onVerFactura(factura.idFactura) })
                }
            }
        }
    }
}

@Composable
private fun SaldoCard(saldo: String, cantidad: Int) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = VetWarningSoft
    ) {
        Row(
            modifier = Modifier.padding(18.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(shape = RoundedCornerShape(14.dp), color = Color.White) {
                Icon(
                    imageVector = Icons.Filled.ReceiptLong,
                    contentDescription = null,
                    modifier = Modifier.padding(10.dp).size(24.dp),
                    tint = VetPrimary
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Saldo pendiente",
                    style = MaterialTheme.typography.bodySmall,
                    color = VetTextMuted
                )
                Text(
                    text = saldo,
                    style = MaterialTheme.typography.headlineSmall,
                    color = VetText,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = if (cantidad == 1) "1 factura pendiente" else "$cantidad facturas pendientes",
                    style = MaterialTheme.typography.bodySmall,
                    color = VetTextMuted
                )
            }
        }
    }
}

@Composable
private fun FacturaCard(factura: Factura, onClick: () -> Unit) {
    VetCard(modifier = Modifier.fillMaxWidth(), onClick = onClick) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(shape = RoundedCornerShape(12.dp), color = VetPrimarySoft) {
                Icon(
                    imageVector = Icons.Filled.ReceiptLong,
                    contentDescription = null,
                    modifier = Modifier.padding(9.dp).size(22.dp),
                    tint = VetPrimary
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Factura #${factura.idFactura}",
                    style = MaterialTheme.typography.titleSmall,
                    color = VetText
                )
                Text(
                    text = factura.fecha?.formatShort() ?: "Sin fecha",
                    style = MaterialTheme.typography.bodySmall,
                    color = VetTextMuted
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = factura.total.formatCurrency(),
                    style = MaterialTheme.typography.titleMedium,
                    color = VetText,
                    fontWeight = FontWeight.Bold
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                EstadoFacturaChip(factura.estado)
                Spacer(Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = if (factura.estado == EstadoFactura.PENDIENTE) "Pagar" else "Ver",
                        style = MaterialTheme.typography.labelSmall,
                        color = VetPrimary
                    )
                    Icon(
                        imageVector = Icons.Filled.ChevronRight,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                        tint = VetPrimary
                    )
                }
            }
        }
    }
}
