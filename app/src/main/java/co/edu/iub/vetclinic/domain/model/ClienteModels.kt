package co.edu.iub.vetclinic.domain.model

enum class TipoDocumento { CC, CE, PASAPORTE }

data class Cliente(
    val idCliente: Int,
    val tipoDocumento: TipoDocumento,
    val numeroDocumento: String,
    val primerNombre: String,
    val segundoNombre: String?,
    val primerApellido: String,
    val segundoApellido: String?,
    val telefono: String?,
    val correo: String?,
    val direccion: String?
) {
    val nombreCompleto: String
        get() = listOfNotNull(primerNombre, segundoNombre, primerApellido, segundoApellido)
            .filter { it.isNotBlank() }
            .joinToString(" ")

    val iniciales: String
        get() = "${primerNombre.firstOrNull() ?: 'V'}${primerApellido.firstOrNull() ?: 'C'}".uppercase()
}
