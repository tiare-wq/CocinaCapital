package com.example.cocinacapital.data.repository

import com.example.cocinacapital.data.model.Opcion
import com.example.cocinacapital.data.model.Pregunta
import com.example.cocinacapital.data.model.SubtipoPreferencia
import com.example.cocinacapital.data.model.TipoPreferencia

class PreferenciaRepository {

    private val opcionesComida = SubtipoPreferencia.entries
        .filter { it.tipoPreferencia == TipoPreferencia.CULINARIA }
        .map { culinaria ->
            Opcion(
                culinaria.descr,
                culinaria.name,
                culinaria.alt,
                culinaria.imagen
            )
        }
    private val opcionesPrecio = SubtipoPreferencia.entries
        .filter { it.tipoPreferencia == TipoPreferencia.MONETARIA }
        .map { valores ->
            Opcion(
                valores.descr,
                valores.name,
                "",
                null
            )
        }
    private val opcionesPlanes = SubtipoPreferencia.entries
        .filter { it.tipoPreferencia == TipoPreferencia.EXPERIENCIA }
        .map { experiencia ->
            Opcion(
                experiencia.descr,
                experiencia.name,
                "",
                null
            )
        }

    private val preguntas = listOf(
        Pregunta(
            1,
            "¿Qué comida te gusta?",
            opcionesComida,
            true,
            TipoPreferencia.CULINARIA
        ),
        Pregunta(
            2,
            "¿Cuánto te gustaría gastar por persona?",
            opcionesPrecio,
            false,
            TipoPreferencia.MONETARIA
        ),
        Pregunta(
            3,
            "¿Qué planes tienes hoy?",
            opcionesPlanes,
            false,
            TipoPreferencia.EXPERIENCIA
        )
    )

    fun obtenerPreguntas(): List<Pregunta> {
        return preguntas
    }
}