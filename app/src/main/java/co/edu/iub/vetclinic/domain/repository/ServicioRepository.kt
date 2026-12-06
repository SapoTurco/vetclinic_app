package co.edu.iub.vetclinic.domain.repository

import co.edu.iub.vetclinic.domain.model.Servicio

interface ServicioRepository {
    suspend fun listar(): Result<List<Servicio>>
}
