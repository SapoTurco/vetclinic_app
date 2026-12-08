package co.edu.iub.vetclinic.ui.screens.citas

import co.edu.iub.vetclinic.ui.viewModel.AgendarCitaViewModel

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import co.edu.iub.vetclinic.domain.model.Mascota
import co.edu.iub.vetclinic.domain.model.Servicio
import co.edu.iub.vetclinic.domain.model.TipoServicio
import co.edu.iub.vetclinic.ui.components.EmptyState
import co.edu.iub.vetclinic.ui.components.ErrorBanner
import co.edu.iub.vetclinic.ui.components.FieldError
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
import co.edu.iub.vetclinic.util.formatFull
import co.edu.iub.vetclinic.util.formatMonthYear
import co.edu.iub.vetclinic.util.formatTime
import co.edu.iub.vetclinic.util.label
import kotlinx.coroutines.delay
import java.time.LocalDate
import java.time.YearMonth

@Composable
fun AgendarCitaScreen(
    onBack: () -> Unit,
    onCreada: () -> Unit,
    onAgregarMascota: () -> Unit,
    viewModel: AgendarCitaViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val motivoRequester = remember { BringIntoViewRequester() }
    val motivoInteraction = remember { MutableInteractionSource() }
    val motivoFocused by motivoInteraction.collectIsFocusedAsState()
    val density = LocalDensity.current
    val tecladoVisible = WindowInsets.ime.getBottom(density) > 0

    LaunchedEffect(motivoFocused) {
        if (motivoFocused) {
            delay(350)
            motivoRequester.bringIntoView()
            delay(350)
            motivoRequester.bringIntoView()
        }
    }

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
                    .imePadding()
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
                FieldError(state.errorMascota)

                Spacer(Modifier.height(22.dp))
                SectionHeader("Tipo de servicio")
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    TipoServicio.entries.forEach { tipo ->
                        FilterChip(
                            selected = state.tipoServicio == tipo,
                            onClick = { viewModel.onTipoServicioChange(tipo) },
                            label = { Text(tipo.label()) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = VetPrimarySoft,
                                selectedLabelColor = VetPrimary,
                                containerColor = VetSurface,
                                labelColor = VetTextMuted
                            )
                        )
                    }
                }
                FieldError(state.errorTipoServicio)

                if (state.tipoServicio == null) {
                    Spacer(Modifier.height(16.dp))
                    Text(
                        text = "Elige un tipo de servicio para ver las opciones disponibles.",
                        style = MaterialTheme.typography.bodySmall,
                        color = VetTextMuted
                    )
                } else {
                    val serviciosDelTipo = state.servicios.filter {
                        it.tipoServicio == state.tipoServicio
                    }
                    Spacer(Modifier.height(22.dp))
                    SectionHeader("Servicio")
                    Spacer(Modifier.height(8.dp))
                    if (serviciosDelTipo.isEmpty()) {
                        Text(
                            text = "No hay servicios disponibles de este tipo.",
                            style = MaterialTheme.typography.bodySmall,
                            color = VetTextMuted
                        )
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            serviciosDelTipo.forEach { servicio ->
                                ServicioItem(
                                    servicio = servicio,
                                    seleccionado = state.idServicio == servicio.idServicio,
                                    onClick = { viewModel.onServicioChange(servicio.idServicio) }
                                )
                            }
                        }
                    }
                    FieldError(state.errorServicio)
                }

                if (state.idServicio != null) {
                    Spacer(Modifier.height(22.dp))
                    SectionHeader("Fecha")
                    Spacer(Modifier.height(8.dp))
                    CalendarioFechas(
                        fechaSeleccionada = state.fecha,
                        mesVisible = state.mesVisible,
                        fechaMinima = state.fechaMinima,
                        fechaMaxima = state.fechaMaxima,
                        onMesAnterior = viewModel::onMesAnterior,
                        onMesSiguiente = viewModel::onMesSiguiente,
                        onSeleccionarFecha = viewModel::onFechaChange
                    )

                    Spacer(Modifier.height(22.dp))
                    SectionHeader("Horario disponible")
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = buildString {
                            if (state.diaFestivo) append("Festivo · ")
                            append("Atención de ")
                            append(state.horarioApertura.formatTime())
                            append(" a ")
                            append(state.horarioCierre.formatTime())
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = VetTextMuted
                    )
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
                    FieldError(state.errorHorario)

                    val servicioSeleccionado = state.servicios
                        .firstOrNull { it.idServicio == state.idServicio }
                    val ultimaHora = state.slots.lastOrNull()
                    if (servicioSeleccionado != null && ultimaHora != null) {
                        val finUltima = ultimaHora.plusMinutes(
                            servicioSeleccionado.duracionMinutos.toLong()
                        )
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = "Última cita disponible: " +
                                "${ultimaHora.formatTime()} – ${finUltima.formatTime()}",
                            style = MaterialTheme.typography.bodySmall,
                            color = VetTextMuted
                        )
                    }
                    val slotSeleccionado = state.slotSeleccionado
                    if (servicioSeleccionado != null && slotSeleccionado != null) {
                        val finSeleccionada = slotSeleccionado.plusMinutes(
                            servicioSeleccionado.duracionMinutos.toLong()
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "La cita terminará aproximadamente a las " +
                                finSeleccionada.formatTime(),
                            style = MaterialTheme.typography.bodySmall,
                            color = VetPrimary
                        )
                    }

                    Spacer(Modifier.height(22.dp))
                    Box(
                        modifier = Modifier
                            .bringIntoViewRequester(motivoRequester)
                            .padding(bottom = if (tecladoVisible) 180.dp else 0.dp)
                    ) {
                        Column {
                            VetTextField(
                                value = state.motivo,
                                onValueChange = viewModel::onMotivoChange,
                                label = "Motivo de la cita *",
                                singleLine = false,
                                minLines = 2,
                                interactionSource = motivoInteraction
                            )
                            FieldError(state.errorMotivo)
                        }
                    }

                    Spacer(Modifier.height(22.dp))
                    PrimaryButton(
                        text = "Confirmar cita",
                        onClick = viewModel::crear,
                        loading = state.creando,
                        enabled = state.idMascota != null &&
                            state.idServicio != null &&
                            state.slotSeleccionado != null
                    )
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = "La cita quedará pendiente de confirmación por parte de la clínica.",
                        style = MaterialTheme.typography.bodySmall,
                        color = VetTextMuted
                    )
                } else if (state.tipoServicio != null) {
                    Spacer(Modifier.height(16.dp))
                    Text(
                        text = "Selecciona un servicio para ver la fecha y los horarios.",
                        style = MaterialTheme.typography.bodySmall,
                        color = VetTextMuted
                    )
                }
                Spacer(Modifier.height(20.dp))
            }
        }
    }
}

