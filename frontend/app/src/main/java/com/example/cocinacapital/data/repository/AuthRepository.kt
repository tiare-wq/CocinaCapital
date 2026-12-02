package com.example.cocinacapital.data.repository

import android.util.Log
import com.example.cocinacapital.R
import com.example.cocinacapital.api.client.UsuarioClient
import com.example.cocinacapital.api.request.UsuarioDto
import com.example.cocinacapital.api.request.UsuarioLogin
import com.example.cocinacapital.api.response.AuthResponse
import retrofit2.HttpException
import org.json.JSONObject
import com.example.cocinacapital.data.model.Preferencia
import com.example.cocinacapital.data.model.TipoPreferencia
import com.example.cocinacapital.data.model.User


// Anita27.
// MonaTuLisa76.
// Rose2001.
class AuthRepository {
    fun obtenerPreferenciasAlimentacion(user: User): List<Preferencia> {
        return user.preferencias.filter { it.tipoPreferencia == TipoPreferencia.CULINARIA }
    }

    suspend fun login(request: UsuarioLogin): AuthResponse {
        try {
            return UsuarioClient.api.login(request)

        } catch (e: HttpException) {

            val errorBody = e.response()?.errorBody()?.string()

            val mensaje = try {
                JSONObject(errorBody ?: "").optString(
                    "mensaje",
                    "El correo o la contraseña no son correctos"
                )
            } catch (ex: Exception) {
                Log.d("eror", "${e.message}")
                "El correo o la contraseña no son correctos. (${e.code()})"
            }

            throw Exception(mensaje, e)
        }
    }


    suspend fun register(request: UsuarioDto): AuthResponse {
        try {
            return UsuarioClient.api.register(request)
        } catch (e: Exception) {
            throw Exception(e.message)
        }
    }

    suspend fun actualizarUsuario(
        token: String, request: UsuarioDto
    ): UsuarioDto {
        try {
            return UsuarioClient.api.actualizarUsuario("Bearer $token", request)
        } catch (e: Exception) {
            throw Exception(e.message)
        }
    }
}