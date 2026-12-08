package co.edu.iub.vetclinic.ui.viewModel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import co.edu.iub.vetclinic.domain.model.Historial
import co.edu.iub.vetclinic.domain.usecase.GetHistorialUseCase
import co.edu.iub.vetclinic.domain.usecase.GetMascotaUseCase
import co.edu.iub.vetclinic.ui.state.HistorialUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HistorialViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val getMascota: GetMascotaUseCase,
    private val getHistorial: GetHistorialUseCase
) : ViewModel() {

    private val idMascota: Int = savedStateHandle.get<Int>("mascotaId") ?: 0

    private val _uiState = MutableStateFlow(HistorialUiState())
    val uiState: StateFlow<HistorialUiState> = _uiState.asStateFlow()

    init {
        cargar()
    }

    fun cargar() {
        viewModelScope.launch {
            _uiState.update { it.copy(loading = true, error = null) }
            val mascota = getMascota(idMascota).getOrNull()
            getHistorial(idMascota)
                .onSuccess { registros ->
                    _uiState.update {
                        it.copy(
                            loading = false,
                            mascota = mascota,
                            registros = registros.sortedWith(
                                compareByDescending<Historial> { registro -> registro.fechaRegistro }
                            )
                        )
                    }
                }
                .onFailure { error ->
                    _uiState.update {
                        it.copy(
                            loading = false,
                            mascota = mascota,
                            error = error.message ?: "No se pudo cargar el historial."
                        )
                    }
                }
        }
    }
}
