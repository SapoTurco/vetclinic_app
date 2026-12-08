package co.edu.iub.vetclinic.domain.model

import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.util.concurrent.ConcurrentHashMap

data class Jornada(
    val apertura: LocalTime,
    val cierre: LocalTime
)

object HorarioClinica {

    val zona: ZoneId = ZoneId.of("America/Bogota")

    private val apertura = LocalTime.of(7, 0)
    private val cierreLargo = LocalTime.of(18, 0)
    private val cierreCorto = LocalTime.of(13, 0)
    private val cache = ConcurrentHashMap<Int, Set<LocalDate>>()

    fun hoy(): LocalDate = LocalDate.now(zona)

    fun ahora(): LocalTime = LocalTime.now(zona)

    fun jornada(fecha: LocalDate): Jornada {
        val cierre = if (fecha.dayOfWeek == DayOfWeek.SUNDAY || esFestivo(fecha)) {
            cierreCorto
        } else {
            cierreLargo
        }
        return Jornada(apertura = apertura, cierre = cierre)
    }

    fun esFestivo(fecha: LocalDate): Boolean = festivos(fecha.year).contains(fecha)

    fun festivos(anio: Int): Set<LocalDate> = cache.getOrPut(anio) { calcularFestivos(anio) }

    private fun calcularFestivos(anio: Int): Set<LocalDate> {
        val festivos = mutableSetOf<LocalDate>()

        listOf(1 to 1, 5 to 1, 7 to 20, 8 to 7, 12 to 8, 12 to 25).forEach { (mes, dia) ->
            festivos += LocalDate.of(anio, mes, dia)
        }

        listOf(1 to 6, 3 to 19, 6 to 29, 8 to 15, 10 to 12, 11 to 1, 11 to 11)
            .forEach { (mes, dia) ->
                festivos += siguienteLunes(LocalDate.of(anio, mes, dia))
            }

        val pascua = domingoPascua(anio)
        listOf(-3L, -2L, 43L, 64L, 71L).forEach { festivos += pascua.plusDays(it) }

        return festivos
    }

    private fun siguienteLunes(fecha: LocalDate): LocalDate {
        val dias = (8 - fecha.dayOfWeek.value) % 7
        return fecha.plusDays(dias.toLong())
    }

    private fun domingoPascua(anio: Int): LocalDate {
        val a = anio % 19
        val b = anio / 100
        val c = anio % 100
        val d = b / 4
        val e = b % 4
        val f = (b + 8) / 25
        val g = (b - f + 1) / 3
        val h = (19 * a + b - d - g + 15) % 30
        val i = c / 4
        val k = c % 4
        val l = (32 + 2 * e + 2 * i - h - k) % 7
        val m = (a + 11 * h + 22 * l) / 451
        val mes = (h + l - 7 * m + 114) / 31
        val dia = ((h + l - 7 * m + 114) % 31) + 1
        return LocalDate.of(anio, mes, dia)
    }
}
