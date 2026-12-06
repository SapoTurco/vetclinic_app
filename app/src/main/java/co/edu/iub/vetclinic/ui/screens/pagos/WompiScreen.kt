package co.edu.iub.vetclinic.ui.screens.pagos

import co.edu.iub.vetclinic.ui.viewModel.WompiViewModel

import android.annotation.SuppressLint
import android.graphics.Bitmap
import android.net.Uri
import android.view.ViewGroup
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import co.edu.iub.vetclinic.domain.model.WompiVerificacion
import co.edu.iub.vetclinic.ui.components.ErrorBanner
import co.edu.iub.vetclinic.ui.components.PrimaryButton
import co.edu.iub.vetclinic.ui.components.SecondaryButton
import co.edu.iub.vetclinic.ui.components.VetCard
import co.edu.iub.vetclinic.ui.components.VetTopBar
import co.edu.iub.vetclinic.ui.theme.VetBackground
import co.edu.iub.vetclinic.ui.theme.VetErrorSoft
import co.edu.iub.vetclinic.ui.theme.VetPrimary
import co.edu.iub.vetclinic.ui.theme.VetSuccessSoft
import co.edu.iub.vetclinic.ui.theme.VetText
import co.edu.iub.vetclinic.ui.theme.VetTextMuted
import co.edu.iub.vetclinic.ui.theme.VetWarningSoft
import co.edu.iub.vetclinic.util.WOMPI_REDIRECT_URL
import co.edu.iub.vetclinic.util.formatCents

