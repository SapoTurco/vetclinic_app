package co.edu.iub.vetclinic.data.mapper.request

import co.edu.iub.vetclinic.data.remote.request.LoginRequestDto
import co.edu.iub.vetclinic.data.remote.request.RegisterRequestDto
import co.edu.iub.vetclinic.domain.model.RegisterData

fun loginRequest(correo: String, password: String): LoginRequestDto =
    LoginRequestDto(correo = correo, password = password)

fun RegisterData.toDto(): RegisterRequestDto = RegisterRequestDto(
    tipoDocumento = tipoDocumento.name,
    numeroDocumento = numeroDocumento.trim(),
    primerNombre = primerNombre.trim(),
    segundoNombre = segundoNombre?.trim()?.takeIf { it.isNotBlank() },
    primerApellido = primerApellido.trim(),
    segundoApellido = segundoApellido?.trim()?.takeIf { it.isNotBlank() },
    telefono = telefono.trim(),
    direccion = direccion?.trim()?.takeIf { it.isNotBlank() },
    email = email.trim(),
    password = password
)
