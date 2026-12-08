package co.edu.iub.vetclinic.domain.usecase

import co.edu.iub.vetclinic.domain.model.RegisterData
import co.edu.iub.vetclinic.domain.model.Session
import co.edu.iub.vetclinic.domain.repository.AuthRepository
import kotlinx.coroutines.flow.Flow

class LoginUseCase(private val repo: AuthRepository) {
    suspend operator fun invoke(correo: String, password: String): Result<Session> =
        repo.login(correo.trim(), password)
}

class RegisterUseCase(private val repo: AuthRepository) {
    suspend operator fun invoke(data: RegisterData): Result<Session> = repo.register(data)
}

class LogoutUseCase(private val repo: AuthRepository) {
    suspend operator fun invoke() = repo.logout()
}

class ObserveSessionUseCase(private val repo: AuthRepository) {
    operator fun invoke(): Flow<Session?> = repo.session
}

class CambiarPasswordUseCase(private val repo: AuthRepository) {
    suspend operator fun invoke(
        passwordActual: String,
        nuevaPassword: String
    ): Result<Unit> = repo.cambiarPassword(passwordActual, nuevaPassword)
}

class SolicitarRecuperacionUseCase(private val repo: AuthRepository) {
    suspend operator fun invoke(correo: String): Result<String> =
        repo.solicitarRecuperacion(correo.trim().lowercase())
}

class RestablecerPasswordUseCase(private val repo: AuthRepository) {
    suspend operator fun invoke(token: String, password: String): Result<Unit> =
        repo.restablecerPassword(token.trim(), password)
}
