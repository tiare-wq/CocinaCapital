package com.example.cocinacapital.data.model

import com.example.cocinacapital.R

enum class SubtipoPreferencia(
    val tipoPreferencia: TipoPreferencia,
    val descr: String,
    val alt: String = "",
    val imagen: Int?
) {
    // CULINARIA
    CHILENA(
        TipoPreferencia.CULINARIA,
        "Comida Chilena",
        "Comida Chilena",
        R.drawable.comida_chilena
    ),
    ITALIANA(
        TipoPreferencia.CULINARIA,
        "Comida Italiana",
        "Comida Italiana",
        R.drawable.comida_italiana
    ),
    JAPONESA(
        TipoPreferencia.CULINARIA,
        "Comida Japonesa",
        "Comida Japonesa",
        R.drawable.comida_japonesa
    ),
    PERUANA(
        TipoPreferencia.CULINARIA,
        "Comida Peruana",
        "Comida Peruana",
        R.drawable.comida_peruana
    ),
    MEXICANA(
        TipoPreferencia.CULINARIA,
        "Comida Mexicana",
        "Comida Mexicana",
        R.drawable.comida_mexicana
    ),
    COMIDA_RAPIDA(
        TipoPreferencia.CULINARIA,
        "Comida Rápida",
        "Comida Rápida",
        R.drawable.comida_rapida
    ),
    CAFETERIA_PASTELERIA(
        TipoPreferencia.CULINARIA,
        "Cafetería y Pastelería",
        "Cafetería y Pastelería",
        R.drawable.cafeteria_pasteleria
    ),
    MARISCOS_PESCADOS(
        TipoPreferencia.CULINARIA,
        "Mariscos y Pescados",
        "Mariscos y Pescados",
        R.drawable.mariscos_pescados
    ),
    INTERNACIONAL(
        TipoPreferencia.CULINARIA,
        "Comida Internacional",
        "Comida Internacional",
        R.drawable.comida_internacional
    ),
    VEGETARIANA(
        TipoPreferencia.CULINARIA,
        "Comida Vegetariana",
        "Comida Vegetariana",
        R.drawable.comida_vegetariana
    ),

    // MONETARIA
    MENOS_5000(
        TipoPreferencia.MONETARIA,
        "Menos de $5.000",
        "",
        null),
    BETWEEN_5000_10000(
        TipoPreferencia.MONETARIA,
        "$5.000 - $10.000",
        "",
        null),
    BETWEEN_10000_15000(
        TipoPreferencia.MONETARIA,
        "$10.000 - $15.000",
        "",
        null),
    BETWEEN_15000_25000(
        TipoPreferencia.MONETARIA,
        "$15.000 - $25.000",
        "", null),
    MAS_25000(
        TipoPreferencia.MONETARIA,
        "Más de $25.000", "",
        null),
    INDEFINIDO(
        TipoPreferencia.MONETARIA,
        "Sin límite definido",
        "",
        null),

    // EXPERIENCIA
    SALIDA_AMIGOS(
        TipoPreferencia.EXPERIENCIA,
        "Una salida con amigos",
        "",
        null),
    CITA(
        TipoPreferencia.EXPERIENCIA,
        "Una cita romántica",
        "",
        null),
    FAMILIAR(
        TipoPreferencia.EXPERIENCIA,
        "Una salida familiar",
        "",
        null),
    ALGO_RAPIDO(
        TipoPreferencia.EXPERIENCIA,
        "Comer algo rápido",
        "",
        null),
    CAFE(
        TipoPreferencia.EXPERIENCIA,
        "Tomar un café y conversar",
        "",
        null),
    OCASION_ESPECIAL(
        TipoPreferencia.EXPERIENCIA,
        "Celebrar una ocasión especial",
        "",
        null),
    DESCUBRIR(
        TipoPreferencia.EXPERIENCIA,
        "Descubrir un lugar nuevo",
        "",
        null),
    COMER_SOLO(
        TipoPreferencia.EXPERIENCIA,
        "Comer solo/sola tranquilamente",
        "",
        null)
}

enum class TipoPreferencia {
    CULINARIA,
    MONETARIA,
    EXPERIENCIA
}

data class Pregunta(
    val id: Long,
    val statement: String,
    val options: List<Opcion>,
    val withImages: Boolean,
    val tipoPreferencia: TipoPreferencia
)

data class Opcion(
    val answer: String,
    val enumName: String,
    val description: String? = null,
    val image: Int? = null
)