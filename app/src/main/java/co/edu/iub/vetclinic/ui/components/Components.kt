package co.edu.iub.vetclinic.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import co.edu.iub.vetclinic.domain.model.EstadoCita
import co.edu.iub.vetclinic.domain.model.EstadoFactura
import co.edu.iub.vetclinic.ui.theme.VetBorder
import co.edu.iub.vetclinic.ui.theme.VetError
import co.edu.iub.vetclinic.ui.theme.VetErrorSoft
import co.edu.iub.vetclinic.ui.theme.VetPrimary
import co.edu.iub.vetclinic.ui.theme.VetPrimarySoft
import co.edu.iub.vetclinic.ui.theme.VetSecondary
import co.edu.iub.vetclinic.ui.theme.VetSuccess
import co.edu.iub.vetclinic.ui.theme.VetSuccessSoft
import co.edu.iub.vetclinic.ui.theme.VetSurface
import co.edu.iub.vetclinic.ui.theme.VetSurfaceVariant
import co.edu.iub.vetclinic.ui.theme.VetText
import co.edu.iub.vetclinic.ui.theme.VetTextMuted
import co.edu.iub.vetclinic.ui.theme.VetWarning
import co.edu.iub.vetclinic.ui.theme.VetWarningSoft
import co.edu.iub.vetclinic.util.label

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VetTopBar(
    title: String,
    subtitle: String? = null,
    onBack: (() -> Unit)? = null,
    actions: @Composable RowScope.() -> Unit = {}
) {
    CenterAlignedTopAppBar(
        title = {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (subtitle != null) {
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.8f),
                        maxLines = 1
                    )
                }
            }
        },
        navigationIcon = {
            if (onBack != null) {
                IconButton(onClick = onBack) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Volver",
                        tint = Color.White
                    )
                }
            }
        },
        actions = actions,
        colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
            containerColor = VetPrimary,
            titleContentColor = Color.White,
            navigationIconContentColor = Color.White,
            actionIconContentColor = Color.White
        )
    )
}

@Composable
fun EstadoCitaChip(estado: EstadoCita, modifier: Modifier = Modifier) {
    val (background, content) = when (estado) {
        EstadoCita.PENDIENTE -> VetWarningSoft to VetWarning
        EstadoCita.CONFIRMADA -> VetPrimarySoft to VetPrimary
        EstadoCita.ATENDIDA -> VetSuccessSoft to VetSuccess
        EstadoCita.CANCELADA -> VetErrorSoft to VetError
    }
    StatusChip(text = estado.label(), background = background, content = content, modifier = modifier)
}

@Composable
fun EstadoFacturaChip(estado: EstadoFactura, modifier: Modifier = Modifier) {
    val (background, content) = when (estado) {
        EstadoFactura.PENDIENTE -> VetWarningSoft to VetWarning
        EstadoFactura.PAGADA -> VetSuccessSoft to VetSuccess
        EstadoFactura.ANULADA -> VetErrorSoft to VetError
    }
    StatusChip(text = estado.label(), background = background, content = content, modifier = modifier)
}

@Composable
fun StatusChip(
    text: String,
    background: Color,
    content: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(50),
        color = background
    ) {
        Text(
            text = text,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
            color = content,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
fun PrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    loading: Boolean = false
) {
    Button(
        onClick = onClick,
        modifier = modifier
            .fillMaxWidth()
            .height(52.dp),
        enabled = enabled && !loading,
        shape = MaterialTheme.shapes.medium,
        colors = ButtonDefaults.buttonColors(
            containerColor = VetPrimary,
            contentColor = Color.White,
            disabledContainerColor = VetPrimary.copy(alpha = 0.4f)
        )
    ) {
        if (loading) {
            CircularProgressIndicator(
                modifier = Modifier.size(22.dp),
                color = Color.White,
                strokeWidth = 2.dp
            )
            Spacer(Modifier.width(10.dp))
            Text("Procesando...")
        } else {
            Text(text, style = MaterialTheme.typography.labelLarge)
        }
    }
}

@Composable
fun SecondaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    OutlinedButton(
        onClick = onClick,
        modifier = modifier
            .fillMaxWidth()
            .height(50.dp),
        enabled = enabled,
        shape = MaterialTheme.shapes.medium,
        border = BorderStroke(1.dp, VetPrimary),
        colors = ButtonDefaults.outlinedButtonColors(contentColor = VetPrimary)
    ) {
        Text(text, style = MaterialTheme.typography.labelLarge)
    }
}

