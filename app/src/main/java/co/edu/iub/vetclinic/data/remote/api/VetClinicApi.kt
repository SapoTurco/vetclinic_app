package co.edu.iub.vetclinic.data.remote.api

import co.edu.iub.vetclinic.data.remote.dto.AuthResponseDto
import co.edu.iub.vetclinic.data.remote.dto.CalificacionRequestDto
import co.edu.iub.vetclinic.data.remote.dto.CalificacionResponseDto
import co.edu.iub.vetclinic.data.remote.dto.CitaRequestDto
import co.edu.iub.vetclinic.data.remote.dto.CitaResponseDto
import co.edu.iub.vetclinic.data.remote.dto.ClienteResponseDto
import co.edu.iub.vetclinic.data.remote.dto.FacturaResponseDto
import co.edu.iub.vetclinic.data.remote.dto.HistorialResponseDto
import co.edu.iub.vetclinic.data.remote.dto.LoginRequestDto
import co.edu.iub.vetclinic.data.remote.dto.MascotaRequestDto
import co.edu.iub.vetclinic.data.remote.dto.MascotaResponseDto
import co.edu.iub.vetclinic.data.remote.dto.RegisterRequestDto
import co.edu.iub.vetclinic.data.remote.dto.ServicioResponseDto
import co.edu.iub.vetclinic.data.remote.dto.WompiCheckoutRequestDto
import co.edu.iub.vetclinic.data.remote.dto.WompiCheckoutResponseDto
import co.edu.iub.vetclinic.data.remote.dto.WompiVerificacionResponseDto
import co.edu.iub.vetclinic.data.remote.dto.WompiVerificarRequestDto
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

interface VetClinicApi {

    // Auth
    @POST("auth/login")
    suspend fun login(@Body request: LoginRequestDto): AuthResponseDto

    @POST("auth/register")
    suspend fun register(@Body request: RegisterRequestDto): AuthResponseDto

    @POST("auth/logout")
    suspend fun logout()

    // Cliente
    @GET("clientes/me")
    suspend fun miPerfil(): ClienteResponseDto

    // Mascotas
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

    // Servicios
    @GET("servicios")
    suspend fun servicios(): List<ServicioResponseDto>

    // Citas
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

    // Historial
    @GET("historial/mascota/{idMascota}")
    suspend fun historial(@Path("idMascota") idMascota: Int): List<HistorialResponseDto>

    // Facturas
    @GET("facturas/mis-facturas")
    suspend fun misFacturas(): List<FacturaResponseDto>

    @GET("facturas/{id}")
    suspend fun factura(@Path("id") id: Int): FacturaResponseDto

    // Pagos
    @POST("pagos/checkout")
    suspend fun crearCheckout(@Body request: WompiCheckoutRequestDto): WompiCheckoutResponseDto

    @POST("pagos/wompi/verificar")
    suspend fun verificarPago(@Body request: WompiVerificarRequestDto): WompiVerificacionResponseDto

    // Calificaciones
    @GET("calificaciones/cliente/{idCliente}")
    suspend fun calificacionesCliente(@Path("idCliente") idCliente: Int): List<CalificacionResponseDto>

    @POST("calificaciones")
    suspend fun registrarCalificacion(@Body request: CalificacionRequestDto): CalificacionResponseDto
}
