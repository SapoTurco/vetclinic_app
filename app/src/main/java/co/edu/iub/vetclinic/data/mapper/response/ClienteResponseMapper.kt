package co.edu.iub.vetclinic.data.mapper.response

import co.edu.iub.vetclinic.data.remote.response.ClienteResponseDto
import co.edu.iub.vetclinic.domain.model.Cliente
import co.edu.iub.vetclinic.domain.model.TipoDocumento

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
