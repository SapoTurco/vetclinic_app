package co.edu.iub.vetclinic.data.mapper.request

import co.edu.iub.vetclinic.data.remote.request.CitaRequestDto
import co.edu.iub.vetclinic.domain.repository.CitaData

fun CitaData.toDto(): CitaRequestDto = CitaRequestDto(
    idMascota = idMascota,
    idEmpleado = null,
    idServicio = idServicio,
    fechaCita = fecha.toString(),
    horaCita = hora.toString(),
    motivo = motivo,
    observaciones = observaciones
)
