package com.example.cocinacapital.data.repository
import com.example.cocinacapital.network.*
class TicketsRepository {
 suspend fun canjearPromocion(token: String, promocionId: Long): TicketDto = RetrofitClient.tickets.canjear("Bearer $token", TicketRequest(promocionId))
 suspend fun obtenerTickets(token: String): List<TicketDto> = RetrofitClient.tickets.misTickets("Bearer $token")
}
