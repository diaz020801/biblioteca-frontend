package com.biblioteca.data.repository

import com.biblioteca.config.DataConfig
import com.biblioteca.data.datasource.BookDataSource
import com.biblioteca.data.datasource.LocalDataSource
import com.biblioteca.data.datasource.RemoteDataSource
import com.biblioteca.data.model.RentedBook
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Repositorio de alquileres. Misma lógica de fuente intercambiable que BookRepository.
 */
@Singleton
class RentalRepository @Inject constructor(
    private val local: LocalDataSource,
    private val remote: RemoteDataSource
) {
    private val source: BookDataSource
        get() = if (DataConfig.USE_REMOTE) remote else local

    fun observeActive(): Flow<List<RentedBook>> = source.observeRentals("active")

    fun observeHistory(): Flow<List<RentedBook>> = source.observeRentals("history")

    fun observeAll(): Flow<List<RentedBook>> = source.observeAllRentals()

    fun observeIsRented(bookId: String): Flow<Boolean> = source.observeIsRented(bookId)

    suspend fun rentBook(bookId: String) = source.rentBook(bookId)

    suspend fun updateProgress(bookId: String, percent: Int) =
        source.updateRentalProgress(bookId, percent)
}
