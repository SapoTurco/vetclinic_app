package co.edu.iub.vetclinic.data.remote

import co.edu.iub.vetclinic.data.remote.request.CalificacionRequestDto
import co.edu.iub.vetclinic.data.remote.response.CalificacionResponseDto
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path

interface CalificacionApi {

    @GET("calificaciones/cliente/{idCliente}")
    suspend fun calificacionesCliente(@Path("idCliente") idCliente: Int): List<CalificacionResponseDto>

    @POST("calificaciones")
    suspend fun registrarCalificacion(@Body request: CalificacionRequestDto): CalificacionResponseDto
}
