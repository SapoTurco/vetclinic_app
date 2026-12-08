package co.edu.iub.vetclinic.data.remote

import co.edu.iub.vetclinic.data.remote.request.CambiarPasswordRequestDto
import co.edu.iub.vetclinic.data.remote.request.LoginRequestDto
import co.edu.iub.vetclinic.data.remote.request.RegisterRequestDto
import co.edu.iub.vetclinic.data.remote.request.RestablecerPasswordRequestDto
import co.edu.iub.vetclinic.data.remote.request.SolicitarRecuperacionRequestDto
import co.edu.iub.vetclinic.data.remote.response.AuthResponseDto
import co.edu.iub.vetclinic.data.remote.response.MensajeResponseDto
import retrofit2.http.Body
import retrofit2.http.POST
import retrofit2.http.Query

interface AuthApi {

    @POST("auth/login")
    suspend fun login(@Body request: LoginRequestDto): AuthResponseDto

    @POST("auth/register")
    suspend fun register(@Body request: RegisterRequestDto): AuthResponseDto

    @POST("auth/logout")
    suspend fun logout()

    @POST("auth/cambiar-password")
    suspend fun cambiarPassword(@Body request: CambiarPasswordRequestDto)

    @POST("auth/solicitar-recuperacion")
    suspend fun solicitarRecuperacion(
        @Body request: SolicitarRecuperacionRequestDto
    ): MensajeResponseDto

    @POST("auth/reset-password")
    suspend fun restablecerPassword(
        @Query("token") token: String,
        @Body request: RestablecerPasswordRequestDto
    )
}
