package cl.duoc.gestionprobadores.grupo9.repository.remote

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

// Singleton que configura Retrofit apuntando al backend Spring Boot local
object RetrofitInstance {

    // 10.0.2.2 es la dirección especial con la que el emulador Android llega al localhost de tu PC
    private const val BASE_URL = "http://10.0.2.2:8080/"

    val api: ApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ApiService::class.java)
    }
}