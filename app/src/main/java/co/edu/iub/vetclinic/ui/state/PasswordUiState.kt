package co.edu.iub.vetclinic.ui.state

data class CambiarPasswordUiState(
    val passwordActual: String = "",
    val nuevaPassword: String = "",
    val confirmPassword: String = "",
    val passwordVisible: Boolean = false,
    val loading: Boolean = false,
    val passwordActualError: String? = null,
    val nuevaPasswordError: String? = null,
    val confirmPasswordError: String? = null,
    val error: String? = null,
    val guardado: Boolean = false
)

data class RecuperarPasswordUiState(
    val correo: String = "",
    val loading: Boolean = false,
    val correoError: String? = null,
    val error: String? = null,
    val mensaje: String? = null,
    val enviado: Boolean = false
)

data class RestablecerPasswordUiState(
    val token: String = "",
    val password: String = "",
    val confirmPassword: String = "",
    val passwordVisible: Boolean = false,
    val loading: Boolean = false,
    val tokenError: String? = null,
    val passwordError: String? = null,
    val confirmPasswordError: String? = null,
    val error: String? = null,
    val restablecida: Boolean = false
)
