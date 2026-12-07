package co.edu.iub.vetclinic.data.mapper.response

import co.edu.iub.vetclinic.data.mapper.toLocalDateTime
import co.edu.iub.vetclinic.data.remote.response.CalificacionResponseDto
import co.edu.iub.vetclinic.domain.model.Calificacion

fun CalificacionResponseDto.toDomain(): Calificacion = Calificacion(
    idCalificacion = idCalificacion,
    idCita = idCita,
    idCliente = idCliente,
    puntuacion = puntuacion,
    comentario = comentario,
    fecha = createdAt.toLocalDateTime()
)
