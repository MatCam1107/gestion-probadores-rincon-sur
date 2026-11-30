package cl.duoc.gestionprobadores.grupo9.repository.remote

import cl.duoc.gestionprobadores.grupo9.repository.models.Incidencia
import cl.duoc.gestionprobadores.grupo9.repository.models.Probador
import cl.duoc.gestionprobadores.grupo9.repository.models.UsoProbador
import cl.duoc.gestionprobadores.grupo9.repository.models.Usuario
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.HTTP
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

// Cuerpo JSON para autenticar contra POST /api/usuarios/login
data class LoginRequest(
    val email: String,
    val contrasena: String
)

// Interfaz que define los endpoints REST de tu backend Spring Boot
interface ApiService {

    // --- Probadores ---
    @GET("api/probadores")
    suspend fun obtenerProbadores(
        @Query("sucursal") sucursal: String? = null
    ): List<Probador>

    @GET("api/probadores/{id}")
    suspend fun obtenerProbador(@Path("id") id: Int): Probador

    @PUT("api/probadores/{id}")
    suspend fun actualizarProbador(
        @Path("id") id: Int,
        @Body probador: Probador
    ): Probador

    // --- Incidencias ---
    @GET("api/incidencias")
    suspend fun obtenerIncidencias(): List<Incidencia>

    @POST("api/incidencias")
    suspend fun crearIncidencia(@Body incidencia: Incidencia): Incidencia

    @PUT("api/incidencias/{id}")
    suspend fun actualizarIncidencia(
        @Path("id") id: Int,
        @Body incidencia: Incidencia
    ): Incidencia

    @DELETE("api/incidencias/{id}")
    suspend fun eliminarIncidencia(@Path("id") id: Int): Response<Unit>

    // --- Historial de usos ---
    @GET("api/usos")
    suspend fun obtenerUsos(): List<UsoProbador>

    @POST("api/usos")
    suspend fun crearUso(@Body uso: UsoProbador): UsoProbador

    @HTTP(method = "DELETE", path = "api/usos/probadores", hasBody = true)
    suspend fun eliminarUsosDeProbadores(@Body probadorIds: List<Int>): Response<Unit>

    // --- Usuarios y Login ---
    @GET("api/usuarios")
    suspend fun obtenerUsuarios(): List<Usuario>

    @POST("api/usuarios")
    suspend fun crearUsuario(@Body usuario: Usuario): Usuario

    @PUT("api/usuarios/{id}")
    suspend fun actualizarUsuario(
        @Path("id") id: Int,
        @Body usuario: Usuario
    ): Usuario

    @DELETE("api/usuarios/{id}")
    suspend fun eliminarUsuario(@Path("id") id: Int): Response<Unit>

    @POST("api/usuarios/login")
    suspend fun login(@Body request: LoginRequest): Usuario
}