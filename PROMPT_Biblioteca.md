# BIBLIOTECA — App Android de Biblioteca Digital
## Prompt para Claude Code (Fable 5) — Proyecto nuevo (Frontend)

---

## CONTEXTO

Desarrolla una aplicación Android llamada **BIBLIOTECA** ("Tu mundo, tus historias"), una app de biblioteca digital donde los usuarios exploran, alquilan, leen y escuchan libros. Es un proyecto universitario de la Universidad Nacional Amazónica de Madre de Dios (UNAMAD).

**División del trabajo:** este desarrollo es SOLO EL FRONTEND. Otro integrante del equipo hará el backend con una base de datos relacional (SQL). Por eso, la app debe construirse con una **arquitectura de capas (Repository pattern)** que permita hoy funcionar con datos locales (Room), y en el futuro conectarse a una API REST real sin reescribir la interfaz.

Hay wireframes de referencia en `docs/` (dos versiones: una en escala de grises con la estructura, y otra a color con el diseño visual final: tema oscuro con morado/púrpura). Analízalos para replicar fielmente el diseño.

---

## PRINCIPIO ARQUITECTÓNICO CLAVE (leer con atención)

La app usa el patrón **Repository con fuente de datos intercambiable**:

```
UI (Compose) → ViewModel → Repository → [ DataSource ]
                                          ├── LocalDataSource  (Room)   ← ACTIVO AHORA
                                          └── RemoteDataSource (Retrofit) ← FUTURO (backend del compañero)
```

- **Ahora:** el Repository usa `LocalDataSource` (Room con datos de ejemplo precargados). La app funciona completa, offline, sin backend.
- **Futuro:** cuando el backend esté listo, se cambia el Repository a `RemoteDataSource`. Ninguna pantalla ni ViewModel se modifica.

Crear una interfaz `BookDataSource` que ambas fuentes implementen. Un flag central controla cuál se usa:
```kotlin
object DataConfig {
    const val USE_REMOTE = false   // ← cambiar a true cuando el backend esté listo
    const val API_BASE_URL = "http://10.0.2.2:8080/"  // localhost del backend (emulador)
}
```

Dejar el `RemoteDataSource` y la interfaz Retrofit **esbozados (stubs) pero comentados/no activos**, listos para implementar cuando exista el contrato real de la API.

---

## STACK TECNOLÓGICO

- **Lenguaje:** Kotlin 2.0
- **UI:** Jetpack Compose + Material Design 3
- **Arquitectura:** MVVM + Repository (Clean Architecture ligera)
- **Persistencia local:** Room Database (SQLite) — simula el backend por ahora
- **Navegación:** Navigation Compose
- **DI:** Hilt
- **Async:** Coroutines + Flow
- **Imágenes:** Coil
- **Red (futuro):** Retrofit + OkHttp + Moshi (esbozado, no activo)
- **Audio (lector TTS):** `android.speech.tts.TextToSpeech` nativo
- **Min SDK:** 26 — Target SDK: 35
- **Build:** Gradle Kotlin DSL

---

## PALETA DE COLORES (Tema oscuro con púrpura — según wireframe a color)

```kotlin
// Fondos
BackgroundDark   = Color(0xFF0D0B1A)   // fondo principal casi negro-morado
BackgroundGrad1  = Color(0xFF1A1230)   // gradiente superior
SurfaceCard      = Color(0xFF1E1A2E)   // tarjetas
SurfaceElevated  = Color(0xFF2A2440)   // tarjetas elevadas / inputs
Border           = Color(0xFF3A3452)

// Púrpura de marca
PurplePrimary    = Color(0xFF7C3AED)   // botones principales, acentos
PurpleLight      = Color(0xFF9D5CFF)
PurpleDeep       = Color(0xFF5B21B6)
PurpleGlow       = Color(0xFFA78BFA)   // brillos, iconos activos

// Texto
TextPrimary      = Color(0xFFF5F3FF)
TextSecondary    = Color(0xFFB8B3CC)
TextMuted        = Color(0xFF6B6685)

// Categorías (cada una su color de ícono)
CatTragedia   = Color(0xFFEF4444)
CatNovela     = Color(0xFF3B82F6)
CatCuento     = Color(0xFF10B981)
CatFantasia   = Color(0xFFEC4899)
CatCienciaF   = Color(0xFF8B5CF6)
CatHistoria   = Color(0xFFF59E0B)
CatRomance    = Color(0xFFF43F5E)
CatMisterio   = Color(0xFF06B6D4)
CatBiografia  = Color(0xFFEAB308)
CatPoesia     = Color(0xFF14B8A6)
```

