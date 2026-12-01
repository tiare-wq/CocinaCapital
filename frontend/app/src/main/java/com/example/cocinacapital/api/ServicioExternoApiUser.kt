package com.example.cocinacapital.api

import com.example.cocinacapital.api.request.UsuarioDto
import com.example.cocinacapital.api.request.UsuarioLogin
import com.example.cocinacapital.api.response.AuthResponse
import com.example.cocinacapital.data.model.Tarjeta
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

interface ServicioExternoApiUser {

    @POST("/api/v1/auth/login")
    suspend fun login(@Body request: UsuarioLogin): AuthResponse

    @POST("/api/v1/auth/register")
    suspend fun register(@Body request: UsuarioDto): AuthResponse

    @PUT("/api/v1/usuario/update")
    suspend fun actualizarUsuario(
        @Header("Authorization") token: String,
        @Body request: UsuarioDto): UsuarioDto

    // TARJETA
    @POST("/api/v1/tarjeta")
    suspend fun agregarTarjeta(
        @Header("Authorization") token: String,
        @Body request: Tarjeta
    )
    : UsuarioDto

    @DELETE("/api/v1/tarjeta/{nroTarjeta}")
    suspend fun eliminarTarjeta(
        @Header("Authorization") token: String,
        @Path("nroTarjeta") nroTarjeta: String
    ): UsuarioDto
}