package co.edu.iub.vetclinic.domain.model

import java.time.LocalDate
import java.time.LocalTime

enum class EstadoCita { PENDIENTE, CONFIRMADA, ATENDIDA, CANCELADA }

data class Cita(
    val idCita: Int,
    val idMascota: Int,
    val nombreMascota: String,
    val idCliente: Int,
    val nombreCliente: String,
    val idEmpleado: Int?,
    val nombreEmpleado: String?,
    val idServicio: Int,
    val nombreServicio: String,
    val tipoServicio: TipoServicio,
    val duracionMinutos: Int,
    val fecha: LocalDate?,
    val hora: LocalTime?,
    val motivo: String?,
    val estado: EstadoCita,
    val observaciones: String?
) {
    val puedeCancelar: Boolean
        get() = estado == EstadoCita.PENDIENTE || estado == EstadoCita.CONFIRMADA

    val esPasada: Boolean
        get() = fecha?.isBefore(HorarioClinica.hoy()) == true
}
