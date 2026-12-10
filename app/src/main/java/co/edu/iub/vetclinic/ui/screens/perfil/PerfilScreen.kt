package co.edu.iub.vetclinic.ui.screens.perfil

import co.edu.iub.vetclinic.ui.viewModel.PerfilViewModel

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import co.edu.iub.vetclinic.R
import co.edu.iub.vetclinic.ui.components.ErrorBanner
import co.edu.iub.vetclinic.ui.components.InfoRow
import co.edu.iub.vetclinic.ui.components.LoadingScreen
import co.edu.iub.vetclinic.ui.components.SuccessBanner
import co.edu.iub.vetclinic.ui.components.VetCard
import co.edu.iub.vetclinic.ui.components.VetTextField
import co.edu.iub.vetclinic.ui.components.VetTopBar
import co.edu.iub.vetclinic.ui.theme.VetBackground
import co.edu.iub.vetclinic.ui.theme.VetError
import co.edu.iub.vetclinic.ui.theme.VetPrimary
import co.edu.iub.vetclinic.ui.theme.VetPrimarySoft
import co.edu.iub.vetclinic.ui.theme.VetText
import co.edu.iub.vetclinic.ui.theme.VetTextMuted

@Composable
fun PerfilScreen(
    onVerCalificaciones: () -> Unit,
    onCambiarPassword: () -> Unit,
    viewModel: PerfilViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var mostrarSalir by remember { mutableStateOf(false) }

    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        viewModel.cargar()
    }

    Scaffold(
        topBar = { VetTopBar(title = "Mi perfil") },
        containerColor = VetBackground,
        contentWindowInsets = androidx.compose.foundation.layout.WindowInsets(0, 0, 0, 0)
    ) { innerPadding ->
        when {
            state.loading && state.cliente == null -> LoadingScreen(modifier = Modifier.padding(innerPadding))
            state.cliente == null -> Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(16.dp)
            ) {
                ErrorBanner(state.error ?: "No se pudo cargar el perfil.")
                Spacer(Modifier.height(10.dp))
                TextButton(onClick = viewModel::cargar) {
                    Text("Reintentar", color = VetPrimary, fontWeight = FontWeight.SemiBold)
                }
            }
            else -> {
                val cliente = state.cliente ?: return@Scaffold
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp)
                ) {
                    if (state.error != null) {
                        state.error?.let { ErrorBanner(it) }
                        Spacer(Modifier.height(12.dp))
                    }
                    if (state.mensaje != null) {
                        state.mensaje?.let { SuccessBanner(it) }
                        Spacer(Modifier.height(12.dp))
                    }

                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = MaterialTheme.shapes.large,
                        color = VetPrimary
                    ) {
                        Row(
                            modifier = Modifier.padding(20.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Image(
                                painter = painterResource(R.drawable.logo_vetclinic),
                                contentDescription = "Logo de VetClinic",
                                modifier = Modifier
                                    .size(64.dp)
                                    .clip(CircleShape)
                                    .border(2.dp, Color.White.copy(alpha = 0.85f), CircleShape)
                            )
                            Spacer(Modifier.width(14.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = cliente.nombreCompleto,
                                    style = MaterialTheme.typography.titleLarge,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = cliente.correo ?: state.session?.correo.orEmpty(),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.White.copy(alpha = 0.85f)
                                )
                                Spacer(Modifier.height(8.dp))
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = Color.White.copy(alpha = 0.18f)
                                ) {
                                    Text(
                                        text = "Cliente",
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.White,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                        }
                    }

                    Spacer(Modifier.height(18.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Datos personales",
                            modifier = Modifier.weight(1f),
                            style = MaterialTheme.typography.titleMedium,
                            color = VetText
                        )
                        IconButton(onClick = viewModel::abrirEdicion) {
                            Icon(
                                imageVector = Icons.Filled.Edit,
                                contentDescription = "Editar celular y correo de contacto",
                                tint = VetPrimary
                            )
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    VetCard(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            InfoRow(
                                Icons.Filled.Badge,
                                "Documento",
                                "${cliente.tipoDocumento.name} ${cliente.numeroDocumento}"
                            )
                            InfoRow(
                                Icons.Filled.Phone,
                                "Celular",
                                cliente.telefono ?: "No registrado"
                            )
                            InfoRow(
                                Icons.Filled.Email,
                                "Correo de contacto",
                                cliente.correo ?: "No registrado"
                            )
                            InfoRow(
                                Icons.Filled.Home,
                                "Dirección",
                                cliente.direccion ?: "No registrada"
                            )
                        }
                    }

                    Spacer(Modifier.height(18.dp))
                    Text(
                        text = "Cuenta",
                        style = MaterialTheme.typography.titleMedium,
                        color = VetText
                    )
                    Spacer(Modifier.height(8.dp))
                    VetCard(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            InfoRow(
                                Icons.Filled.Person,
                                "Usuario",
                                state.session?.nombreUsuario ?: "Cliente"
                            )
                            InfoRow(
                                Icons.Filled.Email,
                                "Correo de acceso",
                                state.session?.correo ?: cliente.correo ?: "No registrado"
                            )
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onCambiarPassword() }
                                    .padding(vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Lock,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp),
                                    tint = VetPrimary
                                )
                                Spacer(Modifier.width(12.dp))
                                Text(
                                    text = "Cambiar contraseña",
                                    modifier = Modifier.weight(1f),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = VetText,
                                    fontWeight = FontWeight.Medium
                                )
                                Icon(
                                    imageVector = Icons.Filled.ChevronRight,
                                    contentDescription = null,
                                    tint = VetTextMuted
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(18.dp))
                    VetCard(modifier = Modifier.fillMaxWidth(), onClick = onVerCalificaciones) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = VetPrimarySoft
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Star,
                                    contentDescription = null,
                                    modifier = Modifier
                                        .padding(10.dp)
                                        .size(20.dp),
                                    tint = VetPrimary
                                )
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Mis calificaciones",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = VetText
                                )
                                Text(
                                    text = "Consulta las opiniones que has enviado.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = VetTextMuted
                                )
                            }
                            Icon(
                                imageVector = Icons.Filled.ChevronRight,
                                contentDescription = null,
                                tint = VetTextMuted
                            )
                        }
                    }

                    Spacer(Modifier.height(22.dp))
                    OutlinedButton(
                        onClick = { mostrarSalir = true },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp),
                        shape = MaterialTheme.shapes.medium,
                        border = BorderStroke(1.dp, VetError),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = VetError)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Logout,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text("Cerrar sesión", fontWeight = FontWeight.SemiBold)
                    }

                    Spacer(Modifier.height(12.dp))
                    Text(
                        text = "Puedes actualizar tu celular y correo de contacto con el lápiz. El correo de acceso se cambia desde la clínica.",
                        style = MaterialTheme.typography.bodySmall,
                        color = VetTextMuted
                    )
                    Spacer(Modifier.height(24.dp))
                }
            }
        }
    }

    if (state.editando) {
        AlertDialog(
            onDismissRequest = viewModel::cerrarEdicion,
            title = { Text("Editar contacto") },
            text = {
                Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                    Text(
                        text = "Estos datos son de contacto. El correo de acceso a la cuenta no cambia.",
                        style = MaterialTheme.typography.bodySmall,
                        color = VetTextMuted
                    )
                    Spacer(Modifier.height(14.dp))
                    VetTextField(
                        value = state.telefono,
                        onValueChange = viewModel::onTelefonoChange,
                        label = "Celular",
                        leadingIcon = Icons.Filled.Phone,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        isError = state.telefonoError != null,
                        supportingText = state.telefonoError
                    )
                    Spacer(Modifier.height(12.dp))
                    VetTextField(
                        value = state.correoContacto,
                        onValueChange = viewModel::onCorreoContactoChange,
                        label = "Correo de contacto",
                        leadingIcon = Icons.Filled.Email,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                        isError = state.correoError != null,
                        supportingText = state.correoError
                    )
                    state.error?.let { mensaje ->
                        Spacer(Modifier.height(12.dp))
                        ErrorBanner(mensaje)
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = viewModel::guardarContacto,
                    enabled = !state.guardando
                ) {
                    Text(
                        text = if (state.guardando) "Guardando..." else "Guardar",
                        color = VetPrimary,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = viewModel::cerrarEdicion) {
                    Text("Cancelar", color = VetTextMuted)
                }
            }
        )
    }

    if (mostrarSalir) {
        AlertDialog(
            onDismissRequest = { mostrarSalir = false },
            title = { Text("Cerrar sesión") },
            text = { Text("¿Deseas salir de tu cuenta de VetClinic?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        mostrarSalir = false
                        viewModel.cerrarSesion()
                    }
                ) {
                    Text("Sí, salir", color = VetError, fontWeight = FontWeight.SemiBold)
                }
            },
            dismissButton = {
                TextButton(onClick = { mostrarSalir = false }) {
                    Text("Cancelar", color = VetTextMuted)
                }
            }
        )
    }
}
