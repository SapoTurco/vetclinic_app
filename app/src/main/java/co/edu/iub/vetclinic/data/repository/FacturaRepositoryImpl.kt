package co.edu.iub.vetclinic.data.repository

import co.edu.iub.vetclinic.data.local.SessionManager
import co.edu.iub.vetclinic.data.mapper.response.toDomain
import co.edu.iub.vetclinic.data.remote.FacturaApi
import co.edu.iub.vetclinic.data.remote.safeApiCall
import co.edu.iub.vetclinic.domain.model.Factura
import co.edu.iub.vetclinic.domain.repository.FacturaRepository
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FacturaRepositoryImpl @Inject constructor(
    private val api: FacturaApi,
    private val sessionManager: SessionManager
) : FacturaRepository {
    override suspend fun misFacturas(): Result<List<Factura>> = safeApiCall(sessionManager) {
        api.misFacturas().map { it.toDomain() }
    }

    override suspend fun factura(id: Int): Result<Factura> = safeApiCall(sessionManager) {
        api.factura(id).toDomain()
    }
}
