package com.example.cocinacapital.network

data class PromocionDto(
    val id: Long,
    val localId: Long,
    val productoIds: List<Long>,
    val titulo: String,
    val descripcion: String,
    val descuento: Int,
    val imagen: String,
    val fechaInicio: String,
    val fechaTermino: String,
    val habilitada: Boolean,
    val activa: Boolean,
    val precioOriginal: Double?,
    val precioFinal: Double?
)