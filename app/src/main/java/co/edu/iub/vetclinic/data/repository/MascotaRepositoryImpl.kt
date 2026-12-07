package co.edu.iub.vetclinic.data.repository

import co.edu.iub.vetclinic.data.local.SessionManager
import co.edu.iub.vetclinic.data.mapper.request.toDto
import co.edu.iub.vetclinic.data.mapper.response.toDomain
import co.edu.iub.vetclinic.data.remote.MascotaApi
import co.edu.iub.vetclinic.data.remote.safeApiCall
import co.edu.iub.vetclinic.domain.model.Mascota
import co.edu.iub.vetclinic.domain.repository.MascotaData
import co.edu.iub.vetclinic.domain.repository.MascotaRepository
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class MascotaRepositoryImpl @Inject constructor(
    private val api: MascotaApi,
    private val sessionManager: SessionManager
) : MascotaRepository {
    override suspend fun misMascotas(): Result<List<Mascota>> = safeApiCall(sessionManager) {
        api.misMascotas().map { it.toDomain() }
    }

    override suspend fun mascota(id: Int): Result<Mascota> = safeApiCall(sessionManager) {
        api.mascota(id).toDomain()
    }

    override suspend fun crear(data: MascotaData): Result<Mascota> = safeApiCall(sessionManager) {
        api.crearMascota(data.toDto()).toDomain()
    }

    override suspend fun actualizar(id: Int, data: MascotaData): Result<Mascota> =
        safeApiCall(sessionManager) {
            api.actualizarMascota(id, data.toDto()).toDomain()
        }
}
