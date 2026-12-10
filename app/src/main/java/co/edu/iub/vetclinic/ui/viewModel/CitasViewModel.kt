package co.edu.iub.vetclinic.ui.viewModel

import co.edu.iub.vetclinic.ui.state.CitasUiState

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import co.edu.iub.vetclinic.domain.model.Cita
import co.edu.iub.vetclinic.domain.model.EstadoCita
import co.edu.iub.vetclinic.domain.model.HorarioClinica
import co.edu.iub.vetclinic.domain.usecase.GetMisCitasUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import javax.inject.Inject

@HiltViewModel
class CitasViewModel @Inject constructor(
    private val getMisCitas: GetMisCitasUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(CitasUiState())
    val uiState: StateFlow<CitasUiState> = _uiState.asStateFlow()

    init {
        cargar()
        vigilarCambioDeDia()
    }

    fun cargar() {
        viewModelScope.launch {
            _uiState.update { it.copy(loading = true, error = null, hoy = HorarioClinica.hoy()) }
            getMisCitas()
                .onSuccess { citas ->
                    _uiState.update { it.copy(loading = false, citas = citas) }
                }
                .onFailure { error ->
                    _uiState.update {
                        it.copy(loading = false, error = error.message ?: "No se pudieron cargar las citas.")
                    }
                }
        }
    }

    fun cambiarFiltro(filtro: EstadoCita?) {
        _uiState.update { it.copy(filtro = if (it.filtro == filtro) null else filtro) }
    }

    /** Mantiene "hoy" al día si la pantalla queda abierta pasada la medianoche. */
    private fun vigilarCambioDeDia() {
        viewModelScope.launch {
            while (true) {
                delay(60_000L)
                val hoy = HorarioClinica.hoy()
                if (hoy != _uiState.value.hoy) {
                    _uiState.update { it.copy(hoy = hoy) }
                }
            }
        }
    }
}
