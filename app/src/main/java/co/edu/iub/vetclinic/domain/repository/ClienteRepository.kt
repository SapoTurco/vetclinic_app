package co.edu.iub.vetclinic.domain.repository

import co.edu.iub.vetclinic.domain.model.Cliente

interface ClienteRepository {
    suspend fun miPerfil(): Result<Cliente>
    suspend fun actualizarContacto(telefono: String, correo: String): Result<Cliente>
}
