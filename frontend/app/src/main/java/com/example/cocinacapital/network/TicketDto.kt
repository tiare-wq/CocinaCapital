package com.example.cocinacapital.network

data class TicketRequest(val promocionId: Long)
data class TicketDto(val id: Long, val usuarioId: Long, val promocionId: Long, val codigoQr: String, val fechaCanje: String, val fechaValidacion: String?, val utilizado: Boolean)
