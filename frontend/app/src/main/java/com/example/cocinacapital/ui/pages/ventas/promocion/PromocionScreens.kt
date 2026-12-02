package com.example.cocinacapital.ui.pages.ventas.promocion

import androidx.compose.runtime.*
import kotlinx.coroutines.launch
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ArrowBack
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.filled.ConfirmationNumber
import androidx.compose.material3.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.cocinacapital.data.model.Promocion
import com.example.cocinacapital.data.model.User
import com.example.cocinacapital.ui.theme.AppColors
import com.example.cocinacapital.ui.theme.AppColors.TextoFavoritos
import com.example.cocinacapital.ui.theme.AppColors.TextoSecundarioFavoritos
import java.text.NumberFormat
import java.util.Locale

private fun formatearPrecio(precio: Double?): String {
    if (precio == null) return "No disponible"

    return NumberFormat
        .getCurrencyInstance(Locale("es", "CL"))
        .apply {
            maximumFractionDigits = 0
            minimumFractionDigits = 0
        }
        .format(precio)
}

@Composable
fun PromocionScreenPublico(
    promocion: Promocion,
    distancia: Double?,
    onLoginClick: () -> Unit,
    onBackClick: () -> Unit
) {
    DetallePromocion(
        promocion = promocion,
        distancia = distancia,
        onBackClick = onBackClick
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    horizontal = 35.dp,
                    vertical = 65.dp
                ),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = Icons.Filled.ConfirmationNumber,
                contentDescription = null,
                tint = Color(0xFFD7E3ED),
                modifier = Modifier.size(65.dp)
            )

            Spacer(Modifier.height(18.dp))

            Text(
                text = "Inicia sesión para canjear tu ticket",
                color = TextoFavoritos,
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(Modifier.height(7.dp))

            Text(
                text = "Accede a tu cuenta para obtener tus tickets de descuento.",
                color = TextoSecundarioFavoritos,
                fontSize = 13.sp,
                lineHeight = 19.sp,
                textAlign = TextAlign.Center
            )

            Spacer(Modifier.height(20.dp))

            Button(
                onClick = onLoginClick,
                colors = ButtonDefaults.buttonColors(
                    containerColor = AppColors.AzulFavoritos
                ),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Iniciar sesión")
            }
        }
    }
}

@Composable
fun PromocionScreenPrivado(
    user: User,
    distancia: Double?,
    promocion: Promocion,
    onCanjear: suspend (Long, Promocion) -> Boolean,
    isLoading: Boolean,
    error: String?,
    tieneTicket: Boolean,
    active: Boolean,
    onTicketClick: () -> Unit,
    onBackClick: () -> Unit
) {
    val scope = rememberCoroutineScope()
    DetallePromocion(
        promocion = promocion,
        distancia = distancia,
        onBackClick = onBackClick
    ) {
        Button(
            onClick = {
                if (tieneTicket) onTicketClick()
                else user.usuarioID?.let { id ->
                    scope.launch { if (onCanjear(id, promocion)) onTicketClick() }
                }
            },
            enabled = !isLoading && (tieneTicket || (active && (user.usuarioID ?: 0L) > 0L)),
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = AppColors.Primary,
                disabledContainerColor = AppColors.Disabled,
                disabledContentColor = AppColors.DisabledText
            )
        ) {
            Text(
                text = when {
                    isLoading -> "Cargando..."
                    tieneTicket -> "Ver mi ticket"
                    !active -> "Promoción no disponible"
                    (user.usuarioID ?: 0L) <= 0L -> "Usuario sin ID válido"
                    else -> "Canjear promoción"
                },
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp
            )
        }
        if (error != null) Text(error, color = MaterialTheme.colorScheme.error)
    }
}

