package com.example.cocinacapital.ui.pages.tickets

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.cocinacapital.data.AppContainer
import com.example.cocinacapital.data.repository.ResultadoValidacionTicket
import com.example.cocinacapital.ui.components.QrTicketScanner
import com.example.cocinacapital.ui.theme.AppColors

/** Pantalla para personal del local: escanea y valida un ticket de un solo uso. */
@Composable
fun ValidarTicketScreen(onVolver: () -> Unit) {
    var resultado by remember { mutableStateOf<ResultadoValidacionTicket?>(null) }

    Column(
        modifier = Modifier.fillMaxSize().background(AppColors.FondoCapital).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text("Validar ticket", style = MaterialTheme.typography.headlineMedium)
        Text("Apunta la cámara al código QR del cliente para comprobar si el ticket está vigente y no se ha utilizado.")

        if (resultado == null) {
            QrTicketScanner(
                onQrScanned = { contenido ->
                    resultado = AppContainer.ticketRepository.validarYCanjearQr(contenido)
                },
                modifier = Modifier.fillMaxWidth()
            )
        }

        resultado?.let { validacion ->
            val (titulo, detalle, color) = when (validacion) {
                is ResultadoValidacionTicket.Valido -> {
                    val promo = AppContainer.promocionesRepository.obtenerPromocionPorID(validacion.promocionId)
                    Triple("¡Ticket válido!", "Promoción: ${promo?.titulo ?: "#${validacion.promocionId}"}. Usuario: ${validacion.usuarioId}. El ticket quedó marcado como utilizado.", Color(0xFFE5F4E8))
                }
                ResultadoValidacionTicket.FormatoInvalido -> Triple("QR no reconocido", "El código no corresponde al formato de tickets de CocinaCapital.", Color(0xFFFFE9E7))
                ResultadoValidacionTicket.TicketInexistente -> Triple("Ticket no encontrado", "No existe un ticket emitido con esos datos.", Color(0xFFFFE9E7))
                ResultadoValidacionTicket.YaCanjeado -> Triple("Ticket ya utilizado", "Este ticket ya fue validado anteriormente y no puede volver a canjearse.", Color(0xFFFFE9E7))
            }
            Card(colors = CardDefaults.cardColors(containerColor = color), shape = RoundedCornerShape(16.dp)) {
                Column(Modifier.fillMaxWidth().padding(16.dp)) {
                    Text(titulo, style = MaterialTheme.typography.titleLarge)
                    Spacer(Modifier.height(6.dp))
                    Text(detalle)
                }
            }
            Button(onClick = { resultado = null }, modifier = Modifier.fillMaxWidth()) {
                Text("Escanear otro ticket")
            }
        }

        Spacer(Modifier.weight(1f))
        Button(onClick = onVolver, modifier = Modifier.fillMaxWidth()) {
            Text("Volver")
        }
    }
}
