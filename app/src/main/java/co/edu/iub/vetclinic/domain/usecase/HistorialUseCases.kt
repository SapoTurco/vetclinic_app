package co.edu.iub.vetclinic.domain.usecase

import co.edu.iub.vetclinic.domain.model.Historial
import co.edu.iub.vetclinic.domain.repository.HistorialRepository

class GetHistorialUseCase(private val repo: HistorialRepository) {
    suspend operator fun invoke(idMascota: Int): Result<List<Historial>> = repo.porMascota(idMascota)
}
