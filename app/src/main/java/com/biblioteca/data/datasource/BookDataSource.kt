package com.biblioteca.data.datasource

import com.biblioteca.data.model.Book
import com.biblioteca.data.model.Category
import com.biblioteca.data.model.Chapter
import com.biblioteca.data.model.RentedBook
import kotlinx.coroutines.flow.Flow

/**
 * Contrato común de la fuente de datos de la biblioteca.
 *
 * Implementaciones:
 *  - [LocalDataSource]  → Room, ACTIVA hoy (la app funciona 100% offline).
 *  - [RemoteDataSource] → Retrofit, stub para el futuro backend del compañero.
 *
 * Los Repository eligen una u otra según [com.biblioteca.config.DataConfig.USE_REMOTE],
 * de modo que la UI y los ViewModels nunca cambian.
 */
interface BookDataSource {

    fun observeBooks(): Flow<List<Book>>

    fun observeBook(bookId: String): Flow<Book?>

    fun observeCategories(): Flow<List<Category>>

    fun observeChapters(bookId: String): Flow<List<Chapter>>

    /** Alquileres por estado: "active" u "history". */
    fun observeRentals(status: String): Flow<List<RentedBook>>

    fun observeAllRentals(): Flow<List<RentedBook>>

    /** true si el libro tiene un alquiler activo (habilita Leer/Escuchar). */
    fun observeIsRented(bookId: String): Flow<Boolean>

    /** Alquila el libro: crea el registro activo con vencimiento a +7 días. */
    suspend fun rentBook(bookId: String)

    suspend fun toggleFavorite(bookId: String)

    /** Actualiza el % leído del alquiler activo del libro. */
    suspend fun updateRentalProgress(bookId: String, percent: Int)
}
