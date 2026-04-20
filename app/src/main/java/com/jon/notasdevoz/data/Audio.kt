package com.jon.notasdevoz.data

import java.io.File
import java.util.Date

/**
 * Modelo de datos que representa una nota de voz.
 *
 * Requisito 2 del enunciado: estructura lógica para representar cada audio
 * con id, nombre, ruta del archivo y fecha de creación.
 */
data class Audio(
    val id: String,
    val nombre: String,
    val ruta: File,
    val fechaCreacion: Date
)
