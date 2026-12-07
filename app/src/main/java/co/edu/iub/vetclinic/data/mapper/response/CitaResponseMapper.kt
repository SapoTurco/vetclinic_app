package co.edu.iub.vetclinic.data.mapper.response

import co.edu.iub.vetclinic.data.mapper.toLocalDate
import co.edu.iub.vetclinic.data.mapper.toLocalTime
import co.edu.iub.vetclinic.data.remote.response.CitaResponseDto
import co.edu.iub.vetclinic.domain.model.Cita
import co.edu.iub.vetclinic.domain.model.EstadoCita
import co.edu.iub.vetclinic.domain.model.TipoServicio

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
