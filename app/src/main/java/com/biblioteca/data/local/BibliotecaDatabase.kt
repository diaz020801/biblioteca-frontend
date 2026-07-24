package com.biblioteca.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.biblioteca.data.local.dao.BookDao
import com.biblioteca.data.local.dao.ChapterDao
import com.biblioteca.data.local.dao.RentedBookDao
import com.biblioteca.data.local.dao.UserDao
import com.biblioteca.data.local.entity.BookEntity
import com.biblioteca.data.local.entity.BookmarkEntity
import com.biblioteca.data.local.entity.CategoryEntity
import com.biblioteca.data.local.entity.ChapterEntity
import com.biblioteca.data.local.entity.ReadingProgressEntity
import com.biblioteca.data.local.entity.RentedBookEntity
import com.biblioteca.data.local.entity.UserEntity

/**
 * Base de datos Room. Hoy actúa como "backend local": simula lo que en el futuro
 * devolverá la API REST del compañero de backend.
 *
 * La precarga de datos de ejemplo se hace en DatabaseModule mediante un
 * RoomDatabase.Callback que llama a [SeedData.seed] la primera vez que se crea la BD.
 */
@Database(
    entities = [
        BookEntity::class,
        CategoryEntity::class,
        RentedBookEntity::class,
        ChapterEntity::class,
        UserEntity::class,
        ReadingProgressEntity::class,
        BookmarkEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class BibliotecaDatabase : RoomDatabase() {
    abstract fun bookDao(): BookDao
    abstract fun rentedBookDao(): RentedBookDao
    abstract fun chapterDao(): ChapterDao
    abstract fun userDao(): UserDao
}
