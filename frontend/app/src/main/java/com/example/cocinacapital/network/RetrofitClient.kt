package com.example.cocinacapital.network

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RetrofitClient {

 private const val BASE_URL = "https://98.84.176.190/"

 private val retrofit by lazy {
  Retrofit.Builder()
   .baseUrl(BASE_URL)
   .addConverterFactory(GsonConverterFactory.create())
   .build()
 }

 val promociones: PromocionApi by lazy {
  retrofit.create(PromocionApi::class.java)
 }

 val tickets: TicketApi by lazy {
  retrofit.create(TicketApi::class.java)
 }

 val productos: ProductoApi by lazy {
  retrofit.create(ProductoApi::class.java)
 }
}