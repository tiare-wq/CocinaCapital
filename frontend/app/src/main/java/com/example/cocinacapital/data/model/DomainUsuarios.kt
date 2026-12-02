package com.example.cocinacapital.data.model

import com.google.gson.annotations.SerializedName

data class User(
    var email: String,
    var name: String,
    var password: String? = null,
    var foto: String? = "",
    val preferencias: MutableList<Preferencia> = mutableListOf(),
    val tarjetas: MutableList<Tarjeta> = mutableListOf(),
    var ubicacionID: Long? = null,

    @SerializedName("usuarioID")
    val usuarioID: Long? = null
)

data class Preferencia(
    val tipoPreferencia: TipoPreferencia,
    val listaPreferencias: List<String>
)