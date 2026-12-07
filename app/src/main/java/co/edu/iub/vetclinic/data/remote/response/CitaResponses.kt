package co.edu.iub.vetclinic.data.remote.response

data class CitaResponseDto(
    val idCita: Int,
    val idMascota: Int,
    val nombreMascota: String,
    val idCliente: Int,
    val nombreCliente: String,
    val idEmpleado: Int?,
    val nombreEmpleado: String?,
    val idServicio: Int,
    val nombreServicio: String,
    val tipoServicio: String,
    val duracionMinutos: Int,
    val fechaCita: String,
    val horaCita: String,
    val motivo: String?,
    val estadoCita: String,
    val observaciones: String?,
    val createdAt: String?,
    val updatedAt: String?
)
