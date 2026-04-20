package com.jon.notasdevoz.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.jon.notasdevoz.audio.GestorGrabacion
import com.jon.notasdevoz.audio.GestorReproduccion
import com.jon.notasdevoz.data.AudioRepository
import kotlinx.coroutines.launch
import java.io.File

/**
 * Posibles estados del audio.
 * Requisito 10 del enunciado: estado en Compose.
 */
enum class EstadoAudio {
    INACTIVO,
    GRABANDO,
    PREPARADO,
    REPRODUCIENDO,
    PAUSADO,
    FINALIZADO
}

/**
 * Pantalla de grabación y reproducción.
 *
 * Requisito 4: preparar, reproducir, pausar, detener + estado y nombre.
 * Requisito 5: gestión de permiso de micrófono.
 * Requisito 7: reproducción con detección de fin y control de errores.
 * Requisito 8: mensajes claros al usuario.
 *
 * @param rutaArchivoExistente si no es null, se abre para reproducir;
 *                             si es null, se inicia modo grabación.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaAudio(
    rutaArchivoExistente: String?,
    onVolver: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    val repositorio = remember { AudioRepository(context) }
    val gestorGrabacion = remember { GestorGrabacion(context) }
    val gestorReproduccion = remember { GestorReproduccion() }

    // Estado principal de la UI
    var estado by remember { mutableStateOf(EstadoAudio.INACTIVO) }
    var archivoActual by remember {
        mutableStateOf(rutaArchivoExistente?.let { File(it) })
    }
    var nombreArchivo by remember {
        mutableStateOf(archivoActual?.nameWithoutExtension ?: "Sin grabación")
    }
    var permisoConcedido by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.RECORD_AUDIO
            ) == PackageManager.PERMISSION_GRANTED
        )
    }

    // Lanzador de permiso de micrófono en runtime (Requisito 5)
    val permisoLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { concedido ->
        permisoConcedido = concedido
        if (!concedido) {
            scope.launch {
                snackbarHostState.showSnackbar(
                    "Permiso de micrófono denegado. No se puede grabar."
                )
            }
        }
    }

    // Si ya venimos con un archivo existente, lo preparamos automáticamente
    LaunchedEffect(rutaArchivoExistente) {
        val archivo = archivoActual
        if (archivo != null) {
            val preparado = gestorReproduccion.preparar(
                archivo = archivo,
                onFinalizado = { estado = EstadoAudio.FINALIZADO },
                onError = { msg ->
                    estado = EstadoAudio.INACTIVO
                    scope.launch { snackbarHostState.showSnackbar(msg) }
                }
            )
            estado = if (preparado) EstadoAudio.PREPARADO else EstadoAudio.INACTIVO
        }
    }

    // Liberar recursos al salir de la pantalla
    DisposableEffect(Unit) {
        onDispose {
            gestorReproduccion.liberar()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Audio") },
                navigationIcon = {
                    IconButton(onClick = onVolver) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Volver"
                        )
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Información del archivo
            Text(
                text = "Archivo:",
                style = MaterialTheme.typography.labelLarge
            )
            Text(
                text = nombreArchivo,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            Spacer(Modifier.height(8.dp))

            // Estado actual (Requisito 4: mostrar estado)
            Text(
                text = "Estado: ${textoEstado(estado)}",
                style = MaterialTheme.typography.bodyLarge
            )

            Spacer(Modifier.height(24.dp))

            // Botones de grabación
            Button(
                onClick = {
                    if (!permisoConcedido) {
                        permisoLauncher.launch(Manifest.permission.RECORD_AUDIO)
                        return@Button
                    }
                    val nuevoArchivo = repositorio.crearArchivoNuevo()
                    val ok = gestorGrabacion.iniciarGrabacion(nuevoArchivo)
                    if (ok) {
                        archivoActual = nuevoArchivo
                        nombreArchivo = nuevoArchivo.nameWithoutExtension
                        estado = EstadoAudio.GRABANDO
                    } else {
                        scope.launch {
                            snackbarHostState.showSnackbar("Error al iniciar la grabación")
                        }
                    }
                },
                enabled = estado == EstadoAudio.INACTIVO,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Iniciar grabación")
            }

            Button(
                onClick = {
                    val archivoGrabado = gestorGrabacion.detenerGrabacion()
                    if (archivoGrabado != null) {
                        // Preparar reproducción automáticamente del audio recién grabado
                        val preparado = gestorReproduccion.preparar(
                            archivo = archivoGrabado,
                            onFinalizado = { estado = EstadoAudio.FINALIZADO },
                            onError = { msg ->
                                estado = EstadoAudio.INACTIVO
                                scope.launch { snackbarHostState.showSnackbar(msg) }
                            }
                        )
                        estado = if (preparado) EstadoAudio.PREPARADO else EstadoAudio.INACTIVO
                        scope.launch {
                            snackbarHostState.showSnackbar("Grabación guardada")
                        }
                    } else {
                        estado = EstadoAudio.INACTIVO
                    }
                },
                enabled = estado == EstadoAudio.GRABANDO,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Detener grabación")
            }

            Divider(modifier = Modifier.padding(vertical = 8.dp))

            // Botones de reproducción (Requisito 4)
            Button(
                onClick = {
                    gestorReproduccion.reproducir()
                    estado = EstadoAudio.REPRODUCIENDO
                },
                enabled = estado == EstadoAudio.PREPARADO ||
                          estado == EstadoAudio.PAUSADO ||
                          estado == EstadoAudio.FINALIZADO,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Reproducir")
            }

            Button(
                onClick = {
                    gestorReproduccion.pausar()
                    estado = EstadoAudio.PAUSADO
                },
                enabled = estado == EstadoAudio.REPRODUCIENDO,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Pausar")
            }

            Button(
                onClick = {
                    gestorReproduccion.detener()
                    // Volvemos a preparar para permitir reproducir de nuevo
                    archivoActual?.let { archivo ->
                        val preparado = gestorReproduccion.preparar(
                            archivo = archivo,
                            onFinalizado = { estado = EstadoAudio.FINALIZADO },
                            onError = { msg ->
                                estado = EstadoAudio.INACTIVO
                                scope.launch { snackbarHostState.showSnackbar(msg) }
                            }
                        )
                        estado = if (preparado) EstadoAudio.PREPARADO else EstadoAudio.INACTIVO
                    } ?: run { estado = EstadoAudio.INACTIVO }
                },
                enabled = estado == EstadoAudio.REPRODUCIENDO || estado == EstadoAudio.PAUSADO,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Detener")
            }
        }
    }
}

private fun textoEstado(estado: EstadoAudio): String = when (estado) {
    EstadoAudio.INACTIVO -> "Inactivo"
    EstadoAudio.GRABANDO -> "Grabando..."
    EstadoAudio.PREPARADO -> "Preparado"
    EstadoAudio.REPRODUCIENDO -> "Reproduciendo"
    EstadoAudio.PAUSADO -> "Pausado"
    EstadoAudio.FINALIZADO -> "Finalizado"
}
