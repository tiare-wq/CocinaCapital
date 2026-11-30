package com.example.cocinacapital.network

import retrofit2.http.GET
import retrofit2.http.Path

interface ProductoApi {

    @GET("api/productos")
    suspend fun obtenerTodos(): List<ProductoDto>

    @GET("api/productos/{id}")
    suspend fun obtenerPorId(
        @Path("id") id: Long
    ): ProductoDto
}