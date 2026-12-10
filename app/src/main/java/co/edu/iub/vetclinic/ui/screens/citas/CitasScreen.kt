package co.edu.iub.vetclinic.ui.screens.citas

import co.edu.iub.vetclinic.ui.viewModel.CitasViewModel

import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.MedicalServices
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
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
import co.edu.iub.vetclinic.domain.model.Cita
import co.edu.iub.vetclinic.domain.model.EstadoCita
import co.edu.iub.vetclinic.ui.components.EmptyState
import co.edu.iub.vetclinic.ui.components.ErrorBanner
import co.edu.iub.vetclinic.ui.components.EstadoCitaChip
import co.edu.iub.vetclinic.ui.components.LoadingScreen
import co.edu.iub.vetclinic.ui.components.VetCard
import co.edu.iub.vetclinic.ui.components.VetTopBar
import co.edu.iub.vetclinic.ui.theme.VetBackground
import co.edu.iub.vetclinic.ui.theme.VetPrimary
import co.edu.iub.vetclinic.ui.theme.VetPrimarySoft
import co.edu.iub.vetclinic.ui.theme.VetSurface
import co.edu.iub.vetclinic.ui.theme.VetText
import co.edu.iub.vetclinic.ui.theme.VetTextMuted
import co.edu.iub.vetclinic.util.formatMonthShort
import co.edu.iub.vetclinic.util.formatShort
import co.edu.iub.vetclinic.util.formatTime
import co.edu.iub.vetclinic.util.label

@Composable
fun CitasScreen(
    onAgendarCita: () -> Unit,
    onVerCita: (Int) -> Unit,
    viewModel: CitasViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        viewModel.cargar()
    }

    Scaffold(
        topBar = { VetTopBar(title = "Mis citas", subtitle = "Gestiona tus reservas") },
        containerColor = VetBackground,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        floatingActionButton = {
            FloatingActionButton(
                onClick = onAgendarCita,
                containerColor = VetPrimary,
                contentColor = Color.White
            ) {
                Icon(Icons.Filled.Add, contentDescription = "Agendar cita")
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = state.filtro == null,
                    onClick = { viewModel.cambiarFiltro(null) },
                    label = { Text("Todas") },
                    colors = filterColors()
                )
                EstadoCita.entries.forEach { estado ->
                    FilterChip(
                        selected = state.filtro == estado,
                        onClick = { viewModel.cambiarFiltro(estado) },
                        label = { Text(estado.label()) },
                        colors = filterColors()
                    )
                }
            }

            when {
                state.loading -> LoadingScreen(message = "Cargando tus citas...")
                state.error != null && state.citas.isEmpty() -> {
                    Column(modifier = Modifier.padding(16.dp)) {
                        state.error?.let { ErrorBanner(it) }
                    }
                }
                state.visibles.isEmpty() -> {
                    EmptyState(
                        icon = Icons.Filled.CalendarMonth,
                        title = "Sin citas para mostrar",
                        message = if (state.filtro == null) {
                            "Agenda tu primera cita y aparecerá aquí."
                        } else {
                            "No tienes citas con el estado seleccionado."
                        },
                        actionText = "Agendar cita",
                        onAction = onAgendarCita
                    )
                }
                else -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 96.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(state.visibles, key = { it.idCita }) { cita ->
                            CitaCard(cita = cita, onClick = { onVerCita(cita.idCita) })
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun filterColors() = FilterChipDefaults.filterChipColors(
    selectedContainerColor = VetPrimarySoft,
    selectedLabelColor = VetPrimary,
    containerColor = VetSurface,
    labelColor = VetTextMuted
)

@Composable
private fun CitaCard(cita: Cita, onClick: () -> Unit) {
    VetCard(modifier = Modifier.fillMaxWidth(), onClick = onClick) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(shape = RoundedCornerShape(14.dp), color = VetPrimarySoft) {
                Column(
                    modifier = Modifier
                        .width(56.dp)
                        .padding(vertical = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = cita.fecha?.formatMonthShort()?.uppercase() ?: "--",
                        style = MaterialTheme.typography.labelSmall,
                        color = VetPrimary,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = cita.fecha?.dayOfMonth?.toString() ?: "--",
                        style = MaterialTheme.typography.headlineSmall,
                        color = VetPrimary,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = cita.nombreMascota,
                    style = MaterialTheme.typography.titleMedium,
                    color = VetText
                )
                Text(
                    text = cita.nombreServicio,
                    style = MaterialTheme.typography.bodySmall,
                    color = VetTextMuted
                )
                Spacer(Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Filled.MedicalServices,
                        contentDescription = null,
                        modifier = Modifier.width(14.dp),
                        tint = VetTextMuted
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = buildString {
                            append(cita.fecha?.formatShort() ?: "Por confirmar")
                            cita.hora?.let { append(" · ").append(it.formatTime()) }
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = VetText
                    )
                }
                Spacer(Modifier.height(7.dp))
                EstadoCitaChip(cita.estado)
            }
            Icon(Icons.Filled.ChevronRight, contentDescription = null, tint = VetTextMuted)
        }
    }
}
