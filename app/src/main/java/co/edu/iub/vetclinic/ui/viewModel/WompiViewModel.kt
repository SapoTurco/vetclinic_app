package co.edu.iub.vetclinic.ui.viewModel
import co.edu.iub.vetclinic.ui.state.WompiUiState

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import co.edu.iub.vetclinic.domain.model.WompiVerificacion
import co.edu.iub.vetclinic.domain.usecase.VerificarPagoUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject



@HiltViewModel
class WompiViewModel @Inject constructor(
    private val verificarPago: VerificarPagoUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(WompiUiState())
    val uiState: StateFlow<WompiUiState> = _uiState.asStateFlow()

    private var enCurso = false
    private var ultimaReferencia: String? = null
    private var ultimoIdTransaccion: String? = null

    fun verificar(referencia: String, idTransaccionWompi: String?) {
        if (enCurso || _uiState.value.resultado != null) return
        enCurso = true
        ultimaReferencia = referencia
        ultimoIdTransaccion = idTransaccionWompi
        viewModelScope.launch {
            _uiState.update { it.copy(verificando = true, error = null) }
            verificarPago(referencia, idTransaccionWompi)
                .onSuccess { resultado ->
                    _uiState.update { it.copy(verificando = false, resultado = resultado) }
                }
                .onFailure { error ->
                    _uiState.update {
                        it.copy(
                            verificando = false,
                            error = error.message ?: "No se pudo verificar el pago."
                        )
                    }
                }
            enCurso = false
        }
    }

    fun reintentar() {
        val referencia = ultimaReferencia ?: return
        if (enCurso) return
        enCurso = true
        viewModelScope.launch {
            _uiState.update { it.copy(verificando = true, error = null) }
            verificarPago(referencia, ultimoIdTransaccion)
                .onSuccess { resultado ->
                    _uiState.update { it.copy(verificando = false, resultado = resultado) }
                }
                .onFailure { error ->
                    _uiState.update {
                        it.copy(verificando = false, error = error.message ?: "No se pudo verificar el pago.")
                    }
                }
            enCurso = false
        }
    }
}
