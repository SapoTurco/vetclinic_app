package co.edu.iub.vetclinic.ui.viewModel
import co.edu.iub.vetclinic.ui.state.FacturaDetalleUiState

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import co.edu.iub.vetclinic.domain.model.Factura
import co.edu.iub.vetclinic.domain.model.WompiCheckout
import co.edu.iub.vetclinic.domain.usecase.CrearCheckoutUseCase
import co.edu.iub.vetclinic.domain.usecase.GetFacturaUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject



@HiltViewModel
class FacturaDetalleViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val getFactura: GetFacturaUseCase,
    private val crearCheckout: CrearCheckoutUseCase
) : ViewModel() {

    private val idFactura: Int = savedStateHandle.get<Int>("id") ?: 0

    private val _uiState = MutableStateFlow(FacturaDetalleUiState())
    val uiState: StateFlow<FacturaDetalleUiState> = _uiState.asStateFlow()

    init {
        cargar()
    }

    fun cargar() {
        viewModelScope.launch {
            _uiState.update { it.copy(loading = true, error = null) }
            getFactura(idFactura)
                .onSuccess { factura ->
                    _uiState.update { it.copy(loading = false, factura = factura) }
                }
                .onFailure { error ->
                    _uiState.update {
                        it.copy(loading = false, error = error.message ?: "No se pudo cargar la factura.")
                    }
                }
        }
    }

    fun pagar() {
        val factura = _uiState.value.factura ?: return
        if (!factura.puedePagar) return
        viewModelScope.launch {
            _uiState.update { it.copy(preparandoPago = true, errorPago = null) }
            crearCheckout(factura.idFactura)
                .onSuccess { checkout ->
                    _uiState.update { it.copy(preparandoPago = false, checkout = checkout) }
                }
                .onFailure { error ->
                    _uiState.update {
                        it.copy(
                            preparandoPago = false,
                            errorPago = error.message ?: "No se pudo iniciar el pago con Wompi."
                        )
                    }
                }
        }
    }

    fun consumirCheckout() {
        _uiState.update { it.copy(checkout = null) }
    }

    fun consumirErrorPago() {
        _uiState.update { it.copy(errorPago = null) }
    }
}
