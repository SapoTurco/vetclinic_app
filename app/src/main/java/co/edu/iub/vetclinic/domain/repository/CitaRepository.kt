package co.edu.iub.vetclinic.domain.repository

import co.edu.iub.vetclinic.domain.model.Cita
import java.time.LocalDate
import java.time.LocalTime

data class CitaData(
    val idMascota: Int,
    val idServicio: Int,
    val fecha: LocalDate,
    val hora: LocalTime,
    val motivo: String?,
    val observaciones: String?
)

interface CitaRepository {
    suspend fun misCitas(): Result<List<Cita>>
    suspend fun cita(id: Int): Result<Cita>
    suspend fun disponibilidad(fecha: LocalDate): Result<List<Cita>>
    suspend fun crear(data: CitaData): Result<Cita>
    suspend fun cancelar(id: Int): Result<Unit>
}
