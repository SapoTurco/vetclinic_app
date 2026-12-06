package co.edu.iub.vetclinic.domain.repository

import co.edu.iub.vetclinic.domain.model.Calificacion

interface CalificacionRepository {
    suspend fun porCliente(idCliente: Int): Result<List<Calificacion>>
    suspend fun registrar(idCita: Int, puntuacion: Int, comentario: String?): Result<Calificacion>
}
