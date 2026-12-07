package co.edu.iub.vetclinic.data.mapper.response

import co.edu.iub.vetclinic.data.remote.response.AuthResponseDto
import co.edu.iub.vetclinic.domain.model.Session

fun AuthResponseDto.toSession(): Session = Session(
    token = token,
    idUsuario = idUsuario,
    nombreUsuario = nombreUsuario,
    correo = correo,
    roles = roles,
    modulos = modulos.orEmpty()
)
