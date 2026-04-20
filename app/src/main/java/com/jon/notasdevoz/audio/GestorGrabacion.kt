package com.jon.notasdevoz.audio

import android.content.Context
import android.media.MediaRecorder
import android.os.Build
import java.io.File
import java.io.IOException

/**
 * Gestiona la grabación de audio mediante MediaRecorder.
 *
 * Requisito 4 del enunciado: preparar, grabar y detener.
 * Requisito 8: manejo de errores.
 */
class GestorGrabacion(private val context: Context) {

    private var mediaRecorder: MediaRecorder? = null
    private var archivoActual: File? = null

    /**
     * Inicia la grabación en el archivo proporcionado.
     * @return true si la grabación se inició correctamente, false si hubo error.
     */
    fun iniciarGrabacion(archivo: File): Boolean {
        return try {
            // A partir de Android 12 (API 31) se debe usar el constructor con Context
            mediaRecorder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                MediaRecorder(context)
            } else {
                @Suppress("DEPRECATION")
                MediaRecorder()
            }

            mediaRecorder?.apply {
                setAudioSource(MediaRecorder.AudioSource.MIC)
                setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
                setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
                setOutputFile(archivo.absolutePath)
                prepare()
                start()
            }
            archivoActual = archivo
            true
        } catch (e: IOException) {
            e.printStackTrace()
            liberarRecurso()
            false
        } catch (e: IllegalStateException) {
            e.printStackTrace()
            liberarRecurso()
            false
        }
    }

    /**
     * Detiene la grabación actual y libera recursos.
     * @return el archivo grabado o null si falló.
     */
    fun detenerGrabacion(): File? {
        return try {
            mediaRecorder?.apply {
                stop()
                release()
            }
            mediaRecorder = null
            val archivo = archivoActual
            archivoActual = null
            archivo
        } catch (e: Exception) {
            e.printStackTrace()
            liberarRecurso()
            null
        }
    }

    private fun liberarRecurso() {
        try {
            mediaRecorder?.release()
        } catch (_: Exception) { }
        mediaRecorder = null
        archivoActual = null
    }
}
