package co.edu.iub.vetclinic.ui.screens.calificaciones

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.MedicalServices
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import co.edu.iub.vetclinic.domain.model.EstadoCita
import co.edu.iub.vetclinic.ui.components.ErrorBanner
import co.edu.iub.vetclinic.ui.components.FieldError
import co.edu.iub.vetclinic.ui.components.InfoRow
import co.edu.iub.vetclinic.ui.components.LoadingScreen
import co.edu.iub.vetclinic.ui.components.PrimaryButton
import co.edu.iub.vetclinic.ui.components.RatingStars
import co.edu.iub.vetclinic.ui.components.SectionHeader
import co.edu.iub.vetclinic.ui.components.VetCard
import co.edu.iub.vetclinic.ui.components.VetTextField
import co.edu.iub.vetclinic.ui.components.VetTopBar
import co.edu.iub.vetclinic.ui.state.CalificarCitaUiState
import co.edu.iub.vetclinic.ui.theme.VetBackground
import co.edu.iub.vetclinic.ui.theme.VetPrimary
import co.edu.iub.vetclinic.ui.theme.VetText
import co.edu.iub.vetclinic.ui.theme.VetTextMuted
import co.edu.iub.vetclinic.ui.viewModel.CalificarCitaViewModel
import co.edu.iub.vetclinic.util.formatFull
import co.edu.iub.vetclinic.util.formatTime

@Composable
fun CalificarCitaScreen(
    onBack: () -> Unit,
    onGuardado: () -> Unit,
    viewModel: CalificarCitaViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(state.guardado) {
        if (state.guardado) onGuardado()
    }

    Scaffold(
        topBar = { VetTopBar(title = "Calificar cita", onBack = onBack) },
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
                ErrorBanner(state.error ?: "No se pudo cargar la cita.")
                Spacer(Modifier.height(10.dp))
                TextButton(onClick = viewModel::cargar) {
                    Text("Reintentar", color = VetPrimary, fontWeight = FontWeight.SemiBold)
                }
            }

            state.cita?.estado != EstadoCita.ATENDIDA -> Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(16.dp)
            ) {
                ErrorBanner(state.error ?: "Solo puedes calificar citas atendidas.")
            }

            else -> CalificarContenido(
                state = state,
                modifier = Modifier.padding(innerPadding),
                onPuntuacionChange = viewModel::onPuntuacionChange,
                onComentarioChange = viewModel::onComentarioChange,
                onGuardar = viewModel::guardar
            )
        }
    }
}

@Composable
private fun CalificarContenido(
    state: CalificarCitaUiState,
    modifier: Modifier = Modifier,
    onPuntuacionChange: (Int) -> Unit,
    onComentarioChange: (String) -> Unit,
    onGuardar: () -> Unit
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
                    Icons.Filled.Person,
                    "Atiende",
                    cita.nombreEmpleado ?: "No asignado"
                )
                cita.hora?.let { hora ->
                    InfoRow(
                        Icons.Filled.Schedule,
                        "Hora",
                        hora.formatTime()
                    )
                }
            }
        }

        Spacer(Modifier.height(20.dp))

        if (state.calificacion != null) {
            SectionHeader("Calificación enviada")
            Spacer(Modifier.height(10.dp))
            VetCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        RatingStars(puntuacion = state.calificacion.puntuacion, size = 28)
                        Spacer(Modifier.width(10.dp))
                        Text(
                            text = "${state.calificacion.puntuacion}/5",
                            style = MaterialTheme.typography.titleMedium,
                            color = VetText,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    if (!state.calificacion.comentario.isNullOrBlank()) {
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = state.calificacion.comentario,
                            style = MaterialTheme.typography.bodyMedium,
                            color = VetText
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = "Esta cita ya fue calificada.",
                        style = MaterialTheme.typography.bodySmall,
                        color = VetTextMuted
                    )
                }
            }
        } else {
            SectionHeader("Tu opinión")
            Spacer(Modifier.height(10.dp))
            VetCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "¿Cómo fue la atención?",
                        style = MaterialTheme.typography.titleSmall,
                        color = VetText
                    )
                    Spacer(Modifier.height(10.dp))
                    RatingStars(
                        puntuacion = state.puntuacion,
                        size = 38,
                        interactive = true,
                        onRatingChange = onPuntuacionChange
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = if (state.puntuacion == 0) {
                            "Toca una estrella para calificar."
                        } else {
                            "Seleccionaste ${state.puntuacion} de 5 estrellas."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = VetTextMuted
                    )
                    FieldError(state.puntuacionError)
                    Spacer(Modifier.height(14.dp))
                    VetTextField(
                        value = state.comentario,
                        onValueChange = onComentarioChange,
                        label = "Comentario (opcional)",
                        singleLine = false,
                        minLines = 3
                    )
                    Spacer(Modifier.height(14.dp))
                    PrimaryButton(
                        text = "Enviar calificación",
                        onClick = onGuardar,
                        enabled = state.puntuacion in 1..5,
                        loading = state.guardando
                    )
                }
            }
        }

        Spacer(Modifier.height(20.dp))
    }
}
