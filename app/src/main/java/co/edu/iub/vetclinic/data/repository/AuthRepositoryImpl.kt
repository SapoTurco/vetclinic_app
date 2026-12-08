package co.edu.iub.vetclinic.data.repository

import co.edu.iub.vetclinic.data.local.SessionManager
import co.edu.iub.vetclinic.data.mapper.request.loginRequest
import co.edu.iub.vetclinic.data.mapper.request.toDto
import co.edu.iub.vetclinic.data.mapper.response.toSession
import co.edu.iub.vetclinic.data.remote.ApiException
import co.edu.iub.vetclinic.data.remote.AuthApi
import co.edu.iub.vetclinic.data.remote.request.CambiarPasswordRequestDto
import co.edu.iub.vetclinic.data.remote.request.RestablecerPasswordRequestDto
import co.edu.iub.vetclinic.data.remote.request.SolicitarRecuperacionRequestDto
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

    override suspend fun cambiarPassword(
        passwordActual: String,
        nuevaPassword: String
    ): Result<Unit> = safeApiCall(sessionManager) {
        api.cambiarPassword(CambiarPasswordRequestDto(passwordActual, nuevaPassword))
    }

    override suspend fun solicitarRecuperacion(correo: String): Result<String> =
        safeApiCall(sessionManager) {
            api.solicitarRecuperacion(SolicitarRecuperacionRequestDto(correo)).mensaje
                ?: "Si el correo está registrado, recibirás un enlace para restablecer tu contraseña."
        }

    override suspend fun restablecerPassword(token: String, password: String): Result<Unit> =
        safeApiCall(sessionManager) {
            api.restablecerPassword(token, RestablecerPasswordRequestDto(password))
        }
}
