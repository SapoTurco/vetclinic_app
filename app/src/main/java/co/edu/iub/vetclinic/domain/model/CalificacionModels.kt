package co.edu.iub.vetclinic.domain.model

import java.time.LocalDateTime

data class Calificacion(
    val idCalificacion: Int,
    val idCita: Int,
    val idCliente: Int,
    val puntuacion: Int,
    val comentario: String?,
    val fecha: LocalDateTime?
)
