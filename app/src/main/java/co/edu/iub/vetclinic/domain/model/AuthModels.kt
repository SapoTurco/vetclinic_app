package co.edu.iub.vetclinic.domain.model

data class Session(
    val token: String,
    val idUsuario: Int,
    val nombreUsuario: String,
    val correo: String,
    val roles: List<String>,
    val modulos: List<String>
) {
    val esCliente: Boolean
        get() = roles.any { it.equals("CLIENTE", ignoreCase = true) }
}

data class RegisterData(
    val tipoDocumento: TipoDocumento,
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
