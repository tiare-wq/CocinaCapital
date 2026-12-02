package com.example.cocinacapital

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.example.cocinacapital.data.AppContainer
import com.example.cocinacapital.ui.navigation.AppNavigation
import com.example.cocinacapital.ui.theme.CocinaCapitalTheme
import kotlinx.coroutines.CancellationException

@kotlin.time.ExperimentalTime
class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            CocinaCapitalTheme {

                var cargando by remember {
                    mutableStateOf(true)
                }

                var error by remember {
                    mutableStateOf<String?>(null)
                }

                LaunchedEffect(Unit) {
                    try {
                        AppContainer.productoRepository
                            .cargarProductos()

                        AppContainer.promocionesRepository
                            .cargarPromociones()

                        Log.d(
                            "PRUEBA_API",
                            "Productos cargados: ${
                                AppContainer.productoRepository
                                    .getProductos().size
                            }"
                        )

                        Log.d(
                            "PRUEBA_API",
                            "Promociones cargadas: ${
                                AppContainer.promocionesRepository
                                    .getAllPromociones().size
                            }"
                        )

                    } catch (e: CancellationException) {
                        throw e
                    } catch (e: Exception) {
                        error = "Error al conectar con el backend"

                        Log.e(
                            "PRUEBA_API",
                            "Error al cargar datos",
                            e
                        )
                    } finally {
                        cargando = false
                    }
                }

                Surface(
                    modifier = Modifier.fillMaxSize()
                ) {
                    when {
                        cargando -> {
                            Box(
                                modifier = Modifier.fillMaxSize(),
                                contentAlignment = Alignment.Center
                            ) {
                                CircularProgressIndicator()
                            }
                        }

                        error != null -> {
                            Box(
                                modifier = Modifier.fillMaxSize(),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(error.orEmpty())
                            }
                        }

                        else -> {
                            AppNavigation()
                        }
                    }
                }
            }
        }
    }
}