Fondos con gradiente radial/lineal sutil. Tarjetas con esquinas redondeadas (16-20dp) y estética moderna tipo Netflix. Portadas de libros con sombras y, en el detalle, un efecto "épico" (portada central grande con portadas difuminadas detrás).

---

## CONTRATO DE DATOS (revisar con el compañero de backend)

Estos son los modelos que frontend y backend deben compartir. **Compártelos con tu compañero** para que el backend devuelva exactamente esta estructura en JSON.

### Book
```kotlin
data class Book(
    val id: String,
    val title: String,
    val author: String,
    val category: String,          // "Ciencia Ficción", "Novela", etc.
    val coverUrl: String,          // URL o nombre de archivo local
    val rating: Float,             // 4.6
    val ratingCount: Int,          // 120
    val publicationYear: Int,      // 1949
    val pages: Int,                // 328
    val timesRented: Int,          // 235
    val synopsis: String,          // "Introducción" del libro
    val isFavorite: Boolean = false
)
```

### Category
```kotlin
data class Category(
    val id: String,
    val name: String,              // "Tragedia"
    val iconName: String,          // clave para mapear a un ícono
    val bookCount: Int             // 32
)
```

### RentedBook
```kotlin
data class RentedBook(
    val id: String,
    val book: Book,
    val rentDate: Long,            // fecha de alquiler
    val dueDate: Long,             // fecha de vencimiento
    val status: String,            // "active" | "history"
    val progressPercent: Int = 0   // % leído
)
```

### Chapter (para el lector)
```kotlin
data class Chapter(
    val id: String,
    val bookId: String,
    val number: Int,
    val title: String,             // "Capítulo 3"
    val content: String            // texto completo del capítulo
)
```

### User
```kotlin
data class User(
    val id: String,
    val email: String,
    val name: String
)
```

---

## PANTALLAS

Flujo de navegación (según wireframe):
```
Login → Dashboard (Home)
Dashboard → Libros → Detalle del libro → Lector / Audiolibro
Dashboard → Libros Alquilados (Activos / Historial)
Barra de navegación inferior siempre visible: HOME · LIBROS · ALQUILADOS · MÁS
```

### 1. LoginScreen
- Fondo con gradiente púrpura + logo circular 📖 con glow
- "BIBLIOTECA" + "Tu mundo, tus historias."
- Campos: Correo electrónico + Contraseña (con ícono ojo para mostrar/ocultar)
- Link "¿Olvidaste tu contraseña?"
- Botón "Iniciar sesión" (púrpura)
- Separador "o"
- Botón "Continuar como invitado" (outline)
- "Versión 1.0.0" al pie
- **Autenticación local con Room** (usuarios en tabla local, contraseña hasheada SHA-256). "Continuar como invitado" entra directo al Dashboard.

### 2. DashboardScreen (Home)
- Header: "¡Hola, Bienvenido!" + ícono campana (notificaciones)
- Barra de búsqueda "Buscar libros, categorías, autores..."
- **Sección "Resumen de libros alquilados / Por categoría":**
  - Grid de 10 categorías (2 filas de 5), cada una: ícono coloreado + nombre + cantidad
  - Categorías: Tragedia, Novela, Cuento, Fantasía, Ciencia Ficción, Historia, Romance, Misterio, Biografía, Poesía
- **Sección "Actividad reciente"** con link "Ver todo":
  - Lista de libros recientes: miniatura portada + título + autor + fecha
- Bottom nav visible

### 3. LibrosScreen (catálogo)
- Header "Libros" + barra de búsqueda + botón de filtros (icono sliders)
- Lista vertical de libros: cada card con portada pequeña + título + autor + chip de categoría (coloreado) + flecha ›
- Tap en un libro → Detalle
- Filtros: por categoría, por autor, por calificación

### 4. BookDetailScreen (detalle épico del libro)
- Botón atrás + botón guardar (bookmark)
- **Portada central grande** con efecto épico: portadas difuminadas de fondo, iluminación dramática (tipo el mockup de 1984)
- Título + autor
- Chip de categoría + calificación con estrella (4.6 con 120 reseñas)
- **Fila de stats:** Veces alquilado (235) · Año publicación (1949) · Páginas (328), cada uno con su ícono
- **"Introducción"** con la sinopsis
- Botón grande "Alquilar este libro" (púrpura) + botón corazón (favorito)
- Si el libro ya está alquilado, mostrar botones "Leer" y "Escuchar" que llevan al Lector / Audiolibro

### 5. LibrosAlquiladosScreen
- Header "Libros Alquilados" + búsqueda + filtros
- **Tabs: "Activos" | "Historial"**
- Lista de libros alquilados: portada + título + autor + fecha de alquiler + badge "Vence en X días" (coloreado según urgencia)
- Tap → Detalle del libro
- Bottom nav (tab ALQUILADOS activo)

