package com.biblioteca.data.local.dao

import androidx.room.Dao
import androidx.room.Embedded
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Relation
import androidx.room.Transaction
import com.biblioteca.data.local.entity.BookEntity
import com.biblioteca.data.local.entity.RentedBookEntity
import com.biblioteca.data.model.RentedBook
import kotlinx.coroutines.flow.Flow

/** Alquiler + su libro (JOIN vía @Relation). */
data class RentalWithBook(
    @Embedded val rental: RentedBookEntity,
    @Relation(parentColumn = "bookId", entityColumn = "id")
    val book: BookEntity
) {
    fun toDomain() = RentedBook(
        id = rental.id,
        book = book.toDomain(),
        rentDate = rental.rentDate,
        dueDate = rental.dueDate,
        status = rental.status,
        progressPercent = rental.progressPercent
    )
}

@Dao
interface RentedBookDao {

    @Transaction
    @Query("SELECT * FROM rented_books ORDER BY rentDate DESC")
    fun observeAll(): Flow<List<RentalWithBook>>

    @Transaction
    @Query("SELECT * FROM rented_books WHERE status = :status ORDER BY rentDate DESC")
    fun observeByStatus(status: String): Flow<List<RentalWithBook>>

    @Query("SELECT * FROM rented_books WHERE bookId = :bookId AND status = 'active' LIMIT 1")
    fun observeActiveRentalForBook(bookId: String): Flow<RentedBookEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(rental: RentedBookEntity)

    @Query("UPDATE rented_books SET status = 'history' WHERE id = :rentalId")
    suspend fun moveToHistory(rentalId: String)

    @Query("UPDATE rented_books SET progressPercent = :percent WHERE bookId = :bookId AND status = 'active'")
    suspend fun updateProgress(bookId: String, percent: Int)
}
