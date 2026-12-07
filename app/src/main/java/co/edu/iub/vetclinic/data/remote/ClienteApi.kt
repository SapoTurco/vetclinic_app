package co.edu.iub.vetclinic.data.remote

import co.edu.iub.vetclinic.data.remote.response.ClienteResponseDto
import retrofit2.http.GET

interface ClienteApi {

    @GET("clientes/me")
    suspend fun miPerfil(): ClienteResponseDto
}