private fun esUrlDeRetorno(url: String): Boolean =
    url.startsWith(WOMPI_REDIRECT_URL) || url.startsWith(WOMPI_REDIRECT_URL.removeSuffix("/"))

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun WompiScreen(
    url: String,
    referencia: String,
    onBack: () -> Unit,
    onVolverPagos: () -> Unit,
    viewModel: WompiViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    BackHandler { onBack() }

    Scaffold(
        topBar = { VetTopBar(title = "Pago seguro", subtitle = "Wompi", onBack = onBack) },
        containerColor = VetBackground
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            val resultado = state.resultado
            if (resultado != null) {
                ResultadoPago(
                    resultado = resultado,
                    verificando = state.verificando,
                    onVolver = onVolverPagos,
                    onReintentar = viewModel::reintentar
                )
            } else {
                WompiWebView(
                    url = url,
                    referencia = referencia,
                    onVerificar = viewModel::verificar
                )

                if (state.verificando) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color.Black.copy(alpha = 0.35f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Surface(
                            shape = MaterialTheme.shapes.large,
                            color = Color.White,
                            shadowElevation = 8.dp
                        ) {
                            Column(
                                modifier = Modifier.padding(26.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                CircularProgressIndicator(color = VetPrimary)
                                Spacer(Modifier.height(14.dp))
                                Text(
                                    text = "Verificando tu pago...",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = VetText
                                )
                            }
                        }
                    }
                }

                if (state.error != null) {
                    Surface(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .fillMaxWidth(),
                        color = Color.White,
                        shadowElevation = 10.dp
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            ErrorBanner(state.error!!)
                            Spacer(Modifier.height(10.dp))
                            SecondaryButton(
                                text = "Reintentar verificación",
                                onClick = viewModel::reintentar,
                                enabled = !state.verificando
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun WompiWebView(
    url: String,
    referencia: String,
    onVerificar: (String, String?) -> Unit
) {
    val context = LocalContext.current
    var progreso by remember { mutableIntStateOf(0) }
    val procesado = remember { mutableStateOf(false) }

    Box(modifier = Modifier.fillMaxSize()) {
        AndroidView(
            modifier = Modifier.fillMaxSize(),
            factory = { ctx ->
                WebView(ctx).apply {
                    layoutParams = ViewGroup.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.MATCH_PARENT
                    )
                    settings.javaScriptEnabled = true
                    settings.domStorageEnabled = true
                    settings.loadsImagesAutomatically = true
                    settings.setSupportZoom(false)
                    settings.builtInZoomControls = false

                    webChromeClient = object : WebChromeClient() {
                        override fun onProgressChanged(view: WebView?, newProgress: Int) {
                            progreso = newProgress
                        }
                    }

                    webViewClient = object : WebViewClient() {
                        override fun shouldOverrideUrlLoading(
                            view: WebView,
                            request: WebResourceRequest
                        ): Boolean {
                            val target = request.url.toString()
                            if (esUrlDeRetorno(target)) {
                                if (!procesado.value) {
                                    procesado.value = true
                                    val ref = request.url.getQueryParameter("reference") ?: referencia
                                    val id = request.url.getQueryParameter("id")
                                    onVerificar(ref, id)
                                }
                                return true
                            }
                            return false
                        }

                        override fun onPageStarted(view: WebView?, url: String?, favicon: Bitmap?) {
                            super.onPageStarted(view, url, favicon)
                            if (url != null && esUrlDeRetorno(url) && !procesado.value) {
                                procesado.value = true
                                val uri = Uri.parse(url)
                                val ref = uri.getQueryParameter("reference") ?: referencia
                                val id = uri.getQueryParameter("id")
                                onVerificar(ref, id)
                            }
                        }
                    }

                    loadUrl(url)
                }
            },
            onRelease = { webView ->
                webView.stopLoading()
                webView.destroy()
            }
        )

        if (progreso in 1..99) {
            LinearProgressIndicator(
                progress = { progreso / 100f },
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.TopCenter),
                color = VetPrimary
            )
        }
    }
}

@Composable
private fun ResultadoPago(
    resultado: WompiVerificacion,
    verificando: Boolean,
    onVolver: () -> Unit,
    onReintentar: () -> Unit
) {
    val aprobado = resultado.aprobado
    val pendiente = resultado.estado.equals("PENDIENTE", ignoreCase = true)
    val fondoIcono = when {
        aprobado -> VetSuccessSoft
        pendiente -> VetWarningSoft
        else -> VetErrorSoft
    }
    val titulo = when {
        aprobado -> "¡Pago aprobado!"
        pendiente -> "Pago pendiente"
        resultado.estado.equals("RECHAZADA", ignoreCase = true) -> "Pago rechazado"
        resultado.estado.equals("ANULADA", ignoreCase = true) -> "Pago anulado"
        else -> "Resultado del pago"
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(Modifier.height(30.dp))
        Surface(shape = CircleShape, color = fondoIcono) {
            Icon(
                imageVector = if (aprobado) Icons.Filled.CheckCircle else Icons.Filled.ErrorOutline,
                contentDescription = null,
                modifier = Modifier.padding(18.dp).size(44.dp),
                tint = if (aprobado) VetPrimary else VetText
            )
        }
        Spacer(Modifier.height(16.dp))
        Text(
            text = titulo,
            style = MaterialTheme.typography.headlineSmall,
            color = VetText,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = resultado.mensaje,
            style = MaterialTheme.typography.bodyMedium,
            color = VetTextMuted,
            textAlign = TextAlign.Center
        )

        Spacer(Modifier.height(20.dp))
        VetCard(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp)) {
                ResultadoRow("Referencia", resultado.referencia)
                ResultadoRow("Monto", resultado.montoCentavos.formatCents())
                ResultadoRow("Estado del pago", resultado.estado)
                ResultadoRow("Estado de la factura", resultado.estadoFactura)
                resultado.idTransaccionWompi?.let {
                    ResultadoRow("ID Wompi", it)
                }
            }
        }

        Spacer(Modifier.height(22.dp))
        PrimaryButton(text = "Volver a pagos", onClick = onVolver)

        if (!aprobado) {
            Spacer(Modifier.height(10.dp))
            SecondaryButton(
                text = "Verificar de nuevo",
                onClick = onReintentar,
                enabled = !verificando
            )
        }
        Spacer(Modifier.height(24.dp))
    }
}

@Composable
private fun ResultadoRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 5.dp),
        verticalAlignment = Alignment.Top
    ) {
        Text(
            text = label,
            modifier = Modifier.weight(1f),
            style = MaterialTheme.typography.bodySmall,
            color = VetTextMuted
        )
        Text(
            text = value,
            modifier = Modifier.weight(1.4f),
            style = MaterialTheme.typography.bodySmall,
            color = VetText,
            fontWeight = FontWeight.Medium,
            textAlign = TextAlign.End
        )
    }
}
