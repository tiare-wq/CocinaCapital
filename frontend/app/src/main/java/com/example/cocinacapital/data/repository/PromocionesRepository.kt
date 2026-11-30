package com.example.cocinacapital.data.repository

import com.example.cocinacapital.R
import com.example.cocinacapital.data.AppContainer
import com.example.cocinacapital.data.model.CategoriaRestaurante
import com.example.cocinacapital.data.model.Parametro
import com.example.cocinacapital.data.model.Producto
import com.example.cocinacapital.data.model.Promocion
import com.example.cocinacapital.data.model.User
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Clock
import kotlin.time.ExperimentalTime

class PromocionesRepository {

    val sucursalRepository = AppContainer.sucursalRepository
    val productoRepository = AppContainer.productoRepository
    val authRepository = AppContainer.authRepository

    private val productos = productoRepository.getProductos()
    @OptIn(ExperimentalTime::class)
    private val momentoActual = Clock.System.now()
    @OptIn(ExperimentalTime::class)
    private val fechaActual = momentoActual.toLocalDateTime(TimeZone.currentSystemDefault())

    // Productos que aplica la promoción
    private val promociones = listOf(

        // LA PICA DE JUAN
        Promocion(
            id = 1,
            local = requireNotNull(sucursalRepository.getLocalPorID(1)),
            productos = mutableListOf(
                productos[0],
                productos[1]
            ),
            titulo = "Sabores Chilenos",
            descripcion = "Disfruta de una leche asada y papas rústicas con un descuento especial.",
            descuento = 20,
            fecha_inicio = LocalDateTime(2026, 10, 31, 12, 0, 0, 0),
            fecha_termino = LocalDateTime(2027, 11, 9, 18, 0, 0, 0),
            imagen = R.drawable.promo1
        ),

        // PIZZA NAPOLI
        Promocion(
            id = 2,
            local = requireNotNull(sucursalRepository.getLocalPorID(2)),
            productos = mutableListOf(
                productos[2],
                productos[3]
            ),
            titulo = "Momento Italiano",
            descripcion = "Acompaña tu experiencia italiana con un delicioso tiramisú y papas fritas.",
            descuento = 15,
            fecha_inicio = LocalDateTime(2026, 10, 31, 12, 0, 0, 0),
            fecha_termino = LocalDateTime(2026, 11, 9, 18, 0, 0, 0),
            imagen = R.drawable.promo2
        ),

        // SUSHI HOUSE
        Promocion(
            id = 3,
            local = requireNotNull(sucursalRepository.getLocalPorID(3)),
            productos = mutableListOf(
                productos[4],
                productos[5]
            ),
            titulo = "Experiencia Japonesa",
            descripcion = "Disfruta de mochis y papas tempura en una combinación especial.",
            descuento = 25,
            fecha_inicio = LocalDateTime(2026, 10, 31, 12, 0, 0, 0),
            fecha_termino = LocalDateTime(2027, 11, 9, 18, 0, 0, 0),
            imagen = R.drawable.promo3
        ),

        // SABORES DEL PERÚ
        Promocion(
            id = 4,
            local = requireNotNull(sucursalRepository.getLocalPorID(4)),
            productos = mutableListOf(
                productos[6],
                productos[7]
            ),
            titulo = "Tradición Peruana",
            descripcion = "Prueba el tradicional suspiro limeño junto a unas deliciosas papas a la huancaína.",
            descuento = 20,
            fecha_inicio = LocalDateTime(2026, 10, 31, 12, 0, 0, 0),
            fecha_termino = LocalDateTime(2027, 11, 9, 18, 0, 0, 0),
            imagen = R.drawable.promo4
        ),

        // CAFÉ CENTRAL
        Promocion(
            id = 5,
            local = requireNotNull(sucursalRepository.getLocalPorID(5)),
            productos = mutableListOf(
                productos[8],
                productos[9]
            ),
            titulo = "Dulce Tentación",
            descripcion = "Combina un cheesecake de frutilla con un brownie de chocolate.",
            descuento = 30,
            fecha_inicio = LocalDateTime(2026, 10, 31, 12, 0, 0, 0),
            fecha_termino = LocalDateTime(2026, 11, 9, 18, 0, 0, 0),
            imagen = R.drawable.promo5
        ),

        // GREEN FOOD
        Promocion(
            id = 6,
            local = requireNotNull(sucursalRepository.getLocalPorID(6)),
            productos = mutableListOf(
                productos[10],
                productos[11]
            ),
            titulo = "Green Experience",
            descripcion = "Disfruta de una alternativa fresca y natural con productos seleccionados.",
            descuento = 15,
            fecha_inicio = LocalDateTime(2026, 10, 31, 12, 0, 0, 0),
            fecha_termino = LocalDateTime(2027, 11, 9, 18, 0, 0, 0),
            imagen = R.drawable.promo6
        )
    )
    fun getAllPromociones(): List<Promocion> = promociones

    fun obtenerPromocionPorID(id: Long): Promocion? = promociones.firstOrNull {
        it.id == id
    }

    fun obtenerPromocionesActivas(): List<Promocion> = promociones.filter { it.fecha_termino >= fechaActual }

    fun promocionesOrdenadas(parametro: Parametro, cantidad: Int): List<Promocion> {
        val promociones = getAllPromociones()

        return when (parametro) {
            Parametro.FECHA_TERMINO -> promociones.sortedBy { it.fecha_termino }
            Parametro.DESCUENTO -> promociones.sortedByDescending { it.descuento }
            else -> promociones.sortedBy { it.fecha_inicio }
        }.take(cantidad)
    }


    fun promocionesSugeridasAlimentacion(
        cantidad: Int,
        user: User
    ): List<Promocion> {

        val preferencias = authRepository.obtenerPreferenciasAlimentacion(user)

        // Evitar que una lista nula provoque un fallo en flatMap
        val opcionesPreferidas = preferencias
            .flatMap { it.listaPreferencia.orEmpty() }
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


    // Filtrar promociones según búsqueda y categoría.
    fun filtrarPromociones(busqueda: String, categoria: CategoriaRestaurante): List<Promocion> {
        return promociones.filter { promocion ->

            val coincidenciaBusqueda = busqueda.isBlank() ||
                    promocion.titulo.contains(
                        busqueda,
                        ignoreCase = true
                    ) ||
                    promocion.descripcion.contains(
                        busqueda,
                        ignoreCase = true
                    ) ||
                    promocion.productos.any {
                        it.nombre.contains(
                            busqueda,
                            ignoreCase = true
                        )
                    } ||
                    promocion.local.nombre.contains(
                        busqueda,
                        ignoreCase = true
                    )

            val coincideCategoria =
                categoria == CategoriaRestaurante.TODAS || promocion.local.categorias.contains(categoria)

            coincidenciaBusqueda && coincideCategoria
        }
    }

    fun obtenerPromocionesActivasLocal(id: Long): List<Promocion> {
        return promociones.filter { it.local.id == id }
    }

    fun obtenerProductosPromocionesActivas(
        productos: List<Producto>
    ): Map<Producto, List<Promocion>> {
        val promocionesActivas = obtenerPromocionesActivas()
        val productosFiltrados = productos.filter { producto ->
            promocionesActivas.any { promocion ->
                promocion.productos.any { it.id == producto.id }
            }
        }
        return productosFiltrados.associateWith { producto ->
            promocionesActivas.filter { promocion ->
                promocion.productos.any { it.id == producto.id }
            }
        }
    }
}
