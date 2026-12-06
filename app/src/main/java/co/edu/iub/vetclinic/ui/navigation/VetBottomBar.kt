package co.edu.iub.vetclinic.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Payment
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import co.edu.iub.vetclinic.ui.theme.VetPrimary
import co.edu.iub.vetclinic.ui.theme.VetPrimarySoft
import co.edu.iub.vetclinic.ui.theme.VetSecondary
import co.edu.iub.vetclinic.ui.theme.VetSurface

private data class BottomItem(
    val route: String,
    val label: String,
    val icon: ImageVector
)

private val items = listOf(
    BottomItem(Routes.HOME, "Inicio", Icons.Filled.Home),
    BottomItem(Routes.CITAS, "Citas", Icons.Filled.CalendarMonth),
    BottomItem(Routes.MASCOTAS, "Mascotas", Icons.Filled.Pets),
    BottomItem(Routes.PAGOS, "Pagos", Icons.Filled.Payment),
    BottomItem(Routes.PERFIL, "Perfil", Icons.Filled.Person)
)

@Composable
fun VetBottomBar(
    currentRoute: String?,
    onNavigate: (String) -> Unit
) {
    NavigationBar(
        containerColor = VetSurface,
        tonalElevation = 6.dp
    ) {
        items.forEach { item ->
            NavigationBarItem(
                selected = currentRoute == item.route,
                onClick = { onNavigate(item.route) },
                icon = {
                    Icon(
                        imageVector = item.icon,
                        contentDescription = item.label
                    )
                },
                label = {
                    Text(
                        text = item.label,
                        style = androidx.compose.material3.MaterialTheme.typography.labelSmall
                    )
                },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = VetPrimary,
                    selectedTextColor = VetPrimary,
                    indicatorColor = VetPrimarySoft,
                    unselectedIconColor = VetSecondary,
                    unselectedTextColor = VetSecondary
                )
            )
        }
    }
}
