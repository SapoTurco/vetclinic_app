package co.edu.iub.vetclinic.ui.screens.auth

import co.edu.iub.vetclinic.ui.viewModel.RegisterViewModel

import androidx.compose.foundation.Image
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import co.edu.iub.vetclinic.R
import co.edu.iub.vetclinic.domain.model.TipoDocumento
import co.edu.iub.vetclinic.ui.components.ErrorBanner
import co.edu.iub.vetclinic.ui.components.PrimaryButton
import co.edu.iub.vetclinic.ui.components.SectionHeader
import co.edu.iub.vetclinic.ui.components.VetTextField
import co.edu.iub.vetclinic.ui.components.VetTopBar
import co.edu.iub.vetclinic.ui.theme.VetBackground
import co.edu.iub.vetclinic.ui.theme.VetPrimary
import co.edu.iub.vetclinic.ui.theme.VetPrimarySoft
import co.edu.iub.vetclinic.ui.theme.VetSurface
import co.edu.iub.vetclinic.ui.theme.VetTextMuted

@Composable
fun RegisterScreen(
    onBack: () -> Unit,
    viewModel: RegisterViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        topBar = { VetTopBar(title = "Crear cuenta", onBack = onBack) },
        containerColor = VetBackground
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 16.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Image(
                    painter = painterResource(R.drawable.logo_vetclinic),
                    contentDescription = "Logo de VetClinic",
                    modifier = Modifier
                        .size(56.dp)
                        .clip(CircleShape)
                )
                Spacer(Modifier.width(12.dp))
                Text(
                    text = "Únete a VetClinic",
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            Spacer(Modifier.height(4.dp))
            Text(
                text = "Completa tus datos para agendar y seguir el cuidado de tus mascotas.",
                style = MaterialTheme.typography.bodyMedium,
                color = VetTextMuted
            )
            Spacer(Modifier.height(20.dp))

            SectionHeader("Documento de identidad")
            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                TipoDocumento.entries.forEach { tipo ->
                    FilterChip(
                        selected = state.tipoDocumento == tipo,
                        onClick = { viewModel.onTipoDocumentoChange(tipo) },
                        label = {
                            Text(
                                when (tipo) {
                                    TipoDocumento.CC -> "Cédula"
                                    TipoDocumento.CE -> "Extranjería"
                                    TipoDocumento.PASAPORTE -> "Pasaporte"
                                }
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = VetPrimarySoft,
                            selectedLabelColor = VetPrimary,
                            containerColor = VetSurface,
                            labelColor = VetTextMuted
                        )
                    )
                }
            }
            Spacer(Modifier.height(10.dp))
            VetTextField(
                value = state.numeroDocumento,
                onValueChange = viewModel::onNumeroDocumentoChange,
                label = "Número de documento",
                leadingIcon = Icons.Filled.Badge,
                keyboardOptions = KeyboardOptions(
                    keyboardType = if (state.tipoDocumento == TipoDocumento.PASAPORTE) {
                        KeyboardType.Ascii
                    } else {
                        KeyboardType.Number
                    }
                ),
                isError = state.numeroDocumentoError != null,
                supportingText = state.numeroDocumentoError
            )

            Spacer(Modifier.height(22.dp))
            SectionHeader("Datos personales")
            Spacer(Modifier.height(10.dp))
            VetTextField(
                value = state.primerNombre,
                onValueChange = viewModel::onPrimerNombreChange,
                label = "Primer nombre",
                leadingIcon = Icons.Filled.Person,
                isError = state.primerNombreError != null,
                supportingText = state.primerNombreError
            )
            Spacer(Modifier.height(12.dp))
            VetTextField(
                value = state.segundoNombre,
                onValueChange = viewModel::onSegundoNombreChange,
                label = "Segundo nombre (opcional)"
            )
            Spacer(Modifier.height(12.dp))
            VetTextField(
                value = state.primerApellido,
                onValueChange = viewModel::onPrimerApellidoChange,
                label = "Primer apellido",
                isError = state.primerApellidoError != null,
                supportingText = state.primerApellidoError
            )
            Spacer(Modifier.height(12.dp))
            VetTextField(
                value = state.segundoApellido,
                onValueChange = viewModel::onSegundoApellidoChange,
                label = "Segundo apellido (opcional)"
            )

            Spacer(Modifier.height(22.dp))
            SectionHeader("Contacto")
            Spacer(Modifier.height(10.dp))
            VetTextField(
                value = state.telefono,
                onValueChange = viewModel::onTelefonoChange,
                label = "Teléfono",
                leadingIcon = Icons.Filled.Phone,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                isError = state.telefonoError != null,
                supportingText = state.telefonoError
            )
            Spacer(Modifier.height(12.dp))
            VetTextField(
                value = state.email,
                onValueChange = viewModel::onEmailChange,
                label = "Correo electrónico",
                leadingIcon = Icons.Filled.Email,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                isError = state.emailError != null,
                supportingText = state.emailError
            )
            Spacer(Modifier.height(12.dp))
            VetTextField(
                value = state.direccion,
                onValueChange = viewModel::onDireccionChange,
                label = "Dirección (opcional)",
                leadingIcon = Icons.Filled.Home
            )

            Spacer(Modifier.height(22.dp))
            SectionHeader("Seguridad")
            Spacer(Modifier.height(10.dp))
            VetTextField(
                value = state.password,
                onValueChange = viewModel::onPasswordChange,
                label = "Contraseña",
                leadingIcon = Icons.Filled.Lock,
                visualTransformation = if (state.passwordVisible) {
                    VisualTransformation.None
                } else {
                    PasswordVisualTransformation()
                },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                isError = state.passwordError != null,
                supportingText = state.passwordError ?: "Mínimo 8 caracteres.",
                trailingIcon = {
                    IconButton(onClick = viewModel::togglePasswordVisibility) {
                        Icon(
                            imageVector = if (state.passwordVisible) {
                                Icons.Filled.VisibilityOff
                            } else {
                                Icons.Filled.Visibility
                            },
                            contentDescription = "Mostrar u ocultar contraseña",
                            tint = VetTextMuted
                        )
                    }
                }
            )
            Spacer(Modifier.height(12.dp))
            VetTextField(
                value = state.confirmPassword,
                onValueChange = viewModel::onConfirmPasswordChange,
                label = "Confirmar contraseña",
                leadingIcon = Icons.Filled.Lock,
                visualTransformation = if (state.passwordVisible) {
                    VisualTransformation.None
                } else {
                    PasswordVisualTransformation()
                },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                isError = state.confirmPasswordError != null,
                supportingText = state.confirmPasswordError
            )

            if (state.error != null) {
                Spacer(Modifier.height(14.dp))
                ErrorBanner(state.error!!)
            }

            Spacer(Modifier.height(22.dp))
            PrimaryButton(
                text = "Crear cuenta",
                onClick = viewModel::registrarse,
                loading = state.loading
            )
            Spacer(Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "¿Ya tienes cuenta?",
                    style = MaterialTheme.typography.bodyMedium,
                    color = VetTextMuted
                )
                TextButton(onClick = onBack) {
                    Text("Inicia sesión", color = VetPrimary, fontWeight = FontWeight.SemiBold)
                }
            }
            Spacer(Modifier.height(20.dp))
        }
    }
}
