package co.edu.iub.vetclinic.ui.viewModel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import co.edu.iub.vetclinic.domain.model.Calificacion
import co.edu.iub.vetclinic.domain.usecase.GetCalificacionesUseCase
import co.edu.iub.vetclinic.domain.usecase.GetMiPerfilUseCase
import co.edu.iub.vetclinic.ui.state.CalificacionesUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CalificacionesViewModel @Inject constructor(
    private val getMiPerfil: GetMiPerfilUseCase,
    private val getCalificaciones: GetCalificacionesUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(CalificacionesUiState())
    val uiState: StateFlow<CalificacionesUiState> = _uiState.asStateFlow()

    init {
        cargar()
    }

    fun cargar() {
        viewModelScope.launch {
            _uiState.update { it.copy(loading = true, error = null) }
            val perfil = getMiPerfil()
            val idCliente = perfil.getOrNull()?.idCliente
            if (idCliente == null) {
                _uiState.update {
                    it.copy(
                        loading = false,
                        error = perfil.exceptionOrNull()?.message
                            ?: "No se pudo identificar al cliente."
                    )
                }
                return@launch
            }

            getCalificaciones(idCliente)
                .onSuccess { calificaciones ->
                    _uiState.update {
                        it.copy(
                            loading = false,
                            calificaciones = calificaciones.sortedWith(
                                compareByDescending<Calificacion> { calificacion -> calificacion.fecha }
                            )
                        )
                    }
                }
                .onFailure { error ->
                    _uiState.update {
                        it.copy(
                            loading = false,
                            error = error.message ?: "No se pudieron cargar las calificaciones."
                        )
                    }
                }
        }
    }
}
