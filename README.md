# Notas de Voz 🎙️

Aplicación Android que permite al usuario **grabar, reproducir y gestionar notas de voz personales**, aplicando navegación, permisos, almacenamiento interno y reproducción multimedia.

Proyecto realizado para el módulo de **Programación Multimedia y Dispositivos Móviles** (DAM).

---

## 📱 Descripción

La app permite guardar ideas rápidas en formato de audio, a modo de diario o bloc de notas de voz. Todos los audios se almacenan en el almacenamiento interno del dispositivo.

Funcionalidades principales:

- Grabar audios desde el micrófono
- Reproducirlos (reproducir, pausar, detener)
- Guardarlos automáticamente en el dispositivo
- Ver información básica de cada grabación (nombre y fecha)
- Eliminar grabaciones

---

## 🛠️ Tecnologías utilizadas

- **Kotlin**
- **Jetpack Compose** (UI declarativa)
- **Material 3**
- **Navigation Compose** (navegación entre pantallas)
- **MediaRecorder** (grabación de audio)
- **MediaPlayer** (reproducción de audio)
- **minSdk 24** (Android 7.0) / **targetSdk 34**

---

## 📂 Estructura del proyecto

```
app/src/main/java/com/jon/notasdevoz/
├── MainActivity.kt              # Punto de entrada
├── data/
│   ├── Audio.kt                 # Modelo de datos
│   └── AudioRepository.kt       # Gestión de ficheros internos
├── audio/
│   ├── GestorGrabacion.kt       # Lógica de grabación (MediaRecorder)
│   └── GestorReproduccion.kt    # Lógica de reproducción (MediaPlayer)
└── ui/
    ├── navigation/
    │   └── NavegacionApp.kt     # NavHost y rutas
    └── screens/
        ├── PantallaPrincipal.kt # Lista de audios
        └── PantallaAudio.kt     # Grabación y reproducción
```

---

## ✅ Requisitos cubiertos

| # | Requisito | Dónde se resuelve |
|---|-----------|-------------------|
| 1 | Estructura general (2 pantallas + navegación) | `NavegacionApp.kt`, `PantallaPrincipal.kt`, `PantallaAudio.kt` |
| 2 | Modelo de datos (id, nombre, ruta, fecha) | `data/Audio.kt` |
| 3 | Pantalla principal (lista + botón nueva grabación) | `PantallaPrincipal.kt` |
| 4 | Pantalla audio (preparar, reproducir, pausar, detener + estado) | `PantallaAudio.kt` |
| 5 | Permisos de micrófono en runtime | `PantallaAudio.kt` (`permisoLauncher`) |
| 6 | Almacenamiento interno (`context.filesDir`) | `AudioRepository.kt` |
| 7 | Reproducción con detección de fin y errores | `GestorReproduccion.kt` |
| 8 | Manejo de errores con mensajes al usuario | Snackbars en `PantallaAudio.kt` |
| 9 | Navegación entre pantallas + volver atrás | `NavegacionApp.kt` + `TopAppBar` |
| 10 | Estado en Compose | `remember` + `mutableStateOf` en todas las pantallas |

---

## 🔐 Permisos

La aplicación solicita el siguiente permiso en tiempo de ejecución:

- `RECORD_AUDIO` – necesario para grabar audio desde el micrófono.

Si el usuario deniega el permiso, se muestra un Snackbar informativo y la grabación queda deshabilitada.

---

## 💾 Almacenamiento

Los archivos de audio se guardan en `context.filesDir`, el almacenamiento interno privado de la aplicación. Los nombres se generan automáticamente con el formato:

```
audio_yyyy-MM-dd_HH-mm-ss.m4a
```

Formato: **MPEG-4 / AAC** (buena relación calidad/tamaño).

---

## ▶️ Cómo ejecutar el proyecto

1. Clonar el repositorio:
   ```bash
   git clone https://github.com/<tu-usuario>/NotasDeVoz.git
   ```
2. Abrir la carpeta con **Android Studio** (Koala o superior).
3. Dejar que Gradle sincronice las dependencias.
4. Conectar un dispositivo físico o lanzar un emulador (API 24+).
5. Pulsar **Run** ▶️.

> ⚠️ El emulador de Android Studio admite grabación de audio, pero para mejor experiencia se recomienda un dispositivo físico.

---

## 👤 Autor

**Jon** — DAM, Programación Multimedia y Dispositivos Móviles
