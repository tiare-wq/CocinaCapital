package com.example.cocinacapital.ui.pages.ventas.promocion
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.cocinacapital.data.model.*
import com.example.cocinacapital.exceptions.ResourceNotFoundException
import com.example.cocinacapital.ui.EstadoUsuario
import com.example.cocinacapital.ui.PantallaSegunEstado
import com.example.cocinacapital.ui.pages.tickets.TicketUiState
@Composable
fun PromocionRoute(user: User?, ubicacion: Ubicacion?, estado: EstadoUsuario, promocionID: Long, onCanjearPromocion: suspend (Long, Promocion) -> Boolean, ticketUiState: TicketUiState, onTicketClick: () -> Unit, onBackClick: () -> Unit, onLoginClick: () -> Unit) {
 val promocionViewModel: PromocionViewModel = viewModel()
 val promocionUiState by promocionViewModel.promocionUiState.collectAsStateWithLifecycle()
 val promocion = promocionViewModel.obtenerPromocion(promocionID) ?: throw ResourceNotFoundException("No se encuentra la promoción solicitada.")
 val distancia = if (ubicacion != null) promocionViewModel.calcularDistancia(ubicacion, promocion.local.ubicacion) else null
 val active = promocionViewModel.isActive(promocion)
 PantallaSegunEstado(estado = estado, pantallaPublica = { PromocionScreenPublico(promocion, distancia, onLoginClick, onBackClick) }, pantallaPrivada = {
  PromocionScreenPrivado(user = requireNotNull(user), promocion = promocion, distancia = distancia, onCanjear = onCanjearPromocion, active = active, onTicketClick = onTicketClick, onBackClick = onBackClick, isLoading = ticketUiState.isLoading, error = ticketUiState.error, tieneTicket = ticketUiState.tickets.any { it.promocionId == promocionID && it.usuarioId == user?.usuarioID })
 })
}
