package co.edu.iub.vetclinic.ui.viewModel
import co.edu.iub.vetclinic.ui.state.PagosUiState

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import co.edu.iub.vetclinic.domain.model.EstadoFactura
import co.edu.iub.vetclinic.domain.model.Factura
import co.edu.iub.vetclinic.domain.usecase.GetMisFacturasUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.math.BigDecimal
import java.time.LocalDate
import javax.inject.Inject



@HiltViewModel
class PagosViewModel @Inject constructor(
    private val getMisFacturas: GetMisFacturasUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(PagosUiState())
    val uiState: StateFlow<PagosUiState> = _uiState.asStateFlow()

    init {
        cargar()
    }

    fun cargar() {
        viewModelScope.launch {
            _uiState.update { it.copy(loading = true, error = null) }
            getMisFacturas()
                .onSuccess { facturas ->
                    _uiState.update { it.copy(loading = false, facturas = facturas) }
                }
                .onFailure { error ->
                    _uiState.update {
                        it.copy(loading = false, error = error.message ?: "No se pudieron cargar las facturas.")
                    }
                }
        }
    }
}
