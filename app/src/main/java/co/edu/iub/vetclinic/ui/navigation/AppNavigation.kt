package co.edu.iub.vetclinic.ui.navigation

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
import co.edu.iub.vetclinic.ui.screens.auth.RegisterScreen
import co.edu.iub.vetclinic.ui.screens.citas.AgendarCitaScreen
import co.edu.iub.vetclinic.ui.screens.citas.CitaDetalleScreen
import co.edu.iub.vetclinic.ui.screens.citas.CitasScreen
import co.edu.iub.vetclinic.ui.screens.home.HomeScreen
import co.edu.iub.vetclinic.ui.screens.mascotas.MascotaFormScreen
import co.edu.iub.vetclinic.ui.screens.mascotas.MascotasScreen
import co.edu.iub.vetclinic.ui.screens.pagos.FacturaDetalleScreen
import co.edu.iub.vetclinic.ui.screens.pagos.PagosScreen
import co.edu.iub.vetclinic.ui.screens.pagos.WompiScreen
import co.edu.iub.vetclinic.ui.screens.perfil.PerfilScreen
import co.edu.iub.vetclinic.ui.screens.splash.SplashScreen
import co.edu.iub.vetclinic.ui.theme.VetBackground

@Composable
fun AppNavigation(
    appViewModel: AppViewModel = hiltViewModel()
) {
    val navController = rememberNavController()
    val sessionState by appViewModel.sessionState.collectAsStateWithLifecycle()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val mostrarBarra = currentRoute in Routes.principales

    LaunchedEffect(sessionState, currentRoute) {
        when (sessionState) {
            SessionState.Loading -> Unit
            SessionState.LoggedOut -> {
                val enPantallaProtegida =
                    currentRoute == Routes.SPLASH ||
                        (currentRoute != null && currentRoute !in Routes.autenticacion)
                if (enPantallaProtegida) {
                    navController.navigate(Routes.LOGIN) {
                        popUpTo(navController.graph.id) { inclusive = true }
                        launchSingleTop = true
                    }
                }
            }
            is SessionState.LoggedIn -> {
                val enAutenticacion = currentRoute == Routes.SPLASH ||
                    currentRoute == Routes.LOGIN ||
                    currentRoute == Routes.REGISTER
                if (enAutenticacion) {
                    navController.navigate(Routes.HOME) {
                        popUpTo(navController.graph.id) { inclusive = true }
                        launchSingleTop = true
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
                    onGoRegister = { navController.navigate(Routes.REGISTER) }
                )
            }

            composable(Routes.REGISTER) {
                RegisterScreen(
                    onBack = { navController.popBackStack() }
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
                    onBack = { navController.popBackStack() }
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
                    onEditarMascota = { id -> navController.navigate(Routes.mascotaForm(id)) }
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
                PerfilScreen()
            }
        }
    }
}
