package co.edu.iub.vetclinic.data.repository

import co.edu.iub.vetclinic.data.local.SessionManager
import co.edu.iub.vetclinic.data.mapper.request.calificacionRequest
import co.edu.iub.vetclinic.data.mapper.response.toDomain
import co.edu.iub.vetclinic.data.remote.CalificacionApi
import co.edu.iub.vetclinic.data.remote.safeApiCall
import co.edu.iub.vetclinic.domain.model.Calificacion
import co.edu.iub.vetclinic.domain.repository.CalificacionRepository
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CalificacionRepositoryImpl @Inject constructor(
    private val api: CalificacionApi,
    private val sessionManager: SessionManager
) : CalificacionRepository {
    override suspend fun porCliente(idCliente: Int): Result<List<Calificacion>> =
        safeApiCall(sessionManager) {
            api.calificacionesCliente(idCliente).map { it.toDomain() }
        }

    override suspend fun registrar(
        idCita: Int,
        puntuacion: Int,
        comentario: String?
    ): Result<Calificacion> = safeApiCall(sessionManager) {
        api.registrarCalificacion(
            calificacionRequest(
                idCita = idCita,
                puntuacion = puntuacion,
                comentario = comentario
            )
        ).toDomain()
    }
}
