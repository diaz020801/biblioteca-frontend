package com.biblioteca.ui.screens.audiobook

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.biblioteca.data.model.Book
import com.biblioteca.data.model.Chapter
import com.biblioteca.data.repository.BookRepository
import com.biblioteca.data.repository.ReaderRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * Reproductor de audiolibro SIMULADO (según lo acordado: solo interfaz).
 * El tiempo avanza con un timer falso; no se reproduce audio real.
 *
 * INTEGRACIÓN FUTURA: aquí se conectaría un reproductor real —
 * ExoPlayer/MediaPlayer con archivos de audio del backend, o el motor
 * TextToSpeech leyendo el contenido del capítulo — reemplazando el timer
 * de [play] por los callbacks de posición del reproductor.
 */
@HiltViewModel
class AudiobookViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    bookRepository: BookRepository,
    readerRepository: ReaderRepository
) : ViewModel() {

    val bookId: String = checkNotNull(savedStateHandle["bookId"])

    val book: StateFlow<Book?> = bookRepository.observeBook(bookId)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    val chapters: StateFlow<List<Chapter>> = readerRepository.observeChapters(bookId)
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    private val _chapterIndex = MutableStateFlow(0)
    val chapterIndex: StateFlow<Int> = _chapterIndex.asStateFlow()

    val currentChapter: StateFlow<Chapter?> = combine(chapters, _chapterIndex) { list, index ->
        list.getOrNull(index)
    }.stateIn(viewModelScope, SharingStarted.Eagerly, null)

    /** Duración simulada del capítulo: 32:45. */
    val durationSeconds = 32 * 60 + 45

    private val _positionSeconds = MutableStateFlow(0)
    val positionSeconds: StateFlow<Int> = _positionSeconds.asStateFlow()

    private val _isPlaying = MutableStateFlow(false)
    val isPlaying: StateFlow<Boolean> = _isPlaying.asStateFlow()

    private val _speed = MutableStateFlow(1.0f)
    val speed: StateFlow<Float> = _speed.asStateFlow()

    private var timerJob: Job? = null

    fun togglePlay() {
        if (_isPlaying.value) pause() else play()
    }

    private fun play() {
        _isPlaying.value = true
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            // Timer falso: avanza el tiempo según la velocidad elegida
            while (_isPlaying.value && _positionSeconds.value < durationSeconds) {
                delay(1000)
                _positionSeconds.update {
                    (it + _speed.value).toInt().coerceAtMost(durationSeconds)
                }
            }
            if (_positionSeconds.value >= durationSeconds) _isPlaying.value = false
        }
    }

    private fun pause() {
        _isPlaying.value = false
        timerJob?.cancel()
    }

    fun seekTo(seconds: Int) {
        _positionSeconds.value = seconds.coerceIn(0, durationSeconds)
    }

    fun skipBack() = seekTo(_positionSeconds.value - 15)

    fun skipForward() = seekTo(_positionSeconds.value + 15)

    /** Cicla la velocidad: 0.75x → 1.0x → 1.25x → 1.5x → 0.75x ... */
    fun cycleSpeed() {
        _speed.update {
            when (it) {
                0.75f -> 1.0f
                1.0f -> 1.25f
                1.25f -> 1.5f
                else -> 0.75f
            }
        }
    }

    fun selectChapter(index: Int) {
        if (index in chapters.value.indices) {
            _chapterIndex.value = index
            _positionSeconds.value = 0
        }
    }

    override fun onCleared() {
        timerJob?.cancel()
        super.onCleared()
    }
}
