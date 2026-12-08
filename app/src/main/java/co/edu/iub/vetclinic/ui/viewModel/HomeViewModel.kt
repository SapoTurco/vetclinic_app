package co.edu.iub.vetclinic.ui.viewModel

import co.edu.iub.vetclinic.ui.state.HomeUiState

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import co.edu.iub.vetclinic.domain.model.Cita
import co.edu.iub.vetclinic.domain.model.Cliente
import co.edu.iub.vetclinic.domain.model.EstadoCita
import co.edu.iub.vetclinic.domain.model.EstadoFactura
import co.edu.iub.vetclinic.domain.model.Factura
import co.edu.iub.vetclinic.domain.model.HorarioClinica
import co.edu.iub.vetclinic.domain.model.Mascota
import co.edu.iub.vetclinic.domain.usecase.GetMiPerfilUseCase
import co.edu.iub.vetclinic.domain.usecase.GetMisCitasUseCase
import co.edu.iub.vetclinic.domain.usecase.GetMisFacturasUseCase
import co.edu.iub.vetclinic.domain.usecase.GetMisMascotasUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.math.BigDecimal
import java.time.LocalDate
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val getMiPerfil: GetMiPerfilUseCase,
    private val getMisCitas: GetMisCitasUseCase,
    private val getMisMascotas: GetMisMascotasUseCase,
    private val getMisFacturas: GetMisFacturasUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    init {
        cargar()
    }

    fun cargar() {
        viewModelScope.launch {
            _uiState.update { it.copy(loading = true, error = null) }
            coroutineScope {
                val perfilDeferred = async { getMiPerfil() }
                val citasDeferred = async { getMisCitas() }
                val mascotasDeferred = async { getMisMascotas() }
                val facturasDeferred = async { getMisFacturas() }

                val perfilResult = perfilDeferred.await()
                val citas = citasDeferred.await().getOrDefault(emptyList())
                val mascotas: List<Mascota> = mascotasDeferred.await().getOrDefault(emptyList())
                val facturas: List<Factura> = facturasDeferred.await().getOrDefault(emptyList())

                val hoy = HorarioClinica.hoy()
                val proxima = citas
                    .filter {
                        (it.estado == EstadoCita.PENDIENTE || it.estado == EstadoCita.CONFIRMADA) &&
                            (it.fecha ?: LocalDate.MIN) >= hoy
                    }
                    .minWithOrNull(
                        compareBy<Cita> { it.fecha ?: LocalDate.MAX }
                            .thenBy { it.hora ?: java.time.LocalTime.MAX }
                    )

                val activas = citas.count {
                    it.estado == EstadoCita.PENDIENTE || it.estado == EstadoCita.CONFIRMADA
                }
                val pendientes = facturas.filter { it.estado == EstadoFactura.PENDIENTE }
                val saldo = pendientes.fold(BigDecimal.ZERO) { acc, factura -> acc + factura.total }

                _uiState.update {
                    it.copy(
                        loading = false,
                        error = perfilResult.exceptionOrNull()?.message,
                        cliente = perfilResult.getOrNull(),
                        proximaCita = proxima,
                        totalMascotas = mascotas.size,
                        citasActivas = activas,
                        facturasPendientes = pendientes.size,
                        saldoPendiente = saldo
                    )
                }
            }
        }
    }
}
