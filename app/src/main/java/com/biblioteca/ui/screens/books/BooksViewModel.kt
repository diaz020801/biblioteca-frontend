package com.biblioteca.ui.screens.books

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.biblioteca.data.model.Book
import com.biblioteca.data.repository.BookRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import javax.inject.Inject

data class BookFilters(
    val category: String? = null,
    val author: String? = null,
    val minRating: Float = 0f
) {
    val isActive: Boolean get() = category != null || author != null || minRating > 0f
}

@HiltViewModel
class BooksViewModel @Inject constructor(
    bookRepository: BookRepository
) : ViewModel() {

    private val _query = MutableStateFlow("")
    val query: StateFlow<String> = _query.asStateFlow()

    private val _filters = MutableStateFlow(BookFilters())
    val filters: StateFlow<BookFilters> = _filters.asStateFlow()

    private val allBooks = bookRepository.observeBooks()

    /** Lista de autores disponible para el filtro. */
    val authors: StateFlow<List<String>> = allBooks
        .combine(_query) { books, _ -> books.map { it.author }.distinct().sorted() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val books: StateFlow<List<Book>> = combine(allBooks, _query, _filters) { books, query, filters ->
        books.filter { book ->
            val matchesQuery = query.isBlank() ||
                book.title.contains(query, ignoreCase = true) ||
                book.author.contains(query, ignoreCase = true) ||
                book.category.contains(query, ignoreCase = true)
            val matchesCategory = filters.category == null || book.category == filters.category
            val matchesAuthor = filters.author == null || book.author == filters.author
            val matchesRating = book.rating >= filters.minRating
            matchesQuery && matchesCategory && matchesAuthor && matchesRating
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun onQueryChange(value: String) = _query.update { value }

    fun setCategory(category: String?) = _filters.update { it.copy(category = category) }

    fun setAuthor(author: String?) = _filters.update { it.copy(author = author) }

    fun setMinRating(rating: Float) = _filters.update { it.copy(minRating = rating) }

    fun clearFilters() = _filters.update { BookFilters() }
}
