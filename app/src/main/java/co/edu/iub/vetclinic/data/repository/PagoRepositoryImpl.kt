package co.edu.iub.vetclinic.data.repository

import co.edu.iub.vetclinic.data.local.SessionManager
import co.edu.iub.vetclinic.data.mapper.request.checkoutRequest
import co.edu.iub.vetclinic.data.mapper.request.verificarRequest
import co.edu.iub.vetclinic.data.mapper.response.toDomain
import co.edu.iub.vetclinic.data.remote.PagoApi
import co.edu.iub.vetclinic.data.remote.safeApiCall
import co.edu.iub.vetclinic.domain.model.WompiCheckout
import co.edu.iub.vetclinic.domain.model.WompiVerificacion
import co.edu.iub.vetclinic.domain.repository.PagoRepository
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PagoRepositoryImpl @Inject constructor(
    private val api: PagoApi,
    private val sessionManager: SessionManager
) : PagoRepository {
    override suspend fun crearCheckout(idFactura: Int): Result<WompiCheckout> =
        safeApiCall(sessionManager) {
            api.crearCheckout(checkoutRequest(idFactura)).toDomain()
        }

    override suspend fun verificar(
        referencia: String,
        idTransaccionWompi: String?
    ): Result<WompiVerificacion> = safeApiCall(sessionManager) {
        api.verificarPago(verificarRequest(referencia, idTransaccionWompi)).toDomain()
    }
}
