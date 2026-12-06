package co.edu.iub.vetclinic.domain.usecase

import co.edu.iub.vetclinic.domain.model.Calificacion
import co.edu.iub.vetclinic.domain.repository.CalificacionRepository

class GetCalificacionesUseCase(private val repo: CalificacionRepository) {
    suspend operator fun invoke(idCliente: Int): Result<List<Calificacion>> = repo.porCliente(idCliente)
}

class RegistrarCalificacionUseCase(private val repo: CalificacionRepository) {
    suspend operator fun invoke(idCita: Int, puntuacion: Int, comentario: String?): Result<Calificacion> =
        repo.registrar(idCita, puntuacion, comentario)
}
