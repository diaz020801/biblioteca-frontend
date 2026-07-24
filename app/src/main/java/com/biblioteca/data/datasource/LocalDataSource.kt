package com.biblioteca.data.datasource

import com.biblioteca.data.local.ChapterContentLoader
import com.biblioteca.data.local.dao.BookDao
import com.biblioteca.data.local.dao.RentedBookDao
import com.biblioteca.data.local.dao.ChapterDao
import com.biblioteca.data.local.entity.RentedBookEntity
import com.biblioteca.data.model.Book
import com.biblioteca.data.model.Category
import com.biblioteca.data.model.Chapter
import com.biblioteca.data.model.RentedBook
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.UUID
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Fuente de datos LOCAL (Room) — ACTIVA hoy.
 * Simula el backend: todos los datos viven en SQLite con la precarga de SeedData.
 */
@Singleton
class LocalDataSource @Inject constructor(
    private val bookDao: BookDao,
    private val rentedBookDao: RentedBookDao,
    private val chapterDao: ChapterDao,
    private val contentLoader: ChapterContentLoader
) : BookDataSource {

    override fun observeBooks(): Flow<List<Book>> =
        bookDao.observeAll().map { list -> list.map { it.toDomain() } }

    override fun observeBook(bookId: String): Flow<Book?> =
        bookDao.observeById(bookId).map { it?.toDomain() }

    override fun observeCategories(): Flow<List<Category>> =
        bookDao.observeCategories().map { list -> list.map { it.toDomain() } }

    override fun observeChapters(bookId: String): Flow<List<Chapter>> =
        chapterDao.observeChapters(bookId).map { list ->
            list.map { entity ->
                // Resuelve referencias "asset://..." leyendo el .txt de assets/
                Chapter(
                    id = entity.id,
                    bookId = entity.bookId,
                    number = entity.number,
                    title = entity.title,
                    content = contentLoader.resolve(entity.content)
                )
            }
        }

    override fun observeRentals(status: String): Flow<List<RentedBook>> =
        rentedBookDao.observeByStatus(status).map { list -> list.map { it.toDomain() } }

    override fun observeAllRentals(): Flow<List<RentedBook>> =
        rentedBookDao.observeAll().map { list -> list.map { it.toDomain() } }

    override fun observeIsRented(bookId: String): Flow<Boolean> =
        rentedBookDao.observeActiveRentalForBook(bookId).map { it != null }

    override suspend fun rentBook(bookId: String) {
        val now = System.currentTimeMillis()
        rentedBookDao.insert(
            RentedBookEntity(
                id = "rental-${UUID.randomUUID()}",
                bookId = bookId,
                rentDate = now,
                dueDate = now + TimeUnit.DAYS.toMillis(7),   // vencimiento a +7 días
                status = "active",
                progressPercent = 0
            )
        )
        bookDao.incrementTimesRented(bookId)
    }

    override suspend fun toggleFavorite(bookId: String) {
        val book = bookDao.getById(bookId) ?: return
        bookDao.setFavorite(bookId, !book.isFavorite)
    }

    override suspend fun updateRentalProgress(bookId: String, percent: Int) {
        rentedBookDao.updateProgress(bookId, percent.coerceIn(0, 100))
    }
}
