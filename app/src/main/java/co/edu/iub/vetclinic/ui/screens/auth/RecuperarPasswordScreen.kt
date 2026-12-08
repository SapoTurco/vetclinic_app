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
import androidx.compose.material.icons.filled.Email
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import co.edu.iub.vetclinic.ui.components.ErrorBanner
import co.edu.iub.vetclinic.ui.components.PrimaryButton
import co.edu.iub.vetclinic.ui.components.SuccessBanner
import co.edu.iub.vetclinic.ui.components.VetTextField
import co.edu.iub.vetclinic.ui.components.VetTopBar
import co.edu.iub.vetclinic.ui.theme.VetBackground
import co.edu.iub.vetclinic.ui.theme.VetPrimary
import co.edu.iub.vetclinic.ui.theme.VetTextMuted
import co.edu.iub.vetclinic.ui.viewModel.RecuperarPasswordViewModel

@Composable
fun RecuperarPasswordScreen(
    onBack: () -> Unit,
    onTengoCodigo: () -> Unit,
    viewModel: RecuperarPasswordViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        topBar = { VetTopBar(title = "Recuperar contraseña", onBack = onBack) },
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
            Text(
                text = "Restablece tu acceso",
                style = MaterialTheme.typography.headlineSmall
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = "Escribe el correo de tu cuenta y te enviaremos un enlace para crear una nueva contraseña.",
                style = MaterialTheme.typography.bodyMedium,
                color = VetTextMuted
            )
            Spacer(Modifier.height(20.dp))

            if (state.enviado) {
                SuccessBanner(
                    state.mensaje
                        ?: "Si el correo está registrado, recibirás un enlace para restablecer tu contraseña."
                )
                Spacer(Modifier.height(12.dp))
                Text(
                    text = "Abre el enlace del correo desde tu celular: si tienes la app instalada, se abrirá directamente. También puedes pegar el código aquí.",
                    style = MaterialTheme.typography.bodySmall,
                    color = VetTextMuted
                )
                Spacer(Modifier.height(20.dp))
                PrimaryButton(text = "Ya tengo el código", onClick = onTengoCodigo)
            } else {
                VetTextField(
                    value = state.correo,
                    onValueChange = viewModel::onCorreoChange,
                    label = "Correo electrónico",
                    leadingIcon = Icons.Filled.Email,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                    isError = state.correoError != null,
                    supportingText = state.correoError
                )

                if (state.error != null) {
                    Spacer(Modifier.height(12.dp))
                    ErrorBanner(state.error!!)
                }

                Spacer(Modifier.height(22.dp))
                PrimaryButton(
                    text = "Enviar enlace",
                    onClick = viewModel::enviar,
                    loading = state.loading
                )
            }

            Spacer(Modifier.height(8.dp))
            TextButton(onClick = onBack, modifier = Modifier.fillMaxWidth()) {
                Text("Volver a iniciar sesión", color = VetPrimary)
            }
        }
    }
}
