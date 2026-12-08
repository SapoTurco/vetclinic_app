package co.edu.iub.vetclinic.domain.repository

import co.edu.iub.vetclinic.domain.model.RegisterData
import co.edu.iub.vetclinic.domain.model.Session
import kotlinx.coroutines.flow.Flow

interface AuthRepository {
    val session: Flow<Session?>
    suspend fun login(correo: String, password: String): Result<Session>
    suspend fun register(data: RegisterData): Result<Session>
    suspend fun logout()
    suspend fun cambiarPassword(passwordActual: String, nuevaPassword: String): Result<Unit>
    suspend fun solicitarRecuperacion(correo: String): Result<String>
    suspend fun restablecerPassword(token: String, password: String): Result<Unit>
}
