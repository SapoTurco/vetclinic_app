package co.edu.iub.vetclinic.ui.screens.citas

import co.edu.iub.vetclinic.ui.state.CitaDetalleUiState
import co.edu.iub.vetclinic.ui.viewModel.CitaDetalleViewModel

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.MedicalServices
import androidx.compose.material.icons.filled.Notes
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import co.edu.iub.vetclinic.domain.model.Cita
import co.edu.iub.vetclinic.domain.model.EstadoCita
import co.edu.iub.vetclinic.domain.model.Historial
import co.edu.iub.vetclinic.ui.components.DividerSoft
import co.edu.iub.vetclinic.ui.components.ErrorBanner
import co.edu.iub.vetclinic.ui.components.EstadoCitaChip
import co.edu.iub.vetclinic.ui.components.InfoRow
import co.edu.iub.vetclinic.ui.components.LoadingScreen
import co.edu.iub.vetclinic.ui.components.PrimaryButton
import co.edu.iub.vetclinic.ui.components.RatingStars
import co.edu.iub.vetclinic.ui.components.SectionHeader
import co.edu.iub.vetclinic.ui.components.VetCard
import co.edu.iub.vetclinic.ui.components.VetTextField
import co.edu.iub.vetclinic.ui.components.VetTopBar
import co.edu.iub.vetclinic.ui.theme.VetBackground
import co.edu.iub.vetclinic.ui.theme.VetBorder
import co.edu.iub.vetclinic.ui.theme.VetError
import co.edu.iub.vetclinic.ui.theme.VetPrimary
import co.edu.iub.vetclinic.ui.theme.VetPrimarySoft
import co.edu.iub.vetclinic.ui.theme.VetText
import co.edu.iub.vetclinic.ui.theme.VetTextMuted
import co.edu.iub.vetclinic.util.formatDateOnly
import co.edu.iub.vetclinic.util.formatFull
import co.edu.iub.vetclinic.util.formatTime
import co.edu.iub.vetclinic.util.label

@Composable
fun CitaDetalleScreen(
    onBack: () -> Unit,
    viewModel: CitaDetalleViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    var mostrarCancelar by remember { mutableStateOf(false) }

    LaunchedEffect(state.mensaje) {
        val mensaje = state.mensaje
        if (mensaje != null) {
            snackbarHostState.showSnackbar(mensaje)
            viewModel.consumirMensaje()
        }
    }

    Scaffold(
        topBar = { VetTopBar(title = "Detalle de la cita", onBack = onBack) },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = VetBackground
    ) { innerPadding ->
        when {
            state.loading -> LoadingScreen(modifier = Modifier.padding(innerPadding))
            state.cita == null -> Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(16.dp)
            ) {
                ErrorBanner(state.error ?: "No se encontró la cita.")
                Spacer(Modifier.height(10.dp))
                TextButton(onClick = viewModel::cargar) {
                    Text("Reintentar", color = VetPrimary, fontWeight = FontWeight.SemiBold)
                }
            }

            else -> CitaDetalleContenido(
                state = state,
                modifier = Modifier.padding(innerPadding),
                onCancelarClick = { mostrarCancelar = true },
                onCalificar = viewModel::calificar
            )
        }
    }

    if (mostrarCancelar) {
        AlertDialog(
            onDismissRequest = { mostrarCancelar = false },
            title = { Text("Cancelar cita") },
            text = {
                Text("¿Seguro que deseas cancelar esta cita? Esta acción no se puede deshacer.")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        mostrarCancelar = false
                        viewModel.cancelar()
                    }
                ) {
                    Text("Sí, cancelar", color = VetError, fontWeight = FontWeight.SemiBold)
                }
            },
            dismissButton = {
                TextButton(onClick = { mostrarCancelar = false }) {
                    Text("Volver", color = VetTextMuted)
                }
            }
        )
    }
}

