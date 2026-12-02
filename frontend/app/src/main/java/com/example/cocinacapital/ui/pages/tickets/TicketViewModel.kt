package com.example.cocinacapital.ui.pages.tickets
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.cocinacapital.data.AppContainer
import com.example.cocinacapital.data.model.Promocion
import com.example.cocinacapital.network.TicketDto
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*
import retrofit2.HttpException

data class TicketUiState(val tickets: List<TicketDto> = emptyList(), val isLoading: Boolean = false, val error: String? = null)
class TicketViewModel : ViewModel() {
 private val _uiState = MutableStateFlow(TicketUiState())
 val ticketUiState = _uiState.asStateFlow()
 private val repository = AppContainer.ticketRepository
 private var token: String? = null
 private var usuarioId: Long? = null
 private var job: Job? = null
 fun sincronizarSesion(id: Long?, jwt: String?) {
  if (usuarioId == id && token == jwt) return
  job?.cancel()
  usuarioId = id
  token = jwt
  _uiState.value = TicketUiState()
  cargarTickets()
 }
 private fun mensaje(e: Exception): String = when ((e as? HttpException)?.code()) {
  401, 403 -> "Sesión no autorizada. Inicia sesión nuevamente."
  400 -> "La promoción no está disponible."
  404 -> "No se encontró la promoción."
  409 -> "Ya tienes un ticket para esta promoción."
  else -> "No se pudo conectar con el servicio de tickets. Intenta nuevamente."
 }
 fun cargarTickets() {
  val jwt = token?.takeIf { it.isNotBlank() } ?: return
  val id = usuarioId ?: return
  if (id <= 0 || job?.isActive == true) return
  job = viewModelScope.launch {
   _uiState.update { it.copy(isLoading = true, error = null) }
   try {
    val tickets = repository.obtenerTickets(jwt).filter { it.usuarioId == id }
    _uiState.value = TicketUiState(tickets)
   } catch (e: CancellationException) { throw e }
   catch (e: Exception) { _uiState.update { it.copy(isLoading = false, error = mensaje(e)) } }
  }
 }
 suspend fun canjearPromocion(id: Long, promocion: Promocion): Boolean {
  val jwt = token?.takeIf { it.isNotBlank() } ?: return false
  if (id != usuarioId || id <= 0 || _uiState.value.isLoading) return false
  _uiState.update { it.copy(isLoading = true, error = null) }
  try {
   val ticket = repository.canjearPromocion(jwt, promocion.id)
   if (token != jwt || usuarioId != id || ticket.usuarioId != id) return false
   _uiState.update { it.copy(tickets = listOf(ticket) + it.tickets.filter { t -> t.id != ticket.id }) }
   return true
  } catch (e: CancellationException) { throw e }
  catch (e: Exception) {
   if (token == jwt && usuarioId == id) _uiState.update { it.copy(error = mensaje(e)) }
   return false
  } finally {
   if (token == jwt && usuarioId == id) _uiState.update { it.copy(isLoading = false) }
  }
 }
}
