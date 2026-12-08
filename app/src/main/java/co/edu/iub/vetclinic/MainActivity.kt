package co.edu.iub.vetclinic

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import co.edu.iub.vetclinic.navigation.AppNavigation
import co.edu.iub.vetclinic.ui.theme.VetClinicTheme
import co.edu.iub.vetclinic.util.tokenRecuperacionDesde
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.MutableStateFlow

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    private val tokenRecuperacion = MutableStateFlow<String?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        tokenRecuperacion.value = tokenRecuperacionDesde(intent?.data)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
        )
        setContent {
            VetClinicTheme {
                val token by tokenRecuperacion.collectAsState()
                AppNavigation(
                    resetToken = token,
                    onResetTokenConsumido = { tokenRecuperacion.value = null }
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        tokenRecuperacion.value = tokenRecuperacionDesde(intent.data)
    }
}
