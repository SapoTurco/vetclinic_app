package co.edu.iub.vetclinic.ui.viewModel

import co.edu.iub.vetclinic.ui.state.MascotaFormUiState

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import co.edu.iub.vetclinic.domain.model.HorarioClinica
import co.edu.iub.vetclinic.domain.model.SexoMascota
import co.edu.iub.vetclinic.domain.repository.MascotaData
import co.edu.iub.vetclinic.domain.usecase.GetMascotaUseCase
import co.edu.iub.vetclinic.domain.usecase.GetMiPerfilUseCase
import co.edu.iub.vetclinic.domain.usecase.GetMisMascotasUseCase
import co.edu.iub.vetclinic.domain.usecase.SaveMascotaUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.math.BigDecimal
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import javax.inject.Inject

@HiltViewModel
class MascotaFormViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val getMiPerfil: GetMiPerfilUseCase,
    private val getMascota: GetMascotaUseCase,
    private val getMisMascotas: GetMisMascotasUseCase,
    private val saveMascota: SaveMascotaUseCase
) : ViewModel() {

    private val idMascota: Int = savedStateHandle.get<Int>("mascotaId") ?: 0

    private val _uiState = MutableStateFlow(
        MascotaFormUiState(esEdicion = idMascota > 0, idMascota = idMascota)
    )
    val uiState: StateFlow<MascotaFormUiState> = _uiState.asStateFlow()

    init {
        cargar()
    }

    private fun cargar() {
        viewModelScope.launch {
            _uiState.update { it.copy(loading = true, error = null) }
            val perfilResult = getMiPerfil()
            val idCliente = perfilResult.getOrNull()?.idCliente
            if (idCliente == null) {
                _uiState.update {
                    it.copy(
                        loading = false,
                        error = perfilResult.exceptionOrNull()?.message
                            ?: "No se pudo cargar el perfil del cliente."
                    )
                }
                return@launch
            }

            if (idMascota > 0) {
                getMascota(idMascota)
                    .onSuccess { mascota ->
                        _uiState.update {
                            it.copy(
                                loading = false,
                                idCliente = idCliente,
                                nombre = mascota.nombre,
                                especie = mascota.especie,
                                raza = mascota.raza.orEmpty(),
                                sexo = mascota.sexo,
                                fechaNacimiento = mascota.fechaNacimiento?.formatNacimiento().orEmpty(),
                                peso = mascota.peso?.toPlainString().orEmpty(),
                                observaciones = mascota.observaciones.orEmpty()
                            )
                        }
                    }
                    .onFailure { error ->
                        _uiState.update {
                            it.copy(
                                loading = false,
                                error = error.message ?: "No se pudo cargar la mascota."
                            )
                        }
                    }
            } else {
                _uiState.update { it.copy(loading = false, idCliente = idCliente) }
            }
        }
    }

    fun onNombreChange(value: String) = _uiState.update {
        it.copy(nombre = value, nombreError = null, error = null)
    }

    fun onEspecieChange(value: String) = _uiState.update {
        it.copy(especie = value, especieError = null, error = null)
    }

    fun onRazaChange(value: String) = _uiState.update { it.copy(raza = value, error = null) }

    fun onSexoChange(value: SexoMascota) = _uiState.update { it.copy(sexo = value, error = null) }

    fun onFechaNacimientoChange(value: String) {
        val digitos = value.filter { it.isDigit() }.take(8)
        _uiState.update {
            it.copy(fechaNacimiento = digitos, fechaNacimientoError = null, error = null)
        }
    }

    fun onPesoChange(value: String) = _uiState.update {
        it.copy(
            peso = value.filter { c -> c.isDigit() || c == '.' || c == ',' },
            pesoError = null,
            error = null
        )
    }

    fun onObservacionesChange(value: String) = _uiState.update {
        it.copy(observaciones = value, error = null)
    }

    fun guardar() {
        val state = _uiState.value
        val idCliente = state.idCliente
        if (idCliente == null) {
            _uiState.update { it.copy(error = "No se pudo identificar al cliente.") }
            return
        }

        val nombreError = if (state.nombre.isBlank()) {
            "Ingresa el nombre de la mascota."
        } else {
            null
        }
        val especieError = if (state.especie.isBlank()) {
            "Ingresa la especie de la mascota."
        } else {
            null
        }

        val fecha = if (state.fechaNacimiento.isBlank()) null else parseFecha(state.fechaNacimiento)
        val fechaError = when {
            state.fechaNacimiento.isBlank() -> null
            fecha == null -> "Usa el formato dd/mm/aaaa para la fecha de nacimiento."
            fecha.isAfter(HorarioClinica.hoy()) -> "La fecha de nacimiento no puede ser futura."
            else -> null
        }

        val peso = if (state.peso.isBlank()) null else state.peso.replace(',', '.').toBigDecimalOrNull()
        val pesoError = when {
            state.peso.isBlank() -> null
            peso == null || peso < BigDecimal("0.01") || peso > BigDecimal("500") ->
                "El peso debe estar entre 0.01 y 500 kg."
            else -> null
        }

        if (listOf(nombreError, especieError, fechaError, pesoError).any { it != null }) {
            _uiState.update {
                it.copy(
                    nombreError = nombreError,
                    especieError = especieError,
                    fechaNacimientoError = fechaError,
                    pesoError = pesoError,
                    error = null
                )
            }
            return
        }

        val data = MascotaData(
            idCliente = idCliente,
            nombre = state.nombre.trim(),
            especie = state.especie.trim(),
            raza = state.raza.trim().takeIf { it.isNotBlank() },
            sexo = state.sexo,
            fechaNacimiento = fecha,
            peso = peso,
            observaciones = state.observaciones.trim().takeIf { it.isNotBlank() }
        )

        viewModelScope.launch {
            if (!state.esEdicion) {
                val total = getMisMascotas().getOrNull().orEmpty().count { it.estado }
                if (total >= LIMITE_MASCOTAS) {
                    _uiState.update {
                        it.copy(
                            error = "Límite de $LIMITE_MASCOTAS mascotas alcanzado. " +
                                "Solicita al recepcionista agregar otra."
                        )
                    }
                    return@launch
                }
            }
            _uiState.update { it.copy(saving = true, error = null) }
            val resultado = if (state.esEdicion) {
                saveMascota.actualizar(state.idMascota, data)
            } else {
                saveMascota.crear(data)
            }
            resultado
                .onSuccess {
                    _uiState.update { it.copy(saving = false, guardado = true) }
                }
                .onFailure { error ->
                    _uiState.update {
                        it.copy(saving = false, error = error.message ?: "No se pudo guardar la mascota.")
                    }
                }
        }
    }

    private fun parseFecha(value: String): LocalDate? {
        val limpia = value.trim()
        return runCatching { LocalDate.parse(limpia) }
            .recoverCatching { LocalDate.parse(limpia, DateTimeFormatter.ofPattern("dd/MM/yyyy")) }
            .recoverCatching { LocalDate.parse(limpia, DateTimeFormatter.ofPattern("ddMMyyyy")) }
            .getOrNull()
    }

    private fun LocalDate.formatNacimiento(): String =
        format(DateTimeFormatter.ofPattern("ddMMyyyy"))

    private companion object {
        const val LIMITE_MASCOTAS = 5
    }
}
