package com.biblioteca.ui.screens.reader

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.biblioteca.data.model.Book
import com.biblioteca.data.model.Bookmark
import com.biblioteca.data.model.Chapter
import com.biblioteca.data.repository.BookRepository
import com.biblioteca.data.repository.ReaderRepository
import com.biblioteca.data.repository.ReaderPrefs
import com.biblioteca.data.repository.RentalRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlin.math.roundToInt

@HiltViewModel
class ReaderViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    bookRepository: BookRepository,
    private val readerRepository: ReaderRepository,
    private val rentalRepository: RentalRepository
) : ViewModel() {

    val bookId: String = checkNotNull(savedStateHandle["bookId"])

    val book: StateFlow<Book?> = bookRepository.observeBook(bookId)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    val chapters: StateFlow<List<Chapter>> = readerRepository.observeChapters(bookId)
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val prefs: StateFlow<ReaderPrefs> = readerRepository.readerPrefs
        .stateIn(viewModelScope, SharingStarted.Eagerly, ReaderPrefs())

    val bookmarks: StateFlow<List<Bookmark>> = readerRepository.observeBookmarks(bookId)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    private val _currentChapterIndex = MutableStateFlow(0)
    val currentChapterIndex: StateFlow<Int> = _currentChapterIndex.asStateFlow()

    /** Posición de scroll a restaurar al abrir el capítulo (consumida una vez). */
    private val _pendingScrollRestore = MutableStateFlow<Int?>(null)
    val pendingScrollRestore: StateFlow<Int?> = _pendingScrollRestore.asStateFlow()

    /** Fracción leída del capítulo actual (0f..1f), reportada por el scroll. */
    private val _chapterFraction = MutableStateFlow(0f)

    val currentChapter: StateFlow<Chapter?> = combine(chapters, _currentChapterIndex) { list, index ->
        list.getOrNull(index)
    }.stateIn(viewModelScope, SharingStarted.Eagerly, null)

    /** % leído del libro completo. */
    val percentRead: StateFlow<Int> = combine(
        chapters, _currentChapterIndex, _chapterFraction
    ) { list, index, fraction ->
        if (list.isEmpty()) 0
        else (((index + fraction) / list.size) * 100).roundToInt().coerceIn(0, 100)
    }.stateIn(viewModelScope, SharingStarted.Eagerly, 0)

    /** Minutos restantes estimados (≈200 palabras por minuto). */
    val minutesRemaining: StateFlow<Int> = combine(
        chapters, _currentChapterIndex, _chapterFraction
    ) { list, index, fraction ->
        val remainingWords = list.mapIndexed { i, chapter ->
            val words = chapter.content.split(Regex("\\s+")).size
            when {
                i < index -> 0.0
                i == index -> words * (1.0 - fraction)
                else -> words.toDouble()
            }
        }.sum()
        (remainingWords / 200).roundToInt().coerceAtLeast(0)
    }.stateIn(viewModelScope, SharingStarted.Eagerly, 0)

    private var saveJob: Job? = null

    init {
        // Restaurar capítulo y posición guardados
        viewModelScope.launch {
            val progress = readerRepository.getProgress(bookId) ?: return@launch
            val list = chapters.first { it.isNotEmpty() }
            val index = list.indexOfFirst { it.number == progress.chapterNumber }
            if (index >= 0) {
                _currentChapterIndex.value = index
                _pendingScrollRestore.value = progress.scrollPosition
            }
        }
    }

    fun consumeScrollRestore() {
        _pendingScrollRestore.value = null
    }

    /** Llamado (con debounce) desde el scroll del lector. */
    fun onScroll(scrollPosition: Int, maxScroll: Int) {
        _chapterFraction.value =
            if (maxScroll <= 0) 1f else (scrollPosition.toFloat() / maxScroll).coerceIn(0f, 1f)
        saveJob?.cancel()
        saveJob = viewModelScope.launch {
            delay(400)
            persistProgress(scrollPosition)
        }
    }

    private suspend fun persistProgress(scrollPosition: Int) {
        val chapter = currentChapter.value ?: return
        val percent = percentRead.value
        readerRepository.saveProgress(bookId, chapter.number, scrollPosition, percent)
        rentalRepository.updateProgress(bookId, percent)
    }

    fun selectChapter(index: Int) {
        val list = chapters.value
        if (index in list.indices && index != _currentChapterIndex.value) {
            _currentChapterIndex.value = index
            _chapterFraction.value = 0f
            _pendingScrollRestore.value = 0
            viewModelScope.launch { persistProgress(0) }
        }
    }

    fun nextChapter() = selectChapter(_currentChapterIndex.value + 1)

    fun previousChapter() = selectChapter(_currentChapterIndex.value - 1)

    // ---------- Preferencias visuales ----------

    fun setTheme(theme: String) = viewModelScope.launch { readerRepository.setTheme(theme) }

    fun setFontSize(size: Float) = viewModelScope.launch { readerRepository.setFontSize(size) }

    fun setSerifFont(serif: Boolean) = viewModelScope.launch { readerRepository.setSerifFont(serif) }

    // ---------- Marcadores ----------

    fun addBookmarkAtCurrentPosition() {
        val chapter = currentChapter.value ?: return
        val fractionPercent = (_chapterFraction.value * 100).roundToInt()
        viewModelScope.launch {
            readerRepository.addBookmark(
                bookId = bookId,
                chapterNumber = chapter.number,
                chapterTitle = chapter.title,
                positionLabel = "$fractionPercent% del capítulo"
            )
        }
    }

    fun deleteBookmark(bookmarkId: Long) =
        viewModelScope.launch { readerRepository.deleteBookmark(bookmarkId) }

    fun goToBookmark(bookmark: Bookmark) {
        val index = chapters.value.indexOfFirst { it.number == bookmark.chapterNumber }
        if (index >= 0) selectChapter(index)
    }
}
