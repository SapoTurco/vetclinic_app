package co.edu.iub.vetclinic.navigation

import android.net.Uri

object Routes {
    const val SPLASH = "splash"
    const val LOGIN = "login"
    const val REGISTER = "register"
    const val RECUPERAR_PASSWORD = "recuperarPassword"
    const val RESTABLECER_PASSWORD = "restablecerPassword?token={token}"

    const val HOME = "home"
    const val CITAS = "citas"
    const val MASCOTAS = "mascotas"
    const val PAGOS = "pagos"
    const val PERFIL = "perfil"
    const val CAMBIAR_PASSWORD = "cambiarPassword"

    const val CITA_DETALLE = "cita/{id}"
    const val AGENDAR = "agendar"
    const val MASCOTA_FORM = "mascotaForm?mascotaId={mascotaId}"
    const val FACTURA_DETALLE = "factura/{id}"
    const val WOMPI = "wompi?url={url}&referencia={referencia}"
    const val HISTORIAL = "historial/{mascotaId}"
    const val HISTORIAL_DETALLE = "historial/{mascotaId}/detalle/{idHistorial}"
    const val CALIFICACIONES = "calificaciones"
    const val CALIFICAR_CITA = "calificar/{idCita}"

    fun citaDetalle(id: Int) = "cita/$id"
    fun mascotaForm(id: Int? = null) = "mascotaForm?mascotaId=${id ?: 0}"
    fun facturaDetalle(id: Int) = "factura/$id"
    fun historial(idMascota: Int) = "historial/$idMascota"
    fun historialDetalle(idMascota: Int, idHistorial: Int) =
        "historial/$idMascota/detalle/$idHistorial"
    fun calificarCita(idCita: Int) = "calificar/$idCita"
    fun restablecerPassword(token: String = "") =
        if (token.isBlank()) "restablecerPassword" else "restablecerPassword?token=${Uri.encode(token)}"
    fun wompi(url: String, referencia: String) =
        "wompi?url=${Uri.encode(url)}&referencia=${Uri.encode(referencia)}"

    val principales = setOf(HOME, CITAS, MASCOTAS, PAGOS, PERFIL)
    val autenticacion = setOf(
        SPLASH,
        LOGIN,
        REGISTER,
        RECUPERAR_PASSWORD,
        RESTABLECER_PASSWORD
    )
}
