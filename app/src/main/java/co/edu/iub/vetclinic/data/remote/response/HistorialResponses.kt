package co.edu.iub.vetclinic.data.remote.response

data class HistorialResponseDto(
    val idHistorial: Int,
    val idMascota: Int,
    val nombreMascota: String,
    val idCita: Int,
    val tipoHistorial: String,
    val resumen: String,
    val fechaRegistro: String,
    val createdAt: String?,
    val updatedAt: String?
)
