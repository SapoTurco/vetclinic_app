package co.edu.iub.vetclinic.data.mapper

import co.edu.iub.vetclinic.data.remote.dto.AuthResponseDto
import co.edu.iub.vetclinic.data.remote.dto.CalificacionResponseDto
import co.edu.iub.vetclinic.data.remote.dto.CitaResponseDto
import co.edu.iub.vetclinic.data.remote.dto.ClienteResponseDto
import co.edu.iub.vetclinic.data.remote.dto.FacturaDetalleDto
import co.edu.iub.vetclinic.data.remote.dto.FacturaResponseDto
import co.edu.iub.vetclinic.data.remote.dto.HistorialResponseDto
import co.edu.iub.vetclinic.data.remote.dto.MascotaResponseDto
import co.edu.iub.vetclinic.data.remote.dto.ServicioResponseDto
import co.edu.iub.vetclinic.data.remote.dto.WompiCheckoutResponseDto
import co.edu.iub.vetclinic.data.remote.dto.WompiVerificacionResponseDto
import co.edu.iub.vetclinic.domain.model.Calificacion
import co.edu.iub.vetclinic.domain.model.Cita
import co.edu.iub.vetclinic.domain.model.Cliente
import co.edu.iub.vetclinic.domain.model.EstadoCita
import co.edu.iub.vetclinic.domain.model.EstadoFactura
import co.edu.iub.vetclinic.domain.model.Factura
import co.edu.iub.vetclinic.domain.model.FacturaItem
import co.edu.iub.vetclinic.domain.model.Historial
import co.edu.iub.vetclinic.domain.model.Mascota
import co.edu.iub.vetclinic.domain.model.Servicio
import co.edu.iub.vetclinic.domain.model.Session
import co.edu.iub.vetclinic.domain.model.SexoMascota
import co.edu.iub.vetclinic.domain.model.TipoDocumento
import co.edu.iub.vetclinic.domain.model.TipoHistorial
import co.edu.iub.vetclinic.domain.model.TipoServicio
import co.edu.iub.vetclinic.domain.model.WompiCheckout
import co.edu.iub.vetclinic.domain.model.WompiVerificacion
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime

private fun String?.toLocalDate(): LocalDate? {
    if (this.isNullOrBlank()) return null
    return runCatching { LocalDate.parse(take(10)) }.getOrNull()
}

private fun String?.toLocalTime(): LocalTime? {
    if (this.isNullOrBlank()) return null
    return runCatching { LocalTime.parse(this) }
        .recoverCatching { LocalTime.parse(take(5)) }
        .getOrNull()
}

private fun String?.toLocalDateTime(): LocalDateTime? {
    if (this.isNullOrBlank()) return null
    return runCatching { LocalDateTime.parse(this) }
        .recoverCatching { LocalDateTime.parse(take(19)) }
        .getOrNull()
}

fun AuthResponseDto.toSession(): Session = Session(
    token = token,
    idUsuario = idUsuario,
    nombreUsuario = nombreUsuario,
    correo = correo,
    roles = roles,
    modulos = modulos.orEmpty()
)

fun ClienteResponseDto.toDomain(): Cliente = Cliente(
    idCliente = idCliente,
    tipoDocumento = runCatching { TipoDocumento.valueOf(tipoDocumento) }.getOrDefault(TipoDocumento.CC),
    numeroDocumento = numeroDocumento,
    primerNombre = primerNombre,
    segundoNombre = segundoNombre,
    primerApellido = primerApellido,
    segundoApellido = segundoApellido,
    telefono = telefono,
    correo = correo,
    direccion = direccion
)

fun MascotaResponseDto.toDomain(): Mascota = Mascota(
    idMascota = idMascota,
    idCliente = idCliente,
    nombre = nombre,
    especie = especie,
    raza = raza,
    sexo = runCatching { SexoMascota.valueOf(sexo) }.getOrDefault(SexoMascota.MACHO),
    fechaNacimiento = fechaNacimiento.toLocalDate(),
    peso = peso,
    observaciones = observaciones,
    estado = estado
)

fun ServicioResponseDto.toDomain(): Servicio = Servicio(
    idServicio = idServicio,
    nombre = nombre,
    descripcion = descripcion,
    tipoServicio = runCatching { TipoServicio.valueOf(tipoServicio) }.getOrDefault(TipoServicio.OTRO),
    precio = precio,
    estado = estado
)

fun CitaResponseDto.toDomain(): Cita = Cita(
    idCita = idCita,
    idMascota = idMascota,
    nombreMascota = nombreMascota,
    idCliente = idCliente,
    nombreCliente = nombreCliente,
    idEmpleado = idEmpleado,
    nombreEmpleado = nombreEmpleado,
    idServicio = idServicio,
    nombreServicio = nombreServicio,
    tipoServicio = runCatching { TipoServicio.valueOf(tipoServicio) }.getOrDefault(TipoServicio.OTRO),
    duracionMinutos = duracionMinutos,
    fecha = fechaCita.toLocalDate(),
    hora = horaCita.toLocalTime(),
    motivo = motivo,
    estado = runCatching { EstadoCita.valueOf(estadoCita) }.getOrDefault(EstadoCita.PENDIENTE),
    observaciones = observaciones
)

fun HistorialResponseDto.toDomain(): Historial = Historial(
    idHistorial = idHistorial,
    idMascota = idMascota,
    nombreMascota = nombreMascota,
    idCita = idCita,
    tipo = runCatching { TipoHistorial.valueOf(tipoHistorial) }.getOrDefault(TipoHistorial.MEDICO),
    resumen = resumen,
    fechaRegistro = fechaRegistro.toLocalDateTime()
)

private fun FacturaDetalleDto.toDomain(): FacturaItem = FacturaItem(
    idDetalle = idDetalle,
    idServicio = idServicio,
    nombreServicio = nombreServicio,
    cantidad = cantidad,
    precio = precio,
    subtotal = subtotal
)

fun FacturaResponseDto.toDomain(): Factura = Factura(
    idFactura = idFactura,
    idCliente = idCliente,
    nombreCliente = nombreCliente,
    fecha = fechaFactura.toLocalDate(),
    subtotal = subtotal,
    descuento = descuento,
    total = total,
    estado = runCatching { EstadoFactura.valueOf(estadoFactura) }.getOrDefault(EstadoFactura.PENDIENTE),
    items = items.orEmpty().map { it.toDomain() }
)

fun WompiCheckoutResponseDto.toDomain(): WompiCheckout = WompiCheckout(
    idTransaccion = idTransaccion,
    referencia = referencia,
    montoCentavos = montoCentavos,
    moneda = moneda,
    llavePublica = llavePublica,
    firmaIntegridad = firmaIntegridad,
    correoCliente = correoCliente,
    nombreCliente = nombreCliente
)

fun WompiVerificacionResponseDto.toDomain(): WompiVerificacion = WompiVerificacion(
    referencia = referencia,
    estado = estado,
    estadoFactura = estadoFactura,
    mensaje = mensaje,
    idTransaccionWompi = idTransaccionWompi,
    montoCentavos = montoCentavos
)

fun CalificacionResponseDto.toDomain(): Calificacion = Calificacion(
    idCalificacion = idCalificacion,
    idCita = idCita,
    idCliente = idCliente,
    puntuacion = puntuacion,
    comentario = comentario,
    fecha = createdAt.toLocalDateTime()
)
