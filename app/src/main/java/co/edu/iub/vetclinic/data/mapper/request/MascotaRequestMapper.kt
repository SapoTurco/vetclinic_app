package co.edu.iub.vetclinic.data.mapper.request

import co.edu.iub.vetclinic.data.remote.request.MascotaRequestDto
import co.edu.iub.vetclinic.domain.repository.MascotaData

fun MascotaData.toDto(): MascotaRequestDto = MascotaRequestDto(
    idCliente = idCliente,
    nombre = nombre,
    especie = especie,
    raza = raza,
    sexo = sexo.name,
    fechaNacimiento = fechaNacimiento?.toString(),
    peso = peso,
    observaciones = observaciones
)
