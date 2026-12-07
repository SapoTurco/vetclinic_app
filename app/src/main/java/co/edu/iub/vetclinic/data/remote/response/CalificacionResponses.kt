package co.edu.iub.vetclinic.data.remote.response

data class CalificacionResponseDto(
    val idCalificacion: Int,
    val idCita: Int,
    val idCliente: Int,
    val puntuacion: Int,
    val comentario: String?,
    val createdAt: String?,
    val updatedAt: String?
)
