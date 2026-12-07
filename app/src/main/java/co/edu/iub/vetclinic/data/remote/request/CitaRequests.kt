package co.edu.iub.vetclinic.data.remote.request

data class CitaRequestDto(
    val idMascota: Int,
    val idEmpleado: Int? = null,
    val idServicio: Int,
    val fechaCita: String,
    val horaCita: String,
    val motivo: String?,
    val observaciones: String?
)
