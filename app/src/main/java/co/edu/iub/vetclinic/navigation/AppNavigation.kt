package co.edu.iub.vetclinic.navigation

import android.net.Uri
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import co.edu.iub.vetclinic.ui.viewModel.AppViewModel
import co.edu.iub.vetclinic.ui.state.SessionState
import co.edu.iub.vetclinic.ui.screens.auth.LoginScreen
import co.edu.iub.vetclinic.ui.screens.auth.RecuperarPasswordScreen
import co.edu.iub.vetclinic.ui.screens.auth.RegisterScreen
import co.edu.iub.vetclinic.ui.screens.auth.RestablecerPasswordScreen
import co.edu.iub.vetclinic.ui.screens.calificaciones.CalificacionesScreen
import co.edu.iub.vetclinic.ui.screens.calificaciones.CalificarCitaScreen
import co.edu.iub.vetclinic.ui.screens.citas.AgendarCitaScreen
import co.edu.iub.vetclinic.ui.screens.citas.CitaDetalleScreen
import co.edu.iub.vetclinic.ui.screens.citas.CitasScreen
import co.edu.iub.vetclinic.ui.screens.historial.HistorialDetalleScreen
import co.edu.iub.vetclinic.ui.screens.historial.HistorialScreen
import co.edu.iub.vetclinic.ui.screens.home.HomeScreen
import co.edu.iub.vetclinic.ui.screens.mascotas.MascotaFormScreen
import co.edu.iub.vetclinic.ui.screens.mascotas.MascotasScreen
import co.edu.iub.vetclinic.ui.screens.pagos.FacturaDetalleScreen
import co.edu.iub.vetclinic.ui.screens.pagos.PagosScreen
import co.edu.iub.vetclinic.ui.screens.pagos.WompiScreen
import co.edu.iub.vetclinic.ui.screens.perfil.CambiarPasswordScreen
import co.edu.iub.vetclinic.ui.screens.perfil.PerfilScreen
import co.edu.iub.vetclinic.ui.screens.splash.SplashScreen
import co.edu.iub.vetclinic.ui.theme.VetBackground
import kotlinx.coroutines.delay

private const val SPLASH_ESPERA_MS = 1300L

