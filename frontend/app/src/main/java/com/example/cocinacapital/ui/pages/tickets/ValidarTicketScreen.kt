package com.example.cocinacapital.ui.pages.tickets
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
@Composable
fun ValidarTicketScreen(onVolver: () -> Unit) {
 Column(Modifier.fillMaxSize().padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
  Text("Validar ticket", style = MaterialTheme.typography.headlineMedium)
  Text("La validación de tickets estará disponible para personal autorizado en una próxima etapa.")
  Button(onClick = onVolver) { Text("Volver") }
 }
}
