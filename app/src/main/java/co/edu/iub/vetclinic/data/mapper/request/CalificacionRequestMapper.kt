package co.edu.iub.vetclinic.data.mapper.request

import co.edu.iub.vetclinic.data.remote.request.CalificacionRequestDto

fun calificacionRequest(
    idCita: Int,
    puntuacion: Int,
    comentario: String?
): CalificacionRequestDto = CalificacionRequestDto(
    idCita = idCita,
    puntuacion = puntuacion,
    comentario = comentario?.takeIf { it.isNotBlank() }
)
