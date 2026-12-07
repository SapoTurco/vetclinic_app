package co.edu.iub.vetclinic.data.remote

import co.edu.iub.vetclinic.data.remote.request.WompiCheckoutRequestDto
import co.edu.iub.vetclinic.data.remote.request.WompiVerificarRequestDto
import co.edu.iub.vetclinic.data.remote.response.WompiCheckoutResponseDto
import co.edu.iub.vetclinic.data.remote.response.WompiVerificacionResponseDto
import retrofit2.http.Body
import retrofit2.http.POST

interface PagoApi {

    @POST("pagos/checkout")
    suspend fun crearCheckout(@Body request: WompiCheckoutRequestDto): WompiCheckoutResponseDto

    @POST("pagos/wompi/verificar")
    suspend fun verificarPago(@Body request: WompiVerificarRequestDto): WompiVerificacionResponseDto
}
