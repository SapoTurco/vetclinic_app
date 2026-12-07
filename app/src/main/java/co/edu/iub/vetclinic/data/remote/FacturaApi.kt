package co.edu.iub.vetclinic.data.remote

import co.edu.iub.vetclinic.data.remote.response.FacturaResponseDto
import retrofit2.http.GET
import retrofit2.http.Path

interface FacturaApi {

    @GET("facturas/mis-facturas")
    suspend fun misFacturas(): List<FacturaResponseDto>

    @GET("facturas/{id}")
    suspend fun factura(@Path("id") id: Int): FacturaResponseDto
}
