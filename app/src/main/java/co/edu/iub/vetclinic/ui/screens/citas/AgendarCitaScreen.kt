package co.edu.iub.vetclinic.ui.screens.citas

import co.edu.iub.vetclinic.ui.viewModel.AgendarCitaViewModel

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import co.edu.iub.vetclinic.domain.model.Mascota
import co.edu.iub.vetclinic.domain.model.Servicio
import co.edu.iub.vetclinic.ui.components.EmptyState
import co.edu.iub.vetclinic.ui.components.ErrorBanner
import co.edu.iub.vetclinic.ui.components.LoadingScreen
import co.edu.iub.vetclinic.ui.components.PrimaryButton
import co.edu.iub.vetclinic.ui.components.SectionHeader
import co.edu.iub.vetclinic.ui.components.VetCard
import co.edu.iub.vetclinic.ui.components.VetTextField
import co.edu.iub.vetclinic.ui.components.VetTopBar
import co.edu.iub.vetclinic.ui.theme.VetBackground
import co.edu.iub.vetclinic.ui.theme.VetBorder
import co.edu.iub.vetclinic.ui.theme.VetPrimary
import co.edu.iub.vetclinic.ui.theme.VetPrimarySoft
import co.edu.iub.vetclinic.ui.theme.VetSurface
import co.edu.iub.vetclinic.ui.theme.VetText
import co.edu.iub.vetclinic.ui.theme.VetTextMuted
import co.edu.iub.vetclinic.util.formatCurrency
import co.edu.iub.vetclinic.util.formatMonthShort
import co.edu.iub.vetclinic.util.formatTime
import co.edu.iub.vetclinic.util.label

@Composable
fun AgendarCitaScreen(
    onBack: () -> Unit,
    onCreada: () -> Unit,
    onAgregarMascota: () -> Unit,
    viewModel: AgendarCitaViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        viewModel.refrescar()
    }

    LaunchedEffect(state.creada) {
        if (state.creada) onCreada()
    }

    Scaffold(
        topBar = { VetTopBar(title = "Agendar cita", onBack = onBack) },
        containerColor = VetBackground
    ) { innerPadding ->
        when {
            state.loading -> LoadingScreen(modifier = Modifier.padding(innerPadding))
            state.mascotas.isEmpty() -> Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                EmptyState(
                    icon = Icons.Filled.Pets,
                    title = "Primero registra tu mascota",
                    message = "Necesitas al menos una mascota registrada para poder agendar una cita.",
                    actionText = "Agregar mascota",
                    onAction = onAgregarMascota
                )
            }

            else -> Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp)
            ) {
                if (state.error != null) {
                    ErrorBanner(state.error!!)
                    Spacer(Modifier.height(12.dp))
                }

                SectionHeader("Mascota")
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    state.mascotas.forEach { mascota ->
                        FilterChip(
                            selected = state.idMascota == mascota.idMascota,
                            onClick = { viewModel.onMascotaChange(mascota.idMascota) },
                            label = { Text(mascota.nombre) },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Filled.Pets,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = VetPrimarySoft,
                                selectedLabelColor = VetPrimary,
                                containerColor = VetSurface,
                                labelColor = VetTextMuted
                            )
                        )
                    }
                }

                Spacer(Modifier.height(22.dp))
                SectionHeader("Servicio")
                Spacer(Modifier.height(8.dp))
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    state.servicios.forEach { servicio ->
                        ServicioItem(
                            servicio = servicio,
                            seleccionado = state.idServicio == servicio.idServicio,
                            onClick = { viewModel.onServicioChange(servicio.idServicio) }
                        )
                    }
                }

                Spacer(Modifier.height(22.dp))
                SectionHeader("Fecha")
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    state.dias.forEach { dia ->
                        FilterChip(
                            selected = state.fecha == dia,
                            onClick = { viewModel.onFechaChange(dia) },
                            label = {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(
                                        text = dia.dayOfMonth.toString(),
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = dia.formatMonthShort(),
                                        style = MaterialTheme.typography.labelSmall
                                    )
                                }
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = VetPrimarySoft,
                                selectedLabelColor = VetPrimary,
                                containerColor = VetSurface,
                                labelColor = VetTextMuted
                            )
                        )
                    }
                }

                Spacer(Modifier.height(22.dp))
                SectionHeader("Horario disponible")
                Spacer(Modifier.height(8.dp))
                when {
                    state.cargandoSlots -> Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            color = VetPrimary,
                            strokeWidth = 2.dp
                        )
                        Spacer(Modifier.width(10.dp))
                        Text(
                            text = "Consultando disponibilidad...",
                            style = MaterialTheme.typography.bodySmall,
                            color = VetTextMuted
                        )
                    }

                    state.slots.isEmpty() -> Text(
                        text = "No hay horarios disponibles para esta fecha. Prueba con otro día.",
                        style = MaterialTheme.typography.bodySmall,
                        color = VetTextMuted
                    )

                    else -> Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        state.slots.forEach { slot ->
                            FilterChip(
                                selected = state.slotSeleccionado == slot,
                                onClick = { viewModel.onSlotChange(slot) },
                                label = { Text(slot.formatTime()) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = VetPrimarySoft,
                                    selectedLabelColor = VetPrimary,
                                    containerColor = VetSurface,
                                    labelColor = VetTextMuted
                                )
                            )
                        }
                    }
                }

                Spacer(Modifier.height(22.dp))
                VetTextField(
                    value = state.motivo,
                    onValueChange = viewModel::onMotivoChange,
                    label = "Motivo de la cita (opcional)",
                    singleLine = false,
                    minLines = 2
                )

                Spacer(Modifier.height(22.dp))
                PrimaryButton(
                    text = "Confirmar cita",
                    onClick = viewModel::crear,
                    loading = state.creando,
                    enabled = state.idMascota != null && state.idServicio != null && state.slotSeleccionado != null
                )
                Spacer(Modifier.height(10.dp))
                Text(
                    text = "La cita quedará pendiente de confirmación por parte de la clínica.",
                    style = MaterialTheme.typography.bodySmall,
                    color = VetTextMuted
                )
                Spacer(Modifier.height(20.dp))
            }
        }
    }
}

@Composable
private fun ServicioItem(
    servicio: Servicio,
    seleccionado: Boolean,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        color = if (seleccionado) VetPrimarySoft else VetSurface,
        border = BorderStroke(1.dp, if (seleccionado) VetPrimary else VetBorder)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = servicio.nombre,
                    style = MaterialTheme.typography.titleSmall,
                    color = VetText
                )
                Text(
                    text = "${servicio.tipoServicio.label()} · ${servicio.duracionMinutos} min",
                    style = MaterialTheme.typography.bodySmall,
                    color = VetTextMuted
                )
                servicio.descripcion?.takeIf { it.isNotBlank() }?.let {
                    Spacer(Modifier.height(3.dp))
                    Text(
                        text = it,
                        style = MaterialTheme.typography.bodySmall,
                        color = VetTextMuted,
                        maxLines = 2
                    )
                }
            }
            Spacer(Modifier.width(10.dp))
            Text(
                text = servicio.precio.formatCurrency(),
                style = MaterialTheme.typography.titleSmall,
                color = VetPrimary,
                fontWeight = FontWeight.Bold
            )
        }
    }
}
