package com.example.cocinacapital.ui.pages.tickets
import android.graphics.Bitmap
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import com.example.cocinacapital.data.AppContainer
import com.example.cocinacapital.network.TicketDto
import com.example.cocinacapital.ui.components.CocinaLayout
import com.google.zxing.BarcodeFormat
import com.google.zxing.qrcode.QRCodeWriter
@Composable
fun MisTicketsScreen(tickets: List<TicketDto>, isLoading: Boolean, error: String?, onReintentar: () -> Unit, onVolver: () -> Unit) {
 CocinaLayout(title = "Mis Tickets", subtitle = "Aquí encontrarás tus promociones canjeadas.") {
  IconButton(onClick = onVolver) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Volver", tint = Color(0xFF1762B8)) }
  if (isLoading) CircularProgressIndicator()
  if (error != null) { Text(error, color = MaterialTheme.colorScheme.error); Button(onClick = onReintentar) { Text("Reintentar") } }
  if (tickets.isEmpty() && !isLoading && error == null) Text("Todavía no tienes promociones canjeadas.", color = Color.Gray)
  tickets.forEach { ticket ->
   val promocion = AppContainer.promocionesRepository.obtenerPromocionPorID(ticket.promocionId)
   Card(modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp), shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = Color.White), elevation = CardDefaults.cardElevation(4.dp)) {
    Column {
     if (promocion != null) Image(painterResource(promocion.imagen), promocion.titulo, Modifier.fillMaxWidth().height(160.dp), contentScale = ContentScale.Crop)
     Column(Modifier.padding(16.dp)) {
      Text(promocion?.titulo ?: "Promoción #${ticket.promocionId}", fontSize = 20.sp, fontWeight = FontWeight.Bold)
      if (promocion != null) {
       Text(promocion.local.nombre, color = Color.Gray)
       Spacer(Modifier.height(8.dp)); Text(promocion.descripcion)
       Spacer(Modifier.height(12.dp)); Text("${promocion.descuento}% de descuento", color = Color(0xFF1762B8), fontWeight = FontWeight.Bold)
      }
      Spacer(Modifier.height(8.dp))
      Text(if (ticket.utilizado) "Ticket utilizado" else "Ticket canjeado", color = if (ticket.utilizado) Color.Gray else Color(0xFF2E7D32), fontWeight = FontWeight.SemiBold)
      if (!ticket.utilizado) {
       val qrBitmap = remember(ticket.codigoQr) {
        val matrix = QRCodeWriter().encode(ticket.codigoQr, BarcodeFormat.QR_CODE, 420, 420)
        Bitmap.createBitmap(420, 420, Bitmap.Config.ARGB_8888).also { bitmap ->
         for (x in 0 until 420) for (y in 0 until 420) bitmap.setPixel(x, y, if (matrix[x,y]) android.graphics.Color.BLACK else android.graphics.Color.WHITE)
        }
       }
       Spacer(Modifier.height(12.dp)); Text("Muestra este código en el local para validar tu ticket", fontSize = 13.sp, color = Color.Gray)
       Image(qrBitmap.asImageBitmap(), "Código QR del ticket", Modifier.fillMaxWidth().height(190.dp))
      }
     }
    }
   }
  }
 }
}
