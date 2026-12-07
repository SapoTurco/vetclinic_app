package co.edu.iub.vetclinic.data.remote

import co.edu.iub.vetclinic.data.remote.request.CitaRequestDto
import co.edu.iub.vetclinic.data.remote.response.CitaResponseDto
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path

interface CitaApi {

    @GET("citas/mis-citas")
    suspend fun misCitas(): List<CitaResponseDto>

    @GET("citas/{id}")
    suspend fun cita(@Path("id") id: Int): CitaResponseDto

    @GET("citas/disponibilidad/{fecha}")
    suspend fun disponibilidad(@Path("fecha") fecha: String): List<CitaResponseDto>

    @POST("citas")
    suspend fun crearCita(@Body request: CitaRequestDto): CitaResponseDto

    @POST("citas/{id}/cancelar")
    suspend fun cancelarCita(@Path("id") id: Int)
}
