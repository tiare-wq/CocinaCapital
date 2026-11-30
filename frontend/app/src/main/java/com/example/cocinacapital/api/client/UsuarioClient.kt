
package com.example.cocinacapital.api.client

import com.example.cocinacapital.api.ServicioExternoApiUser
import com.google.gson.GsonBuilder
import kotlinx.datetime.LocalDate
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object UsuarioClient {

    private const val BASE_URL = "http://10.0.2.2:8081/"

    private val gson = GsonBuilder()
        .registerTypeAdapter(
            LocalDate::class.java,
            KotlinxLocalDateAdapter()
        )
        .create()

    val api: ServicioExternoApiUser by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(
                GsonConverterFactory.create(gson)
            )
            .build()
            .create(ServicioExternoApiUser::class.java)
    }
}
