package co.edu.iub.vetclinic.ui.screens.mascotas

import co.edu.iub.vetclinic.ui.viewModel.MascotaFormViewModel

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material.icons.filled.Scale
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import co.edu.iub.vetclinic.domain.model.SexoMascota
import co.edu.iub.vetclinic.ui.components.ErrorBanner
import co.edu.iub.vetclinic.ui.components.LoadingScreen
import co.edu.iub.vetclinic.ui.components.PrimaryButton
import co.edu.iub.vetclinic.ui.components.SectionHeader
import co.edu.iub.vetclinic.ui.components.VetTextField
import co.edu.iub.vetclinic.ui.components.VetTopBar
import co.edu.iub.vetclinic.ui.theme.VetBackground
import co.edu.iub.vetclinic.ui.theme.VetPrimary
import co.edu.iub.vetclinic.ui.theme.VetPrimarySoft
import co.edu.iub.vetclinic.ui.theme.VetSurface
import co.edu.iub.vetclinic.ui.theme.VetTextMuted
import co.edu.iub.vetclinic.util.DateVisualTransformation

@Composable
fun MascotaFormScreen(
    onBack: () -> Unit,
    onGuardado: () -> Unit,
    viewModel: MascotaFormViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(state.guardado) {
        if (state.guardado) onGuardado()
    }

    Scaffold(
        topBar = {
            VetTopBar(
                title = if (state.esEdicion) "Editar mascota" else "Nueva mascota",
                onBack = onBack
            )
        },
        containerColor = VetBackground
    ) { innerPadding ->
        if (state.loading) {
            LoadingScreen(modifier = Modifier.padding(innerPadding))
        } else {
            Column(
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

                SectionHeader("Datos de la mascota")
                Spacer(Modifier.height(10.dp))
                VetTextField(
                    value = state.nombre,
                    onValueChange = viewModel::onNombreChange,
                    label = "Nombre",
                    leadingIcon = Icons.Filled.Pets,
                    isError = state.nombreError != null,
                    supportingText = state.nombreError
                )
                Spacer(Modifier.height(12.dp))
                VetTextField(
                    value = state.especie,
                    onValueChange = viewModel::onEspecieChange,
                    label = "Especie (perro, gato, etc.)",
                    isError = state.especieError != null,
                    supportingText = state.especieError
                )
                Spacer(Modifier.height(12.dp))
                VetTextField(
                    value = state.raza,
                    onValueChange = viewModel::onRazaChange,
                    label = "Raza (opcional)"
                )

                Spacer(Modifier.height(18.dp))
                SectionHeader("Sexo")
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    SexoMascota.entries.forEach { sexo ->
                        FilterChip(
                            selected = state.sexo == sexo,
                            onClick = { viewModel.onSexoChange(sexo) },
                            label = { Text(if (sexo == SexoMascota.MACHO) "Macho" else "Hembra") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = VetPrimarySoft,
                                selectedLabelColor = VetPrimary,
                                containerColor = VetSurface,
                                labelColor = VetTextMuted
                            )
                        )
                    }
                }

                Spacer(Modifier.height(18.dp))
                VetTextField(
                    value = state.fechaNacimiento,
                    onValueChange = viewModel::onFechaNacimientoChange,
                    label = "Fecha de nacimiento (dd/mm/aaaa)",
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    visualTransformation = DateVisualTransformation(),
                    isError = state.fechaNacimientoError != null,
                    supportingText = state.fechaNacimientoError
                )
                Spacer(Modifier.height(12.dp))
                VetTextField(
                    value = state.peso,
                    onValueChange = viewModel::onPesoChange,
                    label = "Peso en kg (opcional)",
                    leadingIcon = Icons.Filled.Scale,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    isError = state.pesoError != null,
                    supportingText = state.pesoError
                )
                Spacer(Modifier.height(12.dp))
                VetTextField(
                    value = state.observaciones,
                    onValueChange = viewModel::onObservacionesChange,
                    label = "Observaciones (opcional)",
                    singleLine = false,
                    minLines = 3
                )

                Spacer(Modifier.height(22.dp))
                PrimaryButton(
                    text = if (state.esEdicion) "Guardar cambios" else "Registrar mascota",
                    onClick = viewModel::guardar,
                    loading = state.saving
                )
                Spacer(Modifier.height(20.dp))
            }
        }
    }
}
