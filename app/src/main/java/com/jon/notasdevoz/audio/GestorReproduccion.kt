package com.jon.notasdevoz.audio

import android.media.MediaPlayer
import java.io.File
import java.io.IOException

/**
 * Gestiona la reproducción de audio mediante MediaPlayer.
 *
 * Requisito 7 del enunciado: cargar archivo, detectar fin de reproducción
 * y controlar errores (archivo inexistente, etc.).
 */
class GestorReproduccion {

    private var mediaPlayer: MediaPlayer? = null

    /**
     * Prepara el reproductor con el archivo indicado.
     * @param archivo archivo de audio a reproducir.
     * @param onFinalizado callback que se ejecuta cuando termina la reproducción.
     * @param onError callback que se ejecuta si ocurre un error.
     * @return true si se preparó correctamente.
     */
    fun preparar(
        archivo: File,
        onFinalizado: () -> Unit,
        onError: (String) -> Unit
    ): Boolean {
        // Validación: archivo existe
        if (!archivo.exists()) {
            onError("El archivo de audio no existe")
            return false
        }

        return try {
            liberar() // por si había una instancia anterior
            mediaPlayer = MediaPlayer().apply {
                setDataSource(archivo.absolutePath)
                prepare()
                setOnCompletionListener {
                    onFinalizado()
                }
                setOnErrorListener { _, _, _ ->
                    onError("Error durante la reproducción")
                    true
                }
            }
            true
        } catch (e: IOException) {
            onError("No se pudo cargar el archivo de audio")
            false
        } catch (e: IllegalStateException) {
            onError("Estado inválido del reproductor")
            false
        }
    }

    /** Inicia o reanuda la reproducción. */
    fun reproducir() {
        mediaPlayer?.start()
    }

    /** Pausa la reproducción. */
    fun pausar() {
        if (mediaPlayer?.isPlaying == true) {
            mediaPlayer?.pause()
        }
    }

    /** Detiene la reproducción y libera recursos. */
    fun detener() {
        try {
            mediaPlayer?.stop()
        } catch (_: IllegalStateException) { }
        liberar()
    }

    /** Libera los recursos del MediaPlayer. */
    fun liberar() {
        mediaPlayer?.release()
        mediaPlayer = null
    }
}
