package co.edu.iub.vetclinic.domain.repository

import co.edu.iub.vetclinic.domain.model.Factura

interface FacturaRepository {
    suspend fun misFacturas(): Result<List<Factura>>
    suspend fun factura(id: Int): Result<Factura>
}
