package co.edu.iub.vetclinic.domain.repository

import co.edu.iub.vetclinic.domain.model.Mascota
import co.edu.iub.vetclinic.domain.model.SexoMascota
import java.math.BigDecimal
import java.time.LocalDate

data class MascotaData(
    val idCliente: Int,
    val nombre: String,
    val especie: String,
    val raza: String?,
    val sexo: SexoMascota,
    val fechaNacimiento: LocalDate?,
    val peso: BigDecimal?,
    val observaciones: String?
)

interface MascotaRepository {
    suspend fun misMascotas(): Result<List<Mascota>>
    suspend fun mascota(id: Int): Result<Mascota>
    suspend fun crear(data: MascotaData): Result<Mascota>
    suspend fun actualizar(id: Int, data: MascotaData): Result<Mascota>
}
