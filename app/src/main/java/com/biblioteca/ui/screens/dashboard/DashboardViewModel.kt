package com.biblioteca.ui.screens.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.biblioteca.data.model.Book
import com.biblioteca.data.model.Category
import com.biblioteca.data.repository.BookRepository
import com.biblioteca.data.repository.RentalRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

/** Elemento de "Actividad reciente": libro + fecha asociada. */
data class RecentActivity(
    val book: Book,
    val date: Long
)

@HiltViewModel
class DashboardViewModel @Inject constructor(
    bookRepository: BookRepository,
    rentalRepository: RentalRepository
) : ViewModel() {

    val categories: StateFlow<List<Category>> = bookRepository.observeCategories()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    /**
     * Actividad reciente: los últimos alquileres; si hay pocos, se completa con
     * libros del catálogo para que la sección nunca quede vacía.
     */
    val recentActivity: StateFlow<List<RecentActivity>> = combine(
        rentalRepository.observeAll(),
        bookRepository.observeBooks()
    ) { rentals, books ->
        val fromRentals = rentals.take(3).map { RecentActivity(it.book, it.rentDate) }
        val rentedIds = fromRentals.map { it.book.id }.toSet()
        val filler = books
            .filter { it.id !in rentedIds }
            .take((3 - fromRentals.size).coerceAtLeast(0))
            .map { RecentActivity(it, System.currentTimeMillis()) }
        fromRentals + filler
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
}
