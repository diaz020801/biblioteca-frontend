package com.biblioteca.data.remote.dto

import com.biblioteca.data.model.Book
import com.biblioteca.data.model.Category
import com.biblioteca.data.model.Chapter
import com.biblioteca.data.model.RentedBook
import com.biblioteca.data.model.User

/**
 * DTOs del backend real — coinciden 1:1 con los schemas de api-docs.json
 * (BookResponse, CategoryResponse, ChapterResponse, RentedBookResponse,
 * AuthResponse, UserResponse, MeResponse, BookmarkResponse y los requests).
 *
 * Los campos que el backend marca como opcionales son nullable aquí y se
 * resuelven con valores por defecto al mapear a dominio.
 */

// ---------- Respuestas ----------

data class BookDto(
    val id: String,
    val title: String,
    val author: String,
    val category: String,
    val coverUrl: String? = null,
    val rating: Double,
    val ratingCount: Int,
    val publicationYear: Int? = null,
    val pages: Int? = null,
    val timesRented: Int,
    val synopsis: String? = null,
    val isFavorite: Boolean = false
) {
    fun toDomain() = Book(
        id = id,
        title = title,
        author = author,
        category = category,
        coverUrl = coverUrl.orEmpty(),
        rating = rating.toFloat(),
        ratingCount = ratingCount,
        publicationYear = publicationYear ?: 0,
        pages = pages ?: 0,
        timesRented = timesRented,
        synopsis = synopsis.orEmpty(),
        isFavorite = isFavorite
    )
}

data class CategoryDto(
    val id: String,
    val name: String,
    val iconName: String? = null,
    val bookCount: Long
) {
    fun toDomain() = Category(id, name, iconName.orEmpty(), bookCount.toInt())
}

data class ChapterDto(
    val id: String,
    val bookId: String,
    val number: Int,
    val title: String? = null,
    val content: String? = null
) {
    fun toDomain() = Chapter(id, bookId, number, title.orEmpty(), content.orEmpty())
}

data class RentedBookDto(
    val id: String,
    val book: BookDto,
    val rentDate: Long,
    val dueDate: Long,
    val status: String,
    val progressPercent: Int = 0
) {
    fun toDomain() = RentedBook(id, book.toDomain(), rentDate, dueDate, status, progressPercent)
}

data class UserDto(
    val id: String,
    val email: String,
    val name: String
) {
    fun toDomain() = User(id, email, name)
}

data class AuthResponseDto(
    val token: String,
    val user: UserDto
)

data class MeResponseDto(
    val user: UserDto
)

data class BookmarkDto(
    val id: String,
    val chapterId: String,
    val position: Int,
    val createdAt: Long
)

// ---------- Requests ----------

data class LoginRequestDto(
    val email: String,
    val password: String
)

data class RegisterRequestDto(
    val email: String,
    val name: String,
    val password: String
)

data class RentRequestDto(
    val bookId: String
)

data class FavoriteRequestDto(
    val bookId: String
)

data class BookmarkRequestDto(
    val chapterId: String,
    val position: Int
)

data class ProgressRequestDto(
    val progressPercent: Int
)
