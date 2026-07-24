package com.biblioteca.data.repository

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import com.biblioteca.config.DataConfig
import com.biblioteca.data.datasource.BookDataSource
import com.biblioteca.data.datasource.LocalDataSource
import com.biblioteca.data.datasource.RemoteDataSource
import com.biblioteca.data.local.dao.ChapterDao
import com.biblioteca.data.local.entity.BookmarkEntity
import com.biblioteca.data.local.entity.ReadingProgressEntity
import com.biblioteca.data.model.Bookmark
import com.biblioteca.data.model.Chapter
import com.biblioteca.data.model.ReadingProgress
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

/** Preferencias visuales del lector (persisten en DataStore). */
data class ReaderPrefs(
    val theme: String = "dark",      // "light" | "dark" | "sepia"
    val fontSize: Float = 18f,       // sp
    val serifFont: Boolean = true
)

/**
 * Repositorio del lector: capítulos, progreso, marcadores y preferencias.
 * Los capítulos vienen de la fuente intercambiable (Room hoy, API mañana);
 * el progreso, marcadores y preferencias son SIEMPRE locales (estado del dispositivo).
 */
@Singleton
class ReaderRepository @Inject constructor(
    private val local: LocalDataSource,
    private val remote: RemoteDataSource,
    private val chapterDao: ChapterDao,
    private val dataStore: DataStore<Preferences>
) {
    private val source: BookDataSource
        get() = if (DataConfig.USE_REMOTE) remote else local

    fun observeChapters(bookId: String): Flow<List<Chapter>> = source.observeChapters(bookId)

    // ---------- Progreso de lectura ----------

    fun observeProgress(bookId: String): Flow<ReadingProgress?> =
        chapterDao.observeProgress(bookId).map { it?.toDomain() }

    suspend fun getProgress(bookId: String): ReadingProgress? =
        chapterDao.getProgress(bookId)?.toDomain()

    suspend fun saveProgress(bookId: String, chapterNumber: Int, scrollPosition: Int, percentRead: Int) {
        chapterDao.saveProgress(
            ReadingProgressEntity(
                bookId = bookId,
                chapterNumber = chapterNumber,
                scrollPosition = scrollPosition,
                percentRead = percentRead.coerceIn(0, 100),
                updatedAt = System.currentTimeMillis()
            )
        )
    }

    // ---------- Marcadores ----------

    fun observeBookmarks(bookId: String): Flow<List<Bookmark>> =
        chapterDao.observeBookmarks(bookId).map { list -> list.map { it.toDomain() } }

    suspend fun addBookmark(bookId: String, chapterNumber: Int, chapterTitle: String, positionLabel: String) {
        chapterDao.insertBookmark(
            BookmarkEntity(
                bookId = bookId,
                chapterNumber = chapterNumber,
                chapterTitle = chapterTitle,
                positionLabel = positionLabel,
                createdAt = System.currentTimeMillis()
            )
        )
    }

    suspend fun deleteBookmark(bookmarkId: Long) = chapterDao.deleteBookmark(bookmarkId)

    // ---------- Preferencias del lector ----------

    val readerPrefs: Flow<ReaderPrefs> = dataStore.data.map { prefs ->
        ReaderPrefs(
            theme = prefs[KEY_THEME] ?: "dark",
            fontSize = prefs[KEY_FONT_SIZE] ?: 18f,
            serifFont = prefs[KEY_SERIF] ?: true
        )
    }

    suspend fun setTheme(theme: String) {
        dataStore.edit { it[KEY_THEME] = theme }
    }

    suspend fun setFontSize(size: Float) {
        dataStore.edit { it[KEY_FONT_SIZE] = size.coerceIn(14f, 26f) }
    }

    suspend fun setSerifFont(serif: Boolean) {
        dataStore.edit { it[KEY_SERIF] = serif }
    }

    private companion object {
        val KEY_THEME = stringPreferencesKey("reader_theme")
        val KEY_FONT_SIZE = floatPreferencesKey("reader_font_size")
        val KEY_SERIF = booleanPreferencesKey("reader_serif")
    }
}
