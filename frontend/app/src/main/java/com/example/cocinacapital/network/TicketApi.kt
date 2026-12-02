package com.example.cocinacapital.network
import retrofit2.http.*
interface TicketApi {
 @POST("api/tickets/canjear")
 suspend fun canjear(@Header("Authorization") token: String, @Body request: TicketRequest): TicketDto
 @GET("api/tickets/mis-tickets")
 suspend fun misTickets(@Header("Authorization") token: String): List<TicketDto>
}
