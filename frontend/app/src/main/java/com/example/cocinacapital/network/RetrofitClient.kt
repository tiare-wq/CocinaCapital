package com.example.cocinacapital.network

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RetrofitClient {

    val promociones: PromocionApi by lazy {
        Retrofit.Builder()
            .baseUrl("http://10.0.2.2:8082/")
            .addConverterFactory(
                GsonConverterFactory.create()
            )
            .build()
            .create(PromocionApi::class.java)
    }

    val productos: ProductoApi by lazy {
        Retrofit.Builder()
            .baseUrl("http://10.0.2.2:8083/")
            .addConverterFactory(
                GsonConverterFactory.create()
            )
            .build()
            .create(ProductoApi::class.java)
    }
}