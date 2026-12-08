package co.edu.iub.vetclinic.domain.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.LocalTime

class HorarioClinicaTest {

    @Test
    fun `reconoce festivos fijos, trasladados y de Semana Santa`() {
        assertTrue(HorarioClinica.esFestivo(LocalDate.of(2026, 1, 1)))
        assertTrue(HorarioClinica.esFestivo(LocalDate.of(2026, 1, 12)))
        assertTrue(HorarioClinica.esFestivo(LocalDate.of(2026, 4, 3)))
        assertTrue(HorarioClinica.esFestivo(LocalDate.of(2026, 11, 16)))
        assertFalse(HorarioClinica.esFestivo(LocalDate.of(2026, 11, 17)))
        assertEquals(18, HorarioClinica.festivos(2026).size)
    }

    @Test
    fun `domingos y festivos cierran a la una`() {
        val domingo = LocalDate.of(2026, 11, 22)
        val festivo = LocalDate.of(2026, 11, 16)
        val entreSemana = LocalDate.of(2026, 11, 17)

        assertEquals(LocalTime.of(13, 0), HorarioClinica.jornada(domingo).cierre)
        assertEquals(LocalTime.of(13, 0), HorarioClinica.jornada(festivo).cierre)
        assertEquals(LocalTime.of(18, 0), HorarioClinica.jornada(entreSemana).cierre)
    }

    @Test
    fun `la jornada siempre abre a las siete`() {
        assertEquals(
            LocalTime.of(7, 0),
            HorarioClinica.jornada(LocalDate.of(2026, 11, 16)).apertura
        )
    }
}
