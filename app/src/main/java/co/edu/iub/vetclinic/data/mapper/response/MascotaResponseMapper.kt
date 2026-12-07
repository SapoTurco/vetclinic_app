package co.edu.iub.vetclinic.data.mapper.response

import co.edu.iub.vetclinic.data.mapper.toLocalDate
import co.edu.iub.vetclinic.data.remote.response.MascotaResponseDto
import co.edu.iub.vetclinic.domain.model.Mascota
import co.edu.iub.vetclinic.domain.model.SexoMascota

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
