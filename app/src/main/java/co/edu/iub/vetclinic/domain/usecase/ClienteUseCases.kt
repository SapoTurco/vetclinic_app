package co.edu.iub.vetclinic.domain.usecase

import co.edu.iub.vetclinic.domain.model.Cliente
import co.edu.iub.vetclinic.domain.repository.ClienteRepository

class GetMiPerfilUseCase(private val repo: ClienteRepository) {
    suspend operator fun invoke(): Result<Cliente> = repo.miPerfil()
}
