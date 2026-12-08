package co.edu.iub.vetclinic.ui.screens.perfil

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import co.edu.iub.vetclinic.ui.components.ErrorBanner
import co.edu.iub.vetclinic.ui.components.PrimaryButton
import co.edu.iub.vetclinic.ui.components.SecondaryButton
import co.edu.iub.vetclinic.ui.components.SuccessBanner
import co.edu.iub.vetclinic.ui.components.VetTextField
import co.edu.iub.vetclinic.ui.components.VetTopBar
import co.edu.iub.vetclinic.ui.theme.VetBackground
import co.edu.iub.vetclinic.ui.theme.VetTextMuted
import co.edu.iub.vetclinic.ui.viewModel.CambiarPasswordViewModel

@Composable
fun CambiarPasswordScreen(
    onBack: () -> Unit,
    viewModel: CambiarPasswordViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        topBar = { VetTopBar(title = "Cambiar contraseña", onBack = onBack) },
        containerColor = VetBackground
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            if (state.guardado) {
                SuccessBanner("Tu contraseña se actualizó correctamente.")
                Spacer(Modifier.height(20.dp))
                PrimaryButton(text = "Volver al perfil", onClick = onBack)
            } else {
                Text(
                    text = "Seguridad de la cuenta",
                    style = MaterialTheme.typography.headlineSmall
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "Ingresa tu contraseña actual y elige una nueva de mínimo 8 caracteres.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = VetTextMuted
                )
                Spacer(Modifier.height(20.dp))

                VetTextField(
                    value = state.passwordActual,
                    onValueChange = viewModel::onPasswordActualChange,
                    label = "Contraseña actual",
                    leadingIcon = Icons.Filled.Lock,
                    visualTransformation = if (state.passwordVisible) {
                        VisualTransformation.None
                    } else {
                        PasswordVisualTransformation()
                    },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    isError = state.passwordActualError != null,
                    supportingText = state.passwordActualError,
                    trailingIcon = {
                        IconButton(onClick = viewModel::togglePasswordVisibility) {
                            PasswordVisibilityIcon(state.passwordVisible)
                        }
                    }
                )
                Spacer(Modifier.height(14.dp))
                VetTextField(
                    value = state.nuevaPassword,
                    onValueChange = viewModel::onNuevaPasswordChange,
                    label = "Nueva contraseña",
                    leadingIcon = Icons.Filled.Lock,
                    visualTransformation = if (state.passwordVisible) {
                        VisualTransformation.None
                    } else {
                        PasswordVisualTransformation()
                    },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    isError = state.nuevaPasswordError != null,
                    supportingText = state.nuevaPasswordError,
                    trailingIcon = {
                        IconButton(onClick = viewModel::togglePasswordVisibility) {
                            PasswordVisibilityIcon(state.passwordVisible)
                        }
                    }
                )
                Spacer(Modifier.height(14.dp))
                VetTextField(
                    value = state.confirmPassword,
                    onValueChange = viewModel::onConfirmPasswordChange,
                    label = "Confirmar nueva contraseña",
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
                    Spacer(Modifier.height(12.dp))
                    ErrorBanner(state.error!!)
                }

                Spacer(Modifier.height(22.dp))
                PrimaryButton(
                    text = "Guardar contraseña",
                    onClick = viewModel::guardar,
                    loading = state.loading
                )
                Spacer(Modifier.height(10.dp))
                SecondaryButton(text = "Cancelar", onClick = onBack)
            }
        }
    }
}

@Composable
private fun PasswordVisibilityIcon(visible: Boolean) {
    Icon(
        imageVector = if (visible) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
        contentDescription = if (visible) "Ocultar contraseña" else "Mostrar contraseña",
        tint = VetTextMuted
    )
}
