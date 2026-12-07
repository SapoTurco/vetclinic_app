package co.edu.iub.vetclinic.data.remote.request

data class CalificacionRequestDto(
    val idCita: Int,
    val puntuacion: Int,
    val comentario: String?
)
