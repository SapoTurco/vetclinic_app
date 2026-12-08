package co.edu.iub.vetclinic.data.remote

import co.edu.iub.vetclinic.data.remote.request.ClienteContactoRequestDto
import co.edu.iub.vetclinic.data.remote.response.ClienteResponseDto
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.PUT

interface ClienteApi {

    @GET("clientes/me")
    suspend fun miPerfil(): ClienteResponseDto

    @PUT("clientes/me")
    suspend fun actualizarContacto(@Body request: ClienteContactoRequestDto): ClienteResponseDto
}
