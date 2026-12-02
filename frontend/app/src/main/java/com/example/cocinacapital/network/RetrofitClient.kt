package com.example.cocinacapital.network
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
object RetrofitClient {
 private val promocionRetrofit by lazy { Retrofit.Builder().baseUrl("http://10.0.2.2:8082/").addConverterFactory(GsonConverterFactory.create()).build() }
 val promociones: PromocionApi by lazy { promocionRetrofit.create(PromocionApi::class.java) }
 val tickets: TicketApi by lazy { promocionRetrofit.create(TicketApi::class.java) }
 val productos: ProductoApi by lazy { Retrofit.Builder().baseUrl("http://10.0.2.2:8083/").addConverterFactory(GsonConverterFactory.create()).build().create(ProductoApi::class.java) }
}
