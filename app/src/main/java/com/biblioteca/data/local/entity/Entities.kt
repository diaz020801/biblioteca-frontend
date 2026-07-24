package com.biblioteca.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.biblioteca.data.model.Book
import com.biblioteca.data.model.Bookmark
import com.biblioteca.data.model.Category
import com.biblioteca.data.model.Chapter
import com.biblioteca.data.model.ReadingProgress
import com.biblioteca.data.model.User

@Entity(tableName = "books")
data class BookEntity(
    @PrimaryKey val id: String,
    val title: String,
    val author: String,
    val category: String,
    val coverUrl: String,
    val rating: Float,
    val ratingCount: Int,
    val publicationYear: Int,
    val pages: Int,
    val timesRented: Int,
    val synopsis: String,
    val isFavorite: Boolean = false
) {
    fun toDomain() = Book(
        id, title, author, category, coverUrl, rating, ratingCount,
        publicationYear, pages, timesRented, synopsis, isFavorite
    )
}

@Entity(tableName = "categories")
data class CategoryEntity(
    @PrimaryKey val id: String,
    val name: String,
    val iconName: String,
    val bookCount: Int
) {
    fun toDomain() = Category(id, name, iconName, bookCount)
}

@Entity(tableName = "rented_books")
data class RentedBookEntity(
    @PrimaryKey val id: String,
    val bookId: String,
    val rentDate: Long,
    val dueDate: Long,
    val status: String,            // "active" | "history"
    val progressPercent: Int = 0
)

@Entity(tableName = "chapters")
data class ChapterEntity(
    @PrimaryKey val id: String,
    val bookId: String,
    val number: Int,
    val title: String,
    val content: String
) {
    fun toDomain() = Chapter(id, bookId, number, title, content)
}

@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey val id: String,
    val email: String,
    val name: String,
    val passwordHash: String       // SHA-256 de la contraseña
) {
    fun toDomain() = User(id, email, name)
}

@Entity(tableName = "reading_progress")
data class ReadingProgressEntity(
    @PrimaryKey val bookId: String,
    val chapterNumber: Int,
    val scrollPosition: Int,
    val percentRead: Int,
    val updatedAt: Long
) {
    fun toDomain() = ReadingProgress(bookId, chapterNumber, scrollPosition, percentRead)
}

@Entity(tableName = "bookmarks")
data class BookmarkEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val bookId: String,
    val chapterNumber: Int,
    val chapterTitle: String,
    val positionLabel: String,
    val createdAt: Long
) {
    fun toDomain() = Bookmark(id, bookId, chapterNumber, chapterTitle, positionLabel, createdAt)
}
