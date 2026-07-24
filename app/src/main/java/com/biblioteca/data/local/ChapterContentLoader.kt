package com.biblioteca.data.local

import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Resuelve el contenido real de un capítulo.
 *
 * Convención: si `content` empieza con "asset://", el texto se lee del archivo
 * indicado dentro de app/src/main/assets/ (ej. "asset://chapters/cuentos_selva/1.txt").
 * En caso contrario, `content` ya es el texto del capítulo (placeholder local hoy,
 * o el texto devuelto por el backend en el futuro).
 *
 * Así los textos largos viven fuera del código Kotlin y pueden reemplazarse por
 * obras reales de dominio público sin recompilar la lógica.
 */
@Singleton
class ChapterContentLoader @Inject constructor(
    @ApplicationContext private val context: Context
) {
    suspend fun resolve(rawContent: String): String = withContext(Dispatchers.IO) {
        if (!rawContent.startsWith(ASSET_PREFIX)) return@withContext rawContent
        val path = rawContent.removePrefix(ASSET_PREFIX)
        runCatching {
            context.assets.open(path).bufferedReader(Charsets.UTF_8).use { it.readText() }
        }.getOrElse {
            "No se pudo cargar el contenido del capítulo ($path). " +
                "Verifica que el archivo exista en assets/."
        }
    }

    companion object {
        const val ASSET_PREFIX = "asset://"
    }
}
