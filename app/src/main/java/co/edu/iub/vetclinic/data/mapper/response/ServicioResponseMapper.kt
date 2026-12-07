package co.edu.iub.vetclinic.data.mapper.response

import co.edu.iub.vetclinic.data.remote.response.ServicioResponseDto
import co.edu.iub.vetclinic.domain.model.Servicio
import co.edu.iub.vetclinic.domain.model.TipoServicio

fun ServicioResponseDto.toDomain(): Servicio = Servicio(
    idServicio = idServicio,
    nombre = nombre,
    descripcion = descripcion,
    tipoServicio = runCatching { TipoServicio.valueOf(tipoServicio) }.getOrDefault(TipoServicio.OTRO),
    precio = precio,
    estado = estado
)
