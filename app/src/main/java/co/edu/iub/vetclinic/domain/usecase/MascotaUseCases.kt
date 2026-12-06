package co.edu.iub.vetclinic.domain.usecase

import co.edu.iub.vetclinic.domain.model.Mascota
import co.edu.iub.vetclinic.domain.repository.MascotaData
import co.edu.iub.vetclinic.domain.repository.MascotaRepository

class GetMisMascotasUseCase(private val repo: MascotaRepository) {
    suspend operator fun invoke(): Result<List<Mascota>> = repo.misMascotas()
}

class GetMascotaUseCase(private val repo: MascotaRepository) {
    suspend operator fun invoke(id: Int): Result<Mascota> = repo.mascota(id)
}

class SaveMascotaUseCase(private val repo: MascotaRepository) {
    suspend fun crear(data: MascotaData): Result<Mascota> = repo.crear(data)
    suspend fun actualizar(id: Int, data: MascotaData): Result<Mascota> = repo.actualizar(id, data)
}
