package com.example.cocinacapital.api.response

import com.example.cocinacapital.api.request.UsuarioDto

data class AuthResponse(
    val usuarioDto: UsuarioDto,
    val token: String
) {
   init {
       require(!token.isBlank()) { "El token no puede estar vacío" }
   }
}