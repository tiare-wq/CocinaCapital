package com.example.cocinacapital.data.repository

import com.example.cocinacapital.data.model.*
import com.example.cocinacapital.network.ProductoDto
import com.example.cocinacapital.network.RetrofitClient

class ProductoRepository {

    private var productos: List<Producto> = emptyList()

    suspend fun cargarProductos() {

        val respuesta = RetrofitClient.productos.obtenerTodos()

        productos = respuesta
            .filter { it.disponible }
            .map { convertirProducto(it) }
    }

    private fun convertirProducto(dto: ProductoDto): Producto {

        return when (dto.categoria.uppercase()) {

            "ENTRADA" -> Entrada(
                dto.id,
                dto.nombre,
                dto.descr,
                dto.localId,
                dto.precio,
                TipoEntrada.valueOf(dto.subtipo.uppercase())
            )

            "PLATO_PRINCIPAL" -> PlatoPrincipal(
                dto.id,
                dto.nombre,
                dto.descr,
                dto.localId,
                dto.precio,
                TipoPlatoPrincipal.valueOf(dto.subtipo.uppercase())
            )

            "GUARNICION" -> Guarnicion(
                dto.id,
                dto.nombre,
                dto.descr,
                dto.localId,
                dto.precio,
                TipoGuarnicion.valueOf(dto.subtipo.uppercase())
            )

            "POSTRE" -> Postre(
                dto.id,
                dto.nombre,
                dto.descr,
                dto.localId,
                dto.precio,
                TipoPostre.valueOf(dto.subtipo.uppercase())
            )

            "BEBIDA" -> Bebida(
                dto.id,
                dto.nombre,
                dto.descr,
                dto.localId,
                dto.precio,
                TipoBebida.valueOf(dto.subtipo.uppercase())
            )

            else -> error(
                "Categoría desconocida: ${dto.categoria}"
            )
        }
    }

    fun getProductos(): List<Producto> = productos

    fun findProductById(id: Long): Producto? =
        productos.firstOrNull {
            it.id == id
        }
}