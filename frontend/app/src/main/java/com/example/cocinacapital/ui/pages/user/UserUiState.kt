package com.example.cocinacapital.ui.pages.user

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.cocinacapital.api.request.UsuarioDto
import com.example.cocinacapital.api.request.UsuarioLogin
import com.example.cocinacapital.api.response.AuthResponse
import com.example.cocinacapital.data.AppContainer
import com.example.cocinacapital.data.model.Preferencia
import com.example.cocinacapital.data.model.Tarjeta
import com.example.cocinacapital.data.model.User
import com.example.cocinacapital.ui.EstadoUsuario
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.String
import kotlin.time.ExperimentalTime

data class UserUiState(
    val user: User? = null,
    val token: String = "",
    val isLoading: Boolean = false,
    val error: String? = null
) {
    val estado: EstadoUsuario get() =
        if (user != null && token.isNotBlank()) {
            EstadoUsuario.Autenticado(user)
        } else {
            EstadoUsuario.NoAutenticado
        }
}

class UserViewModel: ViewModel() {
    private val _uiState = MutableStateFlow(
        UserUiState()
    )
    val userUiState: StateFlow<UserUiState> = _uiState.asStateFlow()
    val authRepository = AppContainer.authRepository
    val preferenciasRepository = AppContainer.preferenciaRepository

    @OptIn(ExperimentalTime::class)
    val tarjetaRepository = AppContainer.tarjetaRepository
    val preguntas = preferenciasRepository.obtenerPreguntas()

    //Establecer usuario
    fun iniciarSesion(email: String, password: String
    ) {
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isLoading = true
                )
            }
            try {
                val request = UsuarioLogin(email, password)
                val result: AuthResponse = authRepository.login(request)
                val nuevoUser: User = toEntity(result.usuarioDto)
                _uiState.update {
                    it.copy(
                        user = nuevoUser,
                        token = result.token
                    )
                }

                nuevoUser.preferencias.forEach {
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        error = e.message
                    )
                }
            } finally {
                _uiState.update {
                    it.copy(
                        isLoading = false
                    )
                }
            }
        }
    }
    fun registrarse(user: User
    ) {
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isLoading = true
                )
            }
            try {
                Log.d("REGISTER", "2. Enviando petición")
                val result: AuthResponse = authRepository.register(toDto(user))
                Log.d("REGISTER", "3. Respuesta recibida: $result")
                val nuevoUser = toEntity(result.usuarioDto)
                _uiState.update {
                    it.copy(
                        user = nuevoUser,
                        token = result.token
                    )
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        error = e.message
                    )
                }
            } finally {
                _uiState.update {
                    it.copy(
                        isLoading = false
                    )
                }
            }
        }
    }

    // Actualizar usuario
    fun actualizarUsuario(user: User) {
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isLoading = true
                )
            }
            try {
                val updateUser = authRepository.actualizarUsuario(userUiState.value.token, toUpdateDto(user))
                val entity = toEntity(updateUser)
                _uiState.update {
                    it.copy(
                        user = entity
                    )
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        error = e.message
                    )
                }
            } finally {
                _uiState.update {
                    it.copy(
                        isLoading = false
                    )
                }
            }
        }
    }

    // Cerrar sesión
    fun cerrarSesion() {
        _uiState.update {
            it.copy(
                user = null,
                token = ""
            )
        }
    }

    // TARTJETA
    @OptIn(ExperimentalTime::class)
    suspend fun agregarTarjeta(tarjeta: Tarjeta): Boolean {
        var state = true
        _uiState.update {
            it.copy(
                isLoading = true
            )
        }
        try {
            val result = tarjetaRepository.agregarTarjeta(tarjeta, _uiState.value.token)
            _uiState.update{
                it.copy(
                    user = toEntity(result)
                )
            }
        } catch (e: Exception) {
            _uiState.update {
                it.copy(
                    error = e.message
                )
            }
            state = false
        } finally {
            _uiState.update {
                it.copy(
                    isLoading = false
                )
            }
        }
        return state
    }

    @OptIn(ExperimentalTime::class)
    suspend fun eliminarTarjeta(nroTarjeta: String): Boolean {
        _uiState.update {
            it.copy(isLoading = true, error = null)
        }

        return try {
            val result = tarjetaRepository.eliminarTarjeta(
                nroTarjeta,
                _uiState.value.token
            )

            _uiState.update {
                it.copy(user = toEntity(result))
            }

            true
        } catch (e: kotlinx.coroutines.CancellationException) {
            throw e
        } catch (e: Exception) {
            _uiState.update {
                it.copy(error = e.message ?: "No se pudo eliminar la tarjeta")
            }

            false
        } finally {
            _uiState.update {
                it.copy(isLoading = false)
            }
        }
    }

    // Mapppers

    private fun toDto(entity: User): UsuarioDto {
        return UsuarioDto(
            email = entity.email,
            nombre = entity.name,
            hashPassword = entity.password,
            urlFoto = entity.foto?:"",
            preferenciasInicial = entity.preferencias.toMutableList()?:mutableListOf(),
            tarjetas = entity.tarjetas.toMutableList()?:mutableListOf(),
            ubicacionID = entity.ubicacionID?:0
        )
    }

    private fun toUpdateDto(entity: User): UsuarioDto {
        return UsuarioDto(
            email = entity.email,
            nombre = entity.name,
            hashPassword = entity.password,
            urlFoto = entity.foto?:"",
            preferenciasInicial = entity.preferencias.toMutableList()?:mutableListOf(),
            ubicacionID = entity.ubicacionID?:0
        )
    }

    private fun toEntity(usuario: UsuarioDto): User {
        return User(
            email = usuario.email,
            name = usuario.nombre,
            password = usuario.hashPassword,
            foto = usuario.urlFoto?:"",
            preferencias = usuario.preferencias.toMutableList()?:mutableListOf(),
            tarjetas = usuario.tarjetas.toMutableList()?:mutableListOf(),
            ubicacionID = usuario.ubicacionID?:0
        )
    }
}