@Composable
fun AppNavigation(
    resetToken: String? = null,
    onResetTokenConsumido: () -> Unit = {},
    appViewModel: AppViewModel = hiltViewModel()
) {
    val navController = rememberNavController()
    val sessionState by appViewModel.sessionState.collectAsStateWithLifecycle()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val mostrarBarra = currentRoute in Routes.principales

    LaunchedEffect(resetToken) {
        val token = resetToken?.trim().orEmpty()
        if (token.isNotEmpty()) {
            navController.navigate(Routes.restablecerPassword(token)) {
                launchSingleTop = true
            }
            onResetTokenConsumido()
        }
    }

    LaunchedEffect(sessionState, currentRoute) {
        when (sessionState) {
            SessionState.Loading -> Unit
            SessionState.LoggedOut -> {
                val enPantallaProtegida =
                    currentRoute == Routes.SPLASH ||
                        (currentRoute != null && currentRoute !in Routes.autenticacion)
                if (enPantallaProtegida) {
                    if (currentRoute == Routes.SPLASH) delay(SPLASH_ESPERA_MS)
                    val rutaActual = navController.currentBackStackEntry?.destination?.route
                    val sigueProtegida = rutaActual == Routes.SPLASH ||
                        (rutaActual != null && rutaActual !in Routes.autenticacion)
                    if (sigueProtegida) {
                        navController.navigate(Routes.LOGIN) {
                            popUpTo(navController.graph.id) { inclusive = true }
                            launchSingleTop = true
                        }
                    }
                }
            }
            is SessionState.LoggedIn -> {
                val enAutenticacion = currentRoute == Routes.SPLASH ||
                    currentRoute == Routes.LOGIN ||
                    currentRoute == Routes.REGISTER
                if (enAutenticacion) {
                    if (currentRoute == Routes.SPLASH) delay(SPLASH_ESPERA_MS)
                    val rutaActual = navController.currentBackStackEntry?.destination?.route
                    val sigueEnAutenticacion = rutaActual == Routes.SPLASH ||
                        rutaActual == Routes.LOGIN ||
                        rutaActual == Routes.REGISTER
                    if (sigueEnAutenticacion) {
                        navController.navigate(Routes.HOME) {
                            popUpTo(navController.graph.id) { inclusive = true }
                            launchSingleTop = true
                        }
                    }
                }
            }
        }
    }

    fun irAPestana(route: String) {
        navController.navigate(route) {
            popUpTo(Routes.HOME) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    Scaffold(
        containerColor = VetBackground,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        bottomBar = {
            if (mostrarBarra) {
                VetBottomBar(
                    currentRoute = currentRoute,
                    onNavigate = ::irAPestana
                )
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Routes.SPLASH,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Routes.SPLASH) {
                SplashScreen()
            }

            composable(Routes.LOGIN) {
                LoginScreen(
                    onGoRegister = { navController.navigate(Routes.REGISTER) },
                    onForgotPassword = { navController.navigate(Routes.RECUPERAR_PASSWORD) }
                )
            }

            composable(Routes.REGISTER) {
                RegisterScreen(
                    onBack = { navController.popBackStack() }
                )
            }

            composable(Routes.RECUPERAR_PASSWORD) {
                RecuperarPasswordScreen(
                    onBack = { navController.popBackStack() },
                    onTengoCodigo = { navController.navigate(Routes.restablecerPassword()) }
                )
            }

            composable(
                route = Routes.RESTABLECER_PASSWORD,
                arguments = listOf(
                    navArgument("token") {
                        type = NavType.StringType
                        defaultValue = ""
                    }
                )
            ) { entry ->
                RestablecerPasswordScreen(
                    tokenInicial = entry.arguments?.getString("token").orEmpty(),
                    onBack = { navController.popBackStack() },
                    onVolverLogin = {
                        navController.navigate(Routes.LOGIN) {
                            popUpTo(navController.graph.id) { inclusive = true }
                            launchSingleTop = true
                        }
                    }
                )
            }

            composable(Routes.HOME) {
                HomeScreen(
                    onAgendarCita = { navController.navigate(Routes.AGENDAR) },
                    onVerCita = { id -> navController.navigate(Routes.citaDetalle(id)) },
                    onVerMascotas = { irAPestana(Routes.MASCOTAS) },
                    onVerPagos = { irAPestana(Routes.PAGOS) },
                    onVerCitas = { irAPestana(Routes.CITAS) }
                )
            }

            composable(Routes.CITAS) {
                CitasScreen(
                    onAgendarCita = { navController.navigate(Routes.AGENDAR) },
                    onVerCita = { id -> navController.navigate(Routes.citaDetalle(id)) }
                )
            }

            composable(
                route = Routes.CITA_DETALLE,
                arguments = listOf(navArgument("id") { type = NavType.IntType })
            ) {
                CitaDetalleScreen(
                    onBack = { navController.popBackStack() },
                    onCalificar = { idCita ->
                        navController.navigate(Routes.calificarCita(idCita))
                    },
                    onVerHistorial = { idMascota ->
                        navController.navigate(Routes.historial(idMascota))
                    }
                )
            }

            composable(Routes.AGENDAR) {
                AgendarCitaScreen(
                    onBack = { navController.popBackStack() },
                    onCreada = { navController.popBackStack() },
                    onAgregarMascota = { navController.navigate(Routes.mascotaForm()) }
                )
            }

            composable(Routes.MASCOTAS) {
                MascotasScreen(
                    onAgregarMascota = { navController.navigate(Routes.mascotaForm()) },
                    onEditarMascota = { id -> navController.navigate(Routes.mascotaForm(id)) },
                    onVerHistorial = { id -> navController.navigate(Routes.historial(id)) }
                )
            }

            composable(
                route = Routes.MASCOTA_FORM,
                arguments = listOf(
                    navArgument("mascotaId") {
                        type = NavType.IntType
                        defaultValue = 0
                    }
                )
            ) {
                MascotaFormScreen(
                    onBack = { navController.popBackStack() },
                    onGuardado = { navController.popBackStack() }
                )
            }

            composable(Routes.PAGOS) {
                PagosScreen(
                    onVerFactura = { id -> navController.navigate(Routes.facturaDetalle(id)) }
                )
            }

            composable(
                route = Routes.FACTURA_DETALLE,
                arguments = listOf(navArgument("id") { type = NavType.IntType })
            ) {
                FacturaDetalleScreen(
                    onBack = { navController.popBackStack() },
                    onIrAWompi = { url, referencia ->
                        navController.navigate(Routes.wompi(url, referencia))
                    }
                )
            }

            composable(
                route = Routes.WOMPI,
                arguments = listOf(
                    navArgument("url") { type = NavType.StringType },
                    navArgument("referencia") { type = NavType.StringType }
                )
            ) { entry ->
                val url = Uri.decode(entry.arguments?.getString("url").orEmpty()).orEmpty()
                val referencia = Uri.decode(entry.arguments?.getString("referencia").orEmpty()).orEmpty()
                WompiScreen(
                    url = url,
                    referencia = referencia,
                    onBack = { navController.popBackStack() },
                    onVolverPagos = {
                        val volvio = navController.popBackStack(Routes.PAGOS, inclusive = false)
                        if (!volvio) {
                            navController.navigate(Routes.PAGOS) {
                                popUpTo(Routes.HOME) { inclusive = false }
                                launchSingleTop = true
                            }
                        }
                    }
                )
            }

            composable(Routes.PERFIL) {
                PerfilScreen(
                    onVerCalificaciones = { navController.navigate(Routes.CALIFICACIONES) },
                    onCambiarPassword = { navController.navigate(Routes.CAMBIAR_PASSWORD) }
                )
            }

            composable(Routes.CAMBIAR_PASSWORD) {
                CambiarPasswordScreen(
                    onBack = { navController.popBackStack() }
                )
            }

            composable(
                route = Routes.CALIFICACIONES
            ) {
                CalificacionesScreen(
                    onBack = { navController.popBackStack() }
                )
            }

            composable(
                route = Routes.CALIFICAR_CITA,
                arguments = listOf(navArgument("idCita") { type = NavType.IntType })
            ) {
                CalificarCitaScreen(
                    onBack = { navController.popBackStack() },
                    onGuardado = { navController.popBackStack() }
                )
            }

            composable(
                route = Routes.HISTORIAL,
                arguments = listOf(navArgument("mascotaId") { type = NavType.IntType })
            ) { entry ->
                val idMascota = entry.arguments?.getInt("mascotaId") ?: 0
                HistorialScreen(
                    onBack = { navController.popBackStack() },
                    onVerDetalle = { idHistorial ->
                        navController.navigate(Routes.historialDetalle(idMascota, idHistorial))
                    }
                )
            }

            composable(
                route = Routes.HISTORIAL_DETALLE,
                arguments = listOf(
                    navArgument("mascotaId") { type = NavType.IntType },
                    navArgument("idHistorial") { type = NavType.IntType }
                )
            ) {
                HistorialDetalleScreen(
                    onBack = { navController.popBackStack() }
                )
            }
        }
    }
}