@Composable
private fun CalendarioFechas(
    fechaSeleccionada: LocalDate,
    mesVisible: YearMonth,
    fechaMinima: LocalDate,
    fechaMaxima: LocalDate,
    onMesAnterior: () -> Unit,
    onMesSiguiente: () -> Unit,
    onSeleccionarFecha: (LocalDate) -> Unit
) {
    val meses = listOf("Lun", "Mar", "Mié", "Jue", "Vie", "Sáb", "Dom")
    val mesMinimo = YearMonth.from(fechaMinima)
    val mesMaximo = YearMonth.from(fechaMaxima)
    val diasDelMes = mesVisible.lengthOfMonth()
    val espaciosIniciales = mesVisible.atDay(1).dayOfWeek.value - 1
    val celdas = buildList<LocalDate?> {
        repeat(espaciosIniciales) { add(null) }
        for (dia in 1..diasDelMes) add(mesVisible.atDay(dia))
        while (size % 7 != 0) add(null)
    }
    val hoy = fechaMinima

    VetCard(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onMesAnterior, enabled = mesVisible > mesMinimo) {
                    Icon(
                        imageVector = Icons.Filled.ChevronLeft,
                        contentDescription = "Mes anterior",
                        tint = if (mesVisible > mesMinimo) VetPrimary else VetTextMuted.copy(alpha = 0.4f)
                    )
                }
                Text(
                    text = mesVisible.formatMonthYear(),
                    modifier = Modifier.weight(1f),
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.titleMedium,
                    color = VetText,
                    fontWeight = FontWeight.SemiBold
                )
                IconButton(onClick = onMesSiguiente, enabled = mesVisible < mesMaximo) {
                    Icon(
                        imageVector = Icons.Filled.ChevronRight,
                        contentDescription = "Mes siguiente",
                        tint = if (mesVisible < mesMaximo) VetPrimary else VetTextMuted.copy(alpha = 0.4f)
                    )
                }
            }

            Row(modifier = Modifier.fillMaxWidth()) {
                meses.forEach { dia ->
                    Text(
                        text = dia,
                        modifier = Modifier.weight(1f),
                        textAlign = TextAlign.Center,
                        style = MaterialTheme.typography.labelSmall,
                        color = VetTextMuted
                    )
                }
            }
            Spacer(Modifier.height(4.dp))

            celdas.chunked(7).forEach { semana ->
                Row(modifier = Modifier.fillMaxWidth()) {
                    semana.forEach { fecha ->
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(40.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            if (fecha != null) {
                                val habilitada = !fecha.isBefore(fechaMinima) && !fecha.isAfter(fechaMaxima)
                                val seleccionada = fecha == fechaSeleccionada
                                Surface(
                                    onClick = { onSeleccionarFecha(fecha) },
                                    enabled = habilitada,
                                    modifier = Modifier.size(36.dp),
                                    shape = CircleShape,
                                    color = if (seleccionada) VetPrimary else Color.Transparent,
                                    border = if (fecha == hoy && !seleccionada) {
                                        BorderStroke(1.dp, VetPrimary)
                                    } else {
                                        null
                                    }
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = fecha.dayOfMonth.toString(),
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = when {
                                                seleccionada -> Color.White
                                                !habilitada -> VetTextMuted.copy(alpha = 0.4f)
                                                else -> VetText
                                            },
                                            fontWeight = if (seleccionada) {
                                                FontWeight.Bold
                                            } else {
                                                FontWeight.Normal
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(8.dp))
            Text(
                text = "Fecha seleccionada: ${fechaSeleccionada.formatFull()}",
                style = MaterialTheme.typography.bodySmall,
                color = VetPrimary,
                fontWeight = FontWeight.Medium
            )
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
