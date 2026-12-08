package co.edu.iub.vetclinic.data.remote.response

data class AuthResponseDto(
    val token: String,
    val tipo: String?,
    val idUsuario: Int,
    val nombreUsuario: String,
    val correo: String,
    val roles: List<String>,
    val modulos: List<String>?
)

data class MensajeResponseDto(
    val mensaje: String?
)
