package co.edu.iub.vetclinic.ui.screens.historial

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.MedicalServices
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import co.edu.iub.vetclinic.ui.components.ErrorBanner
import co.edu.iub.vetclinic.ui.components.InfoRow
import co.edu.iub.vetclinic.ui.components.LoadingScreen
import co.edu.iub.vetclinic.ui.components.SectionHeader
import co.edu.iub.vetclinic.ui.components.VetCard
import co.edu.iub.vetclinic.ui.components.VetTopBar
import co.edu.iub.vetclinic.ui.theme.VetBackground
import co.edu.iub.vetclinic.ui.theme.VetPrimary
import co.edu.iub.vetclinic.ui.theme.VetText
import co.edu.iub.vetclinic.ui.theme.VetTextMuted
import co.edu.iub.vetclinic.ui.viewModel.HistorialDetalleViewModel
import co.edu.iub.vetclinic.util.formatDateTime
import co.edu.iub.vetclinic.util.label

@Composable
fun HistorialDetalleScreen(
    onBack: () -> Unit,
    viewModel: HistorialDetalleViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        topBar = { VetTopBar(title = "Detalle de la atención", onBack = onBack) },
        containerColor = VetBackground
    ) { innerPadding ->
        when {
            state.loading -> LoadingScreen(modifier = Modifier.padding(innerPadding))

            state.historial == null -> Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(16.dp)
            ) {
                ErrorBanner(state.error ?: "No se encontró la atención.")
                Spacer(Modifier.height(10.dp))
                TextButton(onClick = viewModel::cargar) {
                    Text("Reintentar", color = VetPrimary, fontWeight = FontWeight.SemiBold)
                }
            }

            else -> {
                val historial = state.historial ?: return@Scaffold
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = MaterialTheme.shapes.large,
                        color = VetPrimary
                    ) {
                        Column(modifier = Modifier.padding(20.dp)) {
                            Text(
                                text = historial.tipo.label(),
                                style = MaterialTheme.typography.titleLarge,
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = historial.nombreMascota,
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color.White.copy(alpha = 0.85f)
                            )
                        }
                    }

                    VetCard(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            InfoRow(Icons.Filled.Pets, "Mascota", historial.nombreMascota)
                            InfoRow(
                                Icons.Filled.MedicalServices,
                                "Tipo",
                                historial.tipo.label()
                            )
                            InfoRow(
                                Icons.Filled.CalendarMonth,
                                "Fecha",
                                historial.fechaRegistro?.formatDateTime() ?: "No registrada"
                            )
                            InfoRow(
                                Icons.Filled.Description,
                                "Cita",
                                "#${historial.idCita}"
                            )
                        }
                    }

                    SectionHeader("Descripción de la atención")
                    VetCard(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = historial.resumen,
                            modifier = Modifier.padding(16.dp),
                            style = MaterialTheme.typography.bodyLarge,
                            color = VetText
                        )
                    }

                    Text(
                        text = "Este registro es de solo lectura y fue creado por el personal de la clínica.",
                        style = MaterialTheme.typography.bodySmall,
                        color = VetTextMuted
                    )
                    Spacer(Modifier.height(8.dp))
                }
            }
        }
    }
}
