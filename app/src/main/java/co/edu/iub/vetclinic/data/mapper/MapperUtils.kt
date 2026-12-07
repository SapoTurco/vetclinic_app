package co.edu.iub.vetclinic.data.mapper

import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime

internal fun String?.toLocalDate(): LocalDate? {
    if (this.isNullOrBlank()) return null
    return runCatching { LocalDate.parse(take(10)) }.getOrNull()
}

internal fun String?.toLocalTime(): LocalTime? {
    if (this.isNullOrBlank()) return null
    return runCatching { LocalTime.parse(this) }
        .recoverCatching { LocalTime.parse(take(5)) }
        .getOrNull()
}

internal fun String?.toLocalDateTime(): LocalDateTime? {
    if (this.isNullOrBlank()) return null
    return runCatching { LocalDateTime.parse(this) }
        .recoverCatching { LocalDateTime.parse(take(19)) }
        .getOrNull()
}
