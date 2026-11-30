package com.example.cocinacapital.ui.pages.tarjeta

import androidx.lifecycle.ViewModel
import com.example.cocinacapital.api.request.UsuarioDto
import com.example.cocinacapital.data.AppContainer
import com.example.cocinacapital.data.model.Tarjeta
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlin.time.ExperimentalTime

data class TarjetaUiState(
    val isLoading: Boolean = false,
    val error: String? = null
)

@OptIn(ExperimentalTime::class)
class TarjetaViewModel: ViewModel() {
    private val _uiState = MutableStateFlow(TarjetaUiState())
    val tarjetaUiState: StateFlow<TarjetaUiState> = _uiState.asStateFlow()
    val tarjetaRepository = AppContainer.tarjetaRepository

    suspend fun agregarTarjeta(tarjeta: Tarjeta, token: String): UsuarioDto {
        return tarjetaRepository.agregarTarjeta(tarjeta, token)
    }
    suspend fun eliminarTarjeta(nroTarjeta: String, token: String): UsuarioDto {
        return tarjetaRepository.eliminarTarjeta(nroTarjeta, token)
    }
}