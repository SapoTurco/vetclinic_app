package co.edu.iub.vetclinic.ui.screens.home

import co.edu.iub.vetclinic.ui.viewModel.HomeViewModel

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material.icons.filled.ReceiptLong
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import co.edu.iub.vetclinic.R
import co.edu.iub.vetclinic.domain.model.Cita
import co.edu.iub.vetclinic.domain.model.Cliente
import co.edu.iub.vetclinic.ui.components.AvatarCircle
import co.edu.iub.vetclinic.ui.components.EstadoCitaChip
import co.edu.iub.vetclinic.ui.components.ErrorBanner
import co.edu.iub.vetclinic.ui.components.LoadingScreen
import co.edu.iub.vetclinic.ui.components.PrimaryButton
import co.edu.iub.vetclinic.ui.components.SectionHeader
import co.edu.iub.vetclinic.ui.components.VetCard
import co.edu.iub.vetclinic.ui.theme.VetBackground
import co.edu.iub.vetclinic.ui.theme.VetPrimary
import co.edu.iub.vetclinic.ui.theme.VetPrimarySoft
import co.edu.iub.vetclinic.ui.theme.VetSurface
import co.edu.iub.vetclinic.ui.theme.VetText
import co.edu.iub.vetclinic.ui.theme.VetTextMuted
import co.edu.iub.vetclinic.ui.theme.VetWarningSoft
import co.edu.iub.vetclinic.util.formatCurrency
import co.edu.iub.vetclinic.util.formatMonthShort
import co.edu.iub.vetclinic.util.formatShort
import co.edu.iub.vetclinic.util.formatTime