### 6. ReaderScreen (LECTOR — funcional real) ⭐
Esta pantalla debe funcionar de verdad:
- Header: ‹ + título del libro + autor + selector de capítulo (dropdown) + botón "Aa" (ajustes de texto) + menú ⋯
- Barra de progreso de lectura + "16% leído · 32 min restantes"
- **Contenido del capítulo:** título centrado + texto real del capítulo, scrolleable, con buena tipografía (serif para lectura, tamaño ajustable)
- **Selector de tema flotante: Claro / Oscuro / Sepia** — cambia fondo y color de texto en tiempo real:
  - Claro: fondo blanco, texto negro
  - Oscuro: fondo negro-morado, texto claro
  - Sepia: fondo #F4ECD8, texto #5B4636
- **Ajustes "Aa":** tamaño de fuente (slider), tipo de letra (serif/sans)
- El progreso de lectura se guarda en Room (posición del scroll + capítulo actual)
- Navegación entre capítulos (anterior/siguiente)
- Barra inferior: Capítulos · Marcadores · [botón central] · Voz IA · Más
- Guardar marcadores (bookmarks) en Room

**Contenido de libros:** precargar en Room al menos 1 libro con 3-4 capítulos de texto real de dominio público (ej. fragmentos de textos libres) para demostrar el lector funcionando. Para los demás libros, texto de ejemplo.

### 7. AudiobookScreen (AUDIOLIBRO — solo interfaz, simulado)
Esta pantalla es solo visual (sin audio real, según lo acordado):
- Header ‹ + título + autor
- **Portada grande** con diseño llamativo (marco rojo tipo 1984 del mockup)
- "Capítulo 3 / La verdad es una ilusión"
- **Barra de progreso de audio** (15:30 / 32:45) — se puede arrastrar pero es simulada (mueve el tiempo con un timer falso)
- Controles: retroceder · **Play/Pausa** (botón central grande) · avanzar
- Al dar Play: el tiempo avanza simuladamente y el botón cambia a Pausa
- Barra inferior: Velocidad (1.0x) · Temporizador · Capítulos · Más
- **Mejora sugerida respecto al wireframe:** diseño más pulido tipo Spotify/Audible — portada con sombra difuminada, controles circulares con estados animados, onda de audio decorativa animada bajo la barra de progreso.

> Nota: aunque el audio es simulado, dejar preparado un comentario indicando dónde se integraría un reproductor real (ExoPlaya/MediaPlayer) o TTS en el futuro.

### 8. MásScreen (menú "MÁS")
- Opciones: Perfil, Configuración, Tema, Ayuda, Acerca de, Cerrar sesión
- Simple y funcional

---

## DATOS DE EJEMPLO A PRECARGAR (Room)

Precargar en el `Database.Callback` estos libros reales (dominio público) con sus categorías:
- **1984** / George Orwell / Ciencia Ficción / 1949 / 328 pág / ⭐4.6
- **Orgullo y prejuicio** / Jane Austen / Novela / 1813
- **El principito** / Antoine de Saint-Exupéry / Cuento / 1943
- **Crimen y castigo** / Fyodor Dostoyevski / Novela / 1866
- **La divina comedia** / Dante Alighieri / Poesía / 1321
- **Cien años de soledad** / Gabriel García Márquez / Novela / 1967
- **Cuentos de la selva** / Horacio Quiroga / Cuento / 1918

Categorías con sus conteos (según wireframe): Tragedia 32, Novela 45, Cuento 28, Fantasía 37, Ciencia Ficción 23, Historia 19, Romance 41, Misterio 27, Biografía 16, Poesía 14.

Para el lector, cargar capítulos de texto real de dominio público para al menos 1 libro (ej. usar fragmentos libres o texto placeholder largo y realista en español).

---

## ESTRUCTURA DE ARCHIVOS

