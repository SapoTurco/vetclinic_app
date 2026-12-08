package co.edu.iub.vetclinic.ui.screens.auth

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import co.edu.iub.vetclinic.ui.components.SuccessBanner
import co.edu.iub.vetclinic.ui.components.VetTextField
import co.edu.iub.vetclinic.ui.components.VetTopBar
import co.edu.iub.vetclinic.ui.theme.VetBackground
import co.edu.iub.vetclinic.ui.theme.VetTextMuted
import co.edu.iub.vetclinic.ui.viewModel.RestablecerPasswordViewModel

@Composable
fun RestablecerPasswordScreen(
    onBack: () -> Unit,
    onVolverLogin: () -> Unit,
    tokenInicial: String = "",
    viewModel: RestablecerPasswordViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(tokenInicial) {
        if (tokenInicial.isNotBlank()) viewModel.onTokenChange(tokenInicial)
    }

    Scaffold(
        topBar = { VetTopBar(title = "Nueva contraseña", onBack = onBack) },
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
            if (state.restablecida) {
                SuccessBanner("Tu contraseña se actualizó. Ya puedes iniciar sesión.")
                Spacer(Modifier.height(20.dp))
                PrimaryButton(text = "Iniciar sesión", onClick = onVolverLogin)
            } else {
                Text(
                    text = "Elige una nueva contraseña",
                    style = MaterialTheme.typography.headlineSmall
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = if (state.token.isBlank()) {
                        "Pega el código o el enlace completo que recibiste por correo. Debe tener al menos 8 caracteres."
                    } else {
                        "Código cargado desde el correo. Elige una nueva contraseña de al menos 8 caracteres."
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = VetTextMuted
                )
                Spacer(Modifier.height(20.dp))

                VetTextField(
                    value = state.token,
                    onValueChange = viewModel::onTokenChange,
                    label = "Código o enlace de recuperación",
                    leadingIcon = Icons.Filled.Key,
                    isError = state.tokenError != null,
                    supportingText = state.tokenError
                )
                Spacer(Modifier.height(14.dp))
                VetTextField(
                    value = state.password,
                    onValueChange = viewModel::onPasswordChange,
                    label = "Nueva contraseña",
                    leadingIcon = Icons.Filled.Lock,
                    visualTransformation = if (state.passwordVisible) {
                        VisualTransformation.None
                    } else {
                        PasswordVisualTransformation()
                    },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    isError = state.passwordError != null,
                    supportingText = state.passwordError,
                    trailingIcon = {
                        IconButton(onClick = viewModel::togglePasswordVisibility) {
                            Icon(
                                imageVector = if (state.passwordVisible) {
                                    Icons.Filled.VisibilityOff
                                } else {
                                    Icons.Filled.Visibility
                                },
                                contentDescription = if (state.passwordVisible) {
                                    "Ocultar contraseña"
                                } else {
                                    "Mostrar contraseña"
                                },
                                tint = VetTextMuted
                            )
                        }
                    }
                )
                Spacer(Modifier.height(14.dp))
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
                    Spacer(Modifier.height(12.dp))
                    ErrorBanner(state.error!!)
                }

                Spacer(Modifier.height(22.dp))
                PrimaryButton(
                    text = "Guardar contraseña",
                    onClick = viewModel::restablecer,
                    loading = state.loading
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "El código vence en 1 hora y solo puede usarse una vez.",
                    modifier = Modifier.fillMaxWidth(),
                    style = MaterialTheme.typography.bodySmall,
                    color = VetTextMuted
                )
            }
        }
    }
}
