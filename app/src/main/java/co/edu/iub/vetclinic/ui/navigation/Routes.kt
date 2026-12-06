package co.edu.iub.vetclinic.ui.navigation

import android.net.Uri

object Routes {
    const val SPLASH = "splash"
    const val LOGIN = "login"
    const val REGISTER = "register"

    const val HOME = "home"
    const val CITAS = "citas"
    const val MASCOTAS = "mascotas"
    const val PAGOS = "pagos"
    const val PERFIL = "perfil"

    const val CITA_DETALLE = "cita/{id}"
    const val AGENDAR = "agendar"
    const val MASCOTA_FORM = "mascotaForm?mascotaId={mascotaId}"
    const val FACTURA_DETALLE = "factura/{id}"
    const val WOMPI = "wompi?url={url}&referencia={referencia}"

    fun citaDetalle(id: Int) = "cita/$id"
    fun mascotaForm(id: Int? = null) = "mascotaForm?mascotaId=${id ?: 0}"
    fun facturaDetalle(id: Int) = "factura/$id"
    fun wompi(url: String, referencia: String) =
        "wompi?url=${Uri.encode(url)}&referencia=${Uri.encode(referencia)}"

    val principales = setOf(HOME, CITAS, MASCOTAS, PAGOS, PERFIL)
    val autenticacion = setOf(SPLASH, LOGIN, REGISTER)
}
