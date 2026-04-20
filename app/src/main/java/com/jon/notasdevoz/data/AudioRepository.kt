package com.jon.notasdevoz.data

import android.content.Context
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Repositorio encargado de gestionar los archivos de audio en
 * el almacenamiento interno de la aplicación.
 *
 * Requisito 6 del enunciado: usar context.filesDir, generar nombres
 * automáticos con fecha/hora y poder acceder posteriormente a los archivos.
 */
class AudioRepository(private val context: Context) {

    /**
     * Genera un nuevo File con nombre automático basado en fecha/hora.
     * Ejemplo de nombre: audio_2026-04-20_15-30-45.m4a
     */
    fun crearArchivoNuevo(): File {
        val formato = SimpleDateFormat("yyyy-MM-dd_HH-mm-ss", Locale.getDefault())
        val timestamp = formato.format(Date())
        val nombreArchivo = "audio_$timestamp.m4a"
        return File(context.filesDir, nombreArchivo)
    }

    /**
     * Devuelve la lista de audios guardados en el almacenamiento interno.
     * Ordenados del más reciente al más antiguo.
     */
    fun listarAudios(): List<Audio> {
        val archivos = context.filesDir.listFiles { archivo ->
            archivo.isFile && archivo.name.startsWith("audio_") && archivo.name.endsWith(".m4a")
        } ?: return emptyList()

        return archivos
            .map { archivo ->
                Audio(
                    id = archivo.name,
                    nombre = archivo.nameWithoutExtension,
                    ruta = archivo,
                    fechaCreacion = Date(archivo.lastModified())
                )
            }
            .sortedByDescending { it.fechaCreacion }
    }

    /**
     * Elimina un archivo de audio. Devuelve true si la eliminación fue exitosa.
     */
    fun eliminarAudio(audio: Audio): Boolean {
        return try {
            audio.ruta.delete()
        } catch (e: Exception) {
            false
        }
    }
}
