package com.biblioteca.ui.screens.rented

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.biblioteca.data.model.RentedBook
import com.biblioteca.data.repository.RentalRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import javax.inject.Inject

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class RentedViewModel @Inject constructor(
    rentalRepository: RentalRepository
) : ViewModel() {

    /** 0 = Activos, 1 = Historial. */
    private val _selectedTab = MutableStateFlow(0)
    val selectedTab: StateFlow<Int> = _selectedTab.asStateFlow()

    private val _query = MutableStateFlow("")
    val query: StateFlow<String> = _query.asStateFlow()

    val rentals: StateFlow<List<RentedBook>> = _selectedTab
        .flatMapLatest { tab ->
            if (tab == 0) rentalRepository.observeActive() else rentalRepository.observeHistory()
        }
        .combine(_query) { rentals, query ->
            if (query.isBlank()) rentals
            else rentals.filter {
                it.book.title.contains(query, ignoreCase = true) ||
                    it.book.author.contains(query, ignoreCase = true)
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun selectTab(index: Int) = _selectedTab.update { index }

    fun onQueryChange(value: String) = _query.update { value }
}
