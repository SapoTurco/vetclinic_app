package co.edu.iub.vetclinic.data.remote

import co.edu.iub.vetclinic.data.local.SessionManager
import co.edu.iub.vetclinic.data.remote.response.ErrorResponseDto
import com.google.gson.Gson
import retrofit2.HttpException
import java.io.IOException

class ApiException(
    message: String,
    val code: Int? = null
) : Exception(message)

private val errorGson = Gson()

suspend fun <T> safeApiCall(
    sessionManager: SessionManager,
    block: suspend () -> T
): Result<T> = try {
    Result.success(block())
} catch (error: HttpException) {
    if (error.code() == 401) {
        sessionManager.clear()
    }
    val backendMessage = runCatching {
        error.response()?.errorBody()?.string()?.let { body ->
            errorGson.fromJson(body, ErrorResponseDto::class.java)?.message
        }
    }.getOrNull()

    val message = backendMessage?.takeIf { it.isNotBlank() } ?: when (error.code()) {
        400 -> "La solicitud contiene datos inválidos."
        401 -> "Tu sesión expiró o las credenciales no son correctas."
        403 -> "No tienes permisos para realizar esta acción."
        404 -> "No se encontró la información solicitada."
        409 -> "Ya existe un registro con esos datos."
        500 -> "El servidor presentó un error. Intenta de nuevo."
        else -> "Error de conexión con el servidor (${error.code()})."
    }
    Result.failure(ApiException(message, error.code()))
} catch (error: IOException) {
    Result.failure(
        ApiException("No se pudo conectar con el servidor. Revisa tu conexión a internet.")
    )
} catch (error: kotlinx.coroutines.CancellationException) {
    throw error
} catch (error: Exception) {
    Result.failure(ApiException(error.message ?: "Ocurrió un error inesperado."))
}
