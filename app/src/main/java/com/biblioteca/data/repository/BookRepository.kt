package com.biblioteca.data.repository

import com.biblioteca.config.DataConfig
import com.biblioteca.data.datasource.BookDataSource
import com.biblioteca.data.datasource.LocalDataSource
import com.biblioteca.data.datasource.RemoteDataSource
import com.biblioteca.data.model.Book
import com.biblioteca.data.model.Category
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Repositorio de libros y categorías.
 * Elige la fuente de datos según DataConfig.USE_REMOTE — la UI nunca lo nota.
 */
@Singleton
class BookRepository @Inject constructor(
    private val local: LocalDataSource,
    private val remote: RemoteDataSource
) {
    private val source: BookDataSource
        get() = if (DataConfig.USE_REMOTE) remote else local

    fun observeBooks(): Flow<List<Book>> = source.observeBooks()

    fun observeBook(bookId: String): Flow<Book?> = source.observeBook(bookId)

    fun observeCategories(): Flow<List<Category>> = source.observeCategories()

    suspend fun toggleFavorite(bookId: String) = source.toggleFavorite(bookId)
}
