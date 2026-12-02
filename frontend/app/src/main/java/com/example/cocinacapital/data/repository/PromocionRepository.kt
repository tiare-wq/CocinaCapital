package com.example.cocinacapital.data.repository

import com.example.cocinacapital.R
import com.example.cocinacapital.data.AppContainer
import com.example.cocinacapital.data.model.*
import com.example.cocinacapital.network.PromocionDto
import com.example.cocinacapital.network.RetrofitClient
import kotlinx.datetime.LocalDateTime

class PromocionRepository {

    val sucursalRepository = AppContainer.sucursalRepository
    val productoRepository = AppContainer.productoRepository
    val authRepository = AppContainer.authRepository

    private var promociones: List<Promocion> = emptyList()

    suspend fun cargarPromociones() {
        promociones = RetrofitClient.promociones
            .obtenerTodas()
            .map { convertirPromocion(it) }
    }

    private fun convertirPromocion(dto: PromocionDto): Promocion {

        return Promocion(
            id = dto.id,

            local = requireNotNull(
                sucursalRepository.getLocalPorID(dto.localId)
            ),

            productos = dto.productoIds.mapNotNull {
                productoRepository.findProductById(it)
            }.toMutableList(),

            titulo = dto.titulo,
            descripcion = dto.descripcion,
            descuento = dto.descuento,

            fecha_inicio = LocalDateTime.parse(dto.fechaInicio),
            fecha_termino = LocalDateTime.parse(dto.fechaTermino),

            habilitada = dto.habilitada,
            activa = dto.activa,
            precioOriginal = dto.precioOriginal,
            precioFinal = dto.precioFinal,

            imagen = when (dto.imagen) {
                "promo1" -> R.drawable.promo1
                "promo2" -> R.drawable.promo2
                "promo3" -> R.drawable.promo3
                "promo4" -> R.drawable.promo4
                "promo5" -> R.drawable.promo5
                "promo6" -> R.drawable.promo6
                else -> R.drawable.promo1
            }
        )
    }

    fun getAllPromociones(): List<Promocion> =
        promociones

    fun obtenerPromocionPorID(id: Long): Promocion? =
        promociones.firstOrNull { it.id == id }

    fun obtenerPromocionesActivas(): List<Promocion> =
        promociones.filter { it.activa }

    fun promocionesOrdenadas(
        parametro: Parametro,
        cantidad: Int
    ): List<Promocion> {

        val activas = obtenerPromocionesActivas()

        return when (parametro) {

            Parametro.FECHA_TERMINO ->
                activas.sortedBy { it.fecha_termino }

            Parametro.DESCUENTO ->
                activas.sortedByDescending { it.descuento }

            else ->
                activas.sortedBy { it.fecha_inicio }

        }.take(cantidad)
    }

    fun promocionesSugeridasAlimentacion(
        cantidad: Int,
        user: User
    ): List<Promocion> {

        val preferencias = authRepository.obtenerPreferenciasAlimentacion(user)

        // Evitar que una lista nula provoque un fallo en flatMap
        val opcionesPreferidas = preferencias
            .flatMap { it.listaPreferencias.orEmpty() }
            .toSet()

        val promociones = getAllPromociones()

        val filtradas = promociones.filter { promocion ->
            promocion.local.categorias.any { categoria ->
                categoria.name in opcionesPreferidas
            }
        }.take(cantidad)

        if (filtradas.size < cantidad) {
            val idsFiltradas = filtradas.map { it.id }.toSet()

            return filtradas + promociones
                .filter { it.id !in idsFiltradas }
                .take(cantidad - filtradas.size)
        }

        return filtradas
    }


    fun filtrarPromociones(
        busqueda: String,
        categoria: CategoriaRestaurante
    ): List<Promocion> {

        return obtenerPromocionesActivas().filter { promocion ->

            val coincidenciaBusqueda =
                busqueda.isBlank() ||
                        promocion.titulo.contains(busqueda, true) ||
                        promocion.descripcion.contains(busqueda, true) ||
                        promocion.productos.any {
                            it.nombre.contains(busqueda, true)
                        } ||
                        promocion.local.nombre.contains(busqueda, true)

            val coincideCategoria =
                categoria == CategoriaRestaurante.TODAS ||
                        promocion.local.categorias.contains(categoria)

            coincidenciaBusqueda && coincideCategoria
        }
    }

    fun obtenerPromocionesActivasLocal(
        id: Long
    ): List<Promocion> =
        obtenerPromocionesActivas().filter {
            it.local.id == id
        }

    fun obtenerProductosPromocionesActivas(
        productos: List<Producto>
    ): Map<Producto, List<Promocion>> {

        val activas = obtenerPromocionesActivas()

        return productos.filter { producto ->

            activas.any { promocion ->
                promocion.productos.any {
                    it.id == producto.id
                }
            }

        }.associateWith { producto ->

            activas.filter { promocion ->
                promocion.productos.any {
                    it.id == producto.id
                }
            }
        }
    }
}