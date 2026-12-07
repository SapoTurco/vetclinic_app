package co.edu.iub.vetclinic.data.remote

import co.edu.iub.vetclinic.data.remote.response.HistorialResponseDto
import retrofit2.http.GET
import retrofit2.http.Path

interface HistorialApi {

    @GET("historial/mascota/{idMascota}")
    suspend fun historial(@Path("idMascota") idMascota: Int): List<HistorialResponseDto>
}
