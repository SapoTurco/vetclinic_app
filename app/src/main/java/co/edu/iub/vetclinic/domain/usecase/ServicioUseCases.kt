package co.edu.iub.vetclinic.domain.usecase

import co.edu.iub.vetclinic.domain.model.Servicio
import co.edu.iub.vetclinic.domain.repository.ServicioRepository

class GetServiciosUseCase(private val repo: ServicioRepository) {
    suspend operator fun invoke(): Result<List<Servicio>> = repo.listar()
}
