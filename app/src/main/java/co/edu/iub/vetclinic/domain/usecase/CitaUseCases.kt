package co.edu.iub.vetclinic.domain.usecase

import co.edu.iub.vetclinic.domain.model.Cita
import co.edu.iub.vetclinic.domain.repository.CitaData
import co.edu.iub.vetclinic.domain.repository.CitaRepository
import java.time.LocalDate

class GetMisCitasUseCase(private val repo: CitaRepository) {
    suspend operator fun invoke(): Result<List<Cita>> = repo.misCitas()
}

class GetCitaUseCase(private val repo: CitaRepository) {
    suspend operator fun invoke(id: Int): Result<Cita> = repo.cita(id)
}

class GetDisponibilidadUseCase(private val repo: CitaRepository) {
    suspend operator fun invoke(fecha: LocalDate): Result<List<Cita>> = repo.disponibilidad(fecha)
}

class CrearCitaUseCase(private val repo: CitaRepository) {
    suspend operator fun invoke(data: CitaData): Result<Cita> = repo.crear(data)
}

class CancelarCitaUseCase(private val repo: CitaRepository) {
    suspend operator fun invoke(id: Int): Result<Unit> = repo.cancelar(id)
}
