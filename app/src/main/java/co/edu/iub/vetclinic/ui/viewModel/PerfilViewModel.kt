package co.edu.iub.vetclinic.ui.viewModel
import co.edu.iub.vetclinic.ui.state.PerfilUiState

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import co.edu.iub.vetclinic.domain.model.Cliente
import co.edu.iub.vetclinic.domain.model.Session
import co.edu.iub.vetclinic.domain.usecase.GetMiPerfilUseCase
import co.edu.iub.vetclinic.domain.usecase.LogoutUseCase
import co.edu.iub.vetclinic.domain.usecase.ObserveSessionUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject



@HiltViewModel
class PerfilViewModel @Inject constructor(
    private val getMiPerfil: GetMiPerfilUseCase,
    private val logout: LogoutUseCase,
    observeSession: ObserveSessionUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(PerfilUiState())
    val uiState: StateFlow<PerfilUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            observeSession().collect { session ->
                _uiState.update { it.copy(session = session) }
            }
        }
        cargar()
    }

    fun cargar() {
        viewModelScope.launch {
            _uiState.update { it.copy(loading = true, error = null) }
            getMiPerfil()
                .onSuccess { cliente ->
                    _uiState.update { it.copy(loading = false, cliente = cliente) }
                }
                .onFailure { error ->
                    _uiState.update {
                        it.copy(loading = false, error = error.message ?: "No se pudo cargar el perfil.")
                    }
                }
        }
    }

    fun cerrarSesion() {
        viewModelScope.launch {
            _uiState.update { it.copy(cerrando = true) }
            logout()
        }
    }
}
