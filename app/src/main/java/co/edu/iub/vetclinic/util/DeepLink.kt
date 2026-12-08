package co.edu.iub.vetclinic.util

import android.net.Uri

const val APP_LINK_HOST = "vetclinicbaq.vercel.app"
const val APP_LINK_PATH = "/reset-password"
const val DEEP_LINK_SCHEME = "vetclinic"

/**
 * Obtiene el token de recuperación desde un enlace web (App Link) o desde
 * el esquema propio de la app. Devuelve null si el enlace no es de recuperación.
 */
fun tokenRecuperacionDesde(uri: Uri?): String? {
    val data = uri ?: return null
    val porEsquema = data.scheme == DEEP_LINK_SCHEME &&
        (data.host == "reset-password" || data.path?.startsWith(APP_LINK_PATH) == true)
    val porAppLink = data.scheme == "https" &&
        data.host == APP_LINK_HOST &&
        data.path?.startsWith(APP_LINK_PATH) == true
    if (!porEsquema && !porAppLink) return null
    return data.getQueryParameter("token")?.trim()?.takeIf { it.isNotEmpty() }
}
