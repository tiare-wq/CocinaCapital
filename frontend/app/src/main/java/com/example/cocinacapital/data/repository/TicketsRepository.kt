package com.example.cocinacapital.data.repository

import androidx.compose.runtime.mutableStateListOf
import com.example.cocinacapital.data.model.Promocion

/** Resultado de validar un ticket escaneado. */
sealed interface ResultadoValidacionTicket {
    data class Valido(val usuarioId: Long, val promocionId: Long) : ResultadoValidacionTicket
    data object FormatoInvalido : ResultadoValidacionTicket
    data object TicketInexistente : ResultadoValidacionTicket
    data object YaCanjeado : ResultadoValidacionTicket
}

class TicketsRepository {

    private val tickets = mutableStateListOf<Pair<Long, Promocion>>()
    private val ticketsCanjeados = mutableSetOf<String>()

    fun canjearPromocion(usuarioId: Long, promocion: Promocion): Boolean {
        val existe = tickets.any { it.first == usuarioId && it.second.id == promocion.id }
        if (existe) return false
        tickets.add(usuarioId to promocion)
        return true
    }

    fun obtenerTickets(usuarioId: Long): List<Promocion> = tickets
        .filter { it.first == usuarioId }
        .map { it.second }

    /** Formato QR de demo: COCINACAPITAL:TICKET:<usuarioId>:<promocionId>. */
    fun crearContenidoQr(usuarioId: Long, promocionId: Long): String =
        "COCINACAPITAL:TICKET:$usuarioId:$promocionId"

    /** Valida que el ticket exista en el repositorio y lo marca como usado una sola vez. */
    fun validarYCanjearQr(contenido: String): ResultadoValidacionTicket {
        val partes = contenido.trim().split(":")
        if (partes.size != 4 || partes[0] != "COCINACAPITAL" || partes[1] != "TICKET") {
            return ResultadoValidacionTicket.FormatoInvalido
        }
        val usuarioId = partes[2].toLongOrNull()
            ?: return ResultadoValidacionTicket.FormatoInvalido
        val promocionId = partes[3].toLongOrNull()
            ?: return ResultadoValidacionTicket.FormatoInvalido

        val existe = tickets.any { it.first == usuarioId && it.second.id == promocionId }
        if (!existe) return ResultadoValidacionTicket.TicketInexistente

        val clave = "$usuarioId:$promocionId"
        if (!ticketsCanjeados.add(clave)) return ResultadoValidacionTicket.YaCanjeado

        return ResultadoValidacionTicket.Valido(usuarioId, promocionId)
    }
}
