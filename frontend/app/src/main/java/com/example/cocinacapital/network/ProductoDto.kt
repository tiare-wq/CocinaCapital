package com.example.cocinacapital.network

data class ProductoDto(
    val id: Long,
    val nombre: String,
    val descr: String,
    val localId: Long,
    val precio: Double,
    val categoria: String,
    val subtipo: String,
    val disponible: Boolean
)