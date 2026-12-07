package co.edu.iub.vetclinic.data.repository

import co.edu.iub.vetclinic.data.local.SessionManager
import co.edu.iub.vetclinic.data.mapper.request.toDto
import co.edu.iub.vetclinic.data.mapper.response.toDomain
import co.edu.iub.vetclinic.data.remote.CitaApi
import co.edu.iub.vetclinic.data.remote.safeApiCall
import co.edu.iub.vetclinic.domain.model.Cita
import co.edu.iub.vetclinic.domain.repository.CitaData
import co.edu.iub.vetclinic.domain.repository.CitaRepository
import java.time.LocalDate
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CitaRepositoryImpl @Inject constructor(
    private val api: CitaApi,
    private val sessionManager: SessionManager
) : CitaRepository {
    override suspend fun misCitas(): Result<List<Cita>> = safeApiCall(sessionManager) {
        api.misCitas().map { it.toDomain() }
    }

    override suspend fun cita(id: Int): Result<Cita> = safeApiCall(sessionManager) {
        api.cita(id).toDomain()
    }

    override suspend fun disponibilidad(fecha: LocalDate): Result<List<Cita>> =
        safeApiCall(sessionManager) {
            api.disponibilidad(fecha.toString()).map { it.toDomain() }
        }

    override suspend fun crear(data: CitaData): Result<Cita> = safeApiCall(sessionManager) {
        api.crearCita(data.toDto()).toDomain()
    }

    override suspend fun cancelar(id: Int): Result<Unit> = safeApiCall(sessionManager) {
        api.cancelarCita(id)
    }
}
