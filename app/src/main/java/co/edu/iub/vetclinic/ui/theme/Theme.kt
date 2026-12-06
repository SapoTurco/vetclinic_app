package co.edu.iub.vetclinic.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val VetColorScheme = lightColorScheme(
    primary = VetPrimary,
    onPrimary = VetSurface,
    primaryContainer = VetPrimarySoft,
    onPrimaryContainer = VetPrimaryDark,
    secondary = VetSecondary,
    onSecondary = VetSurface,
    secondaryContainer = VetSurfaceVariant,
    onSecondaryContainer = VetText,
    tertiary = VetWarning,
    onTertiary = VetSurface,
    background = VetBackground,
    onBackground = VetText,
    surface = VetSurface,
    onSurface = VetText,
    surfaceVariant = VetSurfaceVariant,
    onSurfaceVariant = VetSecondary,
    outline = VetBorder,
    outlineVariant = VetBorder,
    error = VetError,
    onError = VetSurface,
    errorContainer = VetErrorSoft,
    onErrorContainer = VetPrimaryDark
)

private val VetShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun VetClinicTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = VetColorScheme,
        typography = VetTypography,
        shapes = VetShapes,
        content = content
    )
}
