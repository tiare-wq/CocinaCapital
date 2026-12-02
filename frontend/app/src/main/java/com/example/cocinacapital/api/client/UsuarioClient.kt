package com.example.cocinacapital.api.client

import com.example.cocinacapital.api.ServicioExternoApiUser
import com.google.gson.GsonBuilder
import kotlinx.datetime.LocalDate
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object UsuarioClient {

    private const val BASE_URL = "https://98.84.176.190/"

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