@Composable
fun HomeScreen(
    onAgendarCita: () -> Unit,
    onVerCita: (Int) -> Unit,
    onVerMascotas: () -> Unit,
    onVerPagos: () -> Unit,
    onVerCitas: () -> Unit,
    viewModel: HomeViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        viewModel.cargar()
    }

    Scaffold(
        containerColor = VetBackground,
        contentWindowInsets = WindowInsets(0, 0, 0, 0)
    ) { innerPadding ->
        when {
            state.loading && state.cliente == null -> {
                LoadingScreen(modifier = Modifier.padding(innerPadding))
            }

            state.cliente == null && state.error != null -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .padding(24.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    state.error?.let { ErrorBanner(it) }
                    Spacer(Modifier.height(10.dp))
                    TextButton(onClick = viewModel::cargar) {
                        Text("Reintentar", color = VetPrimary, fontWeight = FontWeight.SemiBold)
                    }
                }
            }

            else -> {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    contentPadding = PaddingValues(bottom = 26.dp)
                ) {
                    item {
                        HomeHeader(state.cliente)
                    }
                    item {
                        Spacer(Modifier.height(16.dp))
                    }
                    state.error?.let { mensaje ->
                        item {
                            ErrorBanner(
                                message = mensaje,
                                modifier = Modifier.padding(horizontal = 16.dp)
                            )
                            Spacer(Modifier.height(12.dp))
                        }
                    }
                    item {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            StatCard(
                                icon = Icons.Filled.Pets,
                                value = state.totalMascotas.toString(),
                                label = "Mascotas",
                                modifier = Modifier.weight(1f)
                            )
                            StatCard(
                                icon = Icons.Filled.CalendarMonth,
                                value = state.citasActivas.toString(),
                                label = "Citas activas",
                                modifier = Modifier.weight(1f)
                            )
                            StatCard(
                                icon = Icons.Filled.ReceiptLong,
                                value = state.facturasPendientes.toString(),
                                label = "Por pagar",
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                    item {
                        Spacer(Modifier.height(22.dp))
                        SectionHeader(
                            title = "Próxima cita",
                            modifier = Modifier.padding(horizontal = 16.dp),
                            actionText = "Ver todas",
                            onAction = onVerCitas
                        )
                        Spacer(Modifier.height(10.dp))
                    }
                    item {
                        val cita = state.proximaCita
                        cita?.let {
                            ProximaCitaCard(
                                cita = it,
                                onClick = { onVerCita(it.idCita) }
                            )
                        }
                        if (cita == null) {
                            SinCitaCard(onAgendarCita)
                        }
                    }
                    item {
                        Spacer(Modifier.height(22.dp))
                        SectionHeader(
                            title = "Acciones rápidas",
                            modifier = Modifier.padding(horizontal = 16.dp)
                        )
                        Spacer(Modifier.height(10.dp))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            QuickActionCard(
                                icon = Icons.Filled.Add,
                                title = "Agendar cita",
                                subtitle = "Reserva un servicio",
                                onClick = onAgendarCita,
                                modifier = Modifier.weight(1f)
                            )
                            QuickActionCard(
                                icon = Icons.Filled.Pets,
                                title = "Mis mascotas",
                                subtitle = "Gestiona sus datos",
                                onClick = onVerMascotas,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                    if (state.saldoPendiente.signum() > 0) {
                        item {
                            Spacer(Modifier.height(22.dp))
                            SaldoPendienteCard(
                                saldo = state.saldoPendiente.formatCurrency(),
                                onPagar = onVerPagos
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HomeHeader(cliente: Cliente?) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                VetPrimary,
                RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp)
            )
    ) {
        Column(
            modifier = Modifier
                .statusBarsPadding()
                .padding(horizontal = 18.dp, vertical = 16.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                AvatarCircle(
                    initials = cliente?.iniciales ?: "VC",
                    size = 52
                )
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Hola, ${cliente?.primerNombre ?: "cliente"} 👋",
                        style = MaterialTheme.typography.titleLarge,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = cliente?.correo ?: "Bienvenido a VetClinic",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.85f)
                    )
                }
                Image(
                    painter = painterResource(R.drawable.logo_vetclinic),
                    contentDescription = "Logo de VetClinic",
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .border(2.dp, Color.White.copy(alpha = 0.85f), CircleShape)
                )
            }
            Spacer(Modifier.height(14.dp))
            Text(
                text = "Cuida la salud y el bienestar de tu mascota desde un solo lugar.",
                style = MaterialTheme.typography.bodyMedium,
                color = Color.White.copy(alpha = 0.9f)
            )
        }
    }
}

@Composable
private fun StatCard(
    icon: ImageVector,
    value: String,
    label: String,
    modifier: Modifier = Modifier
) {
    VetCard(modifier = modifier) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 14.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(icon, contentDescription = null, tint = VetPrimary, modifier = Modifier.size(22.dp))
            Spacer(Modifier.height(6.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge,
                color = VetText,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                color = VetTextMuted,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun ProximaCitaCard(cita: Cita, onClick: () -> Unit) {
    VetCard(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        onClick = onClick
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            DateBadge(cita)
            Spacer(Modifier.width(14.dp))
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
                Text(
                    text = buildString {
                        append(cita.fecha?.formatShort() ?: "Fecha por confirmar")
                        cita.hora?.let { append(" · ").append(it.formatTime()) }
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = VetText
                )
                Spacer(Modifier.height(6.dp))
                EstadoCitaChip(cita.estado)
            }
            Icon(Icons.Filled.ChevronRight, contentDescription = null, tint = VetTextMuted)
        }
    }
}

@Composable
private fun DateBadge(cita: Cita) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = VetPrimarySoft
    ) {
        Column(
            modifier = Modifier
                .width(58.dp)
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
}

@Composable
private fun SinCitaCard(onAgendarCita: () -> Unit) {
    VetCard(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Surface(shape = RoundedCornerShape(50), color = VetPrimarySoft) {
                Icon(
                    imageVector = Icons.Filled.CalendarMonth,
                    contentDescription = null,
                    modifier = Modifier.padding(12.dp).size(26.dp),
                    tint = VetPrimary
                )
            }
            Spacer(Modifier.height(10.dp))
            Text(
                text = "No tienes citas próximas",
                style = MaterialTheme.typography.titleMedium,
                color = VetText
            )
            Text(
                text = "Agenda una consulta o un servicio de estética para tu mascota.",
                style = MaterialTheme.typography.bodySmall,
                color = VetTextMuted
            )
            Spacer(Modifier.height(14.dp))
            PrimaryButton(
                text = "Agendar cita",
                onClick = onAgendarCita,
                modifier = Modifier.fillMaxWidth(0.8f)
            )
        }
    }
}

@Composable
private fun QuickActionCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    VetCard(modifier = modifier, onClick = onClick) {
        Column(modifier = Modifier.padding(14.dp)) {
            Surface(shape = RoundedCornerShape(12.dp), color = VetPrimarySoft) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    modifier = Modifier.padding(8.dp).size(20.dp),
                    tint = VetPrimary
                )
            }
            Spacer(Modifier.height(10.dp))
            Text(title, style = MaterialTheme.typography.titleSmall, color = VetText)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = VetTextMuted)
        }
    }
}

@Composable
private fun SaldoPendienteCard(saldo: String, onPagar: () -> Unit) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        shape = MaterialTheme.shapes.medium,
        color = VetWarningSoft
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Filled.Payments, contentDescription = null, tint = VetPrimary)
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Saldo pendiente",
                    style = MaterialTheme.typography.bodySmall,
                    color = VetTextMuted
                )
                Text(
                    text = saldo,
                    style = MaterialTheme.typography.titleMedium,
                    color = VetText,
                    fontWeight = FontWeight.Bold
                )
            }
            TextButton(onClick = onPagar) {
                Text("Pagar", color = VetPrimary, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}
