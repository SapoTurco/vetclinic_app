package co.edu.iub.vetclinic.ui.viewModel
import co.edu.iub.vetclinic.ui.state.MascotaFormUiState

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import co.edu.iub.vetclinic.domain.model.SexoMascota
import co.edu.iub.vetclinic.domain.repository.MascotaData
import co.edu.iub.vetclinic.domain.usecase.GetMascotaUseCase
import co.edu.iub.vetclinic.domain.usecase.GetMiPerfilUseCase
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

    fun onNombreChange(value: String) = _uiState.update { it.copy(nombre = value, error = null) }
    fun onEspecieChange(value: String) = _uiState.update { it.copy(especie = value, error = null) }
    fun onRazaChange(value: String) = _uiState.update { it.copy(raza = value, error = null) }
    fun onSexoChange(value: SexoMascota) = _uiState.update { it.copy(sexo = value, error = null) }
    fun onFechaNacimientoChange(value: String) {
        val digitos = value.filter { it.isDigit() }.take(8)
        _uiState.update { it.copy(fechaNacimiento = digitos, error = null) }
    }
    fun onPesoChange(value: String) = _uiState.update {
        it.copy(peso = value.filter { c -> c.isDigit() || c == '.' || c == ',' }, error = null)
    }
    fun onObservacionesChange(value: String) = _uiState.update { it.copy(observaciones = value, error = null) }

    fun guardar() {
        val state = _uiState.value
        val idCliente = state.idCliente
        if (idCliente == null) {
            _uiState.update { it.copy(error = "No se pudo identificar al cliente.") }
            return
        }
        if (state.nombre.isBlank()) {
            _uiState.update { it.copy(error = "Ingresa el nombre de la mascota.") }
            return
        }
        if (state.especie.isBlank()) {
            _uiState.update { it.copy(error = "Ingresa la especie de la mascota.") }
            return
        }

        val fecha = if (state.fechaNacimiento.isBlank()) null else parseFecha(state.fechaNacimiento)
        if (state.fechaNacimiento.isNotBlank() && fecha == null) {
            _uiState.update { it.copy(error = "Usa el formato dd/mm/aaaa para la fecha de nacimiento.") }
            return
        }
        if (fecha != null && fecha.isAfter(LocalDate.now())) {
            _uiState.update { it.copy(error = "La fecha de nacimiento no puede ser futura.") }
            return
        }

        val peso = if (state.peso.isBlank()) null else state.peso.replace(',', '.').toBigDecimalOrNull()
        if (state.peso.isNotBlank() && (peso == null || peso <= BigDecimal.ZERO || peso > BigDecimal(500))) {
            _uiState.update { it.copy(error = "El peso debe estar entre 0.01 y 500 kg.") }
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
}
