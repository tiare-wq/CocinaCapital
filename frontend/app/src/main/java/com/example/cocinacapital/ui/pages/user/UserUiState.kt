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
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.time.ExperimentalTime

data class UserUiState(
    val user: User? = null,
    val token: String = "",
    val isLoading: Boolean = false,
    val error: String? = null
) {
    val estado: EstadoUsuario
        get() =
            if (user != null && token.isNotBlank()) {
                EstadoUsuario.Autenticado(user)
            } else {
                EstadoUsuario.NoAutenticado
            }
}

class UserViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(UserUiState())

    val userUiState: StateFlow<UserUiState> =
        _uiState.asStateFlow()

    val authRepository = AppContainer.authRepository
    val preferenciasRepository = AppContainer.preferenciaRepository

    @OptIn(ExperimentalTime::class)
    val tarjetaRepository = AppContainer.tarjetaRepository

    val preguntas = preferenciasRepository.obtenerPreguntas()

    // Iniciar sesión
    fun iniciarSesion(email: String, password: String) {
        viewModelScope.launch {

            _uiState.update {
                it.copy(isLoading = true, error = null)
            }

            try {
                val request = UsuarioLogin(email, password)

                val result: AuthResponse =
                    authRepository.login(request)

                val nuevoUser = toEntity(result.usuarioDto)

                Log.d(
                    "PRUEBA_API",
                    "Usuario autenticado ID: ${nuevoUser.usuarioID}"
                )

                _uiState.update {
                    it.copy(
                        user = nuevoUser,
                        token = result.token
                    )
                }

            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(error = e.message)
                }
            } finally {
                _uiState.update {
                    it.copy(isLoading = false)
                }
            }
        }
    }

    // Registrar usuario
    fun registrarse(user: User) {
        viewModelScope.launch {

            _uiState.update {
                it.copy(isLoading = true, error = null)
            }

            try {
                val result: AuthResponse =
                    authRepository.register(toDto(user))

                val nuevoUser = toEntity(result.usuarioDto)

                _uiState.update {
                    it.copy(
                        user = nuevoUser,
                        token = result.token
                    )
                }

            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(error = e.message)
                }
            } finally {
                _uiState.update {
                    it.copy(isLoading = false)
                }
            }
        }
    }

    // Actualizar usuario
    fun actualizarUsuario(user: User) {
        viewModelScope.launch {

            _uiState.update {
                it.copy(isLoading = true, error = null)
            }

            try {
                val updateUser = authRepository.actualizarUsuario(
                    userUiState.value.token,
                    toUpdateDto(user)
                )

                val entity = toEntity(updateUser)

                _uiState.update {
                    it.copy(user = entity)
                }

            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(error = e.message)
                }
            } finally {
                _uiState.update {
                    it.copy(isLoading = false)
                }
            }
        }
    }

    // Cerrar sesión
    fun cerrarSesion() {
        _uiState.update {
            it.copy(
                user = null,
                token = "",
                error = null
            )
        }
    }

    // Agregar tarjeta
    @OptIn(ExperimentalTime::class)
    suspend fun agregarTarjeta(tarjeta: Tarjeta): Boolean {

        _uiState.update {
            it.copy(isLoading = true, error = null)
        }

        return try {
            val result = tarjetaRepository.agregarTarjeta(
                tarjeta,
                _uiState.value.token
            )

            _uiState.update {
                it.copy(user = toEntity(result))
            }

            true

        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            _uiState.update {
                it.copy(error = e.message)
            }

            false

        } finally {
            _uiState.update {
                it.copy(isLoading = false)
            }
        }
    }

    // Eliminar tarjeta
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

        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            _uiState.update {
                it.copy(
                    error = e.message
                        ?: "No se pudo eliminar la tarjeta"
                )
            }

            false

        } finally {
            _uiState.update {
                it.copy(isLoading = false)
            }
        }
    }

    // Mappers

    private fun toDto(entity: User): UsuarioDto {
        return UsuarioDto(
            email = entity.email,
            nombre = entity.name,
            hashPassword = entity.password,
            urlFoto = entity.foto ?: "",
            preferenciasInicial = entity.preferencias.toList(),
            tarjetas = entity.tarjetas.toList(),
            ubicacionID = entity.ubicacionID?.takeIf { it > 0 }
        )
    }

    private fun toUpdateDto(entity: User): UsuarioDto {
        return UsuarioDto(
            email = entity.email,
            nombre = entity.name,
            urlFoto = entity.foto ?: "",
            preferenciasInicial = entity.preferencias.toList(),
            ubicacionID = entity.ubicacionID?.takeIf { it > 0 },
            usuarioID = entity.usuarioID
        )
    }

    private fun toEntity(usuario: UsuarioDto): User {
        return User(
            email = usuario.email,
            name = usuario.nombre,
            password = usuario.hashPassword,
            foto = usuario.urlFoto ?: "",
            preferencias = usuario.preferencias.toMutableList(),
            tarjetas = usuario.tarjetas.toMutableList(),
            ubicacionID = usuario.ubicacionID ?: 0,
            usuarioID = usuario.usuarioID
        )
    }
}