package com.biblioteca.ui.screens.detail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.biblioteca.data.model.Book
import com.biblioteca.data.repository.BookRepository
import com.biblioteca.data.repository.RentalRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class BookDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val bookRepository: BookRepository,
    private val rentalRepository: RentalRepository
) : ViewModel() {

    val bookId: String = checkNotNull(savedStateHandle["bookId"])

    val book: StateFlow<Book?> = bookRepository.observeBook(bookId)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    /** true si hay un alquiler activo → se muestran los botones Leer / Escuchar. */
    val isRented: StateFlow<Boolean> = rentalRepository.observeIsRented(bookId)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), false)

    fun rentBook() {
        viewModelScope.launch { rentalRepository.rentBook(bookId) }
    }

    fun toggleFavorite() {
        viewModelScope.launch { bookRepository.toggleFavorite(bookId) }
    }
}
