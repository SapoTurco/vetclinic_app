package co.edu.iub.vetclinic.data.remote

import co.edu.iub.vetclinic.data.remote.request.MascotaRequestDto
import co.edu.iub.vetclinic.data.remote.response.MascotaResponseDto
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

interface MascotaApi {

    @GET("mascotas/mis-mascotas")
    suspend fun misMascotas(): List<MascotaResponseDto>

    @GET("mascotas/{id}")
    suspend fun mascota(@Path("id") id: Int): MascotaResponseDto

    @POST("mascotas")
    suspend fun crearMascota(@Body request: MascotaRequestDto): MascotaResponseDto

    @PUT("mascotas/{id}")
    suspend fun actualizarMascota(
        @Path("id") id: Int,
        @Body request: MascotaRequestDto
    ): MascotaResponseDto
}