@Composable
private fun DetallePromocion(
    promocion: Promocion,
    distancia: Double?,
    onBackClick: () -> Unit,
    contenidoFinal: @Composable () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AppColors.Background)
            .verticalScroll(rememberScrollState())
    ) {

        // ENCABEZADO
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(AppColors.SurfaceBlue)
                .padding(22.dp)
        ) {
            IconButton(onClick = onBackClick) {
                Icon(
                    imageVector = Icons.Outlined.ArrowBack,
                    contentDescription = "Volver",
                    tint = AppColors.TextPrimary
                )
            }

            Spacer(Modifier.height(12.dp))

            Text(
                text = "Detalle de promoción",
                fontSize = 27.sp,
                fontWeight = FontWeight.ExtraBold,
                color = AppColors.TextPrimary
            )

            Spacer(Modifier.height(8.dp))

            Text(
                text = "Descubre los beneficios disponibles",
                fontSize = 14.sp,
                color = AppColors.TextSecondary
            )
        }

        // TARJETA PRINCIPAL
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(22.dp),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(
                containerColor = AppColors.Surface
            ),
            elevation = CardDefaults.cardElevation(4.dp)
        ) {
            Column {

                // IMAGEN
                Image(
                    painter = painterResource(promocion.imagen),
                    contentDescription = promocion.titulo,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(220.dp),
                    contentScale = ContentScale.Crop
                )

                Column(
                    modifier = Modifier.padding(20.dp)
                ) {

                    // RESTAURANTE
                    Text(
                        text = promocion.local.nombre,
                        fontSize = 14.sp,
                        color = AppColors.Primary,
                        fontWeight = FontWeight.SemiBold
                    )

                    Spacer(Modifier.height(8.dp))

                    // TITULO
                    Text(
                        text = promocion.titulo,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        color = AppColors.TextPrimary
                    )

                    Spacer(Modifier.height(16.dp))

                    // DESCRIPCION
                    Text(
                        text = "Descripción",
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        color = AppColors.TextPrimary
                    )

                    Spacer(Modifier.height(8.dp))

                    Text(
                        text = promocion.descripcion,
                        fontSize = 14.sp,
                        color = AppColors.TextSecondary,
                        lineHeight = 22.sp
                    )

                    Spacer(Modifier.height(20.dp))

                    // PRODUCTOS Y PRECIOS
                    ProductosYPrecios(promocion)

                    // DISTANCIA
                    if (distancia != null) {
                        Spacer(Modifier.height(12.dp))

                        Row(
                            verticalAlignment =
                                Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector =
                                    Icons.Outlined.LocationOn,
                                contentDescription = null,
                                tint = AppColors.Primary,
                                modifier = Modifier.size(20.dp)
                            )

                            Spacer(Modifier.width(6.dp))

                            Text(
                                text = "$distancia km de distancia",
                                fontSize = 13.sp,
                                color = AppColors.TextSecondary
                            )
                        }
                    }

                    Spacer(Modifier.height(24.dp))

                    contenidoFinal()
                }
            }
        }
    }
}

@Composable
private fun ProductosYPrecios(
    promocion: Promocion
) {

    Text(
        text = "Productos incluidos",
        fontSize = 17.sp,
        fontWeight = FontWeight.Bold,
        color = AppColors.TextPrimary
    )

    Spacer(Modifier.height(12.dp))

    if (promocion.productos.isEmpty()) {
        Text(
            text = "Productos no disponibles",
            fontSize = 14.sp,
            color = AppColors.TextSecondary
        )
    } else {
        promocion.productos.forEach { producto ->

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = producto.nombre,
                    modifier = Modifier.weight(1f),
                    fontSize = 14.sp,
                    color = AppColors.TextPrimary
                )

                Spacer(Modifier.width(8.dp))

                Text(
                    text = formatearPrecio(producto.precio),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = AppColors.TextPrimary
                )
            }

            Spacer(Modifier.height(10.dp))
        }
    }

    Spacer(Modifier.height(8.dp))

    HorizontalDivider()

    Spacer(Modifier.height(16.dp))

    // PRECIO ORIGINAL
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "Precio original",
            fontSize = 15.sp,
            color = AppColors.TextSecondary
        )

        Text(
            text = formatearPrecio(promocion.precioOriginal),
            fontSize = 17.sp,
            color = AppColors.TextSecondary,
            textDecoration = if (promocion.precioOriginal != null)
                TextDecoration.LineThrough
            else
                TextDecoration.None
        )
    }

    Spacer(Modifier.height(10.dp))

    // DESCUENTO
    Text(
        text = "${promocion.descuento}% de descuento",
        fontSize = 20.sp,
        fontWeight = FontWeight.Bold,
        color = AppColors.Primary
    )

    Spacer(Modifier.height(12.dp))

    // PRECIO FINAL ENTREGADO POR EL BACKEND
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "Precio final",
            fontSize = 17.sp,
            fontWeight = FontWeight.Bold,
            color = AppColors.TextPrimary
        )

        Text(
            text = formatearPrecio(promocion.precioFinal),
            fontSize = 26.sp,
            fontWeight = FontWeight.ExtraBold,
            color = AppColors.Primary
        )
    }
}
