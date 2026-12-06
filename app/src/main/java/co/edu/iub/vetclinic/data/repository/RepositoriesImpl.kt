package co.edu.iub.vetclinic.data.repository

import co.edu.iub.vetclinic.data.local.SessionManager
import co.edu.iub.vetclinic.data.mapper.toDomain
import co.edu.iub.vetclinic.data.mapper.toSession
import co.edu.iub.vetclinic.data.remote.ApiException
import co.edu.iub.vetclinic.data.remote.api.VetClinicApi
import co.edu.iub.vetclinic.data.remote.dto.CalificacionRequestDto
import co.edu.iub.vetclinic.data.remote.dto.CitaRequestDto
import co.edu.iub.vetclinic.data.remote.dto.LoginRequestDto
import co.edu.iub.vetclinic.data.remote.dto.MascotaRequestDto
import co.edu.iub.vetclinic.data.remote.dto.RegisterRequestDto
import co.edu.iub.vetclinic.data.remote.dto.WompiCheckoutRequestDto
import co.edu.iub.vetclinic.data.remote.dto.WompiVerificarRequestDto
import co.edu.iub.vetclinic.data.remote.safeApiCall
import co.edu.iub.vetclinic.domain.model.Calificacion
import co.edu.iub.vetclinic.domain.model.Cita
import co.edu.iub.vetclinic.domain.model.Cliente
import co.edu.iub.vetclinic.domain.model.Factura
import co.edu.iub.vetclinic.domain.model.Historial
import co.edu.iub.vetclinic.domain.model.Mascota
import co.edu.iub.vetclinic.domain.model.RegisterData
import co.edu.iub.vetclinic.domain.model.Servicio
import co.edu.iub.vetclinic.domain.model.Session
import co.edu.iub.vetclinic.domain.model.WompiCheckout
import co.edu.iub.vetclinic.domain.model.WompiVerificacion
import co.edu.iub.vetclinic.domain.repository.AuthRepository
import co.edu.iub.vetclinic.domain.repository.CalificacionRepository
import co.edu.iub.vetclinic.domain.repository.CitaData
import co.edu.iub.vetclinic.domain.repository.CitaRepository
import co.edu.iub.vetclinic.domain.repository.ClienteRepository
import co.edu.iub.vetclinic.domain.repository.FacturaRepository
import co.edu.iub.vetclinic.domain.repository.HistorialRepository
import co.edu.iub.vetclinic.domain.repository.MascotaData
import co.edu.iub.vetclinic.domain.repository.MascotaRepository
import co.edu.iub.vetclinic.domain.repository.PagoRepository
import co.edu.iub.vetclinic.domain.repository.ServicioRepository
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AuthRepositoryImpl @Inject constructor(
    private val api: VetClinicApi,
    private val sessionManager: SessionManager
) : AuthRepository {

    override val session: Flow<Session?> = sessionManager.session

    override suspend fun login(correo: String, password: String): Result<Session> =
        safeApiCall(sessionManager) {
            val response = api.login(LoginRequestDto(correo = correo, password = password))
            val session = response.toSession()
            if (!session.esCliente) {
                throw ApiException("Esta aplicación es exclusiva para clientes. Usa la plataforma web.")
            }
            sessionManager.save(session)
            session
        }

    override suspend fun register(data: RegisterData): Result<Session> =
        safeApiCall(sessionManager) {
            val response = api.register(
                RegisterRequestDto(
                    tipoDocumento = data.tipoDocumento.name,
                    numeroDocumento = data.numeroDocumento.trim(),
                    primerNombre = data.primerNombre.trim(),
                    segundoNombre = data.segundoNombre?.trim()?.takeIf { it.isNotBlank() },
                    primerApellido = data.primerApellido.trim(),
                    segundoApellido = data.segundoApellido?.trim()?.takeIf { it.isNotBlank() },
                    telefono = data.telefono.trim(),
                    direccion = data.direccion?.trim()?.takeIf { it.isNotBlank() },
                    email = data.email.trim(),
                    password = data.password
                )
            )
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

@Singleton
class ClienteRepositoryImpl @Inject constructor(
    private val api: VetClinicApi,
    private val sessionManager: SessionManager
) : ClienteRepository {
    override suspend fun miPerfil(): Result<Cliente> = safeApiCall(sessionManager) {
        api.miPerfil().toDomain()
    }
}

@Singleton
class MascotaRepositoryImpl @Inject constructor(
    private val api: VetClinicApi,
    private val sessionManager: SessionManager
) : MascotaRepository {
    override suspend fun misMascotas(): Result<List<Mascota>> = safeApiCall(sessionManager) {
        api.misMascotas().map { it.toDomain() }
    }

    override suspend fun mascota(id: Int): Result<Mascota> = safeApiCall(sessionManager) {
        api.mascota(id).toDomain()
    }

    override suspend fun crear(data: MascotaData): Result<Mascota> = safeApiCall(sessionManager) {
        api.crearMascota(data.toDto()).toDomain()
    }

    override suspend fun actualizar(id: Int, data: MascotaData): Result<Mascota> =
        safeApiCall(sessionManager) {
            api.actualizarMascota(id, data.toDto()).toDomain()
        }

    private fun MascotaData.toDto() = MascotaRequestDto(
        idCliente = idCliente,
        nombre = nombre,
        especie = especie,
        raza = raza,
        sexo = sexo.name,
        fechaNacimiento = fechaNacimiento?.toString(),
        peso = peso,
        observaciones = observaciones
    )
}

@Singleton
class ServicioRepositoryImpl @Inject constructor(
    private val api: VetClinicApi,
    private val sessionManager: SessionManager
) : ServicioRepository {
    override suspend fun listar(): Result<List<Servicio>> = safeApiCall(sessionManager) {
        api.servicios().filter { it.estado }.map { it.toDomain() }
    }
}

@Singleton
class CitaRepositoryImpl @Inject constructor(
    private val api: VetClinicApi,
    private val sessionManager: SessionManager
) : CitaRepository {
    override suspend fun misCitas(): Result<List<Cita>> = safeApiCall(sessionManager) {
        api.misCitas().map { it.toDomain() }
    }

    override suspend fun cita(id: Int): Result<Cita> = safeApiCall(sessionManager) {
        api.cita(id).toDomain()
    }

    override suspend fun disponibilidad(fecha: LocalDate): Result<List<Cita>> =
        safeApiCall(sessionManager) {
            api.disponibilidad(fecha.toString()).map { it.toDomain() }
        }

    override suspend fun crear(data: CitaData): Result<Cita> = safeApiCall(sessionManager) {
        api.crearCita(
            CitaRequestDto(
                idMascota = data.idMascota,
                idEmpleado = null,
                idServicio = data.idServicio,
                fechaCita = data.fecha.toString(),
                horaCita = data.hora.toString(),
                motivo = data.motivo,
                observaciones = data.observaciones
            )
        ).toDomain()
    }

    override suspend fun cancelar(id: Int): Result<Unit> = safeApiCall(sessionManager) {
        api.cancelarCita(id)
    }
}

@Singleton
class HistorialRepositoryImpl @Inject constructor(
    private val api: VetClinicApi,
    private val sessionManager: SessionManager
) : HistorialRepository {
    override suspend fun porMascota(idMascota: Int): Result<List<Historial>> =
        safeApiCall(sessionManager) {
            api.historial(idMascota).map { it.toDomain() }
        }
}

@Singleton
class FacturaRepositoryImpl @Inject constructor(
    private val api: VetClinicApi,
    private val sessionManager: SessionManager
) : FacturaRepository {
    override suspend fun misFacturas(): Result<List<Factura>> = safeApiCall(sessionManager) {
        api.misFacturas().map { it.toDomain() }
    }

    override suspend fun factura(id: Int): Result<Factura> = safeApiCall(sessionManager) {
        api.factura(id).toDomain()
    }
}

@Singleton
class PagoRepositoryImpl @Inject constructor(
    private val api: VetClinicApi,
    private val sessionManager: SessionManager
) : PagoRepository {
    override suspend fun crearCheckout(idFactura: Int): Result<WompiCheckout> =
        safeApiCall(sessionManager) {
            api.crearCheckout(WompiCheckoutRequestDto(idFactura)).toDomain()
        }

    override suspend fun verificar(
        referencia: String,
        idTransaccionWompi: String?
    ): Result<WompiVerificacion> = safeApiCall(sessionManager) {
        api.verificarPago(
            WompiVerificarRequestDto(
                referencia = referencia,
                idTransaccionWompi = idTransaccionWompi
            )
        ).toDomain()
    }
}

@Singleton
class CalificacionRepositoryImpl @Inject constructor(
    private val api: VetClinicApi,
    private val sessionManager: SessionManager
) : CalificacionRepository {
    override suspend fun porCliente(idCliente: Int): Result<List<Calificacion>> =
        safeApiCall(sessionManager) {
            api.calificacionesCliente(idCliente).map { it.toDomain() }
        }

    override suspend fun registrar(
        idCita: Int,
        puntuacion: Int,
        comentario: String?
    ): Result<Calificacion> = safeApiCall(sessionManager) {
        api.registrarCalificacion(
            CalificacionRequestDto(
                idCita = idCita,
                puntuacion = puntuacion,
                comentario = comentario?.takeIf { it.isNotBlank() }
            )
        ).toDomain()
    }
}
