
package com.example.cocinacapital.api.client

import com.google.gson.TypeAdapter
import com.google.gson.stream.JsonReader
import com.google.gson.stream.JsonToken
import com.google.gson.stream.JsonWriter
import com.google.gson.JsonSyntaxException
import kotlinx.datetime.LocalDate

class KotlinxLocalDateAdapter : TypeAdapter<LocalDate>() {

    override fun write(out: JsonWriter, value: LocalDate?) {
        if (value == null) {
            out.nullValue()
        } else {
            out.value(value.toString())
        }
    }

    override fun read(input: JsonReader): LocalDate? {
        return when (input.peek()) {
            JsonToken.NULL -> {
                input.nextNull()
                null
            }

            JsonToken.STRING -> {
                try {
                    LocalDate.parse(input.nextString())
                } catch (e: IllegalArgumentException) {
                    throw JsonSyntaxException(
                        "Fecha inválida para LocalDate", e
                    )
                }
            }

            else -> throw JsonSyntaxException(
                "Se esperaba una fecha en formato String"
            )
        }
    }
}
