package com.biblioteca.data.model

/**
 * MODELOS DE DOMINIO — Contrato de datos compartido con el backend.
 * Ver CONTRATO_API.md en la raíz del proyecto.
 */

data class Book(
    val id: String,
    val title: String,
    val author: String,
    val category: String,          // "Ciencia Ficción", "Novela", etc.
    val coverUrl: String,          // URL o nombre de archivo local
    val rating: Float,             // 4.6
    val ratingCount: Int,          // 120
    val publicationYear: Int,      // 1949
    val pages: Int,                // 328
    val timesRented: Int,          // 235
    val synopsis: String,          // "Introducción" del libro
    val isFavorite: Boolean = false
)

data class Category(
    val id: String,
    val name: String,              // "Tragedia"
    val iconName: String,          // clave para mapear a un ícono
    val bookCount: Int             // 32
)

data class RentedBook(
    val id: String,
    val book: Book,
    val rentDate: Long,            // fecha de alquiler (epoch millis)
    val dueDate: Long,             // fecha de vencimiento (epoch millis)
    val status: String,            // "active" | "history"
    val progressPercent: Int = 0   // % leído
)

data class Chapter(
    val id: String,
    val bookId: String,
    val number: Int,
    val title: String,             // "Capítulo 3"
    val content: String            // texto completo del capítulo
)

data class User(
    val id: String,
    val email: String,
    val name: String
)

/** Progreso de lectura persistido localmente (posición + capítulo actual). */
data class ReadingProgress(
    val bookId: String,
    val chapterNumber: Int,
    val scrollPosition: Int,
    val percentRead: Int
)

/** Marcador guardado por el usuario dentro del lector. */
data class Bookmark(
    val id: Long,
    val bookId: String,
    val chapterNumber: Int,
    val chapterTitle: String,
    val positionLabel: String,
    val createdAt: Long
)
