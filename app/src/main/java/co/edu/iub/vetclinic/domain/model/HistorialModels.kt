package co.edu.iub.vetclinic.domain.model

import java.time.LocalDateTime

enum class TipoHistorial { MEDICO, ESTETICA }

data class Historial(
    val idHistorial: Int,
    val idMascota: Int,
    val nombreMascota: String,
    val idCita: Int,
    val tipo: TipoHistorial,
    val resumen: String,
    val fechaRegistro: LocalDateTime?
)
