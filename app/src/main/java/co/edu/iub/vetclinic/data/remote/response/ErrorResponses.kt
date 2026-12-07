package co.edu.iub.vetclinic.data.remote.response

data class ErrorResponseDto(
    val status: Int?,
    val error: String?,
    val message: String?,
    val path: String?,
    val timestamp: String?
)
