package co.edu.iub.vetclinic.util

import android.net.Uri
import co.edu.iub.vetclinic.domain.model.WompiCheckout

const val WOMPI_REDIRECT_URL = "https://veterinaria-cprk.onrender.com/"

fun buildWompiCheckoutUrl(checkout: WompiCheckout): String {
    val params = listOf(
        "public-key" to checkout.llavePublica,
        "currency" to checkout.moneda,
        "amount-in-cents" to checkout.montoCentavos.toString(),
        "reference" to checkout.referencia,
        "signature:integrity" to checkout.firmaIntegridad,
        "redirect-url" to WOMPI_REDIRECT_URL,
        "customer-email" to checkout.correoCliente
    )
    val query = params.joinToString("&") { (key, value) -> "$key=${Uri.encode(value)}" }
    return "https://checkout.wompi.co/p/?$query"
}
