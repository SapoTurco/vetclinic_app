package co.edu.iub.vetclinic.data.repository

import co.edu.iub.vetclinic.data.local.SessionManager
import co.edu.iub.vetclinic.data.mapper.response.toDomain
import co.edu.iub.vetclinic.data.remote.ClienteApi
import co.edu.iub.vetclinic.data.remote.request.ClienteContactoRequestDto
import co.edu.iub.vetclinic.data.remote.safeApiCall
import co.edu.iub.vetclinic.domain.model.Cliente
import co.edu.iub.vetclinic.domain.repository.ClienteRepository
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ClienteRepositoryImpl @Inject constructor(
    private val api: ClienteApi,
    private val sessionManager: SessionManager
) : ClienteRepository {
    override suspend fun miPerfil(): Result<Cliente> = safeApiCall(sessionManager) {
        api.miPerfil().toDomain()
    }

    override suspend fun actualizarContacto(
        telefono: String,
        correo: String
    ): Result<Cliente> = safeApiCall(sessionManager) {
        api.actualizarContacto(ClienteContactoRequestDto(telefono, correo)).toDomain()
    }
}
