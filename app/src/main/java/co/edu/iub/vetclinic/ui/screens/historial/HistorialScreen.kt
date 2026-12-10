package co.edu.iub.vetclinic.ui.screens.historial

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
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.History
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import co.edu.iub.vetclinic.domain.model.Historial
import co.edu.iub.vetclinic.ui.components.EmptyState
import co.edu.iub.vetclinic.ui.components.ErrorBanner
import co.edu.iub.vetclinic.ui.components.LoadingScreen
import co.edu.iub.vetclinic.ui.components.VetCard
import co.edu.iub.vetclinic.ui.components.VetTopBar
import co.edu.iub.vetclinic.ui.theme.VetBackground
import co.edu.iub.vetclinic.ui.theme.VetPrimary
import co.edu.iub.vetclinic.ui.theme.VetPrimarySoft
import co.edu.iub.vetclinic.ui.theme.VetText
import co.edu.iub.vetclinic.ui.theme.VetTextMuted
import co.edu.iub.vetclinic.ui.viewModel.HistorialViewModel
import co.edu.iub.vetclinic.util.formatDateOnly
import co.edu.iub.vetclinic.util.label

@Composable
fun HistorialScreen(
    onBack: () -> Unit,
    onVerDetalle: (Int) -> Unit,
    viewModel: HistorialViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        viewModel.cargar()
    }

    Scaffold(
        topBar = {
            VetTopBar(
                title = "Historial médico",
                subtitle = state.nombreMascota,
                onBack = onBack
            )
        },
        containerColor = VetBackground,
        contentWindowInsets = WindowInsets(0, 0, 0, 0)
    ) { innerPadding ->
        when {
            state.loading -> LoadingScreen(modifier = Modifier.padding(innerPadding))

            state.registros.isEmpty() && state.error != null -> Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(16.dp)
            ) {
                state.error?.let { ErrorBanner(it) }
                Spacer(Modifier.height(10.dp))
                TextButton(onClick = viewModel::cargar) {
                    Text("Reintentar", color = VetPrimary, fontWeight = FontWeight.SemiBold)
                }
            }

            state.registros.isEmpty() -> Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                EmptyState(
                    icon = Icons.Filled.History,
                    title = "Sin atenciones registradas",
                    message = "Cuando tu mascota reciba una atención médica o de estética, aparecerá aquí."
                )
            }

            else -> LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                state.error?.let { mensaje ->
                    item {
                        ErrorBanner(mensaje)
                    }
                }
                item {
                    Text(
                        text = "${state.registros.size} atenciones",
                        style = MaterialTheme.typography.bodySmall,
                        color = VetTextMuted
                    )
                }
                items(state.registros, key = { it.idHistorial }) { registro ->
                    HistorialItem(
                        historial = registro,
                        onClick = { onVerDetalle(registro.idHistorial) }
                    )
                }
            }
        }
    }
}

@Composable
private fun HistorialItem(
    historial: Historial,
    onClick: () -> Unit
) {
    VetCard(modifier = Modifier.fillMaxWidth(), onClick = onClick) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(shape = RoundedCornerShape(12.dp), color = VetPrimarySoft) {
                Icon(
                    imageVector = Icons.Filled.Description,
                    contentDescription = null,
                    modifier = Modifier
                        .padding(9.dp)
                        .size(20.dp),
                    tint = VetPrimary
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = historial.tipo.label(),
                    style = MaterialTheme.typography.titleSmall,
                    color = VetText
                )
                Spacer(Modifier.height(3.dp))
                Text(
                    text = historial.resumen,
                    style = MaterialTheme.typography.bodyMedium,
                    color = VetText,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                historial.fechaRegistro?.let { fecha ->
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = fecha.formatDateOnly(),
                        style = MaterialTheme.typography.bodySmall,
                        color = VetTextMuted
                    )
                }
            }
            Icon(
                imageVector = Icons.Filled.ChevronRight,
                contentDescription = null,
                tint = VetTextMuted
            )
        }
    }
}
