package co.edu.iub.vetclinic.data.remote.dto

import java.math.BigDecimal

// ---------- Auth ----------
data class LoginRequestDto(
    val correo: String,
    val password: String
)

data class RegisterRequestDto(
    val tipoDocumento: String,
    val numeroDocumento: String,
    val primerNombre: String,
    val segundoNombre: String?,
    val primerApellido: String,
    val segundoApellido: String?,
    val telefono: String,
    val direccion: String?,
    val email: String,
    val password: String
)

data class AuthResponseDto(
    val token: String,
    val tipo: String?,
    val idUsuario: Int,
    val nombreUsuario: String,
    val correo: String,
    val roles: List<String>,
    val modulos: List<String>?
)

// ---------- Cliente ----------
data class ClienteResponseDto(
    val idCliente: Int,
    val tipoDocumento: String,
    val numeroDocumento: String,
    val primerNombre: String,
    val segundoNombre: String?,
    val primerApellido: String,
    val segundoApellido: String?,
    val telefono: String?,
    val correo: String?,
    val direccion: String?,
    val estado: Boolean?,
    val createdAt: String?,
    val updatedAt: String?
)

// ---------- Mascota ----------
data class MascotaRequestDto(
    val idCliente: Int,
    val nombre: String,
    val especie: String,
    val raza: String?,
    val sexo: String,
    val fechaNacimiento: String?,
    val peso: BigDecimal?,
    val observaciones: String?
)

data class MascotaResponseDto(
    val idMascota: Int,
    val idCliente: Int,
    val nombreCliente: String?,
    val nombre: String,
    val especie: String,
    val raza: String?,
    val sexo: String,
    val fechaNacimiento: String?,
    val peso: BigDecimal?,
    val observaciones: String?,
    val estado: Boolean,
    val createdAt: String?,
    val updatedAt: String?
)

// ---------- Servicio ----------
data class ServicioResponseDto(
    val idServicio: Int,
    val nombre: String,
    val descripcion: String?,
    val tipoServicio: String,
    val precio: BigDecimal,
    val estado: Boolean,
    val createdAt: String?,
    val updatedAt: String?
)

// ---------- Cita ----------
data class CitaRequestDto(
    val idMascota: Int,
    val idEmpleado: Int? = null,
    val idServicio: Int,
    val fechaCita: String,
    val horaCita: String,
    val motivo: String?,
    val observaciones: String?
)

data class CitaResponseDto(
    val idCita: Int,
    val idMascota: Int,
    val nombreMascota: String,
    val idCliente: Int,
    val nombreCliente: String,
    val idEmpleado: Int?,
    val nombreEmpleado: String?,
    val idServicio: Int,
    val nombreServicio: String,
    val tipoServicio: String,
    val duracionMinutos: Int,
    val fechaCita: String,
    val horaCita: String,
    val motivo: String?,
    val estadoCita: String,
    val observaciones: String?,
    val createdAt: String?,
    val updatedAt: String?
)

// ---------- Historial ----------
data class HistorialResponseDto(
    val idHistorial: Int,
    val idMascota: Int,
    val nombreMascota: String,
    val idCita: Int,
    val tipoHistorial: String,
    val resumen: String,
    val fechaRegistro: String,
    val createdAt: String?,
    val updatedAt: String?
)

// ---------- Factura ----------
data class FacturaDetalleDto(
    val idDetalle: Int,
    val idServicio: Int,
    val nombreServicio: String,
    val cantidad: Int,
    val precio: BigDecimal,
    val subtotal: BigDecimal
)

data class FacturaResponseDto(
    val idFactura: Int,
    val idCliente: Int,
    val nombreCliente: String,
    val fechaFactura: String,
    val subtotal: BigDecimal,
    val descuento: BigDecimal,
    val total: BigDecimal,
    val estadoFactura: String,
    val items: List<FacturaDetalleDto>?,
    val createdAt: String?,
    val updatedAt: String?
)

// ---------- Pagos / Wompi ----------
data class WompiCheckoutRequestDto(val idFactura: Int)

data class WompiCheckoutResponseDto(
    val idTransaccion: Int,
    val referencia: String,
    val montoCentavos: Long,
    val moneda: String,
    val llavePublica: String,
    val firmaIntegridad: String,
    val correoCliente: String,
    val nombreCliente: String
)

data class WompiVerificarRequestDto(
    val referencia: String,
    val idTransaccionWompi: String?
)

data class WompiVerificacionResponseDto(
    val referencia: String,
    val estado: String,
    val estadoFactura: String,
    val mensaje: String,
    val idTransaccionWompi: String?,
    val montoCentavos: Long
)

// ---------- Calificacion ----------
data class CalificacionRequestDto(
    val idCita: Int,
    val puntuacion: Int,
    val comentario: String?
)

data class CalificacionResponseDto(
    val idCalificacion: Int,
    val idCita: Int,
    val idCliente: Int,
    val puntuacion: Int,
    val comentario: String?,
    val createdAt: String?,
    val updatedAt: String?
)

// ---------- Error ----------
data class ErrorResponseDto(
    val status: Int?,
    val error: String?,
    val message: String?,
    val path: String?,
    val timestamp: String?
)
