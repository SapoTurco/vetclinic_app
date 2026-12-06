package co.edu.iub.vetclinic.domain.repository

import co.edu.iub.vetclinic.domain.model.WompiCheckout
import co.edu.iub.vetclinic.domain.model.WompiVerificacion

interface PagoRepository {
    suspend fun crearCheckout(idFactura: Int): Result<WompiCheckout>
    suspend fun verificar(referencia: String, idTransaccionWompi: String?): Result<WompiVerificacion>
}
