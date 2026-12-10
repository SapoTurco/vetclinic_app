package co.edu.iub.vetclinic.ui.screens.calificaciones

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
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
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import co.edu.iub.vetclinic.domain.model.Calificacion
import co.edu.iub.vetclinic.ui.components.EmptyState
import co.edu.iub.vetclinic.ui.components.ErrorBanner
import co.edu.iub.vetclinic.ui.components.LoadingScreen
import co.edu.iub.vetclinic.ui.components.RatingStars
import co.edu.iub.vetclinic.ui.components.VetCard
import co.edu.iub.vetclinic.ui.components.VetTopBar
import co.edu.iub.vetclinic.ui.theme.VetBackground
import co.edu.iub.vetclinic.ui.theme.VetPrimary
import co.edu.iub.vetclinic.ui.theme.VetPrimarySoft
import co.edu.iub.vetclinic.ui.theme.VetText
import co.edu.iub.vetclinic.ui.theme.VetTextMuted
import co.edu.iub.vetclinic.ui.viewModel.CalificacionesViewModel
import co.edu.iub.vetclinic.util.formatDateOnly
import java.util.Locale
import kotlin.math.roundToInt

private val localeNumero = Locale.forLanguageTag("es-CO")

@Composable
fun CalificacionesScreen(
    onBack: () -> Unit,
    viewModel: CalificacionesViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        topBar = { VetTopBar(title = "Mis calificaciones", onBack = onBack) },
        containerColor = VetBackground,
        contentWindowInsets = WindowInsets(0, 0, 0, 0)
    ) { innerPadding ->
        when {
            state.loading -> LoadingScreen(modifier = Modifier.padding(innerPadding))

            state.calificaciones.isEmpty() && state.error != null -> Column(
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

            state.calificaciones.isEmpty() -> Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                EmptyState(
                    icon = Icons.Filled.Star,
                    title = "Aún no has calificado citas",
                    message = "Cuando asistas a una cita, podrás calificar la atención y dejar un comentario."
                )
            }

            else -> LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                state.error?.let { mensaje ->
                    item {
                        ErrorBanner(mensaje)
                    }
                }
                item {
                    ResumenCalificaciones(
                        promedio = state.promedio,
                        total = state.calificaciones.size
                    )
                }
                items(state.calificaciones, key = { it.idCalificacion }) { calificacion ->
                    CalificacionItem(calificacion)
                }
            }
        }
    }
}

@Composable
private fun ResumenCalificaciones(promedio: Double, total: Int) {
    VetCard(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = String.format(localeNumero, "%.1f", promedio),
                    style = MaterialTheme.typography.displaySmall,
                    color = VetText,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = if (total == 1) "1 calificación" else "$total calificaciones",
                    style = MaterialTheme.typography.bodySmall,
                    color = VetTextMuted
                )
            }
            Spacer(Modifier.width(18.dp))
            Column(modifier = Modifier.weight(1f)) {
                RatingStars(puntuacion = promedio.roundToInt(), size = 26)
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "Promedio de las opiniones que has enviado.",
                    style = MaterialTheme.typography.bodySmall,
                    color = VetTextMuted
                )
            }
        }
    }
}

@Composable
private fun CalificacionItem(calificacion: Calificacion) {
    VetCard(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                RatingStars(puntuacion = calificacion.puntuacion)
                Spacer(Modifier.width(10.dp))
                Text(
                    text = "${calificacion.puntuacion}/5",
                    style = MaterialTheme.typography.titleSmall,
                    color = VetText,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.weight(1f))
                calificacion.fecha?.let { fecha ->
                    Text(
                        text = fecha.formatDateOnly(),
                        style = MaterialTheme.typography.bodySmall,
                        color = VetTextMuted
                    )
                }
            }
            Spacer(Modifier.height(8.dp))
            Text(
                text = calificacion.comentario?.takeIf { it.isNotBlank() } ?: "Sin comentario.",
                style = MaterialTheme.typography.bodyMedium,
                color = if (calificacion.comentario.isNullOrBlank()) VetTextMuted else VetText
            )
            Spacer(Modifier.height(8.dp))
            Surface(shape = RoundedCornerShape(50), color = VetPrimarySoft) {
                Text(
                    text = "Cita #${calificacion.idCita}",
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    style = MaterialTheme.typography.labelSmall,
                    color = VetPrimary
                )
            }
        }
    }
}
