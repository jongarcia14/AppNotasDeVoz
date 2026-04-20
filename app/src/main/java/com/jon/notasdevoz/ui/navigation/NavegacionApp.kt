package com.jon.notasdevoz.ui.navigation

import android.net.Uri
import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.jon.notasdevoz.ui.screens.PantallaAudio
import com.jon.notasdevoz.ui.screens.PantallaPrincipal

/**
 * Rutas de navegación de la aplicación.
 *
 * Requisito 9 del enunciado: navegación entre pantallas.
 */
object Rutas {
    const val PRINCIPAL = "principal"
    const val AUDIO = "audio"                    // nueva grabación
    const val AUDIO_CON_ARCHIVO = "audio/{ruta}" // reproducir existente

    fun audioConArchivo(rutaArchivo: String): String {
        // Uri.encode evita problemas con caracteres especiales en la ruta
        return "audio/${Uri.encode(rutaArchivo)}"
    }
}

/**
 * NavHost principal con las dos pantallas de la app.
 */
@Composable
fun NavegacionApp() {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = Rutas.PRINCIPAL
    ) {
        // Pantalla principal: lista de audios
        composable(Rutas.PRINCIPAL) {
            PantallaPrincipal(
                onNuevaGrabacion = {
                    navController.navigate(Rutas.AUDIO)
                },
                onAudioSeleccionado = { audio ->
                    navController.navigate(Rutas.audioConArchivo(audio.ruta.absolutePath))
                }
            )
        }

        // Pantalla audio: nueva grabación (sin parámetros)
        composable(Rutas.AUDIO) {
            PantallaAudio(
                rutaArchivoExistente = null,
                onVolver = { navController.popBackStack() }
            )
        }

        // Pantalla audio: reproducir archivo existente
        composable(Rutas.AUDIO_CON_ARCHIVO) { backStack ->
            val rutaCodificada = backStack.arguments?.getString("ruta")
            val ruta = rutaCodificada?.let { Uri.decode(it) }
            PantallaAudio(
                rutaArchivoExistente = ruta,
                onVolver = { navController.popBackStack() }
            )
        }
    }
}