@Composable
private fun CitaDetalleContenido(
    state: CitaDetalleUiState,
    modifier: Modifier = Modifier,
    onCancelarClick: () -> Unit,
    onCalificar: (Int, String) -> Unit
) {
    val cita = state.cita ?: return
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        if (state.error != null) {
            ErrorBanner(state.error)
            Spacer(Modifier.height(12.dp))
        }

        CitaHero(cita)
        Spacer(Modifier.height(14.dp))

        VetCard(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp)) {
                InfoRow(Icons.Filled.Pets, "Mascota", cita.nombreMascota)
                InfoRow(Icons.Filled.MedicalServices, "Servicio", cita.nombreServicio)
                InfoRow(
                    Icons.Filled.CalendarMonth,
                    "Fecha",
                    cita.fecha?.formatFull() ?: "Por confirmar"
                )
                InfoRow(
                    Icons.Filled.Schedule,
                    "Hora",
                    cita.hora?.formatTime() ?: "Por confirmar"
                )
                InfoRow(
                    Icons.Filled.Person,
                    "Atiende",
                    cita.nombreEmpleado ?: "Se asignará al confirmar"
                )
                InfoRow(Icons.Filled.Notes, "Motivo", cita.motivo ?: "No registrado")
                if (!cita.observaciones.isNullOrBlank()) {
                    DividerSoft(modifier = Modifier.padding(vertical = 8.dp))
                    Text(
                        text = "Observaciones",
                        style = MaterialTheme.typography.labelMedium,
                        color = VetTextMuted
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = cita.observaciones,
                        style = MaterialTheme.typography.bodyMedium,
                        color = VetText
                    )
                }
            }
        }

        if (cita.puedeCancelar) {
            Spacer(Modifier.height(14.dp))
            OutlinedButton(
                onClick = onCancelarClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = MaterialTheme.shapes.medium,
                border = BorderStroke(1.dp, VetError),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = VetError)
            ) {
                Text("Cancelar cita", fontWeight = FontWeight.SemiBold)
            }
        }

        if (cita.estado == EstadoCita.ATENDIDA) {
            Spacer(Modifier.height(22.dp))
            SectionHeader("Historial de esta cita")
            Spacer(Modifier.height(10.dp))
            if (state.historial.isEmpty()) {
                VetCard(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "El veterinario aún no ha registrado el historial de esta cita.",
                        modifier = Modifier.padding(16.dp),
                        style = MaterialTheme.typography.bodyMedium,
                        color = VetTextMuted
                    )
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    state.historial.forEach { historial ->
                        HistorialCard(historial)
                    }
                }
            }

            Spacer(Modifier.height(22.dp))
            SectionHeader("Califica tu cita")
            Spacer(Modifier.height(10.dp))
            CalificacionCard(
                calificacion = state.calificacion,
                guardando = state.guardandoCalificacion,
                onCalificar = onCalificar
            )
        } else {
            Spacer(Modifier.height(18.dp))
            Text(
                text = "El historial médico y la calificación estarán disponibles cuando la cita haya sido atendida.",
                style = MaterialTheme.typography.bodySmall,
                color = VetTextMuted
            )
        }

        Spacer(Modifier.height(20.dp))
    }
}

@Composable
private fun CitaHero(cita: Cita) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = VetPrimary
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(shape = RoundedCornerShape(50), color = androidx.compose.ui.graphics.Color.White.copy(alpha = 0.18f)) {
                    Icon(
                        imageVector = Icons.Filled.Pets,
                        contentDescription = null,
                        modifier = Modifier.padding(9.dp).width(24.dp),
                        tint = androidx.compose.ui.graphics.Color.White
                    )
                }
                Spacer(Modifier.width(10.dp))
                Text(
                    text = cita.nombreMascota,
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.titleLarge,
                    color = androidx.compose.ui.graphics.Color.White,
                    fontWeight = FontWeight.Bold
                )
                EstadoCitaChip(cita.estado)
            }
            Spacer(Modifier.height(12.dp))
            Text(
                text = cita.nombreServicio,
                style = MaterialTheme.typography.bodyLarge,
                color = androidx.compose.ui.graphics.Color.White
            )
            Text(
                text = buildString {
                    append(cita.fecha?.formatFull() ?: "Fecha por confirmar")
                    cita.hora?.let { append(" · ").append(it.formatTime()) }
                },
                style = MaterialTheme.typography.bodyMedium,
                color = androidx.compose.ui.graphics.Color.White.copy(alpha = 0.85f)
            )
        }
    }
}

@Composable
private fun HistorialCard(historial: Historial) {
    VetCard(modifier = Modifier.fillMaxWidth()) {
        Row(modifier = Modifier.padding(14.dp)) {
            Surface(shape = RoundedCornerShape(12.dp), color = VetPrimarySoft) {
                Icon(
                    imageVector = Icons.Filled.Description,
                    contentDescription = null,
                    modifier = Modifier.padding(8.dp).width(20.dp),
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
                    color = VetText
                )
                historial.fechaRegistro?.let {
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = it.formatDateOnly(),
                        style = MaterialTheme.typography.bodySmall,
                        color = VetTextMuted
                    )
                }
            }
        }
    }
}

@Composable
private fun CalificacionCard(
    calificacion: co.edu.iub.vetclinic.domain.model.Calificacion?,
    guardando: Boolean,
    onCalificar: (Int, String) -> Unit
) {
    if (calificacion != null) {
        VetCard(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    RatingStars(puntuacion = calificacion.puntuacion)
                    Spacer(Modifier.width(10.dp))
                    Text(
                        text = "${calificacion.puntuacion}/5",
                        style = MaterialTheme.typography.titleMedium,
                        color = VetText,
                        fontWeight = FontWeight.Bold
                    )
                }
                if (!calificacion.comentario.isNullOrBlank()) {
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = calificacion.comentario,
                        style = MaterialTheme.typography.bodyMedium,
                        color = VetText
                    )
                }
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "¡Gracias por calificar tu cita!",
                    style = MaterialTheme.typography.bodySmall,
                    color = VetTextMuted
                )
            }
        }
        return
    }

    var puntuacion by rememberSaveable { mutableIntStateOf(0) }
    var comentario by rememberSaveable { mutableStateOf("") }

    VetCard(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "¿Cómo fue tu experiencia?",
                style = MaterialTheme.typography.titleSmall,
                color = VetText
            )
            Spacer(Modifier.height(8.dp))
            RatingStars(
                puntuacion = puntuacion,
                size = 34,
                interactive = true,
                onRatingChange = { puntuacion = it }
            )
            Spacer(Modifier.height(12.dp))
            VetTextField(
                value = comentario,
                onValueChange = { comentario = it },
                label = "Comentario (opcional)",
                singleLine = false,
                minLines = 3
            )
            Spacer(Modifier.height(12.dp))
            PrimaryButton(
                text = "Enviar calificación",
                onClick = { onCalificar(puntuacion, comentario) },
                loading = guardando
            )
        }
    }
}