```
app/src/main/
├── java/com/biblioteca/
│   ├── MainActivity.kt
│   ├── BibliotecaApp.kt              (Application + Hilt)
│   ├── config/DataConfig.kt          (flag USE_REMOTE + URL backend)
│   ├── data/
│   │   ├── local/
│   │   │   ├── BibliotecaDatabase.kt (Room + precarga)
│   │   │   ├── dao/ (BookDao, RentedBookDao, ChapterDao, UserDao)
│   │   │   └── entity/ (BookEntity, RentedBookEntity, ChapterEntity, UserEntity, CategoryEntity)
│   │   ├── remote/                   (ESBOZADO, no activo)
│   │   │   ├── BibliotecaApi.kt      (interface Retrofit — stub)
│   │   │   └── dto/ (BookDto, etc. — stub)
│   │   ├── datasource/
│   │   │   ├── BookDataSource.kt     (interfaz común)
│   │   │   ├── LocalDataSource.kt    (implementación Room — ACTIVA)
│   │   │   └── RemoteDataSource.kt   (implementación Retrofit — stub)
│   │   ├── model/ (Book, Category, RentedBook, Chapter, User)
│   │   └── repository/ (BookRepository, RentalRepository, AuthRepository, ReaderRepository)
│   ├── ui/
│   │   ├── theme/ (Color, Theme, Type)
│   │   ├── components/ (BottomNavBar, BookCard, CategoryChip, SearchBar, etc.)
│   │   ├── navigation/ (NavGraph, Screen)
│   │   └── screens/
│   │       ├── login/
│   │       ├── dashboard/
│   │       ├── books/         (catálogo)
│   │       ├── detail/        (detalle del libro)
│   │       ├── rented/        (alquilados)
│   │       ├── reader/        (lector funcional)
│   │       ├── audiobook/     (reproductor simulado)
│   │       └── more/
│   └── di/ (AppModule, DatabaseModule, NetworkModule)
├── AndroidManifest.xml
└── res/values/ (colors, strings, themes) + res/drawable/ (portadas precargadas)
```

---

## DEPENDENCIAS (build.gradle.kts)

```kotlin
// Compose
implementation(platform("androidx.compose:compose-bom:2024.09.00"))
implementation("androidx.compose.ui:ui")
implementation("androidx.compose.material3:material3")
implementation("androidx.compose.material:material-icons-extended")
implementation("androidx.compose.ui:ui-tooling-preview")
debugImplementation("androidx.compose.ui:ui-tooling")
// Activity + Navigation
implementation("androidx.activity:activity-compose:1.9.2")
implementation("androidx.navigation:navigation-compose:2.8.0")
// Lifecycle
implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.8.5")
implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.8.5")
// Room
implementation("androidx.room:room-runtime:2.6.1")
implementation("androidx.room:room-ktx:2.6.1")
ksp("androidx.room:room-compiler:2.6.1")
// Hilt
implementation("com.google.dagger:hilt-android:2.51.1")
kapt("com.google.dagger:hilt-compiler:2.51.1")
implementation("androidx.hilt:hilt-navigation-compose:1.2.0")
// Coil
implementation("io.coil-kt:coil-compose:2.7.0")
// Coroutines + DataStore
implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.8.1")
implementation("androidx.datastore:datastore-preferences:1.1.1")
// Retrofit (para el futuro backend — declarar aunque no se use aún)
implementation("com.squareup.retrofit2:retrofit:2.11.0")
implementation("com.squareup.retrofit2:converter-moshi:2.11.0")
implementation("com.squareup.okhttp3:okhttp:4.12.0")
implementation("com.squareup.moshi:moshi-kotlin:1.15.1")
```

Permisos: `INTERNET` (para el futuro backend).

---

## COMPORTAMIENTOS CLAVE

1. **Todo funciona offline con Room.** La app es 100% usable sin backend: login, catálogo, alquiler, lector, favoritos — todo persiste localmente.
2. **Repository intercambiable:** al poner `USE_REMOTE = true` (futuro), la app usará el backend sin cambiar UI.
3. **Lector funcional:** temas claro/oscuro/sepia en tiempo real, tamaño de fuente ajustable, progreso guardado, navegación por capítulos, marcadores.
4. **Audiolibro simulado:** interfaz pulida con play/pausa y progreso falso animado.
5. **Alquilar un libro:** lo mueve a "Alquilados/Activos" con fecha de vencimiento calculada (+7 días), y habilita Leer/Escuchar.
6. **Animaciones:** transiciones suaves entre pantallas (tipo Netflix), `AnimatedVisibility`, efectos en el detalle épico.

---

## NOTAS FINALES PARA CLAUDE CODE

1. Analiza primero los wireframes en `docs/` (versión a color = diseño final, versión gris = estructura).
2. Genera el proyecto completo y compilable, funcionando 100% offline con Room.
3. Deja la capa `remote/` y `RemoteDataSource` esbozadas pero inactivas, con comentarios claros de cómo activarlas cuando el backend esté listo.
4. Toda la UI en español, tema oscuro púrpura, estética moderna tipo Netflix.
5. El lector de libros DEBE funcionar de verdad (temas, progreso, capítulos). El audiolibro es solo interfaz simulada.
6. Usa datos de ejemplo realistas precargados en Room (los 7 libros listados).
7. Verifica que compile con `./gradlew assembleDebug`.
8. Crea un `README.md` explicando la arquitectura Repository y cómo conectar el backend en el futuro (cambiar `USE_REMOTE` y completar `RemoteDataSource`).
9. Crea un `CONTRATO_API.md` con los modelos de datos (Book, RentedBook, etc.) para compartir con el compañero de backend.
```
