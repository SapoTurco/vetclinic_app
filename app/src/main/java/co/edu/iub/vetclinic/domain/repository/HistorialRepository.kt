package co.edu.iub.vetclinic.domain.repository

import co.edu.iub.vetclinic.domain.model.Historial

interface HistorialRepository {
    suspend fun porMascota(idMascota: Int): Result<List<Historial>>
}
