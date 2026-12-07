package co.edu.iub.vetclinic.data.mapper.response

import co.edu.iub.vetclinic.data.mapper.toLocalDateTime
import co.edu.iub.vetclinic.data.remote.response.HistorialResponseDto
import co.edu.iub.vetclinic.domain.model.Historial
import co.edu.iub.vetclinic.domain.model.TipoHistorial

fun HistorialResponseDto.toDomain(): Historial = Historial(
    idHistorial = idHistorial,
    idMascota = idMascota,
    nombreMascota = nombreMascota,
    idCita = idCita,
    tipo = runCatching { TipoHistorial.valueOf(tipoHistorial) }.getOrDefault(TipoHistorial.MEDICO),
    resumen = resumen,
    fechaRegistro = fechaRegistro.toLocalDateTime()
)
