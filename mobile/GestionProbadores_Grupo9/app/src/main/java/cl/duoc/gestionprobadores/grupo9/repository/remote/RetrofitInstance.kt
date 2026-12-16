package cl.duoc.gestionprobadores.grupo9.repository.remote

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

// Con adb reverse activo, 127.0.0.1:8080 llega al backend del PC.
object RetrofitInstance {

    private const val BASE_URL = "http://127.0.0.1:8080/"

    val api: ApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ApiService::class.java)
    }
}