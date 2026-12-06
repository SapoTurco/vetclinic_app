package co.edu.iub.vetclinic.domain.usecase

import co.edu.iub.vetclinic.domain.model.Factura
import co.edu.iub.vetclinic.domain.repository.FacturaRepository

class GetMisFacturasUseCase(private val repo: FacturaRepository) {
    suspend operator fun invoke(): Result<List<Factura>> = repo.misFacturas()
}

class GetFacturaUseCase(private val repo: FacturaRepository) {
    suspend operator fun invoke(id: Int): Result<Factura> = repo.factura(id)
}
