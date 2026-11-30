package com.example.cocinacapital.network

import retrofit2.http.GET
import retrofit2.http.Path

interface PromocionApi {

    @GET("api/promociones")
    suspend fun obtenerTodas(): List<PromocionDto>

    @GET("api/promociones/activas")
    suspend fun obtenerActivas(): List<PromocionDto>

    @GET("api/promociones/{id}")
    suspend fun obtenerPorId(
        @Path("id") id: Long
    ): PromocionDto
}