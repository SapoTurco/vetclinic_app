package co.edu.iub.vetclinic.data.repository

import co.edu.iub.vetclinic.data.local.SessionManager
import co.edu.iub.vetclinic.data.mapper.request.loginRequest
import co.edu.iub.vetclinic.data.mapper.request.toDto
import co.edu.iub.vetclinic.data.mapper.response.toSession
import co.edu.iub.vetclinic.data.remote.ApiException
import co.edu.iub.vetclinic.data.remote.AuthApi
import co.edu.iub.vetclinic.data.remote.safeApiCall
import co.edu.iub.vetclinic.domain.model.RegisterData
import co.edu.iub.vetclinic.domain.model.Session
import co.edu.iub.vetclinic.domain.repository.AuthRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AuthRepositoryImpl @Inject constructor(
    private val api: AuthApi,
    private val sessionManager: SessionManager
) : AuthRepository {

    override val session: Flow<Session?> = sessionManager.session

    override suspend fun login(correo: String, password: String): Result<Session> =
        safeApiCall(sessionManager) {
            val response = api.login(loginRequest(correo, password))
            val session = response.toSession()
            if (!session.esCliente) {
                throw ApiException("Esta aplicación es exclusiva para clientes. Usa la plataforma web.")
            }
            sessionManager.save(session)
            session
        }

    override suspend fun register(data: RegisterData): Result<Session> =
        safeApiCall(sessionManager) {
            val response = api.register(data.toDto())
            val session = response.toSession()
            if (!session.esCliente) {
                throw ApiException("No se pudo crear la cuenta de cliente.")
            }
            sessionManager.save(session)
            session
        }

    override suspend fun logout() {
        runCatching { api.logout() }
        sessionManager.clear()
    }
}
