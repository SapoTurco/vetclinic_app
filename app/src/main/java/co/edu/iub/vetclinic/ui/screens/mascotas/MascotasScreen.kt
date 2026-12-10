package co.edu.iub.vetclinic.ui.screens.mascotas

import co.edu.iub.vetclinic.ui.viewModel.MascotasViewModel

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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import co.edu.iub.vetclinic.domain.model.HorarioClinica
import co.edu.iub.vetclinic.domain.model.Mascota
import co.edu.iub.vetclinic.domain.model.SexoMascota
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
import java.time.Period

@Composable
fun MascotasScreen(
    onAgregarMascota: () -> Unit,
    onEditarMascota: (Int) -> Unit,
    onVerHistorial: (Int) -> Unit,
    viewModel: MascotasViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        viewModel.cargar()
    }

    Scaffold(
        topBar = { VetTopBar(title = "Mis mascotas", subtitle = "Máximo 5 mascotas activas") },
        containerColor = VetBackground,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        floatingActionButton = {
            FloatingActionButton(
                onClick = onAgregarMascota,
                containerColor = VetPrimary,
                contentColor = Color.White
            ) {
                Icon(Icons.Filled.Add, contentDescription = "Agregar mascota")
            }
        }
    ) { innerPadding ->
        when {
            state.loading -> LoadingScreen(modifier = Modifier.padding(innerPadding))
            state.error != null && state.mascotas.isEmpty() -> Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(16.dp)
            ) {
                state.error?.let { ErrorBanner(it) }
            }
            state.mascotas.isEmpty() -> Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                EmptyState(
                    icon = Icons.Filled.Pets,
                    title = "Aún no tienes mascotas",
                    message = "Registra a tu mascota para agendar citas y llevar su historial.",
                    actionText = "Agregar mascota",
                    onAction = onAgregarMascota
                )
            }
            else -> LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 96.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    if (state.mascotas.size >= 5) {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = MaterialTheme.shapes.medium,
                            color = VetPrimarySoft
                        ) {
                            Text(
                                text = "Has alcanzado el límite de 5 mascotas activas.",
                                modifier = Modifier.padding(12.dp),
                                style = MaterialTheme.typography.bodySmall,
                                color = VetPrimary
                            )
                        }
                    }
                }
                items(state.mascotas, key = { it.idMascota }) { mascota ->
                    MascotaCard(
                        mascota = mascota,
                        onClick = { onVerHistorial(mascota.idMascota) },
                        onEditar = { onEditarMascota(mascota.idMascota) }
                    )
                }
            }
        }
    }
}

@Composable
private fun MascotaCard(
    mascota: Mascota,
    onClick: () -> Unit,
    onEditar: () -> Unit
) {
    VetCard(modifier = Modifier.fillMaxWidth(), onClick = onClick) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(shape = CircleShape, color = VetPrimarySoft) {
                Icon(
                    imageVector = Icons.Filled.Pets,
                    contentDescription = null,
                    modifier = Modifier.padding(12.dp).size(26.dp),
                    tint = VetPrimary
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = mascota.nombre,
                    style = MaterialTheme.typography.titleMedium,
                    color = VetText
                )
                Text(
                    text = mascota.descripcionCorta,
                    style = MaterialTheme.typography.bodySmall,
                    color = VetTextMuted
                )
                Spacer(Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Surface(shape = RoundedCornerShape(50), color = VetPrimarySoft) {
                        Text(
                            text = if (mascota.sexo == SexoMascota.MACHO) "Macho" else "Hembra",
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp),
                            style = MaterialTheme.typography.labelSmall,
                            color = VetPrimary
                        )
                    }
                    mascota.fechaNacimiento?.let { nacimiento ->
                        val años = Period.between(nacimiento, HorarioClinica.hoy()).years
                        if (años >= 0) {
                            Surface(shape = RoundedCornerShape(50), color = VetPrimarySoft) {
                                Text(
                                    text = if (años == 0) "Menos de 1 año" else "$años años",
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = VetPrimary
                                )
                            }
                        }
                    }
                }
                mascota.peso?.let { peso ->
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "${peso.stripTrailingZeros().toPlainString()} kg",
                        style = MaterialTheme.typography.bodySmall,
                        color = VetTextMuted
                    )
                }
            }
            IconButton(onClick = onEditar) {
                Icon(
                    imageVector = Icons.Filled.Edit,
                    contentDescription = "Editar mascota",
                    tint = VetTextMuted
                )
            }
            Icon(
                imageVector = Icons.Filled.ChevronRight,
                contentDescription = "Ver historial",
                tint = VetTextMuted,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}
