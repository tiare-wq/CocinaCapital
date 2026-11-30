package com.example.cocinacapital.api.request

data class UsuarioLogin(
    val email: String,
    val password: String
) {
    init {
        require(!email.isBlank()) { "El correo es obligatorio" }
        require(!password.isBlank()) { "La contraseña es obligatoria" }
        require(password.length >= 4) { "La contraseña debe tener al menos 4 caracteres" }
    }
}