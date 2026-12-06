package co.edu.iub.vetclinic.ui.viewModel
import co.edu.iub.vetclinic.ui.state.MascotasUiState

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import co.edu.iub.vetclinic.domain.model.Mascota
import co.edu.iub.vetclinic.domain.usecase.GetMisMascotasUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject



@HiltViewModel
class MascotasViewModel @Inject constructor(
    private val getMisMascotas: GetMisMascotasUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(MascotasUiState())
    val uiState: StateFlow<MascotasUiState> = _uiState.asStateFlow()

    init {
        cargar()
    }

    fun cargar() {
        viewModelScope.launch {
            _uiState.update { it.copy(loading = true, error = null) }
            getMisMascotas()
                .onSuccess { mascotas ->
                    _uiState.update { it.copy(loading = false, mascotas = mascotas) }
                }
                .onFailure { error ->
                    _uiState.update {
                        it.copy(loading = false, error = error.message ?: "No se pudieron cargar las mascotas.")
                    }
                }
        }
    }
}
