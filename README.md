# BIBLIOTECA — App Android de Biblioteca Digital

*"Tu mundo, tus historias."* — Proyecto universitario UNAMAD.

App de biblioteca digital donde los usuarios exploran, alquilan, leen y escuchan libros.
**Este repositorio es solo el FRONTEND**: funciona 100% offline con Room. El backend
(API REST + SQL) lo desarrolla otro integrante del equipo y se conectará después
**sin modificar ninguna pantalla**.

## Stack

| Capa | Tecnología |
|---|---|
| UI | Jetpack Compose + Material 3 (tema oscuro púrpura) |
| Arquitectura | MVVM + Repository (Clean Architecture ligera) |
| Persistencia | Room (SQLite) — simula el backend hoy |
| DI | Hilt |
| Navegación | Navigation Compose |
| Async | Coroutines + Flow |
| Red (futuro) | Retrofit + OkHttp + Moshi (esbozado, inactivo) |
| Min/Target SDK | 26 / 35 · Kotlin 2.0 · Gradle Kotlin DSL |

## Cómo ejecutar

1. Abrir la carpeta del proyecto en **Android Studio** (Ladybug o superior).
2. Esperar la sincronización de Gradle y ejecutar en un emulador/dispositivo (API 26+).
3. O por terminal: `./gradlew assembleDebug` (requiere JDK 17 y Android SDK).

**Login demo:** `demo@biblioteca.com` / `demo123` — o "Continuar como invitado".

## Arquitectura Repository (fuente de datos intercambiable)

```
UI (Compose) → ViewModel → Repository → [ BookDataSource ]
                                          ├── LocalDataSource  (Room)     ← ACTIVO AHORA
                                          └── RemoteDataSource (Retrofit) ← FUTURO
```

- `data/datasource/BookDataSource.kt` define el contrato común.
- `LocalDataSource` (activo) lee/escribe en Room con datos precargados (`SeedData.kt`).
- `RemoteDataSource` (stub) queda listo para implementarse con Retrofit.
- Los Repository (`data/repository/`) eligen la fuente según un flag central:

```kotlin
// config/DataConfig.kt
object DataConfig {
    const val USE_REMOTE = false   // ← cambiar a true cuando el backend esté listo
    const val API_BASE_URL = "http://10.0.2.2:8080/"
}
```

### Pasos para conectar el backend (cuando exista)

1. Revisar con el compañero el contrato de datos: **`CONTRATO_API.md`**.
2. Descomentar `data/remote/BibliotecaApi.kt` (endpoints Retrofit) y `data/remote/dto/Dtos.kt`.
3. Descomentar la provisión de Retrofit en `di/NetworkModule.kt`.
4. Inyectar `BibliotecaApi` en `RemoteDataSource` e implementar sus métodos
   (mapeando DTO → modelos de dominio).
5. Poner `USE_REMOTE = true` en `DataConfig`.

Ninguna pantalla, ViewModel ni componente de UI cambia.

## Funcionalidades

- **Login** local (Room, SHA-256) + modo invitado.
- **Dashboard**: grid de 10 categorías con conteos + actividad reciente.
- **Catálogo** con búsqueda y filtros (categoría, autor, calificación).
- **Detalle épico** del libro (portada con efecto dramático, stats, sinopsis, favorito).
- **Alquiler**: crea el registro activo con vencimiento a +7 días y habilita Leer/Escuchar.
- **Lector funcional** ⭐: temas Claro/Oscuro/Sepia en tiempo real, tamaño y tipo de
  fuente ajustables, progreso guardado (capítulo + scroll) en Room, navegación por
  capítulos, marcadores y narración por voz (TTS nativo).
- **Audiolibro simulado**: interfaz pulida tipo Spotify con play/pausa, onda animada
  y progreso falso (ver comentario en `AudiobookViewModel` para integrar audio real).
- **Alquilados**: tabs Activos/Historial con badge de vencimiento por urgencia.

## Contenido de los capítulos

El texto de los capítulos **no vive en el código Kotlin**. Cada capítulo guarda:

- un placeholder corto de demostración, **o**
- una referencia `asset://chapters/<libro>/<n>.txt` que `ChapterContentLoader`
  resuelve leyendo el archivo desde `app/src/main/assets/`.

Para usar textos reales (obras de dominio público), basta con reemplazar los `.txt`
de `assets/chapters/` — ver `assets/chapters/README.txt`. En el futuro, el backend
devolverá el contenido directamente en el campo `content`.

## Estructura

```
app/src/main/java/com/biblioteca/
├── MainActivity.kt / BibliotecaApp.kt
├── config/DataConfig.kt          ← flag USE_REMOTE
├── data/
│   ├── local/                    ← Room + precarga (SeedData) + ChapterContentLoader
│   ├── remote/                   ← Retrofit esbozado (inactivo)
│   ├── datasource/               ← BookDataSource / Local / Remote
│   ├── model/                    ← modelos de dominio (contrato con backend)
│   └── repository/               ← Book / Rental / Auth / Reader
├── di/                           ← AppModule, DatabaseModule, NetworkModule
└── ui/
    ├── theme/ · components/ · navigation/
    └── screens/ (login, dashboard, books, detail, rented, reader, audiobook, more)
```
