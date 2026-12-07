package co.edu.iub.vetclinic.data.remote.request

data class LoginRequestDto(
    val correo: String,
    val password: String
)

data class RegisterRequestDto(
    val tipoDocumento: String,
    val numeroDocumento: String,
    val primerNombre: String,
    val segundoNombre: String?,
    val primerApellido: String,
    val segundoApellido: String?,
    val telefono: String,
    val direccion: String?,
    val email: String,
    val password: String
)
