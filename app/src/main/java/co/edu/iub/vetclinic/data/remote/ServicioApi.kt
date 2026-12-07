package co.edu.iub.vetclinic.data.remote

import co.edu.iub.vetclinic.data.remote.response.ServicioResponseDto
import retrofit2.http.GET

interface ServicioApi {

    @GET("servicios")
    suspend fun servicios(): List<ServicioResponseDto>
}
