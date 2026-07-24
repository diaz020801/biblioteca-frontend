package com.biblioteca.di

import android.content.Context
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.biblioteca.data.local.BibliotecaDatabase
import com.biblioteca.data.local.SeedData
import com.biblioteca.data.local.dao.BookDao
import com.biblioteca.data.local.dao.ChapterDao
import com.biblioteca.data.local.dao.RentedBookDao
import com.biblioteca.data.local.dao.UserDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): BibliotecaDatabase {
        lateinit var database: BibliotecaDatabase
        database = Room.databaseBuilder(context, BibliotecaDatabase::class.java, "biblioteca.db")
            .addCallback(object : RoomDatabase.Callback() {
                // Precarga de datos de ejemplo la primera vez que se crea la BD
                override fun onCreate(db: SupportSQLiteDatabase) {
                    super.onCreate(db)
                    CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
                        SeedData.seed(database)
                    }
                }
            })
            .build()
        return database
    }

    @Provides
    fun provideBookDao(db: BibliotecaDatabase): BookDao = db.bookDao()

    @Provides
    fun provideRentedBookDao(db: BibliotecaDatabase): RentedBookDao = db.rentedBookDao()

    @Provides
    fun provideChapterDao(db: BibliotecaDatabase): ChapterDao = db.chapterDao()

    @Provides
    fun provideUserDao(db: BibliotecaDatabase): UserDao = db.userDao()
}
