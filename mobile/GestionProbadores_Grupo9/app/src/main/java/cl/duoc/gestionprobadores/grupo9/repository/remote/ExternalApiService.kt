package cl.duoc.gestionprobadores.grupo9.repository.remote

import retrofit2.http.GET

data class PublicacionExterna(
    val userId: Int,
    val id: Int,
    val title: String,
    val body: String
)

interface ExternalApiService {

    @GET("posts")
    suspend fun obtenerPublicaciones(): List<PublicacionExterna>
}