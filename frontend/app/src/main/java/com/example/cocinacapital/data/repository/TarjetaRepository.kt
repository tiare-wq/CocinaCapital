package com.example.cocinacapital.data.repository

import com.example.cocinacapital.api.client.UsuarioClient
import com.example.cocinacapital.api.request.UsuarioDto
import com.example.cocinacapital.data.model.Tarjeta

@kotlin.time.ExperimentalTime
class TarjetaRepository() {

    // AGREGAR TARJETA
    suspend fun agregarTarjeta(tarjeta: Tarjeta, token: String): UsuarioDto {
        return UsuarioClient.api.agregarTarjeta("Bearer $token", tarjeta)
    }

    // ELIMINAR TARJETA
    suspend fun eliminarTarjeta(nroTarjeta: String, token: String): UsuarioDto {
        return UsuarioClient.api.eliminarTarjeta("Bearer $token", nroTarjeta)
    }
}