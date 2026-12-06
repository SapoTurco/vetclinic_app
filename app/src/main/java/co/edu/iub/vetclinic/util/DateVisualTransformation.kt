package co.edu.iub.vetclinic.util

import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation

/**
 * Muestra los dígitos de una fecha (ddmmaaaa) con el formato dd/mm/aaaa.
 *
 * El texto original del campo permanece solo con dígitos, por lo que el cursor
 * y la edición no se ven afectados al insertar los separadores.
 */
class DateVisualTransformation : VisualTransformation {

    override fun filter(text: AnnotatedString): TransformedText {
        val raw = text.text.filter { it.isDigit() }.take(8)
        val formatted = buildString {
            raw.forEachIndexed { index, char ->
                if (index == 2 || index == 4) append('/')
                append(char)
            }
        }

        val offsetMapping = object : OffsetMapping {
            override fun originalToTransformed(offset: Int): Int {
                val clamped = offset.coerceIn(0, raw.length)
                var extra = 0
                if (raw.length > 2 && clamped > 2) extra++
                if (raw.length > 4 && clamped > 4) extra++
                return clamped + extra
            }

            override fun transformedToOriginal(offset: Int): Int {
                val clamped = offset.coerceIn(0, formatted.length)
                var separators = 0
                if (raw.length > 2 && clamped > 2) separators++
                if (raw.length > 4 && clamped > 5) separators++
                return (clamped - separators).coerceIn(0, raw.length)
            }
        }

        return TransformedText(AnnotatedString(formatted), offsetMapping)
    }
}
