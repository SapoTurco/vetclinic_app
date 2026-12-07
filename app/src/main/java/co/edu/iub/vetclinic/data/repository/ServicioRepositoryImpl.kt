package co.edu.iub.vetclinic.data.repository

import co.edu.iub.vetclinic.data.local.SessionManager
import co.edu.iub.vetclinic.data.mapper.response.toDomain
import co.edu.iub.vetclinic.data.remote.ServicioApi
import co.edu.iub.vetclinic.data.remote.safeApiCall
import co.edu.iub.vetclinic.domain.model.Servicio
import co.edu.iub.vetclinic.domain.repository.ServicioRepository
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ServicioRepositoryImpl @Inject constructor(
    private val api: ServicioApi,
    private val sessionManager: SessionManager
) : ServicioRepository {
    override suspend fun listar(): Result<List<Servicio>> = safeApiCall(sessionManager) {
        api.servicios().filter { it.estado }.map { it.toDomain() }
    }
}
