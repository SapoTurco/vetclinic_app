package co.edu.iub.vetclinic.ui.state

import co.edu.iub.vetclinic.domain.model.TipoDocumento

data class LoginUiState(
    val correo: String = "",
    val password: String = "",
    val passwordVisible: Boolean = false,
    val loading: Boolean = false,
    val correoError: String? = null,
    val passwordError: String? = null,
    val error: String? = null
)

data class RegisterUiState(
    val tipoDocumento: TipoDocumento = TipoDocumento.CC,
    val numeroDocumento: String = "",
    val primerNombre: String = "",
    val segundoNombre: String = "",
    val primerApellido: String = "",
    val segundoApellido: String = "",
    val telefono: String = "",
    val direccion: String = "",
    val email: String = "",
    val password: String = "",
    val confirmPassword: String = "",
    val passwordVisible: Boolean = false,
    val loading: Boolean = false,
    val numeroDocumentoError: String? = null,
    val primerNombreError: String? = null,
    val primerApellidoError: String? = null,
    val telefonoError: String? = null,
    val emailError: String? = null,
    val passwordError: String? = null,
    val confirmPasswordError: String? = null,
    val error: String? = null
)
