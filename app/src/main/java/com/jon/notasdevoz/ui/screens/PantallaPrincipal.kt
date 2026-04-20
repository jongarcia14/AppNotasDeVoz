package com.jon.notasdevoz.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import com.jon.notasdevoz.data.Audio
import com.jon.notasdevoz.data.AudioRepository
import java.text.SimpleDateFormat
import java.util.Locale

/**
 * Pantalla principal que muestra la lista de audios guardados.
 *
 * Requisito 3 del enunciado: lista de audios, botón nueva grabación,
 * navegar a grabar, seleccionar audio para reproducir.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaPrincipal(
    onNuevaGrabacion: () -> Unit,
    onAudioSeleccionado: (Audio) -> Unit
) {
    val context = LocalContext.current
    val repositorio = remember { AudioRepository(context) }

    // Estado con la lista de audios (Requisito 10: estado en Compose)
    var audios by remember { mutableStateOf(repositorio.listarAudios()) }

    // Refrescar la lista cuando la pantalla vuelva a estar en primer plano
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                audios = repositorio.listarAudios()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Notas de Voz") }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = onNuevaGrabacion) {
                Icon(Icons.Default.Add, contentDescription = "Nueva grabación")
            }
        }
    ) { padding ->
        if (audios.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "No hay grabaciones.\nPulsa + para crear la primera.",
                    style = MaterialTheme.typography.bodyLarge
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(audios, key = { it.id }) { audio ->
                    TarjetaAudio(
                        audio = audio,
                        onClick = { onAudioSeleccionado(audio) },
                        onEliminar = {
                            repositorio.eliminarAudio(audio)
                            audios = repositorio.listarAudios()
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun TarjetaAudio(
    audio: Audio,
    onClick: () -> Unit,
    onEliminar: () -> Unit
) {
    val formatoFecha = remember { SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()) }

    Card(
        modifier = Modifier.fillMaxWidth(),
        onClick = onClick
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = audio.nombre,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = formatoFecha.format(audio.fechaCreacion),
                    style = MaterialTheme.typography.bodySmall
                )
            }
            IconButton(onClick = onEliminar) {
                Icon(Icons.Default.Delete, contentDescription = "Eliminar")
            }
        }
    }
}