@Composable
fun VetTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    leadingIcon: ImageVector? = null,
    trailingIcon: @Composable (() -> Unit)? = null,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    isError: Boolean = false,
    supportingText: String? = null,
    singleLine: Boolean = true,
    minLines: Int = 1,
    enabled: Boolean = true,
    interactionSource: MutableInteractionSource? = null
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier.fillMaxWidth(),
        label = { Text(label) },
        leadingIcon = leadingIcon?.let {
            { Icon(imageVector = it, contentDescription = null, tint = VetSecondary) }
        },
        trailingIcon = trailingIcon,
        keyboardOptions = keyboardOptions,
        visualTransformation = visualTransformation,
        isError = isError,
        supportingText = supportingText?.let {
            { Text(it, color = if (isError) VetError else VetTextMuted) }
        },
        singleLine = singleLine,
        minLines = minLines,
        enabled = enabled,
        interactionSource = interactionSource,
        shape = MaterialTheme.shapes.medium,
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = VetPrimary,
            unfocusedBorderColor = VetBorder,
            focusedLabelColor = VetPrimary,
            cursorColor = VetPrimary,
            focusedContainerColor = Color.White,
            unfocusedContainerColor = Color.White
        )
    )
}

@Composable
fun ErrorBanner(message: String, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        color = VetErrorSoft
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Filled.Warning, contentDescription = null, tint = VetError, modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(10.dp))
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = VetText
            )
        }
    }
}

@Composable
fun SuccessBanner(message: String, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        color = VetSuccessSoft
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                Icons.Filled.CheckCircle,
                contentDescription = null,
                tint = VetSuccess,
                modifier = Modifier.size(20.dp)
            )
            Spacer(Modifier.width(10.dp))
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = VetText
            )
        }
    }
}

@Composable
fun FieldError(message: String?, modifier: Modifier = Modifier) {
    if (!message.isNullOrBlank()) {
        Text(
            text = message,
            modifier = modifier.padding(start = 4.dp, top = 6.dp),
            style = MaterialTheme.typography.bodySmall,
            color = VetError
        )
    }
}

@Composable
fun EmptyState(
    icon: ImageVector,
    title: String,
    message: String,
    modifier: Modifier = Modifier,
    actionText: String? = null,
    onAction: (() -> Unit)? = null
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 28.dp, vertical = 40.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Surface(shape = CircleShape, color = VetSurfaceVariant) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.padding(20.dp).size(36.dp),
                tint = VetSecondary
            )
        }
        Spacer(Modifier.height(16.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = VetText,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium,
            color = VetTextMuted,
            textAlign = TextAlign.Center
        )
        if (actionText != null && onAction != null) {
            Spacer(Modifier.height(14.dp))
            TextButton(onClick = onAction) {
                Text(actionText, color = VetPrimary, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

@Composable
fun LoadingScreen(modifier: Modifier = Modifier, message: String = "Cargando información...") {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        CircularProgressIndicator(color = VetPrimary)
        Spacer(Modifier.height(14.dp))
        Text(message, style = MaterialTheme.typography.bodyMedium, color = VetTextMuted)
    }
}

@Composable
fun SectionHeader(
    title: String,
    modifier: Modifier = Modifier,
    actionText: String? = null,
    onAction: (() -> Unit)? = null
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            modifier = Modifier.weight(1f),
            style = MaterialTheme.typography.titleMedium,
            color = VetText
        )
        if (actionText != null && onAction != null) {
            Text(
                text = actionText,
                modifier = Modifier
                    .clickable { onAction() }
                    .padding(4.dp),
                style = MaterialTheme.typography.labelMedium,
                color = VetPrimary,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
fun InfoRow(
    icon: ImageVector,
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            modifier = Modifier.size(18.dp),
            tint = VetPrimary
        )
        Spacer(Modifier.width(12.dp))
        Text(
            text = label,
            modifier = Modifier.width(96.dp),
            style = MaterialTheme.typography.bodySmall,
            color = VetTextMuted
        )
        Text(
            text = value,
            modifier = Modifier.weight(1f),
            style = MaterialTheme.typography.bodyMedium,
            color = VetText,
            fontWeight = FontWeight.Medium
        )
    }
}

@Composable
fun VetCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    content: @Composable () -> Unit
) {
    Card(
        modifier = if (onClick != null) modifier.clickable { onClick() } else modifier,
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = VetSurface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        border = BorderStroke(1.dp, VetBorder.copy(alpha = 0.55f))
    ) {
        content()
    }
}

@Composable
fun AvatarCircle(initials: String, modifier: Modifier = Modifier, size: Int = 56) {
    Box(
        modifier = modifier
            .size(size.dp)
            .background(VetPrimarySoft, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = initials,
            style = MaterialTheme.typography.titleLarge,
            color = VetPrimary,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun DividerSoft(modifier: Modifier = Modifier) {
    HorizontalDivider(modifier = modifier, color = VetBorder.copy(alpha = 0.5f))
}

@Composable
fun RatingStars(
    puntuacion: Int,
    modifier: Modifier = Modifier,
    size: Int = 22,
    interactive: Boolean = false,
    onRatingChange: (Int) -> Unit = {}
) {
    Row(modifier = modifier) {
        (1..5).forEach { index ->
            Icon(
                imageVector = Icons.Filled.Star,
                contentDescription = "Estrella $index",
                modifier = Modifier
                    .size(size.dp)
                    .then(
                        if (interactive) {
                            Modifier.clickable { onRatingChange(index) }
                        } else {
                            Modifier
                        }
                    )
                    .padding(1.dp),
                tint = if (index <= puntuacion) Color(0xFFF5B301) else VetBorder
            )
        }
    }
}
