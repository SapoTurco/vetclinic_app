package co.edu.iub.vetclinic.data.remote.response

data class ClienteResponseDto(
    val idCliente: Int,
    val tipoDocumento: String,
    val numeroDocumento: String,
    val primerNombre: String,
    val segundoNombre: String?,
    val primerApellido: String,
    val segundoApellido: String?,
    val telefono: String?,
    val correo: String?,
    val direccion: String?,
    val estado: Boolean?,
    val createdAt: String?,
    val updatedAt: String?
)
