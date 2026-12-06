package co.edu.iub.vetclinic.domain.usecase

import co.edu.iub.vetclinic.domain.model.WompiCheckout
import co.edu.iub.vetclinic.domain.model.WompiVerificacion
import co.edu.iub.vetclinic.domain.repository.PagoRepository

class CrearCheckoutUseCase(private val repo: PagoRepository) {
    suspend operator fun invoke(idFactura: Int): Result<WompiCheckout> = repo.crearCheckout(idFactura)
}

class VerificarPagoUseCase(private val repo: PagoRepository) {
    suspend operator fun invoke(referencia: String, idTransaccionWompi: String?): Result<WompiVerificacion> =
        repo.verificar(referencia, idTransaccionWompi)
}
