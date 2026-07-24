package com.biblioteca.config

/**
 * Configuración central de la fuente de datos.
 *
 * USE_REMOTE = true  → RemoteDataSource (Retrofit contra el backend Spring Boot).
 * USE_REMOTE = false → LocalDataSource (Room con datos precargados, 100% offline).
 * Ninguna pantalla ni ViewModel cambia al alternar el flag.
 */
object DataConfig {
    const val USE_REMOTE = true
    const val API_BASE_URL = "http://10.0.2.2:8080/"  // localhost del backend (visto desde el emulador)
}
