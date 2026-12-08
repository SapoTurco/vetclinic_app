package co.edu.iub.vetclinic.util

import co.edu.iub.vetclinic.domain.model.EstadoCita
import co.edu.iub.vetclinic.domain.model.EstadoFactura
import co.edu.iub.vetclinic.domain.model.TipoHistorial
import co.edu.iub.vetclinic.domain.model.TipoServicio
import java.math.BigDecimal
import java.text.NumberFormat
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.util.Locale

private val localeCo = Locale("es", "CO")
private val dateShort = DateTimeFormatter.ofPattern("EEE d MMM", localeCo)
private val dateFull = DateTimeFormatter.ofPattern("EEEE d 'de' MMMM 'de' yyyy", localeCo)
private val dateNumeric = DateTimeFormatter.ofPattern("dd/MM/yyyy", localeCo)
private val monthYear = DateTimeFormatter.ofPattern("MMMM yyyy", localeCo)
private val timeFormat = DateTimeFormatter.ofPattern("h:mm a", localeCo)
private val dateTimeFormat = DateTimeFormatter.ofPattern("d MMM yyyy · h:mm a", localeCo)

private fun String.capitalizeEs(): String =
    replaceFirstChar { if (it.isLowerCase()) it.titlecase(localeCo) else it.toString() }

fun LocalDate.formatShort(): String = format(dateShort).capitalizeEs()
fun LocalDate.formatFull(): String = format(dateFull).capitalizeEs()
fun LocalDate.formatNumeric(): String = format(dateNumeric)
fun LocalDate.formatDayNumber(): String = dayOfMonth.toString()
fun LocalDate.formatMonthShort(): String = format(DateTimeFormatter.ofPattern("MMM", localeCo))
    .replace(".", "").capitalizeEs()
fun YearMonth.formatMonthYear(): String = format(monthYear).capitalizeEs()

fun LocalTime.formatTime(): String = format(timeFormat)
fun LocalDateTime.formatDateTime(): String = format(dateTimeFormat)
fun LocalDateTime.formatDateOnly(): String = toLocalDate().formatNumeric()

fun BigDecimal.formatCurrency(): String =
    NumberFormat.getCurrencyInstance(localeCo).format(this)

fun Long.formatCents(): String =
    BigDecimal.valueOf(this).movePointLeft(2).formatCurrency()

fun EstadoCita.label(): String = when (this) {
    EstadoCita.PENDIENTE -> "Pendiente"
    EstadoCita.CONFIRMADA -> "Confirmada"
    EstadoCita.ATENDIDA -> "Atendida"
    EstadoCita.CANCELADA -> "Cancelada"
}

fun EstadoFactura.label(): String = when (this) {
    EstadoFactura.PENDIENTE -> "Pendiente"
    EstadoFactura.PAGADA -> "Pagada"
    EstadoFactura.ANULADA -> "Anulada"
}

fun TipoServicio.label(): String = when (this) {
    TipoServicio.CONSULTA -> "Consulta"
    TipoServicio.ESTETICA -> "Estética"
    TipoServicio.OTRO -> "Otro servicio"
}

fun TipoHistorial.label(): String = when (this) {
    TipoHistorial.MEDICO -> "Historial médico"
    TipoHistorial.ESTETICA -> "Servicio de estética"
}
