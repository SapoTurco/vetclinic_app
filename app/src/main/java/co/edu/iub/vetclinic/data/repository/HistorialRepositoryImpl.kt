package co.edu.iub.vetclinic.data.repository

import co.edu.iub.vetclinic.data.local.SessionManager
import co.edu.iub.vetclinic.data.mapper.response.toDomain
import co.edu.iub.vetclinic.data.remote.HistorialApi
import co.edu.iub.vetclinic.data.remote.safeApiCall
import co.edu.iub.vetclinic.domain.model.Historial
import co.edu.iub.vetclinic.domain.repository.HistorialRepository
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class HistorialRepositoryImpl @Inject constructor(
    private val api: HistorialApi,
    private val sessionManager: SessionManager
) : HistorialRepository {
    override suspend fun porMascota(idMascota: Int): Result<List<Historial>> =
        safeApiCall(sessionManager) {
            api.historial(idMascota).map { it.toDomain() }
        }
}
