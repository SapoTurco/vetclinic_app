package co.edu.iub.vetclinic.ui.viewModel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import co.edu.iub.vetclinic.domain.usecase.GetHistorialUseCase
import co.edu.iub.vetclinic.ui.state.HistorialDetalleUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HistorialDetalleViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val getHistorial: GetHistorialUseCase
) : ViewModel() {

    private val idMascota: Int = savedStateHandle.get<Int>("mascotaId") ?: 0
    private val idHistorial: Int = savedStateHandle.get<Int>("idHistorial") ?: 0

    private val _uiState = MutableStateFlow(HistorialDetalleUiState())
    val uiState: StateFlow<HistorialDetalleUiState> = _uiState.asStateFlow()

    init {
        cargar()
    }

    fun cargar() {
        viewModelScope.launch {
            _uiState.update { it.copy(loading = true, error = null) }
            getHistorial(idMascota)
                .onSuccess { registros ->
                    val historial = registros.firstOrNull { it.idHistorial == idHistorial }
                    _uiState.update {
                        it.copy(
                            loading = false,
                            historial = historial,
                            error = if (historial == null) "No se encontró la atención." else null
                        )
                    }
                }
                .onFailure { error ->
                    _uiState.update {
                        it.copy(
                            loading = false,
                            error = error.message ?: "No se pudo cargar la atención."
                        )
                    }
                }
        }
    }
}
