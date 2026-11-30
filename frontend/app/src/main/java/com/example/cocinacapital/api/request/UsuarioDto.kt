package com.example.cocinacapital.api.request

import com.example.cocinacapital.data.model.Preferencia
import com.example.cocinacapital.data.model.Tarjeta

data class UsuarioDto(
    val email: String,
    val nombre: String,
    val hashPassword: String,
    val urlFoto: String? = null,
    val preferencias: List<Preferencia> = emptyList(),
    val tarjetas: List<Tarjeta> = emptyList(),
    val ubicacionID: Long? = null
) {
    init {
        require(email.isNotBlank()) {
            "El email es obligatorio y no puede estar vacío"
        }

        require(email.matches(Regex("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$"))) {
            "Debe ingresar un email con formato válido"
        }

        require(nombre.isNotBlank() && nombre.length in 2..100) {
            "El nombre debe tener entre 2 y 100 caracteres"
        }

        require(hashPassword.length in 8..100) {
            "La contraseña debe tener entre 8 y 100 caracteres"
        }

        require(urlFoto == null || urlFoto.length <= 500) {
            "La URL de la foto no puede superar los 500 caracteres"
        }

        require(preferencias.size <= 3) {
            "No puede tener más de 3 tipos de preferencias"
        }

        require(ubicacionID == null || ubicacionID > 0) {
            "El ID de ubicación debe ser un número positivo"
        }
    